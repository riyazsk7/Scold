package com.scold.app.data.stremio

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.scold.app.data.model.CastMember
import com.scold.app.data.model.EpisodeItem
import com.scold.app.data.model.HomeSection
import com.scold.app.data.model.MediaDetails
import com.scold.app.data.model.MediaItem
import com.scold.app.data.model.ProviderError
import com.scold.app.data.model.StreamSource
import com.scold.app.data.model.StremioAddon
import com.scold.app.data.model.StremioCatalogDef
import com.scold.app.data.model.SubtitleItem
import com.scold.app.data.provider.MetadataEnricher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.Locale

/**
 * Lightweight native client for the Stremio Add-on Protocol (v3).
 *
 * Supports:
 * - Normalizing `stremio://`, `https://`, `http://`, bare domains, `/configure`, and `/manifest.json` URLs
 * - Fetching and parsing `manifest.json` (including string & object resource declarations, extraSupported/extraRequired)
 * - Browsing catalogs (`Home`, unlimited pagination via `skip`, and `search` catalogs)
 * - Loading item metadata (`meta` resource with automatic fallback to other enabled add-ons / Cinemeta)
 * - Resolving playable HTTP/HLS/DASH streams (`stream` resource) with custom `proxyHeaders`, quality & size labels
 * - Resolving external subtitles (`subtitles` resource, e.g. OpenSubtitles v3)
 */
class StremioAddonClient(private val clientProvider: () -> OkHttpClient) {

    data class StremioRef(val type: String, val id: String)

    data class StremioHomeResult(
        val sections: List<HomeSection>,
        val error: ProviderError? = null
    )

    data class StremioStreamResult(
        val streams: List<StreamSource>,
        val subtitles: List<SubtitleItem>,
        val torrentOnlyCount: Int = 0
    )

    suspend fun fetchManifest(rawUrl: String): Result<StremioAddon> = withContext(Dispatchers.IO) {
        runCatching {
            val manifestUrl = normalizeManifestUrl(rawUrl)
                ?: error("Enter a valid Stremio add-on URL (e.g. https://.../manifest.json or stremio://...)")
            val baseUrl = baseUrlFromManifest(manifestUrl)
            val json = fetchJson(manifestUrl, timeoutSec = 12L)?.asJsonObjectOrNull()
                ?: error("Could not reach add-on manifest at $manifestUrl")

            val id = json.str("id")?.takeIf { it.isNotBlank() }
                ?: error("Invalid Stremio manifest: missing \"id\" field")
            val name = json.str("name")?.takeIf { it.isNotBlank() } ?: id
            val version = json.str("version")?.takeIf { it.isNotBlank() } ?: "1.0.0"
            val description = json.str("description").orEmpty().trim()
            val logoUrl = normalizeAssetUrl(json.str("logo"))
            val backgroundUrl = normalizeAssetUrl(json.str("background"))

            val types = json.getAsJsonArray("types")
                ?.mapNotNull { it.asStr()?.trim()?.takeIf { s -> s.isNotEmpty() } }
                ?.distinct()
                .orEmpty()

            val rootPrefixes = json.getAsJsonArray("idPrefixes")
                ?.mapNotNull { it.asStr()?.trim()?.takeIf { s -> s.isNotEmpty() } }
                ?.distinct()
                .orEmpty()

            val collectedPrefixes = rootPrefixes.toMutableSet()
            val collectedTypes = types.toMutableSet()
            val resources = mutableListOf<String>()

            json.getAsJsonArray("resources")?.forEach { el ->
                when {
                    el.isJsonPrimitive -> {
                        el.asStr()?.trim()?.takeIf { it.isNotEmpty() }?.let { resources.add(it) }
                    }
                    el.isJsonObject -> {
                        val obj = el.asJsonObject
                        obj.str("name")?.trim()?.takeIf { it.isNotEmpty() }?.let { resources.add(it) }
                        obj.getAsJsonArray("types")?.forEach { t ->
                            t.asStr()?.trim()?.takeIf { it.isNotEmpty() }?.let { collectedTypes.add(it) }
                        }
                        obj.getAsJsonArray("idPrefixes")?.forEach { p ->
                            p.asStr()?.trim()?.takeIf { it.isNotEmpty() }?.let { collectedPrefixes.add(it) }
                        }
                    }
                }
            }

            val catalogs = mutableListOf<StremioCatalogDef>()
            json.getAsJsonArray("catalogs")?.forEach { el ->
                val obj = el.asJsonObjectOrNull() ?: return@forEach
                val cType = obj.str("type")?.trim()?.takeIf { it.isNotEmpty() } ?: return@forEach
                val cId = obj.str("id")?.trim()?.takeIf { it.isNotEmpty() } ?: return@forEach
                val cName = obj.str("name").orEmpty().trim()
                val extraSupported = mutableSetOf<String>()
                val extraRequired = mutableSetOf<String>()

                obj.getAsJsonArray("extraSupported")?.forEach { x ->
                    x.asStr()?.trim()?.takeIf { it.isNotEmpty() }?.let { extraSupported.add(it) }
                }
                obj.getAsJsonArray("extraRequired")?.forEach { x ->
                    x.asStr()?.trim()?.takeIf { it.isNotEmpty() }?.let { extraRequired.add(it) }
                }
                obj.getAsJsonArray("extra")?.forEach { x ->
                    val xObj = x.asJsonObjectOrNull() ?: return@forEach
                    val xName = xObj.str("name")?.trim()?.takeIf { it.isNotEmpty() } ?: return@forEach
                    extraSupported.add(xName)
                    if (xObj.get("isRequired")?.takeIf { it.isJsonPrimitive }?.asBoolean == true) {
                        extraRequired.add(xName)
                    }
                }

                catalogs.add(
                    StremioCatalogDef(
                        type = cType,
                        id = cId,
                        name = cName,
                        extraSupported = extraSupported.toList(),
                        extraRequired = extraRequired.toList()
                    )
                )
            }

            val behaviorHints = json.getAsJsonObject("behaviorHints")
            val configurable = behaviorHints?.get("configurable")
                ?.takeIf { it.isJsonPrimitive }?.asBoolean == true
            val configureUrl = if (configurable) "$baseUrl/configure" else null

            StremioAddon(
                id = id,
                name = name,
                version = version,
                description = description,
                logoUrl = logoUrl,
                backgroundUrl = backgroundUrl,
                manifestUrl = manifestUrl,
                baseUrl = baseUrl,
                types = collectedTypes.toList(),
                resources = resources.distinct(),
                idPrefixes = collectedPrefixes.toList(),
                catalogs = catalogs,
                enabled = true,
                configurable = configurable,
                configureUrl = configureUrl,
                lastError = null
            )
        }
    }

