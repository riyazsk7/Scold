package com.scold.app.data.repo

import com.scold.app.data.model.DirectoryRepo
import com.scold.app.data.model.RemotePlugin
import com.scold.app.data.model.RepoEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.util.concurrent.TimeUnit

/**
 * Fetches and parses CloudStream-compatible repositories (repo.json, plugins.json,
 * and community repos-db.json directories).
 */
class RepositoryManager(
    val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()
) {
    /**
     * Normalizes user-entered URLs, deep links (`cloudstreamrepo://`, `scoldrepo://`),
     * and GitHub blob URLs into a fetchable raw JSON URL.
     */
    fun normalizeRepoUrl(rawInput: String): String {
        var url = rawInput.trim()
        if (url.startsWith("cloudstreamrepo://", ignoreCase = true)) {
            url = url.removePrefix("cloudstreamrepo://").removePrefix("CLOUDSTREAMREPO://")
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "https://$url"
            }
        } else if (url.startsWith("scoldrepo://", ignoreCase = true)) {
            url = url.removePrefix("scoldrepo://").removePrefix("SCOLDREPO://")
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "https://$url"
            }
        }
        // Convert GitHub blob links to raw links
        if (url.contains("github.com/") && url.contains("/blob/")) {
            url = url
                .replace("https://github.com/", "https://raw.githubusercontent.com/")
                .replace("http://github.com/", "https://raw.githubusercontent.com/")
                .replace("/blob/", "/")
        }
        // Support bare CloudStream shortcodes hosted via GitHub or raw host
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://$url"
        }
        return url
    }

    private fun fetchString(url: String): String {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "Scold/1.0 (CloudStream-Compatible)")
            .header("Accept", "application/json, text/plain, */*")
            .build()
        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                error("HTTP ${response.code} fetching $url")
            }
            return response.body?.string() ?: error("Empty response from $url")
        }
    }

    private fun resolveRelativeUrl(baseUrl: String, maybeRelative: String): String {
        if (maybeRelative.startsWith("http://") || maybeRelative.startsWith("https://")) {
            return maybeRelative
        }
        return try {
            URI(baseUrl).resolve(maybeRelative).toString()
        } catch (_: Throwable) {
            maybeRelative
        }
    }

    /**
     * Fetches a repository manifest (`repo.json`) and resolves its metadata.
     * Also handles direct `plugins.json` array URLs seamlessly.
     */
    suspend fun fetchRepository(rawUrl: String, verifiedHint: Boolean = false): Result<Pair<RepoEntry, List<RemotePlugin>>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = normalizeRepoUrl(rawUrl)
                val body = fetchString(url).trim()

                if (body.startsWith("[")) {
                    // Direct plugins.json list URL
                    val fallbackName = inferNameFromUrl(url)
                    val repo = RepoEntry(
                        url = url,
                        name = fallbackName,
                        description = "Direct CloudStream plugin list",
                        manifestVersion = 1,
                        pluginLists = listOf(url),
                        lastSyncedAt = System.currentTimeMillis(),
                        isVerified = verifiedHint
                    )
                    val plugins = parsePluginList(body, repo)
                    repo.copy(pluginCount = plugins.size) to plugins
                } else {
                    val json = JSONObject(body)
                    val name = json.optString("name").ifBlank { inferNameFromUrl(url) }
                    val description = json.optString("description", "")
                    val iconUrl = json.optString("iconUrl").takeIf { it.isNotBlank() }
                    val manifestVersion = json.optInt("manifestVersion", 1)
                    val listsArray = json.optJSONArray("pluginLists") ?: JSONArray()
                    val pluginLists = buildList {
                        for (i in 0 until listsArray.length()) {
                            val item = listsArray.optString(i).trim()
                            if (item.isNotEmpty()) {
                                add(resolveRelativeUrl(url, item))
                            }
                        }
                    }

                    val baseRepo = RepoEntry(
                        url = url,
                        name = name,
                        description = description,
                        iconUrl = iconUrl?.replace("%size%", "128"),
                        manifestVersion = manifestVersion,
                        pluginLists = pluginLists,
                        lastSyncedAt = System.currentTimeMillis(),
                        isVerified = verifiedHint
                    )

                    val allPlugins = coroutineScope {
                        pluginLists.map { listUrl ->
                            async(Dispatchers.IO) {
                                runCatching {
                                    val listBody = fetchString(listUrl)
                                    parsePluginList(listBody, baseRepo, listUrl)
                                }.getOrDefault(emptyList())
                            }
                        }.awaitAll().flatten()
                    }.distinctBy { it.uniqueId }

                    baseRepo.copy(pluginCount = allPlugins.size) to allPlugins
                }
            }
        }

    private fun parsePluginList(
        jsonText: String,
        repo: RepoEntry,
        listUrl: String = repo.url
    ): List<RemotePlugin> {
        val array = JSONArray(jsonText.trim())
        val result = ArrayList<RemotePlugin>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val rawPluginUrl = obj.optString("url").trim()
            if (rawPluginUrl.isEmpty()) continue
            val pluginUrl = resolveRelativeUrl(listUrl, rawPluginUrl)
            val internalName = obj.optString("internalName").ifBlank { obj.optString("name") }
            val displayName = obj.optString("name").ifBlank { internalName }
            if (internalName.isBlank()) continue

            val authorsArr = obj.optJSONArray("authors")
            val authors = buildList {
                if (authorsArr != null) {
                    for (j in 0 until authorsArr.length()) {
                        val a = authorsArr.optString(j).trim()
                        if (a.isNotEmpty()) add(a)
                    }
                }
            }

            val tvTypesArr = obj.optJSONArray("tvTypes")
            val tvTypes = buildList {
                if (tvTypesArr != null) {
                    for (j in 0 until tvTypesArr.length()) {
                        val t = tvTypesArr.optString(j).trim()
                        if (t.isNotEmpty()) add(t)
                    }
                }
            }

            val iconUrl = obj.optString("iconUrl")
                .takeIf { it.isNotBlank() && it != "null" }
                ?.replace("%size%", "128")

            result.add(
                RemotePlugin(
                    name = displayName,
                    internalName = internalName,
                    url = pluginUrl,
                    repoUrl = repo.url,
                    repoName = repo.name,
                    version = obj.optInt("version", 1),
                    description = obj.optString("description", "").takeIf { it != "null" } ?: "",
                    authors = authors,
                    tvTypes = tvTypes,
                    iconUrl = iconUrl,
                    language = obj.optString("language").takeIf { it.isNotBlank() && it != "null" },
                    status = obj.optInt("status", 1),
                    fileSize = obj.optLong("fileSize", 0L),
                    fileHash = obj.optString("fileHash").takeIf { it.isNotBlank() && it != "null" },
                    repositoryUrl = obj.optString("repositoryUrl").takeIf { it.isNotBlank() && it != "null" },
                    apiVersion = obj.optInt("apiVersion", 1)
                )
            )
        }
        return result
    }

    /**
     * Fetches the community repository directory (repos-db.json) and resolves
     * repo manifests in parallel with bounded concurrency.
     */
    suspend fun fetchDirectory(
        directoryUrl: String,
        alreadyAddedUrls: Set<String>
    ): Result<List<DirectoryRepo>> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = fetchString(directoryUrl).trim()
            val arr = JSONArray(raw)
            data class RawDirEntry(val url: String, val verified: Boolean)

            val rawEntries = buildList {
                for (i in 0 until arr.length()) {
                    val item = arr.opt(i)
                    when (item) {
                        is String -> {
                            val u = item.trim()
                            if (u.startsWith("http")) add(RawDirEntry(u, false))
                        }
                        is JSONObject -> {
                            val u = item.optString("url").trim()
                            if (u.startsWith("http")) {
                                add(RawDirEntry(u, item.optBoolean("verified", false)))
                            }
                        }
                    }
                }
            }.distinctBy { it.url.trimEnd('/') }

            val semaphore = Semaphore(6)
            coroutineScope {
                rawEntries.map { entry ->
                    async(Dispatchers.IO) {
                        semaphore.withPermit {
                            val isAdded = alreadyAddedUrls.any {
                                it.trimEnd('/').equals(entry.url.trimEnd('/'), ignoreCase = true)
                            }
                            runCatching {
                                val manifest = JSONObject(fetchString(entry.url))
                                DirectoryRepo(
                                    url = entry.url,
                                    name = manifest.optString("name").ifBlank { inferNameFromUrl(entry.url) },
                                    description = manifest.optString("description", ""),
                                    iconUrl = manifest.optString("iconUrl")
                                        .takeIf { it.isNotBlank() && it != "null" }
                                        ?.replace("%size%", "128"),
                                    isVerified = entry.verified,
                                    pluginCount = manifest.optJSONArray("pluginLists")?.length() ?: 0,
                                    isAdded = isAdded
                                )
                            }.getOrElse {
                                DirectoryRepo(
                                    url = entry.url,
                                    name = inferNameFromUrl(entry.url),
                                    description = "CloudStream repository",
                                    isVerified = entry.verified,
                                    isAdded = isAdded
                                )
                            }
                        }
                    }
                }.awaitAll()
            }.sortedWith(compareByDescending<DirectoryRepo> { it.isVerified }.thenBy { it.name.lowercase() })
        }
    }

    private fun inferNameFromUrl(url: String): String {
        return try {
            val uri = URI(url)
            val segments = uri.path.split("/").filter { it.isNotBlank() }
            if (segments.size >= 2) {
                segments[1].replace("-", " ").replace("_", " ")
            } else {
                uri.host ?: "Repository"
            }
        } catch (_: Throwable) {
            "Repository"
        }
    }
}
