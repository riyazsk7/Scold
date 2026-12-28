package com.scold.app.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.scold.app.ScoldApp
import com.scold.app.data.model.ContinueWatchingItem
import com.scold.app.data.model.DirectoryRepo
import com.scold.app.data.model.DownloadItem
import com.scold.app.data.model.EpisodeItem
import com.scold.app.data.model.HomeSection
import com.scold.app.data.model.InstalledPlugin
import com.scold.app.data.model.MediaDetails
import com.scold.app.data.model.MediaItem
import com.scold.app.data.model.PlayerLaunchRequest
import com.scold.app.data.model.ProviderError
import com.scold.app.data.model.RemotePlugin
import com.scold.app.data.model.RepoEntry
import com.scold.app.data.model.ScoldSettings
import com.scold.app.data.model.StreamSource
import com.scold.app.data.model.SubtitleItem
import com.scold.app.data.model.SyncPayload
import com.scold.app.data.model.UserAccount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ScoldUiState(
    val repos: List<RepoEntry> = emptyList(),
    val remotePlugins: List<RemotePlugin> = emptyList(),
    val installedPlugins: List<InstalledPlugin> = emptyList(),
    val directoryRepos: List<DirectoryRepo> = emptyList(),
    val activeProviders: List<String> = emptyList(),
    val busyPluginIds: Set<String> = emptySet(),
    val isRefreshingRepos: Boolean = false,
    val isLoadingDirectory: Boolean = false,
    val directoryError: String? = null,
    val homeSections: List<HomeSection> = emptyList(),
    val homeErrors: List<ProviderError> = emptyList(),
    val heroItems: List<MediaItem> = emptyList(),
    val heroItem: MediaItem? = null,
    val isLoadingHome: Boolean = false,
    val selectedHomeCategory: String = "All",
    val selectedHomeProvider: String = "All",
    val searchQuery: String = "",
    val searchProviderFilter: String = "All",
    val searchResults: List<MediaItem> = emptyList(),
    val isSearching: Boolean = false,
    val recentSearches: List<String> = emptyList(),
    val myList: List<MediaItem> = emptyList(),
    val continueWatching: List<ContinueWatchingItem> = emptyList(),
    val downloads: List<DownloadItem> = emptyList(),
    val downloadStorageBytes: Long = 0L,
    val cacheSizeBytes: Long = 0L,
    val availableStorageBytes: Long = 0L,
    val totalStorageBytes: Long = 0L,
    val activeAccount: UserAccount? = null,
    val isAuthBusy: Boolean = false,
    val isSyncing: Boolean = false,
    val selectedPreviewItem: MediaItem? = null,
    val selectedDetails: MediaDetails? = null,
    val isLoadingDetails: Boolean = false,
    val detailsError: String? = null,
    val isLoadingStreams: Boolean = false,
    val streamError: String? = null,
    val streamPickerVisible: Boolean = false,
    val streamPickerDownloadMode: Boolean = false,
    val pendingStreamTitle: String = "",
    val pendingEpisodeData: String = "",
    val pendingEpisodeItem: EpisodeItem? = null,
    val foundStreams: List<StreamSource> = emptyList(),
    val foundSubtitles: List<SubtitleItem> = emptyList(),
    val playerRequest: PlayerLaunchRequest? = null,
    val settings: ScoldSettings = ScoldSettings(),
    val statusMessage: String? = null
)

class ScoldViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as ScoldApp
    private val store = app.store
    private val repoManager = app.repositoryManager
    private val pluginEngine = app.pluginEngine
    private val mediaRepo = app.mediaRepository
    private val downloadManager = app.downloadManager
    private val authSyncManager = app.authSyncManager

    private val _uiState = MutableStateFlow(ScoldUiState())
    val uiState: StateFlow<ScoldUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var autoSyncJob: Job? = null

    init {
        viewModelScope.launch {
            downloadManager.downloads.collect { list ->
                val bytes = list.sumOf { it.bytesDownloaded }
                _uiState.update { it.copy(downloads = list, downloadStorageBytes = bytes) }
            }
        }

        viewModelScope.launch {
            val savedSettings = withContext(Dispatchers.IO) { store.loadSettings() }
            val savedRepos = withContext(Dispatchers.IO) { store.loadRepos() }
            val cachedRemote = withContext(Dispatchers.IO) { store.loadCachedRemotePlugins() }
            val savedPlugins = withContext(Dispatchers.IO) { store.loadInstalledPlugins() }
            val savedList = withContext(Dispatchers.IO) { store.loadMyList() }
            val savedCw = withContext(Dispatchers.IO) { store.loadContinueWatching() }
            val savedSearches = withContext(Dispatchers.IO) { store.loadRecentSearches() }
            val savedAccount = withContext(Dispatchers.IO) { store.loadActiveAccount() }
            val cachedHome = withContext(Dispatchers.IO) { store.loadCachedHomeSections() }
            val availBytes = withContext(Dispatchers.IO) { app.getAvailableStorageBytes() }
            val totalBytes = withContext(Dispatchers.IO) { app.getTotalStorageBytes() }
            val initialHeroes = buildHeroCandidates(cachedHome)

            _uiState.update {
                it.copy(
                    settings = savedSettings,
                    selectedHomeCategory = savedSettings.defaultHomeSection.ifBlank { "All" },
                    repos = savedRepos,
                    remotePlugins = cachedRemote,
                    installedPlugins = savedPlugins,
                    homeSections = cachedHome,
                    heroItems = initialHeroes,
                    heroItem = initialHeroes.firstOrNull(),
                    myList = savedList,
                    continueWatching = savedCw,
                    recentSearches = savedSearches,
                    activeAccount = savedAccount,
                    availableStorageBytes = availBytes,
                    totalStorageBytes = totalBytes
                )
            }

            if (savedSettings.autoLoadPluginsOnStart && savedPlugins.isNotEmpty()) {
                reloadAllPlugins(silent = true)
            }

            if (savedSettings.autoCheckRepoUpdates && savedRepos.isNotEmpty()) {
                refreshAllRepositories(silent = true)
            }

            if (savedAccount != null && savedSettings.autoSyncOnChange) {
                syncNow(silent = true)
            }
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun showMessage(msg: String) {
        showStatus(msg)
    }

    private fun showStatus(msg: String) {
        _uiState.update { it.copy(statusMessage = msg) }
    }

    private fun buildHeroCandidates(sections: List<HomeSection>): List<MediaItem> =
        buildList {
            sections.forEach { sec ->
                sec.items.firstOrNull { !it.posterUrl.isNullOrBlank() || !it.backgroundUrl.isNullOrBlank() }
                    ?.let { add(it) }
            }
            if (size < 6) {
                sections.flatMap { it.items }
                    .filter { !it.posterUrl.isNullOrBlank() || !it.backgroundUrl.isNullOrBlank() }
                    .forEach { if (size < 6) add(it) }
            }
        }.distinctBy { it.id }.take(6)

    // --- Email Login & Sync ---

    private fun currentSyncPayload(): SyncPayload {
        val st = _uiState.value
        return SyncPayload(
            myList = st.myList,
            continueWatching = st.continueWatching,
            recentSearches = st.recentSearches,
            settings = st.settings,
            updatedAt = System.currentTimeMillis()
        )
    }

    private fun applySyncedPayload(payload: SyncPayload) {
        val mergedSettings = payload.settings.copy(
            cloudSyncConfig = _uiState.value.settings.cloudSyncConfig
        )
        viewModelScope.launch(Dispatchers.IO) {
            store.saveMyList(payload.myList)
            store.saveContinueWatching(payload.continueWatching)
            store.saveRecentSearches(payload.recentSearches)
            store.saveSettings(mergedSettings)
        }
        _uiState.update {
            it.copy(
                myList = payload.myList,
                continueWatching = payload.continueWatching,
                recentSearches = payload.recentSearches,
                settings = mergedSettings
            )
        }
        app.rebuildHttpClient(mergedSettings)
    }

    private fun scheduleAutoSync() {
        val account = _uiState.value.activeAccount ?: return
        if (!_uiState.value.settings.autoSyncOnChange) return
        autoSyncJob?.cancel()
        autoSyncJob = viewModelScope.launch {
            delay(1800L)
            syncNow(silent = true, explicitAccount = account)
        }
    }

    fun signInWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true) }
            val cfg = _uiState.value.settings.cloudSyncConfig
            authSyncManager.signIn(email, password, cfg).onSuccess { account ->
                _uiState.update { it.copy(activeAccount = account, isAuthBusy = false) }
                syncNow(silent = true, explicitAccount = account)
                showStatus(
                    if (account.isCloudBacked) "Signed in & syncing cloud: ${account.email}"
                    else "Signed in locally: ${account.email}"
                )
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isAuthBusy = false, statusMessage = "Login failed: ${err.message}")
                }
            }
        }
    }

    fun signUpWithEmail(email: String, password: String, displayName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true) }
            val cfg = _uiState.value.settings.cloudSyncConfig
            authSyncManager.signUp(email, password, displayName, cfg).onSuccess { account ->
                _uiState.update { it.copy(activeAccount = account, isAuthBusy = false) }
                syncNow(silent = true, explicitAccount = account)
                showStatus(
                    if (account.isCloudBacked) "Account created & synced: ${account.email}"
                    else "Local profile created: ${account.email}"
                )
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isAuthBusy = false, statusMessage = "Sign up failed: ${err.message}")
                }
            }
        }
    }

    fun sendPasswordReset(email: String) {
        viewModelScope.launch {
            val cfg = _uiState.value.settings.cloudSyncConfig
            authSyncManager.sendPasswordReset(email, cfg).onSuccess {
                showStatus("Password reset email sent to $email")
            }.onFailure { err ->
                showStatus("Reset failed: ${err.message}")
            }
        }
    }

    fun signOut() {
        authSyncManager.signOut()
        _uiState.update {
            it.copy(activeAccount = null, statusMessage = "Signed out")
        }
    }

    fun syncNow(silent: Boolean = false, explicitAccount: UserAccount? = null) {
        val account = explicitAccount ?: _uiState.value.activeAccount ?: run {
            if (!silent) showStatus("Sign in with email first to sync")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true) }
            val res = authSyncManager.syncNow(
                account = account,
                localPayload = currentSyncPayload(),
                cloudConfig = _uiState.value.settings.cloudSyncConfig
            )
            res.onSuccess { (updatedAccount, mergedPayload) ->
                applySyncedPayload(mergedPayload)
                _uiState.update {
                    it.copy(
                        activeAccount = updatedAccount,
                        isSyncing = false,
                        statusMessage = if (silent) it.statusMessage
                        else if (updatedAccount.isCloudBacked) "Synced history, list & settings to cloud"
                        else "Saved sync snapshot for ${updatedAccount.email}"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSyncing = false,
                        statusMessage = if (silent) it.statusMessage else "Sync failed: ${err.message}"
                    )
                }
            }
        }
    }

    fun exportBackupJson(): String = store.exportBackupJson(currentSyncPayload())

    fun importBackupJson(rawJson: String) {
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.Default) { store.parseBackupJson(rawJson) }
            }.onSuccess { payload ->
                applySyncedPayload(payload)
                showStatus("Imported backup (${payload.myList.size} saved, ${payload.continueWatching.size} history)")
                scheduleAutoSync()
            }.onFailure { err ->
                showStatus("Invalid backup JSON: ${err.message}")
            }
        }
    }

    // --- Repository Management ---

    fun addRepository(rawUrl: String, verifiedHint: Boolean = false) {
        val cleaned = rawUrl.trim()
        if (cleaned.isEmpty()) {
            showStatus("Enter a valid CloudStream repo URL or shortcode")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshingRepos = true) }
            val result = repoManager.fetchRepository(
                rawUrl = cleaned,
                verifiedHint = verifiedHint,
                useMirrorFallback = _uiState.value.settings.useMirrorFallback
            )
            result.onSuccess { (repo, plugins) ->
                val currentRepos = _uiState.value.repos.filterNot {
                    it.url.trimEnd('/').equals(repo.url.trimEnd('/'), ignoreCase = true)
                } + repo
                val currentPlugins = _uiState.value.remotePlugins.filterNot {
                    it.repoUrl.trimEnd('/').equals(repo.url.trimEnd('/'), ignoreCase = true)
                } + plugins

                withContext(Dispatchers.IO) {
                    store.saveRepos(currentRepos)
                    store.saveCachedRemotePlugins(currentPlugins)
                }
                _uiState.update { state ->
                    state.copy(
                        repos = currentRepos,
                        remotePlugins = currentPlugins,
                        directoryRepos = state.directoryRepos.map { dir ->
                            if (dir.url.trimEnd('/').equals(repo.url.trimEnd('/'), ignoreCase = true)) {
                                dir.copy(isAdded = true, name = repo.name, description = repo.description)
                            } else dir
                        },
                        isRefreshingRepos = false,
                        statusMessage = "Added \"${repo.name}\" (${plugins.size} extensions)"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isRefreshingRepos = false,
                        statusMessage = "Failed to add repo: ${err.message}"
                    )
                }
            }
        }
    }

    fun removeRepository(repo: RepoEntry) {
        viewModelScope.launch {
            val remainingRepos = _uiState.value.repos.filterNot { it.url == repo.url }
            val remainingRemote = _uiState.value.remotePlugins.filterNot { it.repoUrl == repo.url }
            withContext(Dispatchers.IO) {
                store.saveRepos(remainingRepos)
                store.saveCachedRemotePlugins(remainingRemote)
            }
            _uiState.update { state ->
                state.copy(
                    repos = remainingRepos,
                    remotePlugins = remainingRemote,
                    directoryRepos = state.directoryRepos.map { dir ->
                        if (dir.url.trimEnd('/').equals(repo.url.trimEnd('/'), ignoreCase = true)) {
                            dir.copy(isAdded = false)
                        } else dir
                    },
                    statusMessage = "Removed \"${repo.name}\""
                )
            }
        }
    }

    fun refreshAllRepositories(silent: Boolean = false) {
        val repos = _uiState.value.repos
        if (repos.isEmpty()) {
            if (!silent) showStatus("Add a repository first")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshingRepos = true) }
            val useMirror = _uiState.value.settings.useMirrorFallback
            val existingRemote = _uiState.value.remotePlugins

            val results = coroutineScope {
                repos.map { repo ->
                    async(Dispatchers.IO) {
                        repo to repoManager.fetchRepository(repo.url, repo.isVerified, useMirror)
                    }
                }.awaitAll()
            }

            val updatedRepos = mutableListOf<RepoEntry>()
            val allPlugins = mutableListOf<RemotePlugin>()
            var failCount = 0

            results.forEach { (repo, res) ->
                res.onSuccess { (freshRepo, plugins) ->
                    updatedRepos.add(freshRepo)
                    allPlugins.addAll(plugins)
                }.onFailure { err ->
                    failCount++
                    updatedRepos.add(repo.copy(lastError = err.message ?: "Sync failed"))
                    allPlugins.addAll(existingRemote.filter { it.repoUrl == repo.url })
                }
            }
            val deduped = allPlugins.distinctBy { it.uniqueId }
            withContext(Dispatchers.IO) {
                store.saveRepos(updatedRepos)
                store.saveCachedRemotePlugins(deduped)
            }
            _uiState.update {
                it.copy(
                    repos = updatedRepos,
                    remotePlugins = deduped,
                    isRefreshingRepos = false,
                    statusMessage = if (silent) it.statusMessage
                    else "Synced ${updatedRepos.size - failCount}/${updatedRepos.size} repos • ${deduped.size} extensions"
                )
            }
        }
    }

    fun loadRepositoryDirectory(force: Boolean = false) {
        if (!force && _uiState.value.directoryRepos.isNotEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingDirectory = true, directoryError = null) }
            val addedUrls = _uiState.value.repos.map { it.url }.toSet()
            val res = repoManager.fetchDirectoryProgressive(
                directoryUrl = _uiState.value.settings.repoDirectoryUrl,
                alreadyAddedUrls = addedUrls,
                useMirrorFallback = _uiState.value.settings.useMirrorFallback,
                onUpdate = { partial ->
                    _uiState.update {
                        it.copy(
                            directoryRepos = partial,
                            isLoadingDirectory = false
                        )
                    }
                }
            )
            res.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoadingDirectory = false,
                        directoryError = err.message ?: "Unable to fetch repository directory"
                    )
                }
            }
        }
    }

    fun addAllVerifiedDirectoryRepos() {
        val verified = _uiState.value.directoryRepos.filter { it.isVerified && !it.isAdded }
        if (verified.isEmpty()) {
            showStatus("All verified repos are already added")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshingRepos = true) }
            val useMirror = _uiState.value.settings.useMirrorFallback
            val results = coroutineScope {
                verified.map { dir ->
                    async(Dispatchers.IO) {
                        dir to repoManager.fetchRepository(dir.url, verifiedHint = true, useMirrorFallback = useMirror)
                    }
                }.awaitAll()
            }
            var addedCount = 0
            var repos = _uiState.value.repos
            var remote = _uiState.value.remotePlugins
            val addedUrls = mutableSetOf<String>()

            results.forEach { (dir, res) ->
                res.onSuccess { (repo, plugins) ->
                    addedCount++
                    addedUrls.add(dir.url)
                    repos = repos.filterNot {
                        it.url.trimEnd('/').equals(repo.url.trimEnd('/'), ignoreCase = true)
                    } + repo
                    remote = remote.filterNot {
                        it.repoUrl.trimEnd('/').equals(repo.url.trimEnd('/'), ignoreCase = true)
                    } + plugins
                }
            }
            withContext(Dispatchers.IO) {
                store.saveRepos(repos)
                store.saveCachedRemotePlugins(remote)
            }
            _uiState.update { st ->
                st.copy(
                    repos = repos,
                    remotePlugins = remote,
                    directoryRepos = st.directoryRepos.map {
                        if (it.url in addedUrls) it.copy(isAdded = true) else it
                    },
                    isRefreshingRepos = false,
                    statusMessage = "Added $addedCount verified repositories"
                )
            }
        }
    }

    // --- Plugin Installation & Lifecycle ---

    fun reloadAllPlugins(silent: Boolean = false) {
        viewModelScope.launch {
            val current = _uiState.value.installedPlugins
            val updated = current.map { plugin ->
                if (plugin.enabled) {
                    pluginEngine.loadPlugin(plugin).getOrElse { err ->
                        plugin.copy(lastError = err.message ?: "Failed to load")
                    }
                } else plugin
            }
            withContext(Dispatchers.IO) { store.saveInstalledPlugins(updated) }
            _uiState.update {
                it.copy(
                    installedPlugins = updated,
                    activeProviders = mediaRepo.getProviderNames(),
                    statusMessage = if (silent) it.statusMessage else "Reloaded ${updated.count { p -> p.enabled }} extensions"
                )
            }
            if (mediaRepo.getProviderNames().isNotEmpty()) {
                refreshHome()
            }
        }
    }

    fun installPlugin(remote: RemotePlugin) {
        viewModelScope.launch {
            _uiState.update { it.copy(busyPluginIds = it.busyPluginIds + remote.uniqueId) }
            val downloadRes = pluginEngine.downloadPlugin(
                remote = remote,
                useMirrorFallback = _uiState.value.settings.useMirrorFallback
            )
            downloadRes.onSuccess { downloaded ->
                val loadRes = pluginEngine.loadPlugin(downloaded)
                val finalPlugin = loadRes.getOrElse { err ->
                    downloaded.copy(lastError = err.message ?: "Load failed")
                }
                val updated = _uiState.value.installedPlugins
                    .filterNot { it.uniqueId == finalPlugin.uniqueId } + finalPlugin
                withContext(Dispatchers.IO) { store.saveInstalledPlugins(updated) }
                _uiState.update {
                    it.copy(
                        installedPlugins = updated,
                        activeProviders = mediaRepo.getProviderNames(),
                        busyPluginIds = it.busyPluginIds - remote.uniqueId,
                        statusMessage = if (finalPlugin.lastError == null) {
                            "Installed ${finalPlugin.name} (${finalPlugin.registeredProviders.size} provider${if (finalPlugin.registeredProviders.size == 1) "" else "s"})"
                        } else {
                            "Downloaded ${finalPlugin.name}, load warning: ${finalPlugin.lastError}"
                        }
                    )
                }
                if (finalPlugin.lastError == null) {
                    refreshHome()
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        busyPluginIds = it.busyPluginIds - remote.uniqueId,
                        statusMessage = "Install failed for ${remote.name}: ${err.message}"
                    )
                }
            }
        }
    }

    fun togglePlugin(plugin: InstalledPlugin) {
        viewModelScope.launch {
            val enable = !plugin.enabled
            val updatedPlugin = if (enable) {
                pluginEngine.loadPlugin(plugin.copy(enabled = true)).getOrElse { err ->
                    plugin.copy(enabled = true, lastError = err.message ?: "Load failed")
                }
            } else {
                pluginEngine.unloadPlugin(plugin.uniqueId)
                plugin.copy(enabled = false, lastError = null)
            }
            val updatedList = _uiState.value.installedPlugins.map {
                if (it.uniqueId == plugin.uniqueId) updatedPlugin else it
            }
            withContext(Dispatchers.IO) { store.saveInstalledPlugins(updatedList) }
            _uiState.update {
                it.copy(
                    installedPlugins = updatedList,
                    activeProviders = mediaRepo.getProviderNames(),
                    statusMessage = if (enable) "Enabled ${plugin.name}" else "Disabled ${plugin.name}"
                )
            }
            refreshHome()
        }
    }

    fun uninstallPlugin(plugin: InstalledPlugin) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { pluginEngine.deletePluginFile(plugin) }
            val updated = _uiState.value.installedPlugins.filterNot { it.uniqueId == plugin.uniqueId }
            withContext(Dispatchers.IO) { store.saveInstalledPlugins(updated) }
            _uiState.update {
                it.copy(
                    installedPlugins = updated,
                    activeProviders = mediaRepo.getProviderNames(),
                    statusMessage = "Uninstalled ${plugin.name}"
                )
            }
            refreshHome()
        }
    }

    // --- Downloads ---

    fun startDownload(details: MediaDetails, stream: StreamSource, episode: EpisodeItem? = null) {
        val res = downloadManager.enqueue(
            details = details,
            stream = stream,
            episode = episode,
            wifiOnly = _uiState.value.settings.wifiOnlyDownloads
        )
        res.onSuccess {
            _uiState.update { it.copy(streamPickerVisible = false) }
            showStatus("Download started: ${it.title}${if (it.subtitle.isNotBlank()) " (${it.subtitle})" else ""}")
        }.onFailure { err ->
            showStatus(err.message ?: "Could not start download")
        }
    }

    fun pauseDownload(id: String) = downloadManager.pause(id)

    fun resumeDownload(id: String) {
        downloadManager.resume(id, _uiState.value.settings.wifiOnlyDownloads).onFailure {
            showStatus(it.message ?: "Cannot resume download")
        }
    }

    fun deleteDownload(id: String) {
        downloadManager.delete(id)
        showStatus("Download removed")
    }

    fun clearAllDownloads() {
        downloadManager.clearAll()
        showStatus("All downloads cleared")
    }

    fun playOfflineDownload(item: DownloadItem) {
        val uri = "file://${item.localPath}"
        val offlineStream = StreamSource(
            name = "Offline (${item.qualityLabel})",
            source = "Local",
            url = uri,
            qualityLabel = item.qualityLabel,
            isM3u8 = item.isM3u8
        )
        _uiState.update {
            it.copy(
                playerRequest = PlayerLaunchRequest(
                    mediaId = item.mediaId,
                    title = item.title,
                    subtitle = item.subtitle,
                    mediaUrl = item.mediaUrl,
                    providerName = item.providerName,
                    posterUrl = item.posterUrl,
                    backgroundUrl = item.backgroundUrl,
                    type = item.type,
                    episodeData = item.episodeData,
                    season = item.season,
                    episode = item.episode,
                    startPositionMs = 0L,
                    preloadedStreams = listOf(offlineStream),
                    isOfflineLocal = true
                )
            )
        }
    }

    // --- Home Feed ---

    fun selectHomeCategory(category: String) {
        _uiState.update { it.copy(selectedHomeCategory = category) }
    }

    fun selectHomeProvider(provider: String) {
        _uiState.update { it.copy(selectedHomeProvider = provider, selectedHomeCategory = "All") }
        refreshHome(providerFilter = provider)
    }

    fun refreshHome(providerFilter: String = _uiState.value.selectedHomeProvider) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingHome = true, homeErrors = emptyList()) }
            val result = mediaRepo.loadHomeSections(providerFilter)
            val heroCandidates = buildHeroCandidates(result.sections)
            val hero = heroCandidates.firstOrNull()
                ?: result.sections.firstOrNull()?.items?.firstOrNull()

            if (result.sections.isNotEmpty() && providerFilter == "All") {
                launch(Dispatchers.IO) { store.saveCachedHomeSections(result.sections) }
            }

            _uiState.update { state ->
                val useSections = result.sections.ifEmpty {
                    if (providerFilter == "All") state.homeSections else emptyList()
                }
                val useHeroes = if (result.sections.isNotEmpty()) {
                    heroCandidates.ifEmpty { listOfNotNull(hero) }
                } else if (providerFilter == "All") {
                    state.heroItems
                } else emptyList()
                state.copy(
                    homeSections = useSections,
                    homeErrors = result.errors,
                    heroItems = useHeroes,
                    heroItem = useHeroes.firstOrNull() ?: hero,
                    isLoadingHome = false
                )
            }
        }
    }

    // --- Search ---

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        if (query.trim().length < 2) {
            if (query.isBlank()) {
                _uiState.update { it.copy(searchResults = emptyList(), isSearching = false) }
            }
            return
        }
        searchJob = viewModelScope.launch {
            delay(450L)
            performSearch(query)
        }
    }

    fun setSearchProviderFilter(provider: String) {
        _uiState.update { it.copy(searchProviderFilter = provider) }
        val q = _uiState.value.searchQuery
        if (q.trim().length >= 2) performSearch(q)
    }

    fun performSearch(rawQuery: String = _uiState.value.searchQuery) {
        val q = rawQuery.trim()
        if (q.isEmpty()) return
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true, searchQuery = q) }
            val results = mediaRepo.search(q, _uiState.value.searchProviderFilter)
            val recents = (listOf(q) + _uiState.value.recentSearches).distinct().take(20)
            withContext(Dispatchers.IO) { store.saveRecentSearches(recents) }
            _uiState.update {
                it.copy(
                    searchResults = results,
                    isSearching = false,
                    recentSearches = recents
                )
            }
            scheduleAutoSync()
        }
    }

    fun clearRecentSearches() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { store.saveRecentSearches(emptyList()) }
            _uiState.update { it.copy(recentSearches = emptyList()) }
            scheduleAutoSync()
        }
    }

    // --- Details & Streams ---

    fun openDetails(item: MediaItem) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    selectedPreviewItem = item,
                    selectedDetails = null,
                    isLoadingDetails = true,
                    detailsError = null,
                    streamPickerVisible = false,
                    streamError = null
                )
            }
            val res = mediaRepo.loadDetails(item.url, item.providerName)
            res.onSuccess { details ->
                // Preserve artwork/rating/plot from preview item if the provider left them blank
                val merged = details.copy(
                    posterUrl = details.posterUrl ?: item.posterUrl,
                    backgroundUrl = details.backgroundUrl ?: item.backgroundUrl ?: details.posterUrl ?: item.posterUrl,
                    rating = details.rating ?: item.rating,
                    year = details.year ?: item.year,
                    plot = details.plot ?: item.plot,
                    posterHeaders = details.posterHeaders.ifEmpty { item.posterHeaders }
                )
                _uiState.update {
                    it.copy(selectedDetails = merged, isLoadingDetails = false)
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoadingDetails = false,
                        detailsError = err.message ?: "Failed to load details"
                    )
                }
            }
        }
    }

    fun openDetailsByRef(url: String, providerName: String) {
        val cw = _uiState.value.continueWatching.firstOrNull {
            it.url == url && it.providerName.equals(providerName, ignoreCase = true)
        }
        openDetails(
            MediaItem(
                title = cw?.title.orEmpty(),
                url = url,
                providerName = providerName,
                posterUrl = cw?.posterUrl,
                backgroundUrl = cw?.backgroundUrl,
                type = cw?.type ?: "Movie"
            )
        )
    }

    fun dismissDetails() {
        _uiState.update {
            it.copy(
                selectedPreviewItem = null,
                selectedDetails = null,
                detailsError = null,
                streamPickerVisible = false
            )
        }
    }

    private fun sortByPreferredQuality(streams: List<StreamSource>): List<StreamSource> {
        val st = _uiState.value.settings
        val onWifi = app.isOnWifi()
        val effectivePref = when {
            st.dataSaverMode && !onWifi -> "480p"
            st.dataSaverMode -> "720p"
            onWifi && st.wifiQuality != "Auto" -> st.wifiQuality
            !onWifi && st.mobileDataQuality != "Auto" -> st.mobileDataQuality
            st.autoQualitySelection -> "Auto"
            else -> st.preferredQuality
        }
        val targetQ = when (effectivePref) {
            "4K" -> 2160
            "1080p" -> 1080
            "720p" -> 720
            "480p" -> 480
            else -> return streams.sortedByDescending { it.quality }
        }
        return streams.sortedWith(
            compareBy<StreamSource> { kotlin.math.abs((if (it.quality > 0) it.quality else targetQ) - targetQ) }
                .thenByDescending { it.quality }
        )
    }

    fun loadStreamsAndShowPicker(
        details: MediaDetails,
        data: String,
        episode: EpisodeItem? = null,
        downloadMode: Boolean = false
    ) {
        viewModelScope.launch {
            val label = if (episode != null) {
                "S${episode.season} E${episode.episode} • ${episode.name}"
            } else details.title

            _uiState.update {
                it.copy(
                    isLoadingStreams = true,
                    streamError = null,
                    streamPickerVisible = true,
                    streamPickerDownloadMode = downloadMode,
                    pendingStreamTitle = label,
                    pendingEpisodeData = data,
                    pendingEpisodeItem = episode,
                    foundStreams = emptyList(),
                    foundSubtitles = emptyList()
                )
            }
            val res = mediaRepo.loadLinks(data, details.providerName)
            res.onSuccess { (streams, subtitles) ->
                val sorted = sortByPreferredQuality(streams)
                _uiState.update {
                    it.copy(
                        isLoadingStreams = false,
                        foundStreams = sorted,
                        foundSubtitles = subtitles,
                        streamError = if (sorted.isEmpty()) "No playable streams found from ${details.providerName}" else null
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoadingStreams = false,
                        streamError = err.message ?: "Failed to extract streams"
                    )
                }
            }
        }
    }

    fun dismissStreamPicker() {
        _uiState.update { it.copy(streamPickerVisible = false) }
    }

    fun startPlayback(
        details: MediaDetails,
        selectedStream: StreamSource,
        episode: EpisodeItem? = null
    ) {
        val allStreams = listOf(selectedStream) +
            _uiState.value.foundStreams.filterNot { it.url == selectedStream.url }
        val subtitleLabel = if (episode != null) "S${episode.season} E${episode.episode} • ${episode.name}" else ""
        val mediaId = "${details.providerName}::${details.url}"
        val resumeItem = if (_uiState.value.settings.resumePlayback) {
            _uiState.value.continueWatching.firstOrNull {
                it.id == mediaId && (episode == null || it.episodeData == episode.data)
            }
        } else null
        val nextEp = if (episode != null) {
            val idx = details.episodes.indexOfFirst { it.data == episode.data }
            if (idx in 0 until details.episodes.lastIndex) details.episodes[idx + 1] else null
        } else null

        _uiState.update {
            it.copy(
                streamPickerVisible = false,
                playerRequest = PlayerLaunchRequest(
                    mediaId = mediaId,
                    title = details.title,
                    subtitle = subtitleLabel,
                    mediaUrl = details.url,
                    providerName = details.providerName,
                    posterUrl = details.posterUrl,
                    backgroundUrl = details.backgroundUrl,
                    type = details.type,
                    episodeData = episode?.data ?: details.movieDataUrl.orEmpty(),
                    season = episode?.season,
                    episode = episode?.episode,
                    startPositionMs = resumeItem?.positionMs ?: 0L,
                    preloadedStreams = allStreams,
                    preloadedSubtitles = _uiState.value.foundSubtitles,
                    nextEpisode = nextEp,
                    allEpisodes = details.episodes
                )
            )
        }
    }

    fun playNextEpisode(currentRequest: PlayerLaunchRequest) {
        val next = currentRequest.nextEpisode ?: return
        playEpisodeFromPlayer(currentRequest, next)
    }

    fun playEpisodeFromPlayer(currentRequest: PlayerLaunchRequest, target: EpisodeItem) {
        viewModelScope.launch {
            showStatus("Loading S${target.season} E${target.episode}…")
            val res = mediaRepo.loadLinks(target.data, currentRequest.providerName)
            res.onSuccess { (streams, subs) ->
                val sorted = sortByPreferredQuality(streams)
                if (sorted.isNotEmpty()) {
                    val eps = currentRequest.allEpisodes
                    val idx = eps.indexOfFirst { it.data == target.data }
                    val afterNext = if (idx in 0 until eps.lastIndex) eps[idx + 1] else null
                    _uiState.update {
                        it.copy(
                            playerRequest = currentRequest.copy(
                                subtitle = "S${target.season} E${target.episode} • ${target.name}",
                                episodeData = target.data,
                                season = target.season,
                                episode = target.episode,
                                startPositionMs = 0L,
                                preloadedStreams = sorted,
                                preloadedSubtitles = subs,
                                nextEpisode = afterNext
                            )
                        )
                    }
                } else {
                    showStatus("No streams found for S${target.season} E${target.episode}")
                }
            }.onFailure { err ->
                showStatus("Failed to load episode: ${err.message}")
            }
        }
    }

    fun closePlayer() {
        _uiState.update { it.copy(playerRequest = null) }
    }

    // --- Watchlist & Continue Watching ---

    fun toggleMyList(item: MediaItem) {
        viewModelScope.launch {
            val current = _uiState.value.myList
            val exists = current.any { it.id == item.id }
            val updated = if (exists) current.filterNot { it.id == item.id } else listOf(item) + current
            withContext(Dispatchers.IO) { store.saveMyList(updated) }
            _uiState.update {
                it.copy(
                    myList = updated,
                    statusMessage = if (exists) "Removed from My List" else "Added to My List"
                )
            }
            scheduleAutoSync()
        }
    }

    fun savePlaybackProgress(
        request: PlayerLaunchRequest,
        positionMs: Long,
        durationMs: Long
    ) {
        if (durationMs <= 0L || positionMs < 3_000L) return
        val progress = positionMs.toFloat() / durationMs.toFloat()
        // If essentially finished (>= 92%), remove from Continue Watching cleanly
        if (progress >= 0.92f) {
            val remaining = _uiState.value.continueWatching.filterNot { it.id == request.mediaId }
            if (remaining.size != _uiState.value.continueWatching.size) {
                _uiState.update { it.copy(continueWatching = remaining) }
                viewModelScope.launch(Dispatchers.IO) { store.saveContinueWatching(remaining) }
                scheduleAutoSync()
            }
            return
        }
        val cwItem = ContinueWatchingItem(
            id = request.mediaId,
            title = request.title,
            url = request.mediaUrl,
            providerName = request.providerName,
            posterUrl = request.posterUrl,
            backgroundUrl = request.backgroundUrl,
            type = request.type,
            episodeData = request.episodeData,
            episodeLabel = request.subtitle.ifBlank { null },
            season = request.season,
            episode = request.episode,
            positionMs = positionMs,
            durationMs = durationMs,
            updatedAt = System.currentTimeMillis()
        )
        val updated = (listOf(cwItem) + _uiState.value.continueWatching.filterNot { it.id == cwItem.id })
            .take(80)
        _uiState.update { it.copy(continueWatching = updated) }
        viewModelScope.launch(Dispatchers.IO) {
            store.saveContinueWatching(updated)
        }
        scheduleAutoSync()
    }

    fun removeContinueWatching(id: String) {
        viewModelScope.launch {
            val updated = _uiState.value.continueWatching.filterNot { it.id == id }
            withContext(Dispatchers.IO) { store.saveContinueWatching(updated) }
            _uiState.update { it.copy(continueWatching = updated) }
            scheduleAutoSync()
        }
    }

    fun clearWatchHistory() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { store.saveContinueWatching(emptyList()) }
            _uiState.update { it.copy(continueWatching = emptyList(), statusMessage = "Watch history cleared") }
            scheduleAutoSync()
        }
    }

    // --- Settings ---

    fun updateSettings(transform: (ScoldSettings) -> ScoldSettings) {
        val prev = _uiState.value.settings
        val next = transform(prev)
        _uiState.update { it.copy(settings = next) }
        viewModelScope.launch(Dispatchers.IO) {
            store.saveSettings(next)
        }
        if (prev.dnsProvider != next.dnsProvider ||
            prev.requestTimeoutSeconds != next.requestTimeoutSeconds ||
            prev.connectionRetries != next.connectionRetries ||
            prev.customUserAgent != next.customUserAgent
        ) {
            app.rebuildHttpClient(next)
        }
        scheduleAutoSync()
    }

    fun refreshStorageStats() {
        viewModelScope.launch {
            val cacheBytes = withContext(Dispatchers.IO) { app.getCacheSizeBytes() }
            val availBytes = withContext(Dispatchers.IO) { app.getAvailableStorageBytes() }
            val totalBytes = withContext(Dispatchers.IO) { app.getTotalStorageBytes() }
            val dlBytes = withContext(Dispatchers.IO) { downloadManager.getTotalStorageBytes() }
            _uiState.update {
                it.copy(
                    cacheSizeBytes = cacheBytes,
                    availableStorageBytes = availBytes,
                    totalStorageBytes = totalBytes,
                    downloadStorageBytes = dlBytes
                )
            }
        }
    }

    @OptIn(coil.annotation.ExperimentalCoilApi::class)
    fun clearCache() {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                coil.Coil.imageLoader(app).memoryCache?.clear()
                coil.Coil.imageLoader(app).diskCache?.clear()
            }
            runCatching { app.cacheDir.deleteRecursively() }
            refreshStorageStats()
            showStatus("Image & network cache cleared")
        }
    }

    fun clearTempFiles() {
        viewModelScope.launch(Dispatchers.IO) {
            val freed = app.clearTempFiles()
            refreshStorageStats()
            val mb = freed / (1024f * 1024f)
            showStatus(
                if (freed > 0L) String.format("Cleared %.1f MB of temporary files", mb)
                else "No temporary files to clear"
            )
        }
    }

    fun resetSettingsToDefault() {
        val currentCloud = _uiState.value.settings.cloudSyncConfig
        val fresh = ScoldSettings(cloudSyncConfig = currentCloud)
        _uiState.update {
            it.copy(
                settings = fresh,
                selectedHomeCategory = fresh.defaultHomeSection,
                statusMessage = "All settings reset to defaults"
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            store.saveSettings(fresh)
        }
        app.rebuildHttpClient(fresh)
    }
}
