package com.scold.app.data.provider

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URI
import java.util.concurrent.TimeUnit

data class Http403Diagnosis(
    val isRateLimitedOrCaptcha: Boolean = false,
    val isCloudflareChallenge: Boolean = false,
    val isHotlinkBlocked: Boolean = true,
    val humanReason: String = "Server blocked request (403)"
)

/**
 * Shared stream URL normalization, official Pixeldrain mirror resolution, and lightweight
 * HTTP 403 diagnosis used by both Video Player and Offline DownloadManager.
 */
object StreamUrlHelper {
    const val ALT_MEDIA_USER_AGENT = "VLC/3.0.20 LibVLC/3.0.20"

    private val pixeldrainHosts = listOf(
        "pixeldrain.com",
        "pixeldrain.net",
        "pixeldra.in",
        "pixeldrain.dev"
    )

    private val pixeldrainPageRegex =
        Regex("""^https?://(pixeldrain\.(?:com|dev|net)|pixeldra\.in)/u/([A-Za-z0-9_-]+)(?:[?#].*)?$""", RegexOption.IGNORE_CASE)

    private val pixeldrainApiRegex =
        Regex("""^https?://(pixeldrain\.(?:com|dev|net)|pixeldra\.in)/api/file/([A-Za-z0-9_-]+)(.*)$""", RegexOption.IGNORE_CASE)

    fun isStrictCdnHost(host: String): Boolean {
        val h = host.lowercase()
        return h.contains("pixeldrain.") ||
            h == "pixeldra.in" ||
            h.endsWith(".workers.dev") ||
            h.endsWith(".r2.dev") ||
            h.endsWith(".r2.cloudflarestorage.com") ||
            h.endsWith(".cloudflarestorage.com") ||
            h.endsWith(".amazonaws.com") ||
            h.endsWith(".backblazeb2.com") ||
            h.endsWith(".wasabisys.com") ||
            h.endsWith(".b-cdn.net") ||
            h.endsWith(".bunnycdn.com") ||
            h.endsWith(".googleapis.com") ||
            h.endsWith(".googleusercontent.com")
    }

    /**
     * Detects presigned object-storage links (Cloudflare R2, AWS S3, GCS, B2, etc.) where
     * extra Referer/Origin/Cookie/Authorization headers cause HTTP 401/403 signature failures.
     */
    fun isPresignedCloudStorageUrl(url: String): Boolean {
        val lower = url.lowercase()
        val host = runCatching { URI(url).host?.lowercase().orEmpty() }.getOrDefault("")
        val isCloudStorageHost = host.endsWith(".r2.cloudflarestorage.com") ||
            host.endsWith(".cloudflarestorage.com") ||
            host.endsWith(".amazonaws.com") ||
            host.endsWith(".storage.googleapis.com") ||
            host.endsWith(".backblazeb2.com") ||
            host.endsWith(".wasabisys.com")
        val hasSignatureQuery = lower.contains("x-amz-signature=") ||
            lower.contains("x-amz-algorithm=") ||
            lower.contains("x-amz-credential=") ||
            lower.contains("x-goog-signature=") ||
            lower.contains("signature=")
        return isCloudStorageHost || hasSignatureQuery
    }

    fun isPixeldrainUrl(url: String): Boolean {
        val host = runCatching { URI(url).host?.lowercase().orEmpty() }.getOrDefault("")
        return host.contains("pixeldrain.") || host == "pixeldra.in"
    }

    /**
     * Converts Pixeldrain web viewer links (`/u/{id}`) to direct media endpoints (`/api/file/{id}`).
     */
    fun normalizeStreamUrl(url: String): String {
        val trimmed = url.trim()
        val pageMatch = pixeldrainPageRegex.find(trimmed) ?: return trimmed
        val host = pageMatch.groupValues[1].lowercase()
        val fileId = pageMatch.groupValues[2]
        return "https://$host/api/file/$fileId"
    }

