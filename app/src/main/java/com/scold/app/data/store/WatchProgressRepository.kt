package com.scold.app.data.store

import com.scold.app.data.model.ContinueWatchingItem
import com.scold.app.data.model.EpisodeProgressEntry
import com.scold.app.data.model.PlayerLaunchRequest
import com.scold.app.data.model.episodeProgressKey
import java.util.concurrent.ConcurrentHashMap

/**
 * Centralized watch-progress & Continue Watching repository shared by all playback sources
 * (CloudStream `.cs3` extensions, Stremio add-ons, and offline downloads).
 *
 * Responsibilities:
 * - Normalizes and validates playback positions/durations (guards against negative or C.TIME_UNSET values).
 * - Tracks progress per stable `(mediaId, season, episode, episodeData)` key while also recording
 *   the selected source identifier without mixing progress between different shows or episodes.
 * - Marks content completed when playback reaches [COMPLETION_THRESHOLD] (92%) and removes it
 *   from active Continue Watching while preserving a completed progress record.
 * - Throttles periodic writes during active playback while supporting immediate forced saves
 *   on pause, player exit, source switch, episode switch, and completion.
 */
class WatchProgressRepository(
    private val store: ScoldStore
) {
    private val lastWriteTimesMs = ConcurrentHashMap<String, Long>()
    private val lock = Any()

    @Volatile
    private var episodeProgressCache: Map<String, EpisodeProgressEntry>? = null

    @Volatile
    private var continueWatchingCache: List<ContinueWatchingItem>? = null

    data class ProgressUpdateResult(
        val changed: Boolean,
        val completed: Boolean,
        val episodeProgress: Map<String, EpisodeProgressEntry>,
        val continueWatching: List<ContinueWatchingItem>,
        val epKey: String
    )

    fun loadAllEpisodeProgress(): Map<String, EpisodeProgressEntry> = synchronized(lock) {
        episodeProgressCache ?: store.loadEpisodeProgress()
            .filterValues { isValidEntry(it) }
            .also { episodeProgressCache = it }
    }

    fun loadContinueWatching(): List<ContinueWatchingItem> = synchronized(lock) {
        continueWatchingCache ?: store.loadContinueWatching()
            .filter { it.id.isNotBlank() && it.durationMs > 0L }
            .also { continueWatchingCache = it }
    }

    fun replaceCaches(
        episodeProgress: Map<String, EpisodeProgressEntry>,
        continueWatching: List<ContinueWatchingItem>
    ) = synchronized(lock) {
        episodeProgressCache = episodeProgress.filterValues { isValidEntry(it) }
        continueWatchingCache = continueWatching.filter { it.id.isNotBlank() }
    }

    /**
     * Resolves saved resume `(positionMs, durationMs)` for a movie or specific episode.
     * Never returns another episode's position or a completed item's end position.
     */
    fun getSavedProgress(
        mediaId: String,
        episodeData: String?,
        season: Int?,
        episode: Int?,
        preferredSourceId: String? = null,
        episodeProgressState: Map<String, EpisodeProgressEntry>? = null,
        continueWatchingState: List<ContinueWatchingItem>? = null
    ): Pair<Long, Long>? {
        if (mediaId.isBlank()) return null
        val epMap = episodeProgressState ?: loadAllEpisodeProgress()
        val cwList = continueWatchingState ?: loadContinueWatching()
        val epKey = episodeProgressKey(mediaId, episodeData, season, episode)

        // 1. Exact key match (content + season + episode + episodeData)
        epMap[epKey]?.let { entry ->
            return usableResumePair(entry)
        }

        // 2. Fallback match for the same (mediaId, season, episode) when episodeData differs across mirrors/reloads
        if (season != null && episode != null) {
            val sePrefix = "$mediaId::S${season}_E${episode}::"
            val candidates = epMap.entries.filter { (k, _) ->
                k.startsWith(sePrefix)
            }.map { it.value }
            if (candidates.isNotEmpty()) {
                val chosen = if (!preferredSourceId.isNullOrBlank()) {
                    candidates.firstOrNull {
                        it.sourceId.equals(preferredSourceId, ignoreCase = true)
                    } ?: candidates.maxByOrNull { it.updatedAt }
                } else {
                    candidates.maxByOrNull { it.updatedAt }
                }
                chosen?.let { return usableResumePair(it) }
            }
        }

        // 3. Fallback for legacy ContinueWatching records saved before EpisodeProgressEntry existed
        val cwMatch = cwList.firstOrNull { cw ->
            if (cw.id != mediaId) return@firstOrNull false
            if (season == null && episode == null) {
                cw.season == null && cw.episode == null
            } else {
                cw.season == season &&
                    cw.episode == episode &&
                    (episodeData.isNullOrBlank() || cw.episodeData.isNullOrBlank() || cw.episodeData == episodeData)
            }
        }
        if (cwMatch != null &&
            cwMatch.durationMs > 0L &&
            cwMatch.positionMs in MIN_SAVE_POSITION_MS until cwMatch.durationMs
        ) {
            val ratio = cwMatch.positionMs.toFloat() / cwMatch.durationMs.toFloat()
            if (ratio < COMPLETION_THRESHOLD) {
                return cwMatch.positionMs to cwMatch.durationMs
            }
        }
        return null
    }

    /**
     * Records playback progress for any supported source/provider.
     * Callers should run disk persistence on a background dispatcher (or use [persistAsync] / [recordAndPersist]).
     *
     * @param force When true (pause, exit, episode switch, source switch, seek, ended), bypasses throttling.
     */
    fun recordProgress(
        request: PlayerLaunchRequest,
        rawPositionMs: Long,
        rawDurationMs: Long,
        sourceId: String?,
        currentEpisodeProgress: Map<String, EpisodeProgressEntry>,
        currentContinueWatching: List<ContinueWatchingItem>,
        force: Boolean = false
    ): ProgressUpdateResult {
        val epKey = episodeProgressKey(
            mediaId = request.mediaId,
            episodeData = request.episodeData,
            season = request.season,
            episode = request.episode
        )
        if (request.mediaId.isBlank() ||
            rawDurationMs <= 0L ||
            request.type.contains("Live", ignoreCase = true)
        ) {
            return ProgressUpdateResult(
                changed = false,
                completed = false,
                episodeProgress = currentEpisodeProgress,
                continueWatching = currentContinueWatching,
                epKey = epKey
            )
        }

        val safeDuration = rawDurationMs.coerceAtLeast(1L)
        val safePosition = rawPositionMs.coerceIn(0L, safeDuration)
        val ratio = safePosition.toFloat() / safeDuration.toFloat()
        val isCompleted = ratio >= COMPLETION_THRESHOLD

        if (!isCompleted && safePosition < MIN_SAVE_POSITION_MS) {
            return ProgressUpdateResult(
                changed = false,
                completed = false,
                episodeProgress = currentEpisodeProgress,
                continueWatching = currentContinueWatching,
                epKey = epKey
            )
        }

        val now = System.currentTimeMillis()
        if (!force && !isCompleted) {
            val last = lastWriteTimesMs[epKey] ?: 0L
            if (now - last < THROTTLE_INTERVAL_MS) {
                return ProgressUpdateResult(
                    changed = false,
                    completed = false,
                    episodeProgress = currentEpisodeProgress,
                    continueWatching = currentContinueWatching,
                    epKey = epKey
                )
            }
        }
        lastWriteTimesMs[epKey] = now

        val normalizedSourceId = sourceId?.trim()?.takeIf { it.isNotBlank() }
            ?: request.selectedSourceKey?.trim()?.takeIf { it.isNotBlank() }
            ?: ""

        if (isCompleted) {
            val completedEntry = EpisodeProgressEntry(
                positionMs = safeDuration,
                durationMs = safeDuration,
                updatedAt = now,
                completed = true,
                sourceId = normalizedSourceId,
                mediaId = request.mediaId,
                season = request.season,
                episode = request.episode
            )
            val nextEpMap = trimEpisodeProgress(currentEpisodeProgress + (epKey to completedEntry))
            val remainingCw = currentContinueWatching.filterNot { cw ->
                cw.id == request.mediaId && (
                    episodeProgressKey(
                        mediaId = cw.id,
                        episodeData = cw.episodeData,
                        season = cw.season,
                        episode = cw.episode
                    ) == epKey || (
                        request.season != null && request.episode != null &&
                            cw.season == request.season && cw.episode == request.episode
                        )
                    )
            }
            synchronized(lock) {
                episodeProgressCache = nextEpMap
                continueWatchingCache = remainingCw
            }
            return ProgressUpdateResult(
                changed = true,
                completed = true,
                episodeProgress = nextEpMap,
                continueWatching = remainingCw,
                epKey = epKey
            )
        }

        val entry = EpisodeProgressEntry(
            positionMs = safePosition,
            durationMs = safeDuration,
            updatedAt = now,
            completed = false,
            sourceId = normalizedSourceId,
            mediaId = request.mediaId,
            season = request.season,
            episode = request.episode
        )
        val nextEpMap = trimEpisodeProgress(currentEpisodeProgress + (epKey to entry))
        val cwItem = ContinueWatchingItem(
            id = request.mediaId,
            title = request.title,
            url = request.mediaUrl,
            providerName = request.providerName,
            posterUrl = request.posterUrl,
            backgroundUrl = request.backgroundUrl,
            episodePosterUrl = request.episodePosterUrl
                ?: request.allEpisodes.firstOrNull {
                    it.season == request.season && it.episode == request.episode && it.data == request.episodeData
                }?.posterUrl,
            type = request.type,
            episodeData = request.episodeData,
            episodeLabel = request.subtitle.ifBlank { null },
            season = request.season,
            episode = request.episode,
            positionMs = safePosition,
            durationMs = safeDuration,
            updatedAt = now,
            lastSourceKey = normalizedSourceId.ifBlank { null }
        )
        val nextCw = (listOf(cwItem) + currentContinueWatching.filterNot { it.id == cwItem.id })
            .take(MAX_CONTINUE_WATCHING)

        synchronized(lock) {
            episodeProgressCache = nextEpMap
            continueWatchingCache = nextCw
        }
        return ProgressUpdateResult(
            changed = true,
            completed = false,
            episodeProgress = nextEpMap,
            continueWatching = nextCw,
            epKey = epKey
        )
    }

    fun persist(
        episodeProgress: Map<String, EpisodeProgressEntry>,
        continueWatching: List<ContinueWatchingItem>
    ) {
        store.saveEpisodeProgress(episodeProgress)
        store.saveContinueWatching(continueWatching)
    }

    fun clearThrottle(epKey: String? = null) {
        if (epKey == null) lastWriteTimesMs.clear()
        else lastWriteTimesMs.remove(epKey)
    }

    private fun usableResumePair(entry: EpisodeProgressEntry): Pair<Long, Long>? {
        if (!isValidEntry(entry) || entry.completed) return null
        if (entry.positionMs < MIN_SAVE_POSITION_MS) return null
        val ratio = entry.positionMs.toFloat() / entry.durationMs.toFloat()
        if (ratio >= COMPLETION_THRESHOLD) return null
        return entry.positionMs.coerceIn(0L, entry.durationMs) to entry.durationMs
    }

    private fun isValidEntry(entry: EpisodeProgressEntry): Boolean =
        entry.durationMs > 0L && entry.positionMs >= 0L

    private fun trimEpisodeProgress(
        map: Map<String, EpisodeProgressEntry>
    ): Map<String, EpisodeProgressEntry> {
        return if (map.size > MAX_PROGRESS_RECORDS) {
            map.entries
                .sortedByDescending { it.value.updatedAt }
                .take(MAX_PROGRESS_RECORDS)
                .associate { it.toPair() }
        } else {
            map
        }
    }

    companion object {
        const val COMPLETION_THRESHOLD = 0.92f
        const val MIN_SAVE_POSITION_MS = 3_000L
        const val THROTTLE_INTERVAL_MS = 4_000L
        const val MAX_PROGRESS_RECORDS = 500
        const val MAX_CONTINUE_WATCHING = 80
    }
}
