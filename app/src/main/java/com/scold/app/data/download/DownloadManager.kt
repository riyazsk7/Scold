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
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.net.URI
import java.util.concurrent.ConcurrentHashMap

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
        val id = "${details.providerName}_${details.title}_${episode?.season ?: 0}_${episode?.episode ?: 0}_${stream.url.hashCode()}"
            .replace(Regex("[^a-zA-Z0-9._-]"), "_")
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
    }

    fun resume(id: String, wifiOnly: Boolean = true): Result<Unit> {
        if (wifiOnly && !isOnWifi()) {
            return Result.failure(IllegalStateException("Wi-Fi only downloads enabled."))
        }
        val item = _downloads.value.firstOrNull { it.id == id }
            ?: return Result.failure(IllegalArgumentException("Download not found"))
        if (item.status == DownloadStatus.COMPLETED) return Result.success(Unit)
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
    }

    fun clearAll() {
        activeJobs.values.forEach { it.cancel() }
        activeJobs.clear()
        runCatching { downloadsRoot.deleteRecursively(); downloadsRoot.mkdirs() }
        _downloads.value = emptyList()
        store.saveDownloads(emptyList())
    }

    fun getTotalStorageBytes(): Long = runCatching {
        downloadsRoot.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }.getOrDefault(0L)

    private fun startJob(id: String) {
        activeJobs[id]?.cancel()
        val job = scope.launch {
            val item = _downloads.value.firstOrNull { it.id == id } ?: return@launch
            try {
                update(id) { it.copy(status = DownloadStatus.DOWNLOADING, errorMessage = null) }
                if (item.isM3u8) {
                    downloadHls(item)
                } else {
                    downloadDirect(item)
                }
            } catch (_: CancellationException) {
                // Paused or deleted
            } catch (err: Throwable) {
                update(id) {
                    it.copy(
                        status = DownloadStatus.FAILED,
                        speedBytesPerSec = 0L,
                        errorMessage = err.message ?: "Download failed"
                    )
                }
            } finally {
                activeJobs.remove(id)
            }
        }
        activeJobs[id] = job
    }

    private fun buildRequest(
        url: String,
        item: DownloadItem,
        rangeStart: Long = 0L,
        includeOrigin: Boolean = true,
        includeReferer: Boolean = true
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
                        headers["Origin"] = "${uri.scheme}://${uri.host}"
                    }
                }
            }
        }
        if (headers.keys.none { it.equals("User-Agent", ignoreCase = true) }) {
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

    private fun executeWithHeaderFallback(
        client: OkHttpClient,
        url: String,
        item: DownloadItem,
        rangeStart: Long = 0L
    ): okhttp3.Response {
        val attempts = listOf(
            true to true,   // Full sanitized headers + derived Origin
            false to true,  // Drop Origin
            false to false  // Clean UA only (fixes hotlink-rejecting CDNs)
        )
        var lastResponse: okhttp3.Response? = null
        for ((idx, pair) in attempts.withIndex()) {
            val (useOrigin, useReferer) = pair
            val resp = client.newCall(buildRequest(url, item, rangeStart, useOrigin, useReferer)).execute()
            if (resp.isSuccessful || resp.code == 206) {
                return resp
            }
            if (resp.code in listOf(400, 401, 403) && idx < attempts.lastIndex) {
                resp.close()
                continue
            }
            lastResponse = resp
            break
        }
        return lastResponse ?: error("Failed to connect to download server")
    }

    private suspend fun downloadDirect(item: DownloadItem) {
        val target = File(downloadsRoot, "${item.id}.mp4")
        val existingBytes = if (target.exists()) target.length() else 0L
        val client = clientProvider()

        executeWithHeaderFallback(client, item.streamUrl, item, existingBytes).use { resp ->
            val resumed = resp.code == 206 && existingBytes > 0L
            if (!resp.isSuccessful && resp.code != 206) {
                if (target.exists() && target.length() == 0L) target.delete()
                val hint = if (resp.code == 403) " (server rejected link — try another source)" else ""
                error("HTTP ${resp.code}$hint")
            }
            val bodyLen = resp.body.contentLength()
            val totalBytes = when {
                resumed && bodyLen > 0L -> existingBytes + bodyLen
                bodyLen > 0L -> bodyLen
                else -> item.totalBytes
            }

            val startOffset = if (resumed) existingBytes else 0L
            var downloaded = startOffset
            var lastEmit = System.currentTimeMillis()
            var bytesSinceEmit = 0L

            update(item.id) {
                it.copy(localPath = target.absolutePath, bytesDownloaded = downloaded, totalBytes = totalBytes)
            }

            resp.body.byteStream().use { input ->
                RandomAccessFile(target, "rw").use { raf ->
                    if (resumed) raf.seek(startOffset) else raf.setLength(0L)
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        coroutineContext.ensureActive()
                        val read = input.read(buf)
                        if (read <= 0) break
                        raf.write(buf, 0, read)
                        downloaded += read
                        bytesSinceEmit += read
                        val now = System.currentTimeMillis()
                        if (now - lastEmit >= 650L) {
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
    }

    private suspend fun downloadHls(item: DownloadItem) {
        val dir = File(downloadsRoot, "hls_${item.id}").apply { mkdirs() }
        val client = clientProvider()

        var playlistUrl = item.streamUrl
        var playlistText = executeWithHeaderFallback(client, playlistUrl, item).use { resp ->
            if (!resp.isSuccessful) {
                val hint = if (resp.code == 403) " (server rejected playlist — try another source)" else ""
                error("HTTP ${resp.code} fetching HLS$hint")
            }
            resp.body.string()
        }

        // If master playlist, pick the highest-bandwidth variant stream
        if (playlistText.contains("#EXT-X-STREAM-INF")) {
            val lines = playlistText.lines()
            var bestBw = -1L
            var bestUri: String? = null
            var lastBw = 0L
            for (line in lines) {
                val trimmed = line.trim()
                if (trimmed.startsWith("#EXT-X-STREAM-INF")) {
                    val bwMatch = Regex("BANDWIDTH=(\\d+)").find(trimmed)
                    lastBw = bwMatch?.groupValues?.get(1)?.toLongOrNull() ?: 0L
                } else if (trimmed.isNotEmpty() && !trimmed.startsWith("#")) {
                    if (lastBw >= bestBw) {
                        bestBw = lastBw
                        bestUri = trimmed
                    }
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

        if (playlistText.contains("#EXT-X-KEY") && !playlistText.contains("METHOD=NONE")) {
            error("Encrypted HLS streams are not supported for offline download. Try a Direct/MP4 source.")
        }

        val segmentEntries = mutableListOf<Pair<Int, String>>() // index -> remoteUrl
        val rewrittenLines = mutableListOf<String>()
        var segIdx = 0
        for (line in playlistText.lines()) {
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue
            if (trimmed.startsWith("#")) {
                rewrittenLines.add(trimmed)
            } else {
                val remoteSeg = resolveUrl(playlistUrl, trimmed)
                val localName = String.format("seg_%05d.ts", segIdx)
                segmentEntries.add(segIdx to remoteSeg)
                rewrittenLines.add(localName)
                segIdx++
            }
        }

        if (segmentEntries.isEmpty()) {
            error("No downloadable segments found in HLS playlist")
        }

        val localPlaylist = File(dir, "playlist.m3u8")
        var totalBytes = 0L
        var doneCount = 0
        var lastEmit = System.currentTimeMillis()
        var bytesSinceEmit = 0L

        update(item.id) {
            it.copy(
                localPath = localPlaylist.absolutePath,
                segmentsTotal = segmentEntries.size,
                segmentsDone = 0
            )
        }

        for ((index, segUrl) in segmentEntries) {
            coroutineContext.ensureActive()
            val segFile = File(dir, String.format("seg_%05d.ts", index))
            if (segFile.exists() && segFile.length() > 0L) {
                totalBytes += segFile.length()
                doneCount++
                continue
            }
            executeWithHeaderFallback(client, segUrl, item).use { resp ->
                if (!resp.isSuccessful) error("HTTP ${resp.code} on segment $index")
                FileOutputStream(segFile).use { out ->
                    resp.body.byteStream().copyTo(out)
                }
            }
            val len = segFile.length()
            totalBytes += len
            bytesSinceEmit += len
            doneCount++
            val now = System.currentTimeMillis()
            if (now - lastEmit >= 650L || index == segmentEntries.lastIndex) {
                val speed = (bytesSinceEmit * 1000L) / (now - lastEmit).coerceAtLeast(1L)
                update(item.id, persist = (index == segmentEntries.lastIndex)) {
                    it.copy(
                        segmentsDone = doneCount,
                        segmentsTotal = segmentEntries.size,
                        bytesDownloaded = totalBytes,
                        totalBytes = totalBytes,
                        speedBytesPerSec = speed
                    )
                }
                lastEmit = now
                bytesSinceEmit = 0L
            }
        }

        localPlaylist.writeText(rewrittenLines.joinToString("\n"))
        update(item.id) {
            it.copy(
                localPath = localPlaylist.absolutePath,
                segmentsDone = segmentEntries.size,
                segmentsTotal = segmentEntries.size,
                bytesDownloaded = totalBytes,
                totalBytes = totalBytes,
                speedBytesPerSec = 0L,
                status = DownloadStatus.COMPLETED
            )
        }
    }

    private fun resolveUrl(baseUrl: String, ref: String): String {
        if (ref.startsWith("http://") || ref.startsWith("https://")) return ref
        return try {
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
            next
        }
    }
}
