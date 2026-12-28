package com.scold.app.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.net.Uri
import android.util.TypedValue
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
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
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.TransferListener
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.ui.PlayerView
import com.scold.app.ScoldApp
import com.scold.app.data.model.EpisodeItem
import com.scold.app.data.model.PlayerLaunchRequest
import com.scold.app.data.model.ScoldSettings
import com.scold.app.data.model.StreamSource
import com.scold.app.ui.components.GlassCircleButton
import com.scold.app.ui.theme.ScoldColors
import kotlinx.coroutines.delay
import java.net.URI

private enum class PlayerSheetType { None, Server, Speed, Subtitles, Episodes }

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

@OptIn(UnstableApi::class, ExperimentalMaterial3Api::class)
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
    val activeStream = request.preloadedStreams.getOrNull(activeStreamIndex)

    // Pick preferred subtitle language by default only when autoSubtitles is enabled
    var selectedSubtitleUrl by remember(request.episodeData, request.preloadedSubtitles, settings.autoSubtitles) {
        val match = if (settings.autoSubtitles) {
            val pref = settings.preferredSubtitleLanguage.lowercase()
            request.preloadedSubtitles.firstOrNull {
                it.lang.lowercase().contains(pref)
            }?.url
        } else null
        mutableStateOf(match)
    }

    // Auto-recovery state per stream attempt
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
    var playerError by remember { mutableStateOf<String?>(null) }
    var activeSheet by remember { mutableStateOf(PlayerSheetType.None) }
    var pendingResumeSeekMs by remember(request.episodeData, activeStreamIndex) {
        mutableStateOf(
            if (request.startPositionMs > 2_000L && !request.type.contains("Live", ignoreCase = true)) {
                request.startPositionMs
            } else null
        )
    }
    var bufferingStalled by remember(request.episodeData, activeStreamIndex, retryCounter) { mutableStateOf(false) }

    // Gesture feedback HUDs
    var seekBadgeText by remember { mutableStateOf<String?>(null) }
    var seekBadgeIsForward by remember { mutableStateOf(true) }
    var hudIndicator by remember { mutableStateOf<Pair<Boolean, Float>?>(null) } // isVolume to 0..1

    val aspectLabel = when (resizeMode) {
        AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> "Zoom"
        AspectRatioFrameLayout.RESIZE_MODE_FILL -> "Fill"
        else -> "Fit"
    }

    val exoPlayer = remember(settings.bufferingProfile, settings.hardwareAcceleration, settings.preferredAudioLanguage) {
        val (minBuf, maxBuf, startBuf, rebuf) = when (settings.bufferingProfile) {
            "Low Latency" -> listOf(5_000, 22_000, 1_000, 2_000)
            "Smooth" -> listOf(25_000, 90_000, 3_000, 5_000)
            else -> listOf(15_000, 55_000, 1_500, 3_000)
        }
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(minBuf, maxBuf, startBuf, rebuf)
            .build()
        val renderersFactory = androidx.media3.exoplayer.DefaultRenderersFactory(context)
            .setEnableDecoderFallback(true)
            .setExtensionRendererMode(
                if (settings.hardwareAcceleration) androidx.media3.exoplayer.DefaultRenderersFactory.EXTENSION_RENDERER_MODE_ON
                else androidx.media3.exoplayer.DefaultRenderersFactory.EXTENSION_RENDERER_MODE_OFF
            )
        val trackSelector = androidx.media3.exoplayer.trackselection.DefaultTrackSelector(context).apply {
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

    // Watchdog: if buffering takes > 14s before STATE_READY, show quick Switch Server / Start at 0:00 actions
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

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    val dur = exoPlayer.duration
                    durationMs = if (dur > 0L && dur != C.TIME_UNSET) dur else 0L
                    playerError = null
                    recoveryNote = null
                    bufferingStalled = false

                    // Perform deferred resume seek ONLY after metadata is ready & stream is seekable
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
                // 1) Auto-retry WITHOUT external subtitle (most common cause of ExoPlayer "Source error"!)
                if (selectedSubtitleUrl != null) {
                    recoveryNote = "Subtitle host failed — retrying without subtitles…"
                    selectedSubtitleUrl = null
                    return
                }
                // 2) Auto-retry WITHOUT forced MIME type (some providers label MP4/TS as HLS or vice versa)
                if (!forceAutoMime && (activeStream?.isM3u8 == true || activeStream?.isDash == true)) {
                    recoveryNote = "Retrying with auto-detected stream format…"
                    forceAutoMime = true
                    return
                }
                // 3) Auto-try next server only when Auto-Switch is enabled (or no locked source is active)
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

    LaunchedEffect(controlsVisible, isPlaying, isLocked, activeSheet) {
        if (controlsVisible && isPlaying && !isLocked && activeSheet == PlayerSheetType.None) {
            delay(4200L)
            controlsVisible = false
        }
    }

    LaunchedEffect(seekBadgeText) {
        if (seekBadgeText != null) {
            delay(750L)
            seekBadgeText = null
        }
    }

    LaunchedEffect(hudIndicator) {
        if (hudIndicator != null) {
            delay(900L)
            hudIndicator = null
        }
    }

    BackHandler {
        if (activeSheet != PlayerSheetType.None) {
            activeSheet = PlayerSheetType.None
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
        playerError == null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(isLocked, settings.doubleTapToSeek, seekMs, durationMs) {
                detectTapGestures(
                    onTap = { controlsVisible = !controlsVisible },
                    onDoubleTap = { offset ->
                        if (isLocked || !settings.doubleTapToSeek) return@detectTapGestures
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
            .pointerInput(isLocked) {
                detectVerticalDragGestures { change, dragAmount ->
                    if (isLocked) return@detectVerticalDragGestures
                    val isRightSide = change.position.x > size.width / 2f
                    val delta = -dragAmount / size.height.coerceAtLeast(1)
                    if (isRightSide && audioManager != null) {
                        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                        val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxVol
                        val nextVol = (curVol + delta * 1.4f).coerceIn(0f, 1f)
                        audioManager.setStreamVolume(
                            AudioManager.STREAM_MUSIC,
                            (nextVol * maxVol).toInt(),
                            0
                        )
                        hudIndicator = true to nextVol
                    } else if (!isRightSide && activity != null) {
                        val lp = activity.window.attributes
                        val curB = if (lp.screenBrightness < 0f) 0.5f else lp.screenBrightness
                        val nextB = (curB + delta * 1.4f).coerceIn(0.05f, 1f)
                        lp.screenBrightness = nextB
                        activity.window.attributes = lp
                        hudIndicator = false to nextB
                    }
                }
            }
    ) {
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

        // Buffering + auto-recovery pill
        if (isBuffering && playerError == null && !controlsVisible) {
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
                        color = Color(0xCC0E1017),
                        border = BorderStroke(0.7.dp, ScoldColors.GlassBorder)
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
                .padding(horizontal = 76.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xCC0E1017),
                border = BorderStroke(0.8.dp, ScoldColors.GlassEdgeBrush)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        if (seekBadgeIsForward) Icons.Rounded.Forward10 else Icons.Rounded.Replay10,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        seekBadgeText.orEmpty(),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // Brightness / Volume vertical glass HUD
        AnimatedVisibility(
            visible = hudIndicator != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(if (hudIndicator?.first == true) Alignment.CenterStart else Alignment.CenterEnd)
                .padding(horizontal = 36.dp)
        ) {
            hudIndicator?.let { (isVol, value) ->
                Surface(
                    shape = CircleShape,
                    color = Color(0xCC0E1017),
                    border = BorderStroke(0.8.dp, ScoldColors.GlassEdgeBrush)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            if (isVol) Icons.AutoMirrored.Rounded.VolumeUp else Icons.Rounded.BrightnessMedium,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Box(
                            modifier = Modifier
                                .width(5.dp)
                                .height(88.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(value.coerceIn(0.04f, 1f))
                                    .clip(CircleShape)
                                    .background(ScoldColors.AccentBrush)
                            )
                        }
                        Text(
                            "${(value * 100).toInt()}%",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Smart Error Recovery Overlay
        if (playerError != null) {
            Surface(
                color = Color(0xF00F1118),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(0.9.dp, ScoldColors.GlassEdgeBrush),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 24.dp, vertical = 20.dp)
                        .width(420.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = ScoldColors.Danger,
                        modifier = Modifier.size(34.dp)
                    )
                    Text(
                        "Playback Error",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Text(
                        playerError ?: "",
                        color = ScoldColors.TextSecondary,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (request.preloadedStreams.size > 1) {
                            Button(
                                onClick = {
                                    triedServersCount = 1
                                    activeStreamIndex = (activeStreamIndex + 1) % request.preloadedStreams.size
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF07080B)
                                )
                            ) {
                                Text("Next Server", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                retryCounter++
                            },
                            shape = CircleShape,
                            border = BorderStroke(0.8.dp, ScoldColors.GlassBorderStrong)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Retry", color = Color.White, fontSize = 12.sp)
                        }
                        activeStream?.let { s ->
                            OutlinedButton(
                                onClick = { openExternalPlayer(context, s, request.title) },
                                shape = CircleShape,
                                border = BorderStroke(0.8.dp, ScoldColors.GlassBorderStrong)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("External", color = Color.White, fontSize = 12.sp)
                            }
                        }
                        OutlinedButton(
                            onClick = onClose,
                            shape = CircleShape,
                            border = BorderStroke(0.8.dp, ScoldColors.GlassBorder)
                        ) {
                            Text("Exit", color = ScoldColors.TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Nuvio-Style Translucent Watching Controls Overlay
        AnimatedVisibility(
            visible = controlsVisible && playerError == null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xCC07080B),
                                Color(0x2A07080B),
                                Color(0xD907080B)
                            )
                        )
                    )
                    .displayCutoutPadding()
            ) {
                if (isLocked) {
                    GlassCircleButton(
                        icon = Icons.Rounded.Lock,
                        contentDescription = "Unlock",
                        onClick = { isLocked = false },
                        size = 46.dp,
                        iconSize = 22.dp,
                        tint = ScoldColors.CrimsonBright,
                        containerColor = Color(0xCC11131A),
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 26.dp)
                    )
                } else {
                    // Top Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            GlassCircleButton(
                                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                onClick = {
                                    onSaveProgress(request, exoPlayer.currentPosition.coerceAtLeast(0L), exoPlayer.duration.coerceAtLeast(0L))
                                    onClose()
                                },
                                size = 40.dp,
                                iconSize = 20.dp
                            )
                            Column {
                                Text(
                                    request.title,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val subLine = buildString {
                                    if (request.isOfflineLocal) append("Offline • ")
                                    if (request.subtitle.isNotBlank()) append(request.subtitle)
                                    else append(request.providerName)
                                }
                                Text(
                                    subLine,
                                    color = ScoldColors.TextSecondary,
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            activeStream?.let {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xAA161922),
                                    border = BorderStroke(0.8.dp, ScoldColors.GlassEdgeBrush),
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { activeSheet = PlayerSheetType.Server }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(ScoldColors.CrimsonBright)
                                        )
                                        Text(
                                            "${it.qualityLabel}${if (it.isM3u8) " • HLS" else ""}",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                            GlassCircleButton(
                                icon = Icons.Rounded.LockOpen,
                                contentDescription = "Lock Controls",
                                onClick = { isLocked = true },
                                size = 38.dp,
                                iconSize = 18.dp
                            )
                        }
                    }

                    // Minimalist Center Playback Controls
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(36.dp)
                    ) {
                        GlassCircleButton(
                            icon = Icons.Rounded.Replay10,
                            contentDescription = "-${settings.seekStepSeconds}s",
                            onClick = {
                                val target = (exoPlayer.currentPosition - seekMs).coerceAtLeast(0L)
                                exoPlayer.seekTo(target)
                                positionMs = target
                            },
                            size = 54.dp,
                            iconSize = 26.dp,
                            containerColor = Color(0x8811131B)
                        )

                        Box(contentAlignment = Alignment.Center) {
                            if (isBuffering) {
                                CircularProgressIndicator(
                                    color = ScoldColors.CrimsonBright,
                                    strokeWidth = 3.dp,
                                    modifier = Modifier.size(86.dp)
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color.Transparent,
                                shadowElevation = 16.dp,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0xF5FFFFFF), Color(0xD6DCEAFF))
                                        ),
                                        CircleShape
                                    )
                                    .border(
                                        1.2.dp,
                                        Brush.linearGradient(
                                            listOf(Color.White, ScoldColors.Crimson.copy(alpha = 0.55f))
                                        ),
                                        CircleShape
                                    )
                                    .clickable {
                                        if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "Play/Pause",
                                        tint = Color(0xFF060910),
                                        modifier = Modifier.size(38.dp)
                                    )
                                }
                            }
                        }

                        GlassCircleButton(
                            icon = Icons.Rounded.Forward10,
                            contentDescription = "+${settings.seekStepSeconds}s",
                            onClick = {
                                val cur = exoPlayer.currentPosition.coerceAtLeast(0L)
                                val target = if (durationMs > 0L) (cur + seekMs).coerceAtMost(durationMs) else cur + seekMs
                                exoPlayer.seekTo(target)
                                positionMs = target
                            },
                            size = 54.dp,
                            iconSize = 26.dp,
                            containerColor = Color(0x80101624)
                        )
                    }

                    // Buffering stall helper pill (never leaves user stuck on endless spinner!)
                    AnimatedVisibility(
                        visible = bufferingStalled && playerError == null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 74.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xD9101624),
                            border = BorderStroke(0.9.dp, ScoldColors.Warning.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 15.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    "Taking longer than usual…",
                                    color = ScoldColors.TextPrimary,
                                    fontSize = 11.5.sp
                                )
                                if (request.preloadedStreams.size > 1) {
                                    Text(
                                        "Next Server",
                                        color = ScoldColors.CrimsonBright,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        modifier = Modifier.clickable {
                                            triedServersCount = 1
                                            activeStreamIndex = (activeStreamIndex + 1) % request.preloadedStreams.size
                                        }
                                    )
                                }
                                activeStream?.let { s ->
                                    Text(
                                        "External",
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.5.sp,
                                        modifier = Modifier.clickable {
                                            openExternalPlayer(context, s, request.title)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // iOS 26 Liquid Glass Floating Bottom Player Dock
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xD4141C2B), Color(0xCC0A0F1A))
                                ),
                                RoundedCornerShape(28.dp)
                            )
                            .border(0.95.dp, ScoldColors.GlassEdgeBrush, RoundedCornerShape(28.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 13.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    formatTime(positionMs),
                                    color = Color.White,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                NuvioSeekBar(
                                    positionMs = positionMs,
                                    bufferedMs = bufferedMs,
                                    durationMs = durationMs,
                                    onSeek = { targetMs ->
                                        positionMs = targetMs
                                        exoPlayer.seekTo(targetMs)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    if (durationMs > 0L) "-${formatTime((durationMs - positionMs).coerceAtLeast(0L))}" else "--:--",
                                    color = ScoldColors.TextSecondary,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PlayerActionPill(Icons.Rounded.Tune, "Sources") { activeSheet = PlayerSheetType.Server }
                                PlayerActionPill(
                                    Icons.Rounded.ClosedCaption,
                                    if (selectedSubtitleUrl != null) "Subs On" else "Subtitles"
                                ) { activeSheet = PlayerSheetType.Subtitles }
                                PlayerActionPill(Icons.Rounded.Speed, "${playbackSpeed}x") { activeSheet = PlayerSheetType.Speed }
                                PlayerActionPill(Icons.Rounded.AspectRatio, aspectLabel) {
                                    resizeMode = when (resizeMode) {
                                        AspectRatioFrameLayout.RESIZE_MODE_FIT -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                        AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                                        else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                                    }
                                }
                                if (request.allEpisodes.size > 1) {
                                    PlayerActionPill(Icons.AutoMirrored.Rounded.List, "Episodes") { activeSheet = PlayerSheetType.Episodes }
                                }
                                if (request.nextEpisode != null) {
                                    PlayerActionPill(Icons.Rounded.SkipNext, "Next") { onPlayNextEpisode(request) }
                                }
                                activeStream?.let { s ->
                                    PlayerActionPill(Icons.AutoMirrored.Rounded.OpenInNew, "External") {
                                        openExternalPlayer(context, s, request.title)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Up Next Floating Liquid Glass Card near end of episode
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
                        .background(
                            Brush.verticalGradient(listOf(Color(0xE8162033), Color(0xE00C111D))),
                            RoundedCornerShape(22.dp)
                        )
                        .border(0.95.dp, ScoldColors.GlassEdgeBrush, RoundedCornerShape(22.dp))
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
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF07080B))
                        ) {
                            Text("Play", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // In-player frosted glass sheets (instead of dated AlertDialogs!)
        if (activeSheet != PlayerSheetType.None) {
            ModalBottomSheet(
                onDismissRequest = { activeSheet = PlayerSheetType.None },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = ScoldColors.SurfaceElevated,
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .padding(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (activeSheet) {
                        PlayerSheetType.Server -> {
                            Text("Select Server / Quality", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.height((request.preloadedStreams.size * 58).coerceIn(72, 280).dp)
                            ) {
                                itemsIndexed(request.preloadedStreams) { idx, stream ->
                                    val selected = idx == activeStreamIndex
                                    SheetOptionRow(
                                        title = "${stream.name} • ${stream.qualityLabel}",
                                        subtitle = "${stream.source} • ${if (stream.isM3u8) "HLS" else if (stream.isDash) "DASH" else "Direct"}",
                                        selected = selected,
                                        onClick = {
                                            triedServersCount = 1
                                            activeStreamIndex = idx
                                            activeSheet = PlayerSheetType.None
                                            onSourceSelected(request, stream)
                                        }
                                    )
                                }
                            }
                        }

                        PlayerSheetType.Speed -> {
                            Text("Playback Speed", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { sp ->
                                    val selected = sp == playbackSpeed
                                    Surface(
                                        shape = CircleShape,
                                        color = if (selected) Color.White else ScoldColors.Surface,
                                        border = BorderStroke(0.7.dp, if (selected) Color.White else ScoldColors.GlassBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(CircleShape)
                                            .clickable {
                                                playbackSpeed = sp
                                                exoPlayer.playbackParameters = PlaybackParameters(sp)
                                                activeSheet = PlayerSheetType.None
                                            }
                                    ) {
                                        Text(
                                            "${sp}x",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color(0xFF07080B) else Color.White,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }

                        PlayerSheetType.Subtitles -> {
                            Text("Subtitles", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.height(((request.preloadedSubtitles.size + 1) * 52).coerceIn(60, 260).dp)
                            ) {
                                item {
                                    SheetOptionRow(
                                        title = "Off",
                                        subtitle = "Disable external subtitles",
                                        selected = selectedSubtitleUrl == null,
                                        onClick = {
                                            selectedSubtitleUrl = null
                                            activeSheet = PlayerSheetType.None
                                        }
                                    )
                                }
                                items(request.preloadedSubtitles, key = { it.url }) { sub ->
                                    SheetOptionRow(
                                        title = sub.lang,
                                        subtitle = sub.url.substringAfterLast("/").substringBefore("?").take(36),
                                        selected = selectedSubtitleUrl == sub.url,
                                        onClick = {
                                            selectedSubtitleUrl = sub.url
                                            activeSheet = PlayerSheetType.None
                                        }
                                    )
                                }
                            }
                        }

                        PlayerSheetType.Episodes -> {
                            Text("Episodes", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.height((request.allEpisodes.size * 58).coerceIn(80, 290).dp)
                            ) {
                                items(request.allEpisodes, key = { it.data }) { ep ->
                                    val selected = ep.data == request.episodeData
                                    SheetOptionRow(
                                        title = "S${ep.season} E${ep.episode} • ${ep.name}",
                                        subtitle = ep.description?.take(60),
                                        selected = selected,
                                        onClick = {
                                            activeSheet = PlayerSheetType.None
                                            if (!selected) onSelectEpisode(request, ep)
                                        }
                                    )
                                }
                            }
                        }

                        PlayerSheetType.None -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun SheetOptionRow(
    title: String,
    subtitle: String? = null,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) ScoldColors.CrimsonSoft else ScoldColors.Surface,
        border = BorderStroke(0.7.dp, if (selected) ScoldColors.Crimson.copy(alpha = 0.6f) else ScoldColors.GlassBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    color = if (selected) ScoldColors.CrimsonBright else Color.White,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 13.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        subtitle,
                        color = ScoldColors.TextMuted,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (selected) {
                Icon(
                    Icons.Rounded.Check,
                    contentDescription = "Selected",
                    tint = ScoldColors.CrimsonBright,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Sleek Nuvio-style scrubbable seekbar: slim capsule track, buffered range,
 * accent progress fill, and crisp circular thumb (no tall vertical Material3 bar
 * or stop-indicator dot).
 */
@Composable
private fun NuvioSeekBar(
    positionMs: Long,
    bufferedMs: Long,
    durationMs: Long,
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
            .height(28.dp)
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
        val trackHeight = if (isDragging) 5.5.dp else 4.dp
        val thumbSize = if (isDragging) 16.dp else 13.dp
        val usableWidth = (maxWidth - thumbSize).coerceAtLeast(0.dp)

        // Base track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(trackHeight)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.18f))
        )
        // Buffered range
        if (bufferedFraction > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(bufferedFraction)
                    .height(trackHeight)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.36f))
            )
        }
        // Played progress fill
        if (activeFraction > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(activeFraction)
                    .height(trackHeight)
                    .clip(CircleShape)
                    .background(ScoldColors.AccentBrush)
            )
        }
        // Crisp circular white thumb (only shown once duration is known)
        if (durationMs > 0L) {
            Box(
                modifier = Modifier
                    .offset(x = usableWidth * activeFraction)
                    .size(thumbSize)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
}

@Composable
private fun PlayerActionPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(17.dp))
        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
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
    // Derive Origin from Referer when missing — fixes HTTP 403 on many HLS/MP4 CDNs!
    val refererVal = out.entries.firstOrNull { it.key.equals("Referer", ignoreCase = true) }?.value
    if (!refererVal.isNullOrBlank() && out.keys.none { it.equals("Origin", ignoreCase = true) }) {
        runCatching {
            val uri = URI(refererVal)
            if (uri.scheme != null && uri.host != null) {
                out["Origin"] = "${uri.scheme}://${uri.host}"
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
        android.widget.Toast.makeText(
            context,
            "No external video player found on this device",
            android.widget.Toast.LENGTH_SHORT
        ).show()
        false
    }
}

private fun formatTime(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return if (h > 0) String.format("%d:%02d:%02d", h, m, s) else String.format("%02d:%02d", m, s)
}