    /**
     * Returns official Pixeldrain mirror domain variants for `/api/file/{id}` URLs when a single
     * domain (e.g. `pixeldrain.dev`) returns HTTP 403 due to ISP/domain filtering.
     */
    fun getAlternateMirrorUrls(url: String): List<String> {
        val normalized = normalizeStreamUrl(url)
        val m = pixeldrainApiRegex.find(normalized) ?: return emptyList()
        val currentHost = m.groupValues[1].lowercase()
        val fileId = m.groupValues[2]
        val suffix = m.groupValues[3].removeSuffix("?download").removeSuffix("&download")
        return buildList {
            pixeldrainHosts.forEach { mirrorHost ->
                if (!mirrorHost.equals(currentHost, ignoreCase = true)) {
                    add("https://$mirrorHost/api/file/$fileId$suffix")
                }
            }
        }
    }

    /**
     * Performs a fast 1-byte Range probe on a failing HTTP 403 stream URL to distinguish
     * file-level rate-limits/captchas (Pixeldrain JSON) or Cloudflare challenges from
     * simple hotlink/header rejections — so playback can fail over instantly.
     */
    suspend fun diagnoseHttp403(
        baseClient: OkHttpClient,
        url: String,
        headers: Map<String, String>
    ): Http403Diagnosis = withContext(Dispatchers.IO) {
        val probeUrl = normalizeStreamUrl(url)
        runCatching {
            val client = baseClient.newBuilder()
                .connectTimeout(2500L, TimeUnit.MILLISECONDS)
                .readTimeout(2500L, TimeUnit.MILLISECONDS)
                .callTimeout(3500L, TimeUnit.MILLISECONDS)
                .followRedirects(true)
                .build()
            val reqBuilder = Request.Builder()
                .url(probeUrl)
                .header("Range", "bytes=0-0")
            headers.forEach { (k, v) ->
                if (k.isNotBlank() && v.isNotBlank()) reqBuilder.header(k, v)
            }
            client.newCall(reqBuilder.build()).execute().use { resp ->
                if (resp.isSuccessful || resp.code == 206) {
                    return@use Http403Diagnosis(
                        isHotlinkBlocked = true,
                        humanReason = "Retrying stream with compatible headers…"
                    )
                }
                val cfMitigated = resp.header("cf-mitigated")?.equals("challenge", ignoreCase = true) == true
                val server = resp.header("server")?.lowercase().orEmpty()
                val contentType = resp.header("content-type")?.lowercase().orEmpty()
                val bodyBytes = ByteArray(1536)
                val read = runCatching { resp.body.byteStream().read(bodyBytes) }.getOrDefault(0)
                val snippet = if (read > 0) String(bodyBytes, 0, read, Charsets.UTF_8) else ""

                // Pixeldrain JSON error responses
                if (contentType.contains("json") || snippet.trimStart().startsWith("{")) {
                    val json = runCatching { JSONObject(snippet) }.getOrNull()
                    val codeVal = json?.optString("value").orEmpty().lowercase()
                    val msg = json?.optString("message").orEmpty().trim()
                    if (codeVal.contains("rate_limit") ||
                        codeVal.contains("captcha") ||
                        codeVal.contains("bandwidth")
                    ) {
                        val reason = when {
                            isPixeldrainUrl(probeUrl) && msg.isNotBlank() ->
                                "Pixeldrain rate-limited this file (403): ${msg.take(90)}"
                            isPixeldrainUrl(probeUrl) ->
                                "Pixeldrain rate-limited this file (403) — switching server"
                            msg.isNotBlank() ->
                                "Server rate-limited this file (403): ${msg.take(90)}"
                            else -> "Server rate-limited this file (403)"
                        }
                        return@use Http403Diagnosis(
                            isRateLimitedOrCaptcha = true,
                            isHotlinkBlocked = false,
                            humanReason = reason
                        )
                    }
                    if (msg.isNotBlank()) {
                        return@use Http403Diagnosis(
                            isRateLimitedOrCaptcha = codeVal.contains("auth") || codeVal.contains("forbidden") || codeVal.contains("not_found"),
                            isHotlinkBlocked = false,
                            humanReason = "Server rejected request (${resp.code}): ${msg.take(90)}"
                        )
                    }
                }

                // Cloudflare challenge detection
                if (cfMitigated ||
                    (server.contains("cloudflare") &&
                        (snippet.contains("challenge-platform", true) ||
                            snippet.contains("Just a moment", true) ||
                            snippet.contains("cf_chl", true)))
                ) {
                    return@use Http403Diagnosis(
                        isCloudflareChallenge = true,
                        isHotlinkBlocked = false,
                        humanReason = "Cloudflare protection blocked direct player (403)"
                    )
                }

                // Presigned object storage (Cloudflare R2 / S3) expired, missing, or rate-limited
                if (resp.code in setOf(401, 404, 410, 429, 451)) {
                    return@use Http403Diagnosis(
                        isRateLimitedOrCaptcha = true,
                        isHotlinkBlocked = false,
                        humanReason = when (resp.code) {
                            401 -> if (isPresignedCloudStorageUrl(probeUrl)) "Stream link expired or unauthorized (401)" else "Server rejected request (401)"
                            404, 410 -> "Stream link expired or removed (${resp.code})"
                            429 -> "Server rate-limited this request (429)"
                            else -> "Stream blocked in this region (451)"
                        }
                    )
                }

                Http403Diagnosis(
                    isHotlinkBlocked = !isStrictCdnHost(runCatching { URI(probeUrl).host?.lowercase().orEmpty() }.getOrDefault("")),
                    humanReason = "Server blocked request (Response code: ${resp.code})"
                )
            }
        }.getOrDefault(Http403Diagnosis())
    }

