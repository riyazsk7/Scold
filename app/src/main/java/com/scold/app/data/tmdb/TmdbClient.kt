package com.scold.app.data.tmdb

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit

data class TmdbGenre(
    val id: Int,
    val name: String
)

data class TmdbItem(
    val id: Int,
    val title: String,
    val overview: String,
    val posterUrl: String?,
    val backdropUrl: String?,
    val mediaType: String, // "movie" or "tv"
    val year: Int?,
    val rating: String?,
    val genreIds: List<Int> = emptyList()
)

data class TmdbSection(
    val title: String,
    val items: List<TmdbItem>
)

data class TmdbCatalogResult(
    val sections: List<TmdbSection>,
    val genres: List<TmdbGenre>
)

/**
 * Real TMDB (The Movie Database) v3 REST client used EXCLUSIVELY in DiscoverScreen.
 * Supports user-configured API keys (no hardcoded keys).
 */
class TmdbClient(
    private val clientProvider: () -> OkHttpClient
) {
    private class InvalidApiKeyException(message: String) : IllegalStateException(message)

    private val baseUrl = "https://api.themoviedb.org/3"
    private val posterBase = "https://image.tmdb.org/t/p/w500"
    private val backdropBase = "https://image.tmdb.org/t/p/w1280"

    @Volatile
    private var cachedKey: String = ""
    @Volatile
    private var cachedResult: TmdbCatalogResult? = null
    @Volatile
    private var cachedAtMs: Long = 0L
    private val cacheTtlMs = 10L * 60L * 1000L

    private fun safeFetch(block: () -> List<TmdbItem>): List<TmdbItem> = try {
        block()
    } catch (e: InvalidApiKeyException) {
        throw e
    } catch (_: Throwable) {
        emptyList()
    }

    suspend fun loadCatalog(
        apiKeyRaw: String,
        forceRefresh: Boolean = false
    ): Result<TmdbCatalogResult> = withContext(Dispatchers.IO) {
        runCatching {
            val apiKey = apiKeyRaw.trim()
            require(apiKey.isNotEmpty()) { "Enter your TMDB API key to load The Movie Database." }

            val now = System.currentTimeMillis()
            val prev = cachedResult
            if (!forceRefresh && cachedKey == apiKey && prev != null && now - cachedAtMs < cacheTtlMs) {
                return@runCatching prev
            }

            val result = coroutineScope {
                val trendingDef = async { safeFetch { fetchList("/trending/all/week", apiKey, "movie") } }
                val popularMoviesDef = async { safeFetch { fetchList("/movie/popular", apiKey, "movie") } }
                val topRatedMoviesDef = async { safeFetch { fetchList("/movie/top_rated", apiKey, "movie") } }
                val upcomingMoviesDef = async { safeFetch { fetchList("/movie/upcoming", apiKey, "movie") } }
                val popularTvDef = async { safeFetch { fetchList("/tv/popular", apiKey, "tv") } }
                val topRatedTvDef = async { safeFetch { fetchList("/tv/top_rated", apiKey, "tv") } }
                val animeDef = async {
                    safeFetch {
                        fetchList("/discover/tv", apiKey, "tv", mapOf("with_genres" to "16", "with_original_language" to "ja", "sort_by" to "popularity.desc"))
                    }
                }
                val genresDef = async { runCatching { fetchGenres(apiKey) }.getOrDefault(emptyList()) }

                val sections = buildList {
                    val trending = trendingDef.await()
                    if (trending.isNotEmpty()) add(TmdbSection("Trending This Week", trending))
                    val popMovies = popularMoviesDef.await()
                    if (popMovies.isNotEmpty()) add(TmdbSection("Popular Movies", popMovies))
                    val popTv = popularTvDef.await()
                    if (popTv.isNotEmpty()) add(TmdbSection("Popular TV Series", popTv))
                    val topMovies = topRatedMoviesDef.await()
                    if (topMovies.isNotEmpty()) add(TmdbSection("Top Rated Movies", topMovies))
                    val anime = animeDef.await()
                    if (anime.isNotEmpty()) add(TmdbSection("Popular Anime", anime))
                    val upcoming = upcomingMoviesDef.await()
                    if (upcoming.isNotEmpty()) add(TmdbSection("Coming Soon", upcoming))
                    val topTv = topRatedTvDef.await()
                    if (topTv.isNotEmpty()) add(TmdbSection("Top Rated TV", topTv))
                }
                val genres = genresDef.await()
                if (sections.isEmpty()) error("Could not reach TMDB or returned no catalog items.")
                TmdbCatalogResult(sections = sections, genres = genres)
            }

            cachedKey = apiKey
            cachedResult = result
            cachedAtMs = now
            result
        }
    }

    suspend fun discoverByGenre(
        apiKeyRaw: String,
        genreId: Int
    ): Result<List<TmdbItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val apiKey = apiKeyRaw.trim()
            require(apiKey.isNotEmpty()) { "TMDB API key is missing." }
            fetchList(
                path = "/discover/movie",
                apiKey = apiKey,
                fallbackMediaType = "movie",
                extraParams = mapOf("with_genres" to genreId.toString(), "sort_by" to "popularity.desc")
            )
        }
    }

    private fun buildUrl(path: String, apiKey: String, extraParams: Map<String, String> = emptyMap()): String {
        val params = linkedMapOf(
            "api_key" to apiKey,
            "language" to "en-US"
        )
        params.putAll(extraParams)
        val query = params.entries.joinToString("&") { (k, v) ->
            "${URLEncoder.encode(k, "UTF-8")}=${URLEncoder.encode(v, "UTF-8")}"
        }
        return "$baseUrl$path?$query"
    }

    private fun getJson(url: String): JSONObject {
        val client = clientProvider().newBuilder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
        val req = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .build()
        client.newCall(req).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            if (resp.code == 401) throw InvalidApiKeyException("Invalid TMDB API key (HTTP 401). Please verify your v3 key.")
            if (!resp.isSuccessful) error("TMDB error (HTTP ${resp.code})")
            return JSONObject(body)
        }
    }

    private fun fetchGenres(apiKey: String): List<TmdbGenre> {
        val root = getJson(buildUrl("/genre/movie/list", apiKey))
        val arr = root.optJSONArray("genres") ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optInt("id", -1)
                val name = obj.optString("name").trim()
                if (id > 0 && name.isNotEmpty()) add(TmdbGenre(id, name))
            }
        }
    }

    private fun fetchList(
        path: String,
        apiKey: String,
        fallbackMediaType: String,
        extraParams: Map<String, String> = emptyMap()
    ): List<TmdbItem> {
        val root = getJson(buildUrl(path, apiKey, extraParams))
        val arr = root.optJSONArray("results") ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val mediaType = obj.optString("media_type").ifBlank { fallbackMediaType }
                if (mediaType == "person") continue
                val id = obj.optInt("id", -1)
                val title = obj.optString("title").ifBlank { obj.optString("name") }.trim()
                if (id <= 0 || title.isEmpty()) continue
                val posterPath = obj.optString("poster_path").takeIf { it.isNotBlank() && it != "null" }
                val backdropPath = obj.optString("backdrop_path").takeIf { it.isNotBlank() && it != "null" }
                val dateRaw = obj.optString("release_date").ifBlank { obj.optString("first_air_date") }
                val year = dateRaw.take(4).toIntOrNull()
                val vote = obj.optDouble("vote_average", 0.0)
                val rating = if (vote > 0.0) String.format(Locale.US, "%.1f", vote).removeSuffix(".0") else null
                val genreArr = obj.optJSONArray("genre_ids")
                val genres = buildList {
                    if (genreArr != null) {
                        for (j in 0 until genreArr.length()) add(genreArr.optInt(j))
                    }
                }
                add(
                    TmdbItem(
                        id = id,
                        title = title,
                        overview = obj.optString("overview", "").trim(),
                        posterUrl = posterPath?.let { "$posterBase$it" },
                        backdropUrl = backdropPath?.let { "$backdropBase$it" },
                        mediaType = mediaType,
                        year = year,
                        rating = rating,
                        genreIds = genres
                    )
                )
            }
        }
    }
}
