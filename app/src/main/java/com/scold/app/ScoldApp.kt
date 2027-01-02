package com.scold.app

import android.app.Application
import com.lagradost.cloudstream3.app as cloudstreamHttpApp
import com.scold.app.data.download.DownloadManager
import com.scold.app.data.model.ScoldSettings
import com.scold.app.data.plugin.PluginEngine
import com.scold.app.data.provider.MediaRepository
import com.scold.app.data.repo.RepositoryManager
import com.scold.app.data.store.ScoldStore
import com.scold.app.data.sync.AuthSyncManager
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import okhttp3.ConnectionPool
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.Dns
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.dnsoverhttps.DnsOverHttps
import java.net.InetAddress
import java.net.UnknownHostException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Simple in-memory cookie jar so multi-hop redirects and extension/stream hosts
 * that set session cookies during playlist/video fetching keep working seamlessly.
 */
private class InMemoryCookieJar : CookieJar {
    private val store = ConcurrentHashMap<String, MutableList<Cookie>>()

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        if (cookies.isEmpty()) return
        val key = url.host.lowercase()
        val list = store.getOrPut(key) { mutableListOf() }
        synchronized(list) {
            val now = System.currentTimeMillis()
            list.removeAll { it.expiresAt <= now }
            cookies.forEach { incoming ->
                list.removeAll { it.name == incoming.name && it.path == incoming.path }
                if (incoming.expiresAt > now) {
                    list.add(incoming)
                }
            }
        }
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val now = System.currentTimeMillis()
        val key = url.host.lowercase()
        val list = store[key] ?: return emptyList()
        return synchronized(list) {
            list.removeAll { it.expiresAt <= now }
            list.filter { it.matches(url) }
        }
    }
}

/**
 * Uses DNS-over-HTTPS when configured, automatically falling back to system DNS
 * if DoH times out, fails, or returns empty records (prevents ISP/CDN playback errors).
 */
private class FallbackDns(private val primary: Dns?) : Dns {
    private data class CacheEntry(val addresses: List<InetAddress>, val expiresAt: Long)
    private val cache = ConcurrentHashMap<String, CacheEntry>()
    private val ttlMs = 5L * 60L * 1000L

    override fun lookup(hostname: String): List<InetAddress> {
        val now = System.currentTimeMillis()
        cache[hostname]?.let { entry ->
            if (entry.expiresAt > now && entry.addresses.isNotEmpty()) {
                return entry.addresses
            }
        }
        if (cache.size > 256) {
            cache.entries.removeIf { it.value.expiresAt <= now }
            if (cache.size > 256) cache.clear()
        }
        val doh = primary
        if (doh != null) {
            val resolved = runCatching { doh.lookup(hostname) }.getOrNull()
            if (!resolved.isNullOrEmpty()) {
                cache[hostname] = CacheEntry(resolved, now + ttlMs)
                return resolved
            }
        }
        return try {
            val sys = Dns.SYSTEM.lookup(hostname)
            if (sys.isNotEmpty()) {
                cache[hostname] = CacheEntry(sys, now + ttlMs)
            }
            sys
        } catch (e: UnknownHostException) {
            throw e
        }
    }
}

class ScoldApp : Application(), ImageLoaderFactory {
    @Volatile
    lateinit var httpClient: OkHttpClient
        private set

    @Volatile
    lateinit var playerHttpClient: OkHttpClient
        private set

    @Volatile
    lateinit var playerFallbackHttpClient: OkHttpClient
        private set

    @Volatile
    lateinit var downloadHttpClient: OkHttpClient
        private set

    @Volatile
    private var activeUserAgent: String = ScoldSettings.DEFAULT_USER_AGENT

    lateinit var store: ScoldStore
        private set
    lateinit var repositoryManager: RepositoryManager
        private set
    lateinit var pluginEngine: PluginEngine
        private set
    lateinit var stremioAddonClient: com.scold.app.data.stremio.StremioAddonClient
        private set
    @Volatile
    var activeStremioAddons: List<com.scold.app.data.model.StremioAddon> = emptyList()
    lateinit var mediaRepository: MediaRepository
        private set
    lateinit var metadataEnricher: com.scold.app.data.provider.MetadataEnricher
        private set
    lateinit var selectedSourceTempStore: com.scold.app.data.store.SelectedSourceTempStore
        private set
    lateinit var watchProgressRepository: com.scold.app.data.store.WatchProgressRepository
        private set
    lateinit var downloadManager: DownloadManager
        private set
    lateinit var authSyncManager: AuthSyncManager
        private set
    lateinit var appUpdateManager: com.scold.app.data.update.AppUpdateManager
        private set