    private val responseCodeRegex = Regex("""Response code:\s*(\d{3})""", RegexOption.IGNORE_CASE)

    fun extractHttpStatusCode(statusCode: Int?, errorMessage: String): Int? {
        if (statusCode != null && statusCode in 100..599) return statusCode
        return responseCodeRegex.find(errorMessage)?.groupValues?.getOrNull(1)?.toIntOrNull()
    }

    /**
     * HTTP codes that warrant clean fallback/server failover rather than stalling on a broken host.
     * Covers HTTP 500 (e.g. ts.fuckingfast.net), 502/503/504, 404/410 expired links, 429 rate-limits, etc.
     */
    fun shouldFailoverOnHttpStatus(code: Int?): Boolean {
        if (code == null) return false
        return code in 500..599 || code in setOf(400, 401, 403, 404, 408, 410, 429, 451)
    }

    fun isTransientServerError(code: Int?): Boolean {
        return code != null && code in setOf(500, 502, 503, 504)
    }

    /**
     * VOD streams (MP4/MKV/TS/HLS/DASH) should stay seekable even when ExoPlayer transiently
     * reports `isCurrentMediaItemSeekable == false`. Only block seeking on true live streams.
     */
    fun isSeekAllowed(
        isLiveType: Boolean,
        isCurrentMediaItemLive: Boolean,
        isCurrentMediaItemSeekable: Boolean
    ): Boolean {
        if (isLiveType) return false
        if (isCurrentMediaItemLive && !isCurrentMediaItemSeekable) return false
        return true
    }

