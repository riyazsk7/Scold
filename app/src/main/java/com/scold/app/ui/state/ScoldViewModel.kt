package com.scold.app.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.scold.app.ScoldApp
import com.scold.app.data.model.ContinueWatchingItem
import com.scold.app.data.model.DirectoryRepo
import com.scold.app.data.model.EpisodeItem
import com.scold.app.data.model.HomeSection
import com.scold.app.data.model.InstalledPlugin
import com.scold.app.data.model.MediaDetails
import com.scold.app.data.model.MediaItem
import com.scold.app.data.model.PlayerLaunchRequest
import com.scold.app.data.model.RemotePlugin
import com.scold.app.data.model.RepoEntry
import com.scold.app.data.model.ScoldSettings
import com.scold.app.data.model.StreamSource
import com.scold.app.data.model.SubtitleItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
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
    val selectedDetails: MediaDetails? = null,
    val isLoadingDetails: Boolean = false,
    val detailsError: String? = null,
    val isLoadingStreams: Boolean = false,
    val streamError: String? = null,
    val streamPickerVisible: Boolean = false,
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

    private val _uiState = MutableStateFlow(ScoldUiState())
    val uiState: StateFlow<ScoldUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            val savedSettings = withContext(Dispatchers.IO) { store.loadSettings() }
            val savedRepos = withContext(Dispatchers.IO) { store.loadRepos() }
            val savedPlugins = withContext(Dispatchers.IO) { store.loadInstalledPlugins() }
            val savedList = withContext(Dispatchers.IO) { store.loadMyList() }
            val savedCw = withContext(Dispatchers.IO) { store.loadContinueWatching() }
            val savedSearches = withContext(Dispatchers.IO) { store.loadRecentSearches() }

            _uiState.update {
                it.copy(
                    settings = savedSettings,
                    repos = savedRepos,
                    installedPlugins = savedPlugins,
                    myList = savedList,
                    continueWatching = savedCw,
                    recentSearches = savedSearches
                )
            }

            if (savedSettings.autoLoadPluginsOnStart && savedPlugins.isNotEmpty()) {
                val updated = savedPlugins.map { plugin ->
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
                        activeProviders = mediaRepo.getProviderNames()
                    )
                }
            }

            if (mediaRepo.getProviderNames().isNotEmpty()) {
                refreshHome()
            }
            if (savedRepos.isNotEmpty()) {
                refreshAllRepositories(silent = true)
            }
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    private fun showStatus(msg: String) {
        _uiState.update { it.copy(statusMessage = msg) }
    }

    // --- Repository Management ---

    fun addRepository(rawUrl: String, verifiedHint: Boolean = false) {
        val cleaned = rawUrl.trim()
        if (cleaned.isEmpty()) {
            showStatus("Enter a valid CloudStream repository URL")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshingRepos = true) }
            val result = repoManager.fetchRepository(cleaned, verifiedHint)
            result.onSuccess { (repo, plugins) ->
                val currentRepos = _uiState.value.repos.filterNot {
                    it.url.trimEnd('/').equals(repo.url.trimEnd('/'), ignoreCase = true)
                } + repo
                val currentPlugins = _uiState.value.remotePlugins.filterNot {
                    it.repoUrl.trimEnd('/').equals(repo.url.trimEnd('/'), ignoreCase = true)
                } + plugins

                withContext(Dispatchers.IO) { store.saveRepos(currentRepos) }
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
            withContext(Dispatchers.IO) { store.saveRepos(remainingRepos) }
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
            val updatedRepos = mutableListOf<RepoEntry>()
            val allPlugins = mutableListOf<RemotePlugin>()
            repos.forEach { repo ->
                val res = repoManager.fetchRepository(repo.url, repo.isVerified)
                res.onSuccess { (freshRepo, plugins) ->
                    updatedRepos.add(freshRepo)
                    allPlugins.addAll(plugins)
                }.onFailure {
                    updatedRepos.add(repo)
                }
            }
            withContext(Dispatchers.IO) { store.saveRepos(updatedRepos) }
            _uiState.update {
                it.copy(
                    repos = updatedRepos,
                    remotePlugins = allPlugins.distinctBy { p -> p.uniqueId },
                    isRefreshingRepos = false,
                    statusMessage = if (silent) it.statusMessage
                    else "Synced ${updatedRepos.size} repos • ${allPlugins.size} extensions"
                )
            }
        }
    }

    fun loadRepositoryDirectory(force: Boolean = false) {
        if (!force && _uiState.value.directoryRepos.isNotEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingDirectory = true, directoryError = null) }
            val addedUrls = _uiState.value.repos.map { it.url }.toSet()
            val res = repoManager.fetchDirectory(_uiState.value.settings.repoDirectoryUrl, addedUrls)
            res.onSuccess { list ->
                _uiState.update {
                    it.copy(
                        directoryRepos = list,
                        isLoadingDirectory = false
                    )
                }
            }.onFailure { err ->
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
            var addedCount = 0
            verified.forEach { dir ->
                val res = repoManager.fetchRepository(dir.url, verifiedHint = true)
                res.onSuccess { (repo, plugins) ->
                    addedCount++
                    val repos = _uiState.value.repos.filterNot {
                        it.url.trimEnd('/').equals(repo.url.trimEnd('/'), ignoreCase = true)
                    } + repo
                    val remote = _uiState.value.remotePlugins.filterNot {
                        it.repoUrl.trimEnd('/').equals(repo.url.trimEnd('/'), ignoreCase = true)
                    } + plugins
                    withContext(Dispatchers.IO) { store.saveRepos(repos) }
                    _uiState.update { st ->
                        st.copy(
                            repos = repos,
                            remotePlugins = remote,
                            directoryRepos = st.directoryRepos.map {
                                if (it.url == dir.url) it.copy(isAdded = true) else it
                            }
                        )
                    }
                }
            }
            _uiState.update {
                it.copy(
                    isRefreshingRepos = false,
                    statusMessage = "Added $addedCount verified repositories"
                )
            }
        }
    }

    // --- Plugin Installation & Lifecycle ---

    fun installPlugin(remote: RemotePlugin) {
        viewModelScope.launch {
            _uiState.update { it.copy(busyPluginIds = it.busyPluginIds + remote.uniqueId) }
            val downloadRes = repoManager.let { pluginEngine.downloadPlugin(remote) }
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

    // --- Home Feed ---

    fun selectHomeCategory(category: String) {
        _uiState.update { it.copy(selectedHomeCategory = category) }
    }

    fun selectHomeProvider(provider: String) {
        _uiState.update { it.copy(selectedHomeProvider = provider) }
        refreshHome(providerFilter = provider)
    }

    fun refreshHome(providerFilter: String = _uiState.value.selectedHomeProvider) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingHome = true) }
            val sections = mediaRepo.loadHomeSections(providerFilter)
            val hero = sections.firstOrNull()?.items?.firstOrNull { !it.posterUrl.isNullOrBlank() }
                ?: sections.firstOrNull()?.items?.firstOrNull()
            _uiState.update {
                it.copy(
                    homeSections = sections,
                    heroItem = hero,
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
        if (q.trim().length >= 2) {
            performSearch(q)
        }
    }

    fun performSearch(rawQuery: String = _uiState.value.searchQuery) {
        val q = rawQuery.trim()
        if (q.isEmpty()) return
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true, searchQuery = q) }
            val results = mediaRepo.search(q, _uiState.value.searchProviderFilter)
            val recents = (listOf(q) + _uiState.value.recentSearches).distinct().take(15)
            withContext(Dispatchers.IO) { store.saveRecentSearches(recents) }
            _uiState.update {
                it.copy(
                    searchResults = results,
                    isSearching = false,
                    recentSearches = recents
                )
            }
        }
    }

    fun clearRecentSearches() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { store.saveRecentSearches(emptyList()) }
            _uiState.update { it.copy(recentSearches = emptyList()) }
        }
    }

    // --- Details & Streams ---

    fun openDetails(item: MediaItem) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    selectedDetails = null,
                    isLoadingDetails = true,
                    detailsError = null,
                    streamPickerVisible = false,
                    streamError = null
                )
            }
            val res = mediaRepo.loadDetails(item.url, item.providerName)
            res.onSuccess { details ->
                _uiState.update {
                    it.copy(
                        selectedDetails = details,
                        isLoadingDetails = false
                    )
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
        openDetails(MediaItem(title = "", url = url, providerName = providerName))
    }

    fun dismissDetails() {
        _uiState.update {
            it.copy(
                selectedDetails = null,
                detailsError = null,
                streamPickerVisible = false
            )
        }
    }

    fun loadStreamsAndShowPicker(
        details: MediaDetails,
        data: String,
        episode: EpisodeItem? = null
    ) {
        viewModelScope.launch {
            val label = if (episode != null) {
                "S${episode.season} E${episode.episode} • ${episode.name}"
            } else {
                details.title
            }
            _uiState.update {
                it.copy(
                    isLoadingStreams = true,
                    streamError = null,
                    streamPickerVisible = true,
                    pendingStreamTitle = label,
                    pendingEpisodeData = data,
                    pendingEpisodeItem = episode,
                    foundStreams = emptyList(),
                    foundSubtitles = emptyList()
                )
            }
            val res = mediaRepo.loadLinks(data, details.providerName)
            res.onSuccess { (streams, subtitles) ->
                _uiState.update {
                    it.copy(
                        isLoadingStreams = false,
                        foundStreams = streams,
                        foundSubtitles = subtitles,
                        streamError = if (streams.isEmpty()) "No playable streams found from ${details.providerName}" else null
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
        val resumeItem = _uiState.value.continueWatching.firstOrNull {
            it.id == mediaId && (episode == null || it.episodeData == episode.data)
        }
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
                    nextEpisode = nextEp
                )
            )
        }
    }

    fun playNextEpisode(currentRequest: PlayerLaunchRequest) {
        val next = currentRequest.nextEpisode ?: return
        val details = _uiState.value.selectedDetails ?: return
        viewModelScope.launch {
            val res = mediaRepo.loadLinks(next.data, details.providerName)
            res.onSuccess { (streams, subs) ->
                if (streams.isNotEmpty()) {
                    val idx = details.episodes.indexOfFirst { it.data == next.data }
                    val afterNext = if (idx in 0 until details.episodes.lastIndex) details.episodes[idx + 1] else null
                    _uiState.update {
                        it.copy(
                            playerRequest = currentRequest.copy(
                                subtitle = "S${next.season} E${next.episode} • ${next.name}",
                                episodeData = next.data,
                                season = next.season,
                                episode = next.episode,
                                startPositionMs = 0L,
                                preloadedStreams = streams,
                                preloadedSubtitles = subs,
                                nextEpisode = afterNext
                            )
                        )
                    }
                } else {
                    showStatus("No streams found for next episode")
                }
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
        }
    }

    fun isInMyList(id: String): Boolean = _uiState.value.myList.any { it.id == id }

    fun savePlaybackProgress(
        request: PlayerLaunchRequest,
        positionMs: Long,
        durationMs: Long
    ) {
        if (durationMs <= 0L || positionMs < 2_000L) return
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
            .take(40)
        _uiState.update { it.copy(continueWatching = updated) }
        viewModelScope.launch(Dispatchers.IO) {
            store.saveContinueWatching(updated)
        }
    }

    fun removeContinueWatching(id: String) {
        viewModelScope.launch {
            val updated = _uiState.value.continueWatching.filterNot { it.id == id }
            withContext(Dispatchers.IO) { store.saveContinueWatching(updated) }
            _uiState.update { it.copy(continueWatching = updated) }
        }
    }

    // --- Settings ---

    fun updateSettings(transform: (ScoldSettings) -> ScoldSettings) {
        val next = transform(_uiState.value.settings)
        _uiState.update { it.copy(settings = next) }
        viewModelScope.launch(Dispatchers.IO) {
            store.saveSettings(next)
        }
    }

    fun clearCache() {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { app.cacheDir.deleteRecursively() }
            showStatus("Cache cleared")
        }
    }
}
