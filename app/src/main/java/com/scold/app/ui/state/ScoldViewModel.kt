package com.scold.app.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.scold.app.ScoldApp
import com.scold.app.data.model.CastCredit
import com.scold.app.data.model.CastMember
import com.scold.app.data.model.CastProfileState
import com.scold.app.data.model.ContinueWatchingItem
import com.scold.app.data.model.DirectoryRepo
import com.scold.app.data.model.DownloadItem
import com.scold.app.data.model.DownloadStatus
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
import com.scold.app.data.model.extractYearValue
import com.scold.app.data.model.matchesHomeCategory
import com.scold.app.data.model.parseRatingValue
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
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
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

data class ScoldUiState(
    val repos: List<RepoEntry> = emptyList(),
    val remotePlugins: List<RemotePlugin> = emptyList(),
    val installedPlugins: List<InstalledPlugin> = emptyList(),
    val stremioAddons: List<com.scold.app.data.model.StremioAddon> = emptyList(),
    val isInstallingStremioAddon: Boolean = false,
    val isRefreshingStremioAddons: Boolean = false,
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
    // Unlimited Home category browse state (loads like Search unlimited)
    val categoryItems: List<MediaItem> = emptyList(),
    val categoryPage: Int = 0,
    val hasMoreCategory: Boolean = true,
    val isLoadingCategory: Boolean = false,
    val isLoadingMoreCategory: Boolean = false,
    val searchQuery: String = "",
    val searchProviderFilter: String = "All",
    val searchResults: List<MediaItem> = emptyList(),
    val isSearching: Boolean = false,
    val recentSearches: List<String> = emptyList(),
    val myList: List<MediaItem> = emptyList(),
    val continueWatching: List<ContinueWatchingItem> = emptyList(),
    val episodeProgress: Map<String, com.scold.app.data.model.EpisodeProgressEntry> = emptyMap(),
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
    val selectedPreviewItem: MediaItem? = null,
    val selectedDetails: MediaDetails? = null,
    val isLoadingDetails: Boolean = false,
    val detailsError: String? = null,
    val isLoadingStreams: Boolean = false,
    val streamError: String? = null,
    val streamPickerVisible: Boolean = false,
    val streamPickerDownloadMode: Boolean = false,
    val streamPickerStandaloneDetails: MediaDetails? = null,
    val pendingStreamTitle: String = "",
    val pendingEpisodeData: String = "",
    val pendingEpisodeItem: EpisodeItem? = null,
    val foundStreams: List<StreamSource> = emptyList(),
    val foundSubtitles: List<SubtitleItem> = emptyList(),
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
    val appUpdate: com.scold.app.data.model.AppUpdateState = com.scold.app.data.model.AppUpdateState(),
    // Details direct source switching state
    val isSwitchingSource: Boolean = false,
    val switchingTargetProvider: String? = null,
    // Details unlimited related movies/series state
    val relatedItems: List<MediaItem> = emptyList(),
    val relatedPage: Int = 0,
    val hasMoreRelated: Boolean = true,
    val isLoadingRelated: Boolean = false,
    val isLoadingMoreRelated: Boolean = false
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
    private val watchProgressRepo = app.watchProgressRepository
    private val downloadManager = app.downloadManager
    private val authSyncManager = app.authSyncManager
    private val appUpdateManager = app.appUpdateManager

    private val _uiState = MutableStateFlow(ScoldUiState())
    val uiState: StateFlow<ScoldUiState> = _uiState.asStateFlow()

    @Volatile
    private var activeSourceRequestId: Long = 0L

    private fun nextSourceRequestId(): Long = synchronized(this) {
        activeSourceRequestId += 1L
        activeSourceRequestId
    }

    private val detailsCache = object : LinkedHashMap<String, MediaDetails>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, MediaDetails>?): Boolean =
            size > 64
    }
    private val attemptedLogoIds = java.util.Collections.synchronizedSet(mutableSetOf<String>())
    private val logoTitleCache = java.util.concurrent.ConcurrentHashMap<String, String>()
    private val logoPrefetchSemaphore = Semaphore(3)

    private fun normalizeLogoKey(title: String): String =
        title.lowercase().replace(Regex("[^a-z0-9]+"), " ").trim()

    private var searchJob: Job? = null
    private var catalogJob: Job? = null
    private var homeSectionJob: Job? = null
    private var homeCategoryJob: Job? = null
    private var autoSyncJob: Job? = null
    private var directPlayJob: Job? = null
    private var homeJob: Job? = null
    private var detailsJob: Job? = null
    private var detailsEnrichJob: Job? = null
    private var castProfileJob: Job? = null
    private var castCreditJob: Job? = null
    private var streamPickerJob: Job? = null
    private var pendingActionJob: Job? = null
    private var relatedJob: Job? = null
    private var switchSourceJob: Job? = null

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
            val loaded = coroutineScope {
                val settingsDef = async(Dispatchers.IO) { store.loadSettings() }
                val reposDef = async(Dispatchers.IO) { store.loadRepos() }
                val remoteDef = async(Dispatchers.IO) { store.loadCachedRemotePlugins() }
                val pluginsDef = async(Dispatchers.IO) { store.loadInstalledPlugins() }
                val stremioDef = async(Dispatchers.IO) { store.loadStremioAddons() }
                val listDef = async(Dispatchers.IO) { store.loadMyList() }
                val cwDef = async(Dispatchers.IO) { watchProgressRepo.loadContinueWatching() }
                val epProgDef = async(Dispatchers.IO) { watchProgressRepo.loadAllEpisodeProgress() }
                val mediaSrcDef = async(Dispatchers.IO) { store.loadMediaSources() + tempStore.getAllSourceKeys() }
                val searchesDef = async(Dispatchers.IO) { store.loadRecentSearches() }
                val searchesAtDef = async(Dispatchers.IO) { store.loadRecentSearchesUpdatedAt() }
                val accountDef = async(Dispatchers.IO) { store.loadActiveAccount() }
                val homeDef = async(Dispatchers.IO) { store.loadCachedHomeSections() }
                val availDef = async(Dispatchers.IO) { app.getAvailableStorageBytes() }
                val totalDef = async(Dispatchers.IO) { app.getTotalStorageBytes() }
                listOf(
                    settingsDef.await(), reposDef.await(), remoteDef.await(), pluginsDef.await(),
                    stremioDef.await(), listDef.await(), cwDef.await(), epProgDef.await(),
                    mediaSrcDef.await(), searchesDef.await(), searchesAtDef.await(),
                    accountDef.await(), homeDef.await(), availDef.await(), totalDef.await()
                )
            }
            @Suppress("UNCHECKED_CAST")
            val savedSettings = loaded[0] as ScoldSettings
            @Suppress("UNCHECKED_CAST")
            val savedRepos = loaded[1] as List<RepoEntry>
            @Suppress("UNCHECKED_CAST")
            val cachedRemote = loaded[2] as List<RemotePlugin>
            @Suppress("UNCHECKED_CAST")
            val savedPlugins = loaded[3] as List<InstalledPlugin>
            @Suppress("UNCHECKED_CAST")
            val savedStremioAddons = loaded[4] as List<com.scold.app.data.model.StremioAddon>
            app.activeStremioAddons = savedStremioAddons
            @Suppress("UNCHECKED_CAST")
            val savedList = loaded[5] as List<MediaItem>
            @Suppress("UNCHECKED_CAST")
            val savedCw = loaded[6] as List<ContinueWatchingItem>
            @Suppress("UNCHECKED_CAST")
            val savedEpisodeProgress = loaded[7] as Map<String, com.scold.app.data.model.EpisodeProgressEntry>
            watchProgressRepo.replaceCaches(savedEpisodeProgress, savedCw)
            @Suppress("UNCHECKED_CAST")
            val savedMediaSources = loaded[8] as Map<String, String>
            @Suppress("UNCHECKED_CAST")
            val savedSearches = loaded[9] as List<String>
            lastRecentSearchesUpdatedAt = loaded[10] as Long
            val savedAccount = loaded[11] as UserAccount?
            @Suppress("UNCHECKED_CAST")
            val cachedHome = loaded[12] as List<HomeSection>
            val availBytes = loaded[13] as Long
            val totalBytes = loaded[14] as Long

            val initialHomeSource = savedSettings.lastHomeSource
                .ifBlank { savedSettings.defaultHomeSource }
                .ifBlank { "All" }
            val isTmdbInitial = initialHomeSource.equals(ScoldSettings.TMDB_SOURCE, ignoreCase = true)
            val willBootstrapHome = savedSettings.autoLoadPluginsOnStart && savedPlugins.isNotEmpty() ||
                isTmdbInitial ||
                savedStremioAddons.any { it.enabled && it.hasCatalogs }
            val initialSections = if (isTmdbInitial) emptyList() else cachedHome
            val initialHeroes = buildHeroCandidates(initialSections)

            _uiState.update {
                it.copy(
                    settings = savedSettings,
                    settingsLoaded = true,
                    selectedHomeProvider = initialHomeSource,
                    selectedHomeCategory = savedSettings.defaultHomeSection.ifBlank { "All" },
                    isLoadingHome = willBootstrapHome && initialSections.isEmpty(),
                    repos = savedRepos,
                    remotePlugins = cachedRemote,
                    installedPlugins = savedPlugins,
                    stremioAddons = savedStremioAddons,
                    activeProviders = mediaRepo.getProviderNames(),
                    homeSections = initialSections,
                    heroItems = initialHeroes,
                    heroItem = initialHeroes.firstOrNull(),
                    myList = savedList,
                    continueWatching = savedCw,
                    episodeProgress = savedEpisodeProgress,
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

            if (isTmdbInitial) {
                refreshHome(providerFilter = ScoldSettings.TMDB_SOURCE)
            }

            if (savedSettings.autoLoadPluginsOnStart && savedPlugins.isNotEmpty()) {
                kotlinx.coroutines.delay(450L)
                reloadAllPlugins(silent = true)
            } else if (!isTmdbInitial && savedStremioAddons.any { it.enabled && it.hasCatalogs }) {
                refreshHome(providerFilter = initialHomeSource)
            }

            if ((savedSettings.autoCheckRepoUpdates || savedSettings.streamingPrefs.autoUpdateSources) && savedRepos.isNotEmpty()) {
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
            episodeProgress = st.episodeProgress,
            recentSearches = st.recentSearches,
            settings = st.settings,
            repos = st.repos,
            mediaSources = st.mediaSources,
            sourceRecords = tempStore.getAll(),
            installedPlugins = st.installedPlugins,
            stremioAddons = st.stremioAddons,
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
        val mergedEpisodeProgress = buildMap {
            putAll(_uiState.value.episodeProgress)
            payload.episodeProgress.forEach { (k, v) ->
                val cur = this[k]
                if (cur == null || v.updatedAt >= cur.updatedAt) put(k, v)
            }
        }
        val mergedStremioAddons = (_uiState.value.stremioAddons + payload.stremioAddons)
            .groupBy { it.manifestUrl.lowercase() }
            .map { (_, list) -> list.maxBy { it.installedAt } }
        app.activeStremioAddons = mergedStremioAddons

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
            store.saveEpisodeProgress(mergedEpisodeProgress)
            store.saveStremioAddons(mergedStremioAddons)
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
                episodeProgress = mergedEpisodeProgress,
                stremioAddons = mergedStremioAddons,
                activeProviders = mediaRepo.getProviderNames(),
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

    fun updateCloudSyncConfig(projectId: String, apiKey: String) {
        val cleanProject = projectId.trim()
        val cleanKey = apiKey.trim()
        updateSettings { cur ->
            cur.copy(
                cloudSyncConfig = com.scold.app.data.model.CloudSyncConfig(
                    firebaseProjectId = cleanProject,
                    firebaseApiKey = cleanKey
                )
            )
        }
        if (cleanProject.isNotBlank() && cleanKey.isNotBlank()) {
            showStatus("Firebase Cloud Sync saved")
        } else {
            showStatus("Firebase Cloud Sync cleared")
        }
    }

    fun signInWithEmail(email: String, password: String) {
        viewModelScope.launch {
            val cloudConfig = _uiState.value.settings.cloudSyncConfig
            _uiState.update { it.copy(isAuthBusy = true, authError = null) }
            authSyncManager.signIn(email, password, cloudConfig).onSuccess { account ->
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
            val cloudConfig = _uiState.value.settings.cloudSyncConfig
            _uiState.update { it.copy(isAuthBusy = true, authError = null) }
            authSyncManager.signUp(email, password, displayName, cloudConfig).onSuccess { account ->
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
                showStatus("Cloud account created & synced: ${account.email}")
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
            if (!silent) showStatus("Sign in with your email account first to sync")
            return
        }
        val cloudConfig = _uiState.value.settings.cloudSyncConfig
        if (!cloudConfig.isConfigured) {
            if (!silent) showStatus("Configure Firebase Cloud Sync in Settings first")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true) }
            val res = authSyncManager.syncNow(
                account = account,
                localPayload = currentSyncPayload(),
                cloudConfig = cloudConfig,
                preferSavedSettings = preferSavedSettings
            )
            res.onSuccess { (updatedAccount, mergedPayload) ->
                applySyncedPayload(mergedPayload)
                val restoredCount = mergedPayload.myList.size + mergedPayload.continueWatching.size + mergedPayload.repos.size
                _uiState.update {
                    it.copy(
                        activeAccount = updatedAccount,
                        isSyncing = false,
                        statusMessage = when {
                            silent -> it.statusMessage
                            fromLogin ->
                                "Signed in & restored cloud data (${mergedPayload.myList.size} saved, ${mergedPayload.continueWatching.size} history, ${mergedPayload.repos.size} repos)"
                            else ->
                                "Synced all data to cloud ($restoredCount items)"
                        }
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
            if (_uiState.value.settings.streamingPrefs.autoUpdateSources) {
                val installed = _uiState.value.installedPlugins
                val outdated = installed.mapNotNull { local ->
                    deduped.firstOrNull { r ->
                        r.internalName == local.internalName && r.version > local.version
                    }
                }
                if (outdated.isNotEmpty()) {
                    var updatedCount = 0
                    outdated.forEach { remote ->
                        val ok = runCatching {
                            val dl = pluginEngine.downloadPlugin(remote = remote, useMirrorFallback = useMirror)
                            val downloaded = dl.getOrNull() ?: return@runCatching false
                            pluginEngine.loadPlugin(downloaded).isSuccess
                        }.getOrDefault(false)
                        if (ok) updatedCount++
                    }
                    if (updatedCount > 0) {
                        reloadAllPlugins(silent = true)
                        if (!silent) showStatus("Auto-updated $updatedCount source(s)")
                    }
                }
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
            val gate = kotlinx.coroutines.sync.Semaphore(3)
            val updated = coroutineScope {
                current.map { plugin ->
                    async(Dispatchers.IO) {
                        if (!plugin.enabled) return@async plugin
                        gate.acquire()
                        try {
                            kotlinx.coroutines.delay(20L)
                            pluginEngine.loadPlugin(plugin).getOrElse { err ->
                                plugin.copy(lastError = err.message ?: "Failed to load")
                            }
                        } finally {
                            gate.release()
                        }
                    }
                }.awaitAll()
            }
            withContext(Dispatchers.IO) { store.saveInstalledPlugins(updated) }
            _uiState.update {
                it.copy(
                    installedPlugins = updated,
                    activeProviders = mediaRepo.getProviderNames(),
                    statusMessage = if (silent) it.statusMessage else "Reloaded ${updated.count { p -> p.enabled }} extensions"
                )
            }
            if (mediaRepo.getProviderNames().isNotEmpty() &&
                !_uiState.value.selectedHomeProvider.equals(ScoldSettings.TMDB_SOURCE, ignoreCase = true)
            ) {
                refreshHome()
            }
        }
    }

    fun installPlugin(remote: RemotePlugin) {
        if (remote.uniqueId in _uiState.value.busyPluginIds) return
        viewModelScope.launch {
            _uiState.update { it.copy(busyPluginIds = it.busyPluginIds + remote.uniqueId) }
            try {
                val downloadRes = pluginEngine.downloadPlugin(
                    remote = remote,
                    useMirrorFallback = _uiState.value.settings.useMirrorFallback
                )
                downloadRes.onSuccess { downloaded ->
                    val loadRes = pluginEngine.loadPlugin(downloaded)
                    val finalPlugin = loadRes.getOrElse { err ->
                        downloaded.copy(lastError = err.message ?: "Load failed")
                    }
                    val updated = (_uiState.value.installedPlugins
                        .filterNot { it.uniqueId == finalPlugin.uniqueId } + finalPlugin)
                        .distinctBy { it.uniqueId }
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
            } catch (ce: kotlinx.coroutines.CancellationException) {
                throw ce
            } catch (t: Throwable) {
                _uiState.update {
                    it.copy(
                        busyPluginIds = it.busyPluginIds - remote.uniqueId,
                        statusMessage = "Install failed for ${remote.name}: ${t.message ?: t.javaClass.simpleName}"
                    )
                }
            } finally {
                _uiState.update { it.copy(busyPluginIds = it.busyPluginIds - remote.uniqueId) }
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

    // --- Stremio Add-ons ---

    fun addStremioAddon(rawUrl: String) {
        val cleaned = rawUrl.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isInstallingStremioAddon = true) }
            showStatus("Fetching Stremio add-on manifest…")
            val res = app.stremioAddonClient.fetchManifest(cleaned)
            res.onSuccess { addon ->
                val existing = _uiState.value.stremioAddons
                val replaced = existing.any {
                    it.manifestUrl.equals(addon.manifestUrl, ignoreCase = true) ||
                        it.id.equals(addon.id, ignoreCase = true)
                }
                val updated = listOf(addon) + existing.filterNot {
                    it.manifestUrl.equals(addon.manifestUrl, ignoreCase = true) ||
                        it.id.equals(addon.id, ignoreCase = true)
                }
                app.activeStremioAddons = updated
                withContext(Dispatchers.IO) { store.saveStremioAddons(updated) }
                _uiState.update {
                    it.copy(
                        stremioAddons = updated,
                        activeProviders = mediaRepo.getProviderNames(),
                        isInstallingStremioAddon = false,
                        statusMessage = if (replaced) {
                            "Updated Stremio add-on: ${addon.name} v${addon.version}"
                        } else {
                            "Installed Stremio add-on: ${addon.name} v${addon.version}"
                        }
                    )
                }
                scheduleAutoSync()
                if (addon.hasCatalogs) {
                    refreshHome()
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isInstallingStremioAddon = false,
                        statusMessage = err.message ?: "Failed to install Stremio add-on"
                    )
                }
            }
        }
    }

    fun toggleStremioAddon(addon: com.scold.app.data.model.StremioAddon) {
        viewModelScope.launch {
            val enable = !addon.enabled
            val updated = _uiState.value.stremioAddons.map {
                if (it.manifestUrl.equals(addon.manifestUrl, ignoreCase = true)) {
                    it.copy(enabled = enable, lastError = null)
                } else it
            }
            app.activeStremioAddons = updated
            withContext(Dispatchers.IO) { store.saveStremioAddons(updated) }
            _uiState.update {
                it.copy(
                    stremioAddons = updated,
                    activeProviders = mediaRepo.getProviderNames(),
                    statusMessage = if (enable) "Enabled ${addon.name}" else "Disabled ${addon.name}"
                )
            }
            scheduleAutoSync()
            if (addon.hasCatalogs) {
                refreshHome()
            }
        }
    }

    fun removeStremioAddon(addon: com.scold.app.data.model.StremioAddon) {
        viewModelScope.launch {
            val updated = _uiState.value.stremioAddons.filterNot {
                it.manifestUrl.equals(addon.manifestUrl, ignoreCase = true)
            }
            app.activeStremioAddons = updated
            withContext(Dispatchers.IO) { store.saveStremioAddons(updated) }
            _uiState.update {
                it.copy(
                    stremioAddons = updated,
                    activeProviders = mediaRepo.getProviderNames(),
                    statusMessage = "Removed ${addon.name}"
                )
            }
            scheduleAutoSync()
            if (addon.hasCatalogs) {
                refreshHome()
            }
        }
    }

    fun refreshStremioAddons(silent: Boolean = false) {
        val current = _uiState.value.stremioAddons
        if (current.isEmpty()) return
        viewModelScope.launch {
            if (!silent) {
                _uiState.update { it.copy(isRefreshingStremioAddons = true) }
            }
            val updated = coroutineScope {
                current.map { addon ->
                    async(Dispatchers.IO) {
                        val res = app.stremioAddonClient.fetchManifest(addon.manifestUrl)
                        res.getOrNull()?.copy(
                            enabled = addon.enabled,
                            installedAt = addon.installedAt,
                            lastError = null
                        ) ?: addon.copy(lastError = res.exceptionOrNull()?.message ?: "Refresh failed")
                    }
                }.awaitAll()
            }
            app.activeStremioAddons = updated
            withContext(Dispatchers.IO) { store.saveStremioAddons(updated) }
            _uiState.update {
                it.copy(
                    stremioAddons = updated,
                    activeProviders = mediaRepo.getProviderNames(),
                    isRefreshingStremioAddons = false,
                    statusMessage = if (!silent) "Synced ${updated.size} Stremio add-on${if (updated.size == 1) "" else "s"}" else it.statusMessage
                )
            }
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
            _uiState.update { it.copy(streamPickerVisible = false, streamPickerStandaloneDetails = null) }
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
        val localFile = java.io.File(item.localPath)
        if (!localFile.exists() || localFile.length() == 0L) {
            showStatus("Downloaded file is missing — try re-downloading.")
            return
        }
        val uri = android.net.Uri.fromFile(localFile).toString()
        val offlineStream = StreamSource(
            name = "Offline (${item.qualityLabel})",
            source = "Local",
            url = uri,
            qualityLabel = item.qualityLabel,
            isM3u8 = item.isM3u8
        )
        // Gather all completed downloaded episodes belonging to the same series/movie so the
        // player sidebar supports switching downloaded episodes and Next Episode / Up Next offline.
        val relatedDownloads = _uiState.value.downloads
            .filter {
                it.status == DownloadStatus.COMPLETED &&
                    it.localPath.isNotBlank() &&
                    java.io.File(it.localPath).exists() &&
                    (it.mediaId == item.mediaId ||
                        (it.title.equals(item.title, ignoreCase = true) &&
                            it.providerName.equals(item.providerName, ignoreCase = true)))
            }
            .distinctBy { "${it.season ?: 0}_${it.episode ?: 0}_${it.episodeData}" }
            .sortedWith(compareBy<DownloadItem> { it.season ?: 0 }.thenBy { it.episode ?: 0 })

        val offlineEpisodes = if (relatedDownloads.size > 1 || (item.season != null && item.episode != null)) {
            relatedDownloads.map { dl ->
                val epLabel = dl.subtitle.substringAfter("•").trim().ifBlank {
                    "Episode ${dl.episode ?: 1}"
                }
                EpisodeItem(
                    name = epLabel,
                    season = dl.season ?: 1,
                    episode = dl.episode ?: 1,
                    data = dl.episodeData.ifBlank { "offline://${dl.id}" },
                    posterUrl = dl.posterUrl,
                    description = "Downloaded (${dl.qualityLabel})"
                )
            }
        } else emptyList()

        val curIdx = offlineEpisodes.indexOfFirst {
            it.season == (item.season ?: 1) &&
                it.episode == (item.episode ?: 1) &&
                it.data == item.episodeData.ifBlank { "offline://${item.id}" }
        }
        val nextOfflineEp = if (curIdx in 0 until offlineEpisodes.lastIndex) offlineEpisodes[curIdx + 1] else null

        val savedResume = if (_uiState.value.settings.resumePlayback) {
            getSavedEpisodeProgress(
                mediaId = item.mediaId,
                episodeData = item.episodeData,
                season = item.season,
                episode = item.episode
            )
        } else null
        val savedRec = tempStore.get(item.mediaId)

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
                    episodeData = item.episodeData.ifBlank { "offline://${item.id}" },
                    season = item.season,
                    episode = item.episode,
                    startPositionMs = savedResume?.first ?: 0L,
                    preloadedStreams = listOf(offlineStream),
                    allEpisodes = offlineEpisodes,
                    nextEpisode = nextOfflineEp,
                    isOfflineLocal = true,
                    offlineDownloadId = item.id,
                    selectedSourceKey = "Local",
                    selectedStableSourceId = "local::${item.id}",
                    savedSubtitleLang = savedRec?.subtitleLang,
                    savedPlaybackSpeed = savedRec?.playbackSpeed,
                    savedResizeMode = savedRec?.resizeMode,
                    sourceLoadState = com.scold.app.data.model.SourceLoadState.LOADED
                )
            )
        }
    }

    // --- Home Feed ---

    fun selectHomeCategory(category: String) {
        val clean = category.ifBlank { "All" }
        _uiState.update { it.copy(selectedHomeCategory = clean) }
        if (clean.equals("All", ignoreCase = true)) {
            homeCategoryJob?.cancel()
            _uiState.update {
                it.copy(
                    categoryItems = emptyList(),
                    categoryPage = 0,
                    hasMoreCategory = false,
                    isLoadingCategory = false,
                    isLoadingMoreCategory = false
                )
            }
        } else {
            loadCategoryCatalog(clean, providerFilter = _uiState.value.selectedHomeProvider)
        }
    }

    fun selectHomeProvider(provider: String) {
        homeCategoryJob?.cancel()
        val updatedSettings = _uiState.value.settings.copy(lastHomeSource = provider)
        _uiState.update {
            it.copy(
                settings = updatedSettings,
                selectedHomeProvider = provider,
                selectedHomeCategory = "All",
                categoryItems = emptyList(),
                categoryPage = 0,
                hasMoreCategory = false,
                isLoadingCategory = false,
                isLoadingMoreCategory = false
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            store.saveSettings(updatedSettings)
        }
        refreshHome(providerFilter = provider)
    }

    fun loadCategoryCatalog(
        category: String = _uiState.value.selectedHomeCategory,
        providerFilter: String = _uiState.value.selectedHomeProvider
    ) {
        val cleanCat = category.ifBlank { "All" }
        if (cleanCat.equals("All", ignoreCase = true)) return
        homeCategoryJob?.cancel()
        if (_uiState.value.activeProviders.isEmpty()) {
            _uiState.update {
                it.copy(
                    categoryItems = emptyList(),
                    categoryPage = 0,
                    hasMoreCategory = false,
                    isLoadingCategory = false,
                    isLoadingMoreCategory = false
                )
            }
            return
        }
        val seed = _uiState.value.homeSections
            .flatMap { it.items }
            .distinctBy { it.id }
            .filter { matchesHomeCategory(it, cleanCat) }

        homeCategoryJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    categoryItems = seed,
                    categoryPage = 0,
                    hasMoreCategory = true,
                    isLoadingCategory = seed.isEmpty(),
                    isLoadingMoreCategory = seed.isNotEmpty()
                )
            }
            var page = 1
            var collected = seed
            var hasNext = true
            var attempts = 0
            while (attempts < 3 && hasNext && collected.size < 18) {
                val res = mediaRepo.loadCatalogPage(
                    page = page,
                    providerFilter = providerFilter,
                    feedFilter = "All",
                    categoryHint = cleanCat
                )
                val matched = res.items.filter { matchesHomeCategory(it, cleanCat) }
                collected = (collected + matched).distinctBy { it.id }
                hasNext = res.hasNext
                page++
                attempts++
                val cur = _uiState.value
                if (!cur.selectedHomeCategory.equals(cleanCat, ignoreCase = true) || cur.selectedHomeProvider != providerFilter) {
                    return@launch
                }
                _uiState.update { st ->
                    st.copy(
                        categoryItems = collected,
                        categoryPage = page - 1,
                        hasMoreCategory = hasNext,
                        isLoadingCategory = false,
                        isLoadingMoreCategory = attempts < 3 && hasNext && collected.size < 18
                    )
                }
            }
            _uiState.update { st ->
                if (!st.selectedHomeCategory.equals(cleanCat, ignoreCase = true) || st.selectedHomeProvider != providerFilter) {
                    return@update st
                }
                st.copy(
                    categoryItems = collected,
                    categoryPage = (page - 1).coerceAtLeast(1),
                    hasMoreCategory = hasNext,
                    isLoadingCategory = false,
                    isLoadingMoreCategory = false
                )
            }
        }
    }

    fun loadNextCategoryPage() {
        val st = _uiState.value
        val cleanCat = st.selectedHomeCategory
        if (cleanCat.equals("All", ignoreCase = true) || cleanCat.isBlank()) return
        if (st.isLoadingCategory || st.isLoadingMoreCategory || !st.hasMoreCategory) return
        if (st.activeProviders.isEmpty()) return
        val providerFilter = st.selectedHomeProvider
        var nextPage = (st.categoryPage + 1).coerceAtLeast(2)

        homeCategoryJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMoreCategory = true) }
            var merged = st.categoryItems
            val initialSize = merged.size
            var hasNext = true
            var attempts = 0
            while (attempts < 3 && hasNext && merged.size - initialSize < 6) {
                val res = mediaRepo.loadCatalogPage(
                    page = nextPage,
                    providerFilter = providerFilter,
                    feedFilter = "All",
                    categoryHint = cleanCat
                )
                val matched = res.items.filter { matchesHomeCategory(it, cleanCat) }
                merged = (merged + matched).distinctBy { it.id }
                hasNext = res.hasNext
                nextPage++
                attempts++
                val cur = _uiState.value
                if (!cur.selectedHomeCategory.equals(cleanCat, ignoreCase = true) || cur.selectedHomeProvider != providerFilter) {
                    return@launch
                }
            }
            val addedNew = merged.size > initialSize
            _uiState.update { cur ->
                if (!cur.selectedHomeCategory.equals(cleanCat, ignoreCase = true) || cur.selectedHomeProvider != providerFilter) {
                    return@update cur
                }
                cur.copy(
                    categoryItems = merged,
                    categoryPage = nextPage - 1,
                    hasMoreCategory = hasNext && addedNew,
                    isLoadingMoreCategory = false
                )
            }
        }
    }

    fun refreshHome(providerFilter: String = _uiState.value.selectedHomeProvider) {
        homeJob?.cancel()
        homeJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingHome = true, homeErrors = emptyList()) }
            if (providerFilter.equals(ScoldSettings.TMDB_SOURCE, ignoreCase = true)) {
                val apiKey = _uiState.value.settings.tmdbApiKey.trim()
                if (apiKey.isBlank()) {
                    _uiState.update { state ->
                        if (!state.selectedHomeProvider.equals(ScoldSettings.TMDB_SOURCE, ignoreCase = true)) {
                            return@update state
                        }
                        state.copy(
                            homeSections = emptyList(),
                            homeErrors = listOf(
                                ProviderError(
                                    ScoldSettings.TMDB_SOURCE,
                                    "Add your free TMDB API key or v4 token in Settings → Home Screen to load The Movie Database."
                                )
                            ),
                            heroItems = emptyList(),
                            heroItem = null,
                            isLoadingHome = false
                        )
                    }
                    return@launch
                }
                val sections = runCatching { metadataEnricher.fetchTmdbHomeSections(apiKey) }
                    .getOrDefault(emptyList())
                val heroCandidates = buildHeroCandidates(sections)
                val hero = heroCandidates.firstOrNull() ?: sections.firstOrNull()?.items?.firstOrNull()
                _uiState.update { state ->
                    if (!state.selectedHomeProvider.equals(ScoldSettings.TMDB_SOURCE, ignoreCase = true)) {
                        return@update state
                    }
                    state.copy(
                        homeSections = sections,
                        homeErrors = if (sections.isEmpty()) {
                            listOf(ProviderError(ScoldSettings.TMDB_SOURCE, "Could not load TMDB catalog — verify your API key in Settings → Home Screen"))
                        } else emptyList(),
                        heroItems = heroCandidates,
                        heroItem = hero,
                        isLoadingHome = false
                    )
                }
                resolveHeroLogos(_uiState.value.heroItems)
                return@launch
            }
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
            val activeCat = _uiState.value.selectedHomeCategory
            if (!activeCat.equals("All", ignoreCase = true) && activeCat.isNotBlank()) {
                loadCategoryCatalog(activeCat, providerFilter = providerFilter)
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
            matchesHomeCategory(it, "Movies")
        }.sortedByDescending { extractYearValue(it) ?: 0 }
        addCurated("Latest Movies", "movies", movieItems)

        val seriesItems = allItems.filter {
            matchesHomeCategory(it, "TV Shows")
        }
        addCurated("TV Series & Shows", "series", seriesItems)

        val animeItems = allItems.filter {
            matchesHomeCategory(it, "Anime")
        }
        addCurated("Anime & Animation", "anime", animeItems)

        val topRated = allItems
            .filter { parseRatingValue(it.rating) >= 5.5 }
            .sortedByDescending { parseRatingValue(it.rating) }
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
        _uiState.update {
            it.copy(
                searchProviderFilter = provider,
                selectedCatalogFeed = "All",
                catalogFeeds = if (it.searchProviderFilter != provider) emptyList() else it.catalogFeeds
            )
        }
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
        if (item.url.startsWith("cinemeta://") || item.url.startsWith("tmdb://")) {
            openRelatedItem(item)
            return
        }
        detailsJob?.cancel()
        detailsEnrichJob?.cancel()
        pendingActionJob?.cancel()
        relatedJob?.cancel()

        val existingHeroLogo = _uiState.value.heroLogoUrls[item.id]
            ?: logoTitleCache[normalizeLogoKey(item.title)]
        app.prefetchImage(item.posterUrl, item.posterHeaders, sizePx = 560)
        if (!item.backgroundUrl.isNullOrBlank() && item.backgroundUrl != item.posterUrl) {
            app.prefetchImage(item.backgroundUrl, item.posterHeaders, sizePx = 800)
        }
        if (!existingHeroLogo.isNullOrBlank()) {
            app.prefetchImage(existingHeroLogo, item.posterHeaders, sizePx = 0)
        }

        val cached = getCachedDetails(item.providerName, item.url)
        if (cached != null) {
            val cachedWithLogo = if (cached.logoUrl.isNullOrBlank() && !existingHeroLogo.isNullOrBlank()) {
                cached.copy(logoUrl = existingHeroLogo).also { putCachedDetails(it) }
            } else cached
            cachedWithLogo.logoUrl?.let { app.prefetchImage(it, cachedWithLogo.posterHeaders, sizePx = 0) }
            _uiState.update {
                it.copy(
                    selectedPreviewItem = item,
                    selectedDetails = cachedWithLogo,
                    isLoadingDetails = false,
                    detailsError = null,
                    streamPickerVisible = false,
                    streamError = null,
                    relatedItems = emptyList(),
                    relatedPage = 0,
                    hasMoreRelated = true,
                    isLoadingRelated = false,
                    isLoadingMoreRelated = false
                )
            }
            loadRelatedForDetails(cachedWithLogo)
            val needsEnrich = cachedWithLogo.logoUrl.isNullOrBlank() ||
                cachedWithLogo.castMembers.isEmpty() ||
                cachedWithLogo.castMembers.none { !it.imageUrl.isNullOrBlank() }
            if (needsEnrich) {
                detailsEnrichJob = viewModelScope.launch {
                    val enriched = runCatching { metadataEnricher.enrichDetails(cachedWithLogo) }.getOrNull() ?: return@launch
                    enriched.logoUrl?.let { app.prefetchImage(it, enriched.posterHeaders, sizePx = 0) }
                    val merged = mergeDetailsWithEnrichment(cachedWithLogo, enriched)
                    putCachedDetails(merged)
                    _uiState.update { cur ->
                        val active = cur.selectedDetails
                        if (active != null && active.url == cachedWithLogo.url && active.providerName == cachedWithLogo.providerName) {
                            cur.copy(selectedDetails = mergeDetailsWithEnrichment(active, enriched))
                        } else cur
                    }
                    if (cachedWithLogo.tags.isEmpty() && enriched.tags.isNotEmpty()) {
                        loadRelatedForDetails(merged)
                    }
                }
            }
            return
        }

        // Instant open: seed UI with preview item + cached title PNG immediately — zero dead Loading wall!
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
            logoUrl = existingHeroLogo,
            tags = item.tags
        )
        _uiState.update {
            it.copy(
                selectedPreviewItem = item,
                selectedDetails = seedDetails,
                isLoadingDetails = true,
                detailsError = null,
                streamPickerVisible = false,
                streamError = null,
                relatedItems = emptyList(),
                relatedPage = 0,
                hasMoreRelated = true,
                isLoadingRelated = false,
                isLoadingMoreRelated = false
            )
        }
        loadRelatedForDetails(seedDetails)

        // Run metadata enrichment (Title PNG + Cast portraits + IMDb ID) in PARALLEL with provider load()
        detailsEnrichJob = viewModelScope.launch {
            val enriched = runCatching { metadataEnricher.enrichDetails(seedDetails) }.getOrNull() ?: return@launch
            enriched.logoUrl?.takeIf { it.isNotBlank() }?.let {
                app.prefetchImage(it, enriched.posterHeaders, sizePx = 0)
            }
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

    /**
     * Opens the Select Source stream picker directly for a poster item without opening DetailsScreen.
     */
    fun chooseStreamDirectly(item: MediaItem) {
        if (item.url.startsWith("cinemeta://") || item.url.startsWith("tmdb://")) {
            openRelatedItem(item)
            return
        }
        streamPickerJob?.cancel()
        pendingActionJob?.cancel()

        val cachedLogo = _uiState.value.heroLogoUrls[item.id]
            ?: logoTitleCache[normalizeLogoKey(item.title)]
        val cachedDetails = getCachedDetails(item.providerName, item.url)
        val seedDetails = cachedDetails ?: MediaDetails(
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
            logoUrl = cachedLogo
        )

        _uiState.update {
            it.copy(
                streamPickerVisible = true,
                streamPickerDownloadMode = false,
                streamPickerStandaloneDetails = seedDetails,
                isLoadingStreams = true,
                streamError = null,
                pendingStreamTitle = item.title,
                pendingEpisodeData = "",
                pendingEpisodeItem = null,
                foundStreams = emptyList(),
                foundSubtitles = emptyList()
            )
        }

        streamPickerJob = viewModelScope.launch {
            val det = if (cachedDetails != null && (cachedDetails.movieDataUrl != null || cachedDetails.episodes.isNotEmpty())) {
                cachedDetails
            } else {
                mediaRepo.loadDetails(item.url, item.providerName).getOrElse { err ->
                    _uiState.update { cur ->
                        if (cur.streamPickerStandaloneDetails?.url != item.url) return@update cur
                        cur.copy(
                            isLoadingStreams = false,
                            streamError = err.message ?: "Unable to fetch details from ${item.providerName}"
                        )
                    }
                    return@launch
                }.let { loaded ->
                    val withLogo = if (loaded.logoUrl.isNullOrBlank() && !cachedLogo.isNullOrBlank()) {
                        loaded.copy(logoUrl = cachedLogo)
                    } else loaded
                    putCachedDetails(withLogo)
                    withLogo
                }
            }

            val mediaId = "${det.providerName}::${det.url}"
            val cw = _uiState.value.continueWatching.firstOrNull { it.id == mediaId }
            val resumeEp = cw?.episodeData?.let { d -> det.episodes.firstOrNull { it.data == d } }
            val primaryEp = if (det.movieDataUrl == null) resumeEp ?: det.episodes.firstOrNull() else null
            val primaryData = primaryEp?.data ?: det.movieDataUrl ?: det.episodes.firstOrNull()?.data
            if (primaryData.isNullOrBlank()) {
                _uiState.update { cur ->
                    if (cur.streamPickerStandaloneDetails?.url != item.url) return@update cur
                    cur.copy(
                        streamPickerStandaloneDetails = det,
                        isLoadingStreams = false,
                        streamError = "No playable link found from ${det.providerName}"
                    )
                }
                return@launch
            }

            val label = if (primaryEp != null) {
                "S${primaryEp.season} E${primaryEp.episode} • ${primaryEp.name}"
            } else det.title
            val cacheKey = streamsCacheKey(det.providerName, primaryData)
            val cachedStreams = episodeStreamsCache[cacheKey]?.takeIf { it.first.isNotEmpty() }
            if (cachedStreams != null) {
                val sortedCached = sortByPreferredQuality(
                    com.scold.app.data.provider.StreamUrlHelper.dedupeStreams(cachedStreams.first)
                )
                _uiState.update { cur ->
                    if (cur.streamPickerStandaloneDetails?.url != item.url) return@update cur
                    cur.copy(
                        streamPickerStandaloneDetails = det,
                        isLoadingStreams = false,
                        streamError = null,
                        pendingStreamTitle = label,
                        pendingEpisodeData = primaryData,
                        pendingEpisodeItem = primaryEp,
                        foundStreams = sortedCached,
                        foundSubtitles = cachedStreams.second
                    )
                }
                return@launch
            }

            _uiState.update { cur ->
                if (cur.streamPickerStandaloneDetails?.url != item.url) return@update cur
                cur.copy(
                    streamPickerStandaloneDetails = det,
                    pendingStreamTitle = label,
                    pendingEpisodeData = primaryData,
                    pendingEpisodeItem = primaryEp,
                    isLoadingStreams = true,
                    streamError = null
                )
            }

            val res = mediaRepo.loadLinks(
                data = primaryData,
                providerName = det.providerName,
                fastMode = false,
                onStreamFound = { stream ->
                    _uiState.update { cur ->
                        if (cur.pendingEpisodeData != primaryData) return@update cur
                        val merged = com.scold.app.data.provider.StreamUrlHelper.dedupeStreams(cur.foundStreams + stream)
                        if (merged.size == cur.foundStreams.size) return@update cur
                        val sortedLive = sortByPreferredQuality(merged)
                        episodeStreamsCache[cacheKey] = sortedLive to cur.foundSubtitles
                        cur.copy(foundStreams = sortedLive)
                    }
                },
                onSubtitleFound = { sub ->
                    _uiState.update { cur ->
                        if (cur.pendingEpisodeData != primaryData) return@update cur
                        if (cur.foundSubtitles.any { it.url == sub.url }) return@update cur
                        val subs = cur.foundSubtitles + sub
                        if (cur.foundStreams.isNotEmpty()) {
                            episodeStreamsCache[cacheKey] = cur.foundStreams to subs
                        }
                        cur.copy(foundSubtitles = subs)
                    }
                }
            )
            res.onSuccess { (streams, subtitles) ->
                val sorted = sortByPreferredQuality(
                    com.scold.app.data.provider.StreamUrlHelper.dedupeStreams(streams)
                )
                if (sorted.isNotEmpty()) {
                    episodeStreamsCache[cacheKey] = sorted to subtitles
                }
                _uiState.update { cur ->
                    if (cur.pendingEpisodeData != primaryData) return@update cur
                    cur.copy(
                        isLoadingStreams = false,
                        foundStreams = sorted,
                        foundSubtitles = subtitles,
                        streamError = if (sorted.isEmpty()) "No playable streams found from ${det.providerName}" else null
                    )
                }
            }.onFailure { err ->
                _uiState.update { cur ->
                    if (cur.pendingEpisodeData != primaryData) return@update cur
                    cur.copy(
                        isLoadingStreams = false,
                        streamError = err.message ?: "Failed to extract streams"
                    )
                }
            }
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
            val best = com.scold.app.data.provider.TitleMatcher.findBestMatch(
                candidates = hits,
                targetTitle = credit.title,
                targetYear = credit.year,
                targetType = credit.type
            )

            if (best != null) {
                dismissCastProfile()
                openDetails(best)
            } else {
                showStatus("\"${credit.title}\" isn't available in your active extensions")
            }
        }
    }

    /**
     * Switches the currently open Details page directly to another installed source
     * without leaving Details or jumping to Search.
     */
    fun switchDetailsToProvider(
        title: String,
        targetProvider: String,
        yearHint: Int? = null,
        typeHint: String = "",
        onDone: (Boolean) -> Unit = {}
    ) {
        val cleanTitle = com.scold.app.data.provider.TitleMatcher.cleanTitle(title)
        if (cleanTitle.isBlank() || targetProvider.isBlank()) {
            onDone(false)
            return
        }
        switchSourceJob?.cancel()
        _uiState.update { it.copy(isSwitchingSource = true, switchingTargetProvider = targetProvider) }
        switchSourceJob = viewModelScope.launch {
            val hits = runCatching { mediaRepo.search(cleanTitle, targetProvider) }
                .getOrDefault(emptyList())
                .ifEmpty {
                    val shortTitle = cleanTitle.split(":", "-", "–").firstOrNull()?.trim().orEmpty()
                    if (shortTitle.length >= 3 && !shortTitle.equals(cleanTitle, true)) {
                        runCatching { mediaRepo.search(shortTitle, targetProvider) }.getOrDefault(emptyList())
                    } else emptyList()
                }
            val best = com.scold.app.data.provider.TitleMatcher.findBestMatch(
                candidates = hits,
                targetTitle = cleanTitle,
                targetYear = yearHint,
                targetType = typeHint
            )

            if (best != null) {
                _uiState.update { it.copy(isSwitchingSource = false, switchingTargetProvider = null) }
                showStatus("Switched to $targetProvider")
                onDone(true)
                openDetails(best)
            } else {
                _uiState.update { it.copy(isSwitchingSource = false, switchingTargetProvider = null) }
                showStatus("\"$cleanTitle\" not found on $targetProvider")
                onDone(false)
            }
        }
    }

    /**
     * Loads genuinely related movies or series matching the active title's genres & type
     * with unlimited scrolling (seeded from provider recommendations when relevant, then
     * Cinemeta genre-matched catalog pages with zero page-count limit).
     */
    fun loadRelatedForDetails(details: MediaDetails) {
        relatedJob?.cancel()
        val keyUrl = details.url
        val keyProv = details.providerName
        val normSelf = details.title.lowercase().replace(Regex("[^a-z0-9]+"), "")
        relatedJob = viewModelScope.launch {
            _uiState.update {
                if (it.selectedPreviewItem?.url != keyUrl && it.selectedDetails?.url != keyUrl) return@update it
                it.copy(isLoadingRelated = true, relatedPage = 0, hasMoreRelated = true)
            }
            val page1 = runCatching {
                metadataEnricher.fetchRelatedCatalogPage(
                    title = details.title,
                    type = details.type,
                    tags = details.tags,
                    page = 1
                )
            }.getOrDefault(emptyList())
            val filteredPage1 = page1.filter {
                val n = it.title.lowercase().replace(Regex("[^a-z0-9]+"), "")
                n.isNotBlank() && n != normSelf
            }
            val fallbackRecs = if (filteredPage1.isEmpty()) details.recommendations else emptyList()
            val initial = (filteredPage1.ifEmpty { fallbackRecs }).distinctBy {
                it.title.lowercase().replace(Regex("[^a-z0-9]+"), "")
            }
            _uiState.update { cur ->
                if (cur.selectedPreviewItem?.url != keyUrl && cur.selectedDetails?.url != keyUrl) return@update cur
                cur.copy(
                    relatedItems = initial,
                    relatedPage = 1,
                    hasMoreRelated = page1.isNotEmpty(),
                    isLoadingRelated = false,
                    isLoadingMoreRelated = false
                )
            }
        }
    }

    fun loadMoreRelated() {
        val st = _uiState.value
        val det = st.selectedDetails ?: return
        if (st.isLoadingRelated || st.isLoadingMoreRelated || !st.hasMoreRelated) return
        val nextPage = (st.relatedPage + 1).coerceAtLeast(2)
        val keyUrl = det.url
        val normSelf = det.title.lowercase().replace(Regex("[^a-z0-9]+"), "")
        relatedJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMoreRelated = true) }
            val more = runCatching {
                metadataEnricher.fetchRelatedCatalogPage(
                    title = det.title,
                    type = det.type,
                    tags = det.tags,
                    page = nextPage
                )
            }.getOrDefault(emptyList())
            _uiState.update { cur ->
                if (cur.selectedDetails?.url != keyUrl) return@update cur
                val existingKeys = cur.relatedItems.map {
                    it.title.lowercase().replace(Regex("[^a-z0-9]+"), "")
                }.toSet()
                val fresh = more.filter {
                    val k = it.title.lowercase().replace(Regex("[^a-z0-9]+"), "")
                    k.isNotBlank() && k != normSelf && k !in existingKeys
                }
                cur.copy(
                    relatedItems = cur.relatedItems + fresh,
                    relatedPage = nextPage,
                    hasMoreRelated = more.isNotEmpty(),
                    isLoadingMoreRelated = false
                )
            }
        }
    }

    fun openRelatedItem(item: MediaItem) {
        if (!item.url.startsWith("cinemeta://") && !item.url.startsWith("tmdb://")) {
            openDetails(item)
            return
        }
        castCreditJob?.cancel()
        showStatus("Opening \"${item.title}\"…")
        castCreditJob = viewModelScope.launch {
            val hits = runCatching { mediaRepo.search(item.title) }.getOrDefault(emptyList())
            val best = com.scold.app.data.provider.TitleMatcher.findBestMatch(
                candidates = hits,
                targetTitle = item.title,
                targetYear = item.year,
                targetType = item.type
            )
            if (best != null) {
                openDetails(best)
            } else {
                showStatus("\"${item.title}\" isn't available on your active sources")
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

    fun refreshCurrentDetails() {
        val item = _uiState.value.selectedPreviewItem ?: return
        val key = "${item.providerName}::${item.url}"
        synchronized(detailsCache) { detailsCache.remove(key) }
        openDetails(item)
    }

    fun refreshCurrentCastProfile() {
        val profile = _uiState.value.castProfile ?: return
        openCastProfile(profile.actor)
    }

    fun cancelDirectPlay() {
        directPlayJob?.cancel()
        directPlayJob = null
    }

    /**
     * In-memory session cache holding loaded streams/subtitles per (provider, episodeData)
     * until the APK process closes, powering instant Details "Select Source" & Download tabs.
     */
    private val episodeStreamsCache =
        java.util.concurrent.ConcurrentHashMap<String, Pair<List<StreamSource>, List<SubtitleItem>>>()

    private fun streamsCacheKey(providerName: String, data: String): String =
        "${providerName.trim().lowercase()}::${data.trim()}"

    private fun appendLivePlayerStream(
        stream: StreamSource,
        mediaId: String,
        episodeData: String,
        requestId: Long,
        stickyKey: String?,
        targetHost: String,
        targetQuality: Int,
        targetStableId: String = "",
        saveSourceToTemp: Boolean,
        title: String,
        providerName: String,
        type: String,
        season: Int?,
        episodeNum: Int?,
        episodeLabel: String,
        resumePositionMs: Long,
        durationMs: Long
    ) {
        if (requestId != activeSourceRequestId) return
        val hasStickyTarget = !stickyKey.isNullOrBlank() || targetStableId.isNotBlank() || targetHost.isNotBlank()
        _uiState.update { st ->
            val req = st.playerRequest ?: return@update st
            if (req.episodeRequestId != requestId || req.mediaId != mediaId) return@update st
            if (episodeData.isNotBlank() && req.episodeData.isNotBlank() && req.episodeData != episodeData) return@update st
            val updatedStreams = com.scold.app.data.provider.StreamUrlHelper.dedupeStreams(req.preloadedStreams + stream)
            if (updatedStreams.size == req.preloadedStreams.size) return@update st

            // If previous/sticky source is found during scan, move it to index 0 and start streaming
            // immediately while remaining sources continue scanning in background!
            val matchedSticky = if (hasStickyTarget && req.waitForAllSourcesBeforePlay) {
                findMatchingStream(
                    sortedStreams = updatedStreams,
                    savedKey = stickyKey.orEmpty(),
                    targetHost = targetHost,
                    targetQuality = targetQuality,
                    providerName = providerName,
                    targetStableId = targetStableId
                )
            } else null

            val finalStreams = if (matchedSticky != null) {
                listOf(matchedSticky) + updatedStreams.filterNot { it.url == matchedSticky.url }
            } else updatedStreams

            // Keep waiting until the full source scan completes so selection never jumps prematurely.
            val shouldKeepWaiting = req.waitForAllSourcesBeforePlay

            if (episodeData.isNotBlank() && providerName.isNotBlank()) {
                episodeStreamsCache[streamsCacheKey(providerName, episodeData)] = finalStreams to req.preloadedSubtitles
            }

            st.copy(
                playerRequest = req.copy(
                    preloadedStreams = finalStreams,
                    selectedSourceKey = stickyKey ?: req.selectedSourceKey,
                    selectedStableSourceId = targetStableId.takeIf { it.isNotBlank() } ?: req.selectedStableSourceId,
                    isLoadingStreams = true,
                    sourceLoadState = com.scold.app.data.model.SourceLoadState.LOADING,
                    streamLoadError = null,
                    waitForAllSourcesBeforePlay = shouldKeepWaiting,
                    loadingStatusText = "Scanning all sources… (${finalStreams.size} found)"
                )
            )
        }
    }

    private fun appendLivePlayerSubtitle(
        sub: SubtitleItem,
        expectedMediaId: String? = null,
        expectedRequestId: Long? = null
    ) {
        if (expectedRequestId != null && expectedRequestId != activeSourceRequestId) return
        _uiState.update { st ->
            val req = st.playerRequest ?: return@update st
            if (expectedMediaId != null && req.mediaId != expectedMediaId) return@update st
            if (expectedRequestId != null && req.episodeRequestId != expectedRequestId) return@update st
            if (req.preloadedSubtitles.any { it.url == sub.url }) return@update st
            st.copy(playerRequest = req.copy(preloadedSubtitles = req.preloadedSubtitles + sub))
        }
    }

    /**
     * Reloads/discovers all remaining online sources for the currently playing movie or episode
     * without stopping or resetting playback position. Uses smart deduplication so identical
     * entries never duplicate, and displays "All sources loaded" when no new sources exist.
     */
    fun reloadPlayerSources(currentRequest: PlayerLaunchRequest) {
        val data = currentRequest.episodeData
        if (data.isBlank() || data.startsWith("offline://") || currentRequest.providerName.isBlank()) {
            showStatus("No online episode reference available to reload sources.")
            return
        }
        directPlayJob?.cancel()
        val requestId = nextSourceRequestId()
        val beforeCount = com.scold.app.data.provider.StreamUrlHelper.dedupeStreams(currentRequest.preloadedStreams).size
        _uiState.update { st ->
            val req = st.playerRequest ?: return@update st
            if (req.mediaId != currentRequest.mediaId) return@update st
            st.copy(
                playerRequest = req.copy(
                    preloadedStreams = com.scold.app.data.provider.StreamUrlHelper.dedupeStreams(req.preloadedStreams),
                    isLoadingStreams = true,
                    sourceLoadState = com.scold.app.data.model.SourceLoadState.LOADING,
                    streamLoadError = null,
                    loadingStatusText = "Reloading all sources…",
                    episodeRequestId = requestId,
                    waitForAllSourcesBeforePlay = false
                )
            )
        }
        directPlayJob = viewModelScope.launch {
            val res = mediaRepo.loadLinks(
                data = data,
                providerName = currentRequest.providerName,
                fastMode = false,
                preferredSourceKey = currentRequest.selectedSourceKey,
                onStreamFound = { stream ->
                    if (requestId != activeSourceRequestId) return@loadLinks
                    _uiState.update { st ->
                        val req = st.playerRequest ?: return@update st
                        if (req.episodeRequestId != requestId || req.mediaId != currentRequest.mediaId) return@update st
                        val merged = com.scold.app.data.provider.StreamUrlHelper.dedupeStreams(req.preloadedStreams + stream)
                        if (merged.size == req.preloadedStreams.size) return@update st
                        episodeStreamsCache[streamsCacheKey(currentRequest.providerName, data)] = merged to req.preloadedSubtitles
                        st.copy(
                            playerRequest = req.copy(
                                preloadedStreams = merged,
                                isLoadingStreams = true,
                                sourceLoadState = com.scold.app.data.model.SourceLoadState.LOADING,
                                loadingStatusText = "Found ${merged.size} source${if (merged.size == 1) "" else "s"} · loading more…"
                            )
                        )
                    }
                },
                onSubtitleFound = { sub ->
                    appendLivePlayerSubtitle(sub, currentRequest.mediaId, requestId)
                }
            )
            if (requestId != activeSourceRequestId) return@launch
            res.onSuccess { (streams, subs) ->
                var addedCount = 0
                _uiState.update { st ->
                    val req = st.playerRequest ?: return@update st
                    if (req.episodeRequestId != requestId || req.mediaId != currentRequest.mediaId) return@update st
                    val mergedSubs = (req.preloadedSubtitles + subs).distinctBy { it.url }
                    val mergedStreams = com.scold.app.data.provider.StreamUrlHelper.dedupeStreams(req.preloadedStreams + streams)
                    addedCount = (mergedStreams.size - beforeCount).coerceAtLeast(0)
                    if (mergedStreams.isNotEmpty()) {
                        episodeStreamsCache[streamsCacheKey(currentRequest.providerName, data)] = mergedStreams to mergedSubs
                    }
                    st.copy(
                        playerRequest = req.copy(
                            preloadedStreams = mergedStreams,
                            preloadedSubtitles = mergedSubs,
                            isLoadingStreams = false,
                            sourceLoadState = if (mergedStreams.isNotEmpty()) {
                                com.scold.app.data.model.SourceLoadState.LOADED
                            } else {
                                com.scold.app.data.model.SourceLoadState.EMPTY
                            },
                            loadingStatusText = if (addedCount == 0 && mergedStreams.isNotEmpty()) "All sources loaded" else ""
                        )
                    )
                }
                if (addedCount == 0) {
                    showStatus("All sources loaded")
                } else {
                    showStatus("Loaded $addedCount new source${if (addedCount == 1) "" else "s"}")
                }
            }.onFailure { err ->
                _uiState.update { st ->
                    val req = st.playerRequest ?: return@update st
                    if (req.episodeRequestId != requestId || req.mediaId != currentRequest.mediaId) return@update st
                    st.copy(
                        playerRequest = req.copy(
                            isLoadingStreams = false,
                            sourceLoadState = if (req.preloadedStreams.isNotEmpty()) {
                                com.scold.app.data.model.SourceLoadState.LOADED
                            } else {
                                com.scold.app.data.model.SourceLoadState.ERROR
                            },
                            streamLoadError = if (req.preloadedStreams.isEmpty()) err.message ?: "Failed to reload sources" else null,
                            loadingStatusText = ""
                        )
                    )
                }
            }
        }
    }

    private fun fetchPlayerLogoAsync(
        mediaId: String,
        title: String,
        type: String,
        year: Int? = null,
        url: String = "",
        providerName: String = ""
    ) {
        val cachedLogo = _uiState.value.heroLogoUrls[mediaId]
        if (!cachedLogo.isNullOrBlank()) {
            _uiState.update { st ->
                val req = st.playerRequest
                val nextReq = if (req != null && req.mediaId == mediaId && req.logoUrl.isNullOrBlank()) {
                    req.copy(logoUrl = cachedLogo)
                } else req
                st.copy(playerRequest = nextReq)
            }
            return
        }
        viewModelScope.launch {
            val item = MediaItem(title = title, url = url, providerName = providerName, type = type, year = year)
            val resolved = runCatching { metadataEnricher.resolveLogoUrl(item) }.getOrNull()?.takeIf { it.isNotBlank() } ?: return@launch
            _uiState.update { st ->
                val nextLogos = st.heroLogoUrls + (mediaId to resolved)
                val req = st.playerRequest
                val nextReq = if (req != null && req.mediaId == mediaId && req.logoUrl.isNullOrBlank()) {
                    req.copy(logoUrl = resolved)
                } else req
                st.copy(heroLogoUrls = nextLogos, playerRequest = nextReq)
            }
        }
    }

    private fun canonicalSourceKey(stream: StreamSource): String =
        com.scold.app.data.store.SelectedSourceTempStore.canonicalSourceKey(stream)

    private fun findMatchingStream(
        sortedStreams: List<StreamSource>,
        savedKey: String,
        targetHost: String = "",
        targetQuality: Int = 0,
        providerName: String = "",
        targetStableId: String = ""
    ): StreamSource? =
        com.scold.app.data.store.SelectedSourceTempStore.findBestMatch(
            streams = sortedStreams,
            targetKey = savedKey,
            targetHost = targetHost,
            targetQuality = targetQuality,
            providerName = providerName,
            targetStableId = targetStableId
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
        val stableId = com.scold.app.data.store.SelectedSourceTempStore.stableSourceId(
            providerName.ifBlank { _uiState.value.playerRequest?.takeIf { it.mediaId == mediaId }?.providerName.orEmpty() },
            stream
        )
        val host = com.scold.app.data.store.SelectedSourceTempStore.extractHostGroup("${stream.source} ${stream.name}")
        val updatedMap = _uiState.value.mediaSources + (mediaId to key)
        val prevCw = _uiState.value.continueWatching
        val updatedCw = prevCw.map { cw ->
            if (cw.id == mediaId) cw.copy(lastSourceKey = stableId.ifBlank { key }) else cw
        }
        val cwChanged = updatedCw != prevCw

        _uiState.update { st ->
            st.copy(
                mediaSources = updatedMap,
                continueWatching = updatedCw,
                playerRequest = st.playerRequest?.let { req ->
                    if (req.mediaId == mediaId) req.copy(
                        selectedSourceKey = key,
                        selectedStableSourceId = stableId,
                        awaitManualSourceSelection = false,
                        waitForAllSourcesBeforePlay = false,
                        sourceLoadState = if (req.preloadedStreams.isNotEmpty() && !req.isLoadingStreams) {
                            com.scold.app.data.model.SourceLoadState.LOADED
                        } else req.sourceLoadState
                    ) else req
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
            val cacheKey = streamsCacheKey(details.providerName, data)
            val cached = episodeStreamsCache[cacheKey]?.takeIf { it.first.isNotEmpty() }
            if (cached != null) {
                val sortedCached = sortByPreferredQuality(
                    com.scold.app.data.provider.StreamUrlHelper.dedupeStreams(cached.first)
                )
                _uiState.update {
                    it.copy(
                        isLoadingStreams = false,
                        streamError = null,
                        streamPickerVisible = true,
                        streamPickerDownloadMode = downloadMode,
                        pendingStreamTitle = label,
                        pendingEpisodeData = data,
                        pendingEpisodeItem = episode,
                        foundStreams = sortedCached,
                        foundSubtitles = cached.second
                    )
                }
                return@launch
            }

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
                        val merged = com.scold.app.data.provider.StreamUrlHelper.dedupeStreams(cur.foundStreams + stream)
                        if (merged.size == cur.foundStreams.size) return@update cur
                        val sortedLive = sortByPreferredQuality(merged)
                        episodeStreamsCache[cacheKey] = sortedLive to cur.foundSubtitles
                        cur.copy(foundStreams = sortedLive)
                    }
                },
                onSubtitleFound = { sub ->
                    _uiState.update { cur ->
                        if (cur.pendingEpisodeData != data) return@update cur
                        if (cur.foundSubtitles.any { it.url == sub.url }) return@update cur
                        val subs = cur.foundSubtitles + sub
                        if (cur.foundStreams.isNotEmpty()) {
                            episodeStreamsCache[cacheKey] = cur.foundStreams to subs
                        }
                        cur.copy(foundSubtitles = subs)
                    }
                }
            )
            res.onSuccess { (streams, subtitles) ->
                val sorted = sortByPreferredQuality(
                    com.scold.app.data.provider.StreamUrlHelper.dedupeStreams(streams)
                )
                if (sorted.isNotEmpty()) {
                    episodeStreamsCache[cacheKey] = sorted to subtitles
                }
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
        val requestId = nextSourceRequestId()
        val mediaId = "${details.providerName}::${details.url}"
        val tempRec = tempStore.get(mediaId)
        val resumeProgress = if (_uiState.value.settings.resumePlayback) {
            getSavedEpisodeProgress(
                mediaId = mediaId,
                episodeData = episode?.data ?: data,
                season = episode?.season,
                episode = episode?.episode,
                preferredSourceId = tempRec?.stableSourceId
            )
        } else null
        val resumeItem = if (_uiState.value.settings.resumePlayback) {
            _uiState.value.continueWatching.firstOrNull {
                it.id == mediaId &&
                    it.season == episode?.season &&
                    it.episode == episode?.episode &&
                    (episode == null || it.episodeData == episode.data)
            }
        } else null
        val startPosMs = resumeProgress?.first ?: 0L
        val knownDurMs = resumeProgress?.second ?: 0L
        val stickyKey = resolveStickySourceKey(
            mediaId = mediaId,
            cwItem = resumeItem,
            isEpisodeChange = episode != null && (tempRec != null || _uiState.value.mediaSources.containsKey(mediaId))
        )
        val targetHost = tempRec?.hostGroup.orEmpty()
        val targetQuality = tempRec?.quality ?: 0
        val targetStableId = tempRec?.stableSourceId.orEmpty()
        val label = if (episode != null) "S${episode.season} E${episode.episode} • ${episode.name}" else ""
        val nextEp = if (episode != null) {
            val idx = details.episodes.indexOfFirst { it.data == episode.data }
            if (idx in 0 until details.episodes.lastIndex) details.episodes[idx + 1] else null
        } else null

        val useBuiltInDirect = _uiState.value.settings.defaultPlayer != "External"
        if (useBuiltInDirect) {
            val initialReq = PlayerLaunchRequest(
                mediaId = mediaId,
                title = details.title,
                subtitle = label,
                mediaUrl = details.url,
                providerName = details.providerName,
                posterUrl = details.posterUrl,
                backgroundUrl = details.backgroundUrl ?: details.posterUrl,
                logoUrl = details.logoUrl ?: _uiState.value.heroLogoUrls[mediaId],
                contentRating = details.contentRating,
                type = details.type,
                episodeData = data,
                season = episode?.season,
                episode = episode?.episode,
                startPositionMs = startPosMs,
                preloadedStreams = emptyList(),
                preloadedSubtitles = emptyList(),
                nextEpisode = nextEp,
                allEpisodes = details.episodes,
                selectedSourceKey = stickyKey,
                selectedStableSourceId = targetStableId.takeIf { it.isNotBlank() },
                savedSubtitleLang = tempRec?.subtitleLang,
                savedPlaybackSpeed = tempRec?.playbackSpeed,
                savedResizeMode = tempRec?.resizeMode,
                isLoadingStreams = true,
                sourceLoadState = com.scold.app.data.model.SourceLoadState.LOADING,
                loadingStatusText = "Loading all available sources…",
                episodeRequestId = requestId,
                waitForAllSourcesBeforePlay = true
            )
            _uiState.update {
                it.copy(
                    streamPickerVisible = false,
                    sourceUnavailablePrompt = null,
                    playerRequest = initialReq
                )
            }
            if (initialReq.logoUrl.isNullOrBlank()) {
                fetchPlayerLogoAsync(mediaId, details.title, details.type, details.year, details.url, details.providerName)
            }
        }

        directPlayJob = viewModelScope.launch {
            val res = mediaRepo.loadLinks(
                data = data,
                providerName = details.providerName,
                fastMode = false,
                preferredSourceKey = stickyKey,
                onStreamFound = { stream ->
                    if (useBuiltInDirect) {
                        appendLivePlayerStream(
                            stream = stream,
                            mediaId = mediaId,
                            episodeData = data,
                            requestId = requestId,
                            stickyKey = stickyKey,
                            targetHost = targetHost,
                            targetQuality = targetQuality,
                            targetStableId = targetStableId,
                            saveSourceToTemp = true,
                            title = details.title,
                            providerName = details.providerName,
                            type = details.type,
                            season = episode?.season,
                            episodeNum = episode?.episode,
                            episodeLabel = label,
                            resumePositionMs = startPosMs,
                            durationMs = knownDurMs
                        )
                    }
                },
                onSubtitleFound = { sub ->
                    appendLivePlayerSubtitle(sub, mediaId, requestId)
                }
            )
            if (requestId != activeSourceRequestId) return@launch

            res.onSuccess { (streams, subs) ->
                val sorted = sortByPreferredQuality(streams).distinctBy { it.url.trim().trimEnd('/') }
                if (!useBuiltInDirect) {
                    if (sorted.isEmpty()) {
                        showStatus("No playable streams found from ${details.providerName}")
                    } else {
                        val chosen = stickyKey?.let {
                            findMatchingStream(sorted, it, targetHost, targetQuality, details.providerName, targetStableId)
                        } ?: sorted.first()
                        launchPlayerWithStream(
                            details = details,
                            selectedStream = chosen,
                            allStreams = sorted,
                            subtitles = subs,
                            episode = episode,
                            resumePositionMs = startPosMs,
                            lockedSourceKey = stickyKey ?: canonicalSourceKey(chosen),
                            saveSourceToTemp = stickyKey == null
                        )
                    }
                    return@onSuccess
                }

                if (sorted.isEmpty()) {
                    _uiState.update { st ->
                        val req = st.playerRequest ?: return@update st
                        if (req.episodeRequestId != requestId || req.mediaId != mediaId || req.episodeData != data) return@update st
                        if (req.preloadedStreams.isNotEmpty()) {
                            st.copy(
                                playerRequest = req.copy(
                                    isLoadingStreams = false,
                                    sourceLoadState = com.scold.app.data.model.SourceLoadState.LOADED,
                                    loadingStatusText = ""
                                )
                            )
                        } else {
                            st.copy(
                                playerRequest = req.copy(
                                    isLoadingStreams = false,
                                    sourceLoadState = com.scold.app.data.model.SourceLoadState.EMPTY,
                                    streamLoadError = "No playable streams were found from ${details.providerName}.",
                                    loadingStatusText = ""
                                )
                            )
                        }
                    }
                    return@onSuccess
                }

                val match = if (!stickyKey.isNullOrBlank() || targetStableId.isNotBlank()) {
                    findMatchingStream(sorted, stickyKey.orEmpty(), targetHost, targetQuality, details.providerName, targetStableId)
                } else null
                val chosen = match ?: sorted.first()
                val chosenKey = canonicalSourceKey(chosen)
                val chosenStableId = com.scold.app.data.store.SelectedSourceTempStore.stableSourceId(details.providerName, chosen)
                val reordered = listOf(chosen) + sorted.filterNot { it.url == chosen.url }

                if (match == null && stickyKey == null) {
                    val host = com.scold.app.data.store.SelectedSourceTempStore.extractHostGroup("${chosen.source} ${chosen.name}")
                    viewModelScope.launch(Dispatchers.IO) {
                        tempStore.saveSourceSelection(
                            mediaId = mediaId,
                            title = details.title,
                            providerName = details.providerName,
                            type = details.type,
                            stream = chosen,
                            canonicalKey = chosenKey,
                            hostGroup = host,
                            episodeData = data,
                            season = episode?.season,
                            episode = episode?.episode,
                            episodeLabel = label,
                            positionMs = startPosMs,
                            durationMs = knownDurMs,
                            hasWatchedOnce = true
                        )
                    }
                }

                _uiState.update { st ->
                    val req = st.playerRequest ?: return@update st
                    if (req.episodeRequestId != requestId || req.mediaId != mediaId || req.episodeData != data) return@update st
                    val mergedSubs = (req.preloadedSubtitles + subs).distinctBy { it.url }
                    val mergedStreams = (reordered + req.preloadedStreams).distinctBy { it.url.trim().trimEnd('/') }
                    st.copy(
                        playerRequest = req.copy(
                            preloadedStreams = mergedStreams,
                            preloadedSubtitles = mergedSubs,
                            selectedSourceKey = chosenKey,
                            selectedStableSourceId = chosenStableId,
                            isLoadingStreams = false,
                            sourceLoadState = com.scold.app.data.model.SourceLoadState.LOADED,
                            streamLoadError = null,
                            loadingStatusText = ""
                        )
                    )
                }
            }.onFailure { err ->
                if (!useBuiltInDirect) {
                    showStatus("Failed to load streams: ${err.message}")
                    return@onFailure
                }
                _uiState.update { st ->
                    val req = st.playerRequest ?: return@update st
                    if (req.episodeRequestId != requestId || req.mediaId != mediaId || req.episodeData != data) return@update st
                    if (req.preloadedStreams.isNotEmpty()) {
                        st.copy(
                            playerRequest = req.copy(
                                isLoadingStreams = false,
                                sourceLoadState = com.scold.app.data.model.SourceLoadState.LOADED,
                                loadingStatusText = ""
                            )
                        )
                    } else {
                        st.copy(
                            playerRequest = req.copy(
                                isLoadingStreams = false,
                                sourceLoadState = com.scold.app.data.model.SourceLoadState.ERROR,
                                streamLoadError = err.message ?: "Failed to load streams",
                                loadingStatusText = ""
                            )
                        )
                    }
                }
            }
        }
    }

    fun resumeContinueWatchingDirect(cw: ContinueWatchingItem) {
        if (!_uiState.value.settings.directPlayContinueWatching) {
            openDetailsByRef(cw.url, cw.providerName)
            return
        }
        directPlayJob?.cancel()
        val requestId = nextSourceRequestId()
        val tempRec = tempStore.get(cw.id)
        val stickyKey = resolveStickySourceKey(
            mediaId = cw.id,
            cwItem = cw,
            isEpisodeChange = false
        )
        val targetHost = tempRec?.hostGroup.orEmpty()
        val targetQuality = tempRec?.quality ?: 0
        val targetStableId = tempRec?.stableSourceId.orEmpty()
        val useBuiltInDirect = _uiState.value.settings.defaultPlayer != "External"
        var targetData = cw.episodeData?.takeIf { it.isNotBlank() }
            ?: tempRec?.lastEpisodeData?.takeIf { it.isNotBlank() }
            ?: ""

        val resolvedResume = watchProgressRepo.getSavedProgress(
            mediaId = cw.id,
            episodeData = targetData,
            season = cw.season,
            episode = cw.episode,
            preferredSourceId = targetStableId,
            episodeProgressState = _uiState.value.episodeProgress,
            continueWatchingState = _uiState.value.continueWatching
        )
        val startPosMs = resolvedResume?.first ?: cw.positionMs

        if (useBuiltInDirect) {
            val initialReq = PlayerLaunchRequest(
                mediaId = cw.id,
                title = cw.title,
                subtitle = cw.episodeLabel.orEmpty(),
                mediaUrl = cw.url,
                providerName = cw.providerName,
                posterUrl = cw.posterUrl,
                backgroundUrl = cw.backgroundUrl ?: cw.posterUrl,
                logoUrl = _uiState.value.heroLogoUrls[cw.id],
                type = cw.type,
                episodeData = targetData,
                season = cw.season,
                episode = cw.episode,
                startPositionMs = startPosMs,
                preloadedStreams = emptyList(),
                preloadedSubtitles = emptyList(),
                selectedSourceKey = stickyKey,
                selectedStableSourceId = targetStableId.takeIf { it.isNotBlank() },
                savedSubtitleLang = tempRec?.subtitleLang,
                savedPlaybackSpeed = tempRec?.playbackSpeed,
                savedResizeMode = tempRec?.resizeMode,
                isLoadingStreams = true,
                sourceLoadState = com.scold.app.data.model.SourceLoadState.LOADING,
                loadingStatusText = "Resuming playback…",
                episodeRequestId = requestId,
                waitForAllSourcesBeforePlay = true
            )
            _uiState.update { it.copy(sourceUnavailablePrompt = null, playerRequest = initialReq) }
            fetchPlayerLogoAsync(cw.id, cw.title, cw.type, url = cw.url, providerName = cw.providerName)
        }

        directPlayJob = viewModelScope.launch {
            var loadedDetails: MediaDetails? = null
            if (targetData.isBlank()) {
                val detRes = mediaRepo.loadDetails(cw.url, cw.providerName)
                if (requestId != activeSourceRequestId) return@launch
                loadedDetails = detRes.getOrNull()
                targetData = loadedDetails?.movieDataUrl
                    ?: loadedDetails?.episodes?.firstOrNull {
                        it.season == cw.season && it.episode == cw.episode
                    }?.data
                    ?: loadedDetails?.episodes?.firstOrNull()?.data
                    ?: ""
                if (useBuiltInDirect && (loadedDetails != null || targetData.isNotBlank())) {
                    val epList = loadedDetails?.episodes.orEmpty()
                    val epIdx = epList.indexOfFirst { it.data == targetData }
                    val nextEp = if (epIdx in 0 until epList.lastIndex) epList[epIdx + 1] else null
                    _uiState.update { st ->
                        val req = st.playerRequest ?: return@update st
                        if (req.episodeRequestId != requestId || req.mediaId != cw.id) return@update st
                        st.copy(
                            playerRequest = req.copy(
                                episodeData = targetData.ifBlank { req.episodeData },
                                backgroundUrl = loadedDetails?.backgroundUrl ?: req.backgroundUrl,
                                posterUrl = loadedDetails?.posterUrl ?: req.posterUrl,
                                logoUrl = loadedDetails?.logoUrl ?: req.logoUrl,
                                contentRating = loadedDetails?.contentRating ?: req.contentRating,
                                allEpisodes = epList.ifEmpty { req.allEpisodes },
                                nextEpisode = nextEp ?: req.nextEpisode
                            )
                        )
                    }
                }
            }

            if (targetData.isBlank()) {
                if (useBuiltInDirect) {
                    _uiState.update { st ->
                        val req = st.playerRequest ?: return@update st
                        if (req.episodeRequestId != requestId || req.mediaId != cw.id) return@update st
                        st.copy(
                            playerRequest = req.copy(
                                isLoadingStreams = false,
                                sourceLoadState = com.scold.app.data.model.SourceLoadState.EMPTY,
                                streamLoadError = "Could not locate playable episode for ${cw.title}.",
                                loadingStatusText = ""
                            )
                        )
                    }
                } else {
                    openDetailsByRef(cw.url, cw.providerName)
                }
                return@launch
            }

            val res = mediaRepo.loadLinks(
                data = targetData,
                providerName = cw.providerName,
                fastMode = false,
                preferredSourceKey = stickyKey,
                onStreamFound = { stream ->
                    if (useBuiltInDirect) {
                        appendLivePlayerStream(
                            stream = stream,
                            mediaId = cw.id,
                            episodeData = targetData,
                            requestId = requestId,
                            stickyKey = stickyKey,
                            targetHost = targetHost,
                            targetQuality = targetQuality,
                            targetStableId = targetStableId,
                            saveSourceToTemp = true,
                            title = cw.title,
                            providerName = cw.providerName,
                            type = cw.type,
                            season = cw.season,
                            episodeNum = cw.episode,
                            episodeLabel = cw.episodeLabel.orEmpty(),
                            resumePositionMs = startPosMs,
                            durationMs = cw.durationMs
                        )
                    }
                },
                onSubtitleFound = { sub ->
                    appendLivePlayerSubtitle(sub, cw.id, requestId)
                }
            )
            if (requestId != activeSourceRequestId) return@launch

            res.onSuccess { (streams, subs) ->
                val sorted = sortByPreferredQuality(streams).distinctBy { it.url.trim().trimEnd('/') }
                if (!useBuiltInDirect) {
                    if (sorted.isEmpty()) {
                        showStatus("No playable streams found to resume ${cw.title}")
                        return@onSuccess
                    }
                    val chosen = stickyKey?.let {
                        findMatchingStream(sorted, it, targetHost, targetQuality, cw.providerName, targetStableId)
                    } ?: sorted.first()
                    if (!chosen.url.startsWith("file://")) {
                        val fullTitle = if (!cw.episodeLabel.isNullOrBlank()) "${cw.title} • ${cw.episodeLabel}" else cw.title
                        _uiState.update { it.copy(pendingExternalStream = chosen to fullTitle) }
                    }
                    return@onSuccess
                }

                if (sorted.isEmpty()) {
                    _uiState.update { st ->
                        val req = st.playerRequest ?: return@update st
                        if (req.episodeRequestId != requestId || req.mediaId != cw.id) return@update st
                        if (req.preloadedStreams.isNotEmpty()) {
                            st.copy(
                                playerRequest = req.copy(
                                    isLoadingStreams = false,
                                    sourceLoadState = com.scold.app.data.model.SourceLoadState.LOADED,
                                    loadingStatusText = ""
                                )
                            )
                        } else {
                            st.copy(
                                playerRequest = req.copy(
                                    isLoadingStreams = false,
                                    sourceLoadState = com.scold.app.data.model.SourceLoadState.EMPTY,
                                    streamLoadError = "No playable streams were found to resume ${cw.title}.",
                                    loadingStatusText = ""
                                )
                            )
                        }
                    }
                    return@onSuccess
                }

                val match = if (!stickyKey.isNullOrBlank() || targetStableId.isNotBlank()) {
                    findMatchingStream(sorted, stickyKey.orEmpty(), targetHost, targetQuality, cw.providerName, targetStableId)
                } else null
                val chosen = match ?: sorted.first()
                val chosenKey = canonicalSourceKey(chosen)
                val chosenStableId = com.scold.app.data.store.SelectedSourceTempStore.stableSourceId(cw.providerName, chosen)
                val reordered = listOf(chosen) + sorted.filterNot { it.url == chosen.url }

                _uiState.update { st ->
                    val req = st.playerRequest ?: return@update st
                    if (req.episodeRequestId != requestId || req.mediaId != cw.id) return@update st
                    val mergedSubs = (req.preloadedSubtitles + subs).distinctBy { it.url }
                    val mergedStreams = (reordered + req.preloadedStreams).distinctBy { it.url.trim().trimEnd('/') }
                    st.copy(
                        playerRequest = req.copy(
                            preloadedStreams = mergedStreams,
                            preloadedSubtitles = mergedSubs,
                            selectedSourceKey = chosenKey,
                            selectedStableSourceId = chosenStableId,
                            isLoadingStreams = false,
                            sourceLoadState = com.scold.app.data.model.SourceLoadState.LOADED,
                            streamLoadError = null,
                            loadingStatusText = ""
                        )
                    )
                }

                // Enrich episode list & logo/rating metadata in background for series
                if (loadedDetails?.episodes.isNullOrEmpty() && !cw.type.contains("Movie", ignoreCase = true)) {
                    viewModelScope.launch {
                        mediaRepo.loadDetails(cw.url, cw.providerName).onSuccess { det ->
                            if (det.episodes.isNotEmpty() || det.logoUrl != null || det.contentRating != null) {
                                val idx = det.episodes.indexOfFirst { it.data == targetData }
                                val nx = if (idx in 0 until det.episodes.lastIndex) det.episodes[idx + 1] else null
                                _uiState.update { st ->
                                    val cur = st.playerRequest
                                    if (cur != null && cur.episodeRequestId == requestId && cur.mediaId == cw.id && cur.episodeData == targetData) {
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
                if (!useBuiltInDirect) {
                    showStatus("Could not resume: ${err.message}")
                    return@onFailure
                }
                _uiState.update { st ->
                    val req = st.playerRequest ?: return@update st
                    if (req.episodeRequestId != requestId || req.mediaId != cw.id) return@update st
                    if (req.preloadedStreams.isNotEmpty()) {
                        st.copy(
                            playerRequest = req.copy(
                                isLoadingStreams = false,
                                sourceLoadState = com.scold.app.data.model.SourceLoadState.LOADED,
                                loadingStatusText = ""
                            )
                        )
                    } else {
                        st.copy(
                            playerRequest = req.copy(
                                isLoadingStreams = false,
                                sourceLoadState = com.scold.app.data.model.SourceLoadState.ERROR,
                                streamLoadError = err.message ?: "Could not resume playback",
                                loadingStatusText = ""
                            )
                        )
                    }
                }
            }
        }
    }

    fun dismissStreamPicker() {
        streamPickerJob?.cancel()
        streamPickerJob = null
        _uiState.update { it.copy(streamPickerVisible = false, streamPickerStandaloneDetails = null, isLoadingStreams = false) }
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
            val stableId = com.scold.app.data.store.SelectedSourceTempStore.stableSourceId(prompt.playerRequest.providerName, best)
            _uiState.update {
                it.copy(
                    playerRequest = prompt.playerRequest.copy(
                        preloadedStreams = reordered,
                        preloadedSubtitles = prompt.availableSubtitles,
                        selectedSourceKey = key,
                        selectedStableSourceId = stableId,
                        isLoadingStreams = false,
                        sourceLoadState = com.scold.app.data.model.SourceLoadState.LOADED,
                        awaitManualSourceSelection = false
                    )
                )
            }
            rememberSourceChoice(prompt.playerRequest.mediaId, best, providerName = prompt.playerRequest.providerName)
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
        if (prompt.isEpisodeChange && prompt.playerRequest != null) {
            _uiState.update { st ->
                val cur = st.playerRequest ?: prompt.playerRequest
                val mergedStreams = (prompt.availableStreams + cur.preloadedStreams)
                    .distinctBy { it.url.trim().trimEnd('/') }
                val mergedSubs = (prompt.availableSubtitles + cur.preloadedSubtitles)
                    .distinctBy { it.url }
                st.copy(
                    sourceUnavailablePrompt = null,
                    playerRequest = cur.copy(
                        preloadedStreams = mergedStreams,
                        preloadedSubtitles = mergedSubs,
                        isLoadingStreams = false,
                        sourceLoadState = if (mergedStreams.isNotEmpty()) com.scold.app.data.model.SourceLoadState.LOADED else com.scold.app.data.model.SourceLoadState.EMPTY,
                        openSourcesSidebarToken = cur.openSourcesSidebarToken + 1
                    )
                )
            }
            return
        }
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
        val resumeProgress = if (_uiState.value.settings.resumePlayback) {
            getSavedEpisodeProgress(
                mediaId = mediaId,
                episodeData = episode?.data ?: details.movieDataUrl,
                season = episode?.season,
                episode = episode?.episode
            )
        } else null
        launchPlayerWithStream(
            details = details,
            selectedStream = selectedStream,
            allStreams = _uiState.value.foundStreams,
            subtitles = _uiState.value.foundSubtitles,
            episode = episode,
            resumePositionMs = resumeProgress?.first ?: 0L,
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
                    streamPickerStandaloneDetails = null,
                    pendingExternalStream = selectedStream to fullTitle
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                streamPickerVisible = false,
                streamPickerStandaloneDetails = null,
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
                    savedResizeMode = savedRec?.resizeMode,
                    isLoadingStreams = false,
                    sourceLoadState = com.scold.app.data.model.SourceLoadState.LOADED,
                    awaitManualSourceSelection = false,
                    waitForAllSourcesBeforePlay = false
                )
            )
        }
    }

    fun playNextEpisode(currentRequest: PlayerLaunchRequest) {
        val skipFiller = _uiState.value.settings.streamingPrefs.skipFillerEpisodes
        val next = if (skipFiller && currentRequest.allEpisodes.isNotEmpty()) {
            val eps = currentRequest.allEpisodes
            val curIdx = eps.indexOfFirst {
                it.season == (currentRequest.season ?: 1) &&
                    it.episode == (currentRequest.episode ?: 1) &&
                    (it.data == currentRequest.episodeData || currentRequest.episodeData.isBlank())
            }
            val fillerRegex = Regex("\\b(filler|recap|ova\\s*recap|special\\s*recap)\\b", RegexOption.IGNORE_CASE)
            val candidate = if (curIdx >= 0) {
                eps.drop(curIdx + 1).firstOrNull { !fillerRegex.containsMatchIn(it.name) }
            } else null
            candidate ?: currentRequest.nextEpisode
        } else {
            currentRequest.nextEpisode
        } ?: return
        playEpisodeFromPlayer(currentRequest, next)
    }

    fun playEpisodeFromPlayer(currentRequest: PlayerLaunchRequest, target: EpisodeItem) {
        if (currentRequest.isOfflineLocal) {
            val matchedDl = _uiState.value.downloads.firstOrNull { dl ->
                dl.status == DownloadStatus.COMPLETED &&
                    dl.localPath.isNotBlank() &&
                    java.io.File(dl.localPath).exists() &&
                    (dl.mediaId == currentRequest.mediaId ||
                        (dl.title.equals(currentRequest.title, ignoreCase = true) &&
                            dl.providerName.equals(currentRequest.providerName, ignoreCase = true))) &&
                    ((target.data.isNotBlank() && dl.episodeData == target.data) ||
                        target.data == "offline://${dl.id}" ||
                        ((dl.season ?: 1) == target.season && (dl.episode ?: 1) == target.episode))
            }
            if (matchedDl != null) {
                playOfflineDownload(matchedDl)
                return
            }
        }
        directPlayJob?.cancel()
        val requestId = nextSourceRequestId()
        val tempRec = tempStore.get(currentRequest.mediaId)
        val stickyEnabled = _uiState.value.settings.stickySourceAcrossEpisodes
        val prevKey = if (stickyEnabled && !currentRequest.isOfflineLocal) {
            currentRequest.selectedSourceKey?.takeIf { it.isNotBlank() }
                ?: resolveStickySourceKey(
                    mediaId = currentRequest.mediaId,
                    explicitKey = currentRequest.selectedSourceKey,
                    isEpisodeChange = true
                )
        } else null
        val prevStableId = if (stickyEnabled && !currentRequest.isOfflineLocal) {
            currentRequest.selectedStableSourceId?.takeIf { it.isNotBlank() }
                ?: tempRec?.stableSourceId?.takeIf { it.isNotBlank() }
                ?: ""
        } else ""
        val useTempHints = tempRec != null && !prevKey.isNullOrBlank() &&
            tempRec.canonicalSourceKey.equals(prevKey, ignoreCase = true)
        val targetHost = if (useTempHints) tempRec!!.hostGroup else ""
        val targetQuality = if (useTempHints) tempRec!!.quality else 0
        val eps = currentRequest.allEpisodes
        val idx = eps.indexOfFirst {
            it.season == target.season && it.episode == target.episode && it.data == target.data
        }
        val afterNext = if (idx in 0 until eps.lastIndex) eps[idx + 1] else null
        val nextEpLabel = "S${target.season} E${target.episode} • ${target.name}"
        val targetResume = if (_uiState.value.settings.resumePlayback) {
            getSavedEpisodeProgress(
                mediaId = currentRequest.mediaId,
                episodeData = target.data,
                season = target.season,
                episode = target.episode,
                preferredSourceId = prevStableId
            )
        } else null
        val shouldWaitForSticky = !prevKey.isNullOrBlank() || prevStableId.isNotBlank()

        // Switch immediately to the new episode in LOADING state (never show unavailable warning while loading!)
        val immediateReq = currentRequest.copy(
            subtitle = nextEpLabel,
            episodeData = target.data,
            season = target.season,
            episode = target.episode,
            startPositionMs = targetResume?.first ?: 0L,
            preloadedStreams = emptyList(),
            preloadedSubtitles = emptyList(),
            nextEpisode = afterNext,
            isOfflineLocal = false,
            offlineDownloadId = null,
            selectedSourceKey = prevKey,
            selectedStableSourceId = prevStableId.takeIf { it.isNotBlank() },
            savedSubtitleLang = tempRec?.subtitleLang ?: currentRequest.savedSubtitleLang,
            savedPlaybackSpeed = tempRec?.playbackSpeed ?: currentRequest.savedPlaybackSpeed,
            savedResizeMode = tempRec?.resizeMode ?: currentRequest.savedResizeMode,
            isLoadingStreams = true,
            sourceLoadState = com.scold.app.data.model.SourceLoadState.LOADING,
            streamLoadError = null,
            loadingStatusText = "Loading sources for S${target.season} E${target.episode}…",
            episodeRequestId = requestId,
            awaitManualSourceSelection = false,
            waitForAllSourcesBeforePlay = true
        )
        _uiState.update { st ->
            if (st.playerRequest?.mediaId != currentRequest.mediaId) st
            else st.copy(
                sourceUnavailablePrompt = null,
                playerRequest = immediateReq
            )
        }

        directPlayJob = viewModelScope.launch {
            val res = mediaRepo.loadLinks(
                data = target.data,
                providerName = currentRequest.providerName,
                fastMode = false,
                preferredSourceKey = prevKey,
                onStreamFound = { stream ->
                    appendLivePlayerStream(
                        stream = stream,
                        mediaId = currentRequest.mediaId,
                        episodeData = target.data,
                        requestId = requestId,
                        stickyKey = prevKey,
                        targetHost = targetHost,
                        targetQuality = targetQuality,
                        targetStableId = prevStableId,
                        saveSourceToTemp = false,
                        title = currentRequest.title,
                        providerName = currentRequest.providerName,
                        type = currentRequest.type,
                        season = target.season,
                        episodeNum = target.episode,
                        episodeLabel = nextEpLabel,
                        resumePositionMs = targetResume?.first ?: 0L,
                        durationMs = targetResume?.second ?: 0L
                    )
                },
                onSubtitleFound = { sub ->
                    appendLivePlayerSubtitle(sub, currentRequest.mediaId, requestId)
                }
            )
            // Ignore stale async responses if the user switched episodes again
            if (requestId != activeSourceRequestId) return@launch

            res.onSuccess { (streams, subs) ->
                val sorted = sortByPreferredQuality(streams).distinctBy { it.url.trim().trimEnd('/') }
                if (sorted.isEmpty()) {
                    _uiState.update { st ->
                        val active = st.playerRequest ?: return@update st
                        if (active.episodeRequestId != requestId || active.mediaId != currentRequest.mediaId || active.episodeData != target.data) return@update st
                        st.copy(
                            playerRequest = active.copy(
                                isLoadingStreams = false,
                                sourceLoadState = com.scold.app.data.model.SourceLoadState.EMPTY,
                                streamLoadError = "No playable streams found for S${target.season} E${target.episode}.",
                                loadingStatusText = ""
                            )
                        )
                    }
                    return@onSuccess
                }

                // Only decide whether the previous source is available AFTER full discovery finishes!
                val hadPreviousSource = stickyEnabled && (!prevKey.isNullOrBlank() || prevStableId.isNotBlank())
                val match = if (hadPreviousSource) {
                    findMatchingStream(
                        sortedStreams = sorted,
                        savedKey = prevKey.orEmpty(),
                        targetHost = targetHost,
                        targetQuality = targetQuality,
                        providerName = currentRequest.providerName,
                        targetStableId = prevStableId
                    )
                } else null

                if (hadPreviousSource && match == null) {
                    // Never silently switch to an unrelated source: show clear popup with Open Sources action!
                    _uiState.update { st ->
                        val active = st.playerRequest ?: return@update st
                        if (active.episodeRequestId != requestId || active.mediaId != currentRequest.mediaId || active.episodeData != target.data) return@update st
                        val mergedSubs = (active.preloadedSubtitles + subs).distinctBy { it.url }
                        val loadedReq = active.copy(
                            preloadedStreams = sorted,
                            preloadedSubtitles = mergedSubs,
                            isLoadingStreams = false,
                            sourceLoadState = com.scold.app.data.model.SourceLoadState.LOADED,
                            streamLoadError = null,
                            loadingStatusText = "",
                            awaitManualSourceSelection = true
                        )
                        st.copy(
                            playerRequest = loadedReq,
                            sourceUnavailablePrompt = SourceUnavailablePrompt(
                                title = currentRequest.title,
                                missingSource = prevKey ?: prevStableId,
                                message = "Previous source is not available for this episode. Please choose a different source.",
                                isEpisodeChange = true,
                                availableStreams = sorted,
                                availableSubtitles = mergedSubs,
                                episode = target,
                                playerRequest = loadedReq,
                                resumePositionMs = targetResume?.first ?: 0L,
                                mediaId = currentRequest.mediaId,
                                mediaUrl = currentRequest.mediaUrl,
                                providerName = currentRequest.providerName,
                                posterUrl = currentRequest.posterUrl,
                                backgroundUrl = currentRequest.backgroundUrl,
                                type = currentRequest.type,
                                episodeData = target.data,
                                season = target.season,
                                episodeNum = target.episode,
                                subtitleLabel = nextEpLabel
                            )
                        )
                    }
                    return@onSuccess
                }

                val chosen = match ?: sorted.first()
                val reordered = listOf(chosen) + sorted.filterNot { it.url == chosen.url }
                val chosenKey = canonicalSourceKey(chosen)
                val chosenStableId = com.scold.app.data.store.SelectedSourceTempStore.stableSourceId(currentRequest.providerName, chosen)

                _uiState.update { st ->
                    val active = st.playerRequest ?: return@update st
                    if (active.episodeRequestId != requestId || active.mediaId != currentRequest.mediaId || active.episodeData != target.data) return@update st
                    st.copy(
                        playerRequest = active.copy(
                            preloadedStreams = reordered,
                            preloadedSubtitles = (active.preloadedSubtitles + subs).distinctBy { it.url },
                            selectedSourceKey = chosenKey,
                            selectedStableSourceId = chosenStableId,
                            isLoadingStreams = false,
                            sourceLoadState = com.scold.app.data.model.SourceLoadState.LOADED,
                            streamLoadError = null,
                            loadingStatusText = "",
                            awaitManualSourceSelection = false
                        )
                    )
                }
            }.onFailure { err ->
                _uiState.update { st ->
                    val active = st.playerRequest ?: return@update st
                    if (active.episodeRequestId != requestId || active.mediaId != currentRequest.mediaId || active.episodeData != target.data) return@update st
                    st.copy(
                        playerRequest = active.copy(
                            isLoadingStreams = false,
                            sourceLoadState = com.scold.app.data.model.SourceLoadState.ERROR,
                            streamLoadError = err.message ?: "Failed to load streams for S${target.season} E${target.episode}.",
                            loadingStatusText = ""
                        )
                    )
                }
            }
        }
    }

    fun closePlayer() {
        nextSourceRequestId()
        directPlayJob?.cancel()
        directPlayJob = null
        _uiState.update { it.copy(playerRequest = null, sourceUnavailablePrompt = null) }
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

    /**
     * Looks up saved playback progress strictly for the requested episode (or movie when season/episode are null).
     * Never returns another episode's position from the same series.
     */
    private fun getSavedEpisodeProgress(
        mediaId: String,
        episodeData: String?,
        season: Int?,
        episode: Int?,
        preferredSourceId: String? = null
    ): Pair<Long, Long>? = watchProgressRepo.getSavedProgress(
        mediaId = mediaId,
        episodeData = episodeData,
        season = season,
        episode = episode,
        preferredSourceId = preferredSourceId,
        episodeProgressState = _uiState.value.episodeProgress,
        continueWatchingState = _uiState.value.continueWatching
    )

    fun savePlaybackProgress(
        request: PlayerLaunchRequest,
        positionMs: Long,
        durationMs: Long,
        sourceId: String? = null,
        force: Boolean = false
    ) {
        val persistedSourceId = sourceId?.takeIf { it.isNotBlank() }
            ?: tempStore.get(request.mediaId)?.stableSourceId?.takeIf { it.isNotBlank() }
            ?: request.selectedStableSourceId?.takeIf { it.isNotBlank() }
            ?: tempStore.get(request.mediaId)?.canonicalSourceKey?.takeIf { it.isNotBlank() }
            ?: _uiState.value.mediaSources[request.mediaId]?.takeIf { it.isNotBlank() }
            ?: request.selectedSourceKey

        val result = watchProgressRepo.recordProgress(
            request = request,
            rawPositionMs = positionMs,
            rawDurationMs = durationMs,
            sourceId = persistedSourceId,
            currentEpisodeProgress = _uiState.value.episodeProgress,
            currentContinueWatching = _uiState.value.continueWatching,
            force = force
        )
        if (!result.changed) return

        _uiState.update {
            it.copy(
                episodeProgress = result.episodeProgress,
                continueWatching = result.continueWatching
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            watchProgressRepo.persist(result.episodeProgress, result.continueWatching)
            if (!result.completed && positionMs >= com.scold.app.data.store.WatchProgressRepository.MIN_SAVE_POSITION_MS && durationMs > 0L) {
                tempStore.updateProgress(
                    mediaId = request.mediaId,
                    title = request.title,
                    providerName = request.providerName,
                    type = request.type,
                    episodeData = request.episodeData,
                    season = request.season,
                    episode = request.episode,
                    episodeLabel = request.subtitle,
                    positionMs = positionMs.coerceIn(0L, durationMs),
                    durationMs = durationMs
                )
            }
        }
        scheduleAutoSync()
    }

    fun removeContinueWatching(id: String) {
        viewModelScope.launch {
            val updated = _uiState.value.continueWatching.filterNot { it.id == id }
            val updatedEpMap = _uiState.value.episodeProgress.filterKeys { !it.startsWith("$id::") }
            watchProgressRepo.replaceCaches(updatedEpMap, updated)
            withContext(Dispatchers.IO) {
                store.saveContinueWatching(updated)
                store.saveEpisodeProgress(updatedEpMap)
            }
            _uiState.update { it.copy(continueWatching = updated, episodeProgress = updatedEpMap) }
            scheduleAutoSync()
        }
    }

    fun clearWatchHistory() {
        viewModelScope.launch {
            watchProgressRepo.replaceCaches(emptyMap(), emptyList())
            watchProgressRepo.clearThrottle()
            withContext(Dispatchers.IO) {
                store.saveContinueWatching(emptyList())
                store.saveEpisodeProgress(emptyMap())
            }
            _uiState.update {
                it.copy(
                    continueWatching = emptyList(),
                    episodeProgress = emptyMap(),
                    statusMessage = "Watch history cleared"
                )
            }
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
        if (prev.appIcon != next.appIcon) {
            val applied = com.scold.app.data.icon.AppIconManager.applyIcon(app, next.appIcon)
            if (applied) {
                val label = com.scold.app.data.icon.AppIconManager.resolve(next.appIcon).label
                showStatus("App icon set to $label (launcher may take a moment to refresh)")
            }
        }
        if (prev.dnsProvider != next.dnsProvider ||
            prev.requestTimeoutSeconds != next.requestTimeoutSeconds ||
            prev.connectionRetries != next.connectionRetries ||
            prev.customUserAgent != next.customUserAgent
        ) {
            app.rebuildHttpClient(next)
        }
        if (prev.autoClearCacheEnabled != next.autoClearCacheEnabled ||
            prev.cacheLimitMb != next.cacheLimitMb
        ) {
            viewModelScope.launch(Dispatchers.IO) {
                val freed = app.enforceCacheLimit(next)
                if (freed > 0L) refreshStorageStats()
            }
        }
        scheduleAutoSync()
    }

    fun refreshStorageStats() {
        viewModelScope.launch {
            val s = _uiState.value.settings
            if (s.autoClearCacheEnabled) {
                withContext(Dispatchers.IO) { app.enforceCacheLimit(s) }
            }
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
        val prevIcon = _uiState.value.settings.appIcon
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
        if (prevIcon != fresh.appIcon) {
            com.scold.app.data.icon.AppIconManager.applyIcon(app, fresh.appIcon)
        }
        app.rebuildHttpClient(fresh)
    }

    fun resolveHeroLogos(items: List<MediaItem>) {
        if (items.isEmpty()) return
        val targets = items.take(7)
        val existing = _uiState.value.heroLogoUrls
        val immediate = mutableMapOf<String, String>()
        targets.forEach { item ->
            app.prefetchImage(item.backgroundUrl ?: item.posterUrl, item.posterHeaders, sizePx = 800)
            val cachedLogo = existing[item.id]?.takeIf { it.isNotBlank() }
                ?: logoTitleCache[normalizeLogoKey(item.title)]
            if (!cachedLogo.isNullOrBlank()) {
                app.prefetchImage(cachedLogo, item.posterHeaders, sizePx = 0)
                if (existing[item.id].isNullOrBlank()) {
                    immediate[item.id] = cachedLogo
                }
            }
        }
        if (immediate.isNotEmpty()) {
            _uiState.update { st -> st.copy(heroLogoUrls = st.heroLogoUrls + immediate) }
        }
        val missing = targets.filter {
            existing[it.id].isNullOrBlank() &&
                immediate[it.id].isNullOrBlank() &&
                attemptedLogoIds.add(it.id)
        }
        if (missing.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            missing.forEach { item ->
                launch {
                    val logo = logoPrefetchSemaphore.withPermit {
                        runCatching { metadataEnricher.resolveLogoUrl(item) }.getOrNull()
                    }
                    if (!logo.isNullOrBlank()) {
                        logoTitleCache[normalizeLogoKey(item.title)] = logo
                        app.prefetchImage(logo, item.posterHeaders, sizePx = 0)
                        _uiState.update { st ->
                            st.copy(heroLogoUrls = st.heroLogoUrls + (item.id to logo))
                        }
                    }
                }
            }
        }
    }

    /**
     * Prefetches PNG title logos alongside Home section rails and Search posters so opening
     * DetailsScreen displays the already-loaded logo immediately without a late reload.
     */
    fun prefetchLogos(items: List<MediaItem>, maxCount: Int = 24) {
        if (items.isEmpty() || maxCount <= 0) return
        val existing = _uiState.value.heroLogoUrls
        val unique = items.distinctBy { it.id }.take(maxCount)
        val immediate = mutableMapOf<String, String>()
        val missing = mutableListOf<MediaItem>()

        unique.forEach { item ->
            val key = normalizeLogoKey(item.title)
            val known = existing[item.id]?.takeIf { it.isNotBlank() }
                ?: if (key.isNotBlank()) logoTitleCache[key] else null
            if (!known.isNullOrBlank()) {
                if (key.isNotBlank()) logoTitleCache.putIfAbsent(key, known)
                app.prefetchImage(known, item.posterHeaders, sizePx = 0)
                if (existing[item.id].isNullOrBlank()) {
                    immediate[item.id] = known
                }
            } else if (attemptedLogoIds.add(item.id)) {
                missing.add(item)
            }
        }

        if (immediate.isNotEmpty()) {
            _uiState.update { st -> st.copy(heroLogoUrls = st.heroLogoUrls + immediate) }
        }
        if (missing.isEmpty()) return

        viewModelScope.launch(Dispatchers.IO) {
            missing.forEach { item ->
                launch {
                    val logo = logoPrefetchSemaphore.withPermit {
                        runCatching { metadataEnricher.resolveLogoUrl(item) }.getOrNull()
                    }
                    if (!logo.isNullOrBlank()) {
                        val key = normalizeLogoKey(item.title)
                        if (key.isNotBlank()) logoTitleCache[key] = logo
                        app.prefetchImage(logo, item.posterHeaders, sizePx = 0)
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

    fun completeTmdbBrowserAuth(token: String, approved: Boolean, denied: Boolean) {
        if (denied || !approved || token.isBlank()) {
            showStatus("TMDB browser authorization cancelled.")
            return
        }
        val apiKey = _uiState.value.settings.tmdbApiKey.trim()
        if (apiKey.isBlank()) {
            showStatus("Enter your TMDB API key/token in Settings first.")
            return
        }
        viewModelScope.launch {
            showStatus("Finishing TMDB browser sign-in…")
            val sessionRes = metadataEnricher.exchangeTmdbSession(apiKey, token)
            sessionRes.onSuccess { sessionId ->
                val accountName = metadataEnricher.fetchTmdbAccountName(apiKey, sessionId).orEmpty()
                updateSettings {
                    it.copy(
                        tmdbSessionId = sessionId,
                        tmdbAccountName = accountName
                    )
                }
                showStatus(
                    if (accountName.isNotBlank()) "Connected TMDB (@$accountName)"
                    else "TMDB connected via browser!"
                )
                if (_uiState.value.selectedHomeProvider.equals(ScoldSettings.TMDB_SOURCE, ignoreCase = true)) {
                    refreshHome(providerFilter = ScoldSettings.TMDB_SOURCE)
                }
            }.onFailure { err ->
                showStatus(err.message ?: "TMDB browser sign-in failed")
            }
        }
    }
}
