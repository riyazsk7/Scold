package com.scold.app.data.provider

import com.lagradost.cloudstream3.AnimeLoadResponse
import com.lagradost.cloudstream3.Episode
import com.lagradost.cloudstream3.LiveStreamLoadResponse
import com.lagradost.cloudstream3.LoadResponse
import com.lagradost.cloudstream3.MainAPI
import com.lagradost.cloudstream3.MainPageRequest
import com.lagradost.cloudstream3.MovieLoadResponse
import com.lagradost.cloudstream3.SearchResponse
import com.lagradost.cloudstream3.TvSeriesLoadResponse
import com.lagradost.cloudstream3.utils.ExtractorLink
import com.lagradost.cloudstream3.utils.getQualityFromName
import com.scold.app.data.model.EpisodeItem
import com.scold.app.data.model.HomeSection
import com.scold.app.data.model.MediaDetails
import com.scold.app.data.model.MediaItem
import com.scold.app.data.model.StreamSource
import com.scold.app.data.model.SubtitleItem
import com.scold.app.data.plugin.PluginEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Unified media facade executing CloudStream `MainAPI` calls safely in parallel
 * and mapping results into Scold UI models.
 */
class MediaRepository(private val pluginEngine: PluginEngine) {

    fun getProviderNames(): List<String> =
        pluginEngine.getActiveProviders().map { it.name }.distinct().sorted()

    suspend fun loadHomeSections(providerFilter: String? = null): List<HomeSection> =
        withContext(Dispatchers.IO) {
            val providers = pluginEngine.getActiveProviders().filter { api ->
                providerFilter == null || providerFilter == "All" ||
                    api.name.equals(providerFilter, ignoreCase = true)
            }
            if (providers.isEmpty()) return@withContext emptyList()

            coroutineScope {
                providers.map { api ->
                    async(Dispatchers.IO) {
                        fetchProviderHome(api)
                    }
                }.awaitAll().flatten()
            }
        }

    private suspend fun fetchProviderHome(api: MainAPI): List<HomeSection> {
        if (!api.hasMainPage || api.mainPage.isEmpty()) return emptyList()
        val sections = mutableListOf<HomeSection>()
        // Query up to 3 main page feeds per provider for crisp, fast startup
        api.mainPage.take(3).forEach { pageData ->
            val response = withTimeoutOrNull(18_000L) {
                runCatching {
                    val req = MainPageRequest(
                        name = pageData.name,
                        data = pageData.data,
                        horizontalImages = pageData.horizontalImages
                    )
                    api.getMainPage(1, req)
                }.getOrNull()
            } ?: return@forEach

            response.items.forEach { homeList ->
                val mapped = homeList.list.map { it.toMediaItem(api.name, homeList.isHorizontalImages) }
                if (mapped.isNotEmpty()) {
                    sections.add(
                        HomeSection(
                            title = homeList.name,
                            providerName = api.name,
                            items = mapped,
                            isHorizontal = homeList.isHorizontalImages
                        )
                    )
                }
            }
        }
        return sections
    }

    suspend fun search(query: String, providerFilter: String? = null): List<MediaItem> =
        withContext(Dispatchers.IO) {
            val trimmed = query.trim()
            if (trimmed.isEmpty()) return@withContext emptyList()

            val providers = pluginEngine.getActiveProviders().filter { api ->
                providerFilter == null || providerFilter == "All" ||
                    api.name.equals(providerFilter, ignoreCase = true)
            }
            if (providers.isEmpty()) return@withContext emptyList()

            coroutineScope {
                providers.map { api ->
                    async(Dispatchers.IO) {
                        withTimeoutOrNull(18_000L) {
                            runCatching {
                                val paged = api.search(trimmed, 1)
                                val list = paged?.items ?: api.search(trimmed).orEmpty()
                                list.map { it.toMediaItem(api.name) }
                            }.getOrDefault(emptyList())
                        }.orEmpty()
                    }
                }.awaitAll().flatten()
            }
        }

    suspend fun loadDetails(url: String, providerName: String): Result<MediaDetails> =
        withContext(Dispatchers.IO) {
            runCatching {
                val api = pluginEngine.findProvider(providerName)
                    ?: error("Provider \"$providerName\" is not currently loaded.")
                val response = api.load(url)
                    ?: error("Provider \"$providerName\" returned no details for this title.")
                response.toMediaDetails(api.name)
            }
        }

