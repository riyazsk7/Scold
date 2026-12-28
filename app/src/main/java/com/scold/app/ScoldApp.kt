package com.scold.app

import android.app.Application
import com.scold.app.data.plugin.PluginEngine
import com.scold.app.data.provider.MediaRepository
import com.scold.app.data.repo.RepositoryManager
import com.scold.app.data.store.ScoldStore
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class ScoldApp : Application() {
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

    override fun onCreate() {
        super.onCreate()
        instance = this
        httpClient = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
        store = ScoldStore(this)
        repositoryManager = RepositoryManager(httpClient)
        pluginEngine = PluginEngine(this, httpClient)
        mediaRepository = MediaRepository(pluginEngine)
    }

    companion object {
        lateinit var instance: ScoldApp
            private set
    }
}