    private val nonPlayableExtRegex = Regex(
        """\.(zip|rar|7z|tar|gz|bz2|xz|torrent|nzb|srt|ass|ssa|sub|idx|vtt|nfo|txt|pdf|jpg|jpeg|png|webp)$""",
        RegexOption.IGNORE_CASE
    )
    private val explicitEpisodeNumberRegex = Regex(
        """(\bS\d{1,2}\s*E\d{1,3}\b|\bEp(?:isode)?\.?\s*\d{1,3}\b|\bE\d{1,3}\b)""",
        RegexOption.IGNORE_CASE
    )
    private val seasonPackMarkerRegex = Regex(
        """(\bcomplete\s+season\b|\bseason\s+pack\b|\bfull\s+season\b|\ball\s+episodes\b|\bbatch\b|\bzip\s*pack\b|\bmulti[-.\s]*ep\b|\.(zip|rar|7z|tar)\b)""",
        RegexOption.IGNORE_CASE
    )
    private val resolutionTokenRegex = Regex("""\b(2160p|1440p|1080p|720p|480p|360p|4k|uhd)\b""", RegexOption.IGNORE_CASE)
    private val releaseDumpTagRegex = Regex(
        """\b(web[-.\s]?dl|webrip|bluray|blu[-.\s]?ray|bdrip|hdrip|remux|hdr10\+?|hdr|sdr|dv|dolby\s*vision|10[-.\s]?bit|8[-.\s]?bit|hevc|x265|x264|h\.?265|h\.?264|av1|ddp?\d(?:\.\d)?|atmos|eac3|ac3|aac|nf|amzn|atvp|dsnp|hmax|dual[-.\s]?audio|multi[-.\s]?audio|esub|msub|uncut|proper|repack)\b""",
        RegexOption.IGNORE_CASE
    )
    private val seasonHeaderOnlyRegex = Regex("""^\s*S\d{1,2}\s*[-–—:]\s*.+""", RegexOption.IGNORE_CASE)

    /**
     * Filters out non-playable episode rows such as `.zip`/`.rar` archives, season packs,
     * and raw release-dump entries (e.g. `S01 - Dark S01 2160p NF WEB-DL SDR 10bit HEVC`)
     * while keeping real playable episodes intact.
     */
    fun isPlayableEpisode(ep: com.scold.app.data.model.EpisodeItem): Boolean {
        val data = ep.data.trim()
        if (data.isBlank()) return false
        val pathOnly = data.substringBefore('?').substringBefore('#').trim()
        if (nonPlayableExtRegex.containsMatchIn(pathOnly)) return false
        val name = ep.name.trim()
        if (name.isBlank()) return true
        val hasExplicitEpInName = explicitEpisodeNumberRegex.containsMatchIn(name)
        if (!hasExplicitEpInName && seasonPackMarkerRegex.containsMatchIn(name)) return false
        if (!hasExplicitEpInName) {
            val hasRes = resolutionTokenRegex.containsMatchIn(name)
            val tagCount = releaseDumpTagRegex.findAll(name).map { it.value.lowercase() }.distinct().count()
            if (hasRes && tagCount >= 2) return false
            if (seasonHeaderOnlyRegex.containsMatchIn(name) && (hasRes || tagCount >= 2)) return false
            if (name.endsWith("...", ignoreCase = false) && hasRes && tagCount >= 1) return false
        }
        return true
    }

    private val EPHEMERAL_QUERY_PARAMS = setOf(
        "token", "t", "exp", "expires", "expiry", "sig", "signature", "hash",
        "hmac", "auth", "md5", "ts", "timestamp", "st", "e", "s", "k", "nonce",
        "x-amz-signature", "x-amz-date", "x-amz-credential", "x-amz-security-token"
    )

    /**
     * Canonical key for deduplicating stream entries across reloads/providers.
     * Collapses identical server entries (e.g. "Vidtube DUB 480p") that only differ by
     * ephemeral CDN signature/expiry query tokens while preserving genuinely distinct
     * servers, qualities, or media IDs.
     */
    fun canonicalDedupeKey(stream: com.scold.app.data.model.StreamSource): String {
        val rawUrl = stream.url.trim().trimEnd('/')
        val nameNorm = stream.name.trim().lowercase().replace(Regex("\\s+"), " ")
        val srcNorm = stream.source.trim().lowercase().replace(Regex("\\s+"), " ")
        val qNorm = stream.qualityLabel.trim().lowercase().replace(Regex("\\s+"), " ")
        val uri = runCatching { URI(rawUrl) }.getOrNull()
        if (uri == null || uri.host.isNullOrBlank()) {
            return "$nameNorm|$srcNorm|$qNorm|$rawUrl"
        }
        val host = uri.host.lowercase()
        val path = uri.rawPath.orEmpty().trimEnd('/')
        val stableQuery = uri.rawQuery.orEmpty()
            .split('&')
            .filter { it.isNotBlank() }
            .map { part ->
                val key = part.substringBefore('=').lowercase()
                key to part
            }
            .filterNot { (k, _) -> k in EPHEMERAL_QUERY_PARAMS }
            .sortedBy { it.first }
            .joinToString("&") { it.second }
        val urlSig = if (stableQuery.isNotEmpty()) "$host$path?$stableQuery" else "$host$path"
        return "$nameNorm|$srcNorm|$qNorm|$urlSig"
    }

