package com.scold.app.data.store

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.scold.app.data.model.ContinueWatchingItem
import com.scold.app.data.model.InstalledPlugin
import com.scold.app.data.model.MediaItem
import com.scold.app.data.model.RepoEntry
import com.scold.app.data.model.ScoldSettings
import java.io.File

/**
 * Lightweight atomic JSON store for Scold state (repos, installed plugins,
 * watchlist, continue watching, search history, and settings).
 */
class ScoldStore(context: Context) {
    private val gson = Gson()
    private val storeDir = File(context.filesDir, "scold_store").apply { mkdirs() }

    private fun file(name: String): File = File(storeDir, name)

    private inline fun <reified T> readJson(name: String, default: T): T {
        val f = file(name)
        if (!f.exists()) return default
        return try {
            val type = object : TypeToken<T>() {}.type
            gson.fromJson<T>(f.readText(), type) ?: default
        } catch (_: Throwable) {
            default
        }
    }

    private fun writeJson(name: String, value: Any) {
        try {
            val target = file(name)
            val tmp = File(storeDir, "$name.tmp")
            tmp.writeText(gson.toJson(value))
            if (!tmp.renameTo(target)) {
                target.writeText(gson.toJson(value))
                tmp.delete()
            }
        } catch (_: Throwable) {
        }
    }

    fun loadRepos(): List<RepoEntry> = readJson("repos.json", emptyList())
    fun saveRepos(repos: List<RepoEntry>) = writeJson("repos.json", repos)

    fun loadInstalledPlugins(): List<InstalledPlugin> = readJson("installed_plugins.json", emptyList())
    fun saveInstalledPlugins(plugins: List<InstalledPlugin>) = writeJson("installed_plugins.json", plugins)

    fun loadMyList(): List<MediaItem> = readJson("my_list.json", emptyList())
    fun saveMyList(items: List<MediaItem>) = writeJson("my_list.json", items)

    fun loadContinueWatching(): List<ContinueWatchingItem> =
        readJson("continue_watching.json", emptyList())

    fun saveContinueWatching(items: List<ContinueWatchingItem>) =
        writeJson("continue_watching.json", items.sortedByDescending { it.updatedAt }.take(60))

    fun loadRecentSearches(): List<String> = readJson("recent_searches.json", emptyList())
    fun saveRecentSearches(searches: List<String>) =
        writeJson("recent_searches.json", searches.distinct().take(15))

    fun loadSettings(): ScoldSettings = readJson("settings.json", ScoldSettings())
    fun saveSettings(settings: ScoldSettings) = writeJson("settings.json", settings)
}
