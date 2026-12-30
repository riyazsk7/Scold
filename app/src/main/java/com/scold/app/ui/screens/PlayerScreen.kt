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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material.icons.rounded.KeyboardArrowDown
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
import androidx.compose.material.icons.rounded.Widgets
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import com.scold.app.data.provider.StreamUrlHelper
import kotlinx.coroutines.launch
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
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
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
import com.scold.app.ui.components.PlayerEdgeIconRail
import com.scold.app.ui.components.PlayerVerticalSlider
import com.scold.app.ui.components.ScoldImage
import com.scold.app.ui.components.adaptiveGlassSheen
import com.scold.app.ui.components.adaptiveShadow
import com.scold.app.ui.components.liquidClickable
import com.scold.app.ui.theme.ScoldColors
import kotlinx.coroutines.delay
import java.net.URI
import kotlin.math.roundToInt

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
        val normUri = runCatching { Uri.parse(uriStr).toString() }.getOrDefault(uriStr)
        active = if (uriStr in subtitleUrls || normUri in subtitleUrls) subtitleSource else videoSource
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
    isInPipMode: Boolean = false,
    onSaveProgress: (PlayerLaunchRequest, Long, Long) -> Unit,
    onPlayNextEpisode: (PlayerLaunchRequest) -> Unit,
    onSelectEpisode: (PlayerLaunchRequest, EpisodeItem) -> Unit,
    onSourceSelected: (PlayerLaunchRequest, StreamSource) -> Unit,
    onRememberSubtitleLanguage: (String) -> Unit = {},
    onRememberAudioLanguage: (String) -> Unit = {},
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }

    val seekMs = (settings.seekStepSeconds.coerceIn(5, 60) * 1000L)
    var activeStreamIndex by remember(request.episodeData, request.preloadedStreams) { mutableIntStateOf(0) }
    var autoQualityMode by remember(request.episodeData, request.preloadedStreams) { mutableStateOf(true) }
    val activeStream = request.preloadedStreams.getOrNull(activeStreamIndex)

    var selectedSubtitleUrl by remember(request.episodeData, request.preloadedSubtitles, settings.autoSubtitles, settings.preferredSubtitleLanguage, request.savedSubtitleLang) {
        val savedLang = request.savedSubtitleLang?.takeIf { it.isNotBlank() }
        val match = when {
            savedLang != null -> request.preloadedSubtitles.firstOrNull { matchesPreferredLanguage(it.lang, savedLang) }?.url
            settings.autoSubtitles -> request.preloadedSubtitles.firstOrNull {
                matchesPreferredLanguage(it.lang, settings.preferredSubtitleLanguage)
            }?.url
            else -> null
        }
        mutableStateOf(match)
    }

    val scope = rememberCoroutineScope()
    var forceAutoMime by remember(request.episodeData, activeStreamIndex) { mutableStateOf(false) }
    var headerFallbackMode by remember(request.episodeData, activeStreamIndex) { mutableIntStateOf(0) }
    var streamUrlOverride by remember(request.episodeData, activeStreamIndex) { mutableStateOf<String?>(null) }
    var mirrorAttemptIndex by remember(request.episodeData, activeStreamIndex) { mutableIntStateOf(0) }
    var isDiagnosing403 by remember(request.episodeData, activeStreamIndex) { mutableStateOf(false) }
    var diagnosed403Reason by remember(request.episodeData, activeStreamIndex) { mutableStateOf<String?>(null) }
    var autoSwitchedFromError by remember(request.episodeData) { mutableStateOf(false) }
    var audioTrackFallbackAttempted by remember(request.episodeData, activeStreamIndex) { mutableStateOf(false) }
    var retryCounter by remember(request.episodeData, activeStreamIndex) { mutableIntStateOf(0) }
    var triedServersCount by remember(request.episodeData) { mutableIntStateOf(1) }
    var recoveryNote by remember(request.episodeData, activeStreamIndex) { mutableStateOf<String?>(null) }

    var isPlaying by remember { mutableStateOf(true) }
    var isPlayWhenReady by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var controlsVisible by remember { mutableStateOf(true) }
    var isLocked by remember { mutableStateOf(false) }
    var positionMs by remember(request.episodeData) { mutableLongStateOf(0L) }
    var bufferedMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var playbackSpeed by remember(request.mediaId) {
        mutableFloatStateOf(
            request.savedPlaybackSpeed?.takeIf { it in 0.25f..3.0f } ?: settings.defaultPlaybackSpeed
        )
    }
    var resizeMode by remember(request.mediaId) {
        mutableIntStateOf(
            request.savedResizeMode?.takeIf {
                it == AspectRatioFrameLayout.RESIZE_MODE_FIT ||
                    it == AspectRatioFrameLayout.RESIZE_MODE_ZOOM ||
                    it == AspectRatioFrameLayout.RESIZE_MODE_FILL
            } ?: when (settings.defaultAspectMode) {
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
    var textTracks by remember { mutableStateOf<List<AudioTrackOption>>(emptyList()) }
    var pendingResumeSeekMs by remember(request.episodeData) {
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

    val trackSelector = remember {
        DefaultTrackSelector(context).apply {
            setParameters(
                buildUponParameters()
                    .setAllowVideoMixedMimeTypeAdaptiveness(true)
                    .setAllowVideoNonSeamlessAdaptiveness(true)
            )
        }
    }
    LaunchedEffect(trackSelector, settings.preferredAudioLanguage, settings.preferredSubtitleLanguage, settings.autoSubtitles) {
        val audioIso = langNameToIso(settings.preferredAudioLanguage)
        val subIso = if (settings.autoSubtitles) langNameToIso(settings.preferredSubtitleLanguage) else null
        trackSelector.setParameters(
            trackSelector.buildUponParameters()
                .setPreferredAudioLanguage(audioIso)
                .setPreferredTextLanguage(subIso)
        )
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
                else DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER
            )
        ExoPlayer.Builder(context, renderersFactory)
            .setTrackSelector(trackSelector)
            .setLoadControl(loadControl)
            .build().apply {
                playWhenReady = true
                playbackParameters = PlaybackParameters(settings.defaultPlaybackSpeed)
            }
    }

    val latestRequest by rememberUpdatedState(request)
    val latestPlayer by rememberUpdatedState(exoPlayer)

    DisposableEffect(exoPlayer) {
        onDispose {
            val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
            val dur = exoPlayer.duration.coerceAtLeast(0L)
            onSaveProgress(latestRequest, pos, dur)
            exoPlayer.release()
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

    // Build and prepare media source whenever stream/subtitle/retry/header mode/mirror changes
    LaunchedEffect(exoPlayer, activeStream?.url, streamUrlOverride, selectedSubtitleUrl, forceAutoMime, headerFallbackMode, retryCounter, request.isLoadingStreams, request.streamLoadError) {
        val rawStream = activeStream
        if (rawStream == null) {
            if (request.isLoadingStreams) {
                isBuffering = true
                bufferingStalled = false
                playerError = null
                return@LaunchedEffect
            }
            isBuffering = false
            bufferingStalled = false
            playerError = request.streamLoadError ?: "No playable streams available for this title."
            return@LaunchedEffect
        }
        val effectiveUrl = streamUrlOverride ?: StreamUrlHelper.normalizeStreamUrl(rawStream.url)
        val stream = if (effectiveUrl != rawStream.url) rawStream.copy(url = effectiveUrl) else rawStream

        // Preserve current playback position before swapping stream/subtitles/fallback headers
        val livePos = exoPlayer.currentPosition.coerceAtLeast(0L)
        if (livePos > 2_000L && !request.type.contains("Live", ignoreCase = true)) {
            pendingResumeSeekMs = livePos
        }

        playerError = null
        isBuffering = exoPlayer.playWhenReady
        bufferingStalled = false

        val dataSourceFactory = if (request.isOfflineLocal || stream.url.startsWith("file://")) {
            DefaultDataSource.Factory(context)
        } else {
            val ua = settings.customUserAgent.ifBlank { ScoldSettings.DEFAULT_USER_AGENT }
            val videoHeaders = buildVideoHeaders(stream, ua, headerFallbackMode)
            val subHeaders = linkedMapOf<String, String>()
            request.preloadedSubtitles.forEach { sItem ->
                sItem.headers.forEach { (k, v) ->
                    val clean = v.replace("\r", "").replace("\n", "").trim()
                    if (k.isNotBlank() && clean.isNotBlank() && subHeaders.keys.none { it.equals(k.trim(), ignoreCase = true) }) {
                        subHeaders[k.trim()] = clean
                    }
                }
            }
            if (stream.referer.isNotBlank() && subHeaders.keys.none { it.equals("Referer", ignoreCase = true) }) {
                subHeaders["Referer"] = stream.referer.trim()
            }
            if (subHeaders.keys.none { it.equals("User-Agent", ignoreCase = true) }) {
                subHeaders["User-Agent"] = ua
            }
            val subUrls = buildSet {
                request.preloadedSubtitles.forEach { sItem ->
                    add(sItem.url)
                    runCatching { add(Uri.parse(sItem.url).toString()) }
                }
            }
            val videoFactory: DataSource.Factory = when (headerFallbackMode) {
                3, 4 -> DefaultHttpDataSource.Factory()
                    .setUserAgent(
                        if (headerFallbackMode == 4) StreamUrlHelper.ALT_MEDIA_USER_AGENT else ua
                    )
                    .setAllowCrossProtocolRedirects(true)
                    .setConnectTimeoutMs(15_000)
                    .setReadTimeoutMs(30_000)
                    .setDefaultRequestProperties(videoHeaders.filterKeys { !it.equals("User-Agent", ignoreCase = true) })
                1, 2 -> OkHttpDataSource.Factory(ScoldApp.instance.playerFallbackHttpClient)
                    .setDefaultRequestProperties(videoHeaders)
                else -> OkHttpDataSource.Factory(ScoldApp.instance.playerHttpClient)
                    .setDefaultRequestProperties(videoHeaders)
            }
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
        isPlayWhenReady = true
    }

    // Buffering stall watchdog (only active when playback is NOT paused and a stream is active)
    LaunchedEffect(isBuffering, isPlayWhenReady, durationMs, playerError, activeStreamIndex, retryCounter, activeStream?.url) {
        if (isBuffering && isPlayWhenReady && playerError == null && activeStream != null) {
            delay(14_000L)
            if (isBuffering && isPlayWhenReady && playerError == null && activeStream != null) {
                bufferingStalled = true
            }
        } else {
            bufferingStalled = false
        }
    }

    DisposableEffect(exoPlayer, request, activeStreamIndex, streamUrlOverride, selectedSubtitleUrl, forceAutoMime, headerFallbackMode, mirrorAttemptIndex, audioTrackFallbackAttempted) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                isPlayWhenReady = playWhenReady
                if (!playWhenReady) {
                    bufferingStalled = false
                }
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
                val parsedText = mutableListOf<AudioTrackOption>()
                var tIdx = 0
                tracks.groups.forEach { group ->
                    if (group.type == C.TRACK_TYPE_TEXT) {
                        for (i in 0 until group.length) {
                            val fmt = group.getTrackFormat(i)
                            val lang = fmt.language?.takeIf { it.isNotBlank() && it != "und" }
                            val label = fmt.label?.takeIf { it.isNotBlank() }
                                ?: lang?.let { java.util.Locale.forLanguageTag(it).displayLanguage.ifBlank { it } }
                                ?: "Subtitle ${tIdx + 1}"
                            val mime = fmt.sampleMimeType?.substringAfter("/")?.uppercase().orEmpty()
                            val sub = listOfNotNull(
                                lang?.uppercase(),
                                mime.takeIf { it.isNotBlank() }
                            ).joinToString(" · ")
                            parsedText.add(
                                AudioTrackOption(
                                    id = "txt_${tIdx}_${lang}_${fmt.id}",
                                    label = label,
                                    subtitle = sub.ifBlank { "Embedded caption" },
                                    selected = group.isTrackSelected(i),
                                    group = group,
                                    trackIndex = i
                                )
                            )
                            tIdx++
                        }
                    }
                }
                audioTracks = parsed
                textTracks = parsedText
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING && exoPlayer.playWhenReady
                if (playbackState == Player.STATE_READY) {
                    val dur = exoPlayer.duration
                    durationMs = if (dur > 0L && dur != C.TIME_UNSET) dur else 0L
                    playerError = null
                    recoveryNote = null
                    bufferingStalled = false
                    // Save working fallback server so future plays skip the broken 403 source
                    if (autoSwitchedFromError && activeStream != null) {
                        autoSwitchedFromError = false
                        onSourceSelected(request, activeStream)
                    }

                    val resumeTarget = pendingResumeSeekMs
                    if (resumeTarget != null) {
                        pendingResumeSeekMs = null
                        if (exoPlayer.isCurrentMediaItemSeekable && durationMs > resumeTarget + 5_000L) {
                            exoPlayer.seekTo(resumeTarget)
                            positionMs = resumeTarget
                        }
                    }
                } else if (playbackState == Player.STATE_ENDED) {
                    bufferingStalled = false
                    if (settings.autoPlayNext && request.nextEpisode != null) {
                        onPlayNextEpisode(request)
                    }
                }
            }

            private fun switchToNextServerOrFail(reasonText: String, error: PlaybackException) {
                if (request.preloadedStreams.size > 1 && triedServersCount < request.preloadedStreams.size) {
                    autoSwitchedFromError = true
                    triedServersCount++
                    headerFallbackMode = 0
                    streamUrlOverride = null
                    mirrorAttemptIndex = 0
                    diagnosed403Reason = null
                    audioTrackFallbackAttempted = false
                    val nextIdx = (activeStreamIndex + 1) % request.preloadedStreams.size
                    activeStreamIndex = nextIdx
                    val nextName = request.preloadedStreams.getOrNull(nextIdx)?.name?.ifBlank { "Server ${nextIdx + 1}" }
                        ?: "Server ${nextIdx + 1}"
                    recoveryNote = "$reasonText — trying $nextName (${nextIdx + 1}/${request.preloadedStreams.size})…"
                    return
                }
                isBuffering = false
                bufferingStalled = false
                recoveryNote = null
                val host = (streamUrlOverride ?: activeStream?.url)?.let { runCatching { URI(it).host }.getOrNull() }.orEmpty()
                val detail = if (host.isNotBlank()) "$reasonText (Host: $host)" else reasonText
                playerError = if (!request.selectedSourceKey.isNullOrBlank()) {
                    "Source \"${request.selectedSourceKey}\" is not available right now. $detail"
                } else {
                    detail.ifBlank { formatPlaybackError(error, activeStream) }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                val msgBlob = "${error.message.orEmpty()} ${error.cause?.message.orEmpty()}"
                val httpCause = error.cause as? HttpDataSource.HttpDataSourceException
                val failedUri = httpCause?.dataSpec?.uri?.toString().orEmpty()
                val isSubtitleFailure = selectedSubtitleUrl != null && (
                    failedUri == selectedSubtitleUrl ||
                        failedUri == runCatching { Uri.parse(selectedSubtitleUrl).toString() }.getOrNull() ||
                        (failedUri.isNotBlank() && (failedUri.endsWith(".srt", true) || failedUri.endsWith(".vtt", true) || failedUri.endsWith(".ass", true)))
                    )
                if (isSubtitleFailure) {
                    recoveryNote = "Subtitle host failed — retrying without subtitles…"
                    selectedSubtitleUrl = null
                    return
                }

                // Smart HTTP 403 handling: diagnose rate-limits/Cloudflare immediately,
                // try clean headers / media-player UA / official Pixeldrain mirrors,
                // then auto-switch to the next working server (and remember it!).
                val statusCode = (error.cause as? HttpDataSource.InvalidResponseCodeException)?.responseCode
                val isHttp403 = statusCode == 403 ||
                    (error.errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS && statusCode == null && msgBlob.contains("Response code: 403"))
                if (isHttp403 && !request.isOfflineLocal) {
                    val currentUrl = streamUrlOverride ?: activeStream?.url.orEmpty()
                    if (headerFallbackMode == 0 && !isDiagnosing403 && currentUrl.isNotBlank()) {
                        isDiagnosing403 = true
                        recoveryNote = "Checking source availability…"
                        val probeIndex = activeStreamIndex
                        val ua = settings.customUserAgent.ifBlank { ScoldSettings.DEFAULT_USER_AGENT }
                        scope.launch {
                            val diag = StreamUrlHelper.diagnoseHttp403(
                                ScoldApp.instance.playerFallbackHttpClient,
                                currentUrl,
                                mapOf("User-Agent" to ua)
                            )
                            isDiagnosing403 = false
                            if (activeStreamIndex != probeIndex) return@launch
                            diagnosed403Reason = diag.humanReason
                            if (diag.isRateLimitedOrCaptcha || diag.isCloudflareChallenge) {
                                switchToNextServerOrFail(diag.humanReason, error)
                            } else {
                                recoveryNote = "Retrying cleanly without cookies…"
                                headerFallbackMode = 1
                            }
                        }
                        return
                    }
                    if (headerFallbackMode < 4) {
                        val nextMode = headerFallbackMode + 1
                        recoveryNote = when (nextMode) {
                            1 -> "Retrying cleanly without cookies…"
                            2 -> "Retrying with media-player agent…"
                            3 -> "Retrying with direct host headers…"
                            else -> "Retrying with alternate network stack…"
                        }
                        headerFallbackMode = nextMode
                        return
                    }
                    val baseUrl = activeStream?.url.orEmpty()
                    if (baseUrl.isNotBlank() && StreamUrlHelper.isPixeldrainUrl(baseUrl)) {
                        val mirrors = StreamUrlHelper.getAlternateMirrorUrls(baseUrl)
                        if (mirrorAttemptIndex < mirrors.size) {
                            val mirror = mirrors[mirrorAttemptIndex]
                            mirrorAttemptIndex++
                            streamUrlOverride = mirror
                            headerFallbackMode = 2
                            val mirrorHost = runCatching { URI(mirror).host }.getOrNull().orEmpty()
                            recoveryNote = "Trying official mirror ($mirrorHost)…"
                            return
                        }
                    }
                    val reason = diagnosed403Reason ?: "Server blocked request (403)"
                    switchToNextServerOrFail(reason, error)
                    return
                }

                // Auto-switch to a supported audio track if current track codec (e.g. EAC3) is unsupported
                val isAudioCodecUnsupported = error.errorCode == PlaybackException.ERROR_CODE_DECODER_INIT_FAILED ||
                    error.errorCode == PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED ||
                    msgBlob.contains("MediaCodecAudioRenderer", ignoreCase = true) ||
                    msgBlob.contains("NO_UNSUPPORTED_TYPE", ignoreCase = true)
                if (isAudioCodecUnsupported && !audioTrackFallbackAttempted) {
                    val fallbackTrack = exoPlayer.currentTracks.groups
                        .filter { it.type == C.TRACK_TYPE_AUDIO }
                        .firstNotNullOfOrNull { group ->
                            (0 until group.length).firstOrNull { i ->
                                !group.isTrackSelected(i) && group.isTrackSupported(i)
                            }?.let { i -> group to i }
                        }
                    if (fallbackTrack != null) {
                        audioTrackFallbackAttempted = true
                        recoveryNote = "Audio codec unsupported — switching track…"
                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                            .buildUpon()
                            .setOverrideForType(
                                TrackSelectionOverride(fallbackTrack.first.mediaTrackGroup, fallbackTrack.second)
                            )
                            .build()
                        exoPlayer.prepare()
                        exoPlayer.playWhenReady = true
                        return
                    }
                }
                val isAdaptiveUrl = activeStream?.let {
                    it.isM3u8 || it.isDash ||
                        it.url.contains(".m3u8", ignoreCase = true) ||
                        it.url.contains(".mpd", ignoreCase = true)
                } == true
                if (!forceAutoMime && isAdaptiveUrl) {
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
                    switchToNextServerOrFail("Server unavailable", error)
                    return
                }

                isBuffering = false
                bufferingStalled = false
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

    LaunchedEffect(exoPlayer, request, isPlaying, controlsVisible) {
        var elapsedMs = 0L
        while (true) {
            val playing = exoPlayer.isPlaying
            if (playing || controlsVisible) {
                val curPos = exoPlayer.currentPosition.coerceAtLeast(0L)
                if (curPos != positionMs) positionMs = curPos
                val curBuf = exoPlayer.bufferedPosition.coerceAtLeast(0L)
                if (curBuf != bufferedMs) bufferedMs = curBuf
                val dur = exoPlayer.duration
                if (dur > 0L && dur != C.TIME_UNSET && dur != durationMs) durationMs = dur
            }
            val stepMs = when {
                playing && controlsVisible -> 400L
                playing -> 1000L
                else -> 1500L
            }
            if (playing && durationMs > 0L) {
                elapsedMs += stepMs
                if (elapsedMs >= 5000L) {
                    elapsedMs = 0L
                    onSaveProgress(request, positionMs, durationMs)
                }
            }
            delay(stepMs)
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
            .pointerInput(exoPlayer, isLocked, isInPipMode, settings.doubleTapToSeek, seekMs, durationMs, activeMenuTab) {
                if (isInPipMode) return@pointerInput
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
                        val cur = latestPlayer.currentPosition.coerceAtLeast(0L)
                        val target = if (forward) {
                            if (durationMs > 0L) (cur + seekMs).coerceAtMost(durationMs) else cur + seekMs
                        } else {
                            (cur - seekMs).coerceAtLeast(0L)
                        }
                        latestPlayer.seekTo(target)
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

        // Buffering / direct-stream-loading spinner (uses customizable reload icon from Settings)
        if ((request.isLoadingStreams && activeStream == null) ||
            (isBuffering && playerError == null && !controlsVisible && activeMenuTab == null)
        ) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                com.scold.app.ui.components.ReloadIconGraphic(
                    style = settings.reloadIconStyle,
                    size = 44.dp,
                    color = ScoldColors.CrimsonBright,
                    secondaryColor = Color.White,
                    isSpinning = true
                )
                val statusHint = if (request.isLoadingStreams && activeStream == null) {
                    request.loadingStatusText.ifBlank { "Loading stream…" }
                } else recoveryNote
                statusHint?.takeIf { it.isNotBlank() }?.let { note ->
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
                        modifier = Modifier.size(20.dp)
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

        // Error overlay with recovery actions (scrollable so Close Player never clips in landscape)
        if (!isInPipMode && playerError != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xD8050608))
                    .displayCutoutPadding()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 480.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(PanelSurface, RoundedCornerShape(24.dp))
                        .border(0.9.dp, PlayerGlassBorder, RoundedCornerShape(24.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 22.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = ScoldColors.Danger,
                        modifier = Modifier.size(30.dp)
                    )
                    Text(
                        "Unable to play this source",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.5.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        playerError.orEmpty(),
                        color = ScoldColors.TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 16.5.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (request.preloadedStreams.size > 1) {
                            Button(
                                onClick = {
                                    triedServersCount = 1
                                    headerFallbackMode = 0
                                    audioTrackFallbackAttempted = false
                                    activeStreamIndex = (activeStreamIndex + 1) % request.preloadedStreams.size
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
                            ) {
                                Text("Next Server", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                headerFallbackMode = 0
                                audioTrackFallbackAttempted = false
                                retryCounter++
                            },
                            shape = CircleShape,
                            border = BorderStroke(0.9.dp, PlayerGlassBorder)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Retry", color = Color.White, fontSize = 12.sp)
                        }
                        activeStream?.let { s ->
                            OutlinedButton(
                                onClick = { openExternalPlayer(context, s, request.title) },
                                shape = CircleShape,
                                border = BorderStroke(0.9.dp, PlayerGlassBorder)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("External", color = Color.White, fontSize = 12.sp)
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                onSaveProgress(request, exoPlayer.currentPosition.coerceAtLeast(0L), exoPlayer.duration.coerceAtLeast(0L))
                                onClose()
                            },
                            shape = CircleShape,
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.24f))
                        ) {
                            Text("Close Player", color = ScoldColors.TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Fully Customizable Watching UI Controls Overlay (5 layouts, 3-section icon placement, live side sliders)
        AnimatedVisibility(
            visible = !isInPipMode && controlsVisible && playerError == null && activeMenuTab == null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            val opacity = settings.playerControlsOpacity.coerceIn(0.35f, 1.0f)
            val design = PlayerActionRegistry.resolveDesignSpec(
                layoutStyle = settings.playerLayoutStyle,
                seekBarStyle = settings.playerSeekBarStyle,
                opacity = opacity,
                seekBarHeightOverride = settings.playerSeekBarHeight,
                controlBarStyle = settings.playerControlBarStyle,
                scrimStrength = settings.playerScrimStrength
            )
            val isMinimalLayout = design.isFlatControls
            val btnShape: Shape = PlayerActionRegistry.resolveShape(settings.playerButtonShape, 14.dp)
            val isMinimalBtn = settings.playerButtonShape == "Minimal" || design.isFlatControls
            val surfaceBg = design.panelBg
            val borderStroke: BorderStroke? = if (isMinimalBtn) null else design.panelBorder
            val hPad = 20.dp
            val vPad = 14.dp
            val barHeight = 46.dp
            val cScale = settings.playerCenterButtonScale.coerceIn(0.80f, 1.25f)
            val iScale = settings.playerIconSizeScale.coerceIn(0.80f, 1.30f)
            val showLabels = settings.playerUseIconLabels || design.useIconLabelsByDefault
            val hiddenIconIds = remember(settings.playerTopIcons, settings.playerBottomIcons, settings.playerEdgeIcons) {
                PlayerActionRegistry.hiddenIcons(settings)
            }

            val dispatchPlayerAction: (String) -> Unit = { id ->
                when (id) {
                    "pip" -> enterPip()
                    "aspect" -> cycleAspect()
                    "rotate" -> cycleOrientation()
                    "lock" -> isLocked = true
                    "next" -> {
                        if (request.nextEpisode != null) onPlayNextEpisode(request)
                        else if (request.allEpisodes.isNotEmpty()) activeMenuTab = PlayerMenuTab.Episodes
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
                    id == "subtitles" && selectedSubtitleUrl != null -> design.displayAccent
                    id == "next" && request.nextEpisode == null && request.allEpisodes.isEmpty() -> Color.White.copy(alpha = 0.45f)
                    else -> Color.White
                }
            }

            val closePlayerNow: () -> Unit = {
                onSaveProgress(request, exoPlayer.currentPosition.coerceAtLeast(0L), exoPlayer.duration.coerceAtLeast(0L))
                onClose()
            }

            val leftTimeText = formatTime(positionMs)
            val rightTimeText = if (durationMs > 0L) {
                if (settings.playerShowTimeRemaining) "-${formatTime((durationMs - positionMs).coerceAtLeast(0L))}"
                else formatTime(durationMs)
            } else "--:--"

            @Composable
            fun ActionIconWithOptionalLabel(id: String, forceLabel: Boolean = false) {
                PlayerActionRegistry.get(id)?.let { spec ->
                    val withLbl = forceLabel || showLabels
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .liquidClickable(pressedScale = 0.90f, haptic = true) { dispatchPlayerAction(id) }
                            .padding(horizontal = if (withLbl) 8.dp else 6.dp, vertical = if (withLbl) 4.dp else 6.dp)
                    ) {
                        Icon(
                            imageVector = spec.icon,
                            contentDescription = if (id == "aspect") "Aspect ($aspectLabel)" else spec.label,
                            tint = iconTintFor(id),
                            modifier = Modifier.size((20f * iScale).dp)
                        )
                        if (withLbl) {
                            Text(
                                text = spec.label,
                                color = Color.White.copy(alpha = 0.88f),
                                fontSize = (9.5f * iScale.coerceAtMost(1.15f)).sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            @Composable
            fun HiddenTabShortcutButton() {
                if (settings.playerHiddenIconsTabEnabled && hiddenIconIds.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size((34f * iScale).dp)
                            .clip(CircleShape)
                            .liquidClickable(pressedScale = 0.88f, haptic = true) { activeMenuTab = PlayerMenuTab.Hidden },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Widgets,
                            contentDescription = "Hidden Icons",
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size((18f * iScale).dp)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = design.topScrimAlpha.coerceIn(0f, 0.90f)),
                            0.35f to Color.Transparent,
                            0.68f to Color.Transparent,
                            1.0f to Color.Black.copy(alpha = design.bottomScrimAlpha.coerceIn(0f, 0.92f))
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
                            .adaptiveShadow(elevation = 10.dp, shape = btnShape, ambientAlpha = 0.65f)
                            .liquidClickable(pressedScale = 0.92f, haptic = true) { isLocked = false }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Lock, contentDescription = "Unlock", tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    }
                } else {
                    // ===== TOP BAR (Varies structurally per Layout Design!) =====
                    when (design.id) {
                        "Netflix" -> {
                            Box(modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter)) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .align(Alignment.CenterStart)
                                        .clip(CircleShape)
                                        .liquidClickable(pressedScale = 0.90f, haptic = true, onClick = closePlayerNow),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(24.dp))
                                }
                                if (settings.playerShowTitleLogo) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.align(Alignment.Center).widthIn(max = 360.dp)
                                    ) {
                                        com.scold.app.ui.components.ScoldLogoImage(url = request.logoUrl, title = request.title, alignment = Alignment.CenterStart, modifier = Modifier.widthIn(max = 190.dp).height(28.dp)) { Text(request.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                        Text(episodeSubtitle, color = Color.White.copy(alpha = 0.78f), fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                Row(
                                    modifier = Modifier.align(Alignment.CenterEnd),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    settings.playerTopIcons.forEach { id ->
                                        PlayerActionRegistry.get(id)?.let { spec ->
                                            TopBarIconButton(spec.icon, if (id == "aspect") "Aspect ($aspectLabel)" else spec.label, iconTintFor(id)) { dispatchPlayerAction(id) }
                                        }
                                    }
                                    HiddenTabShortcutButton()
                                }
                            }
                        }
                        "YouTube" -> {
                            Row(
                                modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f, fill = false)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .liquidClickable(pressedScale = 0.90f, haptic = true, onClick = closePlayerNow),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.KeyboardArrowDown, "Back", tint = Color.White, modifier = Modifier.size(28.dp))
                                    }
                                    if (settings.playerShowTitleLogo) {
                                        Column(modifier = Modifier.weight(1f, fill = false)) {
                                            com.scold.app.ui.components.ScoldLogoImage(url = request.logoUrl, title = request.title, alignment = Alignment.CenterStart, modifier = Modifier.widthIn(max = 190.dp).height(28.dp)) { Text(request.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                            Text(episodeSubtitle, color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    settings.playerTopIcons.forEach { id ->
                                        PlayerActionRegistry.get(id)?.let { spec ->
                                            TopBarIconButton(spec.icon, spec.label, iconTintFor(id)) { dispatchPlayerAction(id) }
                                        }
                                    }
                                    HiddenTabShortcutButton()
                                }
                            }
                        }
                        "Apple TV" -> {
                            Row(
                                modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f, fill = false)) {
                                    Surface(
                                        shape = CircleShape,
                                        color = surfaceBg,
                                        border = borderStroke,
                                        modifier = Modifier
                                            .size(42.dp)
                                            .let { m -> if (design.useGlassSheen) m.adaptiveGlassSheen(cornerRadius = 21.dp, topAlpha = 0.2f, isLight = false) else m }
                                            .liquidClickable(pressedScale = 0.90f, haptic = true, onClick = closePlayerNow)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                    if (settings.playerShowTitleLogo) {
                                        Surface(
                                            shape = CircleShape,
                                            color = surfaceBg,
                                            border = borderStroke,
                                            modifier = Modifier
                                                .widthIn(max = 360.dp)
                                                .let { m -> if (design.useGlassSheen) m.adaptiveGlassSheen(cornerRadius = 22.dp, topAlpha = 0.18f, isLight = false) else m }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                com.scold.app.ui.components.ScoldLogoImage(url = request.logoUrl, title = request.title, alignment = Alignment.CenterStart, modifier = Modifier.weight(1f, fill = false).height(26.dp)) { Text(request.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                                if (settings.playerShowQualityBadge && activeStream != null) {
                                                    Text(activeStream.qualityLabel, color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                                }
                                            }
                                        }
                                    }
                                }
                                if (settings.playerTopIcons.isNotEmpty() || (settings.playerHiddenIconsTabEnabled && hiddenIconIds.isNotEmpty())) {
                                    Surface(
                                        shape = CircleShape,
                                        color = surfaceBg,
                                        border = borderStroke,
                                        modifier = Modifier.height(42.dp)
                                            .let { m -> if (design.useGlassSheen) m.adaptiveGlassSheen(cornerRadius = 21.dp, topAlpha = 0.2f, isLight = false) else m }
                                    ) {
                                        Row(modifier = Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                            settings.playerTopIcons.forEach { id ->
                                                PlayerActionRegistry.get(id)?.let { spec ->
                                                    TopBarIconButton(spec.icon, spec.label, iconTintFor(id)) { dispatchPlayerAction(id) }
                                                }
                                            }
                                            HiddenTabShortcutButton()
                                        }
                                    }
                                }
                            }
                        }
                        "Stremio" -> {
                            Row(
                                modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f, fill = false)) {
                                    Box(
                                        modifier = Modifier.size(38.dp).clip(CircleShape).liquidClickable(pressedScale = 0.90f, haptic = true, onClick = closePlayerNow),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(22.dp))
                                    }
                                    if (settings.playerShowTitleLogo) {
                                        Column {
                                            com.scold.app.ui.components.ScoldLogoImage(url = request.logoUrl, title = request.title, alignment = Alignment.CenterStart, modifier = Modifier.widthIn(max = 190.dp).height(28.dp)) { Text(request.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                            Text(episodeSubtitle, color = Color(0xFFA78BFA), fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (settings.playerShowQualityBadge && activeStream != null) {
                                        Text(
                                            activeStream.qualityLabel,
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color(0xFF7B5BF5).copy(alpha = 0.55f))
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    settings.playerTopIcons.forEach { id ->
                                        PlayerActionRegistry.get(id)?.let { spec ->
                                            TopBarIconButton(spec.icon, spec.label, iconTintFor(id)) { dispatchPlayerAction(id) }
                                        }
                                    }
                                    HiddenTabShortcutButton()
                                }
                            }
                        }
                        "Minimal Clean" -> {
                            Row(
                                modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(
                                        modifier = Modifier.size(36.dp).clip(CircleShape).liquidClickable(pressedScale = 0.90f, haptic = true, onClick = closePlayerNow),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White.copy(0.88f), modifier = Modifier.size(20.dp))
                                    }
                                    if (settings.playerShowTitleLogo) {
                                        com.scold.app.ui.components.ScoldLogoImage(url = request.logoUrl, title = request.title, alignment = Alignment.Center, modifier = Modifier.widthIn(max = 180.dp).height(26.dp)) { Text(request.title.uppercase(), color = Color.White.copy(0.84f), fontWeight = FontWeight.Medium, fontSize = 13.sp, letterSpacing = 1.6.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    settings.playerTopIcons.forEach { id ->
                                        PlayerActionRegistry.get(id)?.let { spec ->
                                            TopBarIconButton(spec.icon, spec.label, iconTintFor(id).copy(0.85f)) { dispatchPlayerAction(id) }
                                        }
                                    }
                                    HiddenTabShortcutButton()
                                }
                            }
                        }
                        else -> { // Cinema Glass, Prime Video, Nuvio
                            Row(
                                modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Surface(
                                    shape = if (isMinimalLayout) CircleShape else RoundedCornerShape(if (settings.playerButtonShape == "Rounded") 18.dp else if (settings.playerButtonShape == "Square") 8.dp else 26.dp),
                                    color = if (isMinimalLayout) Color.Transparent else surfaceBg,
                                    border = if (isMinimalLayout) null else borderStroke,
                                    modifier = Modifier
                                        .weight(1f, fill = false)
                                        .widthIn(max = 390.dp)
                                        .let { m ->
                                            if (!isMinimalLayout && design.useGlassSheen) {
                                                m.adaptiveGlassSheen(cornerRadius = 24.dp, topAlpha = 0.19f, isLight = false)
                                            } else m
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            start = if (isMinimalLayout) 2.dp else 10.dp,
                                            end = if (settings.playerShowTitleLogo) 18.dp else 6.dp,
                                            top = 8.dp,
                                            bottom = 9.dp
                                        ),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .liquidClickable(pressedScale = 0.90f, haptic = true, onClick = closePlayerNow),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(21.dp))
                                        }
                                        if (settings.playerShowTitleLogo) {
                                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                com.scold.app.ui.components.ScoldLogoImage(
                                                    url = request.logoUrl,
                                                    title = request.title,
                                                    alignment = Alignment.CenterStart,
                                                    modifier = Modifier.height(34.dp).widthIn(min = 90.dp, max = 240.dp)
                                                ) {
                                                    Text(request.title.uppercase(), color = Color.White, fontWeight = FontWeight.Black, fontSize = 17.sp, letterSpacing = 0.6.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Text(episodeSubtitle, color = Color.White.copy(0.85f), fontSize = 11.5.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                                    if (design.showXRayTag) {
                                                        Box(
                                                            modifier = Modifier
                                                                .border(0.7.dp, Color(0xFF00A8E1).copy(0.65f), RoundedCornerShape(4.dp))
                                                                .background(Color(0xFF00A8E1).copy(0.16f), RoundedCornerShape(4.dp))
                                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                                        ) {
                                                            Text("X-Ray", color = Color(0xFF4CD3FF), fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                                                        }
                                                    }
                                                    if (settings.playerShowRatingBadge && !request.contentRating.isNullOrBlank()) {
                                                        Box(
                                                            modifier = Modifier
                                                                .border(0.6.dp, Color.White.copy(0.45f), RoundedCornerShape(4.dp))
                                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                                        ) {
                                                            Text(request.contentRating, color = Color.White.copy(0.9f), fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                                                        }
                                                    }
                                                    if (settings.playerShowQualityBadge) {
                                                        activeStream?.qualityLabel?.let { q ->
                                                            Box(
                                                                modifier = Modifier
                                                                    .border(0.6.dp, Color.White.copy(0.45f), RoundedCornerShape(4.dp))
                                                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                                                            ) {
                                                                Text(q, color = Color.White.copy(0.9f), fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                if (settings.playerTopIcons.isNotEmpty() || (settings.playerHiddenIconsTabEnabled && hiddenIconIds.isNotEmpty())) {
                                    Surface(
                                        shape = btnShape,
                                        color = surfaceBg,
                                        border = borderStroke,
                                        modifier = Modifier
                                            .padding(top = 4.dp)
                                            .height(barHeight)
                                            .let { m -> if (!isMinimalLayout && design.useGlassSheen) m.adaptiveGlassSheen(cornerRadius = 24.dp, topAlpha = 0.20f, isLight = false) else m }
                                    ) {
                                        Row(modifier = Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                            settings.playerTopIcons.forEach { id ->
                                                PlayerActionRegistry.get(id)?.let { spec ->
                                                    TopBarIconButton(spec.icon, if (id == "aspect") "Aspect ($aspectLabel)" else spec.label, iconTintFor(id)) { dispatchPlayerAction(id) }
                                                }
                                            }
                                            HiddenTabShortcutButton()
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // ===== EDGE ICON RAILS (Left / Right / Both) =====
                    val edgeOn = settings.playerEdgeIconsEnabled && settings.playerEdgeIcons.isNotEmpty()
                    val edgeLeft = edgeOn && (settings.playerEdgeIconsSide == "Left" || settings.playerEdgeIconsSide == "Both")
                    val edgeRight = edgeOn && (settings.playerEdgeIconsSide == "Right" || settings.playerEdgeIconsSide == "Both")

                    if (edgeLeft) {
                        PlayerEdgeIconRail(
                            iconIds = settings.playerEdgeIcons,
                            design = design,
                            buttonShape = settings.playerButtonShape,
                            iconSizeScale = iScale,
                            compact = false,
                            tintProvider = iconTintFor,
                            onActionClick = dispatchPlayerAction,
                            modifier = Modifier.align(Alignment.CenterStart).padding(start = 2.dp)
                        )
                    }
                    if (edgeRight) {
                        PlayerEdgeIconRail(
                            iconIds = settings.playerEdgeIcons,
                            design = design,
                            buttonShape = settings.playerButtonShape,
                            iconSizeScale = iScale,
                            compact = false,
                            tintProvider = iconTintFor,
                            onActionClick = dispatchPlayerAction,
                            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 2.dp)
                        )
                    }

                    // ===== LEFT & RIGHT SIDE SLIDERS (shifted inward when Edge Rail is on!) =====
                    val hasAccentSeek = design.seekFillColors.first() != Color.White
                    if (settings.playerShowSideSliders && settings.playerBrightnessGesture) {
                        PlayerVerticalSlider(
                            value = brightnessLevel,
                            isVolume = false,
                            controlsOpacity = opacity,
                            buttonShape = settings.playerButtonShape,
                            accentGlow = hasAccentSeek,
                            onValueChange = applyBrightness,
                            onDragActiveChange = { isDraggingSlider = it },
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = if (edgeLeft) 58.dp else 4.dp)
                        )
                    }
                    if (settings.playerShowSideSliders && settings.playerVolumeGesture) {
                        PlayerVerticalSlider(
                            value = volumeLevel,
                            isVolume = true,
                            controlsOpacity = opacity,
                            buttonShape = settings.playerButtonShape,
                            accentGlow = hasAccentSeek,
                            onValueChange = applyVolume,
                            onDragActiveChange = { isDraggingSlider = it },
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = if (edgeRight) 58.dp else 4.dp)
                        )
                    }

                    val togglePlayPause: () -> Unit = {
                        if (exoPlayer.playWhenReady && exoPlayer.playbackState != Player.STATE_ENDED) {
                            exoPlayer.pause()
                        } else {
                            if (exoPlayer.playbackState == Player.STATE_ENDED) {
                                exoPlayer.seekTo(0L)
                                positionMs = 0L
                            }
                            exoPlayer.play()
                        }
                    }

                    // ===== CENTER CONTROLS (Stremio puts transport inside bottom dock!) =====
                    if (design.id != "Stremio") {
                        Row(
                            modifier = Modifier.align(Alignment.Center),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy((if (design.id == "Netflix") 34 else 18).dp * cScale)
                        ) {
                            if (settings.playerShowCenterSeekButtons && design.id != "Minimal Clean") {
                                Surface(
                                    shape = btnShape,
                                    color = design.centerBtnBg,
                                    border = if (isMinimalBtn) null else BorderStroke(0.9.dp, Color.White.copy(alpha = 0.28f)),
                                    modifier = Modifier
                                        .size((54 * cScale).dp)
                                        .let { m -> if (!isMinimalLayout) m.adaptiveShadow(elevation = 10.dp, shape = btnShape, ambientAlpha = 0.62f) else m }
                                        .liquidClickable(pressedScale = 0.90f, haptic = true) {
                                            val target = (exoPlayer.currentPosition - seekMs).coerceAtLeast(0L)
                                            exoPlayer.seekTo(target)
                                            positionMs = target
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Replay10, "-${settings.seekStepSeconds}s", tint = Color.White, modifier = Modifier.size((26 * cScale).dp))
                                    }
                                }
                            }

                            Box(contentAlignment = Alignment.Center) {
                                if (isBuffering && settings.playerShowBufferSpinner) {
                                    CircularProgressIndicator(
                                        color = design.spinnerColor,
                                        strokeWidth = 2.6.dp,
                                        modifier = Modifier.size((88 * cScale).dp)
                                    )
                                }
                                Surface(
                                    shape = btnShape,
                                    color = design.playBtnBg,
                                    border = if (design.id == "Netflix" || design.id == "YouTube" || isMinimalBtn) null
                                    else BorderStroke(1.05.dp, design.displayAccent.copy(alpha = 0.50f)),
                                    modifier = Modifier
                                        .size((76 * cScale).dp)
                                        .let { m -> if (!isMinimalLayout) m.adaptiveShadow(elevation = 14.dp, shape = btnShape, ambientAlpha = 0.72f) else m }
                                        .let { m -> if (!isMinimalLayout && design.useGlassSheen) m.adaptiveGlassSheen(cornerRadius = (38 * cScale).dp, topAlpha = 0.24f, isLight = false) else m }
                                        .liquidClickable(pressedScale = 0.92f, haptic = true, onClick = togglePlayPause)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            "Play/Pause",
                                            tint = Color.White,
                                            modifier = Modifier.size((if (design.id == "Netflix") 54 else 40).dp * cScale)
                                        )
                                    }
                                }
                            }

                            if (settings.playerShowCenterSeekButtons && design.id != "Minimal Clean") {
                                Surface(
                                    shape = btnShape,
                                    color = design.centerBtnBg,
                                    border = if (isMinimalBtn) null else BorderStroke(0.9.dp, Color.White.copy(alpha = 0.28f)),
                                    modifier = Modifier
                                        .size((54 * cScale).dp)
                                        .let { m -> if (!isMinimalLayout) m.adaptiveShadow(elevation = 10.dp, shape = btnShape, ambientAlpha = 0.62f) else m }
                                        .liquidClickable(pressedScale = 0.90f, haptic = true) {
                                            val cur = exoPlayer.currentPosition.coerceAtLeast(0L)
                                            val target = if (durationMs > 0L) (cur + seekMs).coerceAtMost(durationMs) else cur + seekMs
                                            exoPlayer.seekTo(target)
                                            positionMs = target
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Forward10, "+${settings.seekStepSeconds}s", tint = Color.White, modifier = Modifier.size((26 * cScale).dp))
                                    }
                                }
                            }
                        }
                    } else if (isBuffering && settings.playerShowBufferSpinner) {
                        CircularProgressIndicator(
                            color = design.spinnerColor,
                            strokeWidth = 3.dp,
                            modifier = Modifier.align(Alignment.Center).size(52.dp)
                        )
                    }

                    // ===== BOTTOM CONTROLS (Truly Distinct Layouts Per Design!) =====
                    val seekElem: @Composable (Modifier) -> Unit = { mod ->
                        ReferenceSeekBar(
                            positionMs = positionMs,
                            bufferedMs = bufferedMs,
                            durationMs = durationMs,
                            design = design,
                            onSeek = { targetMs ->
                                positionMs = targetMs
                                exoPlayer.seekTo(targetMs)
                            },
                            onDragActiveChange = { isDraggingSlider = it },
                            modifier = mod
                        )
                    }

                    val sourceBadgeChip: @Composable () -> Unit = {
                        if (settings.playerShowSourceBadge) {
                            activeStream?.let { s ->
                                Row(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { activeMenuTab = PlayerMenuTab.Sources }
                                        .padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(modifier = Modifier.size(6.5.dp).clip(CircleShape).background(LiveGreen))
                                    Text(s.name.ifBlank { s.source }, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 140.dp))
                                    if (settings.playerShowQualityBadge) {
                                        Text(
                                            s.qualityLabel,
                                            color = Color(0xFF0A0C0F),
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.clip(RoundedCornerShape(5.dp)).background(Color.White).padding(horizontal = 5.dp, vertical = 1.5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    when (design.id) {
                        "Stremio" -> {
                            // Unified Stremio bottom dock: seekbar on top, transport + time left, icons + source right
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = surfaceBg,
                                border = borderStroke,
                                modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    seekElem(Modifier.fillMaxWidth())
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF7B5BF5))
                                                    .liquidClickable(pressedScale = 0.90f, haptic = true, onClick = togglePlayPause),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, "Play/Pause", tint = Color.White, modifier = Modifier.size(22.dp))
                                            }
                                            TopBarIconButton(Icons.Rounded.Replay10, "-${settings.seekStepSeconds}s", Color.White) {
                                                val target = (exoPlayer.currentPosition - seekMs).coerceAtLeast(0L)
                                                exoPlayer.seekTo(target)
                                                positionMs = target
                                            }
                                            TopBarIconButton(Icons.Rounded.Forward10, "+${settings.seekStepSeconds}s", Color.White) {
                                                val cur = exoPlayer.currentPosition.coerceAtLeast(0L)
                                                val target = if (durationMs > 0L) (cur + seekMs).coerceAtMost(durationMs) else cur + seekMs
                                                exoPlayer.seekTo(target)
                                                positionMs = target
                                            }
                                            if (settings.playerShowTimestamp) {
                                                Text("$leftTimeText / $rightTimeText", color = Color.White.copy(0.88f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                            }
                                        }
                                        Row(
                                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            settings.playerBottomIcons.forEach { ActionIconWithOptionalLabel(it) }
                                            sourceBadgeChip()
                                        }
                                    }
                                }
                            }
                        }
                        "YouTube" -> {
                            // YouTube signature: timestamp ABOVE red seekbar, flat action row BELOW
                            Column(
                                modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                if (settings.playerShowTimestamp) {
                                    Text("$leftTimeText / $rightTimeText", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                }
                                seekElem(Modifier.fillMaxWidth())
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()).weight(1f, fill = false),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        settings.playerBottomIcons.forEach { ActionIconWithOptionalLabel(it, forceLabel = false) }
                                    }
                                    sourceBadgeChip()
                                }
                            }
                        }
                        "Netflix" -> {
                            // Netflix signature: red seekbar inline with -remaining, centered icon-over-label bottom bar
                            Column(
                                modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    seekElem(Modifier.weight(1f))
                                    if (settings.playerShowTimestamp) {
                                        Text(rightTimeText, color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    settings.playerBottomIcons.forEach { ActionIconWithOptionalLabel(it, forceLabel = showLabels) }
                                }
                            }
                        }
                        "Apple TV" -> {
                            // Apple TV signature: glossy floating capsule [time  seek  -rem] + detached icon pill
                            Row(
                                modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = surfaceBg,
                                    border = borderStroke,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .let { m -> if (design.useGlassSheen) m.adaptiveGlassSheen(cornerRadius = 24.dp, topAlpha = 0.2f, isLight = false) else m }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        if (settings.playerShowTimestamp) Text(leftTimeText, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                                        seekElem(Modifier.weight(1f))
                                        if (settings.playerShowTimestamp) Text(rightTimeText, color = Color.White.copy(0.75f), fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                if (settings.playerBottomIcons.isNotEmpty() || settings.playerShowSourceBadge) {
                                    Surface(
                                        shape = CircleShape,
                                        color = surfaceBg,
                                        border = borderStroke,
                                        modifier = Modifier.height(48.dp)
                                            .let { m -> if (design.useGlassSheen) m.adaptiveGlassSheen(cornerRadius = 24.dp, topAlpha = 0.2f, isLight = false) else m }
                                    ) {
                                        Row(
                                            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            settings.playerBottomIcons.forEach { ActionIconWithOptionalLabel(it) }
                                            sourceBadgeChip()
                                        }
                                    }
                                }
                            }
                        }
                        "Nuvio" -> {
                            // Nuvio signature: centered floating pill seek deck ABOVE centered icon strip
                            Column(
                                modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = surfaceBg,
                                    border = borderStroke,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .let { m -> if (design.useGlassSheen) m.adaptiveGlassSheen(cornerRadius = 24.dp, topAlpha = 0.2f, isLight = false) else m }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        if (settings.playerShowTimestamp) Text(leftTimeText, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        seekElem(Modifier.weight(1f))
                                        if (settings.playerShowTimestamp) Text(rightTimeText, color = design.displayAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    settings.playerBottomIcons.forEach { ActionIconWithOptionalLabel(it) }
                                    sourceBadgeChip()
                                }
                            }
                        }
                        "Prime Video" -> {
                            // Prime Video signature: blue seekbar flanked by timestamps + right-aligned icons
                            Column(
                                modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    if (settings.playerShowTimestamp) Text(leftTimeText, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    seekElem(Modifier.weight(1f))
                                    if (settings.playerShowTimestamp) Text(rightTimeText, color = Color.White.copy(0.82f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    sourceBadgeChip()
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        settings.playerBottomIcons.forEach { ActionIconWithOptionalLabel(it) }
                                    }
                                }
                            }
                        }
                        "Minimal Clean" -> {
                            // Minimal Clean signature: hairline seekbar flush at bottom, subtle ghost timestamps & icons above
                            Column(
                                modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    if (settings.playerShowTimestamp) {
                                        Text("$leftTimeText / $rightTimeText", color = Color.White.copy(0.78f), fontSize = 11.5.sp)
                                    } else Spacer(Modifier.width(1.dp))
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        settings.playerBottomIcons.forEach { ActionIconWithOptionalLabel(it) }
                                    }
                                }
                                seekElem(Modifier.fillMaxWidth())
                            }
                        }
                        else -> { // Cinema Glass
                            Column(
                                modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                seekElem(Modifier.fillMaxWidth())
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    if (settings.playerShowTimestamp) {
                                        Surface(
                                            shape = btnShape,
                                            color = surfaceBg,
                                            border = borderStroke,
                                            modifier = Modifier
                                                .height(42.dp)
                                                .let { m -> if (!isMinimalLayout && design.useGlassSheen) m.adaptiveGlassSheen(cornerRadius = 22.dp, topAlpha = 0.18f, isLight = false) else m }
                                        ) {
                                            Box(modifier = Modifier.padding(horizontal = 15.dp), contentAlignment = Alignment.Center) {
                                                Text("$leftTimeText / $rightTimeText", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                                            }
                                        }
                                    } else Spacer(Modifier.width(1.dp))
                                    Spacer(Modifier.width(10.dp))
                                    if (settings.playerBottomIcons.isNotEmpty() || settings.playerShowSourceBadge) {
                                        Surface(
                                            shape = btnShape,
                                            color = surfaceBg,
                                            border = borderStroke,
                                            modifier = Modifier
                                                .weight(1f, fill = false)
                                                .height(barHeight)
                                                .let { m -> if (!isMinimalLayout && design.useGlassSheen) m.adaptiveGlassSheen(cornerRadius = 24.dp, topAlpha = 0.20f, isLight = false) else m }
                                        ) {
                                            Row(
                                                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                settings.playerBottomIcons.forEach { ActionIconWithOptionalLabel(it) }
                                                sourceBadgeChip()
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

        // Buffering stall quick-recovery chip (visible even when controls auto-hide)
        AnimatedVisibility(
            visible = !isInPipMode && bufferingStalled && playerError == null && isPlayWhenReady,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .displayCutoutPadding()
                .padding(top = 80.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = PanelSurface,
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
                                headerFallbackMode = 0
                                audioTrackFallbackAttempted = false
                                bufferingStalled = false
                                activeStreamIndex = (activeStreamIndex + 1) % request.preloadedStreams.size
                            }
                        )
                    }
                }
            }
        }

        // Up Next Floating Card near end of episode
        AnimatedVisibility(
            visible = !isInPipMode && showUpNextBanner && !controlsVisible,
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
                        .widthIn(max = 360.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(PanelSurface, RoundedCornerShape(22.dp))
                        .border(0.9.dp, PlayerGlassBorder, RoundedCornerShape(22.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f, fill = false)) {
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

        // --- REDESIGNED THEME-ADAPTIVE MODERN PLAYER SIDEBAR ---
        PlayerSidebarOverlay(
            activeTab = if (isInPipMode) null else activeMenuTab,
            request = request,
            activeStream = activeStream,
            activeStreamIndex = activeStreamIndex,
            autoQualityMode = autoQualityMode,
            selectedSubtitleUrl = selectedSubtitleUrl,
            textTracks = textTracks,
            audioTracks = audioTracks,
            playbackSpeed = playbackSpeed,
            resizeMode = resizeMode,
            onSelectTab = { activeMenuTab = it },
            onClose = { activeMenuTab = null },
            onSelectAutoQuality = {
                autoQualityMode = true
                triedServersCount = 1
                activeStreamIndex = 0
                request.preloadedStreams.firstOrNull()?.let { onSourceSelected(request, it) }
                activeMenuTab = null
            },
            onSelectQualityGroup = { firstIdx, stream ->
                autoQualityMode = false
                triedServersCount = 1
                activeStreamIndex = firstIdx
                onSourceSelected(request, stream)
                activeMenuTab = null
            },
            onSelectSource = { idx, stream ->
                autoQualityMode = false
                triedServersCount = 1
                activeStreamIndex = idx
                onSourceSelected(request, stream)
                activeMenuTab = null
            },
            onSelectEpisode = { ep ->
                val selected = ep.data == request.episodeData
                activeMenuTab = null
                if (!selected) onSelectEpisode(request, ep)
            },
            onSelectSubtitle = { url ->
                selectedSubtitleUrl = url
                val subLang = request.preloadedSubtitles.firstOrNull { it.url == url }?.lang
                if (!subLang.isNullOrBlank()) {
                    onRememberSubtitleLanguage(subLang)
                    val iso = langNameToIso(subLang)
                    trackSelector.setParameters(
                        trackSelector.buildUponParameters()
                            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                            .setPreferredTextLanguage(iso)
                    )
                } else {
                    trackSelector.setParameters(
                        trackSelector.buildUponParameters()
                            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                    )
                }
                ScoldApp.instance.selectedSourceTempStore.updateTrackPreferences(
                    mediaId = request.mediaId,
                    subtitleLang = subLang,
                    subtitleUrl = url,
                    clearSubtitle = url == null
                )
                activeMenuTab = null
            },
            onSelectTextTrack = { track ->
                if (track == null) {
                    trackSelector.setParameters(
                        trackSelector.buildUponParameters()
                            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                    )
                } else {
                    trackSelector.setParameters(
                        trackSelector.buildUponParameters()
                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                            .setOverrideForType(
                                TrackSelectionOverride(
                                    track.group.mediaTrackGroup,
                                    track.trackIndex
                                )
                            )
                    )
                    onRememberSubtitleLanguage(track.label)
                    ScoldApp.instance.selectedSourceTempStore.updateTrackPreferences(
                        mediaId = request.mediaId,
                        subtitleLang = track.label,
                        clearSubtitle = false
                    )
                }
                activeMenuTab = null
            },
            onSelectAudioTrack = { track ->
                trackSelector.setParameters(
                    trackSelector.buildUponParameters()
                        .setOverrideForType(
                            TrackSelectionOverride(
                                track.group.mediaTrackGroup,
                                track.trackIndex
                            )
                        )
                )
                onRememberAudioLanguage(track.label)
                ScoldApp.instance.selectedSourceTempStore.updateTrackPreferences(
                    mediaId = request.mediaId,
                    audioLabel = track.label
                )
                activeMenuTab = null
            },
            onChangeSpeed = { sp ->
                playbackSpeed = sp
                exoPlayer.playbackParameters = PlaybackParameters(sp)
                ScoldApp.instance.selectedSourceTempStore.updateTrackPreferences(
                    mediaId = request.mediaId,
                    playbackSpeed = sp
                )
            },
            onChangeResizeMode = { mode ->
                resizeMode = mode
                ScoldApp.instance.selectedSourceTempStore.updateTrackPreferences(
                    mediaId = request.mediaId,
                    resizeMode = mode
                )
            },
            onOpenExternal = { s ->
                activeMenuTab = null
                openExternalPlayer(context, s, request.title)
            },
            onRetryStream = {
                activeMenuTab = null
                retryCounter++
            },
            hiddenIconIds = PlayerActionRegistry.hiddenIcons(settings),
            hiddenIconsTabEnabled = settings.playerHiddenIconsTabEnabled,
            onTriggerHiddenAction = { id ->
                activeMenuTab = null
                when (id) {
                    "pip" -> enterPip()
                    "aspect" -> cycleAspect()
                    "rotate" -> cycleOrientation()
                    "lock" -> isLocked = true
                    "next" -> {
                        if (request.nextEpisode != null) onPlayNextEpisode(request)
                        else if (request.allEpisodes.isNotEmpty()) activeMenuTab = PlayerMenuTab.Episodes
                    }
                    "episodes" -> activeMenuTab = if (request.allEpisodes.isNotEmpty()) PlayerMenuTab.Episodes else PlayerMenuTab.Quality
                    "subtitles" -> activeMenuTab = PlayerMenuTab.Subtitles
                    "audio" -> activeMenuTab = PlayerMenuTab.Audio
                    "speed" -> activeMenuTab = PlayerMenuTab.More
                    "sources" -> activeMenuTab = PlayerMenuTab.Sources
                    "quality" -> activeMenuTab = PlayerMenuTab.Quality
                }
            }
        )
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
            .liquidClickable(pressedScale = 0.88f, haptic = true, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(19.dp))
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
            .liquidClickable(pressedScale = 0.88f, haptic = true, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(19.dp))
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
    design: PlayerActionRegistry.PlayerDesignSpec,
    onSeek: (Long) -> Unit,
    onDragActiveChange: (Boolean) -> Unit = {},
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
                        onDragActiveChange(true)
                        dragFraction = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        dragFraction = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    },
                    onDragEnd = {
                        onSeek((dragFraction * durationMs).toLong())
                        isDragging = false
                        onDragActiveChange(false)
                    },
                    onDragCancel = {
                        isDragging = false
                        onDragActiveChange(false)
                    }
                )
            },
        contentAlignment = Alignment.CenterStart
    ) {
        val trackHeight = (if (isDragging) design.trackHeightDp + 1.8f else design.trackHeightDp).dp
        val thumbSize = (if (isDragging) design.thumbSizeDp + 4f else design.thumbSizeDp).dp
        val usableWidth = (maxWidth - thumbSize).coerceAtLeast(0.dp)
        val fillBrush = if (design.seekFillColors.size >= 2) {
            ScoldColors.buildGradientBrush(design.seekFillColors, "Horizontal")
        } else {
            Brush.horizontalGradient(listOf(Color.White, Color.White))
        }
        val thumbColor = design.seekThumbColor

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(trackHeight)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.25f))
        )
        if (bufferedFraction > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(bufferedFraction)
                    .height(trackHeight)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.44f))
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
                    .adaptiveShadow(elevation = 6.dp, shape = CircleShape, ambientAlpha = 0.6f)
                    .clip(CircleShape)
                    .background(thumbColor)
            )
        }
    }
}

private fun buildVideoHeaders(
    stream: StreamSource,
    defaultUa: String,
    fallbackMode: Int = 0
): Map<String, String> {
    val blocked = setOf("host", "content-length", "connection", "transfer-encoding", "accept-encoding")
    val streamUri = runCatching { URI(stream.url) }.getOrNull()
    val streamHost = streamUri?.host?.lowercase().orEmpty()
    val streamOrigin = if (streamUri?.scheme != null && streamUri.host != null) {
        val portSuffix = if (streamUri.port != -1 && streamUri.port != 80 && streamUri.port != 443) ":${streamUri.port}" else ""
        "${streamUri.scheme}://${streamUri.host}$portSuffix"
    } else ""

    val isCdnDirectHost = StreamUrlHelper.isStrictCdnHost(streamHost)

    val out = linkedMapOf<String, String>()
    when (fallbackMode) {
        1 -> {
            // Mode 1: strip foreign Referer/Origin that trigger hotlink/CDN 403 errors
            out["User-Agent"] = defaultUa
            out["Accept"] = "*/*"
            return out
        }
        2, 4 -> {
            // Mode 2/4: clean media-player UA with no cookies/Referer/Origin (avoids Chrome TLS/UA mismatch WAF 403s)
            out["User-Agent"] = StreamUrlHelper.ALT_MEDIA_USER_AGENT
            out["Accept"] = "*/*"
            return out
        }
        3 -> {
            // Mode 3: send self-origin Referer + Origin matching the stream host
            out["User-Agent"] = defaultUa
            out["Accept"] = "*/*"
            out["Accept-Language"] = "en-US,en;q=0.9"
            if (streamOrigin.isNotBlank()) {
                out["Referer"] = "$streamOrigin/"
                out["Origin"] = streamOrigin
            }
            return out
        }
    }

    stream.headers.forEach { (k, v) ->
        val key = k.trim()
        val value = v.replace("\r", "").replace("\n", "").trim()
        if (key.isNotEmpty() && value.isNotEmpty() && key.lowercase() !in blocked) {
            if (isCdnDirectHost && (key.equals("Referer", ignoreCase = true) || key.equals("Origin", ignoreCase = true))) {
                val refHost = runCatching { URI(value).host?.lowercase().orEmpty() }.getOrDefault("")
                if (refHost.isNotBlank() && refHost != streamHost) {
                    return@forEach
                }
            }
            out[key] = value
        }
    }
    if (!isCdnDirectHost && stream.referer.isNotBlank() && out.keys.none { it.equals("Referer", ignoreCase = true) }) {
        out["Referer"] = stream.referer.replace("\r", "").replace("\n", "").trim()
    }
    if (!isCdnDirectHost && out.keys.none { it.equals("Origin", ignoreCase = true) }) {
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
    if (out.keys.none { it.equals("Accept", ignoreCase = true) }) {
        out["Accept"] = "*/*"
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
    if (request.preloadedSubtitles.isNotEmpty()) {
        val configs = request.preloadedSubtitles.mapNotNull { sub ->
            val clean = sub.url.trim()
            if (clean.isBlank()) return@mapNotNull null
            val mime = when {
                clean.contains(".vtt", ignoreCase = true) || clean.contains("format=vtt", ignoreCase = true) -> MimeTypes.TEXT_VTT
                clean.contains(".ass", ignoreCase = true) || clean.contains(".ssa", ignoreCase = true) -> MimeTypes.TEXT_SSA
                clean.contains(".ttml", ignoreCase = true) || clean.contains(".xml", ignoreCase = true) -> MimeTypes.APPLICATION_TTML
                else -> MimeTypes.APPLICATION_SUBRIP
            }
            val iso = langNameToIso(sub.lang)
            MediaItem.SubtitleConfiguration.Builder(Uri.parse(clean))
                .setMimeType(mime)
                .setLanguage(iso)
                .setLabel(sub.lang)
                .setSelectionFlags(if (sub.url == selectedSubtitleUrl) C.SELECTION_FLAG_DEFAULT else 0)
                .build()
        }
        if (configs.isNotEmpty()) {
            builder.setSubtitleConfigurations(configs)
        }
    }
    return builder.build()
}

private fun formatPlaybackError(error: PlaybackException, stream: StreamSource?): String {
    val causeMsg = error.cause?.message.orEmpty()
    val fullMsg = "${error.message.orEmpty()} $causeMsg"
    val host = stream?.url?.let { runCatching { URI(it).host }.getOrNull() }.orEmpty()
    val codeLabel = when {
        fullMsg.contains("audio/eac3", ignoreCase = true) || fullMsg.contains("eac3", ignoreCase = true) ->
            "Unsupported Dolby Digital Plus (EAC3) audio codec. Try Next Server or External player."
        fullMsg.contains("audio/ac3", ignoreCase = true) ->
            "Unsupported Dolby Digital (AC3) audio codec. Try Next Server or External player."
        fullMsg.contains("audio/vnd.dts", ignoreCase = true) || fullMsg.contains("true-hd", ignoreCase = true) ->
            "Unsupported surround audio codec. Try Next Server or External player."
        fullMsg.contains("NO_UNSUPPORTED_TYPE", ignoreCase = true) || fullMsg.contains("MediaCodecAudioRenderer", ignoreCase = true) ->
            "Audio format is not supported by this device. Try Next Server or External player."
        error.errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS -> "Server blocked request (${causeMsg.take(60)})"
        error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED -> "Cannot connect to $host"
        error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT -> "Connection timed out ($host)"
        error.errorCode == PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED -> "Unsupported stream format"
        error.errorCode == PlaybackException.ERROR_CODE_PARSING_MANIFEST_MALFORMED -> "Invalid playlist / HLS manifest"
        error.errorCode == PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND -> "Stream URL expired or not found (404)"
        else -> error.localizedMessage?.take(140) ?: "Source error"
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

private val LANGUAGE_ALIASES = mapOf(
    "en" to listOf("en", "eng", "english", "en-us", "en-gb"),
    "hi" to listOf("hi", "hin", "hindi"),
    "ja" to listOf("ja", "jpn", "japanese"),
    "es" to listOf("es", "spa", "spanish", "español"),
    "fr" to listOf("fr", "fra", "fre", "french", "français"),
    "ko" to listOf("ko", "kor", "korean"),
    "ta" to listOf("ta", "tam", "tamil"),
    "te" to listOf("te", "tel", "telugu"),
    "de" to listOf("de", "deu", "ger", "german"),
    "it" to listOf("it", "ita", "italian"),
    "pt" to listOf("pt", "por", "portuguese"),
    "ru" to listOf("ru", "rus", "russian"),
    "zh" to listOf("zh", "zho", "chi", "chinese"),
    "ar" to listOf("ar", "ara", "arabic")
)

private fun langNameToIso(raw: String): String {
    val norm = raw.trim().lowercase()
    LANGUAGE_ALIASES.forEach { (iso, aliases) ->
        if (aliases.any { norm == it || norm.startsWith("$it ") || norm.startsWith("$it-") || norm.contains(it) }) {
            return iso
        }
    }
    return norm.take(2).ifBlank { "en" }
}

private fun matchesPreferredLanguage(candidate: String, preferred: String): Boolean {
    val c = candidate.trim().lowercase()
    val p = preferred.trim().lowercase()
    if (c.isBlank() || p.isBlank()) return false
    if (c == p || c.contains(p) || p.contains(c)) return true
    val pIso = langNameToIso(p)
    val cIso = langNameToIso(c)
    return pIso == cIso
}