    private val sharedCookieJar = InMemoryCookieJar()
    private val sharedPool = ConnectionPool(24, 5, TimeUnit.MINUTES)
    private val apiDispatcher = okhttp3.Dispatcher().apply {
        maxRequests = 128
        maxRequestsPerHost = 16
    }
    private val playerDispatcher = okhttp3.Dispatcher().apply {
        maxRequests = 64
        maxRequestsPerHost = 16
    }
    private val downloadDispatcher = okhttp3.Dispatcher().apply {
        maxRequests = 64
        maxRequestsPerHost = 16
    }
    private val imageDispatcher = okhttp3.Dispatcher().apply {
        maxRequests = 32
        maxRequestsPerHost = 8
    }

    @Volatile
    private var cachedImageClient: OkHttpClient? = null

    override fun onCreate() {
        super.onCreate()
        instance = this
        isLowEndDevice = detectLowEndDevice()
        com.lagradost.cloudstream3.CloudStreamApp.setAppContext(this)
        com.scold.app.data.download.DownloadForegroundService.ensureNotificationChannels(this)
        store = ScoldStore(this)
        selectedSourceTempStore = com.scold.app.data.store.SelectedSourceTempStore(this)
        watchProgressRepository = com.scold.app.data.store.WatchProgressRepository(store)
        val initialSettings = store.loadSettings()
        com.scold.app.data.icon.AppIconManager.reconcileOnStartup(this, initialSettings.appIcon)
        activeUserAgent = initialSettings.customUserAgent.ifBlank { ScoldSettings.DEFAULT_USER_AGENT }
        httpClient = buildHttpClient(initialSettings)
        playerHttpClient = buildPlayerHttpClient(initialSettings)
        playerFallbackHttpClient = buildPlayerFallbackHttpClient(initialSettings)
        downloadHttpClient = playerHttpClient.newBuilder()
            .dispatcher(downloadDispatcher)
            .connectionPool(sharedPool)
            .build()
        cachedImageClient = buildImageHttpClient(httpClient)
        applyClientToCloudStream(httpClient)

        repositoryManager = RepositoryManager(clientProvider = { httpClient })
        pluginEngine = PluginEngine(
            context = this,
            clientProvider = { httpClient },
            mirrorUrlTransform = repositoryManager::toJsDelivrMirror
        )
        activeStremioAddons = store.loadStremioAddons()
        stremioAddonClient = com.scold.app.data.stremio.StremioAddonClient(clientProvider = { httpClient })
        mediaRepository = MediaRepository(
            pluginEngine = pluginEngine,
            stremioClient = stremioAddonClient,
            stremioAddonsProvider = { activeStremioAddons }
        )
        metadataEnricher = com.scold.app.data.provider.MetadataEnricher(clientProvider = { httpClient })
        downloadManager = DownloadManager(
            context = this,
            store = store,
            clientProvider = { downloadHttpClient },
            fallbackClientProvider = { playerFallbackHttpClient },
            userAgentProvider = { activeUserAgent }
        )
        authSyncManager = AuthSyncManager(
            context = this,
            store = store,
            clientProvider = { httpClient }
        )
        appUpdateManager = com.scold.app.data.update.AppUpdateManager(
            context = this,
            store = store,
            clientProvider = { httpClient }
        )
        if (initialSettings.autoClearCacheEnabled) {
            Thread {
                runCatching { enforceCacheLimit(initialSettings) }
            }.start()
        }
    }

    @Volatile
    var isLowEndDevice: Boolean = false
        private set

    private fun detectLowEndDevice(): Boolean = runCatching {
        val am = getSystemService(android.content.Context.ACTIVITY_SERVICE) as? android.app.ActivityManager
        val info = android.app.ActivityManager.MemoryInfo()
        am?.getMemoryInfo(info)
        val totalRamMb = info.totalMem / (1024L * 1024L)
        val cores = Runtime.getRuntime().availableProcessors()
        (am?.isLowRamDevice == true) || (totalRamMb in 1L..4600L) || cores <= 4
    }.getOrDefault(false)

