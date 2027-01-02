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
    val isVerified: Boolean = false,
    val lastError: String? = null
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
    val isAdded: Boolean = false,
    val isLoaded: Boolean = false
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
 * Catalog descriptor declared in a Stremio add-on manifest.json.
 */
data class StremioCatalogDef(
    val type: String,
    val id: String,
    val name: String = "",
    val extraSupported: List<String> = emptyList(),
    val extraRequired: List<String> = emptyList()
) {
    val supportsSearch: Boolean get() = extraSupported.any { it.equals("search", ignoreCase = true) }
    val supportsSkip: Boolean get() = extraSupported.any { it.equals("skip", ignoreCase = true) }
    val requiresExtra: Boolean get() = extraRequired.isNotEmpty()
    val displayName: String
        get() = name.trim().ifBlank {
            "${id.replace('_', ' ').replace('-', ' ').replaceFirstChar { it.uppercase() }} (${type.replaceFirstChar { it.uppercase() }})"
        }
}

/**
 * Persisted metadata for an installed Stremio add-on (manifest.json URL).
 */
data class StremioAddon(
    val id: String,
    val name: String,
    val version: String = "1.0.0",
    val description: String = "",
    val logoUrl: String? = null,
    val backgroundUrl: String? = null,
    val manifestUrl: String,
    val baseUrl: String,
    val types: List<String> = emptyList(),
    val resources: List<String> = emptyList(),
    val idPrefixes: List<String> = emptyList(),
    val catalogs: List<StremioCatalogDef> = emptyList(),
    val enabled: Boolean = true,
    val configurable: Boolean = false,
    val configureUrl: String? = null,
    val lastError: String? = null,
    val installedAt: Long = System.currentTimeMillis()
) {
    val hasCatalogs: Boolean
        get() = catalogs.isNotEmpty() || resources.any { it.equals("catalog", ignoreCase = true) }
    val providesMeta: Boolean
        get() = resources.any { it.equals("meta", ignoreCase = true) }
    val providesStreams: Boolean
        get() = resources.any { it.equals("stream", ignoreCase = true) }
    val providesSubtitles: Boolean
        get() = resources.any { it.equals("subtitles", ignoreCase = true) }
}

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
    val isHorizontal: Boolean = false,
    val feedName: String = "",
    val feedData: String = "",
    val curatedType: String = ""
)

data class ProviderError(
    val providerName: String,
    val message: String
)

data class HomeLoadResult(
    val sections: List<HomeSection>,
    val errors: List<ProviderError> = emptyList()
)

data class CastMember(
    val name: String,
    val role: String? = null,
    val imageUrl: String? = null,
    val character: String? = null
)

data class CastCredit(
    val title: String,
    val year: Int? = null,
    val type: String = "Movie",
    val role: String? = null,
    val character: String? = null,
    val posterUrl: String? = null,
    val rating: String? = null,
    val imdbId: String? = null,
    val matchedItem: MediaItem? = null
)

data class CastProfileState(
    val actor: CastMember,
    val isLoading: Boolean = true,
    val biography: String? = null,
    val birthDate: String? = null,
    val birthPlace: String? = null,
    val deathDate: String? = null,
    val knownFor: String? = null,
    val highResImageUrl: String? = null,
    val wikipediaUrl: String? = null,
    val credits: List<CastCredit> = emptyList(),
    val playableItems: List<MediaItem> = emptyList(),
    val error: String? = null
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
    val castMembers: List<CastMember> = emptyList(),
    val imdbId: String? = null,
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
    val isDash: Boolean = false,
    val sizeLabel: String? = null,
    val sizeBytes: Long = 0L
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
    val episodePosterUrl: String? = null,
    val type: String = TvType.Movie.name,
    val episodeData: String? = null,
    val episodeLabel: String? = null,
    val season: Int? = null,
    val episode: Int? = null,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val updatedAt: Long = System.currentTimeMillis(),
    val lastSourceKey: String? = null
) {
    val progress: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

    val remainingLabel: String?
        get() {
            if (durationMs <= 0L) return null
            val leftMin = ((durationMs - positionMs).coerceAtLeast(0L) / 60_000L).toInt()
            return when {
                leftMin <= 0 -> "Almost done"
                leftMin < 60 -> "${leftMin}m left"
                else -> "${leftMin / 60}h ${leftMin % 60}m left"
            }
        }
}