    suspend fun loadHomeSections(addon: StremioAddon): StremioHomeResult = withContext(Dispatchers.IO) {
        val browsable = addon.catalogs.filter { !it.requiresExtra }.take(8)
        if (browsable.isEmpty()) {
            return@withContext StremioHomeResult(emptyList(), null)
        }
        var lastError: String? = null
        val results = coroutineScope {
            browsable.map { catalog ->
                async(Dispatchers.IO) {
                    val items = fetchCatalogItems(addon, catalog, page = 1)
                    catalog to items
                }
            }.awaitAll()
        }
        val sections = results.mapNotNull { (catalog, items) ->
            if (items.isEmpty()) {
                if (lastError == null) lastError = "No items returned by ${catalog.displayName}"
                null
            } else {
                HomeSection(
                    title = catalog.displayName,
                    providerName = addon.name,
                    items = items,
                    isHorizontal = false,
                    feedName = catalog.displayName,
                    feedData = "${catalog.type}|${catalog.id}"
                )
            }
        }
        val error = if (sections.isEmpty()) {
            ProviderError(addon.name, lastError ?: "Empty Stremio catalog response")
        } else null
        StremioHomeResult(sections, error)
    }

    suspend fun loadCatalogPage(
        addon: StremioAddon,
        page: Int,
        feedFilter: String? = null,
        categoryHint: String? = null
    ): Pair<List<MediaItem>, Boolean> = withContext(Dispatchers.IO) {
        val safePage = page.coerceAtLeast(1)
        val catLow = categoryHint?.trim()?.lowercase(Locale.US).orEmpty()
        val browsable = addon.catalogs.filter { !it.requiresExtra }
        if (browsable.isEmpty()) return@withContext emptyList<MediaItem>() to false

        val targets = when {
            !feedFilter.isNullOrBlank() && feedFilter != "All" -> {
                browsable.filter { it.displayName.equals(feedFilter, ignoreCase = true) }
            }
            catLow in setOf("movies", "movie") -> {
                browsable.filter { it.type.equals("movie", ignoreCase = true) }.ifEmpty { browsable.take(4) }
            }
            catLow in setOf("tv shows", "series", "tv") -> {
                browsable.filter {
                    it.type.equals("series", ignoreCase = true) || it.type.equals("tv", ignoreCase = true)
                }.ifEmpty { browsable.take(4) }
            }
            catLow == "anime" -> {
                browsable.filter {
                    it.type.contains("anime", true) || it.name.contains("anime", true) || it.id.contains("anime", true)
                }.ifEmpty { browsable.take(4) }
            }
            else -> browsable.take(6)
        }
        if (targets.isEmpty()) return@withContext emptyList<MediaItem>() to false

        val effectiveTargets = if (safePage > 1) targets.filter { it.supportsSkip || it.extraSupported.isEmpty() } else targets
        if (effectiveTargets.isEmpty()) return@withContext emptyList<MediaItem>() to false

        val lists = coroutineScope {
            effectiveTargets.map { cat ->
                async(Dispatchers.IO) {
                    cat to fetchCatalogItems(addon, cat, safePage)
                }
            }.awaitAll()
        }
        val items = lists.flatMap { it.second }.distinctBy { it.id }
        val hasMore = lists.any { (cat, list) ->
            list.size >= 10 && (cat.supportsSkip || cat.extraSupported.isEmpty())
        }
        items to hasMore
    }

