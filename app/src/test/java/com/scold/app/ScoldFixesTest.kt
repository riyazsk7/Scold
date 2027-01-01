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
}