data class EpisodeProgressEntry(
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val updatedAt: Long = System.currentTimeMillis(),
    val completed: Boolean = false,
    val sourceId: String = "",
    val mediaId: String = "",
    val season: Int? = null,
    val episode: Int? = null
) {
    val progress: Float
        get() = when {
            completed -> 1f
            durationMs > 0L -> (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
            else -> 0f
        }
}

/**
 * Stable unique key for saving and restoring playback progress independently per episode
 * (or per movie when both season and episode are null).
 */
fun episodeProgressKey(
    mediaId: String,
    episodeData: String?,
    season: Int?,
    episode: Int?
): String {
    if (season == null && episode == null) return "$mediaId::movie"
    val data = episodeData?.trim().orEmpty()
    return "$mediaId::S${season ?: -1}_E${episode ?: -1}::$data"
}

// --- Offline Downloads ---

enum class DownloadStatus {
    QUEUED,
    DOWNLOADING,
    PAUSED,
    COMPLETED,
    FAILED,
    CANCELLED
}

data class DownloadItem(
    val id: String,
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
    val streamUrl: String,
    val streamName: String,
    val qualityLabel: String = "Auto",
    val referer: String = "",
    val headers: Map<String, String> = emptyMap(),
    val isM3u8: Boolean = false,
    val localPath: String = "",
    val bytesDownloaded: Long = 0L,
    val totalBytes: Long = 0L,
    val segmentsDone: Int = 0,
    val segmentsTotal: Int = 0,
    val speedBytesPerSec: Long = 0L,
    val status: DownloadStatus = DownloadStatus.QUEUED,
    val errorMessage: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    val progress: Float
        get() = when {
            status == DownloadStatus.COMPLETED -> 1f
            isM3u8 && segmentsTotal > 0 -> (segmentsDone.toFloat() / segmentsTotal.toFloat()).coerceIn(0f, 1f)
            totalBytes > 0L -> (bytesDownloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
            else -> 0f
        }
}

// --- Email Accounts & Cloud Sync (Firebase REST) ---

data class CloudSyncConfig(
    val firebaseProjectId: String = "",
    val firebaseApiKey: String = ""
) {
    val isConfigured: Boolean
        get() = firebaseProjectId.isNotBlank() && firebaseApiKey.isNotBlank()
}

data class LiquidGlassSettings(
    val enabled: Boolean = true,
    val backgroundBlurEnabled: Boolean = true,
    val blurRadiusDp: Float = 20f, // 0..40 dp
    val transparency: Float = 0.68f, // 0.15..0.95 (lower = more transparent)
    val tintStrength: Float = 0.22f, // 0.0..0.70
    val borderIntensity: Float = 1.0f, // 0.0..2.0
    val highlightIntensity: Float = 1.0f, // 0.0..2.0
    val shadowIntensity: Float = 1.0f, // 0.0..2.0
    val cornerRadiusDp: Int = 24, // 8..36 dp
    val animationDurationMs: Int = 260, // 80..600 ms
    val animationIntensity: Float = 1.0f, // 0.0..1.5
    val renderQuality: String = "Balanced", // High Quality, Balanced, Performance, Battery Saver
    val batterySaver: Boolean = false,
    val themeMode: String = "Auto" // Auto, Light, Dark
)

/**
 * Curated non-duplicate streaming & UI preferences modeled after Zangetsu, streamlah, and Euthopiar.
 * Stored as a single nested field on ScoldSettings to stay safely under the JVM 255-slot ctor limit.
 */
data class StreamingExtraSettings(
    // Playback & Player
    val skipIntroSeconds: Int = 85, // 0 = Off, 60, 85, 90, 120
    val holdToBoostSpeed: Boolean = true,
    val boostSpeedMultiplier: Float = 2.0f, // 1.5, 2.0, 2.5, 3.0
    val showEndTimeClock: Boolean = true, // "Ends at HH:MM"
    val showPauseDetailsOverlay: Boolean = true,
    val pauseDetailsDelaySeconds: Int = 3, // 1..8
    val stillWatchingPromptEpisodes: Int = 0, // 0 = Off, 3, 5, 8
    val skipFillerEpisodes: Boolean = false,
    val rememberBrightnessOverride: Boolean = true,
    val playerDefaultVolumeBoost: Boolean = false,
    val autoSkipOutroSeconds: Int = 0, // 0 = Off, 30, 60, 90
    val videoCacheMb: Int = 250, // 0 = Off, 100, 250, 500, 1024
    val rewindBufferSeconds: Int = 30, // 10, 30, 60, 120
    // Subtitles (Caption Studio)
    val subtitleFontStyle: String = "Sans", // Sans, Display, Mono, Serif
    val subtitleBold: Boolean = true,
    val subtitleEdgeStyle: String = "Outline", // None, Outline, Drop Shadow, Raised, Depressed
    val subtitleVerticalPosition: String = "Bottom", // Bottom, Elevated, Top
    // Interface & Motion
    val reducedMotion: Boolean = false,
    val listStaggerAnimations: Boolean = true,
    val hapticFeedbackEnabled: Boolean = true,
    val showStatusBarProgressiveBlur: Boolean = true,
    val detailsLayoutStyle: String = "Poster Ledger", // Classic, Poster Ledger, Key-Art Stage
    val episodeLayoutStyle: String = "Vertical", // Vertical, Horizontal
    val reverseEpisodesDefault: Boolean = false,
    val openDetailsOnEpisodes: Boolean = false,
    val hideSpoilers: Boolean = false,
    val autoUpdateSources: Boolean = false,
    // Discovery, Region & Downloads
    val contentRegion: String = "Auto", // Auto, IN, US, GB, JP, KR, GLOBAL
    val searchSuggestionsEnabled: Boolean = true,
    val maxConcurrentDownloads: Int = 2, // 1, 2, 3, 4
    val showStreamRawNames: Boolean = false,
    val showEpisodeTitleInPlayer: Boolean = true
)

data class UserAccount(
    val email: String,
    val displayName: String = "",
    val uid: String = "",
    val photoUrl: String? = null,
    val idToken: String = "",
    val refreshToken: String = "",
    val isGoogleAccount: Boolean = false,
    val isCloudBacked: Boolean = false,
    val lastSyncedAt: Long = 0L
)

data class LocalAccountRecord(
    val email: String,
    val displayName: String,
    val saltHex: String,
    val passwordHashHex: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class SyncPayload(
    val myList: List<MediaItem> = emptyList(),
    val continueWatching: List<ContinueWatchingItem> = emptyList(),
    val episodeProgress: Map<String, EpisodeProgressEntry> = emptyMap(),
    val recentSearches: List<String> = emptyList(),
    val settings: ScoldSettings = ScoldSettings(),
    val repos: List<RepoEntry> = emptyList(),
    val mediaSources: Map<String, String> = emptyMap(),
    val sourceRecords: Map<String, com.scold.app.data.store.SelectedSourceRecord> = emptyMap(),
    val installedPlugins: List<InstalledPlugin> = emptyList(),
    val stremioAddons: List<StremioAddon> = emptyList(),
    val settingsUpdatedAt: Long = 0L,
    val recentSearchesUpdatedAt: Long = 0L,
    val updatedAt: Long = System.currentTimeMillis()
)

// --- Expanded Settings ---

data class ScoldSettings(
    // 1. Appearance
    val themeMode: String = "Dark", // Dark, Light, System
    val uiSurfaceStyle: String = "Liquid Glass", // Liquid Glass, Frosted Glass, Solid
    val gradientsEnabled: Boolean = true,
    val glowEnabled: Boolean = true,
    val opticalSheenEnabled: Boolean = true,
    val glowIntensity: Float = 1.0f, // 0.0..2.0 ambient glow strength
    val glowSpread: Float = 1.0f, // 0.4..2.2 ambient glow spread area
    val shadowsEnabled: Boolean = true, // global depth shadows behind posters, icons, cards & surfaces
    val gradientPreset: String = "Champagne", // Auto, Sunset Gold, Cyber Neon, Oceanic, Aurora, etc.
    val gradientStyle: String = "Diagonal", // Diagonal, Horizontal, Vertical, Reverse Diagonal, Radial, Sweep, Multi-Stop Silk, Duotone Split, Prism Edge, Aurora Wave
    val glassColorTone: String = "Crystal Clear", // Dark Translucent, Light Translucent, Crystal Clear, etc.
    val detailsAmbientEnabled: Boolean = true,
    val detailsPosterBlurEnabled: Boolean = true,
    val glassRefractionStrength: Float = 0.65f, // 0.3..1.5 specular & lens refraction intensity
    // Unified Liquid Glass (AndroidLiquidGlass + Haze) Engine Configuration (nested to stay under JVM 255-slot limit)
    val liquidGlassConfig: LiquidGlassSettings = LiquidGlassSettings(),
    // Dock & Fluid Navigation Customization
    val dockStyle: String = "Split Capsule", // Floating Pill, Unified Bar, Full Width, Minimal, Split Capsule, Cyber Bar, Soft Glass, Floating Tray
    val dockSize: String = "Large", // Compact, Standard, Large
    val dockShowLabels: Boolean = false,
    val dockIndicatorStyle: String = "Liquid Lens", // Liquid Lens, Glow Pill, Dot, Bar, Ring, Aurora Pill, Underline Glow
    val dockTabAnimation: String = "iOS 27 Slide", // Icon Expand, iOS 27 Slide, Liquid Morph, Fade
    val dockLiquidStretch: Boolean = true,
    val dockJellyAnimation: Boolean = false,
    val dockShowSettingsGear: Boolean = true,
    val dockHaptics: Boolean = true,
    val dockOpacity: Float = 0.80f, // 0.35..1.0
    val dockCornerRadius: Int = 36, // 14..36 dp
    val dockBottomOffset: Int = 16, // 6..28 dp
    val dockHorizontalMargin: Int = 24, // 10..44 dp
    val dockBorderWidth: Float = 1.0f, // 0.5..2.2 dp
    val toastPillStyle: String = "Dynamic Island", // Classic Glass, Dynamic Island, Minimal Flat, Glow Border, Pill Outline, Neon Edge, Floating Card, Capsule Accent, Compact Dot, Aurora Blur
    val accentTheme: String = "Amber", // Arctic, Crimson, Emerald, Violet, Amber, Rose
    val dynamicColors: Boolean = false,
    val backgroundStyle: String = "AMOLED", // Classic + popular movie themes
    val tmdbApiKey: String = "",
    val fontScale: Float = 1.0f, // 0.9, 1.0, 1.1, 1.2
    val uiDensity: String = "Comfortable", // Compact, Comfortable, Spacious
    val appLanguage: String = "System", // System, English, Hindi, Spanish, French, Japanese
    val posterGridColumns: Int = 3,
    val showProviderBadges: Boolean = false,
    val showRatingBadges: Boolean = false,
    val startupAnimationEnabled: Boolean = false,
    val startupAnimationSoundEnabled: Boolean = true,
    val startupAnimationStyle: String = "Curtain Reveal",
    val homeBrandStyle: String = "Aperture Mark",
    val reloadIconStyle: String = "Circular", // Circular, Orbit, Pulse, Bounce Dots, Bars, Arrow Spin, Scold Glow, Film Reel
    // 2. Video Player
    val defaultPlayer: String = "Built-in", // Built-in, External
    val preferredQuality: String = "Auto",
    val autoQualitySelection: Boolean = true,
    val hardwareAcceleration: Boolean = true,
    val autoPlayNext: Boolean = true,
    val autoTryNextServer: Boolean = true,
    val resumePlayback: Boolean = true,
    val seekStepSeconds: Int = 10,
    val defaultPlaybackSpeed: Float = 1.0f,
    val defaultAspectMode: String = "Fit", // Fit, Zoom, Fill
    val doubleTapToSeek: Boolean = true,
    val fullscreenOrientation: String = "Auto Sensor", // Auto Sensor, Landscape, Reverse
    val directPlayMovies: Boolean = true,
    val directPlaySeries: Boolean = true,
    val directPlayContinueWatching: Boolean = true,
    val rememberSelectedSource: Boolean = true,
    val stickySourceAcrossEpisodes: Boolean = true,
    val sourceUnavailableBehavior: String = "Popup", // Popup, Auto-Switch
    val fastStreamSelection: Boolean = false,
    val preferredSourceKey: String = "HubCloud Pixeldrain",
    // Player UI Customization, Layouts, Sliders & 2-Section Icon Placement
    val playerLayoutStyle: String = "Cinema Glass", // Cinema Glass, Stremio, Nuvio, YouTube, Netflix, Prime Video, Minimal Clean, Apple TV
    val playerSeekBarStyle: String = "Frosted Glass", // Auto, ColorOS Fluid, ColorOS Pill, Capsule White, Accent Glow, Thin Line, Segmented, YouTube Red, Netflix Red, Prime Blue, Stremio Violet, Neon Pulse, Frosted Glass
    val playerButtonShape: String = "Circle", // Circle, Rounded, Square, Minimal
    val playerCenterButtonStyle: String = "Minimal Icon", // Classic Solid, Glass Ring, Minimal Icon, Capsule Split, Halo Glow, Soft Square, Outlined Pro, Cinema Filled
    val playerControlBarStyle: String = "Borderless", // Auto, Floating Pills, Docked Bar, Borderless
    val playerControlsOpacity: Float = 0.70f, // 0.35..1.0
    val playerCenterButtonScale: Float = 1.0f, // 0.80..1.25
    val playerIconSizeScale: Float = 1.2f, // 0.80..1.30
    val playerSeekBarHeight: Float = 8.0f, // 2.0..8.0 dp
    val playerScrimStrength: Float = 1.0f, // 0.0..1.0
    val playerAutoHideSeconds: Int = 3, // 0 = Never, else 2..10
    val playerBrightnessGesture: Boolean = true,
    val playerVolumeGesture: Boolean = true,
    val playerShowSideSliders: Boolean = false,
    val playerGestureSensitivity: Float = 1.0f, // 0.5..2.0
    val playerShowTitleLogo: Boolean = true,
    val playerShowRatingBadge: Boolean = false,
    val playerShowQualityBadge: Boolean = true,
    val playerShowSourceBadge: Boolean = false,
    val playerShowTimestamp: Boolean = true,
    val playerShowTimeRemaining: Boolean = false,
    val playerShowBufferSpinner: Boolean = true,
    val playerShowCenterSeekButtons: Boolean = true,
    val playerUseIconLabels: Boolean = true,
    val playerEdgeIconsEnabled: Boolean = false,
    val playerEdgeIconsSide: String = "Right", // Left, Right, Both
    val playerHiddenIconsTabEnabled: Boolean = false,
    val playerTopIcons: List<String> = listOf("pip", "aspect", "subtitles", "rotate", "lock", "speed"),
    val playerCenterIcons: List<String> = emptyList(),
    val playerBottomIcons: List<String> = listOf("episodes", "audio", "sources", "next"),
    val playerEdgeIcons: List<String> = emptyList(),
    // 3. Streaming & Network
    val wifiQuality: String = "4K", // Auto, 4K, 1080p, 720p, 480p
    val mobileDataQuality: String = "4K", // Auto, 4K, 1080p, 720p, 480p
    val dataSaverMode: Boolean = false,
    val autoAdjustQuality: Boolean = false,
    val bufferingProfile: String = "Low Latency", // Low Latency, Balanced, Smooth
    val dnsProvider: String = "Cloudflare", // Cloudflare, Google, System
    val requestTimeoutSeconds: Int = 20,
    val connectionRetries: Int = 2, // 0..3
    val customUserAgent: String = DEFAULT_USER_AGENT,
    val preferredLanguage: String = "All",
    // 4. Downloads
    val downloadQuality: String = "720p",
    val defaultDownloadQuality: String = "720p",
    val wifiOnlyDownloads: Boolean = false,
    val downloadNotifications: Boolean = true,
    val autoManageDownloads: Boolean = false,
    // 5. Home Screen (Full Customization)
    val showContinueWatching: Boolean = true,
    val showRecentlyWatched: Boolean = true,
    val showFavoritesOnHome: Boolean = false,
    val visibleCategories: List<String> = listOf("Movies", "Anime", "Series"),
    val homeContentSort: String = "Default", // Default, Rating, Title, Year
    val defaultHomeSection: String = "All", // All, Originals, TV Shows, Sports, Movies, Series, Anime, Live
    val homeShowCategoryBar: Boolean = true,
    val homeCategoryBarStyle: String = "Sliding Capsule", // OTT Pills, Sliding Capsule, Outline Only, Solid Pills
    val homeCategoryBarPosition: String = "Top", // Top, Below Hero
    val homeCategoryShowChevron: Boolean = false,
    val homeCategoryShowBorder: Boolean = true,
    val homeCategoryPillRadius: Int = 22, // 6..28
    val homeCategoryPillHeight: Int = 36, // 30..46
    val homeCategoryPillAlpha: Float = 0.22f, // 0.0..0.85
    val homeShowHero: Boolean = true,
    val homeHeroStyle: String = "Showcase Card", // Showcase Card, Cinematic, Editorial Card, Minimal
    val homeHeroPosterStyle: String = "Wide Backdrop", // Wide Backdrop, Portrait
    val homeHeroHeight: String = "Standard", // Compact, Standard, Immersive, Full
    val homeHeroIndicator: String = "Dash", // Pill, Dash, Dots, Hidden
    val homeHeroAutoSlide: Boolean = true,
    val homeHeroParallax: Boolean = true,
    val homeHeroShowButtons: Boolean = true,
    val homeHeroShowMeta: Boolean = true,
    val homeHeroShowSynopsis: Boolean = false,
    val homeHeroSlideSeconds: Int = 7, // 4..12
    val homeHeroVignette: Float = 0.85f, // 0.40..1.0
    val homeHeroPeekEnabled: Boolean = true,
    val homeHeroPeekPaddingDp: Int = 20, // 0..40
    val homeHeroCardSpacingDp: Int = 12, // 4..24
    val homeHeroCardCornerRadius: Int = 18, // 0..32
    val homeHeroShowCardBorder: Boolean = true,
    val homeHeroShowBadge: Boolean = true,
    val homeHeroBadgeText: String = "Latest Release",
    val homeHeroBadgeColor: String = "Theme Accent",
    val homeHeroShowBadgeDivider: Boolean = true,
    val homeHeroTitleMode: String = "Logo Only", // Logo + Text, Text Only, Logo Only
    val homeHeroWatchButtonStyle: String = "Glass Outline", // White Rounded, Theme Accent, Glass Outline, Pill White
    val homeHeroShowWatchlistBtn: Boolean = true,
    val homeHeroShowInfoBtn: Boolean = true,
    val homeHeroBottomAreaSolid: Boolean = true,
    val homeHeroAllSourcesBanner: Boolean = false,
    val homeShowBottomVignette: Boolean = true,
    val homeCardStyle: String = "Poster 2:3", // Poster 2:3, Backdrop 16:9, Square
    val homeCardSize: String = "Standard", // Compact, Standard, Large
    val homeCardCornerRadius: Int = 16, // 8..24
    val homeCardTitlePosition: String = "Below", // Below, Overlay, Hidden
    val homeCardShowQuality: Boolean = false,
    val homeCardShowRating: Boolean = false,
    val homeCardShowProvider: Boolean = false,
    val homeCardShowYear: Boolean = false,
    val homeHeaderStyle: String = "Pill", // Classic, Accent Bar, Pill, Minimal
    val homeSectionSpacing: String = "Balanced", // Compact, Balanced, Spacious
    val homeShowViewMore: Boolean = true,
    val homeShowRankNumbers: Boolean = false,
    val homeShowTopSourcePill: Boolean = true,
    val homeTopSourcePillPosition: String = "Right", // Left, Right
    val homeSourcePillScale: Float = 0.75f, // 0.75..1.35
    val homeShowSearchShortcut: Boolean = false,
    val homeKeepWatchingStyle: String = "Portrait", // Wide Backdrop, Portrait
    val homeHeaderAutoHide: Boolean = true,
    val homeShowBrandLogo: Boolean = true,
    val savedSortOrder: String = "Newest", // Newest, Oldest
    // 5b. Appearance Background Image
    val appBgImageMode: String = "None", // None, Popular Movie Art, Custom Image
    val appBgCustomImagePath: String = "",
    val appBgPopularIndex: Int = 11,
    val appBgOpacity: Float = 0.74f, // 0.05..0.85
    val appBgBlurDp: Float = 0f, // 0..32
    val appBgDimAlpha: Float = 0.49f, // 0.0..0.90
    // 5c. Search Page Customization
    val searchBarStyle: String = "Liquid Glass", // Liquid Glass, Solid, Outline
    val searchBarRadius: Int = 28, // 8..32
    val searchGridColumns: Int = 3, // 2..4
    val searchCardCornerRadius: Int = 16, // 6..24
    val searchShowSourceBadge: Boolean = true,
    val searchShowSortButton: Boolean = true,
    val searchShowProviderChips: Boolean = true,
    val searchShowRecentChips: Boolean = true,
    val searchShowResultCount: Boolean = true,
    val searchShowQualityBadges: Boolean = false,
    val searchShowRatingBadges: Boolean = false,
    val searchShowProviderBadges: Boolean = false,
    val searchDefaultSort: String = "Default",
    val searchLiveTyping: Boolean = true,
    // 5d. Library Page Customization
    val libraryDefaultTab: Int = 0, // 0 Saved, 1 History, 2 Downloads
    val libraryLayoutMode: String = "Grid", // Grid, List
    val libraryGridColumns: Int = 3, // 2..4
    val libraryCardCornerRadius: Int = 16, // 6..24
    val libraryShowHeaderTitle: Boolean = true,
    val libraryShowSortRow: Boolean = true,
    val libraryShowTabCounts: Boolean = false,
    val libraryShowProgressBar: Boolean = true,
    val libraryShowRatingBadges: Boolean = false,
    val libraryShowProviderBadges: Boolean = false,
    // 6. Subtitles & Audio
    val autoSubtitles: Boolean = false,
    val preferredSubtitleLanguage: String = "English",
    val preferredAudioLanguage: String = "Hindi",
    val subtitleSyncOffsetMs: Long = 0L, // -5000..+5000
    val subtitleSizeSp: Float = 18f,
    val subtitleTextColor: String = "White", // White, Yellow, Cyan, Green
    val subtitleBgOpacity: Float = 0.45f,
    val subtitleEdgeOutline: Boolean = true,
    // 7. Privacy
    val privacyStrictMode: Boolean = false,
    val crashDiagnosticsLocal: Boolean = true,
    // 8. Notifications
    val notificationsEnabled: Boolean = true,
    val notifyNewContent: Boolean = false,
    val notifyDownloads: Boolean = true,
    val notifyPlayback: Boolean = true,
    val notifyUpdates: Boolean = true,
    // 9. Performance & Storage
    val highRefreshRate120Hz: Boolean = true,
    val backgroundActivityEnabled: Boolean = true,
    val performanceMode: String = "Performance", // Battery, Balanced, Performance
    val autoClearCacheEnabled: Boolean = true,
    val cacheLimitMb: Int = 250, // 100, 250, 500, 1024, 2048
    // 10. Repositories & Cloud Sync
    val repoDirectoryUrl: String = DEFAULT_REPO_DIRECTORY_URL,
    val autoLoadPluginsOnStart: Boolean = true,
    val autoCheckRepoUpdates: Boolean = true,
    val useMirrorFallback: Boolean = true,
    val showNsfwRepos: Boolean = false,
    val autoSyncOnChange: Boolean = true,
    val cloudSyncConfig: CloudSyncConfig = CloudSyncConfig(),
    // 11. App Updates
    val autoCheckAppUpdates: Boolean = true,
    // 12. App Icon
    val appIcon: String = "Default",
    // 13. Home Source Persistence
    val defaultHomeSource: String = "All",
    val lastHomeSource: String = "",
    // 14. TMDB Browser Auth
    val tmdbSessionId: String = "",
    val tmdbAccountName: String = "",
    // 15. Persisted Download & Stream Picker Options
    val lastDownloadQuality: String = "Auto",
    val lastDownloadSource: String = "Auto",
    val lastStreamPickerCategory: String = "All",
    val lastStreamPickerSort: String = "Quality",
    val lastStreamPickerSortDesc: Boolean = true,
    // 16. Curated Extra Streaming & Motion Preferences (nested to stay under JVM 255-slot ctor limit)
    val streamingPrefs: StreamingExtraSettings = StreamingExtraSettings()
) {
    companion object {
        const val TMDB_SOURCE = "TMDB"
        const val DEFAULT_REPO_DIRECTORY_URL =
            "https://raw.githubusercontent.com/recloudstream/cs-repos/master/repos-db.json"
        const val OFFICIAL_CLOUDSTREAM_REPO_URL =
            "https://raw.githubusercontent.com/recloudstream/extensions/master/repo.json"
        const val DEFAULT_USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Mobile Safari/537.36"
    }
}

enum class SourceLoadState {
    IDLE,
    LOADING,
    LOADED,
    EMPTY,
    ERROR
}

data class PlayerLaunchRequest(
    val mediaId: String,
    val title: String,
    val subtitle: String = "",
    val mediaUrl: String,
    val providerName: String,
    val posterUrl: String? = null,
    val backgroundUrl: String? = null,
    val episodePosterUrl: String? = null,
    val type: String = TvType.Movie.name,
    val episodeData: String,
    val season: Int? = null,
    val episode: Int? = null,
    val startPositionMs: Long = 0L,
    val preloadedStreams: List<StreamSource> = emptyList(),
    val preloadedSubtitles: List<SubtitleItem> = emptyList(),
    val nextEpisode: EpisodeItem? = null,
    val allEpisodes: List<EpisodeItem> = emptyList(),
    val isOfflineLocal: Boolean = false,
    val offlineDownloadId: String? = null,
    val selectedSourceKey: String? = null,
    val selectedStableSourceId: String? = null,
    val logoUrl: String? = null,
    val contentRating: String? = null,
    val savedSubtitleLang: String? = null,
    val savedPlaybackSpeed: Float? = null,
    val savedResizeMode: Int? = null,
    val isLoadingStreams: Boolean = false,
    val sourceLoadState: SourceLoadState = if (isLoadingStreams) SourceLoadState.LOADING else if (preloadedStreams.isNotEmpty()) SourceLoadState.LOADED else SourceLoadState.IDLE,
    val streamLoadError: String? = null,
    val loadingStatusText: String = "",
    val episodeRequestId: Long = 0L,
    val openSourcesSidebarToken: Int = 0,
    val awaitManualSourceSelection: Boolean = false,
    val waitForAllSourcesBeforePlay: Boolean = false
)

private val RATING_NUM_REGEX = Regex("(\\d+(?:\\.\\d+)?)")
private val YEAR_FOUR_DIGIT_REGEX = Regex("\\b(19\\d{2}|20\\d{2})\\b")

fun parseRatingValue(raw: String?): Double {
    if (raw.isNullOrBlank()) return 0.0
    val m = RATING_NUM_REGEX.find(raw) ?: return 0.0
    val num = m.groupValues[1].toDoubleOrNull() ?: return 0.0
    return if (num > 10.0 && raw.contains("%")) num / 10.0 else num
}

fun extractYearValue(item: MediaItem): Int? {
    item.year?.takeIf { it in 1900..2100 }?.let { return it }
    return YEAR_FOUR_DIGIT_REGEX.find(item.title)?.groupValues?.getOrNull(1)?.toIntOrNull()
}

fun sortMediaItems(items: List<MediaItem>, sortMode: String): List<MediaItem> = when (sortMode) {
    "Rating" -> items.sortedWith(
        compareByDescending<MediaItem> { parseRatingValue(it.rating) }
            .thenBy { it.title.lowercase() }
    )
    "Title" -> items.sortedBy { it.title.trim().lowercase() }
    "Year" -> items.sortedWith(
        compareByDescending<MediaItem> { extractYearValue(it) ?: 0 }
            .thenBy { it.title.lowercase() }
    )
    else -> items
}

private val SERIES_TITLE_REGEX = Regex(
    """\b(s\d{1,2}\s*e\d{1,2}|season\s*\d+|s\d{1,2}\b|complete\s+series|web\s*series|tv\s*series|all\s+episodes|ep(?:isode)?\s*\d+|vol(?:ume)?\s*\d+|part\s+\d+\s*[-:]\s*ep)\b""",
    RegexOption.IGNORE_CASE
)

fun isSeriesLikeItem(item: MediaItem): Boolean {
    val t = item.type.lowercase()
    if (t.contains("tv") || t.contains("series") || t.contains("drama") ||
        t.contains("show") || t.contains("season") || t.contains("episode") ||
        t.contains("ova") || t.contains("cartoon")
    ) {
        return true
    }
    if ((item.episodeCount ?: 0) > 1) return true
    val tagText = item.tags.joinToString(" ").lowercase()
    if (tagText.contains("series") || tagText.contains("tv show") ||
        tagText.contains("web series") || tagText.contains("k-drama") || tagText.contains("kdrama")
    ) {
        return true
    }
    return SERIES_TITLE_REGEX.containsMatchIn(item.title)
}

fun isAnimeLikeItem(item: MediaItem): Boolean {
    val t = item.type.lowercase()
    val tagText = item.tags.joinToString(" ").lowercase()
    return t.contains("anime") || t.contains("ova") || t.contains("donghua") ||
        t.contains("cartoon") || tagText.contains("anime")
}

fun matchesHomeCategory(item: MediaItem, category: String): Boolean {
    val lc = category.trim().lowercase()
    if (lc.isBlank() || lc == "all") return true
    val t = item.type.lowercase()
    val tagText = item.tags.joinToString(" ").lowercase()
    val titleLower = item.title.lowercase()
    val isSeries = isSeriesLikeItem(item)
    val isAnime = isAnimeLikeItem(item)
    val isLive = t.contains("live") || t.contains("channel") || tagText.contains("live")
    val isSport = t.contains("sport") || tagText.contains("sport") || tagText.contains("game")
    return when (lc) {
        "originals" -> tagText.contains("original") || tagText.contains("exclusive") ||
            titleLower.contains("original") || parseRatingValue(item.rating) >= 7.0
        "movies", "movie" -> (t.contains("movie") || t.contains("film") || (!isSeries && !isAnime && !isLive && !isSport)) &&
            !isSeries && !isAnime && !isLive && !isSport
        "tv shows", "series", "tv" -> (isSeries || t.contains("tv") || t.contains("series") || t.contains("drama") || t.contains("show")) &&
            !isLive && !isSport
        "sports", "sport" -> isSport || isLive
        "anime" -> isAnime
        "live", "live tv" -> isLive
        else -> t.contains(lc) || tagText.contains(lc) || titleLower.contains(lc)
    }
}

enum class AppUpdateStatus {
    IDLE,
    CHECKING,
    UP_TO_DATE,
    AVAILABLE,
    DOWNLOADING,
    READY_TO_INSTALL,
    NEEDS_INSTALL_PERMISSION,
    ERROR
}

data class AppUpdateInfo(
    val versionName: String,
    val tagName: String,
    val title: String,
    val downloadUrl: String,
    val releaseUrl: String,
    val apkSizeBytes: Long = 0L,
    val sha256: String? = null,
    val publishedAt: String? = null,
    val summaryNote: String = "",
    val fullNotes: String = ""
)

data class AppUpdateState(
    val status: AppUpdateStatus = AppUpdateStatus.IDLE,
    val availableUpdate: AppUpdateInfo? = null,
    val downloadedApkPath: String? = null,
    val downloadProgress: Float = 0f,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val lastCheckedMs: Long = 0L,
    val errorMessage: String? = null,
    val showAlertDialog: Boolean = false
)

data class StoredUpdateMeta(
    val lastCheckedMs: Long = 0L,
    val lastNotifiedVersion: String = "",
    val dismissedVersion: String = "",
    val cachedUpdate: AppUpdateInfo? = null
)
