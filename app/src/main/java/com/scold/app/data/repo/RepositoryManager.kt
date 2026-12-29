package com.scold.app.data.repo

import com.scold.app.data.model.DirectoryRepo
import com.scold.app.data.model.RemotePlugin
import com.scold.app.data.model.RepoEntry
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.util.concurrent.TimeUnit

/**
 * Fetches and parses CloudStream-compatible repositories (`repo.json`, `plugins.json`,
 * and `repos-db.json` directories) with:
 * - Shortcode expansion & smart GitHub URL normalization
 * - Automatic `raw.githubusercontent.com` -> `cdn.jsdelivr.net/gh/` mirror fallback
 * - UTF-8 BOM stripping & explicit error reporting
 * - Progressive directory loading so repos appear instantly without blocking
 */
class RepositoryManager(
    private val clientProvider: () -> OkHttpClient
) {
    private val shortcodes = mapOf(
        "official" to "https://raw.githubusercontent.com/recloudstream/extensions/master/repo.json",
        "recloudstream" to "https://raw.githubusercontent.com/recloudstream/extensions/master/repo.json",
        "mega" to "https://raw.githubusercontent.com/self-similarity/MegaRepo/builds/repo.json",
        "megarepo" to "https://raw.githubusercontent.com/self-similarity/MegaRepo/builds/repo.json",
        "phisher" to "https://raw.githubusercontent.com/phisher98/cloudstream-extensions-phisher/refs/heads/builds/repo.json",
        "csx" to "https://raw.githubusercontent.com/SaurabhKaperwan/CSX/builds/CS.json",
        "megix" to "https://raw.githubusercontent.com/SaurabhKaperwan/CSX/builds/CS.json",
        "cnc" to "https://raw.githubusercontent.com/NivinCNC/CNCVerse-Cloud-Stream-Extension/refs/heads/builds/CNC.json",
        "cncverse" to "https://raw.githubusercontent.com/NivinCNC/CNCVerse-Cloud-Stream-Extension/refs/heads/builds/CNC.json",
        "dogior" to "https://raw.githubusercontent.com/doGior/doGiorsHadEnough/refs/heads/builds/repo.json",
        "luna" to "https://raw.githubusercontent.com/Luna712/Luna712-CloudStream-Extensions/master/repo.json",
        "storm" to "https://raw.githubusercontent.com/redblacker8/storm-ext/refs/heads/builds/repo.json",
        "cinephile" to "https://raw.githubusercontent.com/rockhero1234/cinephile/refs/heads/builds/repo.json",
        "indflix" to "https://raw.githubusercontent.com/dipender98/Indflix/main/repo.json",
        "desi" to "https://raw.githubusercontent.com/Faisal0786/Desi/main/repo.json",
        "italian" to "https://raw.githubusercontent.com/Gian-Fr/ItalianProvider/builds/repo.json",
        "german" to "https://raw.githubusercontent.com/Bnyro/GermanProviders/refs/heads/master/repo.json",
        "french" to "https://raw.githubusercontent.com/yorik100/Cloudstream/refs/heads/builds/repo.json",
        "uk" to "https://raw.githubusercontent.com/CakesTwix/cloudstream-extensions-uk/master/repo.json",
        "viet" to "https://gitlab.com/tearrs/cloudstream-vietnamese/-/raw/main/repo.json",
        "aniyomi" to "https://raw.githubusercontent.com/CranberrySoup/AniyomiCompatExtension/master/repo.json"
    )

    /**
     * Converts `raw.githubusercontent.com` URLs into equivalent `cdn.jsdelivr.net/gh/` mirror URLs
     * so repositories still load on ISPs/regions where raw GitHub is throttled or blocked.
     */
    fun toJsDelivrMirror(url: String): String? {
        val regexRefs = Regex("^https?://raw\\.githubusercontent\\.com/([^/]+)/([^/]+)/refs/(?:heads|tags)/([^/]+)/(.+)$")
        regexRefs.find(url)?.let { m ->
            val (owner, repo, ref, path) = m.destructured
            return "https://cdn.jsdelivr.net/gh/$owner/$repo@$ref/$path"
        }
        val regex2 = Regex("^https?://raw\\.githubusercontent\\.com/([^/]+)/([^/]+)/([^/]+)/(.+)$")
        regex2.find(url)?.let { m ->
            val (owner, repo, branch, path) = m.destructured
            return "https://cdn.jsdelivr.net/gh/$owner/$repo@$branch/$path"
        }
        return null
    }

    /**
     * Normalizes user-entered URLs, deep links (`cloudstreamrepo://`, `scoldrepo://`),
     * CloudStream shortcodes, GitHub repo URLs, and GitHub blob links.
     */
    fun normalizeRepoUrl(rawInput: String): String {
        var url = rawInput.trim().trim('"', '\'')
        shortcodes[url.lowercase()]?.let { return it }

        if (url.startsWith("cloudstreamrepo://", ignoreCase = true)) {
            url = url.substring("cloudstreamrepo://".length)
            shortcodes[url.lowercase().trimEnd('/')]?.let { return it }
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "https://$url"
            }
        } else if (url.startsWith("scoldrepo://", ignoreCase = true)) {
            url = url.substring("scoldrepo://".length)
            shortcodes[url.lowercase().trimEnd('/')]?.let { return it }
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

        // Convert bare github.com/owner/repo URLs to likely repo.json
        val ghRepoMatch = Regex("^https?://github\\.com/([^/]+)/([^/#?]+)/?$").find(url)
        if (ghRepoMatch != null) {
            val (owner, repo) = ghRepoMatch.destructured
            return "https://raw.githubusercontent.com/$owner/$repo/builds/repo.json"
        }

        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://$url"
        }
        return url
    }

    private fun fetchString(
        url: String,
        useMirrorFallback: Boolean,
        timeoutSeconds: Long? = null
    ): String {
        val base = clientProvider()
        val client = if (timeoutSeconds != null) {
            base.newBuilder()
                .connectTimeout(timeoutSeconds, TimeUnit.SECONDS)
                .readTimeout(timeoutSeconds, TimeUnit.SECONDS)
                .build()
        } else base

        val candidates = buildList {
            add(url)
            if (useMirrorFallback) {
                toJsDelivrMirror(url)?.let { add(it) }
            }
        }

        var lastError: Throwable? = null
        for (candidate in candidates) {
            try {
                val request = Request.Builder()
                    .url(candidate)
                    .header("Accept", "application/json, text/plain, */*")
                    .header("Cache-Control", "no-cache")
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        error("HTTP ${response.code} from $candidate")
                    }
                    val text = response.body.string().removePrefix("\uFEFF").trim()
                    if (text.isEmpty()) error("Empty response from $candidate")
                    return text
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                lastError = t
            }
        }
        throw lastError ?: IllegalStateException("Failed to fetch $url")
    }

    private fun resolveRelativeUrl(baseUrl: String, maybeRelative: String): String {
        val trimmed = maybeRelative.trim()
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed
        }
        return baseUrl.toHttpUrlOrNull()?.resolve(trimmed)?.toString()
            ?: try {
                URI(baseUrl).resolve(trimmed).toString()
            } catch (_: Throwable) {
                trimmed
            }
    }

    /**
     * Fetches a repository manifest (`repo.json`) and ALL its `pluginLists`.
     * Also tries `master`/`main` fallback if a bare GitHub repo URL was supplied.
     */
    suspend fun fetchRepository(
        rawUrl: String,
        verifiedHint: Boolean = false,
        useMirrorFallback: Boolean = true
    ): Result<Pair<RepoEntry, List<RemotePlugin>>> = withContext(Dispatchers.IO) {
        runCatching {
            val normalized = normalizeRepoUrl(rawUrl)
            val body = try {
                fetchString(normalized, useMirrorFallback)
            } catch (firstErr: Throwable) {
                // If user pasted a GitHub repo root, try master/repo.json and main/repo.json
                val gh = Regex("^https?://raw\\.githubusercontent\\.com/([^/]+)/([^/]+)/builds/repo\\.json$")
                    .find(normalized)
                if (gh != null) {
                    val (owner, repo) = gh.destructured
                    val alternates = listOf(
                        "https://raw.githubusercontent.com/$owner/$repo/master/repo.json",
                        "https://raw.githubusercontent.com/$owner/$repo/main/repo.json"
                    )
                    alternates.firstNotNullOfOrNull { alt ->
                        runCatching { fetchString(alt, useMirrorFallback) }.getOrNull()
                            ?.let { alt to it }
                    }?.let { (altUrl, altBody) ->
                        return@runCatching parseRepoBody(altUrl, altBody, verifiedHint, useMirrorFallback)
                    }
                }
                throw firstErr
            }
            parseRepoBody(normalized, body, verifiedHint, useMirrorFallback)
        }
    }

    private suspend fun parseRepoBody(
        url: String,
        body: String,
        verifiedHint: Boolean,
        useMirrorFallback: Boolean
    ): Pair<RepoEntry, List<RemotePlugin>> {
        if (body.startsWith("[")) {
            val repo = RepoEntry(
                url = url,
                name = inferNameFromUrl(url),
                description = "Direct CloudStream plugin list",
                manifestVersion = 1,
                pluginLists = listOf(url),
                lastSyncedAt = System.currentTimeMillis(),
                isVerified = verifiedHint
            )
            val plugins = parsePluginList(body, repo, url)
            return repo.copy(pluginCount = plugins.size) to plugins
        }

        val json = JSONObject(body)
        val name = json.optString("name").ifBlank { inferNameFromUrl(url) }
        val description = json.optString("description", "").takeIf { it != "null" } ?: ""
        val iconUrl = json.optString("iconUrl")
            .takeIf { it.isNotBlank() && it != "null" }
            ?.replace("%size%", "128")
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

        if (pluginLists.isEmpty()) {
            error("Repository manifest has no pluginLists entries")
        }

        val baseRepo = RepoEntry(
            url = url,
            name = name,
            description = description,
            iconUrl = iconUrl,
            manifestVersion = manifestVersion,
            pluginLists = pluginLists,
            lastSyncedAt = System.currentTimeMillis(),
            isVerified = verifiedHint
        )

        val errors = mutableListOf<String>()
        val allPlugins = coroutineScope {
            pluginLists.map { listUrl ->
                async(Dispatchers.IO) {
                    try {
                        val listBody = fetchString(listUrl, useMirrorFallback)
                        parsePluginList(listBody, baseRepo, listUrl)
                    } catch (err: Throwable) {
                        synchronized(errors) {
                            errors.add(err.message ?: "Failed to load $listUrl")
                        }
                        emptyList()
                    }
                }
            }.awaitAll().flatten()
        }.distinctBy { it.uniqueId }

        if (allPlugins.isEmpty() && errors.isNotEmpty()) {
            error(errors.first())
        }

        return baseRepo.copy(
            pluginCount = allPlugins.size,
            lastError = errors.firstOrNull()
        ) to allPlugins
    }

    private fun parsePluginList(
        jsonText: String,
        repo: RepoEntry,
        listUrl: String = repo.url
    ): List<RemotePlugin> {
        val array = JSONArray(jsonText.removePrefix("\uFEFF").trim())
        val result = ArrayList<RemotePlugin>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val rawPluginUrl = obj.optString("url").trim()
            if (rawPluginUrl.isEmpty() || rawPluginUrl == "null") continue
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
     * Loads the community directory (`repos-db.json`) progressively:
     * 1. Emits all entries immediately after fetching the index JSON (zero wait!)
     * 2. Enriches names/descriptions/icons in parallel with short per-repo timeouts.
     */
    suspend fun fetchDirectoryProgressive(
        directoryUrl: String,
        alreadyAddedUrls: Set<String>,
        useMirrorFallback: Boolean,
        onUpdate: (List<DirectoryRepo>) -> Unit
    ): Result<List<DirectoryRepo>> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = fetchString(directoryUrl, useMirrorFallback, timeoutSeconds = 12L)
            val arr = JSONArray(raw)

            val initial = buildList {
                for (i in 0 until arr.length()) {
                    val item = arr.opt(i)
                    val (u, verified) = when (item) {
                        is String -> item.trim() to false
                        is JSONObject -> item.optString("url").trim() to item.optBoolean("verified", false)
                        else -> "" to false
                    }
                    if (!u.startsWith("http")) continue
                    val added = alreadyAddedUrls.any {
                        it.trimEnd('/').equals(u.trimEnd('/'), ignoreCase = true)
                    }
                    add(
                        DirectoryRepo(
                            url = u,
                            name = inferNameFromUrl(u),
                            description = "Loading details…",
                            isVerified = verified,
                            isAdded = added,
                            isLoaded = false
                        )
                    )
                }
            }.distinctBy { it.url.trimEnd('/').lowercase() }
                .sortedWith(compareByDescending<DirectoryRepo> { it.isVerified }.thenBy { it.name.lowercase() })

            // Emit immediately so UI never stalls!
            onUpdate(initial)

            val current = initial.toMutableList()
            val semaphore = Semaphore(10)
            val lastEmitTime = java.util.concurrent.atomic.AtomicLong(System.currentTimeMillis())
            val pendingUpdates = java.util.concurrent.atomic.AtomicInteger(0)
            val emitSeq = java.util.concurrent.atomic.AtomicLong(0L)
            val lastAppliedSeq = java.util.concurrent.atomic.AtomicLong(0L)
            fun emitIfNewest(seq: Long, snapshot: List<DirectoryRepo>) {
                while (true) {
                    val prev = lastAppliedSeq.get()
                    if (seq <= prev) return
                    if (lastAppliedSeq.compareAndSet(prev, seq)) {
                        onUpdate(snapshot)
                        return
                    }
                }
            }
            coroutineScope {
                initial.mapIndexed { idx, entry ->
                    async(Dispatchers.IO) {
                        semaphore.withPermit {
                            val enriched = runCatching {
                                val manifest = JSONObject(
                                    fetchString(entry.url, useMirrorFallback, timeoutSeconds = 5L)
                                )
                                entry.copy(
                                    name = manifest.optString("name").ifBlank { entry.name },
                                    description = manifest.optString("description", "").takeIf { it != "null" } ?: "",
                                    iconUrl = manifest.optString("iconUrl")
                                        .takeIf { it.isNotBlank() && it != "null" }
                                        ?.replace("%size%", "128"),
                                    pluginCount = manifest.optJSONArray("pluginLists")?.length() ?: 1,
                                    isLoaded = true
                                )
                            }.getOrElse {
                                entry.copy(
                                    description = entry.url.substringAfter("://").substringBefore("/"),
                                    isLoaded = true
                                )
                            }
                            var snapshotPair: Pair<Long, List<DirectoryRepo>>? = null
                            synchronized(current) {
                                current[idx] = enriched
                                val pending = pendingUpdates.incrementAndGet()
                                val now = System.currentTimeMillis()
                                if (pending >= 8 || now - lastEmitTime.get() >= 450L) {
                                    pendingUpdates.set(0)
                                    lastEmitTime.set(now)
                                    val seq = emitSeq.incrementAndGet()
                                    val sorted = current.sortedWith(
                                        compareByDescending<DirectoryRepo> { it.isVerified }
                                            .thenBy { it.name.lowercase() }
                                    )
                                    snapshotPair = seq to sorted
                                }
                            }
                            snapshotPair?.let { (seq, snap) -> emitIfNewest(seq, snap) }
                        }
                    }
                }.awaitAll()
            }

            val finalSeq = emitSeq.incrementAndGet()
            val finalSorted = current.sortedWith(
                compareByDescending<DirectoryRepo> { it.isVerified }.thenBy { it.name.lowercase() }
            )
            emitIfNewest(finalSeq, finalSorted)

            finalSorted
        }
    }

    private fun inferNameFromUrl(url: String): String {
        return try {
            val uri = URI(url)
            val segments = uri.path.split("/").filter { it.isNotBlank() }
            if (segments.size >= 2) {
                segments[1]
                    .replace("cloudstream-extensions-", "")
                    .replace("cloudstream-", "")
                    .replace("-", " ")
                    .replace("_", " ")
                    .replaceFirstChar { it.uppercase() }
            } else {
                uri.host ?: "Repository"
            }
        } catch (_: Throwable) {
            "Repository"
        }
    }
}