    fun dedupeStreams(streams: List<com.scold.app.data.model.StreamSource>): List<com.scold.app.data.model.StreamSource> {
        val seenKeys = HashSet<String>(streams.size)
        val seenUrls = HashSet<String>(streams.size)
        val result = ArrayList<com.scold.app.data.model.StreamSource>(streams.size)
        for (s in streams) {
            val cleanUrl = s.url.trim().trimEnd('/')
            if (cleanUrl.isBlank()) continue
            val key = canonicalDedupeKey(s)
            if (seenUrls.add(cleanUrl) && seenKeys.add(key)) {
                result.add(s)
            }
        }
        return result
    }

    private val duplicateEpPattern = Regex("""^\s*s\d+\s*[-_.\s]*e\d+\s*$""", RegexOption.IGNORE_CASE)
    private val plainEpPattern = Regex("""^\s*(?:ep(?:isode)?)\s*\d+\s*$""", RegexOption.IGNORE_CASE)
    private val leadingEpPrefixPattern = Regex("""^\s*(?:s\d+\s*[-_.\s]*e\d+|ep(?:isode)?\s*\d+)\s*[-:•·|]+\s*""", RegexOption.IGNORE_CASE)

    /**
     * Formats Up Next / Episode labels cleanly without duplicating "S1 E3 • S1E3" or "S1 E2 • S1 E2 · Title".
     */
    fun formatEpisodeDisplay(season: Int?, episode: Int?, rawName: String?): Pair<String, String?> {
        val code = when {
            season != null && episode != null -> "S$season E$episode"
            episode != null -> "Episode $episode"
            else -> ""
        }
        val cleaned = rawName.orEmpty().trim()
            .replace(leadingEpPrefixPattern, "")
            .trim()
        val isDuplicateName = cleaned.isBlank() ||
            duplicateEpPattern.matches(cleaned) ||
            (episode != null && plainEpPattern.matches(cleaned)) ||
            cleaned.equals(code, ignoreCase = true)
        return if (code.isNotBlank()) {
            code to cleaned.takeUnless { isDuplicateName }
        } else {
            cleaned.ifBlank { "Next Episode" } to null
        }
    }

