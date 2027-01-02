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
import com.scold.app.data.model.StoredUpdateMeta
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
        val norm = email.lowercase().trim()
        val safe = norm.replace(Regex("[^a-z0-9._-]"), "_").take(40)
        val hash = java.security.MessageDigest.getInstance("SHA-256")
            .digest(norm.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
            .take(16)
        return File(profileDir, "${safe}_$hash.json")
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
                target.parentFile?.mkdirs()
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

    fun loadEpisodeProgress(): Map<String, com.scold.app.data.model.EpisodeProgressEntry> =
        readJsonFile(file("episode_progress.json"), emptyMap())

    fun saveEpisodeProgress(entries: Map<String, com.scold.app.data.model.EpisodeProgressEntry>) {
        val trimmed = if (entries.size > 500) {
            entries.entries.sortedByDescending { it.value.updatedAt }.take(500).associate { it.toPair() }
        } else entries
        writeJsonFile(file("episode_progress.json"), trimmed)
    }

    fun loadStremioAddons(): List<com.scold.app.data.model.StremioAddon> =
        readJsonFile(file("stremio_addons.json"), emptyList())

    fun saveStremioAddons(addons: List<com.scold.app.data.model.StremioAddon>) =
        writeJsonFile(file("stremio_addons.json"), addons)

    fun loadRecentSearches(): List<String> =
        readJsonFile(file("recent_searches.json"), emptyList())

    fun saveRecentSearches(searches: List<String>) =
        writeJsonFile(file("recent_searches.json"), searches.distinct().take(20))

    fun loadRecentSearchesUpdatedAt(): Long =
        runCatching { file("recent_searches_ts.txt").takeIf { it.exists() }?.readText()?.trim()?.toLongOrNull() ?: 0L }
            .getOrDefault(0L)

    fun saveRecentSearchesUpdatedAt(ts: Long) = synchronized(ioLock) {
        runCatching { file("recent_searches_ts.txt").writeText(ts.toString()) }
    }

    fun loadDownloads(): List<DownloadItem> =
        readJsonFile(file("downloads.json"), emptyList())

    fun saveDownloads(items: List<DownloadItem>) =
        writeJsonFile(file("downloads.json"), items.sortedByDescending { it.createdAt })

    fun loadSettings(): ScoldSettings {
        val target = file("settings.json")
        val rawText = synchronized(ioLock) {
            if (target.exists()) runCatching { target.readText() }.getOrNull() else null
        }
        val parsed = if (rawText.isNullOrBlank()) ScoldSettings()
        else runCatching { gson.fromJson(rawText, ScoldSettings::class.java) }.getOrNull() ?: ScoldSettings()
        val hasGlowKey = rawText?.contains("\"glowEnabled\"") == true
        val hasSheenKey = rawText?.contains("\"opticalSheenEnabled\"") == true
        val hasGlowIntensityKey = rawText?.contains("\"glowIntensity\"") == true
        val hasAutoUpdateKey = rawText?.contains("\"autoCheckAppUpdates\"") == true
        val hasNotifyUpdatesKey = rawText?.contains("\"notifyUpdates\"") == true
        val removedWarmTones = setOf("Smoked Amber", "Bronze Dusk", "Champagne Gold")
        val resolvedTone = parsed.glassColorTone?.takeIf { it.isNotBlank() && it !in removedWarmTones } ?: "Crystal Clear"
        return sanitizeSettings(
            parsed.copy(
                glowEnabled = if (hasGlowKey) parsed.glowEnabled else true,
                opticalSheenEnabled = if (hasSheenKey) parsed.opticalSheenEnabled else true,
                glowIntensity = if (hasGlowIntensityKey) parsed.glowIntensity.coerceIn(0f, 2.0f) else 1.0f,
                autoCheckAppUpdates = if (hasAutoUpdateKey) parsed.autoCheckAppUpdates else true,
                notifyUpdates = if (hasNotifyUpdatesKey) parsed.notifyUpdates else true,
                glassColorTone = resolvedTone,
                detailsAmbientEnabled = true,
                detailsPosterBlurEnabled = true
            )
        )
    }

    fun saveSettings(settings: ScoldSettings) = writeJsonFile(file("settings.json"), settings)

    @Suppress("SENSELESS_COMPARISON", "USELESS_ELVIS")
    private fun sanitizeSettings(raw: ScoldSettings): ScoldSettings = runCatching {
        val def = ScoldSettings()
        val rawLg = raw.liquidGlassConfig ?: com.scold.app.data.model.LiquidGlassSettings()
        val defLg = com.scold.app.data.model.LiquidGlassSettings()
        val cleanLg = rawLg.copy(
            blurRadiusDp = if (rawLg.blurRadiusDp.isNaN() || rawLg.blurRadiusDp < 0f) defLg.blurRadiusDp
                else rawLg.blurRadiusDp.coerceIn(0f, 40f),
            transparency = if (rawLg.transparency.isNaN() || rawLg.transparency <= 0f) defLg.transparency
                else rawLg.transparency.coerceIn(0.15f, 0.95f),
            tintStrength = if (rawLg.tintStrength.isNaN() || rawLg.tintStrength < 0f) defLg.tintStrength
                else rawLg.tintStrength.coerceIn(0f, 0.70f),
            borderIntensity = if (rawLg.borderIntensity.isNaN() || rawLg.borderIntensity < 0f) defLg.borderIntensity
                else rawLg.borderIntensity.coerceIn(0f, 2.0f),
            highlightIntensity = if (rawLg.highlightIntensity.isNaN() || rawLg.highlightIntensity < 0f) defLg.highlightIntensity
                else rawLg.highlightIntensity.coerceIn(0f, 2.0f),
            shadowIntensity = if (rawLg.shadowIntensity.isNaN() || rawLg.shadowIntensity < 0f) defLg.shadowIntensity
                else rawLg.shadowIntensity.coerceIn(0f, 2.0f),
            cornerRadiusDp = if (rawLg.cornerRadiusDp <= 0) defLg.cornerRadiusDp
                else rawLg.cornerRadiusDp.coerceIn(8, 36),
            animationDurationMs = if (rawLg.animationDurationMs <= 0) defLg.animationDurationMs
                else rawLg.animationDurationMs.coerceIn(80, 600),
            animationIntensity = if (rawLg.animationIntensity.isNaN() || rawLg.animationIntensity < 0f) defLg.animationIntensity
                else rawLg.animationIntensity.coerceIn(0f, 1.5f),
            renderQuality = rawLg.renderQuality?.takeIf {
                it in setOf("High Quality", "Balanced", "Performance", "Battery Saver")
            } ?: defLg.renderQuality,
            themeMode = rawLg.themeMode?.takeIf {
                it in setOf("Auto", "Light", "Dark")
            } ?: defLg.themeMode
        )
        val rawExtra = raw.streamingPrefs ?: com.scold.app.data.model.StreamingExtraSettings()
        val defExtra = com.scold.app.data.model.StreamingExtraSettings()
        val cleanExtra = rawExtra.copy(
            skipIntroSeconds = rawExtra.skipIntroSeconds.takeIf { it in setOf(0, 60, 85, 90, 120) } ?: defExtra.skipIntroSeconds,
            boostSpeedMultiplier = if (rawExtra.boostSpeedMultiplier.isNaN() || rawExtra.boostSpeedMultiplier <= 1.0f) defExtra.boostSpeedMultiplier
                else rawExtra.boostSpeedMultiplier.coerceIn(1.25f, 3.0f),
            pauseDetailsDelaySeconds = if (rawExtra.pauseDetailsDelaySeconds <= 0) defExtra.pauseDetailsDelaySeconds
                else rawExtra.pauseDetailsDelaySeconds.coerceIn(1, 10),
            stillWatchingPromptEpisodes = rawExtra.stillWatchingPromptEpisodes.takeIf { it in setOf(0, 3, 5, 8) } ?: defExtra.stillWatchingPromptEpisodes,
            autoSkipOutroSeconds = rawExtra.autoSkipOutroSeconds.takeIf { it in setOf(0, 30, 60, 90) } ?: defExtra.autoSkipOutroSeconds,
            videoCacheMb = rawExtra.videoCacheMb.takeIf { it in setOf(0, 100, 250, 500, 1024) } ?: defExtra.videoCacheMb,
            rewindBufferSeconds = rawExtra.rewindBufferSeconds.takeIf { it in setOf(10, 30, 60, 120) } ?: defExtra.rewindBufferSeconds,
            subtitleFontStyle = rawExtra.subtitleFontStyle?.takeIf { it in setOf("Sans", "Display", "Mono", "Serif") } ?: defExtra.subtitleFontStyle,
            subtitleEdgeStyle = rawExtra.subtitleEdgeStyle?.takeIf { it in setOf("None", "Outline", "Drop Shadow", "Raised", "Depressed") } ?: defExtra.subtitleEdgeStyle,
            subtitleVerticalPosition = rawExtra.subtitleVerticalPosition?.takeIf { it in setOf("Bottom", "Elevated", "Top") } ?: defExtra.subtitleVerticalPosition,
            detailsLayoutStyle = rawExtra.detailsLayoutStyle?.takeIf { it in setOf("Classic", "Poster Ledger", "Key-Art Stage") } ?: defExtra.detailsLayoutStyle,
            episodeLayoutStyle = rawExtra.episodeLayoutStyle?.takeIf { it in setOf("Vertical", "Horizontal") } ?: defExtra.episodeLayoutStyle,
            contentRegion = rawExtra.contentRegion?.takeIf { it in setOf("Auto", "IN", "US", "GB", "JP", "KR", "GLOBAL") } ?: defExtra.contentRegion,
            maxConcurrentDownloads = if (rawExtra.maxConcurrentDownloads <= 0) defExtra.maxConcurrentDownloads
                else rawExtra.maxConcurrentDownloads.coerceIn(1, 4)
        )
        raw.copy(
            themeMode = raw.themeMode?.ifBlank { def.themeMode } ?: def.themeMode,
            uiSurfaceStyle = raw.uiSurfaceStyle?.takeIf {
                it == "Liquid Glass" || it == "Solid"
            } ?: "Liquid Glass",
            gradientPreset = raw.gradientPreset?.ifBlank { def.gradientPreset } ?: def.gradientPreset,
            glassColorTone = raw.glassColorTone?.ifBlank { def.glassColorTone } ?: def.glassColorTone,
            glowIntensity = raw.glowIntensity.coerceIn(0f, 2.0f),
            glassRefractionStrength = if (raw.glassRefractionStrength <= 0f) def.glassRefractionStrength
                else raw.glassRefractionStrength.coerceIn(0.3f, 1.5f),
            liquidGlassConfig = cleanLg,
            streamingPrefs = cleanExtra,
            dockStyle = raw.dockStyle?.takeIf {
                it in setOf(
                    "Floating Pill", "Unified Bar", "Full Width", "Minimal",
                    "Split Capsule", "Cyber Bar", "Soft Glass", "Floating Tray"
                )
            } ?: def.dockStyle,
            dockSize = raw.dockSize?.takeIf {
                it == "Compact" || it == "Standard" || it == "Large"
            } ?: def.dockSize,
            dockIndicatorStyle = raw.dockIndicatorStyle?.takeIf {
                it in setOf(
                    "Liquid Lens", "Glow Pill", "Dot", "Bar",
                    "Ring", "Aurora Pill", "Underline Glow"
                )
            } ?: def.dockIndicatorStyle,
            dockTabAnimation = raw.dockTabAnimation?.takeIf {
                it == "Icon Expand" || it == "iOS 27 Slide" || it == "Liquid Morph" || it == "Fade"
            } ?: def.dockTabAnimation,
            dockOpacity = if (raw.dockOpacity <= 0f) def.dockOpacity else raw.dockOpacity.coerceIn(0.35f, 1.0f),
            dockCornerRadius = if (raw.dockCornerRadius <= 0) def.dockCornerRadius else raw.dockCornerRadius.coerceIn(14, 36),
            dockBottomOffset = if (raw.dockBottomOffset <= 0) def.dockBottomOffset else raw.dockBottomOffset.coerceIn(6, 28),
            dockHorizontalMargin = if (raw.dockHorizontalMargin <= 0) def.dockHorizontalMargin else raw.dockHorizontalMargin.coerceIn(10, 44),
            dockBorderWidth = if (raw.dockBorderWidth <= 0f) def.dockBorderWidth else raw.dockBorderWidth.coerceIn(0.5f, 2.2f),
            toastPillStyle = raw.toastPillStyle?.takeIf {
                it in setOf(
                    "Classic Glass", "Dynamic Island", "Minimal Flat", "Glow Border",
                    "Pill Outline", "Neon Edge", "Floating Card", "Capsule Accent",
                    "Compact Dot", "Aurora Blur"
                )
            } ?: def.toastPillStyle,
            accentTheme = raw.accentTheme?.ifBlank { def.accentTheme } ?: def.accentTheme,
            backgroundStyle = raw.backgroundStyle?.ifBlank { def.backgroundStyle } ?: def.backgroundStyle,
            tmdbApiKey = raw.tmdbApiKey ?: "",
            tmdbSessionId = raw.tmdbSessionId ?: "",
            tmdbAccountName = raw.tmdbAccountName ?: "",
            lastDownloadQuality = raw.lastDownloadQuality?.ifBlank { def.lastDownloadQuality } ?: def.lastDownloadQuality,
            lastDownloadSource = raw.lastDownloadSource?.ifBlank { def.lastDownloadSource } ?: def.lastDownloadSource,
            lastStreamPickerCategory = raw.lastStreamPickerCategory?.ifBlank { def.lastStreamPickerCategory } ?: def.lastStreamPickerCategory,
            lastStreamPickerSort = raw.lastStreamPickerSort?.ifBlank { def.lastStreamPickerSort } ?: def.lastStreamPickerSort,
            uiDensity = raw.uiDensity?.ifBlank { def.uiDensity } ?: def.uiDensity,
            appLanguage = raw.appLanguage?.ifBlank { def.appLanguage } ?: def.appLanguage,
            defaultPlayer = raw.defaultPlayer?.ifBlank { def.defaultPlayer } ?: def.defaultPlayer,
            preferredQuality = raw.preferredQuality?.ifBlank { def.preferredQuality } ?: def.preferredQuality,
            defaultAspectMode = raw.defaultAspectMode?.ifBlank { def.defaultAspectMode } ?: def.defaultAspectMode,
            fullscreenOrientation = raw.fullscreenOrientation?.ifBlank { def.fullscreenOrientation } ?: def.fullscreenOrientation,
            sourceUnavailableBehavior = raw.sourceUnavailableBehavior?.ifBlank { def.sourceUnavailableBehavior } ?: def.sourceUnavailableBehavior,
            preferredSourceKey = raw.preferredSourceKey ?: "",
            playerLayoutStyle = raw.playerLayoutStyle?.let {
                when (it) {
                    "Netflix Classic" -> "Netflix"
                    "Compact Pro" -> "Minimal Clean"
                    else -> it
                }
            }?.takeIf {
                it in setOf("Cinema Glass", "Stremio", "Nuvio", "YouTube", "Netflix", "Prime Video", "Minimal Clean", "Apple TV")
            } ?: def.playerLayoutStyle,
            playerSeekBarStyle = raw.playerSeekBarStyle?.let {
                if (it == "ColorOS Fluid" || it == "ColorOS Pill") "Frosted Glass" else it
            }?.takeIf {
                it in setOf(
                    "Auto", "Capsule White",
                    "Accent Glow", "Thin Line", "Segmented", "YouTube Red",
                    "Netflix Red", "Prime Blue", "Stremio Violet", "Neon Pulse", "Frosted Glass"
                )
            } ?: def.playerSeekBarStyle,
            playerButtonShape = raw.playerButtonShape?.takeIf {
                it in setOf("Circle", "Rounded", "Square", "Minimal")
            } ?: def.playerButtonShape,
            playerCenterButtonStyle = raw.playerCenterButtonStyle?.takeIf {
                it in setOf(
                    "Classic Solid", "Glass Ring", "Minimal Icon", "Capsule Split",
                    "Halo Glow", "Soft Square", "Outlined Pro", "Cinema Filled"
                )
            } ?: def.playerCenterButtonStyle,
            playerControlBarStyle = raw.playerControlBarStyle?.takeIf {
                it in setOf("Auto", "Floating Pills", "Docked Bar", "Borderless")
            } ?: def.playerControlBarStyle,
            reloadIconStyle = raw.reloadIconStyle?.takeIf {
                it in setOf("Circular", "Orbit", "Pulse", "Bounce Dots", "Bars", "Arrow Spin", "Scold Glow", "Film Reel")
            } ?: def.reloadIconStyle,
            playerControlsOpacity = if (raw.playerControlsOpacity <= 0f) def.playerControlsOpacity
                else raw.playerControlsOpacity.coerceIn(0.35f, 1.0f),
            playerCenterButtonScale = if (raw.playerCenterButtonScale <= 0f) def.playerCenterButtonScale
                else raw.playerCenterButtonScale.coerceIn(0.80f, 1.25f),
            playerIconSizeScale = if (raw.playerIconSizeScale <= 0f) def.playerIconSizeScale
                else raw.playerIconSizeScale.coerceIn(0.80f, 1.30f),
            playerSeekBarHeight = if (raw.playerSeekBarHeight <= 0f) def.playerSeekBarHeight
                else raw.playerSeekBarHeight.coerceIn(2.0f, 8.0f),
            playerScrimStrength = if (raw.playerScrimStrength < 0f) def.playerScrimStrength
                else raw.playerScrimStrength.coerceIn(0.0f, 1.0f),
            playerAutoHideSeconds = if (raw.playerAutoHideSeconds < 0) def.playerAutoHideSeconds
                else raw.playerAutoHideSeconds.coerceIn(0, 10),
            playerGestureSensitivity = if (raw.playerGestureSensitivity <= 0f) def.playerGestureSensitivity
                else raw.playerGestureSensitivity.coerceIn(0.5f, 2.0f),
            playerEdgeIconsEnabled = false,
            playerEdgeIconsSide = "Right",
            playerHiddenIconsTabEnabled = false,
            playerTopIcons = raw.playerTopIcons?.distinct() ?: def.playerTopIcons,
            playerCenterIcons = emptyList(),
            playerBottomIcons = raw.playerBottomIcons?.distinct() ?: def.playerBottomIcons,
            playerEdgeIcons = emptyList(),
            wifiQuality = raw.wifiQuality?.ifBlank { def.wifiQuality } ?: def.wifiQuality,
            mobileDataQuality = raw.mobileDataQuality?.ifBlank { def.mobileDataQuality } ?: def.mobileDataQuality,
            bufferingProfile = raw.bufferingProfile?.ifBlank { def.bufferingProfile } ?: def.bufferingProfile,
            dnsProvider = raw.dnsProvider?.ifBlank { def.dnsProvider } ?: def.dnsProvider,
            customUserAgent = raw.customUserAgent?.ifBlank { def.customUserAgent } ?: def.customUserAgent,
            preferredLanguage = raw.preferredLanguage?.ifBlank { def.preferredLanguage } ?: def.preferredLanguage,
            downloadQuality = raw.downloadQuality?.ifBlank { def.downloadQuality } ?: def.downloadQuality,
            defaultDownloadQuality = raw.defaultDownloadQuality?.ifBlank { def.defaultDownloadQuality } ?: def.defaultDownloadQuality,
            visibleCategories = raw.visibleCategories?.ifEmpty { def.visibleCategories } ?: def.visibleCategories,
            homeContentSort = raw.homeContentSort?.ifBlank { def.homeContentSort } ?: def.homeContentSort,
            defaultHomeSection = raw.defaultHomeSection?.ifBlank { def.defaultHomeSection } ?: def.defaultHomeSection,
            homeCategoryBarStyle = raw.homeCategoryBarStyle?.takeIf {
                it in setOf("OTT Pills", "Sliding Capsule", "Outline Only", "Solid Pills")
            } ?: def.homeCategoryBarStyle,
            homeCategoryBarPosition = raw.homeCategoryBarPosition?.takeIf {
                it in setOf("Top", "Below Hero")
            } ?: def.homeCategoryBarPosition,
            homeCategoryPillRadius = if (raw.homeCategoryPillRadius <= 0) def.homeCategoryPillRadius
                else raw.homeCategoryPillRadius.coerceIn(6, 28),
            homeCategoryPillHeight = if (raw.homeCategoryPillHeight <= 0) def.homeCategoryPillHeight
                else raw.homeCategoryPillHeight.coerceIn(30, 46),
            homeCategoryPillAlpha = raw.homeCategoryPillAlpha.coerceIn(0f, 0.85f),
            homeHeroStyle = raw.homeHeroStyle?.takeIf {
                it in setOf("Showcase Card", "Cinematic", "Editorial Card", "Minimal")
            } ?: def.homeHeroStyle,
            homeHeroPosterStyle = raw.homeHeroPosterStyle?.takeIf {
                it in setOf("Wide Backdrop", "Portrait")
            } ?: def.homeHeroPosterStyle,
            homeHeroHeight = raw.homeHeroHeight?.takeIf {
                it in setOf("Compact", "Standard", "Immersive", "Full")
            } ?: def.homeHeroHeight,
            homeHeroIndicator = raw.homeHeroIndicator?.takeIf {
                it in setOf("Pill", "Dash", "Dots", "Hidden")
            } ?: def.homeHeroIndicator,
            homeHeroSlideSeconds = if (raw.homeHeroSlideSeconds <= 0) def.homeHeroSlideSeconds
                else raw.homeHeroSlideSeconds.coerceIn(4, 12),
            homeHeroVignette = if (raw.homeHeroVignette <= 0f) def.homeHeroVignette
                else raw.homeHeroVignette.coerceIn(0.40f, 1.0f),
            homeHeroPeekPaddingDp = raw.homeHeroPeekPaddingDp.coerceIn(0, 40),
            homeHeroCardSpacingDp = if (raw.homeHeroCardSpacingDp <= 0) def.homeHeroCardSpacingDp
                else raw.homeHeroCardSpacingDp.coerceIn(4, 24),
            homeHeroCardCornerRadius = raw.homeHeroCardCornerRadius.coerceIn(0, 32),
            homeHeroBadgeText = raw.homeHeroBadgeText?.ifBlank { def.homeHeroBadgeText } ?: def.homeHeroBadgeText,
            homeHeroBadgeColor = raw.homeHeroBadgeColor?.ifBlank { def.homeHeroBadgeColor } ?: def.homeHeroBadgeColor,
            homeHeroTitleMode = raw.homeHeroTitleMode?.takeIf {
                it in setOf("Logo + Text", "Text Only", "Logo Only")
            } ?: def.homeHeroTitleMode,
            homeHeroWatchButtonStyle = raw.homeHeroWatchButtonStyle?.takeIf {
                it in setOf("White Rounded", "Theme Accent", "Glass Outline", "Pill White")
            } ?: def.homeHeroWatchButtonStyle,
            homeCardStyle = raw.homeCardStyle?.takeIf {
                it in setOf("Poster 2:3", "Backdrop 16:9", "Square")
            } ?: def.homeCardStyle,
            homeCardSize = raw.homeCardSize?.takeIf {
                it in setOf("Compact", "Standard", "Large")
            } ?: def.homeCardSize,
            homeCardCornerRadius = if (raw.homeCardCornerRadius <= 0) def.homeCardCornerRadius
                else raw.homeCardCornerRadius.coerceIn(8, 24),
            homeCardTitlePosition = raw.homeCardTitlePosition?.takeIf {
                it in setOf("Below", "Overlay", "Hidden")
            } ?: def.homeCardTitlePosition,
            homeHeaderStyle = raw.homeHeaderStyle?.takeIf {
                it in setOf("Classic", "Accent Bar", "Pill", "Minimal")
            } ?: def.homeHeaderStyle,
            homeSectionSpacing = raw.homeSectionSpacing?.takeIf {
                it in setOf("Compact", "Balanced", "Spacious")
            } ?: def.homeSectionSpacing,
            homeTopSourcePillPosition = raw.homeTopSourcePillPosition?.takeIf {
                it in setOf("Left", "Right")
            } ?: def.homeTopSourcePillPosition,
            homeSourcePillScale = if (raw.homeSourcePillScale <= 0f) def.homeSourcePillScale
                else raw.homeSourcePillScale.coerceIn(0.75f, 1.35f),
            homeKeepWatchingStyle = raw.homeKeepWatchingStyle?.takeIf {
                it in setOf("Portrait", "Wide Backdrop")
            } ?: def.homeKeepWatchingStyle,
            savedSortOrder = raw.savedSortOrder?.takeIf {
                it in setOf("Newest", "Oldest")
            } ?: def.savedSortOrder,
            preferredSubtitleLanguage = raw.preferredSubtitleLanguage?.ifBlank { def.preferredSubtitleLanguage } ?: def.preferredSubtitleLanguage,
            preferredAudioLanguage = raw.preferredAudioLanguage?.ifBlank { def.preferredAudioLanguage } ?: def.preferredAudioLanguage,
            subtitleTextColor = raw.subtitleTextColor?.ifBlank { def.subtitleTextColor } ?: def.subtitleTextColor,
            performanceMode = raw.performanceMode?.ifBlank { def.performanceMode } ?: def.performanceMode,
            cacheLimitMb = if (raw.cacheLimitMb <= 0) def.cacheLimitMb else raw.cacheLimitMb.coerceIn(50, 4096),
            cloudSyncConfig = raw.cloudSyncConfig ?: def.cloudSyncConfig,
            repoDirectoryUrl = raw.repoDirectoryUrl?.ifBlank { def.repoDirectoryUrl } ?: def.repoDirectoryUrl,
            startupAnimationStyle = raw.startupAnimationStyle?.takeIf {
                it in setOf(
                    "Cinema Glow", "IMAX Letterbox", "Neon Pulse", "Curtain Reveal",
                    "Film Reel Flare", "Prism Split", "Obsidian Rise", "Golden Horizon"
                )
            } ?: def.startupAnimationStyle,
            homeBrandStyle = raw.homeBrandStyle?.takeIf {
                it in setOf(
                    "Cinema Slash", "Emblem Badge", "Crown Minimal", "Neon Outline",
                    "Film Ticket", "Apex Mono", "Aperture Mark", "Gold Crest"
                )
            } ?: def.homeBrandStyle,
            appBgImageMode = raw.appBgImageMode?.takeIf {
                it in setOf("None", "Popular Movie Art", "Custom Image")
            } ?: def.appBgImageMode,
            appBgCustomImagePath = raw.appBgCustomImagePath ?: "",
            appBgPopularIndex = raw.appBgPopularIndex.coerceAtLeast(0),
            appBgOpacity = if (raw.appBgOpacity <= 0f) def.appBgOpacity else raw.appBgOpacity.coerceIn(0.05f, 0.85f),
            appBgBlurDp = raw.appBgBlurDp.coerceIn(0f, 32f),
            appBgDimAlpha = raw.appBgDimAlpha.coerceIn(0f, 0.90f),
            searchBarStyle = raw.searchBarStyle?.takeIf {
                it in setOf("Liquid Glass", "Solid", "Outline")
            } ?: def.searchBarStyle,
            searchBarRadius = if (raw.searchBarRadius <= 0) def.searchBarRadius else raw.searchBarRadius.coerceIn(8, 32),
            searchGridColumns = if (raw.searchGridColumns <= 0) def.searchGridColumns else raw.searchGridColumns.coerceIn(2, 4),
            searchCardCornerRadius = if (raw.searchCardCornerRadius <= 0) def.searchCardCornerRadius else raw.searchCardCornerRadius.coerceIn(6, 24),
            searchDefaultSort = raw.searchDefaultSort?.ifBlank { def.searchDefaultSort } ?: def.searchDefaultSort,
            libraryDefaultTab = raw.libraryDefaultTab.coerceIn(0, 2),
            libraryLayoutMode = raw.libraryLayoutMode?.takeIf {
                it in setOf("Grid", "List")
            } ?: def.libraryLayoutMode,
            libraryGridColumns = if (raw.libraryGridColumns <= 0) def.libraryGridColumns else raw.libraryGridColumns.coerceIn(2, 4),
            libraryCardCornerRadius = if (raw.libraryCardCornerRadius <= 0) def.libraryCardCornerRadius else raw.libraryCardCornerRadius.coerceIn(6, 24),
            appIcon = raw.appIcon?.takeIf { it in com.scold.app.data.icon.AppIconManager.validIds } ?: def.appIcon,
            defaultHomeSource = raw.defaultHomeSource?.trim()?.let {
                if (it.equals("Movie Database", ignoreCase = true)) ScoldSettings.TMDB_SOURCE else it.ifBlank { def.defaultHomeSource }
            } ?: def.defaultHomeSource,
            lastHomeSource = raw.lastHomeSource?.trim()?.let {
                if (it.equals("Movie Database", ignoreCase = true)) ScoldSettings.TMDB_SOURCE else it
            }.orEmpty()
        )
    }.getOrElse { ScoldSettings() }

    // --- Accounts & Sync ---

    fun loadActiveAccount(): UserAccount? = synchronized(ioLock) {
        val target = file("active_account.json")
        if (!target.exists()) return@synchronized null
        runCatching { gson.fromJson(target.readText(), UserAccount::class.java) }.getOrNull()
    }

    fun saveActiveAccount(account: UserAccount?) {
        val target = file("active_account.json")
        if (account == null) {
            synchronized(ioLock) { target.delete() }
        } else {
            writeJsonFile(target, account)
        }
    }

    fun loadLocalAccounts(): List<LocalAccountRecord> = synchronized(ioLock) {
        val target = file("local_accounts.json")
        if (!target.exists()) return@synchronized emptyList()
        runCatching {
            val type = object : TypeToken<List<LocalAccountRecord>>() {}.type
            gson.fromJson<List<LocalAccountRecord>>(target.readText(), type).orEmpty()
        }.getOrDefault(emptyList())
    }

    fun saveLocalAccounts(records: List<LocalAccountRecord>) =
        writeJsonFile(file("local_accounts.json"), records)

    @Suppress("USELESS_ELVIS")
    fun loadProfileSnapshot(email: String): SyncPayload? = synchronized(ioLock) {
        val target = profileFile(email)
        if (!target.exists()) return@synchronized null
        runCatching {
            val parsed = gson.fromJson(target.readText(), SyncPayload::class.java) ?: return@runCatching null
            parsed.copy(
                myList = parsed.myList ?: emptyList(),
                continueWatching = parsed.continueWatching ?: emptyList(),
                episodeProgress = parsed.episodeProgress ?: emptyMap(),
                recentSearches = parsed.recentSearches ?: emptyList(),
                settings = sanitizeSettings(parsed.settings ?: ScoldSettings()),
                repos = parsed.repos ?: emptyList(),
                mediaSources = parsed.mediaSources ?: emptyMap(),
                sourceRecords = parsed.sourceRecords ?: emptyMap(),
                installedPlugins = parsed.installedPlugins ?: emptyList(),
                stremioAddons = parsed.stremioAddons ?: emptyList()
            )
        }.getOrNull()
    }

    fun saveProfileSnapshot(email: String, payload: SyncPayload) =
        writeJsonFile(profileFile(email), payload)

    @Suppress("USELESS_ELVIS")
    fun loadCachedHomeSections(): List<com.scold.app.data.model.HomeSection> =
        readJsonFile<List<com.scold.app.data.model.HomeSection>>(file("home_sections_cache.json"), emptyList())
            .map { sec ->
                sec.copy(
                    title = sec.title ?: "",
                    providerName = sec.providerName ?: "",
                    items = sec.items ?: emptyList(),
                    feedName = sec.feedName ?: "",
                    feedData = sec.feedData ?: "",
                    curatedType = sec.curatedType ?: ""
                )
            }

    fun saveCachedHomeSections(sections: List<com.scold.app.data.model.HomeSection>) =
        writeJsonFile(file("home_sections_cache.json"), sections.take(24))

    fun loadMediaSources(): Map<String, String> =
        readJsonFile(file("media_sources.json"), emptyMap())

    fun saveMediaSources(sources: Map<String, String>) =
        writeJsonFile(file("media_sources.json"), sources)

    fun exportBackupJson(payload: SyncPayload): String =
        com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(payload)

    @Suppress("USELESS_ELVIS")
    fun parseBackupJson(json: String): SyncPayload {
        val cleaned = json.removePrefix("\uFEFF").trim()
        require(cleaned.startsWith("{")) { "Selected file is not a valid JSON backup" }
        val parsed = gson.fromJson(cleaned, SyncPayload::class.java)
            ?: error("Invalid backup JSON")
        return parsed.copy(
            myList = parsed.myList ?: emptyList(),
            continueWatching = parsed.continueWatching ?: emptyList(),
            episodeProgress = parsed.episodeProgress ?: emptyMap(),
            recentSearches = parsed.recentSearches ?: emptyList(),
            settings = sanitizeSettings(parsed.settings ?: ScoldSettings()),
            repos = parsed.repos ?: emptyList(),
            mediaSources = parsed.mediaSources ?: emptyMap(),
            sourceRecords = parsed.sourceRecords ?: emptyMap(),
            installedPlugins = parsed.installedPlugins ?: emptyList(),
            stremioAddons = parsed.stremioAddons ?: emptyList()
        )
    }

    // --- In-App Update Metadata ---

    fun loadAppUpdateMeta(): StoredUpdateMeta = synchronized(ioLock) {
        val target = file("app_update_meta.json")
        if (!target.exists()) return@synchronized StoredUpdateMeta()
        runCatching { gson.fromJson(target.readText(), StoredUpdateMeta::class.java) }
            .getOrNull() ?: StoredUpdateMeta()
    }

    fun saveAppUpdateMeta(meta: StoredUpdateMeta) {
        writeJsonFile(file("app_update_meta.json"), meta)
    }
}
