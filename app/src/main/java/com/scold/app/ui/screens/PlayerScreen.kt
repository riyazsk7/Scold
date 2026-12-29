package com.scold.app.ui.screens

import android.app.Activity
import android.app.PictureInPictureParams
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Rational
import android.util.TypedValue
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FitScreen
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hd
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.TransferListener
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.ui.PlayerView
import com.scold.app.ScoldApp
import com.scold.app.data.model.EpisodeItem
import com.scold.app.data.model.PlayerLaunchRequest
import com.scold.app.data.model.ScoldSettings
import com.scold.app.data.model.StreamSource
import com.scold.app.ui.components.PlayerActionRegistry
import com.scold.app.ui.components.PlayerVerticalSlider
import com.scold.app.ui.components.ScoldImage
import com.scold.app.ui.components.adaptiveGlassSheen
import com.scold.app.ui.components.liquidClickable
import com.scold.app.ui.theme.ScoldColors
import kotlinx.coroutines.delay
import java.net.URI
import kotlin.math.roundToInt
import com.scold.app.ui.components.liquidStretchable

private enum class PlayerMenuTab(val label: String, val icon: ImageVector) {
    Quality("Quality", Icons.Rounded.Hd),
    Sources("Sources", Icons.Rounded.Cloud),
    Episodes("Episodes", Icons.Rounded.VideoLibrary),
    Subtitles("Subtitles", Icons.Rounded.ClosedCaption),
    Audio("Audio", Icons.Rounded.GraphicEq),
    More("More", Icons.Rounded.Tune)
}

private data class AudioTrackOption(
    val id: String,
    val label: String,
    val subtitle: String,
    val selected: Boolean,
    val group: Tracks.Group,
    val trackIndex: Int
)

/**
 * Routes video requests with sanitized video headers (Referer + derived Origin) while routing
 * external subtitle URLs cleanly with ONLY their own headers so a subtitle 403/CORS never crashes
 * video playback with ExoPlayer "Source error".
 */