    fun prefetchImage(url: String?, headers: Map<String, String> = emptyMap(), sizePx: Int = 520) {
        val clean = url?.trim()?.takeIf { it.isNotBlank() } ?: return
        runCatching {
            val loader = coil.Coil.imageLoader(this)
            val resolved = com.scold.app.ui.components.upgradeArtworkUrl(clean, sizePx) ?: clean
            val req = coil.request.ImageRequest.Builder(this)
                .data(resolved)
                .memoryCacheKey(if (sizePx > 0) "$resolved#$sizePx" else resolved)
                .diskCacheKey(resolved)
                .memoryCachePolicy(coil.request.CachePolicy.ENABLED)
                .diskCachePolicy(coil.request.CachePolicy.ENABLED)
                .apply {
                    if (sizePx > 0) size(sizePx)
                    headers.forEach { (k, v) ->
                        if (k.isNotBlank() && v.isNotBlank()) addHeader(k, v)
                    }
                }
                .build()
            loader.enqueue(req)
        }
    }

    private fun buildImageHttpClient(base: OkHttpClient): OkHttpClient =
        base.newBuilder()
            .dispatcher(imageDispatcher)
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .writeTimeout(8, TimeUnit.SECONDS)
            .callTimeout(16, TimeUnit.SECONDS)
            .build()

