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
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.Dns
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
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
            cookies.forEach { incoming ->
                list.removeAll { it.name == incoming.name && it.path == incoming.path }
                if (incoming.expiresAt > System.currentTimeMillis()) {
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
    override fun lookup(hostname: String): List<InetAddress> {
        val doh = primary
        if (doh != null) {
            val resolved = runCatching { doh.lookup(hostname) }.getOrNull()
            if (!resolved.isNullOrEmpty()) return resolved
        }
        return try {
            Dns.SYSTEM.lookup(hostname)
        } catch (e: UnknownHostException) {
            throw e
        }
    }
}

class ScoldApp : Application() {
    @Volatile
    lateinit var httpClient: OkHttpClient
        private set

    @Volatile
    lateinit var playerHttpClient: OkHttpClient
        private set

    lateinit var store: ScoldStore
        private set
    lateinit var repositoryManager: RepositoryManager
        private set
    lateinit var pluginEngine: PluginEngine
        private set
    lateinit var mediaRepository: MediaRepository
        private set
    lateinit var downloadManager: DownloadManager
        private set
    lateinit var authSyncManager: AuthSyncManager
        private set

    private val sharedCookieJar = InMemoryCookieJar()

    override fun onCreate() {
        super.onCreate()
        instance = this
        com.lagradost.cloudstream3.CloudStreamApp.setAppContext(this)
        store = ScoldStore(this)
        val initialSettings = store.loadSettings()
        httpClient = buildHttpClient(initialSettings)
        playerHttpClient = buildPlayerHttpClient(initialSettings)
        applyClientToCloudStream(httpClient)

        repositoryManager = RepositoryManager(clientProvider = { httpClient })
        pluginEngine = PluginEngine(
            context = this,
            clientProvider = { httpClient },
            mirrorUrlTransform = repositoryManager::toJsDelivrMirror
        )
        mediaRepository = MediaRepository(pluginEngine)
        downloadManager = DownloadManager(
            context = this,
            store = store,
            clientProvider = { playerHttpClient }
        )
        authSyncManager = AuthSyncManager(
            store = store,
            clientProvider = { httpClient }
        )
    }

    fun rebuildHttpClient(settings: ScoldSettings) {
        httpClient = buildHttpClient(settings)
        playerHttpClient = buildPlayerHttpClient(settings)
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
            .cookieJar(sharedCookieJar)
            .connectTimeout(timeout, TimeUnit.SECONDS)
            .readTimeout(timeout + 10L, TimeUnit.SECONDS)
            .writeTimeout(timeout, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .followRedirects(true)
            .followSslRedirects(true)
            .addInterceptor { chain ->
                val req = chain.request()
                val newReq = if (req.header("User-Agent") == null) {
                    req.newBuilder().header("User-Agent", ua).build()
                } else req
                chain.proceed(newReq)
            }

        val bootstrap = baseBuilder.build()
        val dohDns = buildDohDns(settings.dnsProvider, bootstrap)
        return baseBuilder.dns(FallbackDns(dohDns)).build()
    }

    private fun buildPlayerHttpClient(settings: ScoldSettings): OkHttpClient {
        val timeout = settings.requestTimeoutSeconds.coerceIn(12, 60).toLong()
        val ua = settings.customUserAgent.ifBlank { ScoldSettings.DEFAULT_USER_AGENT }

        // Dedicated video streaming client: system DNS first for CDN geo-routing accuracy,
        // generous timeouts, retry on drop, shared cookies, and clean UA header.
        return OkHttpClient.Builder()
            .cookieJar(sharedCookieJar)
            .connectTimeout(timeout, TimeUnit.SECONDS)
            .readTimeout(timeout + 25L, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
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
                chain.proceed(builder.build())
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
