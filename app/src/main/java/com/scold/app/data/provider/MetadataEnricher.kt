package com.scold.app.data.provider

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.scold.app.data.model.CastCredit
import com.scold.app.data.model.CastMember
import com.scold.app.data.model.CastProfileState
import com.scold.app.data.model.MediaDetails
import com.scold.app.data.model.MediaItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Lightweight, zero-API-key metadata enricher using public unauthenticated sources
 * (Cinemeta, MetaHub transparent PNG logos, TVmaze, Wikipedia REST, Wikidata SPARQL).
 *
 * Strictly preserves every extension URL, stream source, and episode list.
 * Only fills missing visual assets (transparent title PNG, cast portraits/roles,
 * backdrop/runtime/contentRating) and powers the real-data Cast Profile filmography.
 */
class MetadataEnricher(private val clientProvider: () -> OkHttpClient) {

    private data class EnrichedMeta(
        val imdbId: String? = null,
        val logoUrl: String? = null,
        val backgroundUrl: String? = null,
        val plot: String? = null,
        val durationMinutes: Int? = null,
        val contentRating: String? = null,
        val rating: String? = null,
        val year: Int? = null,
        val tags: List<String> = emptyList(),
        val castMembers: List<CastMember> = emptyList()
    )

    private val metaCache = ConcurrentHashMap<String, EnrichedMeta>()
    private val logoCache = ConcurrentHashMap<String, String>()
    private val profileCache = ConcurrentHashMap<String, CastProfileState>()

    private val userAgent = "Scold/3.2 (Android; https://github.com/riyazsk7/Scold)"

    private fun client(timeoutSec: Long = 6L): OkHttpClient =
        clientProvider().newBuilder()
            .connectTimeout(timeoutSec, TimeUnit.SECONDS)
            .readTimeout(timeoutSec, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()

    private fun getJson(url: String, timeoutSec: Long = 6L, accept: String = "application/json"): JsonElement? {
        return runCatching {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", userAgent)
                .header("Accept", accept)
                .build()
            client(timeoutSec).newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val body = resp.body?.string()?.takeIf { it.isNotBlank() } ?: return@use null
                JsonParser.parseString(body)
            }
        }.getOrNull()
    }

    private fun encode(s: String): String =
        runCatching { URLEncoder.encode(s, "UTF-8") }.getOrDefault(s)

