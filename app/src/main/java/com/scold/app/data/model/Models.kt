package com.scold.app.data.model

import com.lagradost.cloudstream3.TvType

/**
 * Represents a CloudStream repository added by the user.
 */
data class RepoEntry(
    val url: String,
    val name: String,
    val description: String = "",
    val iconUrl: String? = null,
    val manifestVersion: Int = 1,
    val pluginLists: List<String> = emptyList(),
    val addedAt: Long = System.currentTimeMillis(),
    val lastSyncedAt: Long = 0L,
    val pluginCount: Int = 0,
    val isVerified: Boolean = false
)

/**
 * Entry from the community CloudStream repository directory (repos-db.json).
 */
data class DirectoryRepo(
    val url: String,
    val name: String,
    val description: String = "",
    val iconUrl: String? = null,
    val isVerified: Boolean = false,
    val pluginCount: Int = 0,
    val isAdded: Boolean = false
)

/**
 * Plugin metadata parsed from a repository's plugins.json.
 */
data class RemotePlugin(
    val name: String,
    val internalName: String,
    val url: String,
    val repoUrl: String,
    val repoName: String,
    val version: Int = 1,
    val description: String = "",
    val authors: List<String> = emptyList(),
    val tvTypes: List<String> = emptyList(),
    val iconUrl: String? = null,
    val language: String? = null,
    val status: Int = 1, // 0=Down, 1=Ok, 2=Slow, 3=Beta
    val fileSize: Long = 0L,
    val fileHash: String? = null,
    val repositoryUrl: String? = null,
    val apiVersion: Int = 1
) {
    val uniqueId: String get() = "${repoUrl.trimEnd('/')}|$internalName"
}

/**
 * Metadata persisted for a downloaded & installed .cs3 extension.
 */
data class InstalledPlugin(
    val uniqueId: String,
    val name: String,
    val internalName: String,
    val repoUrl: String,
    val repoName: String,
    val downloadUrl: String,
    val localPath: String,
    val version: Int,
    val description: String = "",
    val authors: List<String> = emptyList(),
    val tvTypes: List<String> = emptyList(),
    val iconUrl: String? = null,
    val language: String? = null,
    val enabled: Boolean = true,
    val fileSize: Long = 0L,
    val pluginClassName: String? = null,
    val requiresResources: Boolean = false,
    val registeredProviders: List<String> = emptyList(),
    val lastError: String? = null,
    val installedAt: Long = System.currentTimeMillis()
)

/**
 * Lightweight UI model for movie/series/anime/live posters across Scold.
 */
data class MediaItem(
    val title: String,
    val url: String,
    val providerName: String,
    val posterUrl: String? = null,
    val backgroundUrl: String? = null,
    val posterHeaders: Map<String, String> = emptyMap(),
    val type: String = TvType.Movie.name,
    val year: Int? = null,
    val rating: String? = null,
    val quality: String? = null,
    val episodeCount: Int? = null,
    val plot: String? = null,
    val tags: List<String> = emptyList(),
    val isHorizontal: Boolean = false
) {
    val id: String get() = "$providerName::$url"
}

data class HomeSection(
    val title: String,
    val providerName: String,
    val items: List<MediaItem>,
    val isHorizontal: Boolean = false
)

data class MediaDetails(
    val title: String,
    val url: String,
    val providerName: String,
    val type: String,
    val posterUrl: String? = null,
    val backgroundUrl: String? = null,
    val logoUrl: String? = null,
    val posterHeaders: Map<String, String> = emptyMap(),
    val year: Int? = null,
    val rating: String? = null,
    val contentRating: String? = null,
    val durationMinutes: Int? = null,
    val plot: String? = null,
    val tags: List<String> = emptyList(),
    val cast: List<String> = emptyList(),
    val movieDataUrl: String? = null,
    val episodes: List<EpisodeItem> = emptyList(),
    val recommendations: List<MediaItem> = emptyList(),
    val isComingSoon: Boolean = false
)

data class EpisodeItem(
    val name: String,
    val data: String,
    val season: Int = 1,
    val episode: Int = 1,
    val posterUrl: String? = null,
    val description: String? = null,
    val rating: String? = null,
    val dubStatus: String? = null
)

data class StreamSource(
    val name: String,
    val source: String,
    val url: String,
    val quality: Int = 0,
    val qualityLabel: String = "Auto",
    val referer: String = "",
    val headers: Map<String, String> = emptyMap(),
    val isM3u8: Boolean = false,
    val isDash: Boolean = false
)

data class SubtitleItem(
    val lang: String,
    val url: String,
    val headers: Map<String, String> = emptyMap()
)

data class ContinueWatchingItem(
    val id: String,
    val title: String,
    val url: String,
    val providerName: String,
    val posterUrl: String? = null,
    val backgroundUrl: String? = null,
    val type: String = TvType.Movie.name,
    val episodeData: String? = null,
    val episodeLabel: String? = null,
    val season: Int? = null,
    val episode: Int? = null,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val progress: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
}

data class ScoldSettings(
    val repoDirectoryUrl: String = DEFAULT_REPO_DIRECTORY_URL,
    val preferredQuality: String = "Auto",
    val autoPlayNext: Boolean = true,
    val autoLoadPluginsOnStart: Boolean = true,
    val subtitleSizeSp: Float = 18f,
    val preferredLanguage: String = "All",
    val showNsfwRepos: Boolean = false
) {
    companion object {
        const val DEFAULT_REPO_DIRECTORY_URL =
            "https://raw.githubusercontent.com/recloudstream/cs-repos/master/repos-db.json"
        const val OFFICIAL_CLOUDSTREAM_REPO_URL =
            "https://raw.githubusercontent.com/recloudstream/extensions/master/repo.json"
    }
}

data class PlayerLaunchRequest(
    val mediaId: String,
    val title: String,
    val subtitle: String = "",
    val mediaUrl: String,
    val providerName: String,
    val posterUrl: String? = null,
    val backgroundUrl: String? = null,
    val type: String = TvType.Movie.name,
    val episodeData: String,
    val season: Int? = null,
    val episode: Int? = null,
    val startPositionMs: Long = 0L,
    val preloadedStreams: List<StreamSource> = emptyList(),
    val preloadedSubtitles: List<SubtitleItem> = emptyList(),
    val nextEpisode: EpisodeItem? = null
)
