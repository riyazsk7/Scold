package com.scold.app.data.download

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.scold.app.data.model.DownloadItem
import com.scold.app.data.model.DownloadStatus
import com.scold.app.data.model.MediaDetails
import com.scold.app.data.model.EpisodeItem
import com.scold.app.data.model.StreamSource
import com.scold.app.data.store.ScoldStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlin.coroutines.coroutineContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.net.URI
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

/**
 * Background offline video downloader for Scold.
 * Supports:
 * - Direct HTTP video streams (MP4/MKV/WebM) with forwarded headers & HTTP Range resume
 * - HLS `.m3u8` streams (picks best variant playlist, downloads segments locally, writes local `.m3u8`)
 * - Wi-Fi-only guard, pause/resume/cancel/delete, and live progress/speed updates
 */
class DownloadManager(
    private val context: Context,
    private val store: ScoldStore,
    private val clientProvider: () -> OkHttpClient,
    private val fallbackClientProvider: () -> OkHttpClient = clientProvider,
    private val userAgentProvider: () -> String = { com.scold.app.data.model.ScoldSettings.DEFAULT_USER_AGENT }
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val downloadsRoot = File(context.filesDir, "scold_downloads").apply { mkdirs() }
    private val activeJobs = ConcurrentHashMap<String, Job>()

    private val _downloads = MutableStateFlow(
        store.loadDownloads().map { item ->
            if (item.status == DownloadStatus.DOWNLOADING || item.status == DownloadStatus.QUEUED) {
                item.copy(status = DownloadStatus.PAUSED, speedBytesPerSec = 0L)
            } else item
        }
    )
    val downloads: StateFlow<List<DownloadItem>> = _downloads.asStateFlow()

    fun isOnWifi(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }

    fun enqueue(
        details: MediaDetails,
        stream: StreamSource,
        episode: EpisodeItem? = null,
        wifiOnly: Boolean = true
    ): Result<DownloadItem> {
        if (wifiOnly && !isOnWifi()) {
            return Result.failure(IllegalStateException("Wi-Fi only downloads enabled. Switch network or change in Settings."))
        }
        val epData = episode?.data ?: details.movieDataUrl.orEmpty()
        val rawId = "${details.providerName}_${details.title}_${episode?.season ?: 0}_${episode?.episode ?: 0}_${stream.url}"
        val shortHash = MessageDigest.getInstance("SHA-256")
            .digest(rawId.toByteArray(Charsets.UTF_8))
            .take(8)
            .joinToString("") { "%02x".format(it) }
        val safePrefix = "${details.providerName}_${details.title}_${episode?.season ?: 0}_${episode?.episode ?: 0}"
            .replace(Regex("[^a-zA-Z0-9._-]"), "_")
            .take(64)
            .trim('_')
        val id = "${safePrefix}_$shortHash"
        val subtitle = if (episode != null) "S${episode.season} E${episode.episode} • ${episode.name}" else ""

        val item = DownloadItem(
            id = id,
            mediaId = "${details.providerName}::${details.url}",
            title = details.title,
            subtitle = subtitle,
            mediaUrl = details.url,
            providerName = details.providerName,
            posterUrl = details.posterUrl,
            backgroundUrl = details.backgroundUrl,
            type = details.type,
            episodeData = epData,
            season = episode?.season,
            episode = episode?.episode,
            streamUrl = stream.url,
            streamName = stream.name,
            qualityLabel = stream.qualityLabel,
            referer = stream.referer,
            headers = stream.headers,
            isM3u8 = stream.isM3u8 || stream.url.contains(".m3u8", ignoreCase = true),
            status = DownloadStatus.QUEUED
        )

        upsert(item)
        startJob(item.id)
        return Result.success(item)
    }

    fun pause(id: String) {
        activeJobs.remove(id)?.cancel()
        update(id) { it.copy(status = DownloadStatus.PAUSED, speedBytesPerSec = 0L) }
        DownloadForegroundService.syncServiceState(context, _downloads.value)
    }

    fun resume(id: String, wifiOnly: Boolean = true): Result<Unit> {
        if (wifiOnly && !isOnWifi()) {
            return Result.failure(IllegalStateException("Wi-Fi only downloads enabled."))
        }
        val item = _downloads.value.firstOrNull { it.id == id }
            ?: return Result.failure(IllegalArgumentException("Download not found"))
        if (item.status == DownloadStatus.COMPLETED &&
            item.localPath.isNotBlank() &&
            File(item.localPath).exists()
        ) return Result.success(Unit)
        update(id) { it.copy(status = DownloadStatus.QUEUED, errorMessage = null) }
        startJob(id)
        return Result.success(Unit)
    }

    fun delete(id: String) {
        activeJobs.remove(id)?.cancel()
        val item = _downloads.value.firstOrNull { it.id == id }
        if (item != null && item.localPath.isNotBlank()) {
            val f = File(item.localPath)
            runCatching {
                if (f.parentFile?.name?.startsWith("hls_") == true) {
                    f.parentFile?.deleteRecursively()
                } else {
                    f.delete()
                }
            }
        }
        runCatching { File(downloadsRoot, "$id.mp4").delete() }
        runCatching { File(downloadsRoot, "hls_$id").deleteRecursively() }
        _downloads.update { current ->
            val remaining = current.filterNot { it.id == id }
            store.saveDownloads(remaining)
            remaining
        }
        DownloadForegroundService.syncServiceState(context, _downloads.value)
    }

    fun clearAll() {
        activeJobs.values.forEach { it.cancel() }
        activeJobs.clear()
        runCatching { downloadsRoot.deleteRecursively(); downloadsRoot.mkdirs() }
        _downloads.value = emptyList()
        store.saveDownloads(emptyList())
        DownloadForegroundService.syncServiceState(context, emptyList())
    }

    fun getTotalStorageBytes(): Long = runCatching {
        downloadsRoot.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }.getOrDefault(0L)

    private fun maxConcurrent(): Int = runCatching {
        store.loadSettings().streamingPrefs.maxConcurrentDownloads.coerceIn(1, 4)
    }.getOrDefault(2)

    private fun pumpQueue() {
        val limit = maxConcurrent()
        if (activeJobs.size >= limit) return
        val nextQueued = _downloads.value
            .filter { it.status == DownloadStatus.QUEUED && !activeJobs.containsKey(it.id) }
            .sortedBy { it.createdAt }
            .take((limit - activeJobs.size).coerceAtLeast(0))
        nextQueued.forEach { startJob(it.id) }
    }

    private fun startJob(id: String) {
        if (activeJobs.size >= maxConcurrent() && !activeJobs.containsKey(id)) {
            update(id) { if (it.status == DownloadStatus.COMPLETED) it else it.copy(status = DownloadStatus.QUEUED) }
            DownloadForegroundService.syncServiceState(context, _downloads.value)
            return
        }
        activeJobs.remove(id)?.cancel()
        lateinit var job: Job
        job = scope.launch {
            val item = _downloads.value.firstOrNull { it.id == id } ?: return@launch
            try {
                update(id) { it.copy(status = DownloadStatus.DOWNLOADING, errorMessage = null) }
                DownloadForegroundService.syncServiceState(context, _downloads.value)
                if (item.isM3u8) {
                    downloadHls(item)
                } else {
                    downloadDirect(item)
                }
                _downloads.value.firstOrNull { it.id == id && it.status == DownloadStatus.COMPLETED }?.let { done ->
                    DownloadForegroundService.notifyDownloadFinished(context, done, success = true)
                }
            } catch (_: CancellationException) {
                // Paused or deleted
            } catch (err: Throwable) {
                update(id) { current ->
                    if (current.status == DownloadStatus.PAUSED || current.status == DownloadStatus.COMPLETED) {
                        current
                    } else {
                        current.copy(
                            status = DownloadStatus.FAILED,
                            speedBytesPerSec = 0L,
                            errorMessage = err.message ?: "Download failed"
                        )
                    }
                }
                _downloads.value.firstOrNull { it.id == id && it.status == DownloadStatus.FAILED }?.let { failed ->
                    DownloadForegroundService.notifyDownloadFinished(context, failed, success = false)
                }
            } finally {
                activeJobs.remove(id, job)
                DownloadForegroundService.syncServiceState(context, _downloads.value)
                pumpQueue()
            }
        }
        activeJobs[id] = job
    }

    private fun buildRequest(
        url: String,
        item: DownloadItem,
        rangeStart: Long = 0L,
        includeOrigin: Boolean = true,
        includeReferer: Boolean = true,
        overrideUserAgent: String? = null
    ): Request {
        val blocked = setOf("host", "content-length", "connection", "transfer-encoding", "accept-encoding")
        val headers = linkedMapOf<String, String>()
        item.headers.forEach { (k, v) ->
            val key = k.trim()
            val value = v.replace("\r", "").replace("\n", "").trim()
            val lower = key.lowercase()
            if (key.isEmpty() || value.isEmpty() || lower in blocked) return@forEach
            if (!includeReferer && lower == "referer") return@forEach
            if (!includeOrigin && lower == "origin") return@forEach
            if (overrideUserAgent != null && lower == "user-agent") return@forEach
            val existingKey = headers.keys.firstOrNull { it.equals(key, ignoreCase = true) }
            if (existingKey != null) headers.remove(existingKey)
            headers[key] = value
        }
        if (includeReferer && item.referer.isNotBlank() &&
            headers.keys.none { it.equals("Referer", ignoreCase = true) }
        ) {
            headers["Referer"] = item.referer.replace("\r", "").replace("\n", "").trim()
        }
        if (includeOrigin && headers.keys.none { it.equals("Origin", ignoreCase = true) }) {
            val ref = headers.entries.firstOrNull { it.key.equals("Referer", ignoreCase = true) }?.value
            if (!ref.isNullOrBlank()) {
                runCatching {
                    val uri = URI(ref)
                    if (uri.scheme != null && uri.host != null) {
                        val defaultPort = when (uri.scheme.lowercase()) {
                            "http" -> 80
                            "https" -> 443
                            else -> -1
                        }
                        val portPart = if (uri.port != -1 && uri.port != defaultPort) ":${uri.port}" else ""
                        headers["Origin"] = "${uri.scheme}://${uri.host}$portPart"
                    }
                }
            }
        }
        if (overrideUserAgent != null) {
            headers["User-Agent"] = overrideUserAgent
        } else if (headers.keys.none { it.equals("User-Agent", ignoreCase = true) }) {
            headers["User-Agent"] = userAgentProvider()
                .ifBlank { com.scold.app.data.model.ScoldSettings.DEFAULT_USER_AGENT }
        }
        if (headers.keys.none { it.equals("Accept", ignoreCase = true) }) {
            headers["Accept"] = "*/*"
        }

        val b = Request.Builder().url(url)
        headers.forEach { (k, v) -> b.header(k, v) }
        if (rangeStart > 0L) {
            b.header("Range", "bytes=$rangeStart-")
        }
        return b.build()
    }

    private suspend fun executeWithHeaderFallback(
        client: OkHttpClient,
        rawUrl: String,
        item: DownloadItem,
        rangeStart: Long = 0L
    ): okhttp3.Response {
        val url = com.scold.app.data.provider.StreamUrlHelper.normalizeStreamUrl(rawUrl)
        val fallbackClient = fallbackClientProvider()
        val attempts = listOf(
            Triple(client, true to true, null),
            Triple(fallbackClient, false to false, null),
            Triple(fallbackClient, false to false, com.scold.app.data.provider.StreamUrlHelper.ALT_MEDIA_USER_AGENT)
        )
        var lastResponse: okhttp3.Response? = null
        for ((idx, attempt) in attempts.withIndex()) {
            val (http, flags, uaOverride) = attempt
            val (useOrigin, useReferer) = flags
            val resp = http.newCall(buildRequest(url, item, rangeStart, useOrigin, useReferer, uaOverride)).execute()
            if (resp.isSuccessful || resp.code == 206) {
                return resp
            }
            if (resp.code == 403) {
                val diag = com.scold.app.data.provider.StreamUrlHelper.diagnoseHttp403(
                    fallbackClient,
                    url,
                    mapOf("User-Agent" to (uaOverride ?: userAgentProvider()))
                )
                if (diag.isRateLimitedOrCaptcha || diag.isCloudflareChallenge) {
                    lastResponse = resp
                    break
                }
            }
            if (resp.code in listOf(400, 401, 403, 500, 502, 503, 504) && idx < attempts.lastIndex) {
                resp.close()
                kotlinx.coroutines.delay(450L)
                continue
            }
            lastResponse = resp
            break
        }
        // Try official Pixeldrain mirror domains if primary domain returned 403 (non-rate-limit)
        if (lastResponse?.code == 403 && com.scold.app.data.provider.StreamUrlHelper.isPixeldrainUrl(url)) {
            val mirrors = com.scold.app.data.provider.StreamUrlHelper.getAlternateMirrorUrls(url)
            for (mirrorUrl in mirrors) {
                val resp = fallbackClient.newCall(
                    buildRequest(
                        mirrorUrl,
                        item,
                        rangeStart,
                        includeOrigin = false,
                        includeReferer = false,
                        overrideUserAgent = com.scold.app.data.provider.StreamUrlHelper.ALT_MEDIA_USER_AGENT
                    )
                ).execute()
                if (resp.isSuccessful || resp.code == 206) {
                    lastResponse?.close()
                    return resp
                }
                resp.close()
            }
        }
        return lastResponse ?: error("Failed to connect to download server")
    }

    private suspend fun downloadDirect(item: DownloadItem) {
        val target = File(downloadsRoot, "${item.id}.mp4")
        var existingBytes = if (target.exists()) target.length() else 0L
        val client = clientProvider()

        var response = executeWithHeaderFallback(client, item.streamUrl, item, existingBytes)
        if (existingBytes > 0L && response.code in listOf(416, 400, 403)) {
            response.close()
            existingBytes = 0L
            response = executeWithHeaderFallback(client, item.streamUrl, item, 0L)
        }

        // Fast-path: when starting fresh on a large server supporting byte-ranges, download in 4 parallel chunks
        val acceptsRanges = response.header("Accept-Ranges")?.contains("bytes", ignoreCase = true) == true
        val totalLen = response.body.contentLength()
        if (existingBytes == 0L && response.code == 200 && acceptsRanges && totalLen >= 8L * 1024L * 1024L) {
            val probeOk = runCatching {
                response.close()
                downloadDirectParallel(client, item, target, totalLen, parts = 4)
            }.isSuccess
            if (probeOk) return
            // Fallback seamlessly to single-stream download with 256KB buffer if parallel fails
            runCatching { target.delete() }
            executeWithHeaderFallback(client, item.streamUrl, item, 0L).use { freshResp ->
                writeDirectStream(freshResp, target, item, 0L, resumed = false)
            }
            return
        }

        response.use { resp ->
            val contentRangeHeader = resp.header("Content-Range")
            val rangeStartMatches = if (resp.code == 206 && existingBytes > 0L && !contentRangeHeader.isNullOrBlank()) {
                val startByte = Regex("""bytes\s+(\d+)-""").find(contentRangeHeader)?.groupValues?.get(1)?.toLongOrNull()
                startByte == existingBytes
            } else false

            if (resp.code == 206 && existingBytes > 0L && !rangeStartMatches) {
                resp.close()
                existingBytes = 0L
                executeWithHeaderFallback(client, item.streamUrl, item, 0L).use { freshResp ->
                    writeDirectStream(freshResp, target, item, 0L, resumed = false)
                }
                return
            }

            val resumed = resp.code == 206 && existingBytes > 0L && rangeStartMatches
            writeDirectStream(resp, target, item, if (resumed) existingBytes else 0L, resumed)
        }
    }

    private suspend fun downloadDirectParallel(
        client: OkHttpClient,
        item: DownloadItem,
        target: File,
        totalBytes: Long,
        parts: Int
    ) {
        val partFiles = Array(parts) { idx -> File(downloadsRoot, "${item.id}.part$idx") }
        val totalDownloaded = AtomicLong(0L)
        val lastEmitMs = AtomicLong(System.currentTimeMillis())
        val lastEmitBytes = AtomicLong(0L)
        val chunkSize = (totalBytes + parts - 1) / parts

        update(item.id) {
            it.copy(localPath = target.absolutePath, bytesDownloaded = 0L, totalBytes = totalBytes)
        }

        try {
            coroutineScope {
                (0 until parts).map { idx ->
                    async(Dispatchers.IO) {
                        val start = idx * chunkSize
                        val end = minOf(totalBytes - 1, (idx + 1) * chunkSize - 1)
                        if (start > end) return@async
                        val partFile = partFiles[idx]
                        val req = Request.Builder()
                            .url(item.streamUrl)
                            .apply {
                                val ua = userAgentProvider()
                                item.headers.forEach { (k, v) ->
                                    val clean = v.replace("\r", "").replace("\n", "").trim()
                                    if (k.isNotBlank() && clean.isNotBlank()) header(k.trim(), clean)
                                }
                                if (item.referer.isNotBlank() && item.headers.keys.none { it.equals("Referer", ignoreCase = true) }) {
                                    header("Referer", item.referer.trim())
                                }
                                if (item.headers.keys.none { it.equals("User-Agent", ignoreCase = true) }) {
                                    header("User-Agent", ua)
                                }
                                header("Range", "bytes=$start-$end")
                            }
                            .build()
                        client.newCall(req).execute().use { resp ->
                            if (resp.code != 206) {
                                error("Server ignored Range request (HTTP ${resp.code})")
                            }
                            resp.body.byteStream().use { input ->
                                FileOutputStream(partFile).use { out ->
                                    val buf = ByteArray(256 * 1024)
                                    while (true) {
                                        coroutineContext.ensureActive()
                                        val read = input.read(buf)
                                        if (read <= 0) break
                                        out.write(buf, 0, read)
                                        val cur = totalDownloaded.addAndGet(read.toLong())
                                        val now = System.currentTimeMillis()
                                        val prev = lastEmitMs.get()
                                        if (now - prev >= 600L && lastEmitMs.compareAndSet(prev, now)) {
                                            val prevBytes = lastEmitBytes.getAndSet(cur)
                                            val speed = ((cur - prevBytes).coerceAtLeast(0L) * 1000L) / (now - prev).coerceAtLeast(1L)
                                            update(item.id, persist = false) {
                                                it.copy(
                                                    bytesDownloaded = cur,
                                                    totalBytes = totalBytes,
                                                    speedBytesPerSec = speed
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }.awaitAll()
            }

            // Merge completed parts sequentially into target
            FileOutputStream(target).use { out ->
                val mergeBuf = ByteArray(512 * 1024)
                for (part in partFiles) {
                    if (!part.exists()) continue
                    part.inputStream().use { input ->
                        while (true) {
                            coroutineContext.ensureActive()
                            val r = input.read(mergeBuf)
                            if (r <= 0) break
                            out.write(mergeBuf, 0, r)
                        }
                    }
                }
            }
            partFiles.forEach { runCatching { it.delete() } }

            update(item.id) {
                it.copy(
                    localPath = target.absolutePath,
                    bytesDownloaded = maxOf(target.length(), totalBytes),
                    totalBytes = maxOf(target.length(), totalBytes),
                    speedBytesPerSec = 0L,
                    status = DownloadStatus.COMPLETED
                )
            }
        } catch (ce: CancellationException) {
            partFiles.forEach { runCatching { it.delete() } }
            throw ce
        } catch (t: Throwable) {
            partFiles.forEach { runCatching { it.delete() } }
            throw t
        }
    }

    private suspend fun writeDirectStream(
        resp: okhttp3.Response,
        target: File,
        item: DownloadItem,
        startOffset: Long,
        resumed: Boolean
    ) {
        if (!resp.isSuccessful && resp.code != 206) {
            if (target.exists() && target.length() == 0L) target.delete()
            if (resp.code == 403) {
                val diag = com.scold.app.data.provider.StreamUrlHelper.diagnoseHttp403(
                    fallbackClientProvider(),
                    item.streamUrl,
                    mapOf("User-Agent" to userAgentProvider())
                )
                error("${diag.humanReason} — try another source")
            }
            error("HTTP ${resp.code}")
        }
        val bodyLen = resp.body.contentLength()
        val totalFromRange = resp.header("Content-Range")
            ?.substringAfter('/')
            ?.trim()
            ?.toLongOrNull()
        val totalBytes = when {
            totalFromRange != null && totalFromRange > 0L -> totalFromRange
            resumed && bodyLen > 0L -> startOffset + bodyLen
            bodyLen > 0L -> bodyLen
            else -> item.totalBytes
        }

        var downloaded = startOffset
        var lastEmit = System.currentTimeMillis()
        var bytesSinceEmit = 0L

        update(item.id) {
            it.copy(localPath = target.absolutePath, bytesDownloaded = downloaded, totalBytes = totalBytes)
        }

        resp.body.byteStream().use { input ->
            RandomAccessFile(target, "rw").use { raf ->
                if (resumed) raf.seek(startOffset) else raf.setLength(0L)
                val buf = ByteArray(256 * 1024)
                while (true) {
                    coroutineContext.ensureActive()
                    val read = input.read(buf)
                    if (read <= 0) break
                    raf.write(buf, 0, read)
                    downloaded += read
                    bytesSinceEmit += read
                    val now = System.currentTimeMillis()
                    if (now - lastEmit >= 600L) {
                        val speed = (bytesSinceEmit * 1000L) / (now - lastEmit).coerceAtLeast(1L)
                        update(item.id, persist = false) {
                            it.copy(
                                bytesDownloaded = downloaded,
                                totalBytes = totalBytes,
                                speedBytesPerSec = speed
                            )
                        }
                        lastEmit = now
                        bytesSinceEmit = 0L
                    }
                }
            }
        }

        update(item.id) {
            it.copy(
                localPath = target.absolutePath,
                bytesDownloaded = downloaded,
                totalBytes = maxOf(totalBytes, downloaded),
                speedBytesPerSec = 0L,
                status = DownloadStatus.COMPLETED
            )
        }
    }

    private suspend fun downloadHls(item: DownloadItem) {
        val dir = File(downloadsRoot, "hls_${item.id}").apply { mkdirs() }
        val client = clientProvider()

        var playlistUrl = item.streamUrl
        var playlistText = executeWithHeaderFallback(client, playlistUrl, item).use { resp ->
            if (!resp.isSuccessful) {
                if (resp.code == 403) {
                    val diag = com.scold.app.data.provider.StreamUrlHelper.diagnoseHttp403(
                        fallbackClientProvider(),
                        playlistUrl,
                        mapOf("User-Agent" to userAgentProvider())
                    )
                    error("${diag.humanReason} — try another source")
                }
                error("HTTP ${resp.code} fetching HLS")
            }
            resp.body.string()
        }

        // If master playlist, pick the highest-bandwidth variant stream
        if (playlistText.contains("#EXT-X-STREAM-INF")) {
            val lines = playlistText.lines()
            var bestBw = -1L
            var bestUri: String? = null
            var lastBw = -1L
            for (line in lines) {
                val trimmed = line.trim()
                if (trimmed.startsWith("#EXT-X-STREAM-INF")) {
                    val bwMatch = Regex("(?<![A-Z-])BANDWIDTH=(\\d+)").find(trimmed)
                    lastBw = bwMatch?.groupValues?.get(1)?.toLongOrNull() ?: 0L
                } else if (trimmed.isNotEmpty() && !trimmed.startsWith("#")) {
                    if (lastBw >= 0L && lastBw >= bestBw) {
                        bestBw = lastBw
                        bestUri = trimmed
                    }
                    lastBw = -1L
                }
            }
            if (bestUri != null) {
                playlistUrl = resolveUrl(playlistUrl, bestUri)
                playlistText = executeWithHeaderFallback(client, playlistUrl, item).use { resp ->
                    if (!resp.isSuccessful) error("HTTP ${resp.code} fetching HLS variant")
                    resp.body.string()
                }
            }
        }

        val hasEncryptedKey = playlistText.lines().any { line ->
            val trimmed = line.trim()
            if (!trimmed.startsWith("#EXT-X-KEY")) return@any false
            val method = Regex("""METHOD=([^,\s]+)""").find(trimmed)?.groupValues?.get(1)?.uppercase()
            method != null && method != "NONE"
        }
        if (hasEncryptedKey) {
            error("Encrypted HLS streams are not supported for offline download. Try a Direct/MP4 source.")
        }

        val segmentEntries = mutableListOf<Pair<String, String>>() // localName -> remoteUrl
        val rewrittenLines = mutableListOf<String>()
        var segIdx = 0
        var initIdx = 0
        val mapUriRegex = Regex("""URI="([^"]+)"""")
        for (line in playlistText.lines()) {
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue
            if (trimmed.startsWith("#EXT-X-MAP:")) {
                val mapMatch = mapUriRegex.find(trimmed)
                if (mapMatch != null) {
                    val remoteInit = resolveUrl(playlistUrl, mapMatch.groupValues[1])
                    val localInit = String.format("init_%03d.mp4", initIdx++)
                    segmentEntries.add(localInit to remoteInit)
                    rewrittenLines.add(trimmed.replace(mapMatch.value, """URI="$localInit""""))
                } else {
                    rewrittenLines.add(trimmed)
                }
            } else if (trimmed.startsWith("#")) {
                rewrittenLines.add(trimmed)
            } else {
                val remoteSeg = resolveUrl(playlistUrl, trimmed)
                val localName = String.format("seg_%05d.ts", segIdx)
                segmentEntries.add(localName to remoteSeg)
                rewrittenLines.add(localName)
                segIdx++
            }
        }

        if (segmentEntries.isEmpty()) {
            error("No downloadable segments found in HLS playlist")
        }

        val localPlaylist = File(dir, "playlist.m3u8")
        val totalBytes = AtomicLong(0L)
        val doneCount = AtomicInteger(0)
        val lastEmitMs = AtomicLong(System.currentTimeMillis())
        val lastEmitBytes = AtomicLong(0L)

        update(item.id) {
            it.copy(
                localPath = localPlaylist.absolutePath,
                segmentsTotal = segmentEntries.size,
                segmentsDone = 0
            )
        }

        val segSemaphore = Semaphore(6)
        coroutineScope {
            segmentEntries.mapIndexed { idx, pair ->
                async(Dispatchers.IO) {
                    segSemaphore.withPermit {
                        val (localName, segUrl) = pair
                        coroutineContext.ensureActive()
                        val segFile = File(dir, localName)
                        if (segFile.exists() && segFile.length() > 0L) {
                            totalBytes.addAndGet(segFile.length())
                            doneCount.incrementAndGet()
                            return@withPermit
                        }
                        val partFile = File(dir, "$localName.part")
                        var segError: Throwable? = null
                        var segSuccess = false
                        for (attempt in 1..3) {
                            coroutineContext.ensureActive()
                            try {
                                executeWithHeaderFallback(client, segUrl, item).use { resp ->
                                    if (!resp.isSuccessful) error("HTTP ${resp.code} on segment $idx")
                                    resp.body.byteStream().use { input ->
                                        FileOutputStream(partFile).use { out ->
                                            val buf = ByteArray(64 * 1024)
                                            while (true) {
                                                coroutineContext.ensureActive()
                                                val read = input.read(buf)
                                                if (read <= 0) break
                                                out.write(buf, 0, read)
                                            }
                                        }
                                    }
                                }
                                if (!partFile.renameTo(segFile)) {
                                    partFile.copyTo(segFile, overwrite = true)
                                    partFile.delete()
                                }
                                segSuccess = true
                                break
                            } catch (ce: CancellationException) {
                                partFile.delete()
                                throw ce
                            } catch (t: Throwable) {
                                partFile.delete()
                                segError = t
                                if (attempt < 3) {
                                    kotlinx.coroutines.delay(450L * attempt)
                                }
                            }
                        }
                        if (!segSuccess) {
                            throw segError ?: IllegalStateException("Failed downloading segment $idx")
                        }
                        val curBytes = totalBytes.addAndGet(segFile.length())
                        val curDone = doneCount.incrementAndGet()
                        val now = System.currentTimeMillis()
                        val prev = lastEmitMs.get()
                        if (curDone == segmentEntries.size || (now - prev >= 600L && lastEmitMs.compareAndSet(prev, now))) {
                            val prevBytes = lastEmitBytes.getAndSet(curBytes)
                            val speed = ((curBytes - prevBytes).coerceAtLeast(0L) * 1000L) / (now - prev).coerceAtLeast(1L)
                            update(item.id, persist = (curDone == segmentEntries.size)) {
                                it.copy(
                                    segmentsDone = curDone,
                                    segmentsTotal = segmentEntries.size,
                                    bytesDownloaded = curBytes,
                                    totalBytes = curBytes,
                                    speedBytesPerSec = speed
                                )
                            }
                        }
                    }
                }
            }.awaitAll()
        }

        val finalBytes = totalBytes.get()
        localPlaylist.writeText(rewrittenLines.joinToString("\n"))
        update(item.id) {
            it.copy(
                localPath = localPlaylist.absolutePath,
                segmentsDone = segmentEntries.size,
                segmentsTotal = segmentEntries.size,
                bytesDownloaded = finalBytes,
                totalBytes = finalBytes,
                speedBytesPerSec = 0L,
                status = DownloadStatus.COMPLETED
            )
        }
    }

    private fun resolveUrl(baseUrl: String, ref: String): String {
        if (ref.startsWith("http://") || ref.startsWith("https://")) return ref
        return baseUrl.toHttpUrlOrNull()?.resolve(ref)?.toString()
            ?: try {
                URI(baseUrl).resolve(ref).toString()
            } catch (_: Throwable) {
                ref
            }
    }

    private fun upsert(item: DownloadItem) {
        _downloads.update { current ->
            val next = listOf(item) + current.filterNot { it.id == item.id }
            store.saveDownloads(next)
            next
        }
    }

    @Volatile
    private var lastPersistMs = 0L

    @Volatile
    private var lastNotifSyncMs = 0L

    private fun update(
        id: String,
        persist: Boolean = true,
        transform: (DownloadItem) -> DownloadItem
    ) {
        _downloads.update { current ->
            val next = current.map { if (it.id == id) transform(it) else it }
            val now = System.currentTimeMillis()
            if (persist || now - lastPersistMs >= 4_000L) {
                lastPersistMs = now
                store.saveDownloads(next)
            }
            if (persist || now - lastNotifSyncMs >= 1_200L) {
                lastNotifSyncMs = now
                DownloadForegroundService.syncServiceState(context, next)
            }
            next
        }
    }
}
