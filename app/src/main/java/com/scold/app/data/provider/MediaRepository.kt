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
import com.scold.app.data.model.CastMember
import com.scold.app.data.model.EpisodeItem
import com.scold.app.data.model.HomeLoadResult
import com.scold.app.data.model.HomeSection
import com.scold.app.data.model.MediaDetails
import com.scold.app.data.model.MediaItem
import com.scold.app.data.model.ProviderError
import com.scold.app.data.model.StreamSource
import com.scold.app.data.model.StremioAddon
import com.scold.app.data.model.SubtitleItem
import com.scold.app.data.plugin.PluginEngine
import com.scold.app.data.stremio.StremioAddonClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Unified media facade executing CloudStream `MainAPI` calls and Stremio add-on requests
 * safely in parallel and mapping results into Scold UI models with explicit diagnostics.
 */
class MediaRepository(
    private val pluginEngine: PluginEngine,
    private val stremioClient: StremioAddonClient? = null,
    private val stremioAddonsProvider: () -> List<StremioAddon> = { emptyList() }
) {

    private fun enabledStremioAddons(): List<StremioAddon> =
        stremioAddonsProvider().filter { it.enabled }

    private fun enabledStremioCatalogAddons(): List<StremioAddon> =
        enabledStremioAddons().filter { it.hasCatalogs }

    private fun findStremioAddonByName(name: String): StremioAddon? =
        enabledStremioAddons().firstOrNull { it.name.equals(name, ignoreCase = true) }

    fun getProviderNames(): List<String> =
        (pluginEngine.getActiveProviders().map { it.name } +
            enabledStremioCatalogAddons().map { it.name })
            .distinct()
            .sorted()

    suspend fun loadHomeSections(providerFilter: String? = null): HomeLoadResult =
        withContext(Dispatchers.IO) {
            val providers = pluginEngine.getActiveProviders().filter { api ->
                providerFilter == null || providerFilter == "All" ||
                    api.name.equals(providerFilter, ignoreCase = true)
            }
            val stremioAddons = if (stremioClient != null) {
                enabledStremioCatalogAddons().filter { addon ->
                    providerFilter == null || providerFilter == "All" ||
                        addon.name.equals(providerFilter, ignoreCase = true)
                }
            } else emptyList()
            if (providers.isEmpty() && stremioAddons.isEmpty()) {
                return@withContext HomeLoadResult(emptyList(), emptyList())
            }

            val (csResults, stResults) = coroutineScope {
                val csDef = providers.map { api ->
                    async(Dispatchers.IO) { fetchProviderHome(api) }
                }
                val stDef = stremioAddons.map { addon ->
                    async(Dispatchers.IO) { stremioClient!!.loadHomeSections(addon) }
                }
                csDef.awaitAll() to stDef.awaitAll()
            }

            val allSections = csResults.flatMap { it.sections } + stResults.flatMap { it.sections }
            val allErrors = csResults.mapNotNull { it.error } + stResults.mapNotNull { it.error }
            HomeLoadResult(sections = allSections, errors = allErrors)
        }

    data class CatalogPageResult(
        val items: List<MediaItem>,
        val hasNext: Boolean,
        val availableFeeds: List<String> = emptyList()
    )

    /**
     * Loads page [page] (1-indexed) across ALL extension mainPage feeds and Stremio catalogs
     * for unlimited scroll browsing in Search. Supports optional provider and feed filtering.
     */
    suspend fun loadCatalogPage(
        page: Int,
        providerFilter: String? = null,
        feedFilter: String? = null,
        categoryHint: String? = null
    ): CatalogPageResult = withContext(Dispatchers.IO) {
        val safePage = page.coerceAtLeast(1)
        val providers = pluginEngine.getActiveProviders().filter { api ->
            providerFilter.isNullOrBlank() || providerFilter == "All" ||
                api.name.equals(providerFilter, ignoreCase = true)
        }
        val stremioAddons = if (stremioClient != null) {
            enabledStremioCatalogAddons().filter { addon ->
                providerFilter.isNullOrBlank() || providerFilter == "All" ||
                    addon.name.equals(providerFilter, ignoreCase = true)
            }
        } else emptyList()
        if (providers.isEmpty() && stremioAddons.isEmpty()) {
            return@withContext CatalogPageResult(emptyList(), false, emptyList())
        }

        val allFeedNames = (providers.flatMap { api -> api.mainPage.map { it.name.trim() } } +
            stremioAddons.flatMap { addon -> addon.catalogs.filter { !it.requiresExtra }.map { it.displayName } })
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()

        val catLower = categoryHint?.trim()?.lowercase(Locale.US).orEmpty()

        val stremioJobResults = if (stremioAddons.isNotEmpty() && stremioClient != null) {
            coroutineScope {
                stremioAddons.map { addon ->
                    async(Dispatchers.IO) {
                        stremioClient.loadCatalogPage(addon, safePage, feedFilter, categoryHint)
                    }
                }.awaitAll()
            }
        } else emptyList()

        val perProviderResults = coroutineScope {
            providers.map { api ->
                async(Dispatchers.IO) {
                    val pages = api.mainPage
                    val targets = when {
                        pages.isEmpty() && api.hasMainPage -> {
                            if (feedFilter.isNullOrBlank() || feedFilter == "All" || feedFilter.equals("Featured", ignoreCase = true)) {
                                listOf(MainPageRequest(name = "Featured", data = "", horizontalImages = false))
                            } else emptyList()
                        }
                        pages.isEmpty() -> emptyList()
                        !feedFilter.isNullOrBlank() && feedFilter != "All" -> {
                            pages.filter { it.name.trim().equals(feedFilter, ignoreCase = true) }
                                .map { MainPageRequest(name = it.name, data = it.data, horizontalImages = it.horizontalImages) }
                        }
                        catLower in setOf("tv shows", "series", "tv") -> {
                            val seriesFeeds = pages.filter { p ->
                                val n = "${p.name} ${p.data}".lowercase(Locale.US)
                                n.contains("series") || n.contains("tv") || n.contains("show") ||
                                    n.contains("drama") || n.contains("season") || n.contains("web")
                            }
                            (seriesFeeds.ifEmpty { pages.take(12) })
                                .take(12)
                                .map { MainPageRequest(name = it.name, data = it.data, horizontalImages = it.horizontalImages) }
                        }
                        catLower in setOf("movies", "movie") -> {
                            val movieFeeds = pages.filter { p ->
                                val n = "${p.name} ${p.data}".lowercase(Locale.US)
                                (n.contains("movie") || n.contains("film") || n.contains("cinema")) &&
                                    !n.contains("series") && !n.contains("tv show")
                            }
                            (movieFeeds.ifEmpty { pages.take(12) })
                                .take(12)
                                .map { MainPageRequest(name = it.name, data = it.data, horizontalImages = it.horizontalImages) }
                        }
                        catLower == "anime" -> {
                            val animeFeeds = pages.filter { p ->
                                val n = "${p.name} ${p.data}".lowercase(Locale.US)
                                n.contains("anime") || n.contains("ova") || n.contains("cartoon") || n.contains("donghua")
                            }
                            (animeFeeds.ifEmpty { pages.take(12) })
                                .take(12)
                                .map { MainPageRequest(name = it.name, data = it.data, horizontalImages = it.horizontalImages) }
                        }
                        else -> {
                            // Query up to 12 feeds per provider per page for wide catalog coverage
                            pages.take(12).map { MainPageRequest(name = it.name, data = it.data, horizontalImages = it.horizontalImages) }
                        }
                    }

                    val collected = mutableListOf<MediaItem>()
                    var providerHasNext = false

                    val responses = coroutineScope {
                        targets.map { req ->
                            async(Dispatchers.IO) {
                                req.name to withTimeoutOrNull(12_000L) {
                                    try {
                                        api.getMainPage(safePage, req)
                                    } catch (ce: kotlinx.coroutines.CancellationException) {
                                        throw ce
                                    } catch (_: Throwable) {
                                        null
                                    }
                                }
                            }
                        }.awaitAll()
                    }

                    responses.forEach { (reqName, resp) ->
                        if (resp != null) {
                            if (resp.hasNext) providerHasNext = true
                            resp.items.forEach { homeList ->
                                val listLabel = homeList.name.ifBlank { reqName }
                                val mapped = homeList.list
                                    .filter { it.name.isNotBlank() && it.url.isNotBlank() }
                                    .map { it.toMediaItem(api.name, homeList.isHorizontalImages, listLabel) }
                                if (mapped.size >= 8) providerHasNext = true
                                collected.addAll(mapped)
                            }
                        }
                    }
                    collected to providerHasNext
                }
            }.awaitAll()
        }

        // Interleave results lightly by index so multiple CloudStream & Stremio providers mix nicely
        val combinedResults = perProviderResults + stremioJobResults
        val lists = combinedResults.map { it.first }
        val maxLen = lists.maxOfOrNull { it.size } ?: 0
        val mixed = buildList {
            for (i in 0 until maxLen) {
                for (l in lists) {
                    if (i < l.size) add(l[i])
                }
            }
        }.distinctBy { it.id }

        val anyNext = combinedResults.any { it.second } && mixed.isNotEmpty()
        CatalogPageResult(
            items = mixed,
            hasNext = anyNext,
            availableFeeds = allFeedNames
        )
    }

    /**
     * Paginates a specific HomeSection infinitely (pages 1..N).
     * Uses the section's exact provider + feed when available, and falls back to all active feeds
     * matching [HomeSection.curatedType] so "View more" keeps scrolling with no dead end.
     */
    suspend fun loadHomeSectionPage(
        section: HomeSection,
        page: Int,
        activeHomeProvider: String = "All"
    ): CatalogPageResult = withContext(Dispatchers.IO) {
        val safePage = page.coerceAtLeast(1)
        val curated = section.curatedType.lowercase()

        // If it's a real single-provider feed, query that exact feed first (CloudStream or Stremio)
        if (curated.isEmpty() && section.providerName.isNotBlank() && !section.providerName.equals("Curated", ignoreCase = true)) {
            val stremioAddon = if (stremioClient != null) findStremioAddonByName(section.providerName) else null
            if (stremioAddon != null && stremioClient != null) {
                val (items, hasMore) = stremioClient.loadSectionPage(stremioAddon, section, safePage)
                return@withContext CatalogPageResult(items = items, hasNext = hasMore)
            }
            val api = pluginEngine.findProvider(section.providerName)
            if (api != null) {
                val matched = api.mainPage.firstOrNull {
                    (section.feedData.isNotBlank() && it.data == section.feedData) ||
                        (section.feedName.isNotBlank() && it.name.equals(section.feedName, ignoreCase = true))
                }
                val req = if (matched != null) {
                    MainPageRequest(matched.name, matched.data, matched.horizontalImages)
                } else {
                    MainPageRequest(
                        name = section.feedName.ifBlank { section.title },
                        data = section.feedData,
                        horizontalImages = section.isHorizontal
                    )
                }
                val resp = withTimeoutOrNull(12_000L) {
                    try {
                        api.getMainPage(safePage, req)
                    } catch (ce: kotlinx.coroutines.CancellationException) {
                        throw ce
                    } catch (_: Throwable) {
                        null
                    }
                }
                if (resp != null) {
                    val items = resp.items.flatMap { hl ->
                        hl.list.filter { it.name.isNotBlank() && it.url.isNotBlank() }
                            .map { it.toMediaItem(api.name, hl.isHorizontalImages, hl.name.ifBlank { section.feedName }) }
                    }.distinctBy { it.id }
                    return@withContext CatalogPageResult(
                        items = items,
                        hasNext = items.isNotEmpty() && (resp.hasNext || items.size >= 8)
                    )
                }
            }
        }

        // Curated / multi-provider unlimited fallback across activeHomeProvider (or all providers)
        val providerScope = if (activeHomeProvider != "All") activeHomeProvider else null
        val pageRes = loadCatalogPage(page = safePage, providerFilter = providerScope, feedFilter = "All")
        val filtered = when {
            curated == "4k" -> pageRes.items.filter { item ->
                val q = "${item.quality.orEmpty()} ${item.title}".lowercase()
                q.contains("4k") || q.contains("2160") || q.contains("uhd") || q.contains("fourk")
            }
            curated == "movies" -> pageRes.items.filter {
                it.type.contains("movie", true) || it.type.contains("film", true)
            }
            curated == "series" -> pageRes.items.filter {
                it.type.contains("tv", true) || it.type.contains("series", true) || it.type.contains("drama", true)
            }
            curated == "anime" -> pageRes.items.filter {
                it.type.contains("anime", true) || it.type.contains("ova", true) || it.type.contains("cartoon", true)
            }
            curated == "live" -> pageRes.items.filter { it.type.contains("live", true) }
            curated == "top_rated" -> pageRes.items.filter { (it.rating?.toDoubleOrNull() ?: 0.0) >= 5.5 }
                .sortedByDescending { it.rating?.toDoubleOrNull() ?: 0.0 }
            curated.startsWith("tag:") -> {
                val tag = curated.removePrefix("tag:").trim()
                pageRes.items.filter { item ->
                    item.tags.any { it.equals(tag, ignoreCase = true) } ||
                        item.title.contains(tag, ignoreCase = true)
                }
            }
            else -> pageRes.items
        }
        // Keep infinite scroll flowing smoothly: if strict filter returns empty on a later page,
        // return raw next-page items instead of hitting a dead end on curated sections.
        val out = if (filtered.isNotEmpty()) filtered else pageRes.items
        CatalogPageResult(items = out, hasNext = pageRes.hasNext)
    }

    private data class ProviderHomeResult(
        val sections: List<HomeSection>,
        val error: ProviderError? = null
    )

    private suspend fun fetchProviderHome(api: MainAPI): ProviderHomeResult {
        val pages = api.mainPage
        if (pages.isEmpty()) {
            // Some extensions don't declare mainPage lists; try search-based discovery as a last resort
            if (!api.hasMainPage) {
                return ProviderHomeResult(emptyList(), ProviderError(api.name, "No home feed defined (search-only extension)"))
            }
            val fallback = withTimeoutOrNull(14_000L) {
                runCatching {
                    val req = MainPageRequest(name = "Featured", data = "", horizontalImages = false)
                    api.getMainPage(1, req)
                }.getOrNull()
            }
            val mapped = fallback?.items.orEmpty().mapNotNull { homeList ->
                val list = homeList.list.map { it.toMediaItem(api.name, homeList.isHorizontalImages) }
                if (list.isEmpty()) null
                else HomeSection(homeList.name.ifBlank { "Featured" }, api.name, list, homeList.isHorizontalImages)
            }
            return if (mapped.isNotEmpty()) {
                ProviderHomeResult(mapped)
            } else {
                ProviderHomeResult(emptyList(), ProviderError(api.name, "Empty main page response"))
            }
        }

        val sections = mutableListOf<HomeSection>()
        var lastErrorMsg: String? = null

        // Fetch up to 12 main page feeds per provider in parallel for rich multi-section Home
        val feedResults = coroutineScope {
            pages.take(12).map { pageData ->
                async(Dispatchers.IO) {
                    var errMsg: String? = null
                    val response = withTimeoutOrNull(12_000L) {
                        try {
                            val req = MainPageRequest(
                                name = pageData.name,
                                data = pageData.data,
                                horizontalImages = pageData.horizontalImages
                            )
                            api.getMainPage(1, req)
                        } catch (ce: kotlinx.coroutines.CancellationException) {
                            throw ce
                        } catch (t: Throwable) {
                            errMsg = friendlyError(t)
                            null
                        }
                    } ?: run {
                        if (errMsg == null) errMsg = "Timed out after 12s"
                        null
                    }
                    Triple(pageData, response, errMsg)
                }
            }.awaitAll()
        }

        feedResults.forEach { (pageData, response, errMsg) ->
            if (errMsg != null && lastErrorMsg == null) {
                lastErrorMsg = errMsg
            }
            response?.items?.forEach { homeList ->
                val mapped = homeList.list
                    .filter { it.name.isNotBlank() && it.url.isNotBlank() }
                    .distinctBy { it.url }
                    .map { it.toMediaItem(api.name, homeList.isHorizontalImages, homeList.name.ifBlank { pageData.name }) }
                if (mapped.isNotEmpty()) {
                    sections.add(
                        HomeSection(
                            title = homeList.name.ifBlank { pageData.name.ifBlank { "Trending" } },
                            providerName = api.name,
                            items = mapped,
                            isHorizontal = homeList.isHorizontalImages,
                            feedName = pageData.name,
                            feedData = pageData.data
                        )
                    )
                }
            }
        }

        val error = if (sections.isEmpty()) {
            ProviderError(api.name, lastErrorMsg ?: "No catalog items returned (try another repo or toggle DoH)")
        } else null

        return ProviderHomeResult(sections, error)
    }

    suspend fun search(query: String, providerFilter: String? = null): List<MediaItem> =
        withContext(Dispatchers.IO) {
            val trimmed = query.trim()
            if (trimmed.isEmpty()) return@withContext emptyList()

            val providers = pluginEngine.getActiveProviders().filter { api ->
                providerFilter == null || providerFilter == "All" ||
                    api.name.equals(providerFilter, ignoreCase = true)
            }
            val stremioAddons = if (stremioClient != null) {
                enabledStremioCatalogAddons().filter { addon ->
                    providerFilter == null || providerFilter == "All" ||
                        addon.name.equals(providerFilter, ignoreCase = true)
                }
            } else emptyList()
            if (providers.isEmpty() && stremioAddons.isEmpty()) return@withContext emptyList()

            coroutineScope {
                val csJobs = providers.map { api ->
                    async(Dispatchers.IO) {
                        withTimeoutOrNull(18_000L) {
                            runCatching {
                                val paged = api.search(trimmed, 1)
                                val list = paged?.items ?: api.search(trimmed).orEmpty()
                                list.filter { it.name.isNotBlank() && it.url.isNotBlank() }
                                    .map { it.toMediaItem(api.name) }
                            }.getOrDefault(emptyList())
                        }.orEmpty()
                    }
                }
                val stJobs = stremioAddons.map { addon ->
                    async(Dispatchers.IO) {
                        withTimeoutOrNull(14_000L) {
                            runCatching { stremioClient!!.search(addon, trimmed) }.getOrDefault(emptyList())
                        }.orEmpty()
                    }
                }
                (csJobs + stJobs).awaitAll().flatten()
            }
        }

    suspend fun loadDetails(url: String, providerName: String): Result<MediaDetails> =
        withContext(Dispatchers.IO) {
            if (StremioAddonClient.isStremioRef(url) && stremioClient != null) {
                return@withContext stremioClient.loadDetails(
                    rawUrl = url,
                    ownerAddon = findStremioAddonByName(providerName),
                    allEnabledAddons = enabledStremioAddons()
                )
            }
            runCatching {
                val api = pluginEngine.findProvider(providerName)
                    ?: error("Provider \"$providerName\" is not currently loaded.")
                val response = withTimeoutOrNull(12_000L) {
                    api.load(url)
                } ?: error("Provider \"$providerName\" timed out or returned no details.")
                response.toMediaDetails(api.name)
            }
        }

    suspend fun loadLinks(
        data: String,
        providerName: String,
        fastMode: Boolean = false,
        preferredSourceKey: String? = null,
        onStreamFound: ((StreamSource) -> Unit)? = null,
        onSubtitleFound: ((SubtitleItem) -> Unit)? = null
    ): Result<Pair<List<StreamSource>, List<SubtitleItem>>> = withContext(Dispatchers.IO) {
        if (StremioAddonClient.isStremioRef(data) && stremioClient != null) {
            val res = stremioClient.loadStreamsAndSubtitles(
                data = data,
                ownerAddon = findStremioAddonByName(providerName),
                allEnabledAddons = enabledStremioAddons(),
                onStreamFound = onStreamFound,
                onSubtitleFound = onSubtitleFound
            )
            return@withContext res.mapCatching { out ->
                if (out.streams.isEmpty() && out.torrentOnlyCount > 0) {
                    error("Found ${out.torrentOnlyCount} P2P torrent stream(s) only — add an HTTP or Debrid-backed Stremio add-on to play directly in Scold.")
                }
                if (out.streams.isEmpty()) {
                    val hasStreamAddon = enabledStremioAddons().any { it.providesStreams }
                    if (!hasStreamAddon) {
                        error("No Stremio stream add-on is installed yet. Add a stream add-on URL in Repositories → Stremio.")
                    }
                }
                out.streams to out.subtitles
            }
        }
        runCatching {
            val api = pluginEngine.findProvider(providerName)
                ?: error("Provider \"$providerName\" is not loaded.")

            val streams = mutableListOf<StreamSource>()
            val subtitles = mutableListOf<SubtitleItem>()
            val normalizedPref = preferredSourceKey?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }

            fun normalizeSubUrl(raw: String): String? {
                val t = raw.trim()
                return when {
                    t.isBlank() -> null
                    t.startsWith("http://", true) || t.startsWith("https://", true) -> t
                    t.startsWith("//") -> "https:$t"
                    else -> null
                }
            }

            fun recordSub(lang: String, rawUrl: String, headers: Map<String, String>) {
                val url = normalizeSubUrl(rawUrl) ?: return
                val item = SubtitleItem(
                    lang = lang.ifBlank { "Subtitle" },
                    url = url,
                    headers = sanitizeHeaders(headers)
                )
                val isNew = synchronized(subtitles) {
                    if (subtitles.none { it.url == url }) {
                        subtitles.add(item)
                        true
                    } else false
                }
                if (isNew) {
                    onSubtitleFound?.invoke(item)
                }
            }

            if (!fastMode) {
                val detachedScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + Dispatchers.IO)
                val doneSignal = kotlinx.coroutines.CompletableDeferred<Unit>()
                val job = detachedScope.launch {
                    try {
                        api.loadLinks(
                            data = data,
                            isCasting = false,
                            subtitleCallback = { sub ->
                                recordSub(sub.lang, sub.url, sub.headers.orEmpty())
                            },
                            callback = { link ->
                                val cleanUrl = link.url.trim()
                                if (cleanUrl.isNotBlank() && (cleanUrl.startsWith("http") || cleanUrl.startsWith("file://"))) {
                                    val mapped = link.toStreamSource()
                                    val isNew = synchronized(streams) {
                                        if (streams.none { it.url == mapped.url }) {
                                            streams.add(mapped)
                                            true
                                        } else false
                                    }
                                    if (isNew) {
                                        onStreamFound?.invoke(mapped)
                                    }
                                }
                            }
                        )
                    } catch (_: Throwable) {
                        // Individual extractor failure should not abort sibling servers
                    } finally {
                        if (!doneSignal.isCompleted) doneSignal.complete(Unit)
                    }
                }
                withTimeoutOrNull(14_000L) {
                    doneSignal.await()
                }
                if (!job.isCompleted) {
                    job.cancel()
                }
            } else {
                val firstFoundSignal = kotlinx.coroutines.CompletableDeferred<Unit>()
                val preferredFoundSignal = kotlinx.coroutines.CompletableDeferred<Unit>()
                val doneSignal = kotlinx.coroutines.CompletableDeferred<Unit>()
                val detachedScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + Dispatchers.IO)

                val job = detachedScope.launch {
                    try {
                        api.loadLinks(
                            data = data,
                            isCasting = false,
                            subtitleCallback = { sub ->
                                recordSub(sub.lang, sub.url, sub.headers.orEmpty())
                            },
                            callback = { link ->
                                val cleanUrl = link.url.trim()
                                if (cleanUrl.isNotBlank() && (cleanUrl.startsWith("http") || cleanUrl.startsWith("file://"))) {
                                    val mapped = link.toStreamSource()
                                    val isNew = synchronized(streams) {
                                        if (streams.none { it.url == mapped.url }) {
                                            streams.add(mapped)
                                            true
                                        } else false
                                    }
                                    if (isNew) {
                                        onStreamFound?.invoke(mapped)
                                    }
                                    if (!firstFoundSignal.isCompleted) {
                                        firstFoundSignal.complete(Unit)
                                    }
                                    if (normalizedPref != null && !preferredFoundSignal.isCompleted) {
                                        val score = com.scold.app.data.store.SelectedSourceTempStore.matchScore(
                                            stream = mapped,
                                            targetKey = preferredSourceKey.orEmpty()
                                        )
                                        if (score >= 640) {
                                            preferredFoundSignal.complete(Unit)
                                        }
                                    }
                                }
                            }
                        )
                    } catch (ce: kotlinx.coroutines.CancellationException) {
                        throw ce
                    } catch (_: Throwable) {
                        // Individual provider link error should not crash entire fetch
                    } finally {
                        if (!firstFoundSignal.isCompleted) firstFoundSignal.complete(Unit)
                        if (!preferredFoundSignal.isCompleted) preferredFoundSignal.complete(Unit)
                        if (!doneSignal.isCompleted) doneSignal.complete(Unit)
                    }
                }

                // Wait up to 8s for at least one stream (returns immediately on first match)
                withTimeoutOrNull(8_000L) {
                    firstFoundSignal.await()
                }
                val hasAny = synchronized(streams) { streams.isNotEmpty() }
                if (hasAny && !doneSignal.isCompleted) {
                    if (normalizedPref != null) {
                        // Short wait for previously locked source before launching best available
                        withTimeoutOrNull(2_500L) {
                            preferredFoundSignal.await()
                        }
                    } else {
                        // Brief gather window so better quality servers can arrive instantly
                        withTimeoutOrNull(700L) {
                            doneSignal.await()
                        }
                    }
                }
                if (!job.isCompleted) {
                    job.cancel()
                }
            }

            val dedupedStreams = synchronized(streams) {
                streams.distinctBy { it.url }.sortedByDescending { it.quality }
            }
            val dedupedSubs = synchronized(subtitles) {
                subtitles.distinctBy { it.url }
            }

            dedupedStreams to dedupedSubs
        }
    }

    private fun SearchResponse.toMediaItem(
        fallbackProvider: String,
        isHorizontal: Boolean = false,
        feedLabel: String = ""
    ): MediaItem {
        val rawQ = this.quality?.name?.replace("Quality", "")?.trim()
        val normalizedQ = when (rawQ?.lowercase(Locale.US)) {
            "fourk", "4k", "uhd", "2160", "2160p" -> "4K"
            "hd", "1080p", "fhd" -> "1080p"
            "blueRay", "bluray" -> "BluRay"
            null, "" -> null
            else -> rawQ
        }
        val titleTrim = this.name.trim()
        val rawType = this.type?.name ?: "Movie"
        val feedLow = feedLabel.lowercase(Locale.US)
        val titleLow = titleTrim.lowercase(Locale.US)
        val looksLikeAnimeFeed = feedLow.contains("anime") || feedLow.contains("donghua") || feedLow.contains("ova")
        val looksLikeSeriesFeed = (feedLow.contains("series") || feedLow.contains("tv show") ||
            feedLow.contains("web series") || feedLow.contains("k-drama") || feedLow.contains("kdrama") ||
            feedLow.contains("shows") || feedLow.contains("drama")) && !feedLow.contains("movie")
        val looksLikeSeriesTitle = Regex(
            """\b(s\d{1,2}\s*e\d{1,2}|season\s*\d+|complete\s+series|web\s*series|tv\s*series|all\s+episodes|ep(?:isode)?\s*\d+)\b""",
            RegexOption.IGNORE_CASE
        ).containsMatchIn(titleLow)
        val resolvedType = when {
            rawType.equals("Movie", ignoreCase = true) && looksLikeAnimeFeed -> "Anime"
            rawType.equals("Movie", ignoreCase = true) && (looksLikeSeriesFeed || looksLikeSeriesTitle) -> "TvSeries"
            else -> rawType
        }
        return MediaItem(
            title = titleTrim,
            url = this.url,
            providerName = this.apiName.ifBlank { fallbackProvider },
            posterUrl = this.posterUrl?.takeIf { it.isNotBlank() },
            posterHeaders = sanitizeHeaders(this.posterHeaders.orEmpty()),
            type = resolvedType,
            rating = formatScore(this.score),
            quality = normalizedQ,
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

        val castMembers = this.actors.orEmpty()
            .mapNotNull { data ->
                val name = data.actor.name.trim()
                if (name.isBlank()) return@mapNotNull null
                CastMember(
                    name = name,
                    role = data.role?.name?.takeIf { it.isNotBlank() },
                    imageUrl = MetadataEnricher.normalizeImageUrl(data.actor.image),
                    character = data.roleString?.trim()?.takeIf { it.isNotBlank() }
                )
            }
            .distinctBy { it.name.lowercase(Locale.US) }
        val imdbFromSync = this.syncData.entries.firstOrNull { (k, v) ->
            k.contains("imdb", ignoreCase = true) && v.trim().startsWith("tt")
        }?.value?.trim()
            ?: Regex("""\b(tt\d{6,10})\b""").find(this.url)?.groupValues?.get(1)

        return MediaDetails(
            title = this.name.trim(),
            url = this.url,
            providerName = this.apiName.ifBlank { fallbackProvider },
            type = this.type.name,
            posterUrl = MetadataEnricher.normalizeImageUrl(this.posterUrl),
            backgroundUrl = MetadataEnricher.normalizeImageUrl(this.backgroundPosterUrl)
                ?: MetadataEnricher.normalizeImageUrl(this.posterUrl),
            logoUrl = MetadataEnricher.normalizeImageUrl(this.logoUrl),
            posterHeaders = sanitizeHeaders(this.posterHeaders.orEmpty()),
            year = this.year,
            rating = formatScore(this.score),
            contentRating = this.contentRating?.takeIf { it.isNotBlank() },
            durationMinutes = this.duration?.takeIf { it > 0 },
            plot = this.plot?.trim()?.takeIf { it.isNotBlank() },
            tags = this.tags.orEmpty().map { it.trim() }.filter { it.isNotBlank() }.distinct(),
            cast = castMembers.map { it.name },
            castMembers = castMembers,
            imdbId = imdbFromSync,
            movieDataUrl = movieData,
            episodes = episodes,
            recommendations = this.recommendations.orEmpty()
                .filter { it.name.isNotBlank() && it.url.isNotBlank() }
                .map { it.toMediaItem(this.apiName.ifBlank { fallbackProvider }) },
            isComingSoon = this.comingSoon
        )
    }

    private fun Episode.toEpisodeItem(dubStatus: String? = null): EpisodeItem {
        return EpisodeItem(
            name = this.name?.takeIf { it.isNotBlank() } ?: "Episode ${this.episode ?: 1}",
            data = this.data,
            season = this.season ?: 1,
            episode = this.episode ?: 1,
            posterUrl = this.posterUrl?.takeIf { it.isNotBlank() },
            description = this.description?.trim()?.takeIf { it.isNotBlank() },
            rating = formatScore(this.score),
            dubStatus = dubStatus
        )
    }

    private fun ExtractorLink.toStreamSource(): StreamSource {
        val rawHeaders = buildMap {
            putAll(this@toStreamSource.getAllHeaders())
            if (this@toStreamSource.referer.isNotBlank() && keys.none { it.equals("Referer", ignoreCase = true) }) {
                put("Referer", this@toStreamSource.referer.trim())
            }
        }
        val mergedHeaders = sanitizeHeaders(rawHeaders)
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
        val cleanUrl = this.url.trim()
        val parsedSize = extractSizeLabel(this.name, this.source)
        return StreamSource(
            name = this.name.ifBlank { this.source },
            source = this.source,
            url = cleanUrl,
            quality = q,
            qualityLabel = qLabel,
            referer = this.referer.trim(),
            headers = mergedHeaders,
            isM3u8 = this.isM3u8 || cleanUrl.contains(".m3u8", ignoreCase = true),
            isDash = this.isDash || cleanUrl.contains(".mpd", ignoreCase = true),
            sizeLabel = parsedSize
        )
    }

    @Volatile
    private var cachedProbeClient: OkHttpClient? = null

    @Volatile
    private var lastProbeBase: OkHttpClient? = null

    private fun getProbeClient(baseClient: OkHttpClient): OkHttpClient {
        val cached = cachedProbeClient
        if (cached != null && lastProbeBase === baseClient) return cached
        val built = baseClient.newBuilder()
            .connectTimeout(2000L, TimeUnit.MILLISECONDS)
            .readTimeout(2000L, TimeUnit.MILLISECONDS)
            .followRedirects(true)
            .build()
        lastProbeBase = baseClient
        cachedProbeClient = built
        return built
    }

    suspend fun probeStreamSize(
        stream: StreamSource,
        baseClient: OkHttpClient
    ): Pair<String, Long>? = withContext(Dispatchers.IO) {
        if (!stream.sizeLabel.isNullOrBlank() || stream.isM3u8 || stream.isDash) return@withContext null
        if (!stream.url.startsWith("http", ignoreCase = true)) return@withContext null
        runCatching {
            val client = getProbeClient(baseClient)
            val reqBuilder = Request.Builder()
                .url(stream.url)
                .head()
            val cleanHeaders = sanitizeHeaders(buildMap {
                putAll(stream.headers)
                if (stream.referer.isNotBlank() && keys.none { it.equals("Referer", ignoreCase = true) }) {
                    put("Referer", stream.referer.trim())
                }
            })
            cleanHeaders.forEach { (k, v) -> reqBuilder.header(k, v) }
            client.newCall(reqBuilder.build()).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val len = resp.header("Content-Length")?.toLongOrNull() ?: 0L
                if (len > 100_000L) {
                    formatStreamSize(len) to len
                } else null
            }
        }.getOrNull()
    }

    private fun extractSizeLabel(vararg texts: String): String? {
        val pattern = Regex("""(?i)\b(\d+(?:\.\d{1,2})?)\s*(TB|GB|GiB|MB|MiB)\b""")
        for (raw in texts) {
            val m = pattern.find(raw) ?: continue
            val value = m.groupValues[1]
            val unit = when (m.groupValues[2].lowercase(Locale.US)) {
                "gib", "gb" -> "GB"
                "mib", "mb" -> "MB"
                "tb" -> "TB"
                else -> m.groupValues[2].uppercase(Locale.US)
            }
            return "$value $unit"
        }
        return null
    }

    private fun formatStreamSize(bytes: Long): String {
        if (bytes <= 0L) return ""
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0
        return when {
            gb >= 1.0 -> String.format(Locale.US, "%.2f GB", gb).replace(".00 ", " ")
            mb >= 1.0 -> String.format(Locale.US, "%.0f MB", mb)
            else -> String.format(Locale.US, "%.0f KB", kb)
        }
    }

    private fun formatScore(score: Any?): String? {
        if (score == null) return null
        val raw = score.toString().trim()
        if (raw.isEmpty() || raw == "null" || raw == "0" || raw == "0.0") return null
        val match = Regex("(\\d+(?:\\.\\d+)?)").find(raw) ?: return null
        val num = match.groupValues[1].toDoubleOrNull() ?: return null
        if (num <= 0.0) return null
        val normalized = if (num > 10.0) num / 10.0 else num
        return String.format(Locale.US, "%.1f", normalized).removeSuffix(".0")
    }

    private fun sanitizeHeaders(input: Map<String, String>): Map<String, String> {
        val blocked = setOf("host", "content-length", "connection", "transfer-encoding", "accept-encoding")
        val seen = mutableSetOf<String>()
        val out = linkedMapOf<String, String>()
        input.forEach { (k, v) ->
            val key = k.trim()
            val low = key.lowercase(Locale.US)
            val value = v.replace("\r", "").replace("\n", "").trim()
            if (key.isNotEmpty() && value.isNotEmpty() && low !in blocked && seen.add(low)) {
                out[key] = value
            }
        }
        return out
    }

    private fun friendlyError(t: Throwable): String {
        val msg = t.message?.trim().orEmpty()
        return when {
            msg.contains("403") -> "HTTP 403 (blocked / Cloudflare)"
            msg.contains("404") -> "HTTP 404 (not found)"
            msg.contains("timeout", ignoreCase = true) ||
                msg.contains("timed out", ignoreCase = true) -> "Connection timed out"
            msg.contains("Unable to resolve host", ignoreCase = true) -> "Host unreachable (try changing DNS)"
            msg.isNotBlank() -> msg.take(80)
            else -> t.javaClass.simpleName
        }
    }
}
