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
    private val metaMissCache = ConcurrentHashMap<String, Long>()
    private val logoCache = ConcurrentHashMap<String, String>()
    private val logoMissCache = ConcurrentHashMap<String, Long>()
    private val profileCache = ConcurrentHashMap<String, CastProfileState>()
    private val clientCache = ConcurrentHashMap<Long, OkHttpClient>()

    private val userAgent = "Scold/3.16 (Android; https://github.com/riyazsk7/Scold)"

    private fun client(timeoutSec: Long = 5L): OkHttpClient =
        clientCache.getOrPut(timeoutSec) {
            clientProvider().newBuilder()
                .connectTimeout(timeoutSec, TimeUnit.SECONDS)
                .readTimeout(timeoutSec, TimeUnit.SECONDS)
                .followRedirects(true)
                .build()
        }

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
                    """(?i)\b(4k|2160p|1080p|720p|480p|hdrip|web-?dl|webrip|bluray|blu-ray|dual\s*audio|multi\s*audio|hindi|english|tamil|telugu|dubbed|subbed|season\s*\d+|s\d+|complete|director'?s?\s*cut|final\s*cut|extended\s*cut|special\s*edition|ultimate\s*edition|collector'?s?\s*edition|theatrical|imax|uncut|extended|unrated|remastered|cut|repack|proper|hdts|hdtc|telesync|cam|esub|msub|nf|amzn|dsnp|hmax)\b"""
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
        val otherKind = if (kind == "series") "movie" else "series"
        val keyTitle = normalizeKey(cleanTitle).ifBlank { cleanTitle.trim().lowercase(Locale.US) }
        val cacheKey = "$kind::$keyTitle::${item.year ?: 0}"
        logoCache[cacheKey]?.takeIf { it.isNotBlank() }?.let { return@withContext it }
        val now = System.currentTimeMillis()
        logoMissCache[cacheKey]?.let { missedAt ->
            if (now - missedAt < 60_000L) return@withContext null
        }

        // Build query candidates: full cleaned title first, then base title before " - " / " : " / " | "
        val candidates = buildList {
            add(cleanTitle)
            val baseSplit = item.title
                .split(Regex("""\s+[-–—|]\s+|:\s+"""), limit = 2)
                .firstOrNull()
                ?.let { cleanSearchTitle(it) }
                ?.takeIf { it.isNotBlank() && !it.equals(cleanTitle, ignoreCase = true) }
            if (baseSplit != null) add(baseSplit)
        }

        var match: ImdbMatch? = null
        for (queryTitle in candidates) {
            match = coroutineScope {
                val primary = async { resolveImdbCandidate(queryTitle, kind, item.year) }
                val secondary = async { resolveImdbCandidate(queryTitle, otherKind, item.year) }
                val p = primary.await()
                val sec = secondary.await()
                when {
                    p == null -> sec
                    sec == null -> p
                    sec.score > p.score + 10 -> sec
                    else -> p
                }
            }
            if (match != null) break
        }

        val imdb = match?.id
        if (imdb.isNullOrBlank()) {
            // Short TTL negative cache so transient network timeouts retry automatically
            logoMissCache[cacheKey] = now
            return@withContext null
        }
        val resolvedKind = match.kind
        val altKind = if (resolvedKind == "series") "movie" else "series"
        val logoUrl = fetchCinemetaMeta(imdb, resolvedKind)?.logoUrl?.takeIf { it.isNotBlank() }
            ?: fetchCinemetaMeta(imdb, altKind)?.logoUrl?.takeIf { it.isNotBlank() }
            ?: "https://images.metahub.space/logo/medium/$imdb/img"
        val normalizedLogo = normalizeImageUrl(logoUrl) ?: logoUrl
        logoCache[cacheKey] = normalizedLogo
        logoMissCache.remove(cacheKey)
        normalizedLogo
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

        val kindKey = if (isSeriesType(details.type)) "series" else "movie"
        val keyTitle = normalizeKey(cleanTitle).ifBlank { cleanTitle.trim().lowercase(Locale.US) }
        val baseKey = "$kindKey::$keyTitle"
        val cacheKey = details.imdbId?.takeIf { it.startsWith("tt") }?.let { "imdb::$it" }
            ?: "$baseKey::${details.year ?: 0}"

        val now = System.currentTimeMillis()
        val cached = metaCache[cacheKey] ?: metaCache[baseKey]
        if (cached == null) {
            val missedAt = metaMissCache[cacheKey] ?: 0L
            if (now - missedAt < 300_000L) return@withContext details
        }

        val enriched = cached ?: run {
            val fetched = fetchEnrichedMeta(details, cleanTitle)
            if (fetched != null) {
                metaCache[cacheKey] = fetched
                metaCache[baseKey] = fetched
                fetched.imdbId?.takeIf { it.startsWith("tt") }?.let { metaCache["imdb::$it"] = fetched }
            } else {
                metaMissCache[cacheKey] = now
            }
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
        val otherKind = if (kind == "series") "movie" else "series"
        val directImdb = details.imdbId?.takeIf { it.startsWith("tt") }

        val match = if (directImdb != null) {
            ImdbMatch(directImdb, kind, 200)
        } else {
            val primaryDef = async { resolveImdbCandidate(cleanTitle, kind, details.year) }
            val secondaryDef = async { resolveImdbCandidate(cleanTitle, otherKind, details.year) }
            val p = primaryDef.await()
            val sec = secondaryDef.await()
            when {
                p == null -> sec
                sec == null -> p
                sec.score > p.score + 10 -> sec
                else -> p
            }
        }

        val resolvedImdb = match?.id
        if (resolvedImdb == null) {
            val tvCast = if (kind == "series") fetchTvMazeCastByName(cleanTitle) else emptyList()
            return@coroutineScope if (tvCast.isNotEmpty()) EnrichedMeta(castMembers = tvCast) else null
        }

        val resolvedKind = match.kind
        val cinemetaDeferred = async {
            fetchCinemetaMeta(resolvedImdb, resolvedKind)
                ?: fetchCinemetaMeta(resolvedImdb, if (resolvedKind == "series") "movie" else "series")
        }
        val tvMazeDeferred = async {
            if (resolvedKind == "series" || kind == "series") fetchTvMazeCastByImdb(resolvedImdb) else emptyList()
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

    private data class ImdbMatch(val id: String, val kind: String, val score: Int)

    private fun resolveImdbCandidate(cleanTitle: String, kind: String, targetYear: Int?): ImdbMatch? {
        val encodedQuery = encode(cleanTitle).replace("+", "%20")
        val url = "https://v3-cinemeta.strem.io/catalog/$kind/top/search=$encodedQuery.json"
        val json = getJson(url, timeoutSec = 6L)?.asJsonObjectOrNull() ?: return null
        val metas = json.getAsJsonArray("metas") ?: return null
        if (metas.size() == 0) return null

        val targetNorm = normalizeKey(cleanTitle)
        val targetWords = cleanTitle.lowercase(Locale.US)
            .split(Regex("[^a-z0-9]+"))
            .filter { it.isNotBlank() }
        var bestId: String? = null
        var bestScore = Int.MIN_VALUE

        for (el in metas) {
            val obj = el.asJsonObjectOrNull() ?: continue
            val id = obj.str("id") ?: continue
            if (!id.startsWith("tt")) continue
            val name = obj.str("name").orEmpty().trim()
            val norm = normalizeKey(name)
            val candWords = name.lowercase(Locale.US)
                .split(Regex("[^a-z0-9]+"))
                .filter { it.isNotBlank() }
            val year = obj.str("releaseInfo")?.let { Regex("""(19|20)\d{2}""").find(it)?.value?.toIntOrNull() }
                ?: obj.str("year")?.toIntOrNull()

            var score = 0
            if (targetNorm.isNotEmpty() && norm.isNotEmpty()) {
                val lenRatio = minOf(norm.length, targetNorm.length).toFloat() /
                    maxOf(norm.length, targetNorm.length).toFloat().coerceAtLeast(1f)
                val sharedWords = targetWords.count { it in candWords }
                when {
                    // Exact match wins overwhelmingly (fixes "Dark" vs "Darkest Hour"!)
                    norm == targetNorm -> score += 150
                    // Exact title with subtitle separated by colon/dash (e.g. "Spider-Man: Brand New Day")
                    candWords.size >= targetWords.size &&
                        targetWords.isNotEmpty() &&
                        candWords.take(targetWords.size) == targetWords &&
                        lenRatio >= 0.55f -> score += 75 + (lenRatio * 35).toInt()
                    // Reject partial-word prefix like "dark" -> "darkest" completely!
                    sharedWords == targetWords.size && targetWords.isNotEmpty() && lenRatio >= 0.65f ->
                        score += 65 + (lenRatio * 20).toInt()
                    else -> score -= 40
                }
            } else if (name.equals(cleanTitle.trim(), ignoreCase = true)) {
                score += 150
            }

            if (targetYear != null && year != null) {
                val diff = kotlin.math.abs(targetYear - year)
                score += when {
                    diff == 0 -> 50
                    diff == 1 -> 25
                    diff <= 2 -> 8
                    else -> -45
                }
            }
            if (score > bestScore) {
                bestScore = score
                bestId = id
            }
        }
        return if (bestId != null && bestScore >= 75) ImdbMatch(bestId, kind, bestScore) else null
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
        tmdbApiKey: String = "",
        searchExtensions: suspend (String) -> List<MediaItem>,
        onProgress: ((CastProfileState) -> Unit)? = null
    ): CastProfileState = withContext(Dispatchers.IO) {
        val name = actor.name.trim()
        val key = "${name.lowercase(Locale.US)}::${tmdbApiKey.isNotBlank()}"
        profileCache[key]?.let { if (!it.isLoading) return@withContext it }

        coroutineScope {
            var wiki: WikiPerson? = null
            var tv: TvMazePersonData? = null
            var tmdbCredits: List<CastCredit> = emptyList()
            var wdCredits: List<CastCredit> = emptyList()
            var extMatches: List<MediaItem> = emptyList()

            fun assemble(loading: Boolean): CastProfileState {
                val combinedPlayable = (extMatches + localCatalog).distinctBy { it.id }
                val playableByNorm = mutableMapOf<String, MediaItem>()
                combinedPlayable.forEach { item ->
                    val norm = normalizeKey(item.title)
                    if (norm.isNotBlank() && !playableByNorm.containsKey(norm)) {
                        playableByNorm[norm] = item
                    }
                }

                val mergedCredits = linkedMapOf<String, CastCredit>()
                // TMDB combined credits first when key provided (most complete movies + series!)
                tmdbCredits.forEach { c ->
                    val norm = normalizeKey(c.title)
                    if (norm.isBlank()) return@forEach
                    val cKey = "$norm::${c.type}"
                    mergedCredits[cKey] = c.copy(matchedItem = playableByNorm[norm])
                }
                // TVmaze rich series credits
                tv?.credits?.forEach { c ->
                    val norm = normalizeKey(c.title)
                    if (norm.isBlank()) return@forEach
                    val cKey = "$norm::${c.type}"
                    val existing = mergedCredits[cKey]
                    val match = playableByNorm[norm]
                    mergedCredits[cKey] = if (existing == null) {
                        c.copy(matchedItem = match)
                    } else {
                        existing.copy(
                            posterUrl = existing.posterUrl ?: c.posterUrl,
                            imdbId = existing.imdbId ?: c.imdbId,
                            rating = existing.rating ?: c.rating,
                            year = existing.year ?: c.year,
                            role = if (existing.role.isNullOrBlank() || existing.role == "Cast") c.role else existing.role,
                            matchedItem = existing.matchedItem ?: match
                        )
                    }
                }
                // Wikidata ALL movies & series (even without IMDb ID or installed source!)
                wdCredits.forEach { c ->
                    val norm = normalizeKey(c.title)
                    if (norm.isBlank()) return@forEach
                    val cKey = "$norm::${c.type}"
                    val existing = mergedCredits[cKey]
                    val match = playableByNorm[norm]
                    if (existing == null) {
                        mergedCredits[cKey] = c.copy(matchedItem = match)
                    } else {
                        mergedCredits[cKey] = existing.copy(
                            posterUrl = existing.posterUrl ?: c.posterUrl,
                            imdbId = existing.imdbId ?: c.imdbId,
                            year = existing.year ?: c.year,
                            matchedItem = existing.matchedItem ?: match
                        )
                    }
                }

                val finalCredits = mergedCredits.values
                    .sortedWith(
                        compareByDescending<CastCredit> { it.year ?: 0 }
                            .thenByDescending { !it.posterUrl.isNullOrBlank() }
                            .thenBy { it.title }
                    )
                    .take(200)

                val highResPhoto = wiki?.imageUrl
                    ?: tv?.imageUrl
                    ?: actor.imageUrl

                return CastProfileState(
                    actor = actor.copy(imageUrl = actor.imageUrl ?: highResPhoto),
                    isLoading = loading,
                    biography = wiki?.biography,
                    birthDate = tv?.birthDate,
                    birthPlace = tv?.birthPlace,
                    deathDate = tv?.deathDate,
                    knownFor = wiki?.description ?: actor.role?.takeIf { it.isNotBlank() } ?: "Actor",
                    highResImageUrl = highResPhoto,
                    wikipediaUrl = wiki?.wikipediaUrl,
                    credits = finalCredits,
                    playableItems = emptyList(),
                    error = if (!loading && wiki == null && tv == null && finalCredits.isEmpty()) {
                        "No detailed profile found for $name"
                    } else null
                )
            }

            val wikiDef = async {
                fetchWikipediaPerson(name).also {
                    wiki = it
                    onProgress?.invoke(assemble(loading = true))
                }
            }
            val tvMazeDef = async {
                fetchTvMazePersonAndCredits(name).also {
                    tv = it
                    onProgress?.invoke(assemble(loading = true))
                }
            }
            val tmdbDef = async {
                if (tmdbApiKey.isNotBlank()) {
                    fetchTmdbCombinedCredits(name, tmdbApiKey).also {
                        tmdbCredits = it
                        onProgress?.invoke(assemble(loading = true))
                    }
                } else emptyList()
            }
            val wikidataDef = async {
                fetchWikidataFilmography(name).also {
                    wdCredits = it
                    onProgress?.invoke(assemble(loading = true))
                }
            }
            val extSearchDef = async {
                runCatching { searchExtensions(name) }.getOrDefault(emptyList()).also {
                    extMatches = it
                }
            }

            wikiDef.await()
            tvMazeDef.await()
            tmdbDef.await()
            wikidataDef.await()
            extSearchDef.await()

            val finalState = assemble(loading = false)
            profileCache[key] = finalState
            finalState
        }
    }

    private fun fetchTmdbCombinedCredits(name: String, apiKey: String): List<CastCredit> = runCatching {
        val searchUrl = "https://api.themoviedb.org/3/search/person?api_key=${encode(apiKey)}&query=${encode(name)}"
        val sJson = getJson(searchUrl, timeoutSec = 4L)?.asJsonObjectOrNull() ?: return@runCatching emptyList()
        val first = sJson.getAsJsonArray("results")?.firstOrNull()?.asJsonObjectOrNull() ?: return@runCatching emptyList()
        val personId = first.get("id")?.asInt ?: return@runCatching emptyList()

        val creditsUrl = "https://api.themoviedb.org/3/person/$personId/combined_credits?api_key=${encode(apiKey)}"
        val cJson = getJson(creditsUrl, timeoutSec = 5L)?.asJsonObjectOrNull() ?: return@runCatching emptyList()
        val castArr = cJson.getAsJsonArray("cast") ?: return@runCatching emptyList()
        val out = mutableListOf<CastCredit>()
        for (el in castArr) {
            val obj = el.asJsonObjectOrNull() ?: continue
            val mediaType = obj.str("media_type") ?: continue
            if (mediaType != "movie" && mediaType != "tv") continue
            val title = (obj.str("title") ?: obj.str("name")).orEmpty().trim()
            if (title.isBlank()) continue
            val date = obj.str("release_date") ?: obj.str("first_air_date")
            val year = date?.take(4)?.toIntOrNull()
            val poster = obj.str("poster_path")?.takeIf { it.startsWith("/") }?.let { "https://image.tmdb.org/t/p/w500$it" }
            val role = obj.str("character")?.takeIf { it.isNotBlank() } ?: "Cast"
            val vote = obj.get("vote_average")?.takeIf { !it.isJsonNull }?.asDouble
                ?.takeIf { it > 0.0 }?.let { String.format(Locale.US, "%.1f", it) }
            out.add(
                CastCredit(
                    title = title,
                    year = year,
                    type = if (mediaType == "tv") "Series" else "Movie",
                    role = role,
                    posterUrl = poster,
                    rating = vote
                )
            )
        }
        out
    }.getOrDefault(emptyList())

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
        val safeName = name.replace(Regex("""\s+"""), " ").trim()
        if (safeName.isBlank()) return emptyList()

        // Step 1: Fast entity search to resolve exact Wikidata Q-ID for the actor
        val searchUrl = "https://www.wikidata.org/w/api.php?action=wbsearchentities&search=${encode(safeName)}&language=en&format=json&limit=5"
        val searchJson = getJson(searchUrl, timeoutSec = 4L)?.asJsonObjectOrNull() ?: return emptyList()
        val hits = searchJson.getAsJsonArray("search") ?: return emptyList()
        val qId = hits.mapNotNull { it.asJsonObjectOrNull() }.firstOrNull { obj ->
            val desc = obj.str("description").orEmpty().lowercase(Locale.US)
            desc.contains("actor") || desc.contains("actress") || desc.contains("film") || desc.contains("director") || desc.contains("comedian")
        }?.str("id") ?: hits.firstOrNull()?.asJsonObjectOrNull()?.str("id") ?: return emptyList()

        if (!qId.matches(Regex("""Q\d+"""))) return emptyList()

        // Step 2: Direct indexed Q-ID query returning ALL movies & series (even without IMDb ID!)
        val sparql = """
            SELECT DISTINCT ?item ?itemLabel ?imdb ?finalYear ?isSeries WHERE {
              ?item wdt:P161 wd:$qId .
              OPTIONAL { ?item wdt:P345 ?imdb . }
              OPTIONAL { ?item wdt:P577 ?date . BIND(YEAR(?date) AS ?year) }
              OPTIONAL { ?item wdt:P580 ?start . BIND(YEAR(?start) AS ?sYear) }
              BIND(IF(EXISTS { ?item wdt:P31 wd:Q5398426 } || EXISTS { ?item wdt:P31 wd:Q581714 } || EXISTS { ?item wdt:P31 wd:Q117467246 }, "Series", "Movie") AS ?isSeries)
              BIND(COALESCE(?year, ?sYear) AS ?finalYear)
              FILTER(
                EXISTS { ?item wdt:P31 wd:Q11424 } ||
                EXISTS { ?item wdt:P31 wd:Q5398426 } ||
                EXISTS { ?item wdt:P31 wd:Q24856 } ||
                EXISTS { ?item wdt:P31 wd:Q581714 } ||
                EXISTS { ?item wdt:P31 wd:Q117467246 } ||
                EXISTS { ?item wdt:P31 wd:Q1259759 }
              )
              SERVICE wikibase:label { bd:serviceParam wikibase:language "en". }
            }
            ORDER BY DESC(?finalYear)
            LIMIT 200
        """.trimIndent()

        val url = "https://query.wikidata.org/sparql?format=json&query=${encode(sparql)}"
        val json = getJson(url, timeoutSec = 6L, accept = "application/sparql-results+json")
            ?.asJsonObjectOrNull() ?: return emptyList()
        val bindings = json.getAsJsonObject("results")?.getAsJsonArray("bindings") ?: return emptyList()

        val out = mutableListOf<CastCredit>()
        for (el in bindings) {
            val row = el.asJsonObjectOrNull() ?: continue
            val title = row.getAsJsonObject("itemLabel")?.str("value")?.trim() ?: continue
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
                    posterUrl = imdb?.let { "https://images.metahub.space/poster/medium/$it/img" },
                    imdbId = imdb
                )
            )
        }
        return out
    }

    /**
     * Fetches genuinely related movies or series matching the current title's genres & type
     * with unlimited pagination via Cinemeta's public zero-API-key catalog.
     */
    suspend fun fetchRelatedCatalogPage(
        title: String,
        type: String,
        tags: List<String>,
        page: Int
    ): List<MediaItem> = withContext(Dispatchers.IO) {
        val kind = if (isSeriesType(type)) "series" else "movie"
        val normSelf = normalizeKey(title)
        val cleanGenres = tags.map { it.trim() }
            .filter { it.length in 3..24 && !it.equals("All", true) }
            .distinct()
        val cinemetaGenres = setOf(
            "Action", "Adventure", "Animation", "Biography", "Comedy", "Crime",
            "Documentary", "Drama", "Family", "Fantasy", "History", "Horror",
            "Music", "Musical", "Mystery", "Romance", "Sci-Fi", "Science Fiction",
            "Sport", "Thriller", "War", "Western"
        )
        val mappedGenres = cleanGenres.mapNotNull { g ->
            when {
                g.equals("Science Fiction", true) -> "Sci-Fi"
                g.equals("SciFi", true) -> "Sci-Fi"
                else -> cinemetaGenres.firstOrNull { it.equals(g, ignoreCase = true) }
            }
        }.distinct()

        val skip = ((page - 1).coerceAtLeast(0)) * 20
        val targets = if (mappedGenres.isNotEmpty()) {
            // Cycle across title's genres so deep scrolling keeps delivering fresh related items
            val primary = mappedGenres[(page - 1).coerceAtLeast(0) % mappedGenres.size]
            val secondary = mappedGenres.getOrNull(page % mappedGenres.size)
            listOfNotNull(primary, secondary.takeIf { it != primary })
        } else {
            listOf("")
        }

        val collected = mutableListOf<MediaItem>()
        for (genre in targets) {
            val url = if (genre.isNotBlank()) {
                "https://v3-cinemeta.strem.io/catalog/$kind/top/genre=${encode(genre)}&skip=$skip.json"
            } else {
                "https://v3-cinemeta.strem.io/catalog/$kind/top/skip=$skip.json"
            }
            val metas = getJson(url, timeoutSec = 6L)?.asJsonObjectOrNull()?.getAsJsonArray("metas") ?: continue
            for (el in metas) {
                val obj = el.asJsonObjectOrNull() ?: continue
                val name = obj.str("name")?.takeIf { it.isNotBlank() } ?: continue
                if (normSelf.isNotBlank() && normalizeKey(name) == normSelf) continue
                val imdbId = obj.str("id")?.takeIf { it.isNotBlank() } ?: continue
                val poster = normalizeImageUrl(obj.str("poster"))
                    ?: "https://images.metahub.space/poster/medium/$imdbId/img"
                val bg = normalizeImageUrl(obj.str("background"))
                    ?: "https://images.metahub.space/background/medium/$imdbId/img"
                val year = obj.str("releaseInfo")?.let {
                    Regex("""(19|20)\d{2}""").find(it)?.value?.toIntOrNull()
                }
                val rating = obj.str("imdbRating")?.takeIf { it.isNotBlank() && it != "0" }
                val genres = obj.getAsJsonArray("genres")?.mapNotNull { it.asStringOrNull() }.orEmpty()
                collected.add(
                    MediaItem(
                        title = name,
                        url = "cinemeta://$kind/$imdbId",
                        providerName = "Related",
                        type = if (kind == "series") "Series" else "Movie",
                        posterUrl = poster,
                        backgroundUrl = bg,
                        year = year,
                        rating = rating,
                        plot = obj.str("description"),
                        tags = genres
                    )
                )
            }
        }
        collected.distinctBy { normalizeKey(it.title) }
    }

    /**
     * Fetches real TMDB ("The Movie Database") home rails using the user's TMDB API key
     * (v3 query key or v4 Read Access Bearer token configured in Settings → Home Screen).
     */
    suspend fun fetchTmdbHomeSections(tmdbApiKey: String): List<com.scold.app.data.model.HomeSection> =
        withContext(Dispatchers.IO) {
            val cleanKey = tmdbApiKey.trim()
            if (cleanKey.isBlank()) return@withContext emptyList()
            data class TmdbFeedSpec(val title: String, val path: String, val isSeries: Boolean)
            val specs = listOf(
                TmdbFeedSpec("Trending Movies", "/trending/movie/day", false),
                TmdbFeedSpec("Trending TV Shows", "/trending/tv/day", true),
                TmdbFeedSpec("Now Playing", "/movie/now_playing", false),
                TmdbFeedSpec("Top Rated Movies", "/movie/top_rated", false),
                TmdbFeedSpec("Popular Series", "/tv/popular", true),
                TmdbFeedSpec("Action Movies", "/discover/movie?with_genres=28", false),
                TmdbFeedSpec("Sci-Fi & Fantasy", "/discover/movie?with_genres=878", false),
                TmdbFeedSpec("Animation", "/discover/tv?with_genres=16", true)
            )
            coroutineScope {
                specs.map { spec ->
                    async(Dispatchers.IO) {
                        val items = fetchTmdbCatalogPage(
                            path = spec.path,
                            isSeries = spec.isSeries,
                            tmdbApiKey = cleanKey,
                            page = 1
                        )
                        if (items.isEmpty()) null
                        else com.scold.app.data.model.HomeSection(
                            title = spec.title,
                            providerName = com.scold.app.data.model.ScoldSettings.TMDB_SOURCE,
                            items = items,
                            feedName = spec.title,
                            feedData = "${if (spec.isSeries) "tv" else "movie"}|${spec.path}"
                        )
                    }
                }.mapNotNull { it.await() }
            }
        }

    private fun getTmdbJson(url: String, tmdbApiKey: String, timeoutSec: Long = 7L): JsonElement? {
        val isBearer = tmdbApiKey.length > 40 || tmdbApiKey.startsWith("eyJ")
        val finalUrl = if (isBearer) {
            url
        } else {
            val sep = if (url.contains('?')) '&' else '?'
            "$url${sep}api_key=${encode(tmdbApiKey)}"
        }
        return runCatching {
            val reqBuilder = Request.Builder()
                .url(finalUrl)
                .header("User-Agent", userAgent)
                .header("Accept", "application/json")
            if (isBearer) {
                reqBuilder.header("Authorization", "Bearer $tmdbApiKey")
            }
            client(timeoutSec).newCall(reqBuilder.build()).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val body = resp.body.string().takeIf { it.isNotBlank() } ?: return@use null
                JsonParser.parseString(body)
            }
        }.getOrNull()
    }

    suspend fun fetchTmdbCatalogPage(
        path: String,
        isSeries: Boolean,
        tmdbApiKey: String,
        page: Int = 1
    ): List<MediaItem> = withContext(Dispatchers.IO) {
        val cleanKey = tmdbApiKey.trim()
        if (cleanKey.isBlank()) return@withContext emptyList()
        val safePage = page.coerceAtLeast(1)
        val sep = if (path.contains('?')) '&' else '?'
        val regionPref = runCatching {
            com.scold.app.ScoldApp.instance.store.loadSettings().streamingPrefs.contentRegion
        }.getOrDefault("Auto")
        val regionParam = if (regionPref != "Auto" && regionPref != "GLOBAL" && !path.contains("region=")) {
            "&region=${encode(regionPref)}"
        } else ""
        val url = "https://api.themoviedb.org/3$path${sep}page=$safePage$regionParam"
        val results = getTmdbJson(url, cleanKey, timeoutSec = 7L)
            ?.asJsonObjectOrNull()
            ?.getAsJsonArray("results")
            ?: return@withContext emptyList()
        val kind = if (isSeries) "tv" else "movie"
        val out = mutableListOf<MediaItem>()
        for (el in results) {
            val obj = el.asJsonObjectOrNull() ?: continue
            val tmdbId = obj.get("id")?.asIntOrNull() ?: continue
            val title = (obj.str("title") ?: obj.str("name")).orEmpty().trim()
            if (title.isBlank()) continue
            val poster = obj.str("poster_path")?.takeIf { it.startsWith("/") }
                ?.let { "https://image.tmdb.org/t/p/w500$it" }
            val backdrop = obj.str("backdrop_path")?.takeIf { it.startsWith("/") }
                ?.let { "https://image.tmdb.org/t/p/w780$it" }
            val date = obj.str("release_date") ?: obj.str("first_air_date")
            val year = date?.take(4)?.toIntOrNull()
            val rating = obj.get("vote_average")?.asDoubleOrNull()
                ?.takeIf { it > 0.0 }
                ?.let { String.format(Locale.US, "%.1f", it) }
            out.add(
                MediaItem(
                    title = title,
                    url = "tmdb://$kind/$tmdbId",
                    providerName = com.scold.app.data.model.ScoldSettings.TMDB_SOURCE,
                    type = if (isSeries) "Series" else "Movie",
                    posterUrl = poster,
                    backgroundUrl = backdrop ?: poster,
                    year = year,
                    rating = rating,
                    plot = obj.str("overview")
                )
            )
        }
        out.distinctBy { it.id }
    }

    suspend fun createTmdbRequestToken(tmdbApiKey: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanKey = tmdbApiKey.trim()
            if (cleanKey.isBlank()) error("Enter your TMDB API key/token first to start browser sign-in.")
            val json = getTmdbJson("https://api.themoviedb.org/3/authentication/token/new", cleanKey, timeoutSec = 10L)
                ?.asJsonObjectOrNull()
                ?: error("Could not reach TMDB authentication endpoint.")
            if (json.get("success")?.asBoolean != true) {
                error(json.str("status_message") ?: "TMDB rejected the request token.")
            }
            json.str("request_token")?.takeIf { it.isNotBlank() }
                ?: error("TMDB returned an empty request token.")
        }
    }

    suspend fun exchangeTmdbSession(tmdbApiKey: String, requestToken: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanKey = tmdbApiKey.trim()
            val cleanToken = requestToken.trim()
            if (cleanKey.isBlank() || cleanToken.isBlank()) error("Missing TMDB API key or request token.")
            val isBearer = cleanKey.length > 40 || cleanKey.startsWith("eyJ")
            val url = if (isBearer) {
                "https://api.themoviedb.org/3/authentication/session/new"
            } else {
                "https://api.themoviedb.org/3/authentication/session/new?api_key=${encode(cleanKey)}"
            }
            val jsonType = with(okhttp3.MediaType.Companion) {
                "application/json; charset=utf-8".toMediaTypeOrNull()
            }
            val body = with(okhttp3.RequestBody.Companion) {
                """{"request_token":"$cleanToken"}""".toRequestBody(jsonType)
            }
            val req = Request.Builder()
                .url(url)
                .post(body)
                .apply {
                    if (isBearer) header("Authorization", "Bearer $cleanKey")
                    header("Accept", "application/json")
                }
                .build()
            val raw = clientProvider().newCall(req).execute().use { resp ->
                resp.body.string()
            }
            val json = JsonParser.parseString(raw).asJsonObjectOrNull()
                ?: error("Invalid response from TMDB.")
            if (json.get("success")?.asBoolean != true) {
                error(json.str("status_message") ?: "TMDB session authorization failed.")
            }
            json.str("session_id")?.takeIf { it.isNotBlank() }
                ?: error("TMDB did not return a session ID.")
        }
    }

    suspend fun fetchTmdbAccountName(tmdbApiKey: String, sessionId: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val cleanKey = tmdbApiKey.trim()
            val cleanSid = sessionId.trim()
            if (cleanKey.isBlank() || cleanSid.isBlank()) return@runCatching null
            val json = getTmdbJson(
                "https://api.themoviedb.org/3/account?session_id=${encode(cleanSid)}",
                cleanKey,
                timeoutSec = 8L
            )?.asJsonObjectOrNull() ?: return@runCatching null
            json.str("username")?.takeIf { it.isNotBlank() }
                ?: json.str("name")?.takeIf { it.isNotBlank() }
        }.getOrNull()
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
