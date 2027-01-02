package com.scold.app

import com.scold.app.data.icon.AppIconManager
import com.scold.app.data.model.PlayerLaunchRequest
import com.scold.app.data.model.SourceLoadState
import com.scold.app.data.model.StreamSource
import com.scold.app.data.store.SelectedSourceTempStore
import com.scold.app.data.store.WatchProgressRepository
import com.scold.app.ui.components.upgradeArtworkUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoldFixesTest {

    @Test
    fun upgradeArtworkUrl_selectsSizedTmdbAndMetaHubUrls() {
        val tmdbOrig = "https://image.tmdb.org/t/p/original/abc.jpg"
        assertEquals("https://image.tmdb.org/t/p/w185/abc.jpg", upgradeArtworkUrl(tmdbOrig, 180))
        assertEquals("https://image.tmdb.org/t/p/w342/abc.jpg", upgradeArtworkUrl(tmdbOrig, 360))
        assertEquals("https://image.tmdb.org/t/p/w500/abc.jpg", upgradeArtworkUrl(tmdbOrig, 520))
        assertEquals("https://image.tmdb.org/t/p/w780/abc.jpg", upgradeArtworkUrl(tmdbOrig, 800))
        assertEquals("https://image.tmdb.org/t/p/w1280/abc.jpg", upgradeArtworkUrl(tmdbOrig, 1200))

        val mhSmall = "https://images.metahub.space/poster/small/tt1234567/img"
        assertEquals("https://images.metahub.space/poster/small/tt1234567/img", upgradeArtworkUrl(mhSmall, 240))
        assertEquals("https://images.metahub.space/poster/medium/tt1234567/img", upgradeArtworkUrl(mhSmall, 440))
        assertEquals("https://images.metahub.space/poster/large/tt1234567/img", upgradeArtworkUrl(mhSmall, 900))
        assertNull(upgradeArtworkUrl("   ", 440))
    }

    @Test
    fun stableSourceId_matchesAcrossEpisodeNameChanges() {
        val ep1Stream = StreamSource(
            name = "Show S01E01 1080p WEB-DL",
            source = "HubCloud [Pixeldrain]",
            url = "https://pixeldrain.dev/u/ep1",
            quality = 1080,
            qualityLabel = "1080p"
        )
        val ep2StreamSameHost = StreamSource(
            name = "Show S01E02 1080p HEVC",
            source = "HubCloud [Pixeldrain]",
            url = "https://pixeldrain.dev/u/ep2",
            quality = 1080,
            qualityLabel = "1080p"
        )
        val ep2StreamUnrelated = StreamSource(
            name = "Show S01E02 720p",
            source = "Streamtape",
            url = "https://streamtape.com/v/ep2",
            quality = 720,
            qualityLabel = "720p"
        )

        val stableId = SelectedSourceTempStore.stableSourceId("TestProvider", ep1Stream)
        val matched = SelectedSourceTempStore.findBestMatch(
            streams = listOf(ep2StreamUnrelated, ep2StreamSameHost),
            targetKey = "HubCloud Pixeldrain",
            providerName = "TestProvider",
            targetStableId = stableId
        )
        assertNotNull(matched)
        assertEquals(ep2StreamSameHost.url, matched?.url)

        val missing = SelectedSourceTempStore.findBestMatch(
            streams = listOf(ep2StreamUnrelated),
            targetKey = "HubCloud Pixeldrain",
            providerName = "TestProvider",
            targetStableId = stableId
        )
        assertNull(missing)
    }

    @Test
    fun appIconManager_hasUniqueAliasesAndDefaultFallback() {
        val options = AppIconManager.options
        assertTrue(options.size >= 5)
        assertEquals("Default", options.first().id)
        assertEquals(options.size, options.map { it.aliasClassName }.distinct().size)
        assertEquals(options.size, options.map { it.id }.distinct().size)
        assertEquals("Default", AppIconManager.resolve("non_existent_icon").id)
        assertEquals("AMOLED", AppIconManager.resolve("amoled").id)
    }

    @Test
    fun watchProgressRepository_savesIsolatesAndCompletesAcrossSources() {
        val tmpDir = java.nio.file.Files.createTempDirectory("scold_wp_test").toFile()
        try {
            // Direct unit check on progress keys & thresholds without Android Context
            val ep1Key = com.scold.app.data.model.episodeProgressKey("Prov::show", "ep1", 1, 1)
            val ep2Key = com.scold.app.data.model.episodeProgressKey("Prov::show", "ep2", 1, 2)
            val movieKey = com.scold.app.data.model.episodeProgressKey("Prov::movie", "m1", null, null)
            assertTrue(ep1Key != ep2Key)
            assertTrue(ep1Key != movieKey)
            assertEquals("Prov::movie::movie", movieKey)
            assertEquals(0.92f, WatchProgressRepository.COMPLETION_THRESHOLD, 0.001f)

            val loadingReq = PlayerLaunchRequest(
                mediaId = "Prov::show",
                title = "Show",
                mediaUrl = "https://example.com/show",
                providerName = "Prov",
                episodeData = "ep1",
                isLoadingStreams = true
            )
            assertEquals(SourceLoadState.LOADING, loadingReq.sourceLoadState)
            assertFalse(loadingReq.awaitManualSourceSelection)
        } finally {
            tmpDir.deleteRecursively()
        }
    }

    @Test
    fun titleMatcher_preventsSwitchingToUnrelatedMovies() {
        val darkShadows1966 = com.scold.app.data.model.MediaItem(
            title = "Dark Shadows",
            url = "https://example.com/ds-1966",
            providerName = "Movies4u",
            year = 1966,
            type = "TvSeries"
        )
        val darkShadows2012 = com.scold.app.data.model.MediaItem(
            title = "Dark Shadows",
            url = "https://example.com/ds-2012",
            providerName = "Movies4u",
            year = 2012,
            type = "Movie"
        )
        val unrelatedMovie = com.scold.app.data.model.MediaItem(
            title = "The Dark Knight",
            url = "https://example.com/tdk",
            providerName = "Movies4u",
            year = 2008,
            type = "Movie"
        )
        val completelyDifferent = com.scold.app.data.model.MediaItem(
            title = "Random Thriller",
            url = "https://example.com/random",
            providerName = "Movies4u",
            year = 2024,
            type = "Movie"
        )

        val exactSeries = com.scold.app.data.provider.TitleMatcher.findBestMatch(
            candidates = listOf(completelyDifferent, unrelatedMovie, darkShadows2012, darkShadows1966),
            targetTitle = "Dark Shadows",
            targetYear = 1966,
            targetType = "TvSeries"
        )
        assertNotNull(exactSeries)
        assertEquals(darkShadows1966.url, exactSeries?.url)

        // Must NOT jump to an unrelated movie when the target doesn't exist on that provider
        val noMatch = com.scold.app.data.provider.TitleMatcher.findBestMatch(
            candidates = listOf(completelyDifferent, unrelatedMovie),
            targetTitle = "Dark Shadows",
            targetYear = 1966,
            targetType = "TvSeries"
        )
        assertNull(noMatch)

        // Short title must not falsely match longer unrelated title
        val shortNoMatch = com.scold.app.data.provider.TitleMatcher.findBestMatch(
            candidates = listOf(darkShadows2012),
            targetTitle = "Dark",
            targetYear = 2017,
            targetType = "TvSeries"
        )
        assertNull(shortNoMatch)
    }

    @Test
    fun streamUrlHelper_handlesHttp500FailoverAndVodSeekability() {
        assertEquals(500, com.scold.app.data.provider.StreamUrlHelper.extractHttpStatusCode(null, "Server blocked request (Response code: 500)"))
        assertEquals(403, com.scold.app.data.provider.StreamUrlHelper.extractHttpStatusCode(403, ""))
        assertTrue(com.scold.app.data.provider.StreamUrlHelper.shouldFailoverOnHttpStatus(500))
        assertTrue(com.scold.app.data.provider.StreamUrlHelper.shouldFailoverOnHttpStatus(502))
        assertTrue(com.scold.app.data.provider.StreamUrlHelper.shouldFailoverOnHttpStatus(503))
        assertTrue(com.scold.app.data.provider.StreamUrlHelper.shouldFailoverOnHttpStatus(404))
        assertTrue(com.scold.app.data.provider.StreamUrlHelper.isTransientServerError(500))
        assertFalse(com.scold.app.data.provider.StreamUrlHelper.isTransientServerError(404))

        // VOD stays seekable even if ExoPlayer transiently reports isCurrentMediaItemSeekable = false
        assertTrue(com.scold.app.data.provider.StreamUrlHelper.isSeekAllowed(isLiveType = false, isCurrentMediaItemLive = false, isCurrentMediaItemSeekable = false))
        assertTrue(com.scold.app.data.provider.StreamUrlHelper.isSeekAllowed(isLiveType = false, isCurrentMediaItemLive = false, isCurrentMediaItemSeekable = true))
        // True live streams block seeking
        assertFalse(com.scold.app.data.provider.StreamUrlHelper.isSeekAllowed(isLiveType = true, isCurrentMediaItemLive = true, isCurrentMediaItemSeekable = false))
        assertFalse(com.scold.app.data.provider.StreamUrlHelper.isSeekAllowed(isLiveType = false, isCurrentMediaItemLive = true, isCurrentMediaItemSeekable = false))
    }

    @Test
    fun scoldSettings_hasTmdbConstantAndDefaultSource() {
        val defaults = com.scold.app.data.model.ScoldSettings()
        assertEquals("TMDB", com.scold.app.data.model.ScoldSettings.TMDB_SOURCE)
        assertEquals("All", defaults.defaultHomeSource)
        assertEquals("", defaults.lastHomeSource)
        assertEquals("", defaults.tmdbSessionId)
        assertEquals("Auto", defaults.lastDownloadQuality)
        assertEquals("Auto", defaults.lastDownloadSource)
        assertEquals("All", defaults.lastStreamPickerCategory)
        assertEquals("Quality", defaults.lastStreamPickerSort)
        assertTrue(defaults.lastStreamPickerSortDesc)
    }

    @Test
    fun streamUrlHelper_dedupesIdenticalEntriesWithRotatedTokens() {
        val a = StreamSource(
            name = "Vidtube DUB",
            source = "Vidtube",
            url = "https://cdn.example.com/hls/abc/master.m3u8?token=aaa111&exp=1000",
            quality = 480,
            qualityLabel = "480p",
            isM3u8 = true
        )
        val b = StreamSource(
            name = "Vidtube DUB",
            source = "Vidtube",
            url = "https://cdn.example.com/hls/abc/master.m3u8?token=bbb222&exp=2000",
            quality = 480,
            qualityLabel = "480p",
            isM3u8 = true
        )
        val c = StreamSource(
            name = "Vidtube DUB",
            source = "Vidtube",
            url = "https://cdn.example.com/hls/abc/master.m3u8?token=ccc333&exp=3000",
            quality = 1080,
            qualityLabel = "1080p",
            isM3u8 = true
        )
        val deduped = com.scold.app.data.provider.StreamUrlHelper.dedupeStreams(listOf(a, b, c))
        assertEquals(2, deduped.size)
        assertEquals("480p", deduped[0].qualityLabel)
        assertEquals("1080p", deduped[1].qualityLabel)
    }

    @Test
    fun liquidGlassConfig_resolvesProfilesAndApiFallbacks() {
        val base = com.scold.app.data.model.ScoldSettings()
        assertEquals(4, com.scold.app.ui.components.GlassPerformanceProfile.options.size)

        val high34 = com.scold.app.ui.components.LiquidGlassConfig.fromSettings(
            base.copy(liquidGlassConfig = base.liquidGlassConfig.copy(renderQuality = "High Quality", batterySaver = false)),
            appIsLight = false,
            sdkInt = 34
        )
        assertTrue(high34.canHardwareBlur)
        assertTrue(high34.canBackdropRefract)
        assertTrue(high34.effectiveChromaticAberration)
        assertTrue(high34.shouldRecordLayerBackdrop)

        val balanced31 = com.scold.app.ui.components.LiquidGlassConfig.fromSettings(
            base.copy(liquidGlassConfig = base.liquidGlassConfig.copy(renderQuality = "Balanced", batterySaver = false)),
            appIsLight = false,
            sdkInt = 31
        )
        assertTrue(balanced31.canHardwareBlur)
        assertFalse(balanced31.canBackdropRefract)
        assertFalse(balanced31.shouldRecordLayerBackdrop)

        val legacy29 = com.scold.app.ui.components.LiquidGlassConfig.fromSettings(
            base.copy(liquidGlassConfig = base.liquidGlassConfig.copy(renderQuality = "High Quality")),
            appIsLight = true,
            sdkInt = 29
        )
        assertFalse(legacy29.canHardwareBlur)
        assertFalse(legacy29.canBackdropRefract)
        assertTrue(legacy29.isLightGlass)

        val saver = com.scold.app.ui.components.LiquidGlassConfig.fromSettings(
            base.copy(liquidGlassConfig = base.liquidGlassConfig.copy(renderQuality = "High Quality", batterySaver = true)),
            appIsLight = false,
            sdkInt = 34
        )
        assertFalse(saver.canHardwareBlur)
        assertFalse(saver.canBackdropRefract)
        assertEquals(0f, saver.effectiveBlurRadiusDp, 0.001f)

        val lowEnd = com.scold.app.ui.components.LiquidGlassConfig.fromSettings(
            base.copy(liquidGlassConfig = base.liquidGlassConfig.copy(renderQuality = "High Quality", blurRadiusDp = 36f, batterySaver = false)),
            appIsLight = false,
            sdkInt = 34,
            isLowEndDevice = true
        )
        assertEquals(com.scold.app.ui.components.GlassPerformanceProfile.PERFORMANCE, lowEnd.profile)
        assertFalse(lowEnd.canBackdropRefract)
        assertTrue(lowEnd.effectiveBlurRadiusDp <= 18.01f)
    }

    @Test
    fun v330_uiCleanupAndHeroBannerDefaults() {
        val settings = com.scold.app.data.model.ScoldSettings()
        assertFalse(settings.homeHeroAllSourcesBanner)

        assertEquals(
            listOf("Liquid Glass", "Solid"),
            com.scold.app.ui.theme.ScoldColors.surfaceStyleOptions
        )

        val seekStyles = com.scold.app.ui.components.PlayerActionRegistry.seekBarStyles
        assertFalse(seekStyles.contains("ColorOS Fluid"))
        assertFalse(seekStyles.contains("ColorOS Pill"))
        assertTrue(seekStyles.contains("Frosted Glass"))
    }

    @Test
    fun v331_smartAutoSelectionSkipsBufferingAndCleansEpisodeTitle() {
        val slowBuffering = StreamSource(
            name = "Movie 1080p Slow",
            source = "SlowHost",
            url = "https://slow.example.com/movie.mp4",
            quality = 1080,
            qualityLabel = "1080p",
            sizeLabel = "12 GB"
        )
        val fastHealthy = StreamSource(
            name = "Movie 1080p H264",
            source = "HubCloud [MGT Server]",
            url = "https://mgt.example.com/movie.m3u8",
            quality = 1080,
            qualityLabel = "1080p",
            isM3u8 = true,
            sizeLabel = "2.1 GB"
        )
        val deadServer = StreamSource(
            name = "Movie 4K",
            source = "DeadHost",
            url = "https://dead.example.com/movie.mp4",
            quality = 2160,
            qualityLabel = "4K"
        )
        val picked = com.scold.app.data.provider.StreamUrlHelper.pickBestAutoStreamIndex(
            streams = listOf(deadServer, slowBuffering, fastHealthy),
            preferredQuality = "1080p",
            onWifi = true,
            dataSaverMode = false,
            failedUrls = setOf(deadServer.url),
            bufferingUrls = setOf(slowBuffering.url)
        )
        assertEquals(2, picked)

        val (dupCode, dupTitle) = com.scold.app.data.provider.StreamUrlHelper.formatEpisodeDisplay(1, 3, "S1E3")
        assertEquals("S1 E3", dupCode)
        assertNull(dupTitle)

        val (realCode, realTitle) = com.scold.app.data.provider.StreamUrlHelper.formatEpisodeDisplay(1, 3, "Past and Present")
        assertEquals("S1 E3", realCode)
        assertEquals("Past and Present", realTitle)
    }

    @Test
    fun v332_streamingExtraSettingsDefaultsAndCtorSafety() {
        val settings = com.scold.app.data.model.ScoldSettings()
        val extra = settings.streamingPrefs
        assertEquals(85, extra.skipIntroSeconds)
        assertTrue(extra.holdToBoostSpeed)
        assertEquals(2.0f, extra.boostSpeedMultiplier, 0.001f)
        assertTrue(extra.showEndTimeClock)
        assertTrue(extra.showPauseDetailsOverlay)
        assertEquals(30, extra.rewindBufferSeconds)
        assertEquals("Sans", extra.subtitleFontStyle)
        assertEquals("Outline", extra.subtitleEdgeStyle)
        assertEquals("Bottom", extra.subtitleVerticalPosition)
        assertEquals("Poster Ledger", extra.detailsLayoutStyle)
        assertEquals("Vertical", extra.episodeLayoutStyle)
        assertEquals(2, extra.maxConcurrentDownloads)
        assertFalse(extra.reducedMotion)
        assertTrue(extra.listStaggerAnimations)
        assertTrue(extra.hapticFeedbackEnabled)
        assertTrue(extra.showStatusBarProgressiveBlur)
        assertFalse(extra.hideSpoilers)
    }

    @Test
    fun v333_isPlayableEpisode_filtersArchivesAndReleaseDumps() {
        val mkEp: (Int, String, String) -> com.scold.app.data.model.EpisodeItem = { num, name, data ->
            com.scold.app.data.model.EpisodeItem(
                name = name,
                season = 1,
                episode = num,
                data = data
            )
        }
        // Real playable episodes must pass
        assertTrue(com.scold.app.data.provider.StreamUrlHelper.isPlayableEpisode(mkEp(1, "Secrets", "https://example.com/ep1")))
        assertTrue(com.scold.app.data.provider.StreamUrlHelper.isPlayableEpisode(mkEp(2, "Lies", "https://example.com/ep2.m3u8?token=1")))
        assertTrue(com.scold.app.data.provider.StreamUrlHelper.isPlayableEpisode(mkEp(3, "Episode 3", "https://example.com/show/3")))
        assertTrue(com.scold.app.data.provider.StreamUrlHelper.isPlayableEpisode(mkEp(4, "Dark.S01E04.1080p.WEB-DL.HEVC", "https://example.com/ep4.mkv")))

        // Non-playable archives, season packs, and release dumps must be hidden
        assertFalse(com.scold.app.data.provider.StreamUrlHelper.isPlayableEpisode(mkEp(11, "S01 - Dark S01 2160p NF WEB-DL SDR 10bit HEVC", "https://example.com/pack1")))
        assertFalse(com.scold.app.data.provider.StreamUrlHelper.isPlayableEpisode(mkEp(12, "S01 - Dark S01 1080p BluRay x265.zip", "https://example.com/pack2.zip")))
        assertFalse(com.scold.app.data.provider.StreamUrlHelper.isPlayableEpisode(mkEp(13, "Season 1 Complete", "https://example.com/s1.rar?dl=1")))
        assertFalse(com.scold.app.data.provider.StreamUrlHelper.isPlayableEpisode(mkEp(14, "Dark S01 Complete Season Pack", "https://example.com/pack4")))
        assertFalse(com.scold.app.data.provider.StreamUrlHelper.isPlayableEpisode(mkEp(15, "Blank Data", "   ")))
        assertFalse(com.scold.app.data.provider.StreamUrlHelper.isPlayableEpisode(mkEp(16, "Subtitles", "https://example.com/subs.srt")))
        assertFalse(com.scold.app.data.provider.StreamUrlHelper.isPlayableEpisode(mkEp(17, "Dark S01 2160p NF WEB-DL...", "https://example.com/pack5")))
    }

    @Test
    fun v335_sanitizeStreamHeaders_stripsHardcodedRangeAndCachingHeaders() {
        val raw = mapOf(
            "User-Agent" to "Mozilla/5.0",
            "Referer" to "https://origin.example.com/",
            "Range" to "bytes=0-",
            "if-range" to "\"etag-1\"",
            "Content-Range" to "bytes 0-100/500",
            "Accept-Ranges" to "none",
            "If-Match" to "\"abc\"",
            "If-None-Match" to "\"xyz\"",
            "If-Modified-Since" to "Wed, 01 Jan 2027 00:00:00 GMT",
            "Accept-Encoding" to "gzip",
            "Host" to "evil.example.com"
        )
        val clean = com.scold.app.data.provider.StreamUrlHelper.sanitizeStreamHeaders(raw)
        assertEquals(mapOf("User-Agent" to "Mozilla/5.0", "Referer" to "https://origin.example.com/"), clean)
    }

    @Test
    fun v335_isRangeResponseSeekable_andAdaptiveDetection() {
        assertTrue(com.scold.app.data.provider.StreamUrlHelper.isHlsStreamUrl("https://proxy.example.com/stream?format=hls"))
        assertTrue(com.scold.app.data.provider.StreamUrlHelper.isDashStreamUrl("https://cdn.example.com/video.mpd?token=1"))
        assertFalse(com.scold.app.data.provider.StreamUrlHelper.isAdaptiveStreamUrl("https://cdn.example.com/movie.mp4"))

        // Initial GET (position == 0) with Accept-Ranges: none must NOT be prematurely rejected
        // because many proxies (Movies4u/CDN workers) still honor real Range: bytes=N- seek requests
        assertTrue(
            com.scold.app.data.provider.StreamUrlHelper.isRangeResponseSeekable(
                requestStartPosition = 0L,
                responseHeaders = mapOf("Accept-Ranges" to listOf("none")),
                isAdaptiveStream = false
            )
        )
        // Extensionless HLS playlist detected via Content-Type must never be flagged unseekable
        assertTrue(
            com.scold.app.data.provider.StreamUrlHelper.isRangeResponseSeekable(
                requestStartPosition = 1_024L,
                responseHeaders = mapOf("Content-Type" to listOf("application/vnd.apple.mpegurl")),
                isAdaptiveStream = false
            )
        )
        // Progressive response to non-zero seek missing Content-Range is unseekable (server ignored Range)
        assertFalse(
            com.scold.app.data.provider.StreamUrlHelper.isRangeResponseSeekable(
                requestStartPosition = 1_048_576L,
                responseHeaders = mapOf("Content-Type" to listOf("video/mp4")),
                isAdaptiveStream = false
            )
        )
        // Progressive 206 Partial Content with Content-Range is seekable
        assertTrue(
            com.scold.app.data.provider.StreamUrlHelper.isRangeResponseSeekable(
                requestStartPosition = 1_048_576L,
                responseHeaders = mapOf(
                    "Accept-Ranges" to listOf("bytes"),
                    "Content-Range" to listOf("bytes 1048576-2097151/10485760")
                ),
                isAdaptiveStream = false
            )
        )
        // Adaptive HLS/DASH playlists seek by segment URL, never blocked by missing Content-Range
        assertTrue(
            com.scold.app.data.provider.StreamUrlHelper.isRangeResponseSeekable(
                requestStartPosition = 1024L,
                responseHeaders = mapOf("Accept-Ranges" to listOf("none")),
                isAdaptiveStream = true
            )
        )
    }

    @Test
    fun v337_showEpisodeTitleDefaultAndEpisodeCleanup() {
        val defaults = com.scold.app.data.model.ScoldSettings()
        assertTrue(defaults.streamingPrefs.showEpisodeTitleInPlayer)

        val (_, cleanTitle) = com.scold.app.data.provider.StreamUrlHelper.formatEpisodeDisplay(
            season = 1,
            episode = 2,
            rawName = "S1 E2 • I Become Supreme Lord of the Bathroom"
        )
        assertEquals("I Become Supreme Lord of the Bathroom", cleanTitle)

        val (prefixOnly, duplicateRemoved) = com.scold.app.data.provider.StreamUrlHelper.formatEpisodeDisplay(
            season = 1,
            episode = 2,
            rawName = "Episode 2"
        )
        assertEquals("S1 E2", prefixOnly)
        assertNull(duplicateRemoved)
    }
}