    private fun cleanSearchTitle(raw: String): String {
        return raw
            .replace(Regex("""\[[^\]]*\]"""), " ")
            .replace(Regex("""\((?:19|20)\d{2}\)"""), " ")
            .replace(
                Regex(
                    """(?i)\b(4k|2160p|1080p|720p|480p|hdrip|web-?dl|webrip|bluray|blu-ray|dual\s*audio|hindi|english|tamil|telugu|dubbed|subbed|season\s*\d+|s\d+|complete|extended|unrated|remastered)\b"""
                ),
                " "
            )
            .replace(Regex("""[:|\-–—]+"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    private fun normalizeKey(raw: String): String =
        cleanSearchTitle(raw).lowercase(Locale.US).replace(Regex("""[^a-z0-9]+"""), "")

    private fun isSeriesType(type: String): Boolean {
        val low = type.lowercase(Locale.US)
        return low.contains("series") || low.contains("anime") || low.contains("tv") ||
            low.contains("ova") || low.contains("cartoon") || low.contains("drama")
    }

    /**
     * Fast cached lookup for a title's transparent PNG logo URL (MetaHub / Cinemeta)
     * used to render crisp studio logo art on the Hero Banner instead of plain text.
     */
    suspend fun resolveLogoUrl(item: MediaItem): String? = withContext(Dispatchers.IO) {
        val cleanTitle = cleanSearchTitle(item.title)
        if (cleanTitle.isBlank()) return@withContext null
        val kind = if (isSeriesType(item.type)) "series" else "movie"
        val keyTitle = normalizeKey(cleanTitle).ifBlank { cleanTitle.trim().lowercase(Locale.US) }
        val cacheKey = "$kind::$keyTitle::${item.year ?: 0}"
        logoCache[cacheKey]?.let { return@withContext it.takeIf { s -> s.isNotBlank() } }

        val imdb = resolveImdbId(cleanTitle, kind, item.year)
            ?: resolveImdbId(cleanTitle, if (kind == "series") "movie" else "series", item.year)
        if (imdb.isNullOrBlank()) {
            logoCache[cacheKey] = ""
            return@withContext null
        }
        val logoUrl = fetchCinemetaMeta(imdb, kind)?.logoUrl?.takeIf { it.isNotBlank() }
            ?: "https://images.metahub.space/logo/medium/$imdb/img"
        logoCache[cacheKey] = logoUrl
        logoUrl
    }

    /**
     * Enriches [details] with missing transparent title PNG logo, real actor portraits & roles,
     * backdrop, runtime, content rating, and IMDb ID — keeping all extension fields intact.
     */
    suspend fun enrichDetails(details: MediaDetails): MediaDetails = withContext(Dispatchers.IO) {
        val cleanTitle = cleanSearchTitle(details.title)
        if (cleanTitle.isBlank()) return@withContext details

        val needsLogo = details.logoUrl.isNullOrBlank()
        val needsCastImages = details.castMembers.isEmpty() ||
            details.castMembers.count { !it.imageUrl.isNullOrBlank() } < minOf(3, details.castMembers.size.coerceAtLeast(1))
        val needsMeta = needsLogo || needsCastImages || details.durationMinutes == null ||
            details.contentRating.isNullOrBlank() || details.imdbId.isNullOrBlank()

        if (!needsMeta) return@withContext details

        val keyTitle = normalizeKey(cleanTitle).ifBlank { cleanTitle.trim().lowercase(Locale.US) }
        val cacheKey = "${if (isSeriesType(details.type)) "series" else "movie"}::$keyTitle::${details.year ?: 0}::${details.imdbId.orEmpty()}"
        val cached = metaCache[cacheKey]
        val enriched = cached ?: run {
            val fetched = fetchEnrichedMeta(details, cleanTitle)
            if (fetched != null) metaCache[cacheKey] = fetched
            fetched
        } ?: return@withContext details

        val mergedCast = mergeCastMembers(details.castMembers, details.cast, enriched.castMembers)
        val mergedLogo = details.logoUrl?.takeIf { it.isNotBlank() } ?: enriched.logoUrl
        val mergedBg = when {
            !details.backgroundUrl.isNullOrBlank() && details.backgroundUrl != details.posterUrl -> details.backgroundUrl
            !enriched.backgroundUrl.isNullOrBlank() -> enriched.backgroundUrl
            else -> details.backgroundUrl ?: details.posterUrl
        }

        details.copy(
            logoUrl = mergedLogo,
            backgroundUrl = mergedBg,
            plot = details.plot?.takeIf { it.isNotBlank() } ?: enriched.plot,
            durationMinutes = details.durationMinutes ?: enriched.durationMinutes,
            contentRating = details.contentRating?.takeIf { it.isNotBlank() } ?: enriched.contentRating,
            rating = details.rating?.takeIf { it.isNotBlank() } ?: enriched.rating,
            year = details.year ?: enriched.year,
            tags = if (details.tags.isNotEmpty()) details.tags else enriched.tags,
            cast = mergedCast.map { it.name }.ifEmpty { details.cast },
            castMembers = mergedCast,
            imdbId = details.imdbId?.takeIf { it.isNotBlank() } ?: enriched.imdbId
        )
    }

    private suspend fun fetchEnrichedMeta(details: MediaDetails, cleanTitle: String): EnrichedMeta? = coroutineScope {
        val kind = if (isSeriesType(details.type)) "series" else "movie"
        val resolvedImdb = details.imdbId?.takeIf { it.startsWith("tt") }
            ?: resolveImdbId(cleanTitle, kind, details.year)
            ?: resolveImdbId(cleanTitle, if (kind == "series") "movie" else "series", details.year)

        if (resolvedImdb == null) {
            // Fallback: try TVmaze show search directly for TV series cast portraits
            if (kind == "series") {
                val tvCast = fetchTvMazeCastByName(cleanTitle)
                if (tvCast.isNotEmpty()) return@coroutineScope EnrichedMeta(castMembers = tvCast)
            }
            return@coroutineScope null
        }

        val cinemetaDeferred = async {
            fetchCinemetaMeta(resolvedImdb, kind)
                ?: fetchCinemetaMeta(resolvedImdb, if (kind == "series") "movie" else "series")
        }
        val tvMazeDeferred = async {
            if (kind == "series") fetchTvMazeCastByImdb(resolvedImdb) else emptyList()
        }

        val cm = cinemetaDeferred.await()
        val tvCast = tvMazeDeferred.await()

        val logoCandidate = cm?.logoUrl?.takeIf { it.isNotBlank() }
            ?: "https://images.metahub.space/logo/medium/$resolvedImdb/img"

        val bestCast = when {
            cm?.castMembers?.any { !it.imageUrl.isNullOrBlank() } == true && tvCast.isNotEmpty() -> {
                mergeCastMembers(cm.castMembers, emptyList(), tvCast)
            }
            tvCast.any { !it.imageUrl.isNullOrBlank() } -> tvCast
            !cm?.castMembers.isNullOrEmpty() -> cm!!.castMembers
            else -> emptyList()
        }

        EnrichedMeta(
            imdbId = resolvedImdb,
            logoUrl = logoCandidate,
            backgroundUrl = cm?.backgroundUrl,
            plot = cm?.plot,
            durationMinutes = cm?.durationMinutes,
            contentRating = cm?.contentRating,
            rating = cm?.rating,
            year = cm?.year,
            tags = cm?.tags.orEmpty(),
            castMembers = bestCast
        )
    }

    private fun resolveImdbId(cleanTitle: String, kind: String, targetYear: Int?): String? {
        val encodedQuery = encode(cleanTitle).replace("+", "%20")
        val url = "https://v3-cinemeta.strem.io/catalog/$kind/top/search=$encodedQuery.json"
        val json = getJson(url, timeoutSec = 5L)?.asJsonObjectOrNull() ?: return null
        val metas = json.getAsJsonArray("metas") ?: return null
        if (metas.size() == 0) return null

        val targetNorm = normalizeKey(cleanTitle)
        var bestId: String? = null
        var bestScore = Int.MIN_VALUE

        for (el in metas) {
            val obj = el.asJsonObjectOrNull() ?: continue
            val id = obj.str("id") ?: continue
            if (!id.startsWith("tt")) continue
            val name = obj.str("name").orEmpty()
            val norm = normalizeKey(name)
            val year = obj.str("releaseInfo")?.let { Regex("""(19|20)\d{2}""").find(it)?.value?.toIntOrNull() }
                ?: obj.str("year")?.toIntOrNull()

            var score = 0
            if (targetNorm.isNotEmpty() && norm.isNotEmpty()) {
                when {
                    norm == targetNorm -> score += 100
                    norm.startsWith(targetNorm) || targetNorm.startsWith(norm) -> score += 55
                    norm.contains(targetNorm) || targetNorm.contains(norm) -> score += 30
                }
            } else if (name.trim().equals(cleanTitle.trim(), ignoreCase = true)) {
                score += 100
            }
            if (targetYear != null && year != null) {
                val diff = kotlin.math.abs(targetYear - year)
                score += when {
                    diff == 0 -> 45
                    diff == 1 -> 25
                    diff <= 2 -> 10
                    else -> -25
                }
            }
            if (score > bestScore) {
                bestScore = score
                bestId = id
            }
        }
        return if (bestScore >= 30) bestId else null
    }

    private fun fetchCinemetaMeta(imdbId: String, kind: String): EnrichedMeta? {
        val url = "https://v3-cinemeta.strem.io/meta/$kind/$imdbId.json"
        val meta = getJson(url, timeoutSec = 5L)?.asJsonObjectOrNull()?.getAsJsonObject("meta") ?: return null

        val logo = meta.str("logo")
        val background = meta.str("background")
        val plot = meta.str("description")
        val rating = meta.str("imdbRating")?.takeIf { it != "0" && it != "0.0" }
        val year = meta.str("year")?.let { Regex("""(19|20)\d{2}""").find(it)?.value?.toIntOrNull() }
            ?: meta.str("releaseInfo")?.let { Regex("""(19|20)\d{2}""").find(it)?.value?.toIntOrNull() }
        val runtimeMins = meta.str("runtime")?.let { raw ->
            val hMatch = Regex("""(\d+)\s*h""", RegexOption.IGNORE_CASE).find(raw)?.groupValues?.get(1)?.toIntOrNull()
            val mMatch = Regex("""(\d+)\s*m""", RegexOption.IGNORE_CASE).find(raw)?.groupValues?.get(1)?.toIntOrNull()
            if (hMatch != null || mMatch != null) {
                (hMatch ?: 0) * 60 + (mMatch ?: 0)
            } else {
                Regex("""(\d+)""").find(raw)?.groupValues?.get(1)?.toIntOrNull()
            }
        }
        val tags = meta.getAsJsonArray("genres")?.mapNotNull { it.asStringOrNull()?.trim()?.takeIf(String::isNotBlank) }.orEmpty()

        val castList = mutableListOf<CastMember>()
        // Cinemeta provides rich actor objects with photo & character inside app_extras.cast
        val extraCast = meta.getAsJsonObject("app_extras")?.getAsJsonArray("cast")
        if (extraCast != null) {
            for (el in extraCast) {
                val c = el.asJsonObjectOrNull() ?: continue
                val name = c.str("name")?.trim()?.takeIf { it.isNotBlank() } ?: continue
                val character = c.str("character")?.trim()?.takeIf { it.isNotBlank() }
                val photo = normalizeImageUrl(c.str("photo") ?: c.str("image"))
                castList.add(CastMember(name = name, character = character, role = "Cast", imageUrl = photo))
            }
        }
        // Fallback plain cast names if app_extras.cast was missing
        if (castList.isEmpty()) {
            meta.getAsJsonArray("cast")?.forEach { el ->
                val name = el.asStringOrNull()?.trim()?.takeIf { it.isNotBlank() } ?: return@forEach
                castList.add(CastMember(name = name, role = "Cast"))
            }
        }

        return EnrichedMeta(
            imdbId = imdbId,
            logoUrl = normalizeImageUrl(logo),
            backgroundUrl = normalizeImageUrl(background),
            plot = plot?.takeIf { it.isNotBlank() },
            durationMinutes = runtimeMins,
            rating = rating,
            year = year,
            tags = tags,
            castMembers = castList.distinctBy { it.name.lowercase(Locale.US) }
        )
    }

    private fun fetchTvMazeCastByImdb(imdbId: String): List<CastMember> {
        val show = getJson("https://api.tvmaze.com/lookup/shows?imdb=$imdbId", timeoutSec = 5L)?.asJsonObjectOrNull()
            ?: return emptyList()
        val id = show.get("id")?.asIntOrNull() ?: return emptyList()
        return fetchTvMazeShowCast(id)
    }

    private fun fetchTvMazeCastByName(cleanTitle: String): List<CastMember> {
        val arr = getJson("https://api.tvmaze.com/search/shows?q=${encode(cleanTitle)}", timeoutSec = 5L)?.asJsonArrayOrNull()
            ?: return emptyList()
        val showId = arr.firstOrNull()?.asJsonObjectOrNull()?.getAsJsonObject("show")?.get("id")?.asIntOrNull()
            ?: return emptyList()
        return fetchTvMazeShowCast(showId)
    }

    private fun fetchTvMazeShowCast(showId: Int): List<CastMember> {
        val arr = getJson("https://api.tvmaze.com/shows/$showId/cast", timeoutSec = 5L)?.asJsonArrayOrNull()
            ?: return emptyList()
        val out = mutableListOf<CastMember>()
        for (el in arr) {
            val obj = el.asJsonObjectOrNull() ?: continue
            val person = obj.getAsJsonObject("person") ?: continue
            val name = person.str("name")?.trim()?.takeIf { it.isNotBlank() } ?: continue
            val img = person.getAsJsonObject("image")?.let { it.str("medium") ?: it.str("original") }
            val charObj = obj.getAsJsonObject("character")
            val charName = charObj?.str("name")?.trim()?.takeIf { it.isNotBlank() }
            out.add(
                CastMember(
                    name = name,
                    character = charName,
                    role = "Cast",
                    imageUrl = normalizeImageUrl(img)
                )
            )
        }
        return out.distinctBy { it.name.lowercase(Locale.US) }
    }

    private fun mergeCastMembers(
        primary: List<CastMember>,
        fallbackNames: List<String>,
        enriched: List<CastMember>
    ): List<CastMember> {
        val map = linkedMapOf<String, CastMember>()
        val enrichedByKey = enriched.associateBy { it.name.trim().lowercase(Locale.US) }

        primary.forEach { m ->
            val key = m.name.trim().lowercase(Locale.US)
            if (key.isBlank()) return@forEach
            val e = enrichedByKey[key]
            map[key] = m.copy(
                imageUrl = m.imageUrl?.takeIf { it.isNotBlank() } ?: e?.imageUrl,
                character = m.character?.takeIf { it.isNotBlank() } ?: e?.character,
                role = m.role?.takeIf { it.isNotBlank() } ?: e?.role
            )
        }
        if (map.isEmpty()) {
            fallbackNames.forEach { raw ->
                val n = raw.trim()
                val key = n.lowercase(Locale.US)
                if (key.isBlank()) return@forEach
                val e = enrichedByKey[key]
                map[key] = e ?: CastMember(name = n, role = "Cast")
            }
        }
        enriched.forEach { e ->
            val key = e.name.trim().lowercase(Locale.US)
            if (key.isNotBlank() && !map.containsKey(key)) {
                map[key] = e
            }
        }
        return map.values.take(30)
    }

    // --- Cast Profile & Complete Filmography ---

    fun getCachedCastProfile(name: String): CastProfileState? =
        profileCache[name.trim().lowercase(Locale.US)]

    /**
     * Fetches a full real-data Cast Profile combining:
     * 1. Wikipedia REST summary (bio, occupation, high-res headshot, link)
     * 2. TVmaze people API (birthday, deathday, birthplace, ALL TV series credits)
     * 3. Wikidata SPARQL (ALL movies & TV series with IMDb IDs & MetaHub posters)
     * 4. Installed extension search + local catalog matches (playable right in Scold!)
     */
    suspend fun fetchCastProfile(
        actor: CastMember,
        localCatalog: List<MediaItem>,
        searchExtensions: suspend (String) -> List<MediaItem>
    ): CastProfileState = withContext(Dispatchers.IO) {
        val name = actor.name.trim()
        val key = name.lowercase(Locale.US)
        profileCache[key]?.let { if (!it.isLoading) return@withContext it }

        coroutineScope {
            val wikiDef = async { fetchWikipediaPerson(name) }
            val tvMazeDef = async { fetchTvMazePersonAndCredits(name) }
            val wikidataDef = async { fetchWikidataFilmography(name) }
            val extSearchDef = async {
                runCatching { searchExtensions(name) }.getOrDefault(emptyList())
            }

            val wiki = wikiDef.await()
            val tv = tvMazeDef.await()
            val wdCredits = wikidataDef.await()
            val extMatches = extSearchDef.await()

            val combinedPlayable = (extMatches + localCatalog)
                .distinctBy { it.id }
            val playableByNorm = mutableMapOf<String, MediaItem>()
            combinedPlayable.forEach { item ->
                val norm = normalizeKey(item.title)
                if (norm.isNotBlank() && !playableByNorm.containsKey(norm)) {
                    playableByNorm[norm] = item
                }
            }

            val mergedCredits = linkedMapOf<String, CastCredit>()

            // TVmaze credits first (rich posters, ratings, character names)
            tv?.credits?.forEach { c ->
                val cKey = "${normalizeKey(c.title)}::${c.type}"
                if (cKey.startsWith("::")) return@forEach
                val match = playableByNorm[normalizeKey(c.title)]
                mergedCredits[cKey] = c.copy(matchedItem = match)
            }

            // Wikidata filmography (all Movies & Series with IMDb IDs -> MetaHub posters)
            wdCredits.forEach { c ->
                val norm = normalizeKey(c.title)
                if (norm.isBlank()) return@forEach
                val cKey = "$norm::${c.type}"
                val existing = mergedCredits[cKey] ?: mergedCredits.values.firstOrNull { normalizeKey(it.title) == norm }
                val match = playableByNorm[norm]
                if (existing == null) {
                    mergedCredits[cKey] = c.copy(matchedItem = match)
                } else {
                    val existingKey = mergedCredits.entries.firstOrNull { it.value === existing }?.key ?: cKey
                    mergedCredits[existingKey] = existing.copy(
                        posterUrl = existing.posterUrl ?: c.posterUrl,
                        imdbId = existing.imdbId ?: c.imdbId,
                        year = existing.year ?: c.year,
                        matchedItem = existing.matchedItem ?: match
                    )
                }
            }

            // Also include any direct extension search hits that look like movies/shows with this actor
            val finalCredits = mergedCredits.values
                .sortedWith(
                    compareByDescending<CastCredit> { it.matchedItem != null }
                        .thenByDescending { it.year ?: 0 }
                        .thenBy { it.title }
                )
                .take(120)

            val highResPhoto = wiki?.imageUrl
                ?: tv?.imageUrl
                ?: actor.imageUrl

            val state = CastProfileState(
                actor = actor.copy(imageUrl = actor.imageUrl ?: highResPhoto),
                isLoading = false,
                biography = wiki?.biography,
                birthDate = tv?.birthDate,
                birthPlace = tv?.birthPlace,
                deathDate = tv?.deathDate,
                knownFor = wiki?.description ?: actor.role?.takeIf { it.isNotBlank() } ?: "Actor",
                highResImageUrl = highResPhoto,
                wikipediaUrl = wiki?.wikipediaUrl,
                credits = finalCredits,
                playableItems = extMatches.distinctBy { it.id }.take(30),
                error = if (wiki == null && tv == null && finalCredits.isEmpty() && extMatches.isEmpty()) {
                    "No detailed profile found for $name"
                } else null
            )

            profileCache[key] = state
            state
        }
    }

    private data class WikiPerson(
        val biography: String?,
        val description: String?,
        val imageUrl: String?,
        val wikipediaUrl: String?
    )

    private fun fetchWikipediaPerson(name: String): WikiPerson? {
        val slug = encode(name.trim().replace(' ', '_'))
        val direct = getJson("https://en.wikipedia.org/api/rest_v1/page/summary/$slug", timeoutSec = 5L)?.asJsonObjectOrNull()
        val obj = if (direct != null && direct.str("type") != "disambiguation" && !direct.str("extract").isNullOrBlank()) {
            direct
        } else {
            // Try search fallback for actor disambiguation
            val search = getJson(
                "https://en.wikipedia.org/w/api.php?action=query&list=search&srsearch=${encode("$name actor")}&format=json&srlimit=1",
                timeoutSec = 5L
            )?.asJsonObjectOrNull()
            val title = search?.getAsJsonObject("query")
                ?.getAsJsonArray("search")
                ?.firstOrNull()
                ?.asJsonObjectOrNull()
                ?.str("title") ?: return null
            getJson(
                "https://en.wikipedia.org/api/rest_v1/page/summary/${encode(title.replace(' ', '_'))}",
                timeoutSec = 5L
            )?.asJsonObjectOrNull() ?: return null
        }

        val bio = obj.str("extract")?.trim()?.takeIf { it.isNotBlank() }
        val desc = obj.str("description")?.trim()?.takeIf { it.isNotBlank() }
            ?.replaceFirstChar { it.uppercaseChar() }
        val img = obj.getAsJsonObject("originalimage")?.str("source")
            ?: obj.getAsJsonObject("thumbnail")?.str("source")
        val pageUrl = obj.getAsJsonObject("content_urls")
            ?.getAsJsonObject("desktop")
            ?.str("page")

        return WikiPerson(
            biography = bio,
            description = desc,
            imageUrl = normalizeImageUrl(img),
            wikipediaUrl = pageUrl
        )
    }

    private data class TvMazePersonData(
        val imageUrl: String?,
        val birthDate: String?,
        val deathDate: String?,
        val birthPlace: String?,
        val credits: List<CastCredit>
    )

    private fun fetchTvMazePersonAndCredits(name: String): TvMazePersonData? {
        val searchArr = getJson("https://api.tvmaze.com/search/people?q=${encode(name)}", timeoutSec = 5L)
            ?.asJsonArrayOrNull() ?: return null
        if (searchArr.size() == 0) return null

        val targetNorm = normalizeKey(name)
        val person = searchArr
            .mapNotNull { it.asJsonObjectOrNull()?.getAsJsonObject("person") }
            .firstOrNull { normalizeKey(it.str("name").orEmpty()) == targetNorm }
            ?: searchArr.firstOrNull()?.asJsonObjectOrNull()?.getAsJsonObject("person")
            ?: return null

        val id = person.get("id")?.asIntOrNull() ?: return null
        val image = person.getAsJsonObject("image")?.let { it.str("original") ?: it.str("medium") }
        val birthday = person.str("birthday")
        val deathday = person.str("deathday")
        val country = person.getAsJsonObject("country")?.str("name")

        val creditsArr = getJson("https://api.tvmaze.com/people/$id/castcredits?embed=show", timeoutSec = 5L)
            ?.asJsonArrayOrNull()
        val credits = mutableListOf<CastCredit>()
        creditsArr?.forEach { el ->
            val obj = el.asJsonObjectOrNull() ?: return@forEach
            val show = obj.getAsJsonObject("_embedded")?.getAsJsonObject("show") ?: return@forEach
            val title = show.str("name")?.trim()?.takeIf { it.isNotBlank() } ?: return@forEach
            val year = show.str("premiered")?.take(4)?.toIntOrNull()
            val poster = show.getAsJsonObject("image")?.let { it.str("medium") ?: it.str("original") }
            val rating = show.getAsJsonObject("rating")?.get("average")?.asDoubleOrNull()
                ?.takeIf { it > 0.0 }
                ?.let { String.format(Locale.US, "%.1f", it).removeSuffix(".0") }
            val imdb = show.getAsJsonObject("externals")?.str("imdb")?.takeIf { it.startsWith("tt") }
            val charName = obj.getAsJsonObject("_links")
                ?.getAsJsonObject("character")
                ?.str("name")
                ?.trim()
                ?.takeIf { it.isNotBlank() }

            credits.add(
                CastCredit(
                    title = title,
                    year = year,
                    type = "Series",
                    role = "Cast",
                    character = charName,
                    posterUrl = normalizeImageUrl(poster) ?: imdb?.let { "https://images.metahub.space/poster/small/$it/img" },
                    rating = rating,
                    imdbId = imdb
                )
            )
        }

        return TvMazePersonData(
            imageUrl = normalizeImageUrl(image),
            birthDate = birthday,
            deathDate = deathday,
            birthPlace = country,
            credits = credits
        )
    }

    private fun fetchWikidataFilmography(name: String): List<CastCredit> {
        val safeName = name
            .replace("\\", "")
            .replace("\"", "")
            .replace(Regex("""\s+"""), " ")
            .trim()
        if (safeName.isBlank()) return emptyList()
        val sparql = """
            SELECT DISTINCT ?item ?itemLabel ?imdb ?finalYear ?isSeries WHERE {
              ?person rdfs:label "$safeName"@en ;
                      wdt:P31 wd:Q5 .
              ?item wdt:P161 ?person .
              ?item wdt:P345 ?imdb .
              OPTIONAL { ?item wdt:P577 ?date . BIND(YEAR(?date) AS ?year) }
              OPTIONAL { ?item wdt:P580 ?start . BIND(YEAR(?start) AS ?sYear) }
              BIND(IF(EXISTS { ?item wdt:P31/wdt:P279* wd:Q5398426 }, "Series", "Movie") AS ?isSeries)
              BIND(COALESCE(?year, ?sYear) AS ?finalYear)
              FILTER(EXISTS { ?item wdt:P31/wdt:P279* wd:Q11424 } || EXISTS { ?item wdt:P31/wdt:P279* wd:Q5398426 })
              SERVICE wikibase:label { bd:serviceParam wikibase:language "en". }
            }
            ORDER BY DESC(?finalYear)
            LIMIT 100
        """.trimIndent()

        val url = "https://query.wikidata.org/sparql?format=json&query=${encode(sparql)}"
        val json = getJson(url, timeoutSec = 7L, accept = "application/sparql-results+json")
            ?.asJsonObjectOrNull() ?: return emptyList()
        val bindings = json.getAsJsonObject("results")?.getAsJsonArray("bindings") ?: return emptyList()

        val out = mutableListOf<CastCredit>()
        for (el in bindings) {
            val row = el.asJsonObjectOrNull() ?: continue
            val title = row.getAsJsonObject("itemLabel")?.str("value")?.trim() ?: continue
            // Skip raw Q-ID labels
            if (title.matches(Regex("""Q\d+"""))) continue
            val imdb = row.getAsJsonObject("imdb")?.str("value")?.trim()?.takeIf { it.startsWith("tt") }
            val year = row.getAsJsonObject("finalYear")?.str("value")?.toIntOrNull()
            val type = row.getAsJsonObject("isSeries")?.str("value") ?: "Movie"
            out.add(
                CastCredit(
                    title = title,
                    year = year,
                    type = if (type.equals("Series", ignoreCase = true)) "Series" else "Movie",
                    role = "Cast",
                    posterUrl = imdb?.let { "https://images.metahub.space/poster/small/$it/img" },
                    imdbId = imdb
                )
            )
        }
        return out
    }

    companion object {
        fun normalizeImageUrl(raw: String?): String? {
            val trimmed = raw?.trim().orEmpty()
            if (trimmed.isEmpty() || trimmed.equals("null", ignoreCase = true)) return null
            return when {
                trimmed.startsWith("//") -> "https:$trimmed"
                trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
                else -> null
            }
        }
    }

    // Safe Gson extension helpers
    private fun JsonElement.asJsonObjectOrNull(): JsonObject? = if (isJsonObject) asJsonObject else null
    private fun JsonElement.asJsonArrayOrNull() = if (isJsonArray) asJsonArray else null
    private fun JsonElement.asStringOrNull(): String? = if (isJsonPrimitive && asJsonPrimitive.isString) asString else null
    private fun JsonElement.asIntOrNull(): Int? = runCatching { asInt }.getOrNull()
    private fun JsonElement.asDoubleOrNull(): Double? = runCatching { asDouble }.getOrNull()
    private fun JsonObject.str(key: String): String? =
        get(key)?.takeIf { !it.isJsonNull && it.isJsonPrimitive }?.asString?.trim()
}