    suspend fun loadSectionPage(
        addon: StremioAddon,
        section: HomeSection,
        page: Int
    ): Pair<List<MediaItem>, Boolean> = withContext(Dispatchers.IO) {
        val parts = section.feedData.split("|", limit = 2)
        val matched = if (parts.size == 2) {
            addon.catalogs.firstOrNull { it.type == parts[0] && it.id == parts[1] }
        } else {
            addon.catalogs.firstOrNull { it.displayName.equals(section.feedName, ignoreCase = true) }
        } ?: return@withContext emptyList<MediaItem>() to false
        if (page > 1 && !matched.supportsSkip && matched.extraSupported.isNotEmpty()) {
            return@withContext emptyList<MediaItem>() to false
        }
        val items = fetchCatalogItems(addon, matched, page)
        items to (items.size >= 10)
    }

    suspend fun search(addon: StremioAddon, query: String): List<MediaItem> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()
        val searchable = addon.catalogs.filter { it.supportsSearch }.take(6)
        if (searchable.isEmpty()) return@withContext emptyList()
        val encoded = encodePathSegment(trimmed)

        coroutineScope {
            searchable.map { cat ->
                async(Dispatchers.IO) {
                    val url = "${addon.baseUrl}/catalog/${encodePathSegment(cat.type)}/${encodePathSegment(cat.id)}/search=$encoded.json"
                    val metas = withTimeoutOrNull(12_000L) {
                        fetchJson(url, timeoutSec = 10L)?.asJsonObjectOrNull()?.getAsJsonArray("metas")
                    } ?: return@async emptyList()
                    metas.mapNotNull { el ->
                        el.asJsonObjectOrNull()?.toMediaItem(addon.name, cat.type)
                    }
                }
            }.awaitAll().flatten().distinctBy { it.id }
        }
    }

    suspend fun loadDetails(
        rawUrl: String,
        ownerAddon: StremioAddon?,
        allEnabledAddons: List<StremioAddon>
    ): Result<MediaDetails> = withContext(Dispatchers.IO) {
        runCatching {
            val ref = parseRef(rawUrl) ?: error("Invalid Stremio media URL: $rawUrl")
            val candidates = buildList {
                if (ownerAddon != null && ownerAddon.providesMeta && supportsRef(ownerAddon, ref.type, ref.id)) {
                    add(ownerAddon)
                }
                allEnabledAddons.forEach { a ->
                    if (a.enabled && a.providesMeta && supportsRef(a, ref.type, ref.id) && none { it.manifestUrl == a.manifestUrl }) {
                        add(a)
                    }
                }
            }

            var metaObj: JsonObject? = null
            var resolvedProviderName = ownerAddon?.name ?: "Stremio"
            for (addon in candidates) {
                val url = "${addon.baseUrl}/meta/${encodePathSegment(ref.type)}/${encodePathSegment(ref.id)}.json"
                val obj = withTimeoutOrNull(10_000L) {
                    fetchJson(url, timeoutSec = 9L)?.asJsonObjectOrNull()?.getAsJsonObject("meta")
                }
                if (obj != null) {
                    metaObj = obj
                    resolvedProviderName = ownerAddon?.name ?: addon.name
                    break
                }
            }

            // Fallback to official Cinemeta for rich metadata/episodes if the source add-on lacks `meta`
            if (metaObj == null && ref.id.startsWith("tt")) {
                val cmKind = if (ref.type.equals("series", true) || ref.type.equals("tv", true)) "series" else "movie"
                val url = "https://v3-cinemeta.strem.io/meta/$cmKind/${encodePathSegment(ref.id)}.json"
                metaObj = withTimeoutOrNull(10_000L) {
                    fetchJson(url, timeoutSec = 9L)?.asJsonObjectOrNull()?.getAsJsonObject("meta")
                }
            }

            val meta = metaObj ?: error("No metadata returned for \"${ref.id}\"")
            meta.toMediaDetails(
                originalUrl = rawUrl,
                ref = ref,
                providerName = resolvedProviderName
            )
        }
    }

    /**
     * Queries all enabled Stremio add-ons providing `stream` (and `subtitles`) for [data].
     * Emits each playable HTTP/HLS/DASH stream and subtitle live as soon as an add-on responds.
     */
    suspend fun loadStreamsAndSubtitles(
        data: String,
        ownerAddon: StremioAddon?,
        allEnabledAddons: List<StremioAddon>,
        onStreamFound: ((StreamSource) -> Unit)? = null,
        onSubtitleFound: ((SubtitleItem) -> Unit)? = null
    ): Result<StremioStreamResult> = withContext(Dispatchers.IO) {
        runCatching {
            val ref = parseRef(data) ?: error("Invalid Stremio stream reference: $data")
            val streamAddons = buildList {
                if (ownerAddon != null && ownerAddon.enabled && ownerAddon.providesStreams && supportsRef(ownerAddon, ref.type, ref.id)) {
                    add(ownerAddon)
                }
                allEnabledAddons.forEach { a ->
                    if (a.enabled && a.providesStreams && supportsRef(a, ref.type, ref.id) && none { it.manifestUrl == a.manifestUrl }) {
                        add(a)
                    }
                }
            }
            val subAddons = allEnabledAddons.filter { a ->
                a.enabled && a.providesSubtitles && supportsRef(a, ref.type, ref.id)
            }

            val collectedStreams = mutableListOf<StreamSource>()
            val collectedSubs = mutableListOf<SubtitleItem>()
            var torrentOnlyCount = 0

            coroutineScope {
                val streamJobs = streamAddons.map { addon ->
                    async(Dispatchers.IO) {
                        val url = "${addon.baseUrl}/stream/${encodePathSegment(ref.type)}/${encodePathSegment(ref.id)}.json"
                        val arr = withTimeoutOrNull(14_000L) {
                            fetchJson(url, timeoutSec = 12L)?.asJsonObjectOrNull()?.getAsJsonArray("streams")
                        } ?: return@async emptyList<StreamSource>() to 0
                        val mapped = mutableListOf<StreamSource>()
                        var p2pSkipped = 0
                        for (el in arr) {
                            val obj = el.asJsonObjectOrNull() ?: continue
                            val streamUrl = obj.str("url")?.trim()
                            if (!streamUrl.isNullOrBlank() &&
                                (streamUrl.startsWith("http://", true) || streamUrl.startsWith("https://", true))
                            ) {
                                val src = obj.toStreamSource(addon.name, streamUrl)
                                val isNew = synchronized(collectedStreams) {
                                    if (collectedStreams.none { it.url == src.url }) {
                                        collectedStreams.add(src)
                                        true
                                    } else false
                                }
                                if (isNew) {
                                    mapped.add(src)
                                    onStreamFound?.invoke(src)
                                }
                            } else if (!obj.str("infoHash").isNullOrBlank()) {
                                p2pSkipped++
                            }
                        }
                        mapped to p2pSkipped
                    }
                }
                val subJobs = subAddons.map { addon ->
                    async(Dispatchers.IO) {
                        val url = "${addon.baseUrl}/subtitles/${encodePathSegment(ref.type)}/${encodePathSegment(ref.id)}.json"
                        val arr = withTimeoutOrNull(10_000L) {
                            fetchJson(url, timeoutSec = 8L)?.asJsonObjectOrNull()?.getAsJsonArray("subtitles")
                        } ?: return@async
                        for (el in arr) {
                            val obj = el.asJsonObjectOrNull() ?: continue
                            val subUrl = obj.str("url")?.trim() ?: continue
                            if (!subUrl.startsWith("http://", true) && !subUrl.startsWith("https://", true)) continue
                            val lang = obj.str("lang")?.trim().orEmpty().ifBlank { "Subtitle" }
                            val item = SubtitleItem(lang = lang, url = subUrl)
                            val isNew = synchronized(collectedSubs) {
                                if (collectedSubs.none { it.url == subUrl }) {
                                    collectedSubs.add(item)
                                    true
                                } else false
                            }
                            if (isNew) onSubtitleFound?.invoke(item)
                        }
                    }
                }

                streamJobs.awaitAll().forEach { (_, p2p) -> torrentOnlyCount += p2p }
                subJobs.awaitAll()
            }

            StremioStreamResult(
                streams = synchronized(collectedStreams) { collectedStreams.distinctBy { it.url }.sortedByDescending { it.quality } },
                subtitles = synchronized(collectedSubs) { collectedSubs.distinctBy { it.url } },
                torrentOnlyCount = torrentOnlyCount
            )
        }
    }

    /**
     * Fetches extra subtitles from enabled Stremio subtitle add-ons (e.g. OpenSubtitles v3)
     * for any title that has an IMDb ID.
     */
    suspend fun fetchSubtitlesForImdb(
        addons: List<StremioAddon>,
        type: String,
        imdbId: String,
        season: Int? = null,
        episode: Int? = null
    ): List<SubtitleItem> = withContext(Dispatchers.IO) {
        val cleanId = imdbId.trim()
        if (!cleanId.startsWith("tt")) return@withContext emptyList()
        val stremioType = if (type.contains("series", true) || type.contains("tv", true) || season != null) "series" else "movie"
        val videoId = if (season != null && episode != null) "$cleanId:$season:$episode" else cleanId
        val subAddons = addons.filter { it.enabled && it.providesSubtitles && supportsRef(it, stremioType, videoId) }
        if (subAddons.isEmpty()) return@withContext emptyList()
        coroutineScope {
            subAddons.map { addon ->
                async(Dispatchers.IO) {
                    val url = "${addon.baseUrl}/subtitles/$stremioType/${encodePathSegment(videoId)}.json"
                    val arr = withTimeoutOrNull(8_000L) {
                        fetchJson(url, timeoutSec = 7L)?.asJsonObjectOrNull()?.getAsJsonArray("subtitles")
                    } ?: return@async emptyList()
                    arr.mapNotNull { el ->
                        val obj = el.asJsonObjectOrNull() ?: return@mapNotNull null
                        val subUrl = obj.str("url")?.trim()?.takeIf {
                            it.startsWith("http://", true) || it.startsWith("https://", true)
                        } ?: return@mapNotNull null
                        SubtitleItem(lang = obj.str("lang")?.ifBlank { "Subtitle" } ?: "Subtitle", url = subUrl)
                    }
                }
            }.awaitAll().flatten().distinctBy { it.url }
        }
    }

    private suspend fun fetchCatalogItems(
        addon: StremioAddon,
        catalog: StremioCatalogDef,
        page: Int
    ): List<MediaItem> {
        val skip = ((page - 1).coerceAtLeast(0)) * 20
        val path = if (page > 1 && skip > 0) {
            "${addon.baseUrl}/catalog/${encodePathSegment(catalog.type)}/${encodePathSegment(catalog.id)}/skip=$skip.json"
        } else {
            "${addon.baseUrl}/catalog/${encodePathSegment(catalog.type)}/${encodePathSegment(catalog.id)}.json"
        }
        val metas = withTimeoutOrNull(12_000L) {
            fetchJson(path, timeoutSec = 10L)?.asJsonObjectOrNull()?.getAsJsonArray("metas")
        } ?: return emptyList()
        return metas.mapNotNull { el ->
            el.asJsonObjectOrNull()?.toMediaItem(addon.name, catalog.type)
        }.distinctBy { it.id }
    }

    private fun supportsRef(addon: StremioAddon, type: String, id: String): Boolean {
        val typeOk = addon.types.isEmpty() || addon.types.any { it.equals(type, ignoreCase = true) }
        if (!typeOk) return false
        val prefixOk = addon.idPrefixes.isEmpty() || addon.idPrefixes.any { id.startsWith(it, ignoreCase = true) }
        return prefixOk
    }

    private fun JsonObject.toMediaItem(providerName: String, fallbackType: String): MediaItem? {
        val title = str("name")?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val id = str("id")?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val rawType = str("type")?.trim().orEmpty().ifBlank { fallbackType }
        val normalizedType = mapStremioType(rawType)
        val poster = normalizeAssetUrl(str("poster"))
            ?: if (id.startsWith("tt")) "https://images.metahub.space/poster/medium/$id/img" else null
        val bg = normalizeAssetUrl(str("background"))
            ?: if (id.startsWith("tt")) "https://images.metahub.space/background/medium/$id/img" else null
        val year = str("releaseInfo")?.let { Regex("""(19|20)\d{2}""").find(it)?.value?.toIntOrNull() }
            ?: str("year")?.toIntOrNull()
        val rating = str("imdbRating")?.takeIf { it.isNotBlank() && it != "0" && it != "0.0" }
        val genres = getAsJsonArray("genres")
            ?.mapNotNull { it.asStr()?.trim()?.takeIf { g -> g.isNotEmpty() } }
            ?.distinct()
            .orEmpty()
        return MediaItem(
            title = title,
            url = buildRef(rawType, id),
            providerName = providerName,
            posterUrl = poster,
            backgroundUrl = bg,
            type = normalizedType,
            year = year,
            rating = rating,
            plot = str("description")?.trim()?.takeIf { it.isNotEmpty() },
            tags = genres
        )
    }

    private fun JsonObject.toMediaDetails(
        originalUrl: String,
        ref: StremioRef,
        providerName: String
    ): MediaDetails {
        val title = str("name")?.trim()?.ifBlank { ref.id } ?: ref.id
        val rawType = str("type")?.trim().orEmpty().ifBlank { ref.type }
        val normalizedType = mapStremioType(rawType)
        val imdbId = str("imdb_id")?.takeIf { it.startsWith("tt") }
            ?: ref.id.takeIf { it.startsWith("tt") }
        val poster = normalizeAssetUrl(str("poster"))
            ?: imdbId?.let { "https://images.metahub.space/poster/medium/$it/img" }
        val bg = normalizeAssetUrl(str("background"))
            ?: imdbId?.let { "https://images.metahub.space/background/medium/$it/img" }
            ?: poster
        val logo = normalizeAssetUrl(str("logo"))
            ?: imdbId?.let { "https://images.metahub.space/logo/medium/$it/img" }
        val year = str("releaseInfo")?.let { Regex("""(19|20)\d{2}""").find(it)?.value?.toIntOrNull() }
            ?: str("year")?.toIntOrNull()
        val rating = str("imdbRating")?.takeIf { it.isNotBlank() && it != "0" && it != "0.0" }
        val durationMin = str("runtime")?.let { Regex("""\d+""").find(it)?.value?.toIntOrNull() }
        val genres = getAsJsonArray("genres")
            ?.mapNotNull { it.asStr()?.trim()?.takeIf { g -> g.isNotEmpty() } }
            ?: getAsJsonArray("genre")?.mapNotNull { it.asStr()?.trim()?.takeIf { g -> g.isNotEmpty() } }
            ?: emptyList()
        val castNames = getAsJsonArray("cast")
            ?.mapNotNull { it.asStr()?.trim()?.takeIf { c -> c.isNotEmpty() } }
            ?.distinct()
            .orEmpty()
        val castMembers = castNames.map { CastMember(name = it, role = "Cast") }

        val videos = getAsJsonArray("videos")
            ?.mapNotNull { el ->
                val vObj = el.asJsonObjectOrNull() ?: return@mapNotNull null
                val vId = vObj.str("id")?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
                val season = vObj.get("season")?.takeIf { it.isJsonPrimitive }?.let { runCatching { it.asInt }.getOrNull() } ?: 1
                val ep = vObj.get("episode")?.takeIf { it.isJsonPrimitive }?.let { runCatching { it.asInt }.getOrNull() }
                    ?: vObj.get("number")?.takeIf { it.isJsonPrimitive }?.let { runCatching { it.asInt }.getOrNull() }
                    ?: 1
                val epName = vObj.str("name")?.trim()?.takeIf { it.isNotEmpty() }
                    ?: vObj.str("title")?.trim()?.takeIf { it.isNotEmpty() }
                    ?: "Episode $ep"
                EpisodeItem(
                    name = epName,
                    data = buildRef(rawType, vId),
                    season = season,
                    episode = ep,
                    posterUrl = normalizeAssetUrl(vObj.str("thumbnail")),
                    description = vObj.str("overview")?.trim()?.takeIf { it.isNotEmpty() }
                        ?: vObj.str("description")?.trim()?.takeIf { it.isNotEmpty() }
                )
            }
            ?.sortedWith(compareBy({ it.season }, { it.episode }))
            .orEmpty()

        val isSeries = videos.isNotEmpty() || rawType.equals("series", true) || rawType.equals("tv", true)
        return MediaDetails(
            title = title,
            url = originalUrl,
            providerName = providerName,
            type = normalizedType,
            posterUrl = poster,
            backgroundUrl = bg,
            logoUrl = logo,
            year = year,
            rating = rating,
            durationMinutes = durationMin,
            plot = str("description")?.trim()?.takeIf { it.isNotEmpty() },
            tags = genres.distinct(),
            cast = castNames,
            castMembers = castMembers,
            imdbId = imdbId,
            movieDataUrl = if (!isSeries) buildRef(rawType, ref.id) else null,
            episodes = videos
        )
    }

    private fun JsonObject.toStreamSource(addonName: String, streamUrl: String): StreamSource {
        val rawName = str("name").orEmpty().trim()
        val rawTitle = str("title").orEmpty().trim().ifBlank { str("description").orEmpty().trim() }
        val combined = "$rawName $rawTitle".replace("\n", " ").trim()
        val quality = parseQuality(combined)
        val qualityLabel = when {
            quality >= 2160 -> "4K"
            quality >= 1440 -> "1440p"
            quality >= 1080 -> "1080p"
            quality >= 720 -> "720p"
            quality >= 480 -> "480p"
            quality >= 360 -> "360p"
            else -> "Auto"
        }
        val behaviorHints = getAsJsonObject("behaviorHints")
        val proxyHeadersObj = behaviorHints?.getAsJsonObject("proxyHeaders")?.getAsJsonObject("request")
        val headers = linkedMapOf<String, String>()
        proxyHeadersObj?.entrySet()?.forEach { (k, v) ->
            val cleanVal = v.asStr()?.replace("\r", "")?.replace("\n", "")?.trim()
            if (k.isNotBlank() && !cleanVal.isNullOrBlank()) {
                headers[k.trim()] = cleanVal
            }
        }
        val videoSize = behaviorHints?.get("videoSize")
            ?.takeIf { it.isJsonPrimitive }
            ?.let { runCatching { it.asLong }.getOrNull() }
            ?: 0L
        val parsedSize = if (videoSize > 100_000L) {
            formatSize(videoSize)
        } else {
            extractSizeLabel(combined)
        }
        val displayTitle = rawTitle.lineSequence().firstOrNull()?.trim()?.takeIf { it.isNotBlank() }
            ?: rawName.replace("\n", " ").trim()
            ?: addonName
        val sourceLabel = if (rawName.isNotBlank()) {
            "$addonName · ${rawName.replace("\n", " ").trim().take(28)}"
        } else addonName
        return StreamSource(
            name = displayTitle.take(110),
            source = sourceLabel,
            url = streamUrl,
            quality = quality,
            qualityLabel = qualityLabel,
            headers = headers,
            referer = headers.entries.firstOrNull { it.key.equals("Referer", true) }?.value.orEmpty(),
            isM3u8 = streamUrl.contains(".m3u8", ignoreCase = true),
            isDash = streamUrl.contains(".mpd", ignoreCase = true),
            sizeLabel = parsedSize,
            sizeBytes = videoSize
        )
    }

    private fun fetchJson(url: String, timeoutSec: Long = 10L): JsonElement? {
        val client = clientProvider().newBuilder()
            .connectTimeout(timeoutSec, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(timeoutSec, java.util.concurrent.TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
        val req = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .build()
        return runCatching {
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val body = resp.body.string()
                if (body.isBlank()) return@use null
                JsonParser.parseString(body)
            }
        }.getOrNull()
    }

    private fun parseQuality(text: String): Int {
        val low = text.lowercase(Locale.US)
        return when {
            Regex("""\b(2160p?|4k|uhd)\b""").containsMatchIn(low) -> 2160
            Regex("""\b(1440p?|2k|qhd)\b""").containsMatchIn(low) -> 1440
            Regex("""\b(1080p?|fhd|full\s*hd)\b""").containsMatchIn(low) -> 1080
            Regex("""\b(720p?|hd)\b""").containsMatchIn(low) -> 720
            Regex("""\b(480p?|sd)\b""").containsMatchIn(low) -> 480
            Regex("""\b(360p?)\b""").containsMatchIn(low) -> 360
            else -> 0
        }
    }

    private fun extractSizeLabel(text: String): String? {
        val m = Regex("""(?i)\b(\d+(?:\.\d{1,2})?)\s*(TB|GB|GiB|MB|MiB)\b""").find(text) ?: return null
        val value = m.groupValues[1]
        val unit = when (m.groupValues[2].lowercase(Locale.US)) {
            "gib", "gb" -> "GB"
            "mib", "mb" -> "MB"
            "tb" -> "TB"
            else -> m.groupValues[2].uppercase(Locale.US)
        }
        return "$value $unit"
    }

    private fun formatSize(bytes: Long): String {
        val mb = bytes / (1024.0 * 1024.0)
        val gb = mb / 1024.0
        return if (gb >= 1.0) String.format(Locale.US, "%.2f GB", gb).replace(".00 ", " ")
        else String.format(Locale.US, "%.0f MB", mb)
    }

    private fun normalizeAssetUrl(raw: String?): String? {
        val cleaned = raw?.trim().orEmpty()
        if (cleaned.isEmpty()) return null
        val upgraded = if (cleaned.startsWith("http://", true) && cleaned.contains("strem.io", true)) {
            "https://" + cleaned.removePrefix("http://")
        } else cleaned
        return MetadataEnricher.normalizeImageUrl(upgraded) ?: upgraded.takeIf {
            it.startsWith("http://", true) || it.startsWith("https://", true)
        }
    }

    private fun mapStremioType(raw: String): String = when (raw.lowercase(Locale.US)) {
        "series", "tv", "show" -> "TvSeries"
        "anime" -> "Anime"
        "channel" -> "Live"
        else -> "Movie"
    }

    private fun encodePathSegment(raw: String): String =
        URLEncoder.encode(raw, "UTF-8").replace("+", "%20")

    private fun JsonObject.str(key: String): String? {
        val el = get(key) ?: return null
        return el.asStr()
    }

    private fun JsonElement.asStr(): String? =
        if (isJsonPrimitive && asJsonPrimitive.isString) asString
        else if (isJsonPrimitive && !isJsonNull) runCatching { asString }.getOrNull()
        else null

    private fun JsonElement.asJsonObjectOrNull(): JsonObject? =
        if (isJsonObject) asJsonObject else null

    companion object {
        const val SCHEME = "stremio://"

        val PRESET_ADDONS = listOf(
            PresetAddon(
                name = "Cinemeta",
                description = "Official Stremio movie & series catalogs and metadata",
                manifestUrl = "https://v3-cinemeta.strem.io/manifest.json",
                badge = "Official Catalogs"
            ),
            PresetAddon(
                name = "OpenSubtitles v3",
                description = "Official multi-language subtitle add-on for movies & series",
                manifestUrl = "https://opensubtitles-v3.strem.io/manifest.json",
                badge = "Subtitles"
            )
        )

        data class PresetAddon(
            val name: String,
            val description: String,
            val manifestUrl: String,
            val badge: String
        )

        fun isStremioRef(url: String?): Boolean =
            url?.startsWith(SCHEME, ignoreCase = true) == true

        fun buildRef(type: String, id: String): String = "$SCHEME$type/$id"

        fun parseRef(raw: String): StremioRef? {
            if (!isStremioRef(raw)) return null
            val body = raw.substring(SCHEME.length)
            val slash = body.indexOf('/')
            if (slash <= 0 || slash >= body.lastIndex) return null
            val type = body.substring(0, slash).trim()
            val id = body.substring(slash + 1).trim()
            return if (type.isNotEmpty() && id.isNotEmpty()) StremioRef(type, id) else null
        }

        /**
         * Normalizes any user-pasted Stremio install link into an HTTPS `/manifest.json` URL.
         */
        fun normalizeManifestUrl(raw: String): String? {
            var s = raw.trim()
            if (s.isEmpty()) return null
            if (s.startsWith("stremio://", ignoreCase = true)) {
                val rest = s.substring("stremio://".length).trimStart('/')
                s = if (rest.startsWith("localhost", true) || rest.startsWith("127.") || rest.startsWith("192.168.")) {
                    "http://$rest"
                } else {
                    "https://$rest"
                }
            } else if (!s.startsWith("http://", true) && !s.startsWith("https://", true)) {
                s = "https://$s"
            }

            // Preserve query string while normalizing path
            val qIdx = s.indexOf('?')
            var base = if (qIdx >= 0) s.substring(0, qIdx) else s
            val query = if (qIdx >= 0) s.substring(qIdx) else ""
            base = base.trimEnd('/')
            if (base.endsWith("/configure", ignoreCase = true)) {
                base = base.dropLast("/configure".length)
            }
            if (!base.endsWith("/manifest.json", ignoreCase = true)) {
                base = "$base/manifest.json"
            }
            return "$base$query"
        }

        fun baseUrlFromManifest(manifestUrl: String): String {
            val qIdx = manifestUrl.indexOf('?')
            val pathPart = if (qIdx >= 0) manifestUrl.substring(0, qIdx) else manifestUrl
            return pathPart.replace(Regex("""/manifest\.json$""", RegexOption.IGNORE_CASE), "").trimEnd('/')
        }
    }
}