    /**
     * Advanced anti-buffering stream scorer used by Auto (Recommended) quality selection
     * and the buffering stall watchdog. Excludes failed/buffering streams first, favors
     * fast reliable CDNs and adaptive HLS/DASH, respects preferred quality/data-saver,
     * and avoids oversized remux files that stall on typical connections.
     */
    fun pickBestAutoStreamIndex(
        streams: List<com.scold.app.data.model.StreamSource>,
        preferredQuality: String = "1080p",
        onWifi: Boolean = true,
        dataSaverMode: Boolean = false,
        failedUrls: Set<String> = emptySet(),
        bufferingUrls: Set<String> = emptySet(),
        excludeIndex: Int = -1
    ): Int? {
        if (streams.isEmpty()) return null
        val failedHosts = failedUrls.mapNotNull { runCatching { URI(it).host?.lowercase() }.getOrNull() }.toSet()
        val bufferingHosts = bufferingUrls.mapNotNull { runCatching { URI(it).host?.lowercase() }.getOrNull() }.toSet()

        val targetHeight = when {
            dataSaverMode && !onWifi -> 480
            dataSaverMode -> 720
            preferredQuality.contains("4K", ignoreCase = true) || preferredQuality.contains("2160") -> 2160
            preferredQuality.contains("1440") || preferredQuality.contains("2K", ignoreCase = true) -> 1440
            preferredQuality.contains("1080") -> 1080
            preferredQuality.contains("720") -> 720
            preferredQuality.contains("480") -> 480
            else -> if (onWifi) 1080 else 720
        }

        val maxHealthySizeMb = when {
            dataSaverMode && !onWifi -> 1200L
            !onWifi -> 3200L
            targetHeight >= 2160 -> 14000L
            else -> 6500L
        }

        fun sizeMbOf(s: com.scold.app.data.model.StreamSource): Long {
            if (s.sizeBytes > 0L) return s.sizeBytes / (1024L * 1024L)
            val label = s.sizeLabel?.takeIf { it.isNotBlank() } ?: return -1L
            val m = Regex("""(\d+(?:\.\d+)?)\s*(GB|MB|KB)""", RegexOption.IGNORE_CASE).find(label) ?: return -1L
            val v = m.groupValues[1].toDoubleOrNull() ?: return -1L
            return when (m.groupValues[2].uppercase()) {
                "GB" -> (v * 1024.0).toLong()
                "MB" -> v.toLong()
                else -> (v / 1024.0).toLong()
            }
        }

        fun scoreStream(idx: Int, s: com.scold.app.data.model.StreamSource): Int {
            val url = s.url
            val host = runCatching { URI(url).host?.lowercase().orEmpty() }.getOrDefault("")
            val meta = "${s.name} ${s.source} $host".lowercase()
            var score = 0

            if (idx == excludeIndex) score -= 2000
            if (url in failedUrls) score -= 10000
            if (url in bufferingUrls) score -= 5000
            if (host.isNotBlank() && host in failedHosts) score -= 600
            if (host.isNotBlank() && host in bufferingHosts) score -= 350

            val q = if (s.quality > 0) s.quality else when (s.qualityLabel) {
                "4K" -> 2160
                "1440p" -> 1440
                "1080p" -> 1080
                "720p" -> 720
                "480p" -> 480
                "360p" -> 360
                else -> 1080
            }
            score += when {
                q == targetHeight -> 420
                q == 1080 && targetHeight >= 1080 -> 390
                q == 720 && targetHeight >= 720 -> 310
                q > targetHeight && !onWifi -> 120
                q > targetHeight && onWifi -> 320
                q >= 480 -> 180
                else -> 80
            }

            if (s.isM3u8) score += 160
            else if (s.isDash) score += 140

            when {
                meta.contains("10gbps") || meta.contains("fsl") -> score += 140
                meta.contains("r2.cloudflarestorage") || meta.contains("r2.dev") || meta.contains("workers.dev") -> score += 130
                meta.contains("mgt") || meta.contains("gofile") -> score += 120
                meta.contains("buzz") || meta.contains("bunny") || meta.contains("b-cdn") -> score += 110
                meta.contains("pixeldrain") || meta.contains("pixeldra.in") -> score += 95
                meta.contains("gdflix") || meta.contains("gdtot") -> score += 70
                meta.contains("streamtape") || meta.contains("dood") -> score -= 40
            }

            if (meta.contains("h264") || meta.contains("x264") || meta.contains("h.264")) score += 45
            else if (meta.contains("hevc") || meta.contains("h265") || meta.contains("x265") || meta.contains("h.265")) score += 35

            val mb = sizeMbOf(s)
            if (mb > 0L) {
                score += when {
                    mb <= maxHealthySizeMb -> 75
                    mb <= maxHealthySizeMb * 2 -> -90
                    else -> -260
                }
            }

            return score
        }

        val candidates = streams.indices
        val healthy = candidates.filter { idx ->
            idx != excludeIndex && streams[idx].url !in failedUrls && streams[idx].url !in bufferingUrls
        }
        val pool = healthy.ifEmpty {
            candidates.filter { idx -> idx != excludeIndex && streams[idx].url !in failedUrls }
        }.ifEmpty {
            candidates.filter { idx -> streams[idx].url !in failedUrls }
        }.ifEmpty {
            candidates
        }
        return pool.maxByOrNull { idx -> scoreStream(idx, streams[idx]) }
    }

