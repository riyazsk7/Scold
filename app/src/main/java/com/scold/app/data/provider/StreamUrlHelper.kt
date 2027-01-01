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
}

