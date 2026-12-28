package com.scold.app.data.store

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.scold.app.data.model.ContinueWatchingItem
import com.scold.app.data.model.DownloadItem
import com.scold.app.data.model.InstalledPlugin
import com.scold.app.data.model.LocalAccountRecord
import com.scold.app.data.model.MediaItem
import com.scold.app.data.model.RemotePlugin
import com.scold.app.data.model.RepoEntry
import com.scold.app.data.model.ScoldSettings
import com.scold.app.data.model.SyncPayload
import com.scold.app.data.model.UserAccount
import java.io.File

/**
 * Lightweight atomic JSON store for Scold state (repos, cached remote plugins,
 * installed plugins, downloads, watchlist, continue watching, search history,
 * email accounts, per-account sync snapshots, and settings).
 */
class ScoldStore(context: Context) {
    private val gson = Gson()
    private val storeDir = File(context.filesDir, "scold_store").apply { mkdirs() }
    private val profileDir = File(storeDir, "profiles").apply { mkdirs() }

    private fun file(name: String): File = File(storeDir, name)
    private fun profileFile(email: String): File {
        val safe = email.lowercase().trim().replace(Regex("[^a-z0-9._-]"), "_")
        return File(profileDir, "$safe.json")
    }

    private val ioLock = Any()

    private inline fun <reified T> readJsonFile(target: File, default: T): T {
        synchronized(ioLock) {
            if (!target.exists()) return default
            return try {
                val type = object : TypeToken<T>() {}.type
                gson.fromJson<T>(target.readText(), type) ?: default
            } catch (_: Throwable) {
                default
            }
        }
    }

    private fun writeJsonFile(target: File, value: Any) {
        synchronized(ioLock) {
            try {
                val payload = gson.toJson(value)
                val tmp = File(target.parentFile, "${target.name}.tmp")
                tmp.writeText(payload)
                if (!tmp.renameTo(target)) {
                    target.writeText(payload)
                    tmp.delete()
                }
            } catch (_: Throwable) {
            }
        }
    }

    fun loadRepos(): List<RepoEntry> = readJsonFile(file("repos.json"), emptyList())
    fun saveRepos(repos: List<RepoEntry>) = writeJsonFile(file("repos.json"), repos)

    fun loadCachedRemotePlugins(): List<RemotePlugin> =
        readJsonFile(file("remote_plugins_cache.json"), emptyList())

    fun saveCachedRemotePlugins(plugins: List<RemotePlugin>) =
        writeJsonFile(file("remote_plugins_cache.json"), plugins)

    fun loadInstalledPlugins(): List<InstalledPlugin> =
        readJsonFile(file("installed_plugins.json"), emptyList())

    fun saveInstalledPlugins(plugins: List<InstalledPlugin>) =
        writeJsonFile(file("installed_plugins.json"), plugins)

    fun loadMyList(): List<MediaItem> = readJsonFile(file("my_list.json"), emptyList())
    fun saveMyList(items: List<MediaItem>) = writeJsonFile(file("my_list.json"), items)

    fun loadContinueWatching(): List<ContinueWatchingItem> =
        readJsonFile(file("continue_watching.json"), emptyList())

    fun saveContinueWatching(items: List<ContinueWatchingItem>) =
        writeJsonFile(file("continue_watching.json"), items.sortedByDescending { it.updatedAt }.take(80))

    fun loadRecentSearches(): List<String> =
        readJsonFile(file("recent_searches.json"), emptyList())

    fun saveRecentSearches(searches: List<String>) =
        writeJsonFile(file("recent_searches.json"), searches.distinct().take(20))

    fun loadDownloads(): List<DownloadItem> =
        readJsonFile(file("downloads.json"), emptyList())

    fun saveDownloads(items: List<DownloadItem>) =
        writeJsonFile(file("downloads.json"), items.sortedByDescending { it.createdAt })

    fun loadSettings(): ScoldSettings = readJsonFile(file("settings.json"), ScoldSettings())
    fun saveSettings(settings: ScoldSettings) = writeJsonFile(file("settings.json"), settings)

    // --- Accounts & Sync ---

    fun loadActiveAccount(): UserAccount? = readJsonFile<UserAccount?>(file("active_account.json"), null)
    fun saveActiveAccount(account: UserAccount?) {
        val target = file("active_account.json")
        if (account == null) {
            synchronized(ioLock) { target.delete() }
        } else {
            writeJsonFile(target, account)
        }
    }

    fun loadLocalAccounts(): List<LocalAccountRecord> =
        readJsonFile(file("local_accounts.json"), emptyList())

    fun saveLocalAccounts(records: List<LocalAccountRecord>) =
        writeJsonFile(file("local_accounts.json"), records)

    fun loadProfileSnapshot(email: String): SyncPayload? =
        readJsonFile<SyncPayload?>(profileFile(email), null)

    fun saveProfileSnapshot(email: String, payload: SyncPayload) =
        writeJsonFile(profileFile(email), payload)

    fun loadCachedHomeSections(): List<com.scold.app.data.model.HomeSection> =
        readJsonFile(file("home_sections_cache.json"), emptyList())

    fun saveCachedHomeSections(sections: List<com.scold.app.data.model.HomeSection>) =
        writeJsonFile(file("home_sections_cache.json"), sections.take(24))

    fun loadMediaSources(): Map<String, String> =
        readJsonFile(file("media_sources.json"), emptyMap())

    fun saveMediaSources(sources: Map<String, String>) =
        writeJsonFile(file("media_sources.json"), sources)

    fun exportBackupJson(payload: SyncPayload): String =
        com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(payload)

    fun parseBackupJson(json: String): SyncPayload {
        val cleaned = json.removePrefix("\uFEFF").trim()
        require(cleaned.startsWith("{")) { "Selected file is not a valid JSON backup" }
        return gson.fromJson(cleaned, SyncPayload::class.java)
            ?: error("Invalid backup JSON")
    }
}