@OptIn(UnstableApi::class)
private class RoutingDataSource(
    private val videoSource: DataSource,
    private val subtitleSource: DataSource,
    private val subtitleUrls: Set<String>
) : DataSource {
    private var active: DataSource = videoSource

    override fun addTransferListener(transferListener: TransferListener) {
        videoSource.addTransferListener(transferListener)
        subtitleSource.addTransferListener(transferListener)
    }

    override fun open(dataSpec: DataSpec): Long {
        val uriStr = dataSpec.uri.toString()
        active = if (uriStr in subtitleUrls) subtitleSource else videoSource
        return active.open(dataSpec)
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int =
        active.read(buffer, offset, length)

    override fun getUri(): Uri? = active.uri

    override fun getResponseHeaders(): Map<String, List<String>> = active.responseHeaders

    override fun close() {
        active.close()
    }
}

private val PlayerGlassBg: Color
    get() = when (ScoldColors.surfaceStyle) {
        "Solid" -> ScoldColors.SurfaceElevated
        "Frosted Glass" -> ScoldColors.SurfaceElevated.copy(alpha = 0.90f)
        else -> ScoldColors.GlassFill.copy(alpha = 0.72f)
    }
private val PlayerGlassBorder: Color
    get() = when (ScoldColors.surfaceStyle) {
        "Solid" -> ScoldColors.Border
        "Frosted Glass" -> ScoldColors.Border.copy(alpha = 0.85f)
        else -> Color.White.copy(alpha = if (ScoldColors.gradientsEnabled) 0.30f else 0.18f)
    }
private val PanelSurface: Color
    get() = when (ScoldColors.surfaceStyle) {
        "Solid" -> ScoldColors.Background
        "Frosted Glass" -> ScoldColors.Surface.copy(alpha = 0.96f)
        else -> ScoldColors.Background.copy(alpha = 0.92f)
    }
private val PanelSelectedRow: Color
    get() = ScoldColors.SurfaceBright
private val PanelDivider: Color
    get() = ScoldColors.Border
private val PanelActiveCream: Color
    get() = if (ScoldColors.gradientsEnabled) Color(0xFFF3EFE6) else ScoldColors.Crimson
private val PanelActiveInk: Color
    get() = if (ScoldColors.gradientsEnabled) Color(0xFF0C0D10) else Color.White
private val LiveGreen = Color(0xFF22C55E)

@OptIn(UnstableApi::class)
@Composable
fun PlayerOverlay(
    request: PlayerLaunchRequest,
    settings: ScoldSettings,
    onSaveProgress: (PlayerLaunchRequest, Long, Long) -> Unit,
    onPlayNextEpisode: (PlayerLaunchRequest) -> Unit,
    onSelectEpisode: (PlayerLaunchRequest, EpisodeItem) -> Unit,
    onSourceSelected: (PlayerLaunchRequest, StreamSource) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }

    val seekMs = (settings.seekStepSeconds.coerceIn(5, 60) * 1000L)
    var activeStreamIndex by remember(request.episodeData, request.preloadedStreams) { mutableIntStateOf(0) }
    var autoQualityMode by remember(request.episodeData, request.preloadedStreams) { mutableStateOf(true) }
    val activeStream = request.preloadedStreams.getOrNull(activeStreamIndex)

    var selectedSubtitleUrl by remember(request.episodeData, request.preloadedSubtitles, settings.autoSubtitles) {
        val match = if (settings.autoSubtitles) {
            val pref = settings.preferredSubtitleLanguage.lowercase()
            request.preloadedSubtitles.firstOrNull {
                it.lang.lowercase().contains(pref)
            }?.url
        } else null
        mutableStateOf(match)
    }

    var forceAutoMime by remember(request.episodeData, activeStreamIndex) { mutableStateOf(false) }
    var retryCounter by remember(request.episodeData, activeStreamIndex) { mutableIntStateOf(0) }
    var triedServersCount by remember(request.episodeData) { mutableIntStateOf(1) }
    var recoveryNote by remember(request.episodeData, activeStreamIndex) { mutableStateOf<String?>(null) }

    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var controlsVisible by remember { mutableStateOf(true) }
    var isLocked by remember { mutableStateOf(false) }
    var positionMs by remember(request.episodeData, activeStreamIndex) { mutableLongStateOf(0L) }
    var bufferedMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var playbackSpeed by remember { mutableFloatStateOf(settings.defaultPlaybackSpeed) }
    var resizeMode by remember {
        mutableIntStateOf(
            when (settings.defaultAspectMode) {
                "Zoom" -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                "Fill" -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
            }
        )
    }
    var orientationStep by remember {
        mutableIntStateOf(
            when (settings.fullscreenOrientation) {
                "Landscape" -> 1
                "Reverse" -> 2
                else -> 0
            }
        )
    }
    var playerError by remember { mutableStateOf<String?>(null) }
    var activeMenuTab by remember { mutableStateOf<PlayerMenuTab?>(null) }
    var audioTracks by remember { mutableStateOf<List<AudioTrackOption>>(emptyList()) }
    var pendingResumeSeekMs by remember(request.episodeData, activeStreamIndex) {
        mutableStateOf(
            if (request.startPositionMs > 2_000L && !request.type.contains("Live", ignoreCase = true)) {
                request.startPositionMs
            } else null
        )
    }
    var bufferingStalled by remember(request.episodeData, activeStreamIndex, retryCounter) { mutableStateOf(false) }

    // Gesture feedback & interactive slider state
    var seekBadgeText by remember { mutableStateOf<String?>(null) }
    var seekBadgeIsForward by remember { mutableStateOf(true) }
    var hudIndicator by remember { mutableStateOf<Pair<Boolean, Float>?>(null) }
    var isDraggingSlider by remember { mutableStateOf(false) }

    val initialBrightness = remember(activity, context) {
        val winB = activity?.window?.attributes?.screenBrightness ?: -1f
        if (winB in 0f..1f) winB
        else runCatching {
            val sysB = Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)
            (sysB / 255f).coerceIn(0.02f, 1f)
        }.getOrDefault(0.5f)
    }
    var brightnessLevel by remember { mutableFloatStateOf(initialBrightness) }

    val maxMusicVol = remember(audioManager) {
        audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 15
    }
    val initialVolume = remember(audioManager, maxMusicVol) {
        audioManager?.let {
            (it.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxMusicVol.toFloat()).coerceIn(0f, 1f)
        } ?: 0.5f
    }
    var volumeLevel by remember { mutableFloatStateOf(initialVolume) }

    val applyBrightness: (Float) -> Unit = { target ->
        val clamped = target.coerceIn(0.02f, 1f)
        brightnessLevel = clamped
        activity?.window?.let { win ->
            val lp = win.attributes
            lp.screenBrightness = clamped
            win.attributes = lp
        }
        hudIndicator = false to clamped
    }

    val applyVolume: (Float) -> Unit = { target ->
        val clamped = target.coerceIn(0f, 1f)
        volumeLevel = clamped
        audioManager?.setStreamVolume(
            AudioManager.STREAM_MUSIC,
            (clamped * maxMusicVol).roundToInt().coerceIn(0, maxMusicVol),
            0
        )
        hudIndicator = true to clamped
    }

    val aspectLabel = when (resizeMode) {
        AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> "Zoom"
        AspectRatioFrameLayout.RESIZE_MODE_FILL -> "Fill"
        else -> "Fit"
    }

    val trackSelector = remember(settings.preferredAudioLanguage) {
        DefaultTrackSelector(context).apply {
            val langCode = when (settings.preferredAudioLanguage.lowercase()) {
                "hindi" -> "hi"
                "japanese" -> "ja"
                "spanish" -> "es"
                "french" -> "fr"
                "korean" -> "ko"
                "tamil" -> "ta"
                "telugu" -> "te"
                else -> "en"
            }
            setParameters(
                buildUponParameters()
                    .setPreferredAudioLanguage(langCode)
                    .setAllowVideoMixedMimeTypeAdaptiveness(true)
                    .setAllowVideoNonSeamlessAdaptiveness(true)
            )
        }
    }

    val exoPlayer = remember(settings.bufferingProfile, settings.hardwareAcceleration, trackSelector) {
        val (minBuf, maxBuf, startBuf, rebuf) = when (settings.bufferingProfile) {
            "Low Latency" -> listOf(5_000, 22_000, 1_000, 2_000)
            "Smooth" -> listOf(25_000, 90_000, 3_000, 5_000)
            else -> listOf(15_000, 55_000, 1_500, 3_000)
        }
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(minBuf, maxBuf, startBuf, rebuf)
            .build()
        val renderersFactory = DefaultRenderersFactory(context)
            .setEnableDecoderFallback(true)
            .setExtensionRendererMode(
                if (settings.hardwareAcceleration) DefaultRenderersFactory.EXTENSION_RENDERER_MODE_ON
                else DefaultRenderersFactory.EXTENSION_RENDERER_MODE_OFF
            )
        ExoPlayer.Builder(context, renderersFactory)
            .setTrackSelector(trackSelector)
            .setLoadControl(loadControl)
            .build().apply {
                playWhenReady = true
                playbackParameters = PlaybackParameters(settings.defaultPlaybackSpeed)
            }
    }

    DisposableEffect(Unit) {
        val originalOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        val originalBrightness = activity?.window?.attributes?.screenBrightness
            ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        activity?.requestedOrientation = when (settings.fullscreenOrientation) {
            "Landscape" -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            "Reverse" -> ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE
            else -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val insetsController = activity?.window?.let {
            WindowCompat.getInsetsController(it, it.decorView)
        }
        insetsController?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insetsController?.hide(WindowInsetsCompat.Type.systemBars())

        onDispose {
            val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
            val dur = exoPlayer.duration.coerceAtLeast(0L)
            onSaveProgress(request, pos, dur)
            exoPlayer.release()
            activity?.requestedOrientation = originalOrientation
            activity?.window?.let { win ->
                val lp = win.attributes
                lp.screenBrightness = originalBrightness
                win.attributes = lp
                win.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
            insetsController?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    // Build and prepare media source whenever stream/subtitle/retry changes
    LaunchedEffect(activeStream?.url, selectedSubtitleUrl, forceAutoMime, retryCounter) {
        val stream = activeStream ?: return@LaunchedEffect
        playerError = null
        isBuffering = true
        bufferingStalled = false

        val dataSourceFactory = if (request.isOfflineLocal || stream.url.startsWith("file://")) {
            DefaultDataSource.Factory(context)
        } else {
            val ua = settings.customUserAgent.ifBlank { ScoldSettings.DEFAULT_USER_AGENT }
            val videoHeaders = buildVideoHeaders(stream, ua)
            val subObj = request.preloadedSubtitles.firstOrNull { it.url == selectedSubtitleUrl }
            val subHeaders = buildMap {
                put("User-Agent", ua)
                subObj?.headers?.forEach { (k, v) ->
                    val clean = v.replace("\r", "").replace("\n", "").trim()
                    if (k.isNotBlank() && clean.isNotBlank()) put(k.trim(), clean)
                }
            }
            val subUrls = setOfNotNull(selectedSubtitleUrl)
            val videoFactory = OkHttpDataSource.Factory(ScoldApp.instance.playerHttpClient)
                .setDefaultRequestProperties(videoHeaders)
            val subFactory = OkHttpDataSource.Factory(ScoldApp.instance.playerHttpClient)
                .setDefaultRequestProperties(subHeaders)

            DataSource.Factory {
                RoutingDataSource(
                    videoSource = videoFactory.createDataSource(),
                    subtitleSource = subFactory.createDataSource(),
                    subtitleUrls = subUrls
                )
            }
        }

        val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory)
        exoPlayer.setMediaSource(
            mediaSourceFactory.createMediaSource(
                buildMediaItem(stream, selectedSubtitleUrl, request, forceAutoMime)
            )
        )
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    // Buffering stall watchdog
    LaunchedEffect(isBuffering, durationMs, playerError, activeStreamIndex, retryCounter) {
        if (isBuffering && playerError == null) {
            delay(14_000L)
            if (isBuffering && playerError == null) {
                bufferingStalled = true
            }
        } else {
            bufferingStalled = false
        }
    }

    DisposableEffect(exoPlayer, request, activeStreamIndex, selectedSubtitleUrl, forceAutoMime) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onTracksChanged(tracks: Tracks) {
                val parsed = mutableListOf<AudioTrackOption>()
                var idx = 0
                tracks.groups.forEach { group ->
                    if (group.type == C.TRACK_TYPE_AUDIO) {
                        for (i in 0 until group.length) {
                            val fmt = group.getTrackFormat(i)
                            val lang = fmt.language?.takeIf { it.isNotBlank() && it != "und" }
                            val label = fmt.label?.takeIf { it.isNotBlank() }
                                ?: lang?.let { java.util.Locale.forLanguageTag(it).displayLanguage.ifBlank { it } }
                                ?: "Audio Track ${idx + 1}"
                            val channels = when (fmt.channelCount) {
                                1 -> "Mono"
                                2 -> "Stereo"
                                6 -> "5.1 Surround"
                                8 -> "7.1 Surround"
                                else -> if (fmt.channelCount > 0) "${fmt.channelCount}ch" else ""
                            }
                            val codec = fmt.sampleMimeType?.substringAfter("/")?.uppercase().orEmpty()
                            val sub = listOfNotNull(
                                lang?.uppercase(),
                                channels.takeIf { it.isNotBlank() },
                                codec.takeIf { it.isNotBlank() }
                            ).joinToString(" · ")
                            parsed.add(
                                AudioTrackOption(
                                    id = "${idx}_${lang}_${fmt.id}",
                                    label = label,
                                    subtitle = sub.ifBlank { "Embedded track" },
                                    selected = group.isTrackSelected(i),
                                    group = group,
                                    trackIndex = i
                                )
                            )
                            idx++
                        }
                    }
                }
                audioTracks = parsed
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    val dur = exoPlayer.duration
                    durationMs = if (dur > 0L && dur != C.TIME_UNSET) dur else 0L
                    playerError = null
                    recoveryNote = null
                    bufferingStalled = false

                    val resumeTarget = pendingResumeSeekMs
                    if (resumeTarget != null) {
                        pendingResumeSeekMs = null
                        if (exoPlayer.isCurrentMediaItemSeekable && durationMs > resumeTarget + 5_000L) {
                            exoPlayer.seekTo(resumeTarget)
                            positionMs = resumeTarget
                        }
                    }
                } else if (playbackState == Player.STATE_ENDED) {
                    if (settings.autoPlayNext && request.nextEpisode != null) {
                        onPlayNextEpisode(request)
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                if (selectedSubtitleUrl != null) {
                    recoveryNote = "Subtitle host failed — retrying without subtitles…"
                    selectedSubtitleUrl = null
                    return
                }
                if (!forceAutoMime && (activeStream?.isM3u8 == true || activeStream?.isDash == true)) {
                    recoveryNote = "Retrying with auto-detected stream format…"
                    forceAutoMime = true
                    return
                }
                val shouldShowPopup = settings.sourceUnavailableBehavior == "Popup" &&
                    (!request.selectedSourceKey.isNullOrBlank() || !settings.autoTryNextServer)
                if (!shouldShowPopup &&
                    settings.autoTryNextServer &&
                    request.preloadedStreams.size > 1 &&
                    triedServersCount < request.preloadedStreams.size
                ) {
                    triedServersCount++
                    activeStreamIndex = (activeStreamIndex + 1) % request.preloadedStreams.size
                    recoveryNote = "Switching to server ${activeStreamIndex + 1}/${request.preloadedStreams.size}…"
                    return
                }

                isBuffering = false
                recoveryNote = null
                playerError = if (!request.selectedSourceKey.isNullOrBlank() && settings.sourceUnavailableBehavior == "Popup") {
                    "Source \"${request.selectedSourceKey}\" is not available right now. (${formatPlaybackError(error, activeStream)})"
                } else {
                    formatPlaybackError(error, activeStream)
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose { exoPlayer.removeListener(listener) }
    }

    LaunchedEffect(exoPlayer, request) {
        var ticks = 0
        while (true) {
            positionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            bufferedMs = exoPlayer.bufferedPosition.coerceAtLeast(0L)
            val dur = exoPlayer.duration
            if (dur > 0L && dur != C.TIME_UNSET) durationMs = dur
            ticks++
            if (ticks % 10 == 0 && exoPlayer.isPlaying && durationMs > 0L) {
                onSaveProgress(request, positionMs, durationMs)
            }
            delay(500L)
        }
    }

    LaunchedEffect(controlsVisible, isPlaying, isLocked, activeMenuTab, isDraggingSlider, settings.playerAutoHideSeconds) {
        val hideSec = settings.playerAutoHideSeconds
        if (hideSec > 0 && controlsVisible && isPlaying && !isLocked && activeMenuTab == null && !isDraggingSlider) {
            delay(hideSec * 1000L)
            controlsVisible = false
        }
    }

    LaunchedEffect(seekBadgeText) {
        if (seekBadgeText != null) {
            delay(750L)
            seekBadgeText = null
        }
    }

    LaunchedEffect(hudIndicator, isDraggingSlider) {
        if (hudIndicator != null && !isDraggingSlider) {
            delay(850L)
            hudIndicator = null
        }
    }

    BackHandler {
        if (activeMenuTab != null) {
            activeMenuTab = null
        } else {
            onSaveProgress(request, exoPlayer.currentPosition.coerceAtLeast(0L), exoPlayer.duration.coerceAtLeast(0L))
            onClose()
        }
    }

    val subtitleFg = when (settings.subtitleTextColor) {
        "Yellow" -> Color(0xFFFFEB3B).toArgb()
        "Cyan" -> Color(0xFF00E5FF).toArgb()
        "Green" -> Color(0xFF4ADE80).toArgb()
        else -> Color.White.toArgb()
    }
    val subtitleBg = Color.Black.copy(alpha = settings.subtitleBgOpacity.coerceIn(0f, 1f)).toArgb()
    val edgeType = if (settings.subtitleEdgeOutline) CaptionStyleCompat.EDGE_TYPE_OUTLINE else CaptionStyleCompat.EDGE_TYPE_NONE

    val showUpNextBanner = request.nextEpisode != null &&
        durationMs > 60_000L &&
        (durationMs - positionMs) in 1..20_000L &&
        playerError == null &&
        activeMenuTab == null

    val cycleAspect: () -> Unit = {
        resizeMode = when (resizeMode) {
            AspectRatioFrameLayout.RESIZE_MODE_FIT -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
            AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_FILL
            else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
        }
    }

    val cycleOrientation: () -> Unit = {
        orientationStep = (orientationStep + 1) % 3
        activity?.requestedOrientation = when (orientationStep) {
            1 -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            2 -> ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE
            else -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }
    }

    val enterPip: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && activity != null) {
            runCatching {
                val params = PictureInPictureParams.Builder()
                    .setAspectRatio(Rational(16, 9))
                    .build()
                activity.enterPictureInPictureMode(params)
            }.onFailure {
                Toast.makeText(context, "PiP not supported on this device", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "PiP requires Android 8.0+", Toast.LENGTH_SHORT).show()
        }
    }

    val episodeSubtitle = remember(request.season, request.episode, request.subtitle, request.providerName) {
        when {
            request.subtitle.isNotBlank() -> request.subtitle.replace("•", "·")
            request.season != null && request.episode != null -> "S${request.season} E${request.episode}"
            else -> request.providerName
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(isLocked, settings.doubleTapToSeek, seekMs, durationMs, activeMenuTab) {
                detectTapGestures(
                    onTap = {
                        if (activeMenuTab != null) {
                            activeMenuTab = null
                        } else {
                            controlsVisible = !controlsVisible
                        }
                    },
                    onDoubleTap = { offset ->
                        if (isLocked || !settings.doubleTapToSeek || activeMenuTab != null) return@detectTapGestures
                        val forward = offset.x > size.width / 2f
                        val cur = exoPlayer.currentPosition.coerceAtLeast(0L)
                        val target = if (forward) {
                            if (durationMs > 0L) (cur + seekMs).coerceAtMost(durationMs) else cur + seekMs
                        } else {
                            (cur - seekMs).coerceAtLeast(0L)
                        }
                        exoPlayer.seekTo(target)
                        positionMs = target
                        seekBadgeIsForward = forward
                        seekBadgeText = if (forward) "+${settings.seekStepSeconds}s" else "-${settings.seekStepSeconds}s"
                    }
                )
            }
            .pointerInput(
                isLocked,
                activeMenuTab,
                settings.playerBrightnessGesture,
                settings.playerVolumeGesture,
                settings.playerGestureSensitivity
            ) {
                if (!settings.playerBrightnessGesture && !settings.playerVolumeGesture) return@pointerInput
                var gestureIsRight = false
                detectVerticalDragGestures(
                    onDragStart = { offset ->
                        if (isLocked || activeMenuTab != null) return@detectVerticalDragGestures
                        gestureIsRight = offset.x > size.width / 2f
                        if (gestureIsRight && settings.playerVolumeGesture && audioManager != null) {
                            volumeLevel = (audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxMusicVol.toFloat()).coerceIn(0f, 1f)
                            isDraggingSlider = true
                        } else if (!gestureIsRight && settings.playerBrightnessGesture) {
                            isDraggingSlider = true
                        }
                    },
                    onDragEnd = { isDraggingSlider = false },
                    onDragCancel = { isDraggingSlider = false },
                    onVerticalDrag = { change, dragAmount ->
                        if (isLocked || activeMenuTab != null) return@detectVerticalDragGestures
                        val delta = (-dragAmount / size.height.coerceAtLeast(1)) * (1.35f * settings.playerGestureSensitivity.coerceIn(0.5f, 2.0f))
                        if (gestureIsRight && settings.playerVolumeGesture && audioManager != null) {
                            change.consume()
                            applyVolume(volumeLevel + delta)
                        } else if (!gestureIsRight && settings.playerBrightnessGesture) {
                            change.consume()
                            applyBrightness(brightnessLevel + delta)
                        }
                    }
                )
            }
    ) {
        // Video Surface
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    this.resizeMode = resizeMode
                    subtitleView?.setFixedTextSize(TypedValue.COMPLEX_UNIT_SP, settings.subtitleSizeSp)
                    subtitleView?.setStyle(
                        CaptionStyleCompat(
                            subtitleFg,
                            subtitleBg,
                            android.graphics.Color.TRANSPARENT,
                            edgeType,
                            android.graphics.Color.BLACK,
                            null
                        )
                    )
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            update = { view ->
                view.resizeMode = resizeMode
                view.subtitleView?.setFixedTextSize(TypedValue.COMPLEX_UNIT_SP, settings.subtitleSizeSp)
                view.subtitleView?.setStyle(
                    CaptionStyleCompat(
                        subtitleFg,
                        subtitleBg,
                        android.graphics.Color.TRANSPARENT,
                        edgeType,
                        android.graphics.Color.BLACK,
                        null
                    )
                )
            },
            modifier = Modifier.fillMaxSize()
        )

        // Buffering spinner when controls are hidden
        if (isBuffering && playerError == null && !controlsVisible && activeMenuTab == null) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.8.dp,
                    modifier = Modifier.size(46.dp)
                )
                recoveryNote?.let { note ->
                    Surface(
                        shape = CircleShape,
                        color = PlayerGlassBg,
                        border = BorderStroke(0.7.dp, PlayerGlassBorder)
                    ) {
                        Text(
                            note,
                            color = Color.White,
                            fontSize = 11.5.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Double-tap seek feedback pill
        AnimatedVisibility(
            visible = seekBadgeText != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(if (seekBadgeIsForward) Alignment.CenterEnd else Alignment.CenterStart)
                .padding(horizontal = 84.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = PlayerGlassBg,
                border = BorderStroke(0.85.dp, PlayerGlassBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        if (seekBadgeIsForward) Icons.Rounded.Forward10 else Icons.Rounded.Replay10,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp).liquidStretchable()
                    )
                    Text(seekBadgeText.orEmpty(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }

        // Volume / Brightness swipe HUD (only when persistent side slider for that side is not already visible)
        val hudIsVol = hudIndicator?.first == true
        val hudSideAlreadyVisible = controlsVisible && settings.playerShowSideSliders &&
            ((hudIsVol && settings.playerVolumeGesture) || (!hudIsVol && settings.playerBrightnessGesture))
        AnimatedVisibility(
            visible = hudIndicator != null && !hudSideAlreadyVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(if (hudIsVol) Alignment.CenterEnd else Alignment.CenterStart)
                .displayCutoutPadding()
                .padding(horizontal = 24.dp)
        ) {
            val (isVol, level) = hudIndicator ?: (true to 0f)
            PlayerVerticalSlider(
                value = level,
                isVolume = isVol,
                controlsOpacity = settings.playerControlsOpacity,
                buttonShape = settings.playerButtonShape,
                accentGlow = settings.playerSeekBarStyle == "Accent Glow",
                onValueChange = { if (isVol) applyVolume(it) else applyBrightness(it) },
                onDragActiveChange = { isDraggingSlider = it }
            )
        }

        // Error overlay with recovery actions
        if (playerError != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xD8050608)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .padding(28.dp)
                        .widthIn(max = 460.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(PanelSurface, RoundedCornerShape(24.dp))
                        .border(0.9.dp, PlayerGlassBorder, RoundedCornerShape(24.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = ScoldColors.Danger,
                        modifier = Modifier.size(34.dp).liquidStretchable()
                    )
                    Text(
                        "Unable to play this source",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Text(
                        playerError.orEmpty(),
                        color = ScoldColors.TextSecondary,
                        fontSize = 12.5.sp,
                        textAlign = TextAlign.Center
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (request.preloadedStreams.size > 1) {
                            Button(
                                onClick = {
                                    triedServersCount = 1
                                    activeStreamIndex = (activeStreamIndex + 1) % request.preloadedStreams.size
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
                            ) {
                                Text("Next Server", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            }
                        }
                        OutlinedButton(
                            onClick = { retryCounter++ },
                            shape = CircleShape,
                            border = BorderStroke(0.9.dp, PlayerGlassBorder)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp).liquidStretchable())
                            Spacer(Modifier.width(5.dp))
                            Text("Retry", color = Color.White, fontSize = 12.5.sp)
                        }
                        activeStream?.let { s ->
                            OutlinedButton(
                                onClick = { openExternalPlayer(context, s, request.title) },
                                shape = CircleShape,
                                border = BorderStroke(0.9.dp, PlayerGlassBorder)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp).liquidStretchable())
                                Spacer(Modifier.width(5.dp))
                                Text("External", color = Color.White, fontSize = 12.5.sp)
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            onSaveProgress(request, exoPlayer.currentPosition.coerceAtLeast(0L), exoPlayer.duration.coerceAtLeast(0L))
                            onClose()
                        },
                        shape = CircleShape,
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.2f))
                    ) {
                        Text("Close Player", color = ScoldColors.TextSecondary, fontSize = 12.sp)
                    }
                }
            }
        }

        // Fully Customizable Watching UI Controls Overlay (5 layouts, 3-section icon placement, live side sliders)
        AnimatedVisibility(
            visible = controlsVisible && playerError == null && activeMenuTab == null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            val layout = settings.playerLayoutStyle
            val isMinimalLayout = layout == "Minimal Clean"
            val isNetflixLayout = layout == "Netflix Classic"
            val isAppleLayout = layout == "Apple TV"
            val isCompactLayout = layout == "Compact Pro"
            val btnShape: Shape = PlayerActionRegistry.resolveShape(settings.playerButtonShape, 14.dp)
            val isMinimalBtn = settings.playerButtonShape == "Minimal" || isMinimalLayout
            val opacity = settings.playerControlsOpacity.coerceIn(0.35f, 1.0f)

            val surfaceBg = when {
                isMinimalLayout -> Color.Transparent
                isNetflixLayout -> Color(0xFF0A0C10).copy(alpha = (opacity * 0.76f).coerceIn(0.28f, 0.88f))
                isAppleLayout -> Color(0xFF1A202D).copy(alpha = (opacity * 0.84f).coerceIn(0.32f, 0.92f))
                else -> PlayerGlassBg.copy(alpha = (opacity * 0.95f).coerceIn(0.32f, 0.96f))
            }
            val borderStroke: BorderStroke? = when {
                isMinimalBtn || isNetflixLayout -> null
                isAppleLayout -> BorderStroke(0.95.dp, Color.White.copy(alpha = 0.28f))
                else -> BorderStroke(0.85.dp, PlayerGlassBorder)
            }
            val hPad = if (isCompactLayout) 14.dp else 20.dp
            val vPad = if (isCompactLayout) 10.dp else 14.dp
            val barHeight = if (isCompactLayout) 40.dp else 46.dp
            val cScale = settings.playerCenterButtonScale.coerceIn(0.80f, 1.25f)

            val dispatchPlayerAction: (String) -> Unit = { id ->
                when (id) {
                    "pip" -> enterPip()
                    "aspect" -> cycleAspect()
                    "rotate" -> cycleOrientation()
                    "lock" -> isLocked = true
                    "next" -> {
                        if (request.nextEpisode != null) onPlayNextEpisode(request)
                        else if (request.allEpisodes.isNotEmpty()) activeMenuTab = PlayerMenuTab.Episodes
                        else {
                            exoPlayer.seekTo(0L)
                            positionMs = 0L
                        }
                    }
                    "episodes" -> activeMenuTab = if (request.allEpisodes.isNotEmpty()) PlayerMenuTab.Episodes else PlayerMenuTab.Quality
                    "subtitles" -> activeMenuTab = PlayerMenuTab.Subtitles
                    "audio" -> activeMenuTab = PlayerMenuTab.Audio
                    "speed" -> activeMenuTab = PlayerMenuTab.More
                    "sources" -> activeMenuTab = PlayerMenuTab.Sources
                    "quality" -> activeMenuTab = PlayerMenuTab.Quality
                }
            }

            val iconTintFor: (String) -> Color = { id ->
                when {
                    id == "subtitles" && selectedSubtitleUrl != null -> ScoldColors.CrimsonBright
                    id == "next" && request.nextEpisode == null && request.allEpisodes.isEmpty() -> Color.White.copy(alpha = 0.45f)
                    else -> Color.White
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = (0.62f * opacity).coerceIn(0.28f, 0.72f)),
                            0.35f to Color.Transparent,
                            0.68f to Color.Transparent,
                            1.0f to Color.Black.copy(alpha = (0.74f * opacity).coerceIn(0.35f, 0.84f))
                        )
                    )
                    .displayCutoutPadding()
                    .padding(horizontal = hPad, vertical = vPad)
            ) {
                if (isLocked) {
                    Surface(
                        shape = btnShape,
                        color = surfaceBg,
                        border = borderStroke,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 12.dp)
                            .size(50.dp)
                            .liquidClickable(pressedScale = 0.92f, haptic = true) { isLocked = false }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Lock, contentDescription = "Unlock", tint = Color.White, modifier = Modifier.size(22.dp).liquidStretchable())
                        }
                    }
                } else {
                    // --- TOP BAR (Left Title/Logo + Right Customizable Top Icons) ---
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Surface(
                                shape = if (isMinimalLayout) CircleShape else RoundedCornerShape(if (settings.playerButtonShape == "Rounded") 18.dp else 26.dp),
                                color = if (isMinimalLayout) Color.Transparent else surfaceBg,
                                border = if (isMinimalLayout) null else borderStroke,
                                modifier = Modifier
                                    .widthIn(max = 390.dp)
                                    .let { m -> if (!isMinimalLayout) m.adaptiveGlassSheen(cornerRadius = if (settings.playerButtonShape == "Rounded") 18.dp else 26.dp, topAlpha = 0.19f, isLight = false) else m }
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        start = if (isMinimalLayout) 2.dp else 10.dp,
                                        end = if (settings.playerShowTitleLogo) 18.dp else 6.dp,
                                        top = if (isCompactLayout) 6.dp else 8.dp,
                                        bottom = if (isCompactLayout) 6.dp else 9.dp
                                    ),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .liquidClickable(pressedScale = 0.90f, haptic = true) {
                                                onSaveProgress(request, exoPlayer.currentPosition.coerceAtLeast(0L), exoPlayer.duration.coerceAtLeast(0L))
                                                onClose()
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = "Back",
                                            tint = Color.White,
                                            modifier = Modifier.size(21.dp).liquidStretchable()
                                        )
                                    }

                                    if (settings.playerShowTitleLogo) {
                                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            if (!request.logoUrl.isNullOrBlank()) {
                                                ScoldImage(
                                                    url = request.logoUrl,
                                                    contentDescription = request.title,
                                                    contentScale = ContentScale.Fit,
                                                    modifier = Modifier
                                                        .height(if (isCompactLayout) 28.dp else 34.dp)
                                                        .widthIn(min = 90.dp, max = 230.dp)
                                                )
                                            } else {
                                                Text(
                                                    text = request.title.uppercase(),
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = if (isCompactLayout) 15.sp else 18.sp,
                                                    letterSpacing = 0.6.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = episodeSubtitle,
                                                    color = Color.White.copy(alpha = 0.85f),
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                if (settings.playerShowRatingBadge && !request.contentRating.isNullOrBlank()) {
                                                    Box(
                                                        modifier = Modifier
                                                            .border(0.6.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
                                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                                    ) {
                                                        Text(
                                                            request.contentRating,
                                                            color = Color.White.copy(alpha = 0.9f),
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                    }
                                                }
                                                activeStream?.qualityLabel?.let { q ->
                                                    Box(
                                                        modifier = Modifier
                                                            .border(0.6.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
                                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                                    ) {
                                                        Text(
                                                            q,
                                                            color = Color.White.copy(alpha = 0.9f),
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (settings.playerShowRatingBadge && !request.contentRating.isNullOrBlank() && !isCompactLayout) {
                                Surface(
                                    shape = btnShape,
                                    color = surfaceBg,
                                    border = borderStroke,
                                    modifier = Modifier.padding(start = 42.dp)
                                ) {
                                    Text(
                                        text = request.contentRating,
                                        color = Color.White.copy(alpha = 0.92f),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.width(12.dp))

                        // Top-right customizable icon pill (Section 1: TOP)
                        if (settings.playerTopIcons.isNotEmpty()) {
                            Surface(
                                shape = btnShape,
                                color = surfaceBg,
                                border = borderStroke,
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .height(barHeight)
                                    .let { m -> if (!isMinimalLayout) m.adaptiveGlassSheen(cornerRadius = 24.dp, topAlpha = 0.20f, isLight = false) else m }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    settings.playerTopIcons.forEach { id ->
                                        PlayerActionRegistry.get(id)?.let { spec ->
                                            TopBarIconButton(
                                                icon = spec.icon,
                                                contentDescription = if (id == "aspect") "Aspect ($aspectLabel)" else spec.label,
                                                tint = iconTintFor(id)
                                            ) { dispatchPlayerAction(id) }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // --- LEFT INTERACTIVE BRIGHTNESS SLIDER ---
                    if (settings.playerShowSideSliders && settings.playerBrightnessGesture) {
                        PlayerVerticalSlider(
                            value = brightnessLevel,
                            isVolume = false,
                            controlsOpacity = opacity,
                            buttonShape = settings.playerButtonShape,
                            accentGlow = settings.playerSeekBarStyle == "Accent Glow",
                            onValueChange = applyBrightness,
                            onDragActiveChange = { isDraggingSlider = it },
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 4.dp)
                        )
                    }

                    // --- RIGHT INTERACTIVE VOLUME SLIDER ---
                    if (settings.playerShowSideSliders && settings.playerVolumeGesture) {
                        PlayerVerticalSlider(
                            value = volumeLevel,
                            isVolume = true,
                            controlsOpacity = opacity,
                            buttonShape = settings.playerButtonShape,
                            accentGlow = settings.playerSeekBarStyle == "Accent Glow",
                            onValueChange = applyVolume,
                            onDragActiveChange = { isDraggingSlider = it },
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 4.dp)
                        )
                    }

                    // --- CENTER CONTROLS (Section 2: CENTER icons flanking -10s / Play / +10s) ---
                    val leftCenterIcons = settings.playerCenterIcons.take((settings.playerCenterIcons.size + 1) / 2)
                    val rightCenterIcons = settings.playerCenterIcons.drop((settings.playerCenterIcons.size + 1) / 2)
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy((18 * cScale).dp)
                    ) {
                        leftCenterIcons.forEach { id ->
                            PlayerActionRegistry.get(id)?.let { spec ->
                                Surface(
                                    shape = btnShape,
                                    color = surfaceBg,
                                    border = borderStroke,
                                    modifier = Modifier
                                        .size((44 * cScale).dp)
                                        .liquidClickable(pressedScale = 0.90f, haptic = true) { dispatchPlayerAction(id) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(spec.icon, contentDescription = spec.label, tint = iconTintFor(id), modifier = Modifier.size((20 * cScale).dp).liquidStretchable())
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = btnShape,
                            color = if (isMinimalLayout) Color.Transparent else Color(0x7815171A).copy(alpha = (opacity * 0.72f).coerceIn(0.28f, 0.85f)),
                            border = if (isMinimalBtn) null else BorderStroke(0.9.dp, Color.White.copy(alpha = 0.30f)),
                            modifier = Modifier
                                .size((54 * cScale).dp)
                                .liquidClickable(pressedScale = 0.90f, haptic = true) {
                                    val target = (exoPlayer.currentPosition - seekMs).coerceAtLeast(0L)
                                    exoPlayer.seekTo(target)
                                    positionMs = target
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Replay10, contentDescription = "-${settings.seekStepSeconds}s", tint = Color.White, modifier = Modifier.size((26 * cScale).dp).liquidStretchable())
                            }
                        }

                        Box(contentAlignment = Alignment.Center) {
                            if (isBuffering && settings.playerShowBufferSpinner) {
                                CircularProgressIndicator(
                                    color = if (settings.playerSeekBarStyle == "Accent Glow") ScoldColors.CrimsonBright else Color.White,
                                    strokeWidth = 2.6.dp,
                                    modifier = Modifier.size((88 * cScale).dp)
                                )
                            }
                            Surface(
                                shape = btnShape,
                                color = if (isMinimalLayout) Color.White.copy(alpha = 0.14f) else Color(0x8A17191D).copy(alpha = (opacity * 0.88f).coerceIn(0.32f, 0.95f)),
                                border = if (isMinimalBtn) null else BorderStroke(1.0.dp, Color.White.copy(alpha = 0.36f)),
                                modifier = Modifier
                                    .size((76 * cScale).dp)
                                    .let { m -> if (!isMinimalLayout) m.adaptiveGlassSheen(cornerRadius = (38 * cScale).dp, topAlpha = 0.24f, isLight = false) else m }
                                    .liquidStretchable(maxShiftPx = 14f, maxStretch = 1.24f)
                                    .liquidClickable(pressedScale = 0.92f, haptic = true) {
                                        if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "Play/Pause",
                                        tint = Color.White,
                                        modifier = Modifier.size((40 * cScale).dp).liquidStretchable()
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = btnShape,
                            color = if (isMinimalLayout) Color.Transparent else Color(0x7815171A).copy(alpha = (opacity * 0.72f).coerceIn(0.28f, 0.85f)),
                            border = if (isMinimalBtn) null else BorderStroke(0.9.dp, Color.White.copy(alpha = 0.30f)),
                            modifier = Modifier
                                .size((54 * cScale).dp)
                                .liquidClickable(pressedScale = 0.90f, haptic = true) {
                                    val cur = exoPlayer.currentPosition.coerceAtLeast(0L)
                                    val target = if (durationMs > 0L) (cur + seekMs).coerceAtMost(durationMs) else cur + seekMs
                                    exoPlayer.seekTo(target)
                                    positionMs = target
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Forward10, contentDescription = "+${settings.seekStepSeconds}s", tint = Color.White, modifier = Modifier.size((26 * cScale).dp).liquidStretchable())
                            }
                        }

                        rightCenterIcons.forEach { id ->
                            PlayerActionRegistry.get(id)?.let { spec ->
                                Surface(
                                    shape = btnShape,
                                    color = surfaceBg,
                                    border = borderStroke,
                                    modifier = Modifier
                                        .size((44 * cScale).dp)
                                        .liquidClickable(pressedScale = 0.90f, haptic = true) { dispatchPlayerAction(id) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(spec.icon, contentDescription = spec.label, tint = iconTintFor(id), modifier = Modifier.size((20 * cScale).dp).liquidStretchable())
                                    }
                                }
                            }
                        }
                    }

                    // Buffering stall quick-recovery chip
                    AnimatedVisibility(
                        visible = bufferingStalled && playerError == null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 80.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = surfaceBg,
                            border = BorderStroke(0.85.dp, ScoldColors.Warning.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Buffering slowly…", color = Color.White, fontSize = 11.5.sp)
                                if (request.preloadedStreams.size > 1) {
                                    Text(
                                        "Switch Server",
                                        color = ScoldColors.CrimsonBright,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        modifier = Modifier.clickable {
                                            triedServersCount = 1
                                            activeStreamIndex = (activeStreamIndex + 1) % request.preloadedStreams.size
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // --- BOTTOM SEEK BAR + TIME PILL + CUSTOMIZABLE BOTTOM ICONS (Section 3: BOTTOM) ---
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter),
                        verticalArrangement = Arrangement.spacedBy(if (isCompactLayout) 6.dp else 10.dp)
                    ) {
                        ReferenceSeekBar(
                            positionMs = positionMs,
                            bufferedMs = bufferedMs,
                            durationMs = durationMs,
                            seekBarStyle = settings.playerSeekBarStyle,
                            onSeek = { targetMs ->
                                positionMs = targetMs
                                exoPlayer.seekTo(targetMs)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Left floating time pill (supports Elapsed / Total or Elapsed / -Remaining)
                            val rightTimeLabel = if (durationMs > 0L) {
                                if (settings.playerShowTimeRemaining) "-${formatTime((durationMs - positionMs).coerceAtLeast(0L))}"
                                else formatTime(durationMs)
                            } else "--:--"
                            Surface(
                                shape = btnShape,
                                color = surfaceBg,
                                border = borderStroke,
                                modifier = Modifier
                                    .height(if (isCompactLayout) 36.dp else 42.dp)
                                    .let { m -> if (!isMinimalLayout) m.adaptiveGlassSheen(cornerRadius = 22.dp, topAlpha = 0.18f, isLight = false) else m }
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 15.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${formatTime(positionMs)} / $rightTimeLabel",
                                        color = Color.White,
                                        fontSize = if (isCompactLayout) 11.sp else 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Spacer(Modifier.width(10.dp))

                            // Right cluster: Bottom customizable icons + optional live source pill
                            if (settings.playerBottomIcons.isNotEmpty() || settings.playerShowSourceBadge) {
                                Surface(
                                    shape = btnShape,
                                    color = surfaceBg,
                                    border = borderStroke,
                                    modifier = Modifier
                                        .height(barHeight)
                                        .let { m -> if (!isMinimalLayout) m.adaptiveGlassSheen(cornerRadius = 24.dp, topAlpha = 0.20f, isLight = false) else m }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        settings.playerBottomIcons.forEach { id ->
                                            PlayerActionRegistry.get(id)?.let { spec ->
                                                BottomBarIconButton(
                                                    icon = spec.icon,
                                                    contentDescription = if (id == "aspect") "Aspect ($aspectLabel)" else spec.label,
                                                    tint = iconTintFor(id)
                                                ) { dispatchPlayerAction(id) }
                                            }
                                        }

                                        if (settings.playerShowSourceBadge) {
                                            activeStream?.let { s ->
                                                Row(
                                                    modifier = Modifier
                                                        .clip(CircleShape)
                                                        .clickable { activeMenuTab = PlayerMenuTab.Sources }
                                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(7.dp)
                                                            .clip(CircleShape)
                                                            .background(LiveGreen)
                                                    )
                                                    Text(
                                                        text = s.name.ifBlank { s.source },
                                                        color = Color.White,
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.widthIn(max = 155.dp)
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(Color.White)
                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(
                                                            text = s.qualityLabel,
                                                            color = Color(0xFF0A0C0F),
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.ExtraBold
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Up Next Floating Card near end of episode
        AnimatedVisibility(
            visible = showUpNextBanner && !controlsVisible,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .displayCutoutPadding()
                .padding(22.dp)
        ) {
            request.nextEpisode?.let { next ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .background(PanelSurface, RoundedCornerShape(22.dp))
                        .border(0.9.dp, PlayerGlassBorder, RoundedCornerShape(22.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column {
                            Text("UP NEXT", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = ScoldColors.CrimsonBright, letterSpacing = 0.8.sp)
                            Text(
                                "S${next.season} E${next.episode} • ${next.name}",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = { onPlayNextEpisode(request) },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = PanelActiveCream, contentColor = PanelActiveInk)
                        ) {
                            Text("Play", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // --- EXACT REFERENCE RIGHT-SIDE SPLIT PLAYER MENU PANEL (Image 2) ---
        AnimatedVisibility(
            visible = activeMenuTab != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x99000000))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { activeMenuTab = null }
            ) {
                val tab = activeMenuTab ?: PlayerMenuTab.Quality
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .displayCutoutPadding()
                        .fillMaxHeight()
                        .fillMaxWidth(0.50f)
                        .widthIn(min = 340.dp, max = 460.dp)
                        .padding(end = 16.dp, top = 16.dp, bottom = 16.dp)
                        .animateEnterExit(
                            enter = slideInHorizontally { it / 2 },
                            exit = slideOutHorizontally { it / 2 }
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {},
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Top 6-Tab Pill Bar (Active tab = warm cream pill with dark ink!)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(PanelSurface, RoundedCornerShape(22.dp))
                            .border(0.6.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(22.dp))
                            .adaptiveGlassSheen(cornerRadius = 22.dp, topAlpha = 0.16f, isLight = false)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        PlayerMenuTab.entries.forEach { item ->
                            val selected = item == tab
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(if (selected) PanelActiveCream else Color.Transparent)
                                    .liquidStretchable(maxShiftPx = 10f, maxStretch = 1.20f)
                                    .clickable { activeMenuTab = item }
                                    .padding(vertical = 8.dp, horizontal = 2.dp)
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label,
                                    tint = if (selected) PanelActiveInk else Color(0xFFB7BBC2),
                                    modifier = Modifier.size(19.dp).liquidStretchable()
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = item.label,
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) PanelActiveInk else Color(0xFFB7BBC2),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Rounded Dark Option Card (exact radio list look from Image 2!)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .clip(RoundedCornerShape(22.dp))
                            .background(PanelSurface, RoundedCornerShape(22.dp))
                            .border(0.6.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(22.dp))
                            .adaptiveGlassSheen(cornerRadius = 22.dp, topAlpha = 0.12f, isLight = false)
                    ) {
                        when (tab) {
                            PlayerMenuTab.Quality -> {
                                val grouped = remember(request.preloadedStreams) {
                                    request.preloadedStreams
                                        .withIndex()
                                        .groupBy { it.value.qualityLabel }
                                        .entries
                                        .sortedByDescending { it.value.maxOf { s -> s.value.quality } }
                                }
                                LazyColumn {
                                    item(key = "q_auto") {
                                        RadioOptionRow(
                                            title = "Auto",
                                            subtitle = "The best that plays smoothly. Now ${activeStream?.qualityLabel ?: "Auto"}",
                                            selected = autoQualityMode,
                                            onClick = {
                                                autoQualityMode = true
                                                triedServersCount = 1
                                                activeStreamIndex = 0
                                                request.preloadedStreams.firstOrNull()?.let { onSourceSelected(request, it) }
                                                activeMenuTab = null
                                            }
                                        )
                                        if (grouped.isNotEmpty()) {
                                            HorizontalDivider(color = PanelDivider, thickness = 0.7.dp)
                                        }
                                    }
                                    itemsIndexed(grouped) { gi, entry ->
                                        val qLabel = entry.key
                                        val streamsAtQ = entry.value
                                        val firstIdx = streamsAtQ.first().index
                                        val serverNames = streamsAtQ.map { it.value.name.ifBlank { it.value.source } }.distinct().joinToString(", ")
                                        val isSelected = !autoQualityMode && activeStream?.qualityLabel == qLabel
                                        RadioOptionRow(
                                            title = qLabel,
                                            subtitle = serverNames,
                                            selected = isSelected,
                                            onClick = {
                                                autoQualityMode = false
                                                triedServersCount = 1
                                                activeStreamIndex = firstIdx
                                                onSourceSelected(request, streamsAtQ.first().value)
                                                activeMenuTab = null
                                            }
                                        )
                                        if (gi < grouped.lastIndex) {
                                            HorizontalDivider(color = PanelDivider, thickness = 0.7.dp)
                                        }
                                    }
                                }
                            }

                            PlayerMenuTab.Sources -> {
                                LazyColumn {
                                    itemsIndexed(request.preloadedStreams) { idx, stream ->
                                        val selected = idx == activeStreamIndex
                                        RadioOptionRow(
                                            title = "${stream.name.ifBlank { stream.source }} · ${stream.qualityLabel}",
                                            subtitle = "${stream.source} · ${if (stream.isM3u8) "HLS" else if (stream.isDash) "DASH" else "Direct"}",
                                            selected = selected,
                                            onClick = {
                                                autoQualityMode = false
                                                triedServersCount = 1
                                                activeStreamIndex = idx
                                                onSourceSelected(request, stream)
                                                activeMenuTab = null
                                            }
                                        )
                                        if (idx < request.preloadedStreams.lastIndex) {
                                            HorizontalDivider(color = PanelDivider, thickness = 0.7.dp)
                                        }
                                    }
                                }
                            }

                            PlayerMenuTab.Episodes -> {
                                if (request.allEpisodes.isEmpty()) {
                                    PanelEmptyState("No additional episodes for this title.")
                                } else {
                                    LazyColumn {
                                        itemsIndexed(request.allEpisodes) { idx, ep ->
                                            val selected = ep.data == request.episodeData
                                            RadioOptionRow(
                                                title = "S${ep.season} E${ep.episode} · ${ep.name}",
                                                subtitle = ep.description?.take(70) ?: "Tap to play",
                                                selected = selected,
                                                onClick = {
                                                    activeMenuTab = null
                                                    if (!selected) onSelectEpisode(request, ep)
                                                }
                                            )
                                            if (idx < request.allEpisodes.lastIndex) {
                                                HorizontalDivider(color = PanelDivider, thickness = 0.7.dp)
                                            }
                                        }
                                    }
                                }
                            }

                            PlayerMenuTab.Subtitles -> {
                                LazyColumn {
                                    item(key = "sub_off") {
                                        RadioOptionRow(
                                            title = "Off",
                                            subtitle = "Disable external subtitles",
                                            selected = selectedSubtitleUrl == null,
                                            onClick = {
                                                selectedSubtitleUrl = null
                                                activeMenuTab = null
                                            }
                                        )
                                        if (request.preloadedSubtitles.isNotEmpty()) {
                                            HorizontalDivider(color = PanelDivider, thickness = 0.7.dp)
                                        }
                                    }
                                    itemsIndexed(request.preloadedSubtitles) { idx, sub ->
                                        RadioOptionRow(
                                            title = sub.lang,
                                            subtitle = sub.url.substringAfterLast("/").substringBefore("?").take(42),
                                            selected = selectedSubtitleUrl == sub.url,
                                            onClick = {
                                                selectedSubtitleUrl = sub.url
                                                activeMenuTab = null
                                            }
                                        )
                                        if (idx < request.preloadedSubtitles.lastIndex) {
                                            HorizontalDivider(color = PanelDivider, thickness = 0.7.dp)
                                        }
                                    }
                                }
                            }

                            PlayerMenuTab.Audio -> {
                                if (audioTracks.isEmpty()) {
                                    PanelEmptyState("Default audio track is active for this stream.")
                                } else {
                                    LazyColumn {
                                        itemsIndexed(audioTracks) { idx, track ->
                                            RadioOptionRow(
                                                title = track.label,
                                                subtitle = track.subtitle,
                                                selected = track.selected,
                                                onClick = {
                                                    trackSelector.setParameters(
                                                        trackSelector.buildUponParameters()
                                                            .setOverrideForType(
                                                                TrackSelectionOverride(
                                                                    track.group.mediaTrackGroup,
                                                                    track.trackIndex
                                                                )
                                                            )
                                                    )
                                                    activeMenuTab = null
                                                }
                                            )
                                            if (idx < audioTracks.lastIndex) {
                                                HorizontalDivider(color = PanelDivider, thickness = 0.7.dp)
                                            }
                                        }
                                    }
                                }
                            }

                            PlayerMenuTab.More -> {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Text("Playback Speed", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { sp ->
                                            val sel = sp == playbackSpeed
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(CircleShape)
                                                    .background(if (sel) PanelActiveCream else Color(0xFF23252A))
                                                    .clickable {
                                                        playbackSpeed = sp
                                                        exoPlayer.playbackParameters = PlaybackParameters(sp)
                                                    }
                                                    .padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    "${sp}x",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (sel) PanelActiveInk else Color.White
                                                )
                                            }
                                        }
                                    }

                                    Text("Aspect Ratio", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf(
                                            "Fit" to AspectRatioFrameLayout.RESIZE_MODE_FIT,
                                            "Zoom" to AspectRatioFrameLayout.RESIZE_MODE_ZOOM,
                                            "Fill" to AspectRatioFrameLayout.RESIZE_MODE_FILL
                                        ).forEach { (label, mode) ->
                                            val sel = resizeMode == mode
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(CircleShape)
                                                    .background(if (sel) PanelActiveCream else Color(0xFF23252A))
                                                    .clickable { resizeMode = mode }
                                                    .padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    label,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (sel) PanelActiveInk else Color.White
                                                )
                                            }
                                        }
                                    }

                                    HorizontalDivider(color = PanelDivider, thickness = 0.7.dp)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        activeStream?.let { s ->
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(Color(0xFF23252A))
                                                    .clickable {
                                                        activeMenuTab = null
                                                        openExternalPlayer(context, s, request.title)
                                                    }
                                                    .padding(vertical = 10.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("External Player", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(Color(0xFF23252A))
                                                .clickable {
                                                    activeMenuTab = null
                                                    retryCounter++
                                                }
                                                .padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("Retry Stream", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopBarIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color = Color.White,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .liquidStretchable(maxShiftPx = 12f, maxStretch = 1.26f)
            .liquidClickable(pressedScale = 0.88f, haptic = true, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(19.dp).liquidStretchable())
    }
}

@Composable
private fun BottomBarIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color = Color.White,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .liquidStretchable(maxShiftPx = 12f, maxStretch = 1.26f)
            .liquidClickable(pressedScale = 0.88f, haptic = true, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(19.dp).liquidStretchable())
    }
}

@Composable
private fun RadioOptionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (selected) PanelSelectedRow else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Exact radio indicator matching Image 2
        if (selected) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF7D7E82)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2B2C30))
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, Color(0xFF6B6D72), CircleShape)
            )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 14.5.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                color = Color(0xFF9EA0A6),
                fontSize = 11.5.sp,
                lineHeight = 15.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PanelEmptyState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(message, color = Color(0xFF9EA0A6), fontSize = 13.sp, textAlign = TextAlign.Center)
    }
}

/**
 * Customizable full-width scrubbable seek bar supporting Capsule White, Accent Glow, Thin Line, and Segmented styles.
 */
@Composable
private fun ReferenceSeekBar(
    positionMs: Long,
    bufferedMs: Long,
    durationMs: Long,
    seekBarStyle: String = "Capsule White",
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    val activeFraction = when {
        isDragging -> dragFraction
        durationMs > 0L -> (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        else -> 0f
    }
    val bufferedFraction = if (durationMs > 0L) {
        (bufferedMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    BoxWithConstraints(
        modifier = modifier
            .height(26.dp)
            .pointerInput(durationMs) {
                if (durationMs <= 0L) return@pointerInput
                detectTapGestures { offset ->
                    val frac = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onSeek((frac * durationMs).toLong())
                }
            }
            .pointerInput(durationMs) {
                if (durationMs <= 0L) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        dragFraction = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        dragFraction = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    },
                    onDragEnd = {
                        onSeek((dragFraction * durationMs).toLong())
                        isDragging = false
                    },
                    onDragCancel = {
                        isDragging = false
                    }
                )
            },
        contentAlignment = Alignment.CenterStart
    ) {
        val trackHeight = when (seekBarStyle) {
            "Thin Line" -> if (isDragging) 4.dp else 2.5.dp
            "Segmented" -> if (isDragging) 7.5.dp else 6.dp
            else -> if (isDragging) 5.5.dp else 4.dp
        }
        val thumbSize = when (seekBarStyle) {
            "Thin Line" -> if (isDragging) 14.dp else 10.dp
            "Segmented" -> if (isDragging) 18.dp else 15.dp
            else -> if (isDragging) 17.dp else 14.dp
        }
        val usableWidth = (maxWidth - thumbSize).coerceAtLeast(0.dp)
        val fillBrush = if (seekBarStyle == "Accent Glow") {
            Brush.horizontalGradient(listOf(ScoldColors.Crimson, ScoldColors.AccentEnd))
        } else {
            Brush.horizontalGradient(listOf(Color.White, Color.White))
        }
        val thumbColor = if (seekBarStyle == "Accent Glow") ScoldColors.CrimsonBright else Color.White

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(trackHeight)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = if (seekBarStyle == "Segmented") 0.28f else 0.24f))
        )
        if (bufferedFraction > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(bufferedFraction)
                    .height(trackHeight)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = if (seekBarStyle == "Segmented") 0.56f else 0.42f))
            )
        }
        if (activeFraction > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(activeFraction)
                    .height(trackHeight)
                    .clip(CircleShape)
                    .background(fillBrush)
            )
        }
        if (durationMs > 0L) {
            Box(
                modifier = Modifier
                    .offset(x = usableWidth * activeFraction)
                    .size(thumbSize)
                    .clip(CircleShape)
                    .background(thumbColor)
            )
        }
    }
}

private fun buildVideoHeaders(stream: StreamSource, defaultUa: String): Map<String, String> {
    val blocked = setOf("host", "content-length", "connection", "transfer-encoding", "accept-encoding")
    val out = linkedMapOf<String, String>()
    stream.headers.forEach { (k, v) ->
        val key = k.trim()
        val value = v.replace("\r", "").replace("\n", "").trim()
        if (key.isNotEmpty() && value.isNotEmpty() && key.lowercase() !in blocked) {
            out[key] = value
        }
    }
    if (stream.referer.isNotBlank() && out.keys.none { it.equals("Referer", ignoreCase = true) }) {
        out["Referer"] = stream.referer.replace("\r", "").replace("\n", "").trim()
    }
    if (out.keys.none { it.equals("Origin", ignoreCase = true) }) {
        val ref = out.entries.firstOrNull { it.key.equals("Referer", ignoreCase = true) }?.value
        if (!ref.isNullOrBlank()) {
            runCatching {
                val uri = URI(ref)
                if (uri.scheme != null && uri.host != null) {
                    out["Origin"] = "${uri.scheme}://${uri.host}"
                }
            }
        }
    }
    if (out.keys.none { it.equals("User-Agent", ignoreCase = true) }) {
        out["User-Agent"] = defaultUa
    }
    return out
}

private fun buildMediaItem(
    stream: StreamSource,
    selectedSubtitleUrl: String?,
    request: PlayerLaunchRequest,
    forceAutoMime: Boolean
): MediaItem {
    val builder = MediaItem.Builder().setUri(Uri.parse(stream.url))
    if (!forceAutoMime) {
        when {
            stream.isM3u8 || stream.url.contains(".m3u8", ignoreCase = true) ->
                builder.setMimeType(MimeTypes.APPLICATION_M3U8)
            stream.isDash || stream.url.contains(".mpd", ignoreCase = true) ->
                builder.setMimeType(MimeTypes.APPLICATION_MPD)
        }
    }
    val sub = request.preloadedSubtitles.firstOrNull { it.url == selectedSubtitleUrl }
    if (sub != null) {
        val mime = when {
            sub.url.contains(".vtt", ignoreCase = true) -> MimeTypes.TEXT_VTT
            sub.url.contains(".ass", ignoreCase = true) || sub.url.contains(".ssa", ignoreCase = true) -> MimeTypes.TEXT_SSA
            else -> MimeTypes.APPLICATION_SUBRIP
        }
        val config = MediaItem.SubtitleConfiguration.Builder(Uri.parse(sub.url))
            .setMimeType(mime)
            .setLanguage(sub.lang)
            .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
            .build()
        builder.setSubtitleConfigurations(listOf(config))
    }
    return builder.build()
}

private fun formatPlaybackError(error: PlaybackException, stream: StreamSource?): String {
    val causeMsg = error.cause?.message.orEmpty()
    val host = stream?.url?.let { runCatching { URI(it).host }.getOrNull() }.orEmpty()
    val codeLabel = when (error.errorCode) {
        PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS -> "Server blocked request (${causeMsg.take(60)})"
        PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED -> "Cannot connect to $host"
        PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT -> "Connection timed out ($host)"
        PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED -> "Unsupported stream format"
        PlaybackException.ERROR_CODE_PARSING_MANIFEST_MALFORMED -> "Invalid playlist / HLS manifest"
        PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND -> "Stream URL expired or not found (404)"
        else -> error.localizedMessage ?: "Source error"
    }
    return if (host.isNotBlank() && !codeLabel.contains(host)) "$codeLabel\nHost: $host" else codeLabel
}

internal fun openExternalPlayer(context: Context, stream: StreamSource, title: String): Boolean {
    return runCatching {
        val headersList = mutableListOf<String>()
        val seenKeys = mutableSetOf<String>()
        stream.headers.forEach { (k, v) ->
            val key = k.trim()
            val value = v.replace("\r", "").replace("\n", "").trim()
            if (key.isNotEmpty() && value.isNotEmpty()) {
                headersList.add(key)
                headersList.add(value)
                seenKeys.add(key.lowercase())
            }
        }
        if (stream.referer.isNotBlank() && "referer" !in seenKeys) {
            headersList.add("Referer")
            headersList.add(stream.referer.trim())
        }
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(Uri.parse(stream.url), "video/*")
            putExtra("title", title)
            if (headersList.isNotEmpty()) {
                putExtra("headers", headersList.toTypedArray())
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Open stream in player"))
        true
    }.getOrElse {
        Toast.makeText(
            context,
            "No external video player found on this device",
            Toast.LENGTH_SHORT
        ).show()
        false
    }
}

private fun formatTime(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return if (h > 0) String.format("%d:%02d:%02d", h, m, s) else String.format("%d:%02d", m, s)
}
