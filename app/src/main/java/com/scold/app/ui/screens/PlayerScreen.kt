package com.scold.app.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.net.Uri
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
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
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.ui.PlayerView
import com.scold.app.ScoldApp
import com.scold.app.data.model.PlayerLaunchRequest
import com.scold.app.data.model.ScoldSettings
import com.scold.app.data.model.StreamSource
import com.scold.app.ui.theme.ScoldColors
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun PlayerOverlay(
    request: PlayerLaunchRequest,
    settings: ScoldSettings,
    onSaveProgress: (PlayerLaunchRequest, Long, Long) -> Unit,
    onPlayNextEpisode: (PlayerLaunchRequest) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity

    val seekMs = (settings.seekStepSeconds.coerceIn(5, 60) * 1000L)
    var activeStreamIndex by remember(request.episodeData) { mutableIntStateOf(0) }
    val activeStream = request.preloadedStreams.getOrNull(activeStreamIndex)
    var selectedSubtitleUrl by remember(request.episodeData) {
        mutableStateOf(request.preloadedSubtitles.firstOrNull()?.url)
    }

    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var controlsVisible by remember { mutableStateOf(true) }
    var isLocked by remember { mutableStateOf(false) }
    var positionMs by remember { mutableLongStateOf(request.startPositionMs) }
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

    var showServerDialog by remember { mutableStateOf(false) }
    var showSpeedDialog by remember { mutableStateOf(false) }
    var showSubDialog by remember { mutableStateOf(false) }

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            playWhenReady = true
            playbackParameters = PlaybackParameters(settings.defaultPlaybackSpeed)
        }
    }

    DisposableEffect(Unit) {
        val originalOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val insetsController = activity?.window?.let {
            WindowCompat.getInsetsController(it, it.decorView)
        }
        insetsController?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insetsController?.hide(WindowInsetsCompat.Type.systemBars())

        onDispose {
            onSaveProgress(request, exoPlayer.currentPosition, exoPlayer.duration)
            exoPlayer.release()
            activity?.requestedOrientation = originalOrientation
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            insetsController?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    LaunchedEffect(activeStream?.url, selectedSubtitleUrl) {
        val stream = activeStream ?: return@LaunchedEffect
        playerError = null
        isBuffering = true

        val resumePos = if (positionMs > 2_000L) positionMs else request.startPositionMs
        val dataSourceFactory = if (request.isOfflineLocal || stream.url.startsWith("file://")) {
            DefaultDataSource.Factory(context)
        } else {
            OkHttpDataSource.Factory(ScoldApp.instance.httpClient).apply {
                val headers = buildMap {
                    putAll(stream.headers)
                    if (stream.referer.isNotBlank() && !containsKey("Referer")) {
                        put("Referer", stream.referer)
                    }
                    if (!containsKey("User-Agent")) {
                        put("User-Agent", settings.customUserAgent.ifBlank { ScoldSettings.DEFAULT_USER_AGENT })
                    }
                }
                setDefaultRequestProperties(headers)
            }
        }

        val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory)
        exoPlayer.setMediaSource(mediaSourceFactory.createMediaSource(buildMediaItem(stream, selectedSubtitleUrl, request)))
        exoPlayer.prepare()
        if (resumePos > 0L) {
            exoPlayer.seekTo(resumePos)
        }
        exoPlayer.playWhenReady = true
    }

    DisposableEffect(exoPlayer, request) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    durationMs = exoPlayer.duration.coerceAtLeast(0L)
                } else if (playbackState == Player.STATE_ENDED) {
                    if (settings.autoPlayNext && request.nextEpisode != null) {
                        onPlayNextEpisode(request)
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                playerError = error.localizedMessage ?: "Stream playback error"
                isBuffering = false
            }
        }
        exoPlayer.addListener(listener)
        onDispose { exoPlayer.removeListener(listener) }
    }

    LaunchedEffect(exoPlayer, request) {
        var ticks = 0
        while (true) {
            positionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            if (exoPlayer.duration > 0L) durationMs = exoPlayer.duration
            ticks++
            if (ticks % 10 == 0 && exoPlayer.isPlaying) {
                onSaveProgress(request, positionMs, durationMs)
            }
            delay(500L)
        }
    }

    LaunchedEffect(controlsVisible, isPlaying, isLocked) {
        if (controlsVisible && isPlaying && !isLocked) {
            delay(4000L)
            controlsVisible = false
        }
    }

    BackHandler {
        onSaveProgress(request, exoPlayer.currentPosition, exoPlayer.duration)
        onClose()
    }

    val subtitleFg = when (settings.subtitleTextColor) {
        "Yellow" -> Color(0xFFFFEB3B).toArgb()
        "Cyan" -> Color(0xFF00E5FF).toArgb()
        else -> Color.White.toArgb()
    }
    val subtitleBg = Color.Black.copy(alpha = settings.subtitleBgOpacity.coerceIn(0f, 1f)).toArgb()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { controlsVisible = !controlsVisible }
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    this.resizeMode = resizeMode
                    subtitleView?.setFixedTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, settings.subtitleSizeSp)
                    subtitleView?.setStyle(
                        CaptionStyleCompat(
                            subtitleFg,
                            subtitleBg,
                            android.graphics.Color.TRANSPARENT,
                            if (settings.subtitleEdgeOutline) CaptionStyleCompat.EDGE_TYPE_OUTLINE else CaptionStyleCompat.EDGE_TYPE_NONE,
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
            },
            modifier = Modifier.fillMaxSize()
        )

        if (isBuffering && playerError == null) {
            CircularProgressIndicator(
                color = ScoldColors.Crimson,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(48.dp)
            )
        }

        if (playerError != null) {
            Surface(
                color = Color(0xEE14141A),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Playback Error", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(playerError ?: "", color = ScoldColors.TextSecondary, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (request.preloadedStreams.size > 1) {
                            TextButton(onClick = {
                                activeStreamIndex = (activeStreamIndex + 1) % request.preloadedStreams.size
                            }) {
                                Text("Try Next Server", color = ScoldColors.CrimsonBright, fontWeight = FontWeight.Bold)
                            }
                        }
                        TextButton(onClick = onClose) {
                            Text("Exit", color = Color.White)
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = controlsVisible,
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
                                Color(0xBB000000),
                                Color(0x33000000),
                                Color(0xCC000000)
                            )
                        )
                    )
            ) {
                if (isLocked) {
                    IconButton(
                        onClick = { isLocked = false },
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(24.dp)
                            .clip(CircleShape)
                            .background(Color(0xAA000000))
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = "Unlock", tint = ScoldColors.CrimsonBright)
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(onClick = {
                                onSaveProgress(request, exoPlayer.currentPosition, exoPlayer.duration)
                                onClose()
                            }) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                            }
                            Column {
                                Text(
                                    request.title,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (request.subtitle.isNotBlank() || request.isOfflineLocal) {
                                    Text(
                                        buildString {
                                            if (request.isOfflineLocal) append("Offline • ")
                                            append(request.subtitle)
                                        }.trimEnd(' ', '•'),
                                        color = ScoldColors.TextSecondary,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            activeStream?.let {
                                Surface(
                                    color = ScoldColors.CrimsonSoft,
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .padding(end = 6.dp)
                                        .clickable { showServerDialog = true }
                                ) {
                                    Text(
                                        it.qualityLabel,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            IconButton(onClick = { isLocked = true }) {
                                Icon(Icons.Rounded.LockOpen, contentDescription = "Lock", tint = Color.White)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(38.dp)
                    ) {
                        IconButton(
                            onClick = { exoPlayer.seekTo((exoPlayer.currentPosition - seekMs).coerceAtLeast(0L)) },
                            modifier = Modifier.size(54.dp)
                        ) {
                            Icon(Icons.Rounded.Replay10, contentDescription = "-${settings.seekStepSeconds}s", tint = Color.White, modifier = Modifier.size(36.dp))
                        }

                        IconButton(
                            onClick = {
                                if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                            },
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .background(ScoldColors.Crimson.copy(alpha = 0.9f))
                        ) {
                            Icon(
                                if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = Color.White,
                                modifier = Modifier.size(42.dp)
                            )
                        }

                        IconButton(
                            onClick = { exoPlayer.seekTo((exoPlayer.currentPosition + seekMs).coerceAtMost(durationMs)) },
                            modifier = Modifier.size(54.dp)
                        ) {
                            Icon(Icons.Rounded.Forward10, contentDescription = "+${settings.seekStepSeconds}s", tint = Color.White, modifier = Modifier.size(36.dp))
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(formatTime(positionMs), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Slider(
                                value = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f,
                                onValueChange = { fraction ->
                                    if (durationMs > 0L) {
                                        positionMs = (fraction * durationMs).toLong()
                                        exoPlayer.seekTo(positionMs)
                                    }
                                },
                                colors = SliderDefaults.colors(
                                    thumbColor = ScoldColors.Crimson,
                                    activeTrackColor = ScoldColors.Crimson,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Text(formatTime(durationMs), color = ScoldColors.TextSecondary, fontSize = 12.sp)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PlayerActionChip(Icons.Rounded.Settings, "Server") { showServerDialog = true }
                            PlayerActionChip(Icons.Rounded.Speed, "${playbackSpeed}x") { showSpeedDialog = true }
                            PlayerActionChip(Icons.Rounded.ClosedCaption, "Subtitles") { showSubDialog = true }
                            PlayerActionChip(Icons.Rounded.AspectRatio, "Aspect") {
                                resizeMode = when (resizeMode) {
                                    AspectRatioFrameLayout.RESIZE_MODE_FIT -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                    AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                                    else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                                }
                            }
                            if (request.nextEpisode != null) {
                                PlayerActionChip(Icons.Rounded.SkipNext, "Next Ep") {
                                    onPlayNextEpisode(request)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showServerDialog) {
            AlertDialog(
                onDismissRequest = { showServerDialog = false },
                containerColor = ScoldColors.SurfaceElevated,
                title = { Text("Select Server / Quality", color = Color.White) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        request.preloadedStreams.forEachIndexed { index, stream ->
                            TextButton(
                                onClick = {
                                    activeStreamIndex = index
                                    showServerDialog = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "${stream.name} • ${stream.qualityLabel}",
                                    color = if (index == activeStreamIndex) ScoldColors.CrimsonBright else Color.White,
                                    fontWeight = if (index == activeStreamIndex) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showServerDialog = false }) { Text("Close", color = Color.White) }
                }
            )
        }

        if (showSpeedDialog) {
            val speeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
            AlertDialog(
                onDismissRequest = { showSpeedDialog = false },
                containerColor = ScoldColors.SurfaceElevated,
                title = { Text("Playback Speed", color = Color.White) },
                text = {
                    Column {
                        speeds.forEach { sp ->
                            TextButton(
                                onClick = {
                                    playbackSpeed = sp
                                    exoPlayer.playbackParameters = PlaybackParameters(sp)
                                    showSpeedDialog = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "${sp}x",
                                    color = if (sp == playbackSpeed) ScoldColors.CrimsonBright else Color.White,
                                    fontWeight = if (sp == playbackSpeed) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showSpeedDialog = false }) { Text("Close", color = Color.White) }
                }
            )
        }

        if (showSubDialog) {
            AlertDialog(
                onDismissRequest = { showSubDialog = false },
                containerColor = ScoldColors.SurfaceElevated,
                title = { Text("Subtitles", color = Color.White) },
                text = {
                    Column {
                        TextButton(
                            onClick = {
                                selectedSubtitleUrl = null
                                showSubDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Off", color = if (selectedSubtitleUrl == null) ScoldColors.CrimsonBright else Color.White)
                        }
                        request.preloadedSubtitles.forEach { sub ->
                            TextButton(
                                onClick = {
                                    selectedSubtitleUrl = sub.url
                                    showSubDialog = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    sub.lang,
                                    color = if (selectedSubtitleUrl == sub.url) ScoldColors.CrimsonBright else Color.White
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showSubDialog = false }) { Text("Close", color = Color.White) }
                }
            )
        }
    }
}

@Composable
private fun PlayerActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(18.dp))
        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

private fun buildMediaItem(
    stream: StreamSource,
    selectedSubtitleUrl: String?,
    request: PlayerLaunchRequest
): MediaItem {
    val builder = MediaItem.Builder().setUri(Uri.parse(stream.url))
    when {
        stream.isM3u8 -> builder.setMimeType(MimeTypes.APPLICATION_M3U8)
        stream.isDash -> builder.setMimeType(MimeTypes.APPLICATION_MPD)
    }
    val sub = request.preloadedSubtitles.firstOrNull { it.url == selectedSubtitleUrl }
    if (sub != null) {
        val mime = when {
            sub.url.contains(".vtt", ignoreCase = true) -> MimeTypes.TEXT_VTT
            sub.url.contains(".ass", ignoreCase = true) -> MimeTypes.TEXT_SSA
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

private fun formatTime(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return if (h > 0) String.format("%d:%02d:%02d", h, m, s) else String.format("%02d:%02d", m, s)
}
