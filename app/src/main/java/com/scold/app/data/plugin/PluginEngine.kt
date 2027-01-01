package com.scold.app.data.plugin

import android.content.Context
import android.content.res.AssetManager
import android.content.res.Resources
import android.util.Log
import com.lagradost.cloudstream3.APIHolder
import com.lagradost.cloudstream3.MainAPI
import com.lagradost.cloudstream3.plugins.BasePlugin
import com.lagradost.cloudstream3.plugins.Plugin
import com.scold.app.data.model.InstalledPlugin
import com.scold.app.data.model.RemotePlugin
import dalvik.system.DexClassLoader
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.zip.ZipFile

/**
 * Downloads (with automatic jsDelivr mirror fallback), verifies, unpacks, and dynamically
 * loads CloudStream `.cs3` extensions using Android's `DexClassLoader` against the official
 * `com.lagradost.cloudstream3` API.
 */
class PluginEngine(
    private val context: Context,
    private val clientProvider: () -> OkHttpClient,
    private val mirrorUrlTransform: (String) -> String?
) {
    private val tag = "ScoldPluginEngine"
    private val pluginsDir = File(context.filesDir, "cs3_plugins").apply { mkdirs() }
    private val dexCacheDir = File(context.codeCacheDir, "cs3_dex").apply { mkdirs() }
    private val dexOptDir = File(context.codeCacheDir, "cs3_opt").apply { mkdirs() }

    private val loadMutex = Mutex()
    private val loadedInstances = ConcurrentHashMap<String, BasePlugin>()
    private val providerToPluginId = ConcurrentHashMap<String, String>()
    private val pluginIdToProviders = ConcurrentHashMap<String, List<MainAPI>>()

    suspend fun downloadPlugin(
        remote: RemotePlugin,
        useMirrorFallback: Boolean = true
    ): Result<InstalledPlugin> = withContext(Dispatchers.IO) {
        try {
            val safeName = safeFileName("${remote.repoUrl.hashCode()}_${remote.internalName}")
            val targetFile = File(pluginsDir, "$safeName.cs3")
            val tmpFile = File(pluginsDir, "$safeName.cs3.tmp")

            val candidates = buildList {
                add(remote.url)
                if (useMirrorFallback) {
                    mirrorUrlTransform(remote.url)?.let { add(it) }
                }
            }

            var lastError: Throwable? = null
            var downloaded = false
            val client = clientProvider().newBuilder()
                .connectTimeout(12, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(25, java.util.concurrent.TimeUnit.SECONDS)
                .callTimeout(35, java.util.concurrent.TimeUnit.SECONDS)
                .build()
            for (url in candidates) {
                try {
                    val request = Request.Builder()
                        .url(url)
                        .build()
                    client.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) {
                            error("HTTP ${response.code} downloading ${remote.name}")
                        }
                        response.body.byteStream().use { input ->
                            FileOutputStream(tmpFile).use { output ->
                                input.copyTo(output)
                            }
                        }
                    }
                    if (tmpFile.length() > 0L) {
                        downloaded = true
                        break
                    }
                } catch (ce: CancellationException) {
                    tmpFile.delete()
                    throw ce
                } catch (t: Throwable) {
                    lastError = t
                }
            }
            if (!downloaded) {
                tmpFile.delete()
                throw lastError ?: IllegalStateException("Download failed for ${remote.name}")
            }

            val expectedHash = remote.fileHash
                ?.removePrefix("sha256-")
                ?.trim()
                ?.lowercase()
            if (!expectedHash.isNullOrBlank()) {
                val actualHash = sha256Hex(tmpFile)
                if (actualHash != expectedHash) {
                    tmpFile.delete()
                    error("Integrity check failed for ${remote.name}: SHA-256 mismatch")
                }
            }

            val manifest = readManifest(tmpFile)
            val hasDex = hasZipEntry(tmpFile, "classes.dex")
            if (manifest == null || manifest.optString("pluginClassName").isBlank() || !hasDex) {
                tmpFile.delete()
                error("Downloaded file for ${remote.name} is not a valid .cs3 extension archive")
            }

            if (targetFile.exists()) {
                runCatching { targetFile.setWritable(true) }
                runCatching { targetFile.delete() }
            }
            if (!tmpFile.renameTo(targetFile)) {
                tmpFile.copyTo(targetFile, overwrite = true)
                tmpFile.delete()
            }
            Result.success(
                InstalledPlugin(
                    uniqueId = remote.uniqueId,
                    name = remote.name,
                    internalName = remote.internalName,
                    repoUrl = remote.repoUrl,
                    repoName = remote.repoName,
                    downloadUrl = remote.url,
                    localPath = targetFile.absolutePath,
                    version = manifest.optInt("version", remote.version),
                    description = remote.description,
                    authors = remote.authors,
                    tvTypes = remote.tvTypes,
                    iconUrl = remote.iconUrl,
                    language = remote.language,
                    enabled = true,
                    fileSize = targetFile.length(),
                    pluginClassName = manifest.optString("pluginClassName").takeIf { it.isNotBlank() },
                    requiresResources = manifest.optBoolean("requiresResources", false),
                    installedAt = System.currentTimeMillis()
                )
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun loadPlugin(installed: InstalledPlugin): Result<InstalledPlugin> =
        withContext(Dispatchers.IO) {
            loadMutex.withLock {
                try {
                    unloadPlugin(installed.uniqueId)

                    val cs3File = File(installed.localPath)
                    if (!cs3File.exists()) {
                        error("Extension file missing: ${cs3File.name}")
                    }

                    val manifest = readManifest(cs3File)
                        ?: error("manifest.json missing inside ${installed.name}.cs3")
                    val className = manifest.optString("pluginClassName").takeIf { it.isNotBlank() }
                        ?: error("pluginClassName missing in manifest.json")
                    val requiresResources = manifest.optBoolean("requiresResources", false)

                    val repoHash = installed.repoUrl.hashCode()
                    val safeKey = safeFileName("${repoHash}_${installed.internalName}_v${installed.version}_${cs3File.length()}_${cs3File.lastModified()}")
                    val dexFile = File(dexCacheDir, "$safeKey.dex")
                    val optDir = File(dexOptDir, safeKey).apply { mkdirs() }

                    // Clean stale version DEX/opt caches for this same repo+plugin
                    val pluginPrefix = safeFileName("${repoHash}_${installed.internalName}_v")
                    runCatching {
                        dexCacheDir.listFiles()?.forEach { f ->
                            if (f.name.startsWith(pluginPrefix) && f.name != dexFile.name) {
                                f.setWritable(true)
                                f.delete()
                            }
                        }
                        dexOptDir.listFiles()?.forEach { f ->
                            if (f.name.startsWith(pluginPrefix) && f.name != optDir.name) {
                                f.deleteRecursively()
                            }
                        }
                    }

                    val dexPaths = mutableListOf<String>()
                    if (!dexFile.exists() || dexFile.length() == 0L) {
                        val tmpDex = File(dexCacheDir, "$safeKey.dex.tmp")
                        try {
                            ZipFile(cs3File).use { zip ->
                                val dexEntry = zip.getEntry("classes.dex")
                                    ?: error("classes.dex missing inside ${installed.name}.cs3")
                                zip.getInputStream(dexEntry).use { input ->
                                    FileOutputStream(tmpDex).use { output ->
                                        input.copyTo(output)
                                    }
                                }
                            }
                            tmpDex.setReadOnly()
                            if (dexFile.exists()) {
                                dexFile.setWritable(true)
                                dexFile.delete()
                            }
                            if (!tmpDex.renameTo(dexFile)) {
                                tmpDex.copyTo(dexFile, overwrite = true)
                                tmpDex.delete()
                            }
                        } catch (t: Throwable) {
                            tmpDex.setWritable(true)
                            tmpDex.delete()
                            throw t
                        }
                    }
                    // Android 14+ W^X enforces read-only DEX files on every load
                    runCatching { dexFile.setReadOnly() }
                    dexPaths.add(dexFile.absolutePath)

                    // Extract any secondary DEX files (classes2.dex, etc.) if present in multi-dex extensions
                    runCatching {
                        ZipFile(cs3File).use { zip ->
                            var dexIdx = 2
                            while (true) {
                                val entry = zip.getEntry("classes$dexIdx.dex") ?: break
                                val extraDex = File(dexCacheDir, "${safeKey}_$dexIdx.dex")
                                if (!extraDex.exists() || extraDex.length() == 0L) {
                                    val tmpExtra = File(dexCacheDir, "${safeKey}_$dexIdx.dex.tmp")
                                    zip.getInputStream(entry).use { input ->
                                        FileOutputStream(tmpExtra).use { output ->
                                            input.copyTo(output)
                                        }
                                    }
                                    runCatching { tmpExtra.setReadOnly() }
                                    if (!tmpExtra.renameTo(extraDex)) {
                                        tmpExtra.copyTo(extraDex, overwrite = true)
                                        tmpExtra.delete()
                                    }
                                }
                                runCatching { extraDex.setReadOnly() }
                                dexPaths.add(extraDex.absolutePath)
                                dexIdx++
                            }
                        }
                    }

                    val classLoader = DexClassLoader(
                        dexPaths.joinToString(File.pathSeparator),
                        optDir.absolutePath,
                        null,
                        context.classLoader
                    )

                    val pluginClass = classLoader.loadClass(className)
                    val instance = pluginClass.getDeclaredConstructor().newInstance()
                    val basePlugin = instance as? BasePlugin
                        ?: error("$className does not extend BasePlugin or Plugin")

                    basePlugin.filename = cs3File.absolutePath

                    if (requiresResources && basePlugin is Plugin) {
                        basePlugin.resources = loadApkResources(cs3File.absolutePath)
                    }

                    val beforeProviders = synchronized(APIHolder.allProviders) {
                        APIHolder.allProviders.toList()
                    }

                    fun rollbackAddedProviders() {
                        val added = synchronized(APIHolder.allProviders) {
                            val diff = APIHolder.allProviders.filter { after ->
                                beforeProviders.none { before -> before === after }
                            }
                            APIHolder.allProviders.removeAll { candidate ->
                                diff.any { it === candidate }
                            }
                            diff
                        }
                        added.forEach { api ->
                            runCatching { APIHolder.removePluginMapping(api) }
                            providerToPluginId.remove(api.name)
                        }
                    }

                    // Prefer live AppCompatActivity (e.g. MainActivity) over Application context so
                    // extensions like AK47SportsProvider that cast Context -> AppCompatActivity work.
                    val loadContext: Context = com.lagradost.cloudstream3.CommonActivity.activity ?: context
                    // Many CloudStream plugins initialize Handlers/WebView/UI helpers in load(),
                    // so try Main thread first and fall back to IO if a plugin performs synchronous network I/O.
                    try {
                        val mainErr = try {
                            withContext(Dispatchers.Main.immediate) {
                                if (basePlugin is Plugin) {
                                    basePlugin.load(loadContext)
                                } else {
                                    basePlugin.load()
                                }
                            }
                            null
                        } catch (t: Throwable) {
                            if (t is android.os.NetworkOnMainThreadException ||
                                t.cause is android.os.NetworkOnMainThreadException
                            ) {
                                t
                            } else {
                                throw t
                            }
                        }
                        if (mainErr != null) {
                            rollbackAddedProviders()
                            if (basePlugin is Plugin) {
                                basePlugin.load(loadContext)
                            } else {
                                basePlugin.load()
                            }
                        }
                    } catch (t: Throwable) {
                        rollbackAddedProviders()
                        runCatching { basePlugin.beforeUnload() }
                        throw t
                    }

                    val afterProviders = synchronized(APIHolder.allProviders) {
                        APIHolder.allProviders.toList()
                    }
                    val newProviders = afterProviders.filter { after ->
                        beforeProviders.none { before -> before === after }
                    }

                    newProviders.forEach { api ->
                        providerToPluginId[api.name] = installed.uniqueId
                        runCatching { APIHolder.addPluginMapping(api) }
                    }

                    loadedInstances[installed.uniqueId] = basePlugin
                    pluginIdToProviders[installed.uniqueId] = newProviders

                    val names = newProviders.map { it.name }
                    Log.i(tag, "Loaded ${installed.name} -> providers=$names")

                    Result.success(
                        installed.copy(
                            pluginClassName = className,
                            requiresResources = requiresResources,
                            registeredProviders = names,
                            lastError = null
                        )
                    )
                } catch (ce: CancellationException) {
                    throw ce
                } catch (t: Throwable) {
                    Log.e(tag, "Failed to load extension ${installed.name} (v${installed.version})", t)
                    val friendly = when {
                        t is ClassCastException && (t.message.orEmpty().contains("AppCompatActivity") || t.message.orEmpty().contains("Activity")) ->
                            "Extension requires an active screen context — toggle off and on to retry."
                        t is NoClassDefFoundError -> "Missing runtime class: ${t.message ?: t.javaClass.simpleName}"
                        t is ClassNotFoundException -> "Class not found: ${t.message ?: t.javaClass.simpleName}"
                        t is VerifyError -> "Incompatible extension bytecode: ${t.message ?: "verification failed"}"
                        t is LinkageError -> "Extension linkage error: ${t.message ?: t.javaClass.simpleName}"
                        else -> t.message ?: t.javaClass.simpleName
                    }
                    Result.failure(IllegalStateException(friendly, t))
                }
            }
        }

    fun unloadPlugin(uniqueId: String) {
        val instance = loadedInstances.remove(uniqueId)
        runCatching { instance?.beforeUnload() }

        val providers = pluginIdToProviders.remove(uniqueId).orEmpty()
        if (providers.isNotEmpty()) {
            synchronized(APIHolder.allProviders) {
                APIHolder.allProviders.removeAll { candidate ->
                    providers.any { it === candidate }
                }
            }
            providers.forEach { api ->
                runCatching { APIHolder.removePluginMapping(api) }
                providerToPluginId.remove(api.name)
            }
        }
    }

    fun deletePluginFile(installed: InstalledPlugin) {
        unloadPlugin(installed.uniqueId)
        runCatching { File(installed.localPath).delete() }
        val repoHash = installed.repoUrl.hashCode()
        val prefixes = listOf(
            safeFileName("${repoHash}_${installed.internalName}_v"),
            safeFileName("${installed.internalName}_v${installed.version}")
        )
        runCatching {
            dexCacheDir.listFiles()?.forEach { f ->
                if (prefixes.any { p -> f.name == "$p.dex" || f.name.startsWith(p) }) {
                    f.setWritable(true)
                    f.delete()
                }
            }
            dexOptDir.listFiles()?.forEach { f ->
                if (prefixes.any { p -> f.name == p || f.name.startsWith(p) }) {
                    f.deleteRecursively()
                }
            }
        }
    }

    fun getActiveProviders(): List<MainAPI> = synchronized(APIHolder.allProviders) {
        APIHolder.allProviders.toList()
    }

    fun findProvider(name: String): MainAPI? = synchronized(APIHolder.allProviders) {
        APIHolder.allProviders.firstOrNull { it.name.equals(name, ignoreCase = true) }
    }

    private fun hasZipEntry(cs3File: File, entryName: String): Boolean {
        return runCatching {
            ZipFile(cs3File).use { zip ->
                val entry = zip.getEntry(entryName)
                entry != null && !entry.isDirectory && entry.size != 0L
            }
        }.getOrDefault(false)
    }

    private fun readManifest(cs3File: File): JSONObject? {
        return runCatching {
            ZipFile(cs3File).use { zip ->
                val entry = zip.getEntry("manifest.json") ?: return@use null
                val text = zip.getInputStream(entry).bufferedReader().use { it.readText() }
                JSONObject(text.removePrefix("\uFEFF").trim())
            }
        }.getOrNull()
    }

    @Suppress("DiscouragedPrivateApi")
    private fun loadApkResources(archivePath: String): Resources? {
        return runCatching {
            val assetManager = AssetManager::class.java.getDeclaredConstructor().newInstance()
            val addAssetPath = AssetManager::class.java.getDeclaredMethod("addAssetPath", String::class.java)
            addAssetPath.invoke(assetManager, archivePath)
            val baseRes = context.resources
            @Suppress("DEPRECATION")
            Resources(assetManager, baseRes.displayMetrics, baseRes.configuration)
        }.getOrNull()
    }

    private fun sha256Hex(file: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buf = ByteArray(8192)
            while (true) {
                val read = input.read(buf)
                if (read <= 0) break
                md.update(buf, 0, read)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }

    private fun safeFileName(input: String): String =
        input.replace(Regex("[^a-zA-Z0-9._-]"), "_")
}
