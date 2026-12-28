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
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.dnsoverhttps.DnsOverHttps
import java.net.InetAddress
import java.util.concurrent.TimeUnit

class ScoldApp : Application() {
    @Volatile
    lateinit var httpClient: OkHttpClient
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

    override fun onCreate() {
        super.onCreate()
        instance = this
        store = ScoldStore(this)
        val initialSettings = store.loadSettings()
        httpClient = buildHttpClient(initialSettings)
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
            clientProvider = { httpClient }
        )
        authSyncManager = AuthSyncManager(
            store = store,
            clientProvider = { httpClient }
        )
    }

    fun rebuildHttpClient(settings: ScoldSettings) {
        httpClient = buildHttpClient(settings)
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
            .connectTimeout(timeout, TimeUnit.SECONDS)
            .readTimeout(timeout + 10L, TimeUnit.SECONDS)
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
        val dohDns = when (settings.dnsProvider) {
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

        return if (dohDns != null) {
            baseBuilder.dns(dohDns).build()
        } else {
            bootstrap
        }
    }

    companion object {
        lateinit var instance: ScoldApp
            private set
    }
}
