package com.scold.app.data.store

import android.content.Context
import com.google.gson.Gson
import com.scold.app.data.model.StreamSource
import java.io.File
import java.util.Locale

/**
 * Complete snapshot of everything the user selected for a title, persisted in
 * a dedicated crash-safe atomic temp file: `cacheDir/scold_selected_data.tmp`.
 */
data class SelectedSourceRecord(
    val mediaId: String = "",
    val title: String = "",
    val providerName: String = "",
    val type: String = "Movie",
    val canonicalSourceKey: String = "",
    val source: String = "",
    val name: String = "",
    val hostGroup: String = "",
    val quality: Int = 0,
    val qualityLabel: String = "Auto",
    val isM3u8: Boolean = false,
    val isDash: Boolean = false,
    val sizeLabel: String? = null,
    val lastEpisodeData: String = "",
    val lastSeason: Int? = null,
    val lastEpisode: Int? = null,
    val lastEpisodeLabel: String = "",
    val subtitleLang: String? = null,
    val subtitleUrl: String? = null,
    val audioLabel: String? = null,
    val playbackSpeed: Float = 1.0f,
    val resizeMode: Int = 0,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val hasWatchedOnce: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis(),
    val stableSourceId: String = ""
)

private data class TempSelectionDb(
    val records: Map<String, SelectedSourceRecord> = emptyMap(),
    val providerLastSources: Map<String, String> = emptyMap(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Atomic JSON temp-file store in `context.cacheDir/scold_selected_data.tmp` for
 * all user-selected sources, quality/format hints, episode state, subtitle/audio prefs,
 * and resume positions. Uses write-then-rename so sudden process death cannot corrupt it.
 */
class SelectedSourceTempStore(context: Context) {

    private val gson = Gson()
    private val tempFile = File(context.cacheDir, "scold_selected_data.tmp")
    private val lock = Any()

    @Volatile
    private var cache: TempSelectionDb? = null

    private fun readDbLocked(): TempSelectionDb {
        cache?.let { return it }
        val loaded = runCatching {
            if (tempFile.exists() && tempFile.length() > 0L) {
                gson.fromJson(tempFile.readText(), TempSelectionDb::class.java)
            } else null
        }.getOrNull() ?: TempSelectionDb()
        // Defensive copy in case Gson deserializes null maps
        val safe = TempSelectionDb(
            records = loaded.records.orEmpty(),
            providerLastSources = loaded.providerLastSources.orEmpty(),
            updatedAt = loaded.updatedAt
        )
        cache = safe
        return safe
    }

    private fun writeDbLocked(db: TempSelectionDb) {
        cache = db
        runCatching {
            tempFile.parentFile?.mkdirs()
            val staging = File(tempFile.parentFile, "${tempFile.name}.writing")
            staging.writeText(gson.toJson(db))
            if (!staging.renameTo(tempFile)) {
                tempFile.writeText(gson.toJson(db))
                staging.delete()
            }
        }
    }

    fun getFilePath(): String = tempFile.absolutePath

    fun get(mediaId: String): SelectedSourceRecord? = synchronized(lock) {
        readDbLocked().records[mediaId]
    }

    fun getAll(): Map<String, SelectedSourceRecord> = synchronized(lock) {
        readDbLocked().records
    }

    @Suppress("USELESS_ELVIS")
    fun getAllSourceKeys(): Map<String, String> = synchronized(lock) {
        readDbLocked().records
            .mapValues { it.value.canonicalSourceKey ?: "" }
            .filterValues { it.isNotBlank() }
    }

    /**
     * Merges synced [incoming] records into the local atomic temp file, keeping the newest
     * record per mediaId so email sign-in restores per-title sources, subtitles, speed & aspect.
     */
    fun mergeRecords(incoming: Map<String, SelectedSourceRecord>) = synchronized(lock) {
        if (incoming.isEmpty()) return@synchronized
        val db = readDbLocked()
        val merged = db.records.toMutableMap()
        var changed = false
        incoming.forEach { (id, rec) ->
            if (id.isBlank()) return@forEach
            val existing = merged[id]
            if (existing == null || rec.updatedAt > existing.updatedAt) {
                merged[id] = rec
                changed = true
            }
        }
        if (changed) {
            val trimmed = if (merged.size > 150) {
                merged.entries.sortedByDescending { it.value.updatedAt }.take(150).associate { it.toPair() }
            } else merged
            writeDbLocked(db.copy(records = trimmed, updatedAt = System.currentTimeMillis()))
        }
    }

    fun getProviderLastSource(providerName: String): String? = synchronized(lock) {
        val key = providerName.trim().lowercase(Locale.US)
        if (key.isEmpty()) return@synchronized null
        readDbLocked().providerLastSources[key]?.takeIf { it.isNotBlank() }
    }

    /**
     * Saves the full selected stream record for [mediaId], preserving existing episode,
     * subtitle, speed, aspect ratio, and resume fields when not explicitly overridden.
     */
    fun saveSourceSelection(
        mediaId: String,
        title: String,
        providerName: String,
        type: String,
        stream: StreamSource,
        canonicalKey: String,
        hostGroup: String,
        episodeData: String? = null,
        season: Int? = null,
        episode: Int? = null,
        episodeLabel: String? = null,
        positionMs: Long? = null,
        durationMs: Long? = null,
        hasWatchedOnce: Boolean = true
    ): SelectedSourceRecord = synchronized(lock) {
        val db = readDbLocked()
        val prev = db.records[mediaId]
        val stableId = if (providerName.isNotBlank() || stream.source.isNotBlank() || stream.name.isNotBlank()) {
            Companion.stableSourceId(providerName.ifBlank { prev?.providerName.orEmpty() }, stream)
        } else prev?.stableSourceId.orEmpty()
        val next = SelectedSourceRecord(
            mediaId = mediaId,
            title = title.ifBlank { prev?.title.orEmpty() },
            providerName = providerName.ifBlank { prev?.providerName.orEmpty() },
            type = type.ifBlank { prev?.type ?: "Movie" },
            canonicalSourceKey = canonicalKey.ifBlank { prev?.canonicalSourceKey.orEmpty() },
            source = stream.source.ifBlank { prev?.source.orEmpty() },
            name = stream.name.ifBlank { prev?.name.orEmpty() },
            hostGroup = hostGroup.ifBlank { prev?.hostGroup.orEmpty() },
            quality = if (stream.quality > 0) stream.quality else (prev?.quality ?: 0),
            qualityLabel = stream.qualityLabel.ifBlank { prev?.qualityLabel ?: "Auto" },
            isM3u8 = stream.isM3u8,
            isDash = stream.isDash,
            sizeLabel = stream.sizeLabel?.takeIf { it.isNotBlank() } ?: prev?.sizeLabel,
            lastEpisodeData = episodeData?.takeIf { it.isNotBlank() } ?: prev?.lastEpisodeData.orEmpty(),
            lastSeason = season ?: prev?.lastSeason,
            lastEpisode = episode ?: prev?.lastEpisode,
            lastEpisodeLabel = episodeLabel?.takeIf { it.isNotBlank() } ?: prev?.lastEpisodeLabel.orEmpty(),
            subtitleLang = prev?.subtitleLang,
            subtitleUrl = prev?.subtitleUrl,
            audioLabel = prev?.audioLabel,
            playbackSpeed = prev?.playbackSpeed ?: 1.0f,
            resizeMode = prev?.resizeMode ?: 0,
            positionMs = positionMs ?: (prev?.positionMs ?: 0L),
            durationMs = durationMs ?: (prev?.durationMs ?: 0L),
            hasWatchedOnce = hasWatchedOnce,
            updatedAt = System.currentTimeMillis(),
            stableSourceId = stableId
        )
        val nextRecords = db.records.toMutableMap().apply { put(mediaId, next) }
        // Trim oldest entries past 150 titles to keep temp file tiny and fast
        val trimmed = if (nextRecords.size > 150) {
            nextRecords.entries
                .sortedByDescending { it.value.updatedAt }
                .take(150)
                .associate { it.key to it.value }
        } else nextRecords

        val nextProviders = db.providerLastSources.toMutableMap().apply {
            val pk = providerName.trim().lowercase(Locale.US)
            if (pk.isNotEmpty() && canonicalKey.isNotBlank()) put(pk, canonicalKey)
        }
        writeDbLocked(
            TempSelectionDb(
                records = trimmed,
                providerLastSources = nextProviders,
                updatedAt = System.currentTimeMillis()
            )
        )
        next
    }

    /**
     * Updates episode & playback progress without ever overwriting the user's saved source!
     */
    fun updateProgress(
        mediaId: String,
        title: String,
        providerName: String,
        type: String,
        episodeData: String,
        season: Int?,
        episode: Int?,
        episodeLabel: String,
        positionMs: Long,
        durationMs: Long
    ) = synchronized(lock) {
        val db = readDbLocked()
        val prev = db.records[mediaId]
        val next = (prev ?: SelectedSourceRecord(
            mediaId = mediaId,
            title = title,
            providerName = providerName,
            type = type
        )).copy(
            title = title.ifBlank { prev?.title.orEmpty() },
            providerName = providerName.ifBlank { prev?.providerName.orEmpty() },
            type = type.ifBlank { prev?.type ?: "Movie" },
            lastEpisodeData = episodeData.ifBlank { prev?.lastEpisodeData.orEmpty() },
            lastSeason = season ?: prev?.lastSeason,
            lastEpisode = episode ?: prev?.lastEpisode,
            lastEpisodeLabel = episodeLabel.ifBlank { prev?.lastEpisodeLabel.orEmpty() },
            positionMs = positionMs,
            durationMs = durationMs,
            hasWatchedOnce = true,
            updatedAt = System.currentTimeMillis()
        )
        val nextRecords = db.records.toMutableMap().apply { put(mediaId, next) }
        writeDbLocked(db.copy(records = nextRecords, updatedAt = System.currentTimeMillis()))
    }

    fun updateTrackPreferences(
        mediaId: String,
        subtitleLang: String? = null,
        subtitleUrl: String? = null,
        clearSubtitle: Boolean = false,
        audioLabel: String? = null,
        playbackSpeed: Float? = null,
        resizeMode: Int? = null
    ) = synchronized(lock) {
        val db = readDbLocked()
        val prev = db.records[mediaId] ?: SelectedSourceRecord(
            mediaId = mediaId,
            updatedAt = System.currentTimeMillis()
        )
        val next = prev.copy(
            subtitleLang = if (clearSubtitle) null else (subtitleLang ?: prev.subtitleLang),
            subtitleUrl = if (clearSubtitle) null else (subtitleUrl ?: prev.subtitleUrl),
            audioLabel = audioLabel ?: prev.audioLabel,
            playbackSpeed = playbackSpeed ?: prev.playbackSpeed,
            resizeMode = resizeMode ?: prev.resizeMode,
            updatedAt = System.currentTimeMillis()
        )
        val nextRecords = db.records.toMutableMap().apply { put(mediaId, next) }
        writeDbLocked(db.copy(records = nextRecords, updatedAt = System.currentTimeMillis()))
    }

    fun remove(mediaId: String) = synchronized(lock) {
        val db = readDbLocked()
        if (!db.records.containsKey(mediaId)) return@synchronized
        val nextRecords = db.records.toMutableMap().apply { remove(mediaId) }
        writeDbLocked(db.copy(records = nextRecords, updatedAt = System.currentTimeMillis()))
    }

    fun clear() = synchronized(lock) {
        cache = TempSelectionDb()
        runCatching { if (tempFile.exists()) tempFile.delete() }
    }

    companion object {
        const val TEMP_FILE_NAME = "scold_selected_data.tmp"

        /** Normalizes source/host tokens by stripping brackets, punctuation, spaces, and case. */
        fun normalizeToken(raw: String): String =
            raw.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "")

        /** Extracts canonical server key ignoring resolution/codec noise and brackets. */
        fun canonicalSourceKey(stream: StreamSource): String {
            val raw = stream.source.trim().ifBlank { stream.name.trim() }
            return raw
                .replace(
                    Regex(
                        """\b(2160p|1440p|1080p|720p|480p|360p|4k|uhd|fhd|hd|sd|hdr10\+?|hdr|dv|10bit|10-bit|web-?dl|webrip|bluray|blu-ray|hevc|av1|x264|x265|h\.?264|h\.?265|aac|eac3|ddp|atmos)\b""",
                        RegexOption.IGNORE_CASE
                    ),
                    ""
                )
                .replace(Regex("""[\[\]()]"""), " ")
                .replace(Regex("""\s+"""), " ")
                .trim()
                .ifBlank { stream.source.ifBlank { stream.name } }
        }

        /** Extracts the stable host family (e.g. "Pixeldrain", "FSL", "HubCloud", "GDFlix"). */
        fun extractHostGroup(sourceOrName: String): String {
            val low = sourceOrName.lowercase(Locale.US)
            return when {
                low.contains("pixeldrain") -> "Pixeldrain"
                low.contains("fslv2") -> "FSLv2"
                low.contains("fsl") -> "FSL"
                low.contains("gdflix") -> "GDFlix"
                low.contains("gdtot") -> "GDTot"
                low.contains("hubcloud") -> "HubCloud"
                low.contains("10gbps") -> "10Gbps"
                low.contains("vidsrc") -> "VidSrc"
                low.contains("filepress") -> "FilePress"
                low.contains("streamtape") -> "Streamtape"
                low.contains("gofile") -> "GoFile"
                low.contains("buzzheavier") -> "BuzzHeavier"
                Regex("""\br2\b""").containsMatchIn(low) || low.contains("cloudflare") -> "Cloudflare"
                else -> {
                    val bracket = Regex("""\[([^\]]+)]""").find(sourceOrName)?.groupValues?.get(1)
                    (bracket ?: sourceOrName)
                        .substringBefore("(")
                        .substringBefore("-")
                        .trim()
                        .take(18)
                }
            }
        }

        /**
         * Stable provider/source identifier used to match the previously selected source
         * across episodes without relying solely on mutable display names.
         */
        fun stableSourceId(providerName: String, stream: StreamSource): String {
            val prov = normalizeToken(providerName).ifBlank { "default" }
            val host = normalizeToken(extractHostGroup("${stream.source} ${stream.name}")).ifBlank { "src" }
            val cKey = normalizeToken(canonicalSourceKey(stream)).ifBlank { "stream" }
            return "$prov|$host|$cKey"
        }

        /**
         * Scores how closely [stream] matches a previously selected source key/host/quality.
         * Returns 0 if no meaningful match.
         */
        fun matchScore(
            stream: StreamSource,
            targetKey: String,
            targetHost: String = "",
            targetQuality: Int = 0,
            providerName: String = "",
            targetStableId: String = ""
        ): Int {
            val tRaw = targetKey.trim()
            val tId = targetStableId.trim()
            if (tRaw.isEmpty() && tId.isEmpty()) return 0

            if (tId.isNotEmpty()) {
                val candId = stableSourceId(providerName, stream)
                if (candId.equals(tId, ignoreCase = true)) {
                    var exact = 1500
                    if (targetQuality > 0 && stream.quality > 0) {
                        val diff = kotlin.math.abs(stream.quality - targetQuality)
                        exact += when {
                            diff == 0 -> 80
                            diff <= 360 -> 35
                            else -> 0
                        }
                    }
                    return exact
                }
                val tParts = tId.split("|")
                val cParts = candId.split("|")
                if (tParts.size == 3 && cParts.size == 3 && tParts[0] == cParts[0]) {
                    if (tParts[2].length >= 3 && tParts[2] == cParts[2]) {
                        var score = 1200
                        if (targetQuality > 0 && stream.quality > 0) {
                            val diff = kotlin.math.abs(stream.quality - targetQuality)
                            score += if (diff == 0) 80 else if (diff <= 360) 35 else 0
                        }
                        return score
                    }
                    if (tParts[1].length >= 3 && tParts[1] == cParts[1] && tParts[1] != "src") {
                        var score = 880
                        if (targetQuality > 0 && stream.quality > 0) {
                            val diff = kotlin.math.abs(stream.quality - targetQuality)
                            score += if (diff == 0) 80 else if (diff <= 360) 35 else 0
                        }
                        return score
                    }
                }
            }

            if (tRaw.isEmpty()) return 0
            val tNorm = normalizeToken(tRaw)
            val sNorm = normalizeToken(stream.source)
            val nNorm = normalizeToken(stream.name)
            val cKey = canonicalSourceKey(stream)
            val cNorm = normalizeToken(cKey)
            val sHost = extractHostGroup("${stream.source} ${stream.name}")
            val tHost = targetHost.ifBlank { extractHostGroup(tRaw) }

            var score = when {
                stream.source.equals(tRaw, ignoreCase = true) -> 1000
                stream.name.equals(tRaw, ignoreCase = true) -> 980
                cKey.equals(tRaw, ignoreCase = true) -> 940
                tNorm.length >= 3 && sNorm == tNorm -> 920
                tNorm.length >= 3 && cNorm == tNorm -> 900
                tHost.length >= 3 && sHost.equals(tHost, ignoreCase = true) -> 760
                tNorm.length >= 4 && (sNorm.contains(tNorm) || nNorm.contains(tNorm) || cNorm.contains(tNorm)) -> 640
                tNorm.length >= 4 && cNorm.length >= 4 && tNorm.contains(cNorm) -> 560
                else -> 0
            }
            if (score > 0 && targetQuality > 0 && stream.quality > 0) {
                val diff = kotlin.math.abs(stream.quality - targetQuality)
                score += when {
                    diff == 0 -> 80
                    diff <= 360 -> 35
                    else -> 0
                }
            }
            return score
        }

        fun findBestMatch(
            streams: List<StreamSource>,
            targetKey: String,
            targetHost: String = "",
            targetQuality: Int = 0,
            providerName: String = "",
            targetStableId: String = ""
        ): StreamSource? {
            if (streams.isEmpty() || (targetKey.isBlank() && targetStableId.isBlank())) return null
            return streams
                .map { it to matchScore(it, targetKey, targetHost, targetQuality, providerName, targetStableId) }
                .filter { it.second > 0 }
                .maxByOrNull { it.second }
                ?.first
        }
    }
}