    override fun newImageLoader(): ImageLoader {
        isLowEndDevice = detectLowEndDevice()
        // Dedicated fast image loader scaled cleanly to device RAM tier
        val memPct = if (isLowEndDevice) 0.14 else 0.22
        val diskBytes = if (isLowEndDevice) 150L * 1024L * 1024L else 250L * 1024L * 1024L
        return ImageLoader.Builder(this)
            .callFactory { request ->
                val client = cachedImageClient ?: buildImageHttpClient(httpClient)
                client.newCall(request)
            }
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(memPct)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("coil_images"))
                    .maxSizeBytes(diskBytes)
                    .build()
            }
            .allowHardware(true)
            .allowRgb565(true)
            .crossfade(false)
            .respectCacheHeaders(false)
            .build()
    }

    fun isOnWifi(): Boolean = downloadManager.isOnWifi()

    fun getCacheSizeBytes(): Long = runCatching {
        cacheDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }.getOrDefault(0L)

    fun getAvailableStorageBytes(): Long = runCatching {
        filesDir.usableSpace
    }.getOrDefault(0L)

    fun getTotalStorageBytes(): Long = runCatching {
        filesDir.totalSpace
    }.getOrDefault(0L)

    fun enforceCacheLimit(settings: ScoldSettings): Long = runCatching {
        if (!settings.autoClearCacheEnabled) return@runCatching 0L
        val limitBytes = settings.cacheLimitMb.coerceIn(50, 4096) * 1024L * 1024L
        var total = getCacheSizeBytes()
        if (total <= limitBytes) return@runCatching 0L
        val targetBytes = (limitBytes * 0.80f).toLong()
        val protectedNames = setOf(
            "cs3_dex",
            "cs3_opt",
            "updates",
            com.scold.app.data.store.SelectedSourceTempStore.TEMP_FILE_NAME
        )
        val candidates = cacheDir.walkTopDown()
            .filter { f ->
                if (!f.isFile) return@filter false
                val rel = f.relativeToOrNull(cacheDir)?.path.orEmpty()
                val topDir = rel.substringBefore('/')
                topDir !in protectedNames
            }
            .sortedBy { it.lastModified() }
            .toList()
        var freed = 0L
        for (file in candidates) {
            if (total <= targetBytes) break
            val sz = file.length()
            if (file.delete()) {
                total -= sz
                freed += sz
            }
        }
        freed
    }.getOrDefault(0L)

    fun clearTempFiles(): Long = runCatching {
        var freed = 0L
        cacheDir.listFiles()?.forEach { f ->
            if (f.name != "cs3_dex" && f.name != "cs3_opt" &&
                f.name != com.scold.app.data.store.SelectedSourceTempStore.TEMP_FILE_NAME
            ) {
                val sz = f.walkTopDown().filter { it.isFile }.sumOf { it.length() }
                if (f.deleteRecursively()) freed += sz
            }
        }
        freed
    }.getOrDefault(0L)

    fun rebuildHttpClient(settings: ScoldSettings) {
        activeUserAgent = settings.customUserAgent.ifBlank { ScoldSettings.DEFAULT_USER_AGENT }
        httpClient = buildHttpClient(settings)
        playerHttpClient = buildPlayerHttpClient(settings)
        playerFallbackHttpClient = buildPlayerFallbackHttpClient(settings)
        downloadHttpClient = playerHttpClient.newBuilder()
            .dispatcher(downloadDispatcher)
            .connectionPool(sharedPool)
            .build()
        cachedImageClient = buildImageHttpClient(httpClient)
        applyClientToCloudStream(httpClient)
    }

    private fun applyClientToCloudStream(client: OkHttpClient) {
        runCatching {
            cloudstreamHttpApp.baseClient = client
        }
    }

    private fun buildHttpClient(settings: ScoldSettings): OkHttpClient {
        val timeout = settings.requestTimeoutSeconds.coerceIn(8, 60).toLong()
        val ua = settings.customUserAgent.ifBlank { ScoldSettings.DEFAULT_USER_AGENT }

        val baseBuilder = OkHttpClient.Builder()
            .dispatcher(apiDispatcher)
            .connectionPool(sharedPool)
            .protocols(listOf(Protocol.HTTP_2, Protocol.HTTP_1_1))
            .cookieJar(sharedCookieJar)
            .connectTimeout(timeout, TimeUnit.SECONDS)
            .readTimeout(timeout + 8L, TimeUnit.SECONDS)
            .writeTimeout(timeout, TimeUnit.SECONDS)
            .retryOnConnectionFailure(settings.connectionRetries > 0)
            .followRedirects(true)
            .followSslRedirects(true)
            .addInterceptor { chain ->
                val req = chain.request()
                val newReq = if (req.header("User-Agent") == null) {
                    req.newBuilder().header("User-Agent", ua).build()
                } else req
                chain.proceed(newReq)
            }

        // Fast 3-second DoH client so unreachable DoH immediately falls back to system DNS
        val dohBootstrap = OkHttpClient.Builder()
            .connectionPool(sharedPool)
            .protocols(listOf(Protocol.HTTP_2, Protocol.HTTP_1_1))
            .connectTimeout(3, TimeUnit.SECONDS)
            .readTimeout(3, TimeUnit.SECONDS)
            .writeTimeout(3, TimeUnit.SECONDS)
            .callTimeout(4, TimeUnit.SECONDS)
            .build()
        val dohDns = buildDohDns(settings.dnsProvider, dohBootstrap)
        return baseBuilder.dns(FallbackDns(dohDns)).build()
    }

    private fun buildPlayerHttpClient(settings: ScoldSettings): OkHttpClient {
        val timeout = settings.requestTimeoutSeconds.coerceIn(10, 45).toLong()
        val ua = settings.customUserAgent.ifBlank { ScoldSettings.DEFAULT_USER_AGENT }

        // Dedicated high-throughput streaming client: pooled HTTP/1.1 keep-alive connections
        // avoid CDN HTTP/2 RST_STREAM stalls during rapid byte-range seeks, explicit
        // Accept-Encoding: identity ensures 206 Partial Content responses instead of gzip resets,
        // and network interceptor strips foreign Referer/Origin/Cookie across strict CDN redirects.
        return OkHttpClient.Builder()
            .dispatcher(playerDispatcher)
            .connectionPool(sharedPool)
            .protocols(listOf(Protocol.HTTP_1_1))
            .cookieJar(sharedCookieJar)
            .connectTimeout(timeout.coerceAtMost(14L), TimeUnit.SECONDS)
            .readTimeout(timeout + 20L, TimeUnit.SECONDS)
            .retryOnConnectionFailure(settings.connectionRetries > 0)
            .followRedirects(true)
            .followSslRedirects(true)
            .addInterceptor { chain ->
                val req = chain.request()
                val builder = req.newBuilder()
                if (req.header("User-Agent").isNullOrBlank()) {
                    builder.header("User-Agent", ua)
                }
                if (req.header("Accept").isNullOrBlank()) {
                    builder.header("Accept", "*/*")
                }
                // Critical for HTTP byte-range seeking on MP4/MKV/TS CDNs
                builder.header("Accept-Encoding", "identity")
                chain.proceed(builder.build())
            }
            .addNetworkInterceptor { chain ->
                val req = chain.request()
                val reqUrl = req.url.toString()
                val reqHost = req.url.host.lowercase()
                val isPresigned = com.scold.app.data.provider.StreamUrlHelper.isPresignedCloudStorageUrl(reqUrl)
                val isStrictCdn = com.scold.app.data.provider.StreamUrlHelper.isStrictCdnHost(reqHost)
                val priorHost = req.header("Referer")?.let {
                    runCatching { java.net.URI(it).host?.lowercase() }.getOrNull()
                }
                if (isPresigned) {
                    chain.proceed(
                        req.newBuilder()
                            .removeHeader("Referer")
                            .removeHeader("Origin")
                            .removeHeader("Cookie")
                            .removeHeader("Authorization")
                            .header("Accept-Encoding", "identity")
                            .build()
                    )
                } else if (isStrictCdn && !priorHost.isNullOrBlank() && priorHost != reqHost) {
                    chain.proceed(
                        req.newBuilder()
                            .removeHeader("Referer")
                            .removeHeader("Origin")
                            .removeHeader("Cookie")
                            .header("Accept-Encoding", "identity")
                            .build()
                    )
                } else {
                    chain.proceed(req)
                }
            }
            .build()
    }

    private fun buildPlayerFallbackHttpClient(settings: ScoldSettings): OkHttpClient {
        val timeout = settings.requestTimeoutSeconds.coerceIn(10, 45).toLong()
        val ua = settings.customUserAgent.ifBlank { ScoldSettings.DEFAULT_USER_AGENT }
        // Cookie-free HTTP/1.1 client for strict Cloudflare/R2/Pixeldrain/workers.dev 401/403 recovery
        return OkHttpClient.Builder()
            .dispatcher(playerDispatcher)
            .connectionPool(sharedPool)
            .protocols(listOf(Protocol.HTTP_1_1))
            .cookieJar(CookieJar.NO_COOKIES)
            .connectTimeout(timeout.coerceAtMost(14L), TimeUnit.SECONDS)
            .readTimeout(timeout + 20L, TimeUnit.SECONDS)
            .retryOnConnectionFailure(settings.connectionRetries > 0)
            .followRedirects(true)
            .followSslRedirects(true)
            .addInterceptor { chain ->
                val req = chain.request()
                val isPresigned = com.scold.app.data.provider.StreamUrlHelper.isPresignedCloudStorageUrl(req.url.toString())
                val builder = req.newBuilder()
                if (req.header("User-Agent").isNullOrBlank()) {
                    builder.header("User-Agent", ua)
                }
                if (req.header("Accept").isNullOrBlank()) {
                    builder.header("Accept", "*/*")
                }
                builder.header("Accept-Encoding", "identity")
                if (isPresigned) {
                    builder.removeHeader("Referer")
                        .removeHeader("Origin")
                        .removeHeader("Cookie")
                        .removeHeader("Authorization")
                        .removeHeader("Accept-Language")
                } else if (req.header("Accept-Language").isNullOrBlank()) {
                    builder.header("Accept-Language", "en-US,en;q=0.9")
                }
                chain.proceed(builder.build())
            }
            .addNetworkInterceptor { chain ->
                val req = chain.request()
                val reqUrl = req.url.toString()
                val reqHost = req.url.host.lowercase()
                val isPresigned = com.scold.app.data.provider.StreamUrlHelper.isPresignedCloudStorageUrl(reqUrl)
                val isStrictCdn = com.scold.app.data.provider.StreamUrlHelper.isStrictCdnHost(reqHost)
                val priorHost = req.header("Referer")?.let {
                    runCatching { java.net.URI(it).host?.lowercase() }.getOrNull()
                }
                if (isPresigned) {
                    chain.proceed(
                        req.newBuilder()
                            .removeHeader("Referer")
                            .removeHeader("Origin")
                            .removeHeader("Cookie")
                            .removeHeader("Authorization")
                            .build()
                    )
                } else if (isStrictCdn && !priorHost.isNullOrBlank() && priorHost != reqHost) {
                    chain.proceed(
                        req.newBuilder()
                            .removeHeader("Referer")
                            .removeHeader("Origin")
                            .removeHeader("Cookie")
                            .build()
                    )
                } else {
                    chain.proceed(req)
                }
            }
            .build()
    }

    private fun buildDohDns(provider: String, bootstrap: OkHttpClient): DnsOverHttps? =
        when (provider) {
            "Cloudflare" -> runCatching {
                DnsOverHttps.Builder().client(bootstrap)
                    .url("https://cloudflare-dns.com/dns-query".toHttpUrl())
                    .bootstrapDnsHosts(
                        InetAddress.getByName("1.1.1.1"),
                        InetAddress.getByName("1.0.0.1")
                    )
                    .build()
            }.getOrNull()
            "Google" -> runCatching {
                DnsOverHttps.Builder().client(bootstrap)
                    .url("https://dns.google/dns-query".toHttpUrl())
                    .bootstrapDnsHosts(
                        InetAddress.getByName("8.8.8.8"),
                        InetAddress.getByName("8.8.4.4")
                    )
                    .build()
            }.getOrNull()
            else -> null
        }

    companion object {
        lateinit var instance: ScoldApp
            private set
    }
}
