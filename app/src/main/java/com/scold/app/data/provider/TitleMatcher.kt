package com.scold.app.data.provider

import com.scold.app.data.model.MediaItem
import java.util.Locale
import kotlin.math.abs

/**
 * Strict, deterministic movie/series matcher used when switching providers from Details,
 * opening related/Movie Database titles, or resolving cast filmography credits.
 *
 * Never falls back to an unrelated search hit: if no candidate meets [MIN_MATCH_SCORE],
 * returns null so the caller can clearly inform the user instead of opening a wrong movie.
 */
object TitleMatcher {
    const val MIN_MATCH_SCORE = 85

    private val NOISE_REGEX = Regex(
        """(?i)\[[^\]]*\]|\((?:19|20)\d{2}\)|\b(?:4k|2160p|1080p|720p|480p|360p|uhd|fhd|hdrip|web-?dl|webrip|bluray|blu-ray|bdrip|brrip|dual\s*audio|multi\s*audio|hindi|english|tamil|telugu|malayalam|kannada|bengali|dubbed|subbed|esub|msub|imax|uncut|unrated|extended|remastered|repack|proper|hdts|hdtc|telesync|cam|nf|amzn|dsnp|hmax|season\s*\d+|s\d{1,2})\b"""
    )
    private val NON_ALNUM_REGEX = Regex("""[^a-z0-9]+""")
    private val LEADING_ARTICLE_REGEX = Regex("""^(?:the|a|an)\s+""")

    fun cleanTitle(raw: String): String =
        raw.replace(NOISE_REGEX, " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
            .trim('-', ':', '|', '–', '—')
            .trim()

    fun normalize(raw: String): String =
        cleanTitle(raw)
            .lowercase(Locale.US)
            .replace(NON_ALNUM_REGEX, "")

    private fun stripArticle(raw: String): String =
        cleanTitle(raw)
            .lowercase(Locale.US)
            .replace(LEADING_ARTICLE_REGEX, "")
            .replace(NON_ALNUM_REGEX, "")

    private fun tokenize(raw: String): List<String> =
        cleanTitle(raw)
            .lowercase(Locale.US)
            .split(NON_ALNUM_REGEX)
            .filter { it.isNotBlank() }

    fun isSeriesLike(type: String): Boolean {
        val low = type.lowercase(Locale.US)
        return low.contains("series") || low.contains("tv") ||
            low.contains("anime") || low.contains("drama") || low.contains("ova")
    }

    fun scoreCandidate(
        targetTitle: String,
        candidateTitle: String,
        targetYear: Int? = null,
        candidateYear: Int? = null,
        targetType: String = "",
        candidateType: String = ""
    ): Int {
        val normTarget = normalize(targetTitle)
        val normCand = normalize(candidateTitle)
        if (normTarget.isEmpty() || normCand.isEmpty()) return Int.MIN_VALUE

        val noArtTarget = stripArticle(targetTitle)
        val noArtCand = stripArticle(candidateTitle)
        val targetTokens = tokenize(targetTitle)
        val candTokens = tokenize(candidateTitle)

        var score = when {
            normCand == normTarget -> 110
            noArtTarget.isNotEmpty() && noArtCand == noArtTarget -> 102
            targetTokens.isNotEmpty() && candTokens.isNotEmpty() && targetTokens == candTokens -> 100
            else -> {
                val intersection = targetTokens.toSet().intersect(candTokens.toSet()).size
                val union = targetTokens.toSet().union(candTokens.toSet()).size.coerceAtLeast(1)
                val jaccard = intersection.toFloat() / union.toFloat()
                val rawCandLower = candidateTitle.lowercase(Locale.US)
                val cleanTargetLower = cleanTitle(targetTitle).lowercase(Locale.US)
                val isExactSubtitlePrefix = cleanTargetLower.length >= 4 &&
                    (rawCandLower.startsWith("$cleanTargetLower:") ||
                        rawCandLower.startsWith("$cleanTargetLower -") ||
                        rawCandLower.startsWith("$cleanTargetLower –"))
                when {
                    // Reject short titles matching wildly different movies (e.g. "Dark" vs "Dark Shadows")
                    isExactSubtitlePrefix && jaccard >= 0.55f -> 75 + (jaccard * 20).toInt()
                    jaccard >= 0.85f -> 80 + (jaccard * 15).toInt()
                    jaccard >= 0.70f -> 60
                    else -> -100
                }
            }
        }

        if (targetYear != null && candidateYear != null) {
            val diff = abs(targetYear - candidateYear)
            score += when {
                diff == 0 -> 35
                diff == 1 -> 15
                diff == 2 -> 0
                else -> -60
            }
        }

        if (targetType.isNotBlank() && candidateType.isNotBlank()) {
            score += if (isSeriesLike(targetType) == isSeriesLike(candidateType)) 18 else -35
        }

        return score
    }

    fun findBestMatch(
        candidates: List<MediaItem>,
        targetTitle: String,
        targetYear: Int? = null,
        targetType: String = "",
        minScore: Int = MIN_MATCH_SCORE
    ): MediaItem? {
        if (candidates.isEmpty() || targetTitle.isBlank()) return null
        val scored = candidates.mapNotNull { item ->
            val s = scoreCandidate(
                targetTitle = targetTitle,
                candidateTitle = item.title,
                targetYear = targetYear,
                candidateYear = item.year,
                targetType = targetType,
                candidateType = item.type
            )
            if (s >= minScore) item to s else null
        }
        return scored.maxByOrNull { it.second }?.first
    }
}
