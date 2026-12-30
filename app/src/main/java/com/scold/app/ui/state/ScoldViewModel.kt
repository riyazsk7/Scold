package com.scold.app.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.scold.app.ScoldApp
import com.scold.app.data.model.CastCredit
import com.scold.app.data.model.CastMember
import com.scold.app.data.model.CastProfileState
import com.scold.app.data.model.ContinueWatchingItem
import com.scold.app.data.sync.DrivePermissionRequiredException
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

data class SourceUnavailablePrompt(
    val title: String,
    val missingSource: String,
    val message: String,
    val isEpisodeChange: Boolean = false,
    val availableStreams: List<StreamSource> = emptyList(),
    val availableSubtitles: List<SubtitleItem> = emptyList(),
    val details: MediaDetails? = null,
    val episode: EpisodeItem? = null,
    val playerRequest: PlayerLaunchRequest? = null,
    val resumePositionMs: Long = 0L,
    val mediaId: String = "",
    val mediaUrl: String = "",
    val providerName: String = "",
    val posterUrl: String? = null,
    val backgroundUrl: String? = null,
    val type: String = "Movie",
    val episodeData: String = "",
    val season: Int? = null,
    val episodeNum: Int? = null,
    val subtitleLabel: String = ""
)

data class DirectPlayOverlayState(
    val mediaId: String,
    val title: String,
    val subtitle: String = "",
    val mediaUrl: String,
    val providerName: String,
    val posterUrl: String? = null,
    val backgroundUrl: String? = null,
    val logoUrl: String? = null,
    val type: String = "Movie",
    val episodeData: String = "",
    val season: Int? = null,
    val episodeNum: Int? = null,
    val episode: EpisodeItem? = null,
    val details: MediaDetails? = null,
    val resumePositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val lockedSourceKey: String? = null,
    val preferredQuality: String = "Auto",
    val statusText: String = "",
    val streams: List<StreamSource> = emptyList(),
    val subtitles: List<SubtitleItem> = emptyList(),
    val isFetching: Boolean = true,
    val manualSelectionMode: Boolean = false
)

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
    val heroLogoUrls: Map<String, String> = emptyMap(),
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
    val mediaSources: Map<String, String> = emptyMap(),
    val downloads: List<DownloadItem> = emptyList(),
    val downloadStorageBytes: Long = 0L,
    val cacheSizeBytes: Long = 0L,
    val availableStorageBytes: Long = 0L,
    val totalStorageBytes: Long = 0L,
    val activeAccount: UserAccount? = null,
    val isAuthBusy: Boolean = false,
    val isSyncing: Boolean = false,
    val authError: String? = null,
    val authSuccessToken: Int = 0,
    val googleSignInFallbackToken: Int = 0,
    val pendingDriveConsentIntent: android.content.Intent? = null,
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
    val directPlayStatus: String? = null,
    val directPlayOverlay: DirectPlayOverlayState? = null,
    val sourceUnavailablePrompt: SourceUnavailablePrompt? = null,
    val pendingExternalStream: Pair<StreamSource, String>? = null,
    val playerRequest: PlayerLaunchRequest? = null,
    val settings: ScoldSettings = ScoldSettings(),
    val settingsLoaded: Boolean = false,
    val statusMessage: String? = null,
    // Search infinite catalog browse state
    val catalogItems: List<MediaItem> = emptyList(),
    val catalogFeeds: List<String> = emptyList(),
    val selectedCatalogFeed: String = "All",
    val catalogPage: Int = 0,
    val hasMoreCatalog: Boolean = true,
    val isLoadingCatalog: Boolean = false,
    val isLoadingMoreCatalog: Boolean = false,
    // In-Home "View more" unlimited section page state
    val activeHomeSectionPage: HomeSectionPageState? = null,
    // Cast Profile overlay state (real bio + full Movies/Series filmography)
    val castProfile: CastProfileState? = null,
    // In-app APK update state
    val appUpdate: com.scold.app.data.model.AppUpdateState = com.scold.app.data.model.AppUpdateState()
)

data class HomeSectionPageState(
    val section: HomeSection,
    val items: List<MediaItem>,
    val page: Int = 1,
    val hasMore: Boolean = true,
    val isLoadingMore: Boolean = false
)

class ScoldViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as ScoldApp
    private val store = app.store
    private val repoManager = app.repositoryManager
    private val pluginEngine = app.pluginEngine
    private val mediaRepo = app.mediaRepository
    private val metadataEnricher = app.metadataEnricher
    private val tempStore = app.selectedSourceTempStore
    private val downloadManager = app.downloadManager
    private val authSyncManager = app.authSyncManager
    private val appUpdateManager = app.appUpdateManager

    private val _uiState = MutableStateFlow(ScoldUiState())
    val uiState: StateFlow<ScoldUiState> = _uiState.asStateFlow()

    private val detailsCache = object : LinkedHashMap<String, MediaDetails>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, MediaDetails>?): Boolean =
            size > 64
    }

    private var searchJob: Job? = null
    private var catalogJob: Job? = null
    private var homeSectionJob: Job? = null
    private var autoSyncJob: Job? = null
    private var directPlayJob: Job? = null
    private var homeJob: Job? = null
    private var detailsJob: Job? = null
    private var detailsEnrichJob: Job? = null
    private var castProfileJob: Job? = null
    private var castCreditJob: Job? = null
    private var streamPickerJob: Job? = null
    private var pendingActionJob: Job? = null

    init {
        viewModelScope.launch {
            downloadManager.downloads.collect { list ->
                val bytes = list.sumOf { it.bytesDownloaded }
                _uiState.update { it.copy(downloads = list, downloadStorageBytes = bytes) }
            }
        }
        viewModelScope.launch {
            appUpdateManager.state.collect { upd ->
                _uiState.update { it.copy(appUpdate = upd) }
            }
        }

        viewModelScope.launch {
            val savedSettings = withContext(Dispatchers.IO) { store.loadSettings() }
            val savedRepos = withContext(Dispatchers.IO) { store.loadRepos() }
            val cachedRemote = withContext(Dispatchers.IO) { store.loadCachedRemotePlugins() }
            val savedPlugins = withContext(Dispatchers.IO) { store.loadInstalledPlugins() }
            val savedList = withContext(Dispatchers.IO) { store.loadMyList() }
            val savedCw = withContext(Dispatchers.IO) { store.loadContinueWatching() }
            val savedMediaSources = withContext(Dispatchers.IO) {
                store.loadMediaSources() + tempStore.getAllSourceKeys()
            }
            val savedSearches = withContext(Dispatchers.IO) { store.loadRecentSearches() }
            lastRecentSearchesUpdatedAt = withContext(Dispatchers.IO) { store.loadRecentSearchesUpdatedAt() }
            val savedAccount = withContext(Dispatchers.IO) { store.loadActiveAccount() }
            val cachedHome = withContext(Dispatchers.IO) { store.loadCachedHomeSections() }
            val availBytes = withContext(Dispatchers.IO) { app.getAvailableStorageBytes() }
            val totalBytes = withContext(Dispatchers.IO) { app.getTotalStorageBytes() }
            val initialHeroes = buildHeroCandidates(cachedHome)

            _uiState.update {
                it.copy(
                    settings = savedSettings,
                    settingsLoaded = true,
                    selectedHomeCategory = savedSettings.defaultHomeSection.ifBlank { "All" },
                    repos = savedRepos,
                    remotePlugins = cachedRemote,
                    installedPlugins = savedPlugins,
                    homeSections = cachedHome,
                    heroItems = initialHeroes,
                    heroItem = initialHeroes.firstOrNull(),
                    myList = savedList,
                    continueWatching = savedCw,
                    mediaSources = savedMediaSources,
                    recentSearches = savedSearches,
                    activeAccount = savedAccount,
                    availableStorageBytes = availBytes,
                    totalStorageBytes = totalBytes
                )
            }
            resolveHeroLogos(initialHeroes)

            if (savedSettings.autoCheckAppUpdates) {
                checkForAppUpdates(silent = true)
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

    private fun buildHeroCandidates(sections: List<HomeSection>): List<MediaItem> {
        val allWithArt = sections.flatMap { it.items }
            .filter { !it.posterUrl.isNullOrBlank() || !it.backgroundUrl.isNullOrBlank() }
            .distinctBy { it.id }
        val ranked = allWithArt.sortedWith(
            compareByDescending<MediaItem> { it.year ?: 0 }
                .thenByDescending { !it.backgroundUrl.isNullOrBlank() && it.backgroundUrl != it.posterUrl }
                .thenByDescending { it.rating?.toDoubleOrNull() ?: 0.0 }
        )
        return buildList {
            ranked.forEach { if (size < 8) add(it) }
            if (size < 8) {
                sections.forEach { sec ->
                    sec.items.firstOrNull { !it.posterUrl.isNullOrBlank() || !it.backgroundUrl.isNullOrBlank() }
                        ?.let { if (size < 8) add(it) }
                }
            }
        }.distinctBy { it.id }.take(8)
    }

    // --- Email Login & Sync ---

    @Volatile
    private var lastSettingsUpdatedAt: Long = 0L
    @Volatile
    private var lastRecentSearchesUpdatedAt: Long = 0L

    private fun currentSyncPayload(): SyncPayload {
        val st = _uiState.value
        val now = System.currentTimeMillis()
        return SyncPayload(
            myList = st.myList,
            continueWatching = st.continueWatching,
            recentSearches = st.recentSearches,
            settings = st.settings,
            repos = st.repos,
            mediaSources = st.mediaSources,
            sourceRecords = tempStore.getAll(),
            installedPlugins = st.installedPlugins,
            settingsUpdatedAt = lastSettingsUpdatedAt,
            recentSearchesUpdatedAt = lastRecentSearchesUpdatedAt,
            updatedAt = now
        )
    }

    private fun applySyncedPayload(payload: SyncPayload) {
        val mergedSettings = payload.settings
        val prevRepoUrls = _uiState.value.repos.map { it.url.trimEnd('/').lowercase() }.toSet()
        val mergedRepos = (payload.repos + _uiState.value.repos)
            .groupBy { it.url.trimEnd('/').lowercase() }
            .map { (_, entries) -> entries.maxBy { it.lastSyncedAt } }
        val newReposAdded = mergedRepos.any { it.url.trimEnd('/').lowercase() !in prevRepoUrls }

        val mergedMediaSources = buildMap {
            putAll(payload.mediaSources)
            putAll(_uiState.value.mediaSources)
        }

        if (payload.settingsUpdatedAt > lastSettingsUpdatedAt) {
            lastSettingsUpdatedAt = payload.settingsUpdatedAt
        }
        if (payload.recentSearchesUpdatedAt > lastRecentSearchesUpdatedAt) {
            lastRecentSearchesUpdatedAt = payload.recentSearchesUpdatedAt
            viewModelScope.launch(Dispatchers.IO) { store.saveRecentSearchesUpdatedAt(payload.recentSearchesUpdatedAt) }
        }

        viewModelScope.launch(Dispatchers.IO) {
            store.saveMyList(payload.myList)
            store.saveContinueWatching(payload.continueWatching)
            store.saveRecentSearches(payload.recentSearches)
            store.saveSettings(mergedSettings)
            if (mergedRepos.isNotEmpty()) store.saveRepos(mergedRepos)
            if (mergedMediaSources.isNotEmpty()) store.saveMediaSources(mergedMediaSources)
            if (payload.sourceRecords.isNotEmpty()) tempStore.mergeRecords(payload.sourceRecords)
        }
        _uiState.update {
            it.copy(
                myList = payload.myList,
                continueWatching = payload.continueWatching,
                recentSearches = payload.recentSearches,
                settings = mergedSettings,
                repos = mergedRepos.ifEmpty { it.repos },
                mediaSources = mergedMediaSources.ifEmpty { it.mediaSources }
            )
        }
        app.rebuildHttpClient(mergedSettings)
        if (newReposAdded && mergedRepos.isNotEmpty()) {
            refreshAllRepositories(silent = true)
        }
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

    fun clearAuthError() {
        _uiState.update { it.copy(authError = null) }
    }

    fun clearPendingDriveConsentIntent() {
        _uiState.update { it.copy(pendingDriveConsentIntent = null) }
    }

    fun getGoogleSignInIntent(): android.content.Intent = authSyncManager.buildGoogleSignInIntent()

    fun getDeviceGoogleAccountIntent(): android.content.Intent = authSyncManager.buildDeviceAccountPickerIntent()

    fun getAppSigningSha1(): String = authSyncManager.getAppSigningSha1()

    fun handleDeviceGoogleAccountResult(data: android.content.Intent?) {
        _uiState.update { it.copy(isAuthBusy = true, authError = null) }
        authSyncManager.parseDeviceAccountResult(data).onSuccess { account ->
            _uiState.update {
                it.copy(
                    activeAccount = account,
                    isAuthBusy = false,
                    authError = null,
                    authSuccessToken = it.authSuccessToken + 1,
                    statusMessage = "Linked ${account.email} (local profile until OAuth SHA-1 is added for Drive sync)"
                )
            }
            syncNow(
                silent = true,
                explicitAccount = account,
                preferSavedSettings = true,
                fromLogin = true
            )
        }.onFailure { err ->
            _uiState.update {
                it.copy(
                    isAuthBusy = false,
                    authError = err.message ?: "No Google account selected"
                )
            }
        }
    }

    fun handleGoogleSignInResult(data: android.content.Intent?) {
        _uiState.update { it.copy(isAuthBusy = true, authError = null) }
        authSyncManager.parseGoogleSignInResult(data).onSuccess { account ->
            _uiState.update {
                it.copy(
                    activeAccount = account,
                    isAuthBusy = false,
                    authError = null,
                    authSuccessToken = it.authSuccessToken + 1
                )
            }
            syncNow(
                silent = false,
                explicitAccount = account,
                preferSavedSettings = true,
                fromLogin = true
            )
        }.onFailure { err ->
            val apiEx = err as? com.google.android.gms.common.api.ApiException
            when (apiEx?.statusCode) {
                com.google.android.gms.common.api.CommonStatusCodes.CANCELED, 12501 -> {
                    _uiState.update { it.copy(isAuthBusy = false) }
                    return
                }
                10 -> {
                    // Android OAuth client + SHA-1 is not yet registered in Google Cloud Console.
                    // Seamlessly open the native device Google account chooser instead of showing
                    // a blocking red error box and duplicate toast.
                    _uiState.update {
                        it.copy(
                            isAuthBusy = false,
                            authError = null,
                            googleSignInFallbackToken = it.googleSignInFallbackToken + 1
                        )
                    }
                    return
                }
                7 -> {
                    _uiState.update {
                        it.copy(
                            isAuthBusy = false,
                            authError = "Network error while signing in with Google"
                        )
                    }
                    return
                }
                else -> {
                    val msg = err.message ?: "Google Sign-In failed"
                    _uiState.update {
                        it.copy(
                            isAuthBusy = false,
                            authError = msg
                        )
                    }
                }
            }
        }
    }

    fun signInWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true, authError = null) }
            authSyncManager.signInLocal(email, password).onSuccess { account ->
                _uiState.update {
                    it.copy(
                        activeAccount = account,
                        isAuthBusy = false,
                        authError = null,
                        authSuccessToken = it.authSuccessToken + 1
                    )
                }
                syncNow(
                    silent = false,
                    explicitAccount = account,
                    preferSavedSettings = true,
                    fromLogin = true
                )
            }.onFailure { err ->
                val msg = err.message ?: "Unable to sign in"
                _uiState.update {
                    it.copy(
                        isAuthBusy = false,
                        authError = msg,
                        statusMessage = "Login failed: $msg"
                    )
                }
            }
        }
    }

    fun signUpWithEmail(email: String, password: String, displayName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true, authError = null) }
            authSyncManager.signUpLocal(email, password, displayName).onSuccess { account ->
                _uiState.update {
                    it.copy(
                        activeAccount = account,
                        isAuthBusy = false,
                        authError = null,
                        authSuccessToken = it.authSuccessToken + 1
                    )
                }
                syncNow(
                    silent = true,
                    explicitAccount = account,
                    preferSavedSettings = false
                )
                showStatus("Local profile created & synced: ${account.email}")
            }.onFailure { err ->
                val msg = err.message ?: "Unable to create account"
                _uiState.update {
                    it.copy(
                        isAuthBusy = false,
                        authError = msg,
                        statusMessage = "Sign up failed: $msg"
                    )
                }
            }
        }
    }

    fun signOut() {
        authSyncManager.signOut()
        _uiState.update {
            it.copy(
                activeAccount = null,
                authError = null,
                pendingDriveConsentIntent = null,
                statusMessage = "Signed out"
            )
        }
    }

    fun syncNow(
        silent: Boolean = false,
        explicitAccount: UserAccount? = null,
        preferSavedSettings: Boolean = false,
        fromLogin: Boolean = false
    ) {
        val account = explicitAccount ?: _uiState.value.activeAccount ?: run {
            if (!silent) showStatus("Sign in with Google first to sync")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true) }
            val res = authSyncManager.syncNow(
                account = account,
                localPayload = currentSyncPayload(),
                preferSavedSettings = preferSavedSettings
            )
            res.onSuccess { (updatedAccount, mergedPayload) ->
                applySyncedPayload(mergedPayload)
                val restoredCount = mergedPayload.myList.size + mergedPayload.continueWatching.size + mergedPayload.repos.size
                _uiState.update {
                    it.copy(
                        activeAccount = updatedAccount,
                        isSyncing = false,
                        pendingDriveConsentIntent = null,
                        statusMessage = when {
                            silent -> it.statusMessage
                            fromLogin && updatedAccount.isCloudBacked ->
                                "Signed in with Google & restored data from Drive (${mergedPayload.myList.size} saved, ${mergedPayload.continueWatching.size} history, ${mergedPayload.repos.size} repos)"
                            fromLogin ->
                                "Signed in & loaded profile (${mergedPayload.myList.size} saved, ${mergedPayload.continueWatching.size} history, ${mergedPayload.repos.size} repos)"
                            updatedAccount.isCloudBacked ->
                                "Synced all data to Google Drive ($restoredCount items)"
                            else ->
                                "Synced all data for ${updatedAccount.email}"
                        }
                    )
                }
            }.onFailure { err ->
                if (err is DrivePermissionRequiredException) {
                    _uiState.update {
                        it.copy(
                            isSyncing = false,
                            pendingDriveConsentIntent = err.recoveryIntent,
                            statusMessage = "Grant Google Drive access to sync your data"
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isSyncing = false,
                            statusMessage = if (silent) it.statusMessage else "Sync failed: ${err.message}"
                        )
                    }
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
                val currentPlugins = (_uiState.value.remotePlugins.filterNot {
                    it.repoUrl.trimEnd('/').equals(repo.url.trimEnd('/'), ignoreCase = true)
                } + plugins).distinctBy { it.uniqueId }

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
                scheduleAutoSync()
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
            scheduleAutoSync()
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
                    remote = (remote.filterNot {
                        it.repoUrl.trimEnd('/').equals(repo.url.trimEnd('/'), ignoreCase = true)
                    } + plugins).distinctBy { it.uniqueId }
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

    /**
     * Scans a sample episode so the Batch Episode Download sheet can display real available
     * source hosts and quality tiers before queueing multiple episodes.
     */
    suspend fun scanEpisodeStreamsForBatch(
        details: MediaDetails,
        episode: EpisodeItem
    ): Result<List<StreamSource>> {
        return mediaRepo.loadLinks(
            data = episode.data,
            providerName = details.providerName,
            fastMode = false
        ).map { (streams, _) -> sortByPreferredQuality(streams) }
    }

    /**
     * Resolves and enqueues multiple episodes using the SAME preferred quality and source.
     */
    fun startBatchDownload(
        details: MediaDetails,
        episodes: List<EpisodeItem>,
        preferredQuality: String,
        preferredSource: String
    ) {
        if (episodes.isEmpty()) return
        val wifiOnly = _uiState.value.settings.wifiOnlyDownloads
        if (wifiOnly && !downloadManager.isOnWifi()) {
            showStatus("Wi-Fi only downloads enabled. Switch network or change in Settings.")
            return
        }
        viewModelScope.launch {
            showStatus("Queueing ${episodes.size} episode${if (episodes.size == 1) "" else "s"}…")
            var queued = 0
            var failed = 0
            val targetQ = preferredQuality.trim()
            val targetS = preferredSource.trim()
            val normTargetS = targetS.lowercase().replace(Regex("[^a-z0-9]"), "")

            for (ep in episodes) {
                val res = mediaRepo.loadLinks(
                    data = ep.data,
                    providerName = details.providerName,
                    fastMode = false,
                    preferredSourceKey = if (targetS.equals("Auto", true) || targetS.isBlank()) null else targetS
                )
                val streams = res.getOrNull()?.first.orEmpty()
                if (streams.isEmpty()) {
                    failed++
                    continue
                }
                val chosen = pickBatchStream(streams, targetQ, normTargetS)
                val enqueueRes = downloadManager.enqueue(
                    details = details,
                    stream = chosen,
                    episode = ep,
                    wifiOnly = wifiOnly
                )
                if (enqueueRes.isSuccess) queued++ else failed++
            }
            val msg = when {
                queued > 0 && failed == 0 -> "Started $queued episode download${if (queued == 1) "" else "s"}"
                queued > 0 && failed > 0 -> "Started $queued, failed $failed episode${if (failed == 1) "" else "s"}"
                else -> "No matching streams found for selected episodes"
            }
            showStatus(msg)
        }
    }

    private fun pickBatchStream(
        streams: List<StreamSource>,
        preferredQuality: String,
        normPreferredSource: String
    ): StreamSource {
        val wantAutoQ = preferredQuality.isBlank() || preferredQuality.equals("Auto", true)
        val wantAutoS = normPreferredSource.isBlank() || normPreferredSource == "auto"
        val targetHeight = when (preferredQuality.uppercase()) {
            "4K", "2160P" -> 2160
            "1440P" -> 1440
            "1080P" -> 1080
            "720P" -> 720
            "480P" -> 480
            "360P" -> 360
            else -> 0
        }
        return streams.maxByOrNull { s ->
            var score = 0
            val srcNorm = "${s.source} ${s.name}".lowercase().replace(Regex("[^a-z0-9]"), "")
            if (!wantAutoS && srcNorm.contains(normPreferredSource)) score += 1000
            if (!wantAutoQ && targetHeight > 0) {
                if (s.qualityLabel.equals(preferredQuality, ignoreCase = true) || s.quality == targetHeight) {
                    score += 500
                } else if (s.quality > 0) {
                    val diff = kotlin.math.abs(s.quality - targetHeight)
                    score += (300 - (diff / 10)).coerceAtLeast(0)
                }
            } else {
                score += (s.quality / 10).coerceAtMost(250)
            }
            if (!s.isM3u8 && !s.isDash) score += 20 // prefer direct files for reliable offline download
            score
        } ?: streams.first()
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
        val uri = android.net.Uri.fromFile(java.io.File(item.localPath)).toString()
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
        homeJob?.cancel()
        homeJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingHome = true, homeErrors = emptyList()) }
            val result = mediaRepo.loadHomeSections(providerFilter)
            val heroCandidates = buildHeroCandidates(result.sections)
            val hero = heroCandidates.firstOrNull()
                ?: result.sections.firstOrNull()?.items?.firstOrNull()

            // Build rich multi-section Home immediately from page 1
            val initialRich = buildRichHomeSections(result.sections, emptyList())

            if (initialRich.isNotEmpty() && providerFilter == "All") {
                launch(Dispatchers.IO) { store.saveCachedHomeSections(initialRich) }
            }

            _uiState.update { state ->
                val useSections = initialRich.ifEmpty {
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
            resolveHeroLogos(_uiState.value.heroItems)

            // If providers returned few sections, silently fetch page 2 & page 3 so Home feels rich and full
            val distinctCount = result.sections.flatMap { it.items }.distinctBy { it.id }.size
            if (result.sections.isNotEmpty() && (result.sections.size < 6 || distinctCount < 45)) {
                val p2 = runCatching { mediaRepo.loadCatalogPage(2, providerFilter, "All").items }.getOrDefault(emptyList())
                val p3 = if (p2.size < 30) {
                    runCatching { mediaRepo.loadCatalogPage(3, providerFilter, "All").items }.getOrDefault(emptyList())
                } else emptyList()
                val extra = (p2 + p3).distinctBy { it.id }
                if (extra.isNotEmpty()) {
                    val boosted = buildRichHomeSections(result.sections, extra)
                    if (boosted.isNotEmpty()) {
                        if (providerFilter == "All") {
                            launch(Dispatchers.IO) { store.saveCachedHomeSections(boosted) }
                        }
                        _uiState.update { st ->
                            if (st.selectedHomeProvider != providerFilter) return@update st
                            st.copy(homeSections = boosted)
                        }
                    }
                }
            }
        }
    }

    private fun buildRichHomeSections(
        rawSections: List<HomeSection>,
        extraItems: List<MediaItem>
    ): List<HomeSection> {
        if (rawSections.isEmpty() && extraItems.isEmpty()) return emptyList()
        val out = mutableListOf<HomeSection>()
        val usedTitles = mutableSetOf<String>()

        // 1. Keep every real extension section first (preserving exact feedName/feedData for View More)
        rawSections.forEach { sec ->
            if (sec.items.isNotEmpty()) {
                out.add(sec)
                usedTitles.add(sec.title.trim().lowercase())
            }
        }

        val allItems = (rawSections.flatMap { it.items } + extraItems).distinctBy { it.id }
        if (allItems.isEmpty()) return out

        fun addCurated(title: String, curatedType: String, items: List<MediaItem>, minCount: Int = 3) {
            val cleanTitle = title.trim()
            if (usedTitles.contains(cleanTitle.lowercase())) return
            val distinct = items.distinctBy { it.id }
            if (distinct.size < minCount) return
            out.add(
                HomeSection(
                    title = cleanTitle,
                    providerName = "Curated",
                    items = distinct.take(24),
                    curatedType = curatedType
                )
            )
            usedTitles.add(cleanTitle.lowercase())
        }

        // 2. Curated category & quality rails from real loaded items
        val fourKItems = allItems.filter {
            val q = "${it.quality.orEmpty()} ${it.title}".lowercase()
            q.contains("4k") || q.contains("2160") || q.contains("uhd") || q.contains("fourk")
        }
        addCurated("4K & Ultra HD", "4k", fourKItems)

        val trendingPick = allItems.drop(3).take(20).ifEmpty { allItems.take(20) }
        addCurated("Trending Now", "trending", trendingPick, minCount = 4)

        val movieItems = allItems.filter {
            it.type.contains("movie", true) || it.type.contains("film", true)
        }.sortedByDescending { it.year ?: 0 }
        addCurated("Latest Movies", "movies", movieItems)

        val seriesItems = allItems.filter {
            it.type.contains("tv", true) || it.type.contains("series", true) || it.type.contains("drama", true)
        }
        addCurated("TV Series & Shows", "series", seriesItems)

        val animeItems = allItems.filter {
            it.type.contains("anime", true) || it.type.contains("ova", true) || it.type.contains("cartoon", true)
        }
        addCurated("Anime & Animation", "anime", animeItems)

        val topRated = allItems
            .filter { (it.rating?.toDoubleOrNull() ?: 0.0) >= 5.5 }
            .sortedByDescending { it.rating?.toDoubleOrNull() ?: 0.0 }
        addCurated("Top Rated", "top_rated", topRated)

        val liveItems = allItems.filter { it.type.contains("live", true) }
        addCurated("Live TV & Channels", "live", liveItems)

        // 3. Dynamic extra slices from page 2/3 so Home always has plenty of rows to explore
        if (extraItems.isNotEmpty()) {
            val existingIds = rawSections.flatMap { it.items }.map { it.id }.toSet()
            val fresh = extraItems.filterNot { it.id in existingIds }
            addCurated("Recently Added", "recent", fresh, minCount = 4)
            if (fresh.size > 16) {
                addCurated("More to Watch", "more", fresh.drop(14), minCount = 4)
            }
            if (fresh.size > 32) {
                addCurated("Popular Picks", "popular", fresh.drop(28), minCount = 4)
            }
        }

        // 4. Dynamic top Genre / Tag rails (up to 4) strictly from real item metadata
        val tagCounts = mutableMapOf<String, MutableList<MediaItem>>()
        allItems.forEach { item ->
            item.tags.forEach { raw ->
                val t = raw.trim()
                if (t.length in 3..18 && !t.equals("movie", true) && !t.equals("tv", true) && !t.equals("hd", true)) {
                    tagCounts.getOrPut(t) { mutableListOf() }.add(item)
                }
            }
        }
        tagCounts.entries
            .filter { it.value.distinctBy { m -> m.id }.size >= 4 }
            .sortedByDescending { it.value.size }
            .take(4)
            .forEach { (tag, items) ->
                addCurated(tag, "tag:$tag", items, minCount = 4)
            }

        return out
    }

    // --- In-Home "View more" Unlimited Section Page ---

    fun openHomeSectionPage(section: HomeSection) {
        homeSectionJob?.cancel()
        val seed = section.items.distinctBy { it.id }
        _uiState.update {
            it.copy(
                activeHomeSectionPage = HomeSectionPageState(
                    section = section,
                    items = seed,
                    page = 1,
                    hasMore = true,
                    isLoadingMore = false
                )
            )
        }
        // Pre-fetch page 2 immediately in background so the first scroll feels instantaneous
        loadNextHomeSectionPage()
    }

    fun closeHomeSectionPage() {
        homeSectionJob?.cancel()
        homeSectionJob = null
        _uiState.update { it.copy(activeHomeSectionPage = null) }
    }

    fun refreshHomeSectionPage() {
        val active = _uiState.value.activeHomeSectionPage ?: return
        homeSectionJob?.cancel()
        homeSectionJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    activeHomeSectionPage = active.copy(
                        items = emptyList(),
                        page = 0,
                        hasMore = true,
                        isLoadingMore = true
                    )
                )
            }
            val p1 = mediaRepo.loadHomeSectionPage(active.section, 1, _uiState.value.selectedHomeProvider)
            _uiState.update { st ->
                val cur = st.activeHomeSectionPage ?: return@update st
                val merged = p1.items.ifEmpty { active.section.items }.distinctBy { it.id }
                st.copy(
                    activeHomeSectionPage = cur.copy(
                        items = merged,
                        page = 1,
                        hasMore = p1.hasNext,
                        isLoadingMore = false
                    )
                )
            }
        }
    }

    fun loadNextHomeSectionPage() {
        val active = _uiState.value.activeHomeSectionPage ?: return
        if (active.isLoadingMore || !active.hasMore) return
        val nextPage = (active.page + 1).coerceAtLeast(2)
        val targetSection = active.section
        val providerScope = _uiState.value.selectedHomeProvider

        homeSectionJob = viewModelScope.launch {
            _uiState.update { st ->
                val cur = st.activeHomeSectionPage ?: return@update st
                st.copy(activeHomeSectionPage = cur.copy(isLoadingMore = true))
            }
            val result = mediaRepo.loadHomeSectionPage(targetSection, nextPage, providerScope)
            _uiState.update { st ->
                val cur = st.activeHomeSectionPage ?: return@update st
                if (cur.section.title != targetSection.title || cur.section.providerName != targetSection.providerName) {
                    return@update st
                }
                val before = cur.items.size
                val merged = (cur.items + result.items).distinctBy { it.id }
                val addedNew = merged.size > before
                // Never stall on a single duplicate page — allow advancing up to the next provider page if hasNext is true
                st.copy(
                    activeHomeSectionPage = cur.copy(
                        items = merged,
                        page = nextPage,
                        hasMore = result.hasNext && (addedNew || nextPage <= 3),
                        isLoadingMore = false
                    )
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
        _uiState.update { it.copy(searchProviderFilter = provider, selectedCatalogFeed = "All") }
        val q = _uiState.value.searchQuery
        if (q.trim().length >= 2) {
            performSearch(q)
        } else {
            reloadSearchCatalog(providerFilter = provider, feedFilter = "All")
        }
    }

    fun setCatalogFeedFilter(feed: String) {
        if (_uiState.value.selectedCatalogFeed == feed && _uiState.value.catalogItems.isNotEmpty()) return
        _uiState.update { it.copy(selectedCatalogFeed = feed) }
        reloadSearchCatalog(
            providerFilter = _uiState.value.searchProviderFilter,
            feedFilter = feed
        )
    }

    fun ensureSearchCatalogLoaded() {
        val st = _uiState.value
        if (st.activeProviders.isEmpty()) return
        if (st.catalogItems.isNotEmpty() || st.isLoadingCatalog) return
        reloadSearchCatalog(
            providerFilter = st.searchProviderFilter,
            feedFilter = st.selectedCatalogFeed
        )
    }

    fun reloadSearchCatalog(
        providerFilter: String = _uiState.value.searchProviderFilter,
        feedFilter: String = _uiState.value.selectedCatalogFeed
    ) {
        catalogJob?.cancel()
        if (_uiState.value.activeProviders.isEmpty()) {
            _uiState.update {
                it.copy(
                    catalogItems = emptyList(),
                    catalogPage = 0,
                    hasMoreCatalog = false,
                    isLoadingCatalog = false,
                    isLoadingMoreCatalog = false
                )
            }
            return
        }
        // Seed instantly from homeSections only for default unfiltered view so the grid is never blank
        val seed = if ((providerFilter == "All") && (feedFilter == "All")) {
            _uiState.value.homeSections.flatMap { it.items }.distinctBy { it.id }
        } else emptyList()

        catalogJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    catalogItems = seed,
                    catalogPage = 0,
                    hasMoreCatalog = true,
                    isLoadingCatalog = seed.isEmpty(),
                    isLoadingMoreCatalog = seed.isNotEmpty()
                )
            }
            val page1 = mediaRepo.loadCatalogPage(
                page = 1,
                providerFilter = providerFilter,
                feedFilter = feedFilter
            )
            _uiState.update { st ->
                if (st.searchProviderFilter != providerFilter || st.selectedCatalogFeed != feedFilter) {
                    return@update st
                }
                val merged = (seed + page1.items).distinctBy { it.id }
                st.copy(
                    catalogItems = merged,
                    catalogFeeds = page1.availableFeeds.ifEmpty { st.catalogFeeds },
                    catalogPage = 1,
                    hasMoreCatalog = page1.hasNext,
                    isLoadingCatalog = false,
                    isLoadingMoreCatalog = false
                )
            }
        }
    }

    fun loadNextSearchCatalogPage() {
        val st = _uiState.value
        if (st.isLoadingCatalog || st.isLoadingMoreCatalog || !st.hasMoreCatalog) return
        if (st.activeProviders.isEmpty()) return
        val nextPage = (st.catalogPage + 1).coerceAtLeast(2)
        val providerFilter = st.searchProviderFilter
        val feedFilter = st.selectedCatalogFeed

        catalogJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMoreCatalog = true) }
            val result = mediaRepo.loadCatalogPage(
                page = nextPage,
                providerFilter = providerFilter,
                feedFilter = feedFilter
            )
            _uiState.update { current ->
                if (current.searchProviderFilter != providerFilter || current.selectedCatalogFeed != feedFilter) {
                    return@update current
                }
                val beforeCount = current.catalogItems.size
                val merged = (current.catalogItems + result.items).distinctBy { it.id }
                val addedNew = merged.size > beforeCount
                current.copy(
                    catalogItems = merged,
                    catalogFeeds = result.availableFeeds.ifEmpty { current.catalogFeeds },
                    catalogPage = nextPage,
                    hasMoreCatalog = result.hasNext && addedNew,
                    isLoadingMoreCatalog = false
                )
            }
        }
    }

    fun performSearch(rawQuery: String = _uiState.value.searchQuery) {
        val q = rawQuery.trim()
        if (q.isEmpty()) return
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true, searchQuery = q) }
            val results = mediaRepo.search(q, _uiState.value.searchProviderFilter)
            val recents = (listOf(q) + _uiState.value.recentSearches)
                .distinctBy { it.lowercase() }
                .take(20)
            val ts = System.currentTimeMillis()
            lastRecentSearchesUpdatedAt = ts
            withContext(Dispatchers.IO) {
                store.saveRecentSearches(recents)
                store.saveRecentSearchesUpdatedAt(ts)
            }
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
        searchJob?.cancel()
        val ts = System.currentTimeMillis()
        lastRecentSearchesUpdatedAt = ts
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                store.saveRecentSearches(emptyList())
                store.saveRecentSearchesUpdatedAt(ts)
            }
            _uiState.update {
                it.copy(
                    recentSearches = emptyList(),
                    isSearching = false,
                    statusMessage = "Search history cleared"
                )
            }
            scheduleAutoSync()
        }
    }

    fun removeRecentSearch(term: String) {
        val ts = System.currentTimeMillis()
        lastRecentSearchesUpdatedAt = ts
        viewModelScope.launch {
            val updated = _uiState.value.recentSearches.filterNot { it.equals(term, ignoreCase = true) }
            withContext(Dispatchers.IO) {
                store.saveRecentSearches(updated)
                store.saveRecentSearchesUpdatedAt(ts)
            }
            _uiState.update { it.copy(recentSearches = updated) }
            scheduleAutoSync()
        }
    }

    // --- Details, Instant Cache, Enrichment, Cast Profile & Streams ---

    private fun detailsCacheKey(providerName: String, url: String): String =
        "${providerName.trim().lowercase()}::${url.trim()}"

    private fun getCachedDetails(providerName: String, url: String): MediaDetails? =
        synchronized(detailsCache) { detailsCache[detailsCacheKey(providerName, url)] }

    private fun putCachedDetails(details: MediaDetails) {
        synchronized(detailsCache) {
            detailsCache[detailsCacheKey(details.providerName, details.url)] = details
        }
    }

    private fun mergeDetailsWithEnrichment(base: MediaDetails, enriched: MediaDetails): MediaDetails {
        val mergedCast = if (enriched.castMembers.isNotEmpty()) {
            val byName = base.castMembers.associateBy { it.name.trim().lowercase() }
            val out = linkedMapOf<String, CastMember>()
            base.castMembers.forEach { m ->
                val k = m.name.trim().lowercase()
                val e = enriched.castMembers.firstOrNull { it.name.trim().lowercase() == k }
                out[k] = m.copy(
                    imageUrl = m.imageUrl?.takeIf { it.isNotBlank() } ?: e?.imageUrl,
                    character = m.character?.takeIf { it.isNotBlank() } ?: e?.character,
                    role = m.role?.takeIf { it.isNotBlank() } ?: e?.role
                )
            }
            enriched.castMembers.forEach { e ->
                val k = e.name.trim().lowercase()
                if (k.isNotBlank() && !out.containsKey(k)) {
                    out[k] = byName[k] ?: e
                }
            }
            out.values.take(30)
        } else base.castMembers

        return base.copy(
            logoUrl = base.logoUrl?.takeIf { it.isNotBlank() } ?: enriched.logoUrl,
            backgroundUrl = when {
                !base.backgroundUrl.isNullOrBlank() && base.backgroundUrl != base.posterUrl -> base.backgroundUrl
                !enriched.backgroundUrl.isNullOrBlank() -> enriched.backgroundUrl
                else -> base.backgroundUrl ?: base.posterUrl
            },
            plot = base.plot?.takeIf { it.isNotBlank() } ?: enriched.plot,
            durationMinutes = base.durationMinutes ?: enriched.durationMinutes,
            contentRating = base.contentRating?.takeIf { it.isNotBlank() } ?: enriched.contentRating,
            rating = base.rating?.takeIf { it.isNotBlank() } ?: enriched.rating,
            year = base.year ?: enriched.year,
            tags = base.tags.ifEmpty { enriched.tags },
            cast = mergedCast.map { it.name }.ifEmpty { base.cast },
            castMembers = mergedCast,
            imdbId = base.imdbId?.takeIf { it.isNotBlank() } ?: enriched.imdbId
        )
    }

    fun openDetails(item: MediaItem) {
        detailsJob?.cancel()
        detailsEnrichJob?.cancel()
        pendingActionJob?.cancel()

        val cached = getCachedDetails(item.providerName, item.url)
        if (cached != null) {
            _uiState.update {
                it.copy(
                    selectedPreviewItem = item,
                    selectedDetails = cached,
                    isLoadingDetails = false,
                    detailsError = null,
                    streamPickerVisible = false,
                    streamError = null
                )
            }
            val needsEnrich = cached.logoUrl.isNullOrBlank() ||
                cached.castMembers.isEmpty() ||
                cached.castMembers.none { !it.imageUrl.isNullOrBlank() }
            if (needsEnrich) {
                detailsEnrichJob = viewModelScope.launch {
                    val enriched = runCatching { metadataEnricher.enrichDetails(cached) }.getOrNull() ?: return@launch
                    val merged = mergeDetailsWithEnrichment(cached, enriched)
                    putCachedDetails(merged)
                    _uiState.update { cur ->
                        val active = cur.selectedDetails
                        if (active != null && active.url == cached.url && active.providerName == cached.providerName) {
                            cur.copy(selectedDetails = mergeDetailsWithEnrichment(active, enriched))
                        } else cur
                    }
                }
            }
            return
        }

        // Instant open: seed UI with preview item immediately — zero dead Loading wall!
        val seedDetails = MediaDetails(
            title = item.title,
            url = item.url,
            providerName = item.providerName,
            type = item.type,
            posterUrl = item.posterUrl,
            backgroundUrl = item.backgroundUrl ?: item.posterUrl,
            posterHeaders = item.posterHeaders,
            year = item.year,
            rating = item.rating,
            plot = item.plot,
            tags = item.tags
        )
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

        // Run metadata enrichment (Title PNG + Cast portraits + IMDb ID) in PARALLEL with provider load()
        detailsEnrichJob = viewModelScope.launch {
            val enriched = runCatching { metadataEnricher.enrichDetails(seedDetails) }.getOrNull() ?: return@launch
            _uiState.update { cur ->
                if (cur.selectedPreviewItem?.url != item.url || cur.selectedPreviewItem.providerName != item.providerName) {
                    return@update cur
                }
                val current = cur.selectedDetails
                if (current != null) {
                    val merged = mergeDetailsWithEnrichment(current, enriched)
                    putCachedDetails(merged)
                    cur.copy(selectedDetails = merged)
                } else {
                    // Show title PNG logo & cast photos immediately even before slow provider finishes!
                    cur.copy(selectedDetails = enriched.copy(url = item.url, providerName = item.providerName))
                }
            }
        }

        detailsJob = viewModelScope.launch {
            val res = mediaRepo.loadDetails(item.url, item.providerName)
            res.onSuccess { details ->
                // Preserve artwork/rating/plot from preview item & any already-enriched logo/cast
                val cur = _uiState.value.selectedDetails?.takeIf {
                    it.url == item.url && it.providerName == item.providerName
                }
                val baseMerged = details.copy(
                    posterUrl = details.posterUrl ?: item.posterUrl,
                    backgroundUrl = when {
                        !details.backgroundUrl.isNullOrBlank() && details.backgroundUrl != details.posterUrl -> details.backgroundUrl
                        !cur?.backgroundUrl.isNullOrBlank() -> cur?.backgroundUrl
                        else -> item.backgroundUrl ?: details.posterUrl ?: item.posterUrl
                    },
                    rating = details.rating ?: item.rating,
                    year = details.year ?: item.year,
                    plot = details.plot ?: item.plot,
                    posterHeaders = details.posterHeaders.ifEmpty { item.posterHeaders }
                )
                val merged = if (cur != null) mergeDetailsWithEnrichment(baseMerged, cur) else baseMerged
                putCachedDetails(merged)
                _uiState.update {
                    it.copy(selectedDetails = merged, isLoadingDetails = false)
                }
                // Second light enrichment pass if provider returned new year/imdbId that we didn't have in seed
                val stillNeedsMeta = merged.logoUrl.isNullOrBlank() ||
                    merged.castMembers.isEmpty() ||
                    merged.castMembers.none { !it.imageUrl.isNullOrBlank() }
                if (stillNeedsMeta && detailsEnrichJob?.isActive != true) {
                    detailsEnrichJob = viewModelScope.launch {
                        val enriched = runCatching { metadataEnricher.enrichDetails(merged) }.getOrNull() ?: return@launch
                        val updated = mergeDetailsWithEnrichment(merged, enriched)
                        putCachedDetails(updated)
                        _uiState.update { st ->
                            val active = st.selectedDetails
                            if (active != null && active.url == merged.url && active.providerName == merged.providerName) {
                                st.copy(selectedDetails = mergeDetailsWithEnrichment(active, enriched))
                            } else st
                        }
                    }
                }
            }.onFailure { err ->
                // Keep enriched preview visible if we already fetched metadata; only show hard error if nothing loaded
                val hasEnriched = _uiState.value.selectedDetails?.let {
                    it.url == item.url && (!it.plot.isNullOrBlank() || it.castMembers.isNotEmpty() || !it.logoUrl.isNullOrBlank())
                } == true
                _uiState.update {
                    it.copy(
                        isLoadingDetails = false,
                        detailsError = if (hasEnriched) null else (err.message ?: "Failed to load details")
                    )
                }
                if (hasEnriched) {
                    showStatus(err.message ?: "Could not load episodes from ${item.providerName}")
                }
            }
        }
    }

    /**
     * Allows Watch Now, Choose Source, and Download to stay instantly tappable even while a
     * cold provider fetch is still finishing in the background.
     */
    fun triggerPrimaryAction(
        previewItem: MediaItem,
        downloadMode: Boolean = false,
        forcePicker: Boolean = false,
        forceLoadingOverlay: Boolean = false
    ) {
        val current = _uiState.value.selectedDetails
        val readyEp = current?.let { det ->
            val mediaId = "${det.providerName}::${det.url}"
            val cw = _uiState.value.continueWatching.firstOrNull { it.id == mediaId }
            val resumeEp = cw?.episodeData?.let { d -> det.episodes.firstOrNull { it.data == d } }
            if (det.movieDataUrl == null) resumeEp ?: det.episodes.firstOrNull() else null
        }
        val readyData = current?.let { readyEp?.data ?: it.movieDataUrl ?: it.episodes.firstOrNull()?.data }
        if (current != null && !readyData.isNullOrBlank()) {
            loadStreamsAndShowPicker(current, readyData, readyEp, downloadMode, forcePicker, forceLoadingOverlay)
            return
        }

        // Wait seamlessly for the in-flight details fetch, then launch immediately
        pendingActionJob?.cancel()
        showStatus("Preparing ${previewItem.title}…")
        pendingActionJob = viewModelScope.launch {
            detailsJob?.join()
            val det = _uiState.value.selectedDetails ?: getCachedDetails(previewItem.providerName, previewItem.url)
            if (det == null) {
                showStatus("Unable to fetch playable link from ${previewItem.providerName}")
                return@launch
            }
            val mediaId = "${det.providerName}::${det.url}"
            val cw = _uiState.value.continueWatching.firstOrNull { it.id == mediaId }
            val resumeEp = cw?.episodeData?.let { d -> det.episodes.firstOrNull { it.data == d } }
            val primaryEp = if (det.movieDataUrl == null) resumeEp ?: det.episodes.firstOrNull() else null
            val primaryData = primaryEp?.data ?: det.movieDataUrl ?: det.episodes.firstOrNull()?.data
            if (primaryData.isNullOrBlank()) {
                showStatus("No playable episodes or video link found yet")
                return@launch
            }
            loadStreamsAndShowPicker(det, primaryData, primaryEp, downloadMode, forcePicker, forceLoadingOverlay)
        }
    }

    fun openCastProfile(actor: CastMember) {
        castProfileJob?.cancel()
        val cached = metadataEnricher.getCachedCastProfile(actor.name)
        if (cached != null) {
            _uiState.update { it.copy(castProfile = cached) }
            return
        }
        _uiState.update {
            it.copy(
                castProfile = CastProfileState(
                    actor = actor,
                    isLoading = true,
                    highResImageUrl = actor.imageUrl
                )
            )
        }
        castProfileJob = viewModelScope.launch {
            val st = _uiState.value
            val localCatalog = buildList {
                st.homeSections.forEach { addAll(it.items) }
                addAll(st.myList)
                addAll(st.catalogItems)
                st.selectedDetails?.recommendations?.let { addAll(it) }
            }.distinctBy { it.id }

            val profile = metadataEnricher.fetchCastProfile(
                actor = actor,
                localCatalog = localCatalog,
                tmdbApiKey = _uiState.value.settings.tmdbApiKey,
                searchExtensions = { q -> mediaRepo.search(q) },
                onProgress = { partial ->
                    _uiState.update { cur ->
                        if (cur.castProfile?.actor?.name.equals(actor.name, ignoreCase = true)) {
                            cur.copy(castProfile = partial)
                        } else cur
                    }
                }
            )
            _uiState.update { cur ->
                if (cur.castProfile?.actor?.name.equals(actor.name, ignoreCase = true)) {
                    cur.copy(castProfile = profile)
                } else cur
            }
        }
    }

    fun dismissCastProfile() {
        castProfileJob?.cancel()
        castProfileJob = null
        castCreditJob?.cancel()
        castCreditJob = null
        _uiState.update { it.copy(castProfile = null) }
    }

    fun openCastCredit(credit: CastCredit) {
        val matched = credit.matchedItem
        if (matched != null) {
            dismissCastProfile()
            openDetails(matched)
            return
        }
        castCreditJob?.cancel()
        showStatus("Searching extensions for \"${credit.title}\"…")
        castCreditJob = viewModelScope.launch {
            val hits = runCatching { mediaRepo.search(credit.title) }.getOrDefault(emptyList())
            val normTarget = credit.title.lowercase().replace(Regex("[^a-z0-9]+"), "")
            val best = hits.firstOrNull {
                val n = it.title.lowercase().replace(Regex("[^a-z0-9]+"), "")
                n == normTarget && (credit.year == null || it.year == null || it.year == credit.year)
            } ?: hits.firstOrNull {
                val n = it.title.lowercase().replace(Regex("[^a-z0-9]+"), "")
                n == normTarget || (normTarget.isNotEmpty() && (n.contains(normTarget) || normTarget.contains(n)))
            } ?: hits.firstOrNull()

            if (best != null) {
                dismissCastProfile()
                openDetails(best)
            } else {
                showStatus("\"${credit.title}\" isn't available in your active extensions")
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
        detailsJob?.cancel()
        detailsJob = null
        detailsEnrichJob?.cancel()
        detailsEnrichJob = null
        pendingActionJob?.cancel()
        pendingActionJob = null
        streamPickerJob?.cancel()
        streamPickerJob = null
        _uiState.update {
            it.copy(
                selectedPreviewItem = null,
                selectedDetails = null,
                isLoadingDetails = false,
                detailsError = null,
                streamPickerVisible = false,
                isLoadingStreams = false
            )
        }
    }

    fun clearPendingExternalStream() {
        _uiState.update { it.copy(pendingExternalStream = null) }
    }

    fun cancelDirectPlay() {
        directPlayJob?.cancel()
        directPlayJob = null
        _uiState.update { it.copy(directPlayStatus = null, directPlayOverlay = null) }
    }

    fun enableDirectPlaySourceSelection() {
        val current = _uiState.value.directPlayOverlay ?: return
        if (current.manualSelectionMode) return
        _uiState.update { st ->
            val ov = st.directPlayOverlay ?: return@update st
            st.copy(
                directPlayOverlay = ov.copy(
                    manualSelectionMode = true,
                    statusText = if (ov.streams.isEmpty()) "Finding all available sources…"
                    else "${ov.streams.size} source${if (ov.streams.size == 1) "" else "s"} ready — tap one to play"
                )
            )
        }
        // If the initial fast fetch already completed or only returned 0-1 links, trigger a full scan
        val latest = _uiState.value.directPlayOverlay ?: return
        if ((!latest.isFetching || latest.streams.size <= 1) && latest.episodeData.isNotBlank()) {
            scanAllDirectPlaySources(latest)
        }
    }

    fun refreshDirectPlaySources() {
        val current = _uiState.value.directPlayOverlay ?: return
        if (current.episodeData.isBlank()) return
        _uiState.update { st ->
            val ov = st.directPlayOverlay ?: return@update st
            st.copy(directPlayOverlay = ov.copy(manualSelectionMode = true, isFetching = true, statusText = "Scanning all sources…"))
        }
        scanAllDirectPlaySources(current)
    }

    private fun scanAllDirectPlaySources(base: DirectPlayOverlayState) {
        directPlayJob?.cancel()
        directPlayJob = viewModelScope.launch {
            val res = mediaRepo.loadLinks(
                data = base.episodeData,
                providerName = base.providerName,
                fastMode = false,
                preferredSourceKey = base.lockedSourceKey,
                onStreamFound = { stream ->
                    appendLiveDirectPlayStream(stream, base.mediaId, base.episodeData)
                },
                onSubtitleFound = { sub ->
                    appendLiveDirectPlaySubtitle(sub, base.mediaId, base.episodeData)
                }
            )
            res.onSuccess { (streams, subs) ->
                val sorted = sortByPreferredQuality(streams)
                _uiState.update { st ->
                    val ov = st.directPlayOverlay ?: return@update st
                    if (ov.mediaId != base.mediaId || ov.episodeData != base.episodeData) return@update st
                    val merged = (ov.streams + sorted)
                        .distinctBy { it.url }
                    val ordered = sortByPreferredQuality(merged)
                    st.copy(
                        directPlayOverlay = ov.copy(
                            streams = ordered,
                            subtitles = (ov.subtitles + subs).distinctBy { it.url },
                            isFetching = false,
                            statusText = if (ordered.isEmpty()) "No playable sources found"
                            else "${ordered.size} source${if (ordered.size == 1) "" else "s"} ready — tap one to play"
                        )
                    )
                }
            }.onFailure { err ->
                _uiState.update { st ->
                    val ov = st.directPlayOverlay ?: return@update st
                    if (ov.mediaId != base.mediaId || ov.episodeData != base.episodeData) return@update st
                    st.copy(
                        directPlayOverlay = ov.copy(
                            isFetching = false,
                            statusText = err.message ?: "Failed to scan sources"
                        )
                    )
                }
            }
        }
    }

    private fun appendLiveDirectPlayStream(
        stream: StreamSource,
        expectedMediaId: String? = null,
        expectedEpisodeData: String? = null
    ) {
        _uiState.update { st ->
            val ov = st.directPlayOverlay ?: return@update st
            if (expectedMediaId != null && ov.mediaId != expectedMediaId) return@update st
            if (expectedEpisodeData != null && expectedEpisodeData.isNotBlank() &&
                ov.episodeData.isNotBlank() && ov.episodeData != expectedEpisodeData
            ) return@update st
            if (ov.streams.any { it.url == stream.url }) return@update st
            val updated = sortByPreferredQuality(ov.streams + stream)
            val label = if (ov.manualSelectionMode) {
                "${updated.size} source${if (updated.size == 1) "" else "s"} ready"
            } else {
                "Found ${stream.source.ifBlank { stream.name }} (${stream.qualityLabel})…"
            }
            st.copy(
                directPlayOverlay = ov.copy(
                    streams = updated,
                    statusText = label
                )
            )
        }
        // Probe real Content-Length size asynchronously for direct video links without embedded size
        if (stream.sizeLabel.isNullOrBlank() && !stream.isM3u8 && !stream.isDash) {
            viewModelScope.launch {
                val probed = mediaRepo.probeStreamSize(stream, app.httpClient) ?: return@launch
                _uiState.update { st ->
                    val ov = st.directPlayOverlay ?: return@update st
                    if (expectedMediaId != null && ov.mediaId != expectedMediaId) return@update st
                    val nextList = ov.streams.map { s ->
                        if (s.url == stream.url) s.copy(sizeLabel = probed.first, sizeBytes = probed.second) else s
                    }
                    st.copy(directPlayOverlay = ov.copy(streams = nextList))
                }
            }
        }
    }

    private fun appendLiveDirectPlaySubtitle(
        sub: SubtitleItem,
        expectedMediaId: String? = null,
        expectedEpisodeData: String? = null
    ) {
        _uiState.update { st ->
            val ov = st.directPlayOverlay
            val updatedOv = if (ov != null &&
                (expectedMediaId == null || ov.mediaId == expectedMediaId) &&
                (expectedEpisodeData.isNullOrBlank() || ov.episodeData.isBlank() || ov.episodeData == expectedEpisodeData) &&
                ov.subtitles.none { it.url == sub.url }
            ) ov.copy(subtitles = ov.subtitles + sub) else ov

            val req = st.playerRequest
            val updatedReq = if (req != null &&
                (expectedMediaId == null || req.mediaId == expectedMediaId) &&
                req.preloadedSubtitles.none { it.url == sub.url }
            ) req.copy(preloadedSubtitles = req.preloadedSubtitles + sub) else req

            st.copy(directPlayOverlay = updatedOv, playerRequest = updatedReq)
        }
    }

    private fun fetchDirectPlayLogoAsync(mediaId: String, title: String, type: String, year: Int? = null, url: String = "", providerName: String = "") {
        val cachedLogo = _uiState.value.heroLogoUrls[mediaId]
        if (!cachedLogo.isNullOrBlank()) {
            _uiState.update { st ->
                val ov = st.directPlayOverlay
                val nextOv = if (ov != null && ov.mediaId == mediaId && ov.logoUrl.isNullOrBlank()) ov.copy(logoUrl = cachedLogo) else ov
                val req = st.playerRequest
                val nextReq = if (req != null && req.mediaId == mediaId && req.logoUrl.isNullOrBlank()) req.copy(logoUrl = cachedLogo) else req
                st.copy(directPlayOverlay = nextOv, playerRequest = nextReq)
            }
            return
        }
        viewModelScope.launch {
            val item = MediaItem(title = title, url = url, providerName = providerName, type = type, year = year)
            val resolved = runCatching { metadataEnricher.resolveLogoUrl(item) }.getOrNull()?.takeIf { it.isNotBlank() } ?: return@launch
            _uiState.update { st ->
                val nextLogos = st.heroLogoUrls + (mediaId to resolved)
                val ov = st.directPlayOverlay
                val nextOv = if (ov != null && ov.mediaId == mediaId) ov.copy(logoUrl = resolved) else ov
                val req = st.playerRequest
                val nextReq = if (req != null && req.mediaId == mediaId && req.logoUrl.isNullOrBlank()) req.copy(logoUrl = resolved) else req
                st.copy(heroLogoUrls = nextLogos, directPlayOverlay = nextOv, playerRequest = nextReq)
            }
        }
    }

    fun selectDirectPlayStream(stream: StreamSource) {
        val ov = _uiState.value.directPlayOverlay ?: return
        directPlayJob?.cancel()
        directPlayJob = null
        val key = canonicalSourceKey(stream)
        val host = com.scold.app.data.store.SelectedSourceTempStore.extractHostGroup("${stream.source} ${stream.name}")
        if (key.isNotBlank()) {
            val nextSources = _uiState.value.mediaSources + (ov.mediaId to key)
            _uiState.update { it.copy(mediaSources = nextSources) }
            viewModelScope.launch(Dispatchers.IO) {
                store.saveMediaSources(nextSources)
                tempStore.saveSourceSelection(
                    mediaId = ov.mediaId,
                    title = ov.title,
                    providerName = ov.providerName,
                    type = ov.type,
                    stream = stream,
                    canonicalKey = key,
                    hostGroup = host,
                    episodeData = ov.episodeData,
                    season = ov.season,
                    episode = ov.episodeNum,
                    episodeLabel = ov.subtitle,
                    positionMs = ov.resumePositionMs,
                    durationMs = ov.durationMs,
                    hasWatchedOnce = true
                )
            }
        }
        val ordered = listOf(stream) + ov.streams.filterNot { it.url == stream.url }
        _uiState.update { it.copy(directPlayStatus = null, directPlayOverlay = null) }

        val savedRec = tempStore.get(ov.mediaId)
        val details = ov.details
        if (details != null) {
            launchPlayerWithStream(
                details = details,
                selectedStream = stream,
                allStreams = ordered,
                subtitles = ov.subtitles,
                episode = ov.episode,
                resumePositionMs = ov.resumePositionMs,
                lockedSourceKey = key,
                saveSourceToTemp = true
            )
            return
        }

        if (_uiState.value.settings.defaultPlayer == "External" && !stream.url.startsWith("file://")) {
            val fullTitle = if (ov.subtitle.isNotBlank()) "${ov.title} • ${ov.subtitle}" else ov.title
            _uiState.update { it.copy(pendingExternalStream = stream to fullTitle) }
            return
        }

        val launchReq = PlayerLaunchRequest(
            mediaId = ov.mediaId,
            title = ov.title,
            subtitle = ov.subtitle,
            mediaUrl = ov.mediaUrl,
            providerName = ov.providerName,
            posterUrl = ov.posterUrl,
            backgroundUrl = ov.backgroundUrl,
            logoUrl = ov.logoUrl ?: ov.details?.logoUrl ?: _uiState.value.heroLogoUrls[ov.mediaId],
            type = ov.type,
            episodeData = ov.episodeData,
            season = ov.season,
            episode = ov.episodeNum,
            startPositionMs = ov.resumePositionMs,
            preloadedStreams = ordered,
            preloadedSubtitles = ov.subtitles,
            selectedSourceKey = key,
            savedSubtitleLang = savedRec?.subtitleLang,
            savedPlaybackSpeed = savedRec?.playbackSpeed,
            savedResizeMode = savedRec?.resizeMode
        )
        _uiState.update { it.copy(playerRequest = launchReq) }

        // Enrich series episode list & logo/rating in background when opened from Continue Watching
        if (!ov.type.contains("Movie", ignoreCase = true)) {
            viewModelScope.launch {
                mediaRepo.loadDetails(ov.mediaUrl, ov.providerName).onSuccess { det ->
                    val idx = det.episodes.indexOfFirst { it.data == ov.episodeData }
                    val nx = if (idx in 0 until det.episodes.lastIndex) det.episodes[idx + 1] else null
                    _uiState.update { st ->
                        val active = st.playerRequest ?: return@update st
                        if (active.mediaId != ov.mediaId || active.episodeData != ov.episodeData) return@update st
                        st.copy(
                            playerRequest = active.copy(
                                allEpisodes = det.episodes.ifEmpty { active.allEpisodes },
                                nextEpisode = nx ?: active.nextEpisode,
                                logoUrl = det.logoUrl ?: active.logoUrl,
                                contentRating = det.contentRating ?: active.contentRating
                            )
                        )
                    }
                }
            }
        }
    }

    private fun canonicalSourceKey(stream: StreamSource): String =
        com.scold.app.data.store.SelectedSourceTempStore.canonicalSourceKey(stream)

    private fun findMatchingStream(
        sortedStreams: List<StreamSource>,
        savedKey: String,
        targetHost: String = "",
        targetQuality: Int = 0
    ): StreamSource? =
        com.scold.app.data.store.SelectedSourceTempStore.findBestMatch(
            streams = sortedStreams,
            targetKey = savedKey,
            targetHost = targetHost,
            targetQuality = targetQuality
        )

    private fun resolveStickySourceKey(
        mediaId: String,
        explicitKey: String? = null,
        cwItem: ContinueWatchingItem? = null,
        isEpisodeChange: Boolean = false
    ): String? {
        val st = _uiState.value
        val tempRec = tempStore.get(mediaId)
        val fromTemp = tempRec?.canonicalSourceKey?.takeIf { it.isNotBlank() }
        val fromMap = st.mediaSources[mediaId]?.takeIf { it.isNotBlank() }
        val fromCw = cwItem?.lastSourceKey?.takeIf { it.isNotBlank() }
        val fromExplicit = explicitKey?.takeIf { it.isNotBlank() }
        if (isEpisodeChange && !st.settings.stickySourceAcrossEpisodes) {
            return null
        }
        // Strictly prefer per-title saved source (temp file -> memory map -> Continue Watching -> explicit).
        // Never pollute unrelated shows with another show's host!
        return fromTemp ?: fromMap ?: fromCw ?: fromExplicit
    }

    fun rememberSourceChoice(
        mediaId: String,
        stream: StreamSource,
        title: String = "",
        providerName: String = "",
        type: String = "",
        episodeData: String? = null,
        season: Int? = null,
        episode: Int? = null,
        episodeLabel: String? = null
    ) {
        val key = canonicalSourceKey(stream)
        if (key.isBlank()) return
        val host = com.scold.app.data.store.SelectedSourceTempStore.extractHostGroup("${stream.source} ${stream.name}")
        val updatedMap = _uiState.value.mediaSources + (mediaId to key)
        val prevCw = _uiState.value.continueWatching
        val updatedCw = prevCw.map { cw ->
            if (cw.id == mediaId) cw.copy(lastSourceKey = key) else cw
        }
        val cwChanged = updatedCw != prevCw

        _uiState.update { st ->
            st.copy(
                mediaSources = updatedMap,
                continueWatching = updatedCw,
                playerRequest = st.playerRequest?.let { req ->
                    if (req.mediaId == mediaId) req.copy(selectedSourceKey = key) else req
                }
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            store.saveMediaSources(updatedMap)
            if (cwChanged) {
                store.saveContinueWatching(updatedCw)
            }
            val existing = tempStore.get(mediaId)
            val req = _uiState.value.playerRequest?.takeIf { it.mediaId == mediaId }
            tempStore.saveSourceSelection(
                mediaId = mediaId,
                title = title.ifBlank { req?.title ?: existing?.title.orEmpty() },
                providerName = providerName.ifBlank { req?.providerName ?: existing?.providerName.orEmpty() },
                type = type.ifBlank { req?.type ?: existing?.type ?: "Movie" },
                stream = stream,
                canonicalKey = key,
                hostGroup = host,
                episodeData = episodeData ?: req?.episodeData,
                season = season ?: req?.season,
                episode = episode ?: req?.episode,
                episodeLabel = episodeLabel ?: req?.subtitle,
                hasWatchedOnce = true
            )
        }
        scheduleAutoSync()
    }

    fun onPlayerSourceSelected(request: PlayerLaunchRequest, stream: StreamSource) {
        rememberSourceChoice(
            mediaId = request.mediaId,
            stream = stream,
            title = request.title,
            providerName = request.providerName,
            type = request.type,
            episodeData = request.episodeData,
            season = request.season,
            episode = request.episode,
            episodeLabel = request.subtitle
        )
        showStatus("Saved source: ${canonicalSourceKey(stream)} (${stream.qualityLabel})")
    }

    fun savePlayerTrackPrefs(
        mediaId: String,
        subtitleLang: String? = null,
        subtitleUrl: String? = null,
        clearSubtitle: Boolean = false,
        audioLabel: String? = null,
        playbackSpeed: Float? = null,
        resizeMode: Int? = null
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            tempStore.updateTrackPreferences(
                mediaId = mediaId,
                subtitleLang = subtitleLang,
                subtitleUrl = subtitleUrl,
                clearSubtitle = clearSubtitle,
                audioLabel = audioLabel,
                playbackSpeed = playbackSpeed,
                resizeMode = resizeMode
            )
        }
    }

    fun resetPreferredSource() {
        val updatedSettings = _uiState.value.settings.copy(preferredSourceKey = "")
        _uiState.update {
            it.copy(
                settings = updatedSettings,
                mediaSources = emptyMap(),
                statusMessage = "Preferred source reset to Auto (Best)"
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            store.saveSettings(updatedSettings)
            store.saveMediaSources(emptyMap())
            tempStore.clear()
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
            else -> {
                // Fast best: prefer highest quality, then HLS/direct for fastest startup
                return streams.sortedWith(
                    compareByDescending<StreamSource> { it.quality }
                        .thenByDescending { it.isM3u8 }
                        .thenBy { it.isDash }
                )
            }
        }
        return streams.sortedWith(
            compareBy<StreamSource> { kotlin.math.abs((if (it.quality > 0) it.quality else targetQ) - targetQ) }
                .thenByDescending { it.quality }
                .thenByDescending { it.isM3u8 }
                .thenBy { it.isDash }
        )
    }

    fun loadStreamsAndShowPicker(
        details: MediaDetails,
        data: String,
        episode: EpisodeItem? = null,
        downloadMode: Boolean = false,
        forcePicker: Boolean = false,
        forceLoadingOverlay: Boolean = false
    ) {
        val isSeries = episode != null || details.episodes.isNotEmpty()
        val shouldDirectPlay = forceLoadingOverlay || (!downloadMode && !forcePicker && (
            (!isSeries && _uiState.value.settings.directPlayMovies) ||
                (isSeries && _uiState.value.settings.directPlaySeries)
            ))

        if (shouldDirectPlay) {
            directPlayMedia(details, data, episode, forceLoadingOverlay = forceLoadingOverlay)
            return
        }

        streamPickerJob?.cancel()
        streamPickerJob = viewModelScope.launch {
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
            val res = mediaRepo.loadLinks(
                data = data,
                providerName = details.providerName,
                fastMode = false,
                onStreamFound = { stream ->
                    _uiState.update { cur ->
                        if (cur.pendingEpisodeData != data) return@update cur
                        if (cur.foundStreams.any { it.url == stream.url }) return@update cur
                        cur.copy(
                            foundStreams = sortByPreferredQuality(cur.foundStreams + stream)
                        )
                    }
                },
                onSubtitleFound = { sub ->
                    _uiState.update { cur ->
                        if (cur.pendingEpisodeData != data) return@update cur
                        if (cur.foundSubtitles.any { it.url == sub.url }) return@update cur
                        cur.copy(foundSubtitles = cur.foundSubtitles + sub)
                    }
                }
            )
            res.onSuccess { (streams, subtitles) ->
                val sorted = sortByPreferredQuality(streams)
                _uiState.update { cur ->
                    if (cur.pendingEpisodeData != data) return@update cur
                    cur.copy(
                        isLoadingStreams = false,
                        foundStreams = sorted,
                        foundSubtitles = subtitles,
                        streamError = if (sorted.isEmpty()) "No playable streams found from ${details.providerName}" else null
                    )
                }
            }.onFailure { err ->
                _uiState.update { cur ->
                    if (cur.pendingEpisodeData != data) return@update cur
                    cur.copy(
                        isLoadingStreams = false,
                        streamError = err.message ?: "Failed to extract streams"
                    )
                }
            }
        }
    }

    private fun directPlayMedia(
        details: MediaDetails,
        data: String,
        episode: EpisodeItem? = null,
        forceLoadingOverlay: Boolean = false
    ) {
        directPlayJob?.cancel()
        val mediaId = "${details.providerName}::${details.url}"
        val resumeItem = if (_uiState.value.settings.resumePlayback) {
            _uiState.value.continueWatching.firstOrNull {
                it.id == mediaId && (episode == null || it.episodeData == episode.data)
            }
        } else null
        val tempRec = tempStore.get(mediaId)
        val stickyKey = resolveStickySourceKey(
            mediaId = mediaId,
            cwItem = resumeItem,
            isEpisodeChange = episode != null && (tempRec != null || _uiState.value.mediaSources.containsKey(mediaId))
        )
        val targetHost = tempRec?.hostGroup.orEmpty()
        val targetQuality = tempRec?.quality ?: 0
        // Always open the landscape loading screen directly when resuming or playing a movie (or first watch / long press)
        val isFirstWatch = stickyKey == null && (tempRec == null || !tempRec.hasWatchedOnce)
        val showLoadingOverlay = forceLoadingOverlay || isFirstWatch || resumeItem != null || episode == null
        val label = if (episode != null) "S${episode.season} E${episode.episode} • ${episode.name}" else details.title

        directPlayJob = viewModelScope.launch {
            val initialStatus = if (stickyKey != null) {
                "Connecting to $stickyKey…"
            } else {
                "Finding best source…"
            }
            if (showLoadingOverlay) {
                _uiState.update {
                    it.copy(
                        directPlayStatus = null,
                        directPlayOverlay = DirectPlayOverlayState(
                            mediaId = mediaId,
                            title = details.title,
                            subtitle = if (episode != null) label else details.type,
                            mediaUrl = details.url,
                            providerName = details.providerName,
                            posterUrl = details.posterUrl,
                            backgroundUrl = details.backgroundUrl ?: details.posterUrl,
                            logoUrl = details.logoUrl ?: _uiState.value.heroLogoUrls[mediaId],
                            type = details.type,
                            episodeData = data,
                            season = episode?.season,
                            episodeNum = episode?.episode,
                            episode = episode,
                            details = details,
                            resumePositionMs = resumeItem?.positionMs ?: 0L,
                            durationMs = resumeItem?.durationMs ?: 0L,
                            lockedSourceKey = stickyKey,
                            preferredQuality = _uiState.value.settings.preferredQuality,
                            statusText = initialStatus,
                            isFetching = true
                        )
                    )
                }
            } else {
                showStatus("Playing via ${stickyKey ?: "saved source"}…")
            }

            val res = mediaRepo.loadLinks(
                data = data,
                providerName = details.providerName,
                fastMode = _uiState.value.settings.fastStreamSelection,
                preferredSourceKey = stickyKey,
                onStreamFound = { stream ->
                    if (showLoadingOverlay) appendLiveDirectPlayStream(stream, mediaId, data)
                },
                onSubtitleFound = { sub ->
                    appendLiveDirectPlaySubtitle(sub, mediaId, data)
                }
            )

            // If user opened "Select Source" while fetching, keep overlay open for manual choice
            val activeOv = _uiState.value.directPlayOverlay
            if (activeOv?.manualSelectionMode == true && activeOv.mediaId == mediaId && activeOv.episodeData == data) {
                res.onSuccess { (streams, subs) ->
                    val merged = sortByPreferredQuality((activeOv.streams + streams).distinctBy { it.url })
                    _uiState.update { st ->
                        val ov = st.directPlayOverlay ?: return@update st
                        if (ov.mediaId != mediaId || ov.episodeData != data) return@update st
                        st.copy(
                            directPlayOverlay = ov.copy(
                                streams = merged,
                                subtitles = (ov.subtitles + subs).distinctBy { it.url },
                                isFetching = false,
                                statusText = if (merged.isEmpty()) "No playable sources found"
                                else "${merged.size} source${if (merged.size == 1) "" else "s"} ready"
                            )
                        )
                    }
                }.onFailure { err ->
                    _uiState.update { st ->
                        val ov = st.directPlayOverlay ?: return@update st
                        if (ov.mediaId != mediaId || ov.episodeData != data) return@update st
                        st.copy(
                            directPlayOverlay = ov.copy(
                                isFetching = false,
                                statusText = err.message ?: "Failed to load sources"
                            )
                        )
                    }
                }
                return@launch
            }

            _uiState.update { st ->
                val ov = st.directPlayOverlay
                if (ov != null && (ov.mediaId != mediaId || ov.episodeData != data)) st
                else st.copy(directPlayStatus = null, directPlayOverlay = null)
            }

            res.onSuccess { (streams, subs) ->
                val sorted = sortByPreferredQuality(streams)
                if (sorted.isEmpty()) {
                    _uiState.update {
                        it.copy(
                            sourceUnavailablePrompt = SourceUnavailablePrompt(
                                title = details.title,
                                missingSource = stickyKey ?: "Any playable source",
                                message = "No playable streams were found for $label from ${details.providerName}.",
                                availableStreams = emptyList(),
                                details = details,
                                episode = episode,
                                mediaId = mediaId,
                                mediaUrl = details.url,
                                providerName = details.providerName,
                                posterUrl = details.posterUrl,
                                backgroundUrl = details.backgroundUrl,
                                type = details.type,
                                episodeData = data,
                                season = episode?.season,
                                episodeNum = episode?.episode,
                                subtitleLabel = if (episode != null) label else ""
                            )
                        )
                    }
                    return@onSuccess
                }

                if (stickyKey != null) {
                    val match = findMatchingStream(sorted, stickyKey, targetHost, targetQuality)
                    if (match != null) {
                        launchPlayerWithStream(
                            details = details,
                            selectedStream = match,
                            allStreams = sorted,
                            subtitles = subs,
                            episode = episode,
                            resumePositionMs = resumeItem?.positionMs ?: 0L,
                            lockedSourceKey = stickyKey,
                            saveSourceToTemp = false
                        )
                    } else if (_uiState.value.settings.sourceUnavailableBehavior == "Popup") {
                        _uiState.update {
                            it.copy(
                                foundStreams = sorted,
                                foundSubtitles = subs,
                                sourceUnavailablePrompt = SourceUnavailablePrompt(
                                    title = details.title,
                                    missingSource = stickyKey,
                                    message = "\"$stickyKey\" is not available for $label right now. Would you like to switch source or play the best available?",
                                    availableStreams = sorted,
                                    availableSubtitles = subs,
                                    details = details,
                                    episode = episode,
                                    resumePositionMs = resumeItem?.positionMs ?: 0L,
                                    mediaId = mediaId,
                                    mediaUrl = details.url,
                                    providerName = details.providerName,
                                    posterUrl = details.posterUrl,
                                    backgroundUrl = details.backgroundUrl,
                                    type = details.type,
                                    episodeData = data,
                                    season = episode?.season,
                                    episodeNum = episode?.episode,
                                    subtitleLabel = if (episode != null) label else ""
                                )
                            )
                        }
                    } else {
                        val best = sorted.first()
                        showStatus("\"$stickyKey\" unavailable — playing ${canonicalSourceKey(best)}")
                        // Keep the user's saved stickyKey intact instead of overwriting it with a temporary fallback!
                        launchPlayerWithStream(
                            details = details,
                            selectedStream = best,
                            allStreams = sorted,
                            subtitles = subs,
                            episode = episode,
                            resumePositionMs = resumeItem?.positionMs ?: 0L,
                            lockedSourceKey = stickyKey,
                            saveSourceToTemp = false
                        )
                    }
                } else {
                    val best = sorted.first()
                    launchPlayerWithStream(
                        details = details,
                        selectedStream = best,
                        allStreams = sorted,
                        subtitles = subs,
                        episode = episode,
                        resumePositionMs = resumeItem?.positionMs ?: 0L,
                        lockedSourceKey = canonicalSourceKey(best),
                        saveSourceToTemp = true
                    )
                }
            }.onFailure { err ->
                showStatus("Failed to load streams: ${err.message}")
            }
        }
    }

    fun resumeContinueWatchingDirect(cw: ContinueWatchingItem) {
        if (!_uiState.value.settings.directPlayContinueWatching) {
            openDetailsByRef(cw.url, cw.providerName)
            return
        }
        directPlayJob?.cancel()
        val tempRec = tempStore.get(cw.id)
        val stickyKey = resolveStickySourceKey(
            mediaId = cw.id,
            cwItem = cw,
            isEpisodeChange = false
        )
        val targetHost = tempRec?.hostGroup.orEmpty()
        val targetQuality = tempRec?.quality ?: 0
        // Always open the landscape loading screen immediately on Keep Watching / Resume click, then load
        val showLoadingOverlay = true

        directPlayJob = viewModelScope.launch {
            if (showLoadingOverlay) {
                val initialStatus = "Resuming playback…"
                fetchDirectPlayLogoAsync(cw.id, cw.title, cw.type, url = cw.url, providerName = cw.providerName)
                _uiState.update {
                    it.copy(
                        directPlayStatus = null,
                        directPlayOverlay = DirectPlayOverlayState(
                            mediaId = cw.id,
                            title = cw.title,
                            subtitle = cw.episodeLabel?.takeIf { s -> s.isNotBlank() } ?: cw.type,
                            mediaUrl = cw.url,
                            providerName = cw.providerName,
                            posterUrl = cw.posterUrl,
                            backgroundUrl = cw.backgroundUrl ?: cw.posterUrl,
                            logoUrl = _uiState.value.heroLogoUrls[cw.id],
                            type = cw.type,
                            episodeData = cw.episodeData.orEmpty(),
                            season = cw.season,
                            episodeNum = cw.episode,
                            resumePositionMs = cw.positionMs,
                            durationMs = cw.durationMs,
                            lockedSourceKey = stickyKey,
                            preferredQuality = _uiState.value.settings.preferredQuality,
                            statusText = initialStatus,
                            isFetching = true
                        )
                    )
                }
            } else {
                showStatus("Resuming via ${stickyKey ?: "saved source"}…")
            }

            var targetData = cw.episodeData?.takeIf { it.isNotBlank() }
                ?: tempRec?.lastEpisodeData?.takeIf { it.isNotBlank() }
            var loadedDetails: MediaDetails? = null
            if (targetData == null) {
                val detRes = mediaRepo.loadDetails(cw.url, cw.providerName)
                loadedDetails = detRes.getOrNull()
                targetData = loadedDetails?.movieDataUrl
                    ?: loadedDetails?.episodes?.firstOrNull {
                        it.season == cw.season && it.episode == cw.episode
                    }?.data
                    ?: loadedDetails?.episodes?.firstOrNull()?.data
                if (showLoadingOverlay && (loadedDetails != null || !targetData.isNullOrBlank())) {
                    _uiState.update { st ->
                        val ov = st.directPlayOverlay ?: return@update st
                        st.copy(
                            directPlayOverlay = ov.copy(
                                details = loadedDetails ?: ov.details,
                                episodeData = targetData ?: ov.episodeData,
                                backgroundUrl = loadedDetails?.backgroundUrl ?: ov.backgroundUrl,
                                posterUrl = loadedDetails?.posterUrl ?: ov.posterUrl
                            )
                        )
                    }
                }
            }

            if (targetData.isNullOrBlank()) {
                _uiState.update { it.copy(directPlayStatus = null, directPlayOverlay = null) }
                openDetailsByRef(cw.url, cw.providerName)
                return@launch
            }

            val res = mediaRepo.loadLinks(
                data = targetData,
                providerName = cw.providerName,
                fastMode = _uiState.value.settings.fastStreamSelection,
                preferredSourceKey = stickyKey,
                onStreamFound = { stream ->
                    if (showLoadingOverlay) appendLiveDirectPlayStream(stream, cw.id, targetData)
                },
                onSubtitleFound = { sub ->
                    if (showLoadingOverlay) appendLiveDirectPlaySubtitle(sub, cw.id, targetData)
                }
            )

            // If user opened "Select Source" while fetching, keep overlay open for manual choice
            val activeOv = _uiState.value.directPlayOverlay
            if (activeOv?.manualSelectionMode == true && activeOv.mediaId == cw.id && activeOv.episodeData == targetData) {
                res.onSuccess { (streams, subs) ->
                    val merged = sortByPreferredQuality((activeOv.streams + streams).distinctBy { it.url })
                    _uiState.update { st ->
                        val ov = st.directPlayOverlay ?: return@update st
                        if (ov.mediaId != cw.id || ov.episodeData != targetData) return@update st
                        st.copy(
                            directPlayOverlay = ov.copy(
                                streams = merged,
                                subtitles = (ov.subtitles + subs).distinctBy { it.url },
                                isFetching = false,
                                statusText = if (merged.isEmpty()) "No playable sources found"
                                else "${merged.size} source${if (merged.size == 1) "" else "s"} ready"
                            )
                        )
                    }
                }.onFailure { err ->
                    _uiState.update { st ->
                        val ov = st.directPlayOverlay ?: return@update st
                        if (ov.mediaId != cw.id || ov.episodeData != targetData) return@update st
                        st.copy(
                            directPlayOverlay = ov.copy(
                                isFetching = false,
                                statusText = err.message ?: "Failed to load sources"
                            )
                        )
                    }
                }
                return@launch
            }

            _uiState.update { st ->
                val ov = st.directPlayOverlay
                if (ov != null && (ov.mediaId != cw.id || ov.episodeData != targetData)) st
                else st.copy(directPlayStatus = null, directPlayOverlay = null)
            }

            res.onSuccess { (streams, subs) ->
                val sorted = sortByPreferredQuality(streams)
                if (sorted.isEmpty()) {
                    _uiState.update {
                        it.copy(
                            sourceUnavailablePrompt = SourceUnavailablePrompt(
                                title = cw.title,
                                missingSource = stickyKey ?: "Any playable source",
                                message = "No playable streams were found to resume ${cw.title}.",
                                availableStreams = emptyList(),
                                details = loadedDetails,
                                resumePositionMs = cw.positionMs,
                                mediaId = cw.id,
                                mediaUrl = cw.url,
                                providerName = cw.providerName,
                                posterUrl = cw.posterUrl,
                                backgroundUrl = cw.backgroundUrl,
                                type = cw.type,
                                episodeData = targetData,
                                season = cw.season,
                                episodeNum = cw.episode,
                                subtitleLabel = cw.episodeLabel.orEmpty()
                            )
                        )
                    }
                    return@onSuccess
                }

                val match = if (stickyKey != null) {
                    findMatchingStream(sorted, stickyKey, targetHost, targetQuality)
                } else null
                if (stickyKey != null && match == null && _uiState.value.settings.sourceUnavailableBehavior == "Popup") {
                    _uiState.update {
                        it.copy(
                            foundStreams = sorted,
                            foundSubtitles = subs,
                            sourceUnavailablePrompt = SourceUnavailablePrompt(
                                title = cw.title,
                                missingSource = stickyKey,
                                message = "\"$stickyKey\" is not available for ${cw.title} right now. Switch source or play the best available?",
                                availableStreams = sorted,
                                availableSubtitles = subs,
                                details = loadedDetails,
                                resumePositionMs = cw.positionMs,
                                mediaId = cw.id,
                                mediaUrl = cw.url,
                                providerName = cw.providerName,
                                posterUrl = cw.posterUrl,
                                backgroundUrl = cw.backgroundUrl,
                                type = cw.type,
                                episodeData = targetData,
                                season = cw.season,
                                episodeNum = cw.episode,
                                subtitleLabel = cw.episodeLabel.orEmpty()
                            )
                        )
                    }
                    return@onSuccess
                }

                val chosen = match ?: sorted.first()
                if (stickyKey != null && match == null) {
                    showStatus("\"$stickyKey\" unavailable — playing ${canonicalSourceKey(chosen)}")
                }
                if (_uiState.value.settings.defaultPlayer == "External" &&
                    !chosen.url.startsWith("file://")
                ) {
                    val fullTitle = if (!cw.episodeLabel.isNullOrBlank()) "${cw.title} • ${cw.episodeLabel}" else cw.title
                    _uiState.update { it.copy(pendingExternalStream = chosen to fullTitle) }
                    return@onSuccess
                }
                val reordered = listOf(chosen) + sorted.filterNot { it.url == chosen.url }
                val epList = loadedDetails?.episodes.orEmpty()
                val epIdx = epList.indexOfFirst { it.data == targetData }
                val nextEp = if (epIdx in 0 until epList.lastIndex) epList[epIdx + 1] else null

                val effectiveKey = stickyKey ?: canonicalSourceKey(chosen)
                if (stickyKey == null) {
                    viewModelScope.launch(Dispatchers.IO) {
                        tempStore.saveSourceSelection(
                            mediaId = cw.id,
                            title = cw.title,
                            providerName = cw.providerName,
                            type = cw.type,
                            stream = chosen,
                            canonicalKey = effectiveKey,
                            hostGroup = com.scold.app.data.store.SelectedSourceTempStore.extractHostGroup("${chosen.source} ${chosen.name}"),
                            episodeData = targetData,
                            season = cw.season,
                            episode = cw.episode,
                            episodeLabel = cw.episodeLabel.orEmpty(),
                            positionMs = cw.positionMs,
                            durationMs = cw.durationMs,
                            hasWatchedOnce = true
                        )
                    }
                }

                val launchReq = PlayerLaunchRequest(
                    mediaId = cw.id,
                    title = cw.title,
                    subtitle = cw.episodeLabel.orEmpty(),
                    mediaUrl = cw.url,
                    providerName = cw.providerName,
                    posterUrl = cw.posterUrl,
                    backgroundUrl = cw.backgroundUrl,
                    type = cw.type,
                    episodeData = targetData,
                    season = cw.season,
                    episode = cw.episode,
                    startPositionMs = cw.positionMs,
                    preloadedStreams = reordered,
                    preloadedSubtitles = subs,
                    nextEpisode = nextEp,
                    allEpisodes = epList,
                    selectedSourceKey = effectiveKey,
                    logoUrl = loadedDetails?.logoUrl,
                    contentRating = loadedDetails?.contentRating,
                    savedSubtitleLang = tempRec?.subtitleLang,
                    savedPlaybackSpeed = tempRec?.playbackSpeed,
                    savedResizeMode = tempRec?.resizeMode
                )
                _uiState.update { it.copy(playerRequest = launchReq) }

                // Enrich episode list & logo/rating metadata in background for series
                if (epList.isEmpty() && !cw.type.contains("Movie", ignoreCase = true)) {
                    viewModelScope.launch {
                        mediaRepo.loadDetails(cw.url, cw.providerName).onSuccess { det ->
                            if (det.episodes.isNotEmpty() || det.logoUrl != null || det.contentRating != null) {
                                val idx = det.episodes.indexOfFirst { it.data == targetData }
                                val nx = if (idx in 0 until det.episodes.lastIndex) det.episodes[idx + 1] else null
                                _uiState.update { st ->
                                    val cur = st.playerRequest
                                    if (cur != null && cur.mediaId == cw.id && cur.episodeData == targetData) {
                                        st.copy(
                                            playerRequest = cur.copy(
                                                allEpisodes = det.episodes.ifEmpty { cur.allEpisodes },
                                                nextEpisode = nx ?: cur.nextEpisode,
                                                logoUrl = cur.logoUrl ?: det.logoUrl,
                                                contentRating = cur.contentRating ?: det.contentRating
                                            )
                                        )
                                    } else st
                                }
                            }
                        }
                    }
                }
            }.onFailure { err ->
                showStatus("Could not resume: ${err.message}")
            }
        }
    }

    fun dismissStreamPicker() {
        streamPickerJob?.cancel()
        streamPickerJob = null
        _uiState.update { it.copy(streamPickerVisible = false, isLoadingStreams = false) }
    }

    fun dismissSourceUnavailable() {
        _uiState.update { it.copy(sourceUnavailablePrompt = null) }
    }

    fun acceptBestAvailableFromPrompt() {
        val prompt = _uiState.value.sourceUnavailablePrompt ?: return
        val best = prompt.availableStreams.firstOrNull() ?: run {
            dismissSourceUnavailable()
            return
        }
        val key = canonicalSourceKey(best)
        _uiState.update { it.copy(sourceUnavailablePrompt = null) }

        if (prompt.isEpisodeChange && prompt.playerRequest != null) {
            val reordered = listOf(best) + prompt.availableStreams.filterNot { it.url == best.url }
            _uiState.update {
                it.copy(
                    playerRequest = prompt.playerRequest.copy(
                        preloadedStreams = reordered,
                        preloadedSubtitles = prompt.availableSubtitles,
                        selectedSourceKey = key
                    )
                )
            }
            rememberSourceChoice(prompt.playerRequest.mediaId, best)
        } else if (prompt.details != null) {
            rememberSourceChoice(prompt.mediaId.ifBlank { "${prompt.details.providerName}::${prompt.details.url}" }, best)
            launchPlayerWithStream(
                details = prompt.details,
                selectedStream = best,
                allStreams = prompt.availableStreams,
                subtitles = prompt.availableSubtitles,
                episode = prompt.episode,
                resumePositionMs = prompt.resumePositionMs,
                lockedSourceKey = key
            )
        } else {
            val reordered = listOf(best) + prompt.availableStreams.filterNot { it.url == best.url }
            rememberSourceChoice(prompt.mediaId, best)
            _uiState.update {
                it.copy(
                    playerRequest = PlayerLaunchRequest(
                        mediaId = prompt.mediaId,
                        title = prompt.title,
                        subtitle = prompt.subtitleLabel,
                        mediaUrl = prompt.mediaUrl,
                        providerName = prompt.providerName,
                        posterUrl = prompt.posterUrl,
                        backgroundUrl = prompt.backgroundUrl,
                        type = prompt.type,
                        episodeData = prompt.episodeData,
                        season = prompt.season,
                        episode = prompt.episodeNum,
                        startPositionMs = prompt.resumePositionMs,
                        preloadedStreams = reordered,
                        preloadedSubtitles = prompt.availableSubtitles,
                        selectedSourceKey = key
                    )
                )
            }
        }
    }

    fun openSourcePickerFromPrompt() {
        val prompt = _uiState.value.sourceUnavailablePrompt ?: return
        _uiState.update {
            it.copy(
                sourceUnavailablePrompt = null,
                streamPickerVisible = prompt.details != null,
                streamPickerDownloadMode = false,
                isLoadingStreams = false,
                pendingStreamTitle = prompt.subtitleLabel.ifBlank { prompt.title },
                pendingEpisodeData = prompt.episodeData,
                pendingEpisodeItem = prompt.episode,
                foundStreams = prompt.availableStreams,
                foundSubtitles = prompt.availableSubtitles,
                streamError = if (prompt.availableStreams.isEmpty()) prompt.message else null
            )
        }
        // If triggered from Continue Watching without Details open, open Details and show picker once loaded
        if (prompt.details == null && prompt.mediaUrl.isNotBlank()) {
            openDetailsByRef(prompt.mediaUrl, prompt.providerName)
            pendingActionJob?.cancel()
            pendingActionJob = viewModelScope.launch {
                detailsJob?.join()
                val loaded = _uiState.value.selectedDetails
                    ?: getCachedDetails(prompt.providerName, prompt.mediaUrl)
                if (loaded != null) {
                    val data = prompt.episodeData.ifBlank { loaded.movieDataUrl ?: loaded.episodes.firstOrNull()?.data.orEmpty() }
                    if (prompt.availableStreams.isNotEmpty()) {
                        _uiState.update {
                            it.copy(
                                streamPickerVisible = true,
                                streamPickerDownloadMode = false,
                                isLoadingStreams = false,
                                pendingStreamTitle = prompt.subtitleLabel.ifBlank { loaded.title },
                                pendingEpisodeData = data,
                                pendingEpisodeItem = prompt.episode,
                                foundStreams = prompt.availableStreams,
                                foundSubtitles = prompt.availableSubtitles,
                                streamError = null
                            )
                        }
                    } else if (data.isNotBlank()) {
                        loadStreamsAndShowPicker(loaded, data, prompt.episode, downloadMode = false, forcePicker = true)
                    }
                }
            }
        }
    }

    fun startPlayback(
        details: MediaDetails,
        selectedStream: StreamSource,
        episode: EpisodeItem? = null
    ) {
        val mediaId = "${details.providerName}::${details.url}"
        rememberSourceChoice(mediaId, selectedStream)
        val resumeItem = if (_uiState.value.settings.resumePlayback) {
            _uiState.value.continueWatching.firstOrNull {
                it.id == mediaId && (episode == null || it.episodeData == episode.data)
            }
        } else null
        launchPlayerWithStream(
            details = details,
            selectedStream = selectedStream,
            allStreams = _uiState.value.foundStreams,
            subtitles = _uiState.value.foundSubtitles,
            episode = episode,
            resumePositionMs = resumeItem?.positionMs ?: 0L,
            lockedSourceKey = canonicalSourceKey(selectedStream)
        )
    }

    private fun launchPlayerWithStream(
        details: MediaDetails,
        selectedStream: StreamSource,
        allStreams: List<StreamSource>,
        subtitles: List<SubtitleItem>,
        episode: EpisodeItem? = null,
        resumePositionMs: Long = 0L,
        lockedSourceKey: String? = null,
        saveSourceToTemp: Boolean = true
    ) {
        val orderedStreams = listOf(selectedStream) +
            allStreams.filterNot { it.url == selectedStream.url }
        val subtitleLabel = if (episode != null) "S${episode.season} E${episode.episode} • ${episode.name}" else ""
        val mediaId = "${details.providerName}::${details.url}"
        val nextEp = if (episode != null) {
            val idx = details.episodes.indexOfFirst { it.data == episode.data }
            if (idx in 0 until details.episodes.lastIndex) details.episodes[idx + 1] else null
        } else null
        val effectiveKey = lockedSourceKey ?: canonicalSourceKey(selectedStream)
        val savedRec = tempStore.get(mediaId)

        if (saveSourceToTemp && effectiveKey.isNotBlank()) {
            val host = com.scold.app.data.store.SelectedSourceTempStore.extractHostGroup("${selectedStream.source} ${selectedStream.name}")
            val updatedMap = _uiState.value.mediaSources + (mediaId to effectiveKey)
            _uiState.update { it.copy(mediaSources = updatedMap) }
            viewModelScope.launch(Dispatchers.IO) {
                store.saveMediaSources(updatedMap)
                tempStore.saveSourceSelection(
                    mediaId = mediaId,
                    title = details.title,
                    providerName = details.providerName,
                    type = details.type,
                    stream = selectedStream,
                    canonicalKey = effectiveKey,
                    hostGroup = host,
                    episodeData = episode?.data ?: details.movieDataUrl.orEmpty(),
                    season = episode?.season,
                    episode = episode?.episode,
                    episodeLabel = subtitleLabel,
                    positionMs = resumePositionMs,
                    hasWatchedOnce = true
                )
            }
        }

        if (_uiState.value.settings.defaultPlayer == "External" &&
            !selectedStream.url.startsWith("file://")
        ) {
            val fullTitle = if (subtitleLabel.isNotBlank()) "${details.title} • $subtitleLabel" else details.title
            _uiState.update {
                it.copy(
                    streamPickerVisible = false,
                    directPlayStatus = null,
                    directPlayOverlay = null,
                    pendingExternalStream = selectedStream to fullTitle
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                streamPickerVisible = false,
                directPlayStatus = null,
                directPlayOverlay = null,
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
                    startPositionMs = resumePositionMs,
                    preloadedStreams = orderedStreams,
                    preloadedSubtitles = subtitles,
                    nextEpisode = nextEp,
                    allEpisodes = details.episodes,
                    selectedSourceKey = effectiveKey,
                    logoUrl = details.logoUrl,
                    contentRating = details.contentRating,
                    savedSubtitleLang = savedRec?.subtitleLang,
                    savedPlaybackSpeed = savedRec?.playbackSpeed,
                    savedResizeMode = savedRec?.resizeMode
                )
            )
        }
    }

    fun playNextEpisode(currentRequest: PlayerLaunchRequest) {
        val next = currentRequest.nextEpisode ?: return
        playEpisodeFromPlayer(currentRequest, next)
    }

    fun playEpisodeFromPlayer(currentRequest: PlayerLaunchRequest, target: EpisodeItem) {
        directPlayJob?.cancel()
        val tempRec = tempStore.get(currentRequest.mediaId)
        val stickyKey = resolveStickySourceKey(
            mediaId = currentRequest.mediaId,
            explicitKey = currentRequest.selectedSourceKey,
            isEpisodeChange = true
        )
        val targetHost = tempRec?.hostGroup.orEmpty()
        val targetQuality = tempRec?.quality ?: 0
        directPlayJob = viewModelScope.launch {
            showStatus(
                if (stickyKey != null) "Loading S${target.season} E${target.episode} via $stickyKey…"
                else "Loading S${target.season} E${target.episode}…"
            )
            val res = mediaRepo.loadLinks(
                data = target.data,
                providerName = currentRequest.providerName,
                fastMode = _uiState.value.settings.fastStreamSelection,
                preferredSourceKey = stickyKey
            )
            res.onSuccess { (streams, subs) ->
                val sorted = sortByPreferredQuality(streams)
                val eps = currentRequest.allEpisodes
                val idx = eps.indexOfFirst { it.data == target.data }
                val afterNext = if (idx in 0 until eps.lastIndex) eps[idx + 1] else null
                val nextEpLabel = "S${target.season} E${target.episode} • ${target.name}"
                val nextReqBase = currentRequest.copy(
                    subtitle = nextEpLabel,
                    episodeData = target.data,
                    season = target.season,
                    episode = target.episode,
                    startPositionMs = 0L,
                    nextEpisode = afterNext,
                    savedSubtitleLang = tempRec?.subtitleLang ?: currentRequest.savedSubtitleLang,
                    savedPlaybackSpeed = tempRec?.playbackSpeed ?: currentRequest.savedPlaybackSpeed,
                    savedResizeMode = tempRec?.resizeMode ?: currentRequest.savedResizeMode
                )
                if (sorted.isEmpty()) {
                    _uiState.update {
                        it.copy(
                            sourceUnavailablePrompt = SourceUnavailablePrompt(
                                title = currentRequest.title,
                                missingSource = stickyKey ?: "Any playable source",
                                message = "No streams found for S${target.season} E${target.episode}.",
                                isEpisodeChange = true,
                                availableStreams = emptyList(),
                                playerRequest = nextReqBase
                            )
                        )
                    }
                    return@onSuccess
                }

                val match = if (stickyKey != null) {
                    findMatchingStream(sorted, stickyKey, targetHost, targetQuality)
                } else null
                if (stickyKey != null && match == null && _uiState.value.settings.sourceUnavailableBehavior == "Popup") {
                    _uiState.update {
                        it.copy(
                            sourceUnavailablePrompt = SourceUnavailablePrompt(
                                title = "${currentRequest.title} • S${target.season} E${target.episode}",
                                missingSource = stickyKey,
                                message = "Your chosen source \"$stickyKey\" is not available for S${target.season} E${target.episode}. Switch source or play best available?",
                                isEpisodeChange = true,
                                availableStreams = sorted,
                                availableSubtitles = subs,
                                playerRequest = nextReqBase
                            )
                        )
                    }
                    return@onSuccess
                }

                val chosen = match ?: sorted.first()
                if (stickyKey != null && match == null) {
                    showStatus("\"$stickyKey\" unavailable — playing ${canonicalSourceKey(chosen)}")
                }
                val reordered = listOf(chosen) + sorted.filterNot { it.url == chosen.url }
                // Preserve user's previously selected stickyKey even if one episode fell back temporarily
                val keepKey = stickyKey ?: canonicalSourceKey(chosen)
                viewModelScope.launch(Dispatchers.IO) {
                    tempStore.updateProgress(
                        mediaId = currentRequest.mediaId,
                        title = currentRequest.title,
                        providerName = currentRequest.providerName,
                        type = currentRequest.type,
                        episodeData = target.data,
                        season = target.season,
                        episode = target.episode,
                        episodeLabel = nextEpLabel,
                        positionMs = 0L,
                        durationMs = 0L
                    )
                }
                _uiState.update { st ->
                    val active = st.playerRequest ?: return@update st
                    if (active.mediaId != currentRequest.mediaId) return@update st
                    st.copy(
                        playerRequest = nextReqBase.copy(
                            preloadedStreams = reordered,
                            preloadedSubtitles = subs,
                            selectedSourceKey = keepKey
                        )
                    )
                }
            }.onFailure { err ->
                showStatus("Failed to load episode: ${err.message}")
            }
        }
    }

    fun closePlayer() {
        directPlayJob?.cancel()
        directPlayJob = null
        _uiState.update { it.copy(playerRequest = null) }
    }

    // --- Watchlist & Continue Watching ---

    fun removeSavedItems(ids: Set<String>) {
        if (ids.isEmpty()) return
        viewModelScope.launch {
            val updated = _uiState.value.myList.filterNot { it.id in ids }
            withContext(Dispatchers.IO) { store.saveMyList(updated) }
            _uiState.update {
                it.copy(
                    myList = updated,
                    statusMessage = "Removed ${ids.size} item${if (ids.size == 1) "" else "s"} from Saved"
                )
            }
            scheduleAutoSync()
        }
    }

    fun rememberSubtitleLanguage(lang: String) {
        val clean = lang.trim()
        if (clean.isBlank() || clean.equals("Off", true)) return
        val cur = _uiState.value.settings
        if (!cur.preferredSubtitleLanguage.equals(clean, ignoreCase = true)) {
            updateSettings { it.copy(preferredSubtitleLanguage = clean) }
        }
    }

    fun rememberAudioLanguage(lang: String) {
        val clean = lang.trim()
        if (clean.isBlank()) return
        val cur = _uiState.value.settings
        if (!cur.preferredAudioLanguage.equals(clean, ignoreCase = true)) {
            updateSettings { it.copy(preferredAudioLanguage = clean) }
        }
    }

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
        val persistedSourceKey = tempStore.get(request.mediaId)?.canonicalSourceKey?.takeIf { it.isNotBlank() }
            ?: _uiState.value.mediaSources[request.mediaId]?.takeIf { it.isNotBlank() }
            ?: request.selectedSourceKey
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
            updatedAt = System.currentTimeMillis(),
            lastSourceKey = persistedSourceKey
        )
        val updated = (listOf(cwItem) + _uiState.value.continueWatching.filterNot { it.id == cwItem.id })
            .take(80)
        _uiState.update { it.copy(continueWatching = updated) }
        viewModelScope.launch(Dispatchers.IO) {
            store.saveContinueWatching(updated)
            tempStore.updateProgress(
                mediaId = request.mediaId,
                title = request.title,
                providerName = request.providerName,
                type = request.type,
                episodeData = request.episodeData,
                season = request.season,
                episode = request.episode,
                episodeLabel = request.subtitle,
                positionMs = positionMs,
                durationMs = durationMs
            )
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
        lastSettingsUpdatedAt = System.currentTimeMillis()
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
            runCatching {
                val tempFileName = com.scold.app.data.store.SelectedSourceTempStore.TEMP_FILE_NAME
                app.cacheDir.listFiles()?.forEach { f ->
                    if (f.name == tempFileName || f.name == "coil_images") return@forEach
                    f.deleteRecursively()
                }
            }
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
        val fresh = ScoldSettings()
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

    fun resolveHeroLogos(items: List<MediaItem>) {
        if (items.isEmpty()) return
        val targets = items.take(7)
        val existing = _uiState.value.heroLogoUrls
        val missing = targets.filter { existing[it.id].isNullOrBlank() }
        if (missing.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            missing.forEach { item ->
                launch {
                    val logo = runCatching { metadataEnricher.resolveLogoUrl(item) }.getOrNull()
                    if (!logo.isNullOrBlank()) {
                        _uiState.update { st ->
                            st.copy(heroLogoUrls = st.heroLogoUrls + (item.id to logo))
                        }
                    }
                }
            }
        }
    }

    // --- In-App APK Updates ---

    fun checkForAppUpdates(silent: Boolean = false) {
        val s = _uiState.value.settings
        viewModelScope.launch {
            val found = appUpdateManager.checkForUpdates(
                silent = silent,
                notificationsEnabled = s.notificationsEnabled,
                notifyUpdates = s.notifyUpdates
            )
            if (!silent) {
                val msg = when {
                    found != null -> "Update v${found.versionName} available!"
                    _uiState.value.appUpdate.status == com.scold.app.data.model.AppUpdateStatus.ERROR ->
                        _uiState.value.appUpdate.errorMessage ?: "Could not check for updates"
                    else -> "Scold is up to date (v${com.scold.app.BuildConfig.VERSION_NAME})"
                }
                showMessage(msg)
            }
        }
    }

    fun startAppUpdateDownload(activityContext: android.content.Context? = null) {
        val info = _uiState.value.appUpdate.availableUpdate ?: return
        val job = viewModelScope.launch {
            val res = appUpdateManager.downloadUpdate(info)
            res.onSuccess {
                if (activityContext != null) {
                    appUpdateManager.launchInstaller(activityContext)
                }
            }.onFailure { err ->
                if (err !is kotlinx.coroutines.CancellationException) {
                    showMessage(err.message ?: "APK download failed")
                }
            }
        }
        appUpdateManager.attachDownloadJob(job)
    }

    fun cancelAppUpdateDownload() = appUpdateManager.cancelDownload()

    fun installAppUpdate(activityContext: android.content.Context) {
        appUpdateManager.launchInstaller(activityContext)
    }

    fun openAppUpdateInstallPermission(activityContext: android.content.Context) {
        appUpdateManager.openInstallPermissionSettings(activityContext)
    }

    fun onAppUpdatePermissionReturned() = appUpdateManager.onPermissionReturned()

    fun openAppUpdateDialog() = appUpdateManager.openAlertDialog()

    fun dismissAppUpdateDialog() = appUpdateManager.dismissAlertDialog(rememberDismissal = true)
}