    suspend fun loadLinks(
        data: String,
        providerName: String
    ): Result<Pair<List<StreamSource>, List<SubtitleItem>>> = withContext(Dispatchers.IO) {
        runCatching {
            val api = pluginEngine.findProvider(providerName)
                ?: error("Provider \"$providerName\" is not loaded.")

            val streams = mutableListOf<StreamSource>()
            val subtitles = mutableListOf<SubtitleItem>()

            withTimeoutOrNull(30_000L) {
                api.loadLinks(
                    data = data,
                    isCasting = false,
                    subtitleCallback = { sub ->
                        synchronized(subtitles) {
                            if (sub.url.isNotBlank()) {
                                subtitles.add(
                                    SubtitleItem(
                                        lang = sub.lang.ifBlank { "Subtitle" },
                                        url = sub.url,
                                        headers = sub.headers.orEmpty()
                                    )
                                )
                            }
                        }
                    },
                    callback = { link ->
                        synchronized(streams) {
                            if (link.url.isNotBlank()) {
                                streams.add(link.toStreamSource())
                            }
                        }
                    }
                )
            }

            val dedupedStreams = streams
                .distinctBy { it.url }
                .sortedByDescending { it.quality }
            val dedupedSubs = subtitles.distinctBy { it.url }

            dedupedStreams to dedupedSubs
        }
    }

    private fun SearchResponse.toMediaItem(
        fallbackProvider: String,
        isHorizontal: Boolean = false
    ): MediaItem {
        val scoreStr = this.score?.toString()?.takeIf { it.isNotBlank() && it != "null" && it != "0.0" }
        return MediaItem(
            title = this.name,
            url = this.url,
            providerName = this.apiName.ifBlank { fallbackProvider },
            posterUrl = this.posterUrl,
            posterHeaders = this.posterHeaders.orEmpty(),
            type = this.type?.name ?: "Movie",
            rating = scoreStr,
            quality = this.quality?.name?.replace("Quality", "")?.takeIf { it.isNotBlank() },
            isHorizontal = isHorizontal
        )
    }

    private fun LoadResponse.toMediaDetails(fallbackProvider: String): MediaDetails {
        val episodes = when (this) {
            is TvSeriesLoadResponse -> this.episodes.map { it.toEpisodeItem() }
            is AnimeLoadResponse -> this.episodes.flatMap { (dubStatus, list) ->
                list.map { it.toEpisodeItem(dubStatus.name) }
            }
            else -> emptyList()
        }
        val movieData = when (this) {
            is MovieLoadResponse -> this.dataUrl
            is LiveStreamLoadResponse -> this.dataUrl
            else -> null
        }
        val ratingStr = this.score?.toString()?.takeIf { it.isNotBlank() && it != "null" && it != "0.0" }

        return MediaDetails(
            title = this.name,
            url = this.url,
            providerName = this.apiName.ifBlank { fallbackProvider },
            type = this.type.name,
            posterUrl = this.posterUrl,
            backgroundUrl = this.backgroundPosterUrl ?: this.posterUrl,
            logoUrl = this.logoUrl,
            posterHeaders = this.posterHeaders.orEmpty(),
            year = this.year,
            rating = ratingStr,
            contentRating = this.contentRating,
            durationMinutes = this.duration,
            plot = this.plot,
            tags = this.tags.orEmpty(),
            cast = this.actors.orEmpty().map { it.actor.name },
            movieDataUrl = movieData,
            episodes = episodes,
            recommendations = this.recommendations.orEmpty().map {
                it.toMediaItem(this.apiName.ifBlank { fallbackProvider })
            },
            isComingSoon = this.comingSoon
        )
    }

    private fun Episode.toEpisodeItem(dubStatus: String? = null): EpisodeItem {
        return EpisodeItem(
            name = this.name?.takeIf { it.isNotBlank() } ?: "Episode ${this.episode ?: 1}",
            data = this.data,
            season = this.season ?: 1,
            episode = this.episode ?: 1,
            posterUrl = this.posterUrl,
            description = this.description,
            rating = this.score?.toString()?.takeIf { it.isNotBlank() && it != "null" && it != "0.0" },
            dubStatus = dubStatus
        )
    }

    private fun ExtractorLink.toStreamSource(): StreamSource {
        val mergedHeaders = buildMap {
            putAll(this@toStreamSource.getAllHeaders())
            if (this@toStreamSource.referer.isNotBlank() && !containsKey("Referer")) {
                put("Referer", this@toStreamSource.referer)
            }
        }
        val q = if (this.quality > 0) this.quality else getQualityFromName(this.name)
        val qLabel = when {
            q >= 2160 -> "4K"
            q >= 1440 -> "1440p"
            q >= 1080 -> "1080p"
            q >= 720 -> "720p"
            q >= 480 -> "480p"
            q >= 360 -> "360p"
            else -> "Auto"
        }
        return StreamSource(
            name = this.name.ifBlank { this.source },
            source = this.source,
            url = this.url,
            quality = q,
            qualityLabel = qLabel,
            referer = this.referer,
            headers = mergedHeaders,
            isM3u8 = this.isM3u8 || this.url.contains(".m3u8", ignoreCase = true),
            isDash = this.isDash || this.url.contains(".mpd", ignoreCase = true)
        )
    }
}