    /**
     * Request/response headers that must never be forwarded verbatim from plugin/provider maps
     * because OkHttp/Media3 manages framing, compression, and byte-range seeking itself.
     * Forwarding a hardcoded `Range: bytes=0-` header forces servers to restart from 0:00 on every seek.
     */
    val BLOCKED_STREAM_HEADERS: Set<String> = setOf(
        "host",
        "content-length",
        "connection",
        "transfer-encoding",
        "accept-encoding",
        "range",
        "if-range",
        "content-range",
        "accept-ranges",
        "if-match",
        "if-none-match",
        "if-modified-since"
    )

    fun sanitizeStreamHeaders(input: Map<String, String>): Map<String, String> {
        val seen = mutableSetOf<String>()
        val out = linkedMapOf<String, String>()
        input.forEach { (k, v) ->
            val key = k.trim()
            val low = key.lowercase(java.util.Locale.US)
            val value = v.replace("\r", "").replace("\n", "").trim()
            if (key.isNotEmpty() && value.isNotEmpty() && low !in BLOCKED_STREAM_HEADERS && seen.add(low)) {
                out[key] = value
            }
        }
        return out
    }

    fun isHlsStreamUrl(url: String, isM3u8Hint: Boolean = false): Boolean {
        if (isM3u8Hint) return true
        val lower = url.lowercase(java.util.Locale.US)
        return lower.contains(".m3u8") ||
            lower.contains("format=hls") ||
            lower.contains("type=hls") ||
            lower.contains("format=m3u8") ||
            lower.contains("ext=m3u8") ||
            lower.contains("application/vnd.apple.mpegurl") ||
            lower.contains("application/x-mpegurl")
    }

    fun isDashStreamUrl(url: String, isDashHint: Boolean = false): Boolean {
        if (isDashHint) return true
        val lower = url.lowercase(java.util.Locale.US)
        return lower.contains(".mpd") ||
            lower.contains("format=dash") ||
            lower.contains("type=dash") ||
            lower.contains("application/dash+xml")
    }

    fun isAdaptiveStreamUrl(
        url: String,
        isM3u8Hint: Boolean = false,
        isDashHint: Boolean = false
    ): Boolean = isHlsStreamUrl(url, isM3u8Hint) || isDashStreamUrl(url, isDashHint)

    /**
     * Checks whether a progressive video HTTP response honors byte-range seeking.
     * Adaptive playlists (HLS/DASH) seek by segment URL, and some CDNs/proxies send
     * `Accept-Ranges: none` on the initial GET (`position == 0`) while still honoring
     * byte-range seeks (`Range: bytes=N-`). Therefore, only real non-zero seek responses
     * missing `Content-Range` on non-adaptive media are rejected.
     */
    fun isRangeResponseSeekable(
        requestStartPosition: Long,
        responseHeaders: Map<String, List<String>>,
        isAdaptiveStream: Boolean
    ): Boolean {
        if (isAdaptiveStream) return true
        if (responseHeaders.isEmpty()) return true
        val contentType = responseHeaders.entries
            .firstOrNull { it.key.equals("content-type", ignoreCase = true) }
            ?.value
            ?.firstOrNull()
            ?.trim()
            ?.lowercase(java.util.Locale.US)
            .orEmpty()
        if (contentType.contains("mpegurl") ||
            contentType.contains("m3u8") ||
            contentType.contains("dash+xml") ||
            contentType.contains("text/plain")
        ) {
            return true
        }
        if (requestStartPosition > 0L) {
            val contentRange = responseHeaders.entries
                .firstOrNull { it.key.equals("content-range", ignoreCase = true) }
                ?.value
                ?.firstOrNull()
                ?.trim()
            if (contentRange.isNullOrBlank()) return false
        }
        return true
    }
}


