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
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material.icons.rounded.Close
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
import androidx.compose.runtime.mutableStateListOf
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
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.extractor.mp4.FragmentedMp4Extractor
import androidx.media3.extractor.mp4.Mp4Extractor
import androidx.media3.extractor.ts.DefaultTsPayloadReaderFactory
import androidx.media3.extractor.ts.TsExtractor
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.ui.PlayerView
import com.scold.app.ScoldApp
import com.scold.app.data.model.EpisodeItem
import com.scold.app.data.model.PlayerLaunchRequest
import com.scold.app.data.model.ScoldSettings
import com.scold.app.data.model.StreamSource
import com.scold.app.ui.components.PlayerActionRegistry
import com.scold.app.ui.components.PlayerCenterTransportButtons
import com.scold.app.ui.components.PlayerSeekTrackVisual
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
    private val subtitleUrls: Set<String>,
    private val streamKey: String = "",
    private val isAdaptiveStream: Boolean = false,
    private val onRangeRejected: (String) -> Unit = {}
) : DataSource {
    private var active: DataSource = videoSource

    override fun addTransferListener(transferListener: TransferListener) {
        videoSource.addTransferListener(transferListener)
        subtitleSource.addTransferListener(transferListener)
    }

    override fun open(dataSpec: DataSpec): Long {
        val uriStr = dataSpec.uri.toString()
        val normUri = runCatching { Uri.parse(uriStr).toString() }.getOrDefault(uriStr)
        val isSub = uriStr in subtitleUrls || normUri in subtitleUrls
        active = if (isSub) subtitleSource else videoSource
        val length = active.open(dataSpec)
        if (!isSub && streamKey.isNotBlank() && !isAdaptiveStream) {
            val seekable = StreamUrlHelper.isRangeResponseSeekable(
                requestStartPosition = dataSpec.position,
                responseHeaders = active.responseHeaders,
                isAdaptiveStream = false
            )
            if (!seekable) {
                onRangeRejected(streamKey)
            }
        }
        return length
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
    onSaveProgress: (PlayerLaunchRequest, Long, Long, String?, Boolean) -> Unit,
    onPlayNextEpisode: (PlayerLaunchRequest) -> Unit,
    onSelectEpisode: (PlayerLaunchRequest, EpisodeItem) -> Unit,
    onSourceSelected: (PlayerLaunchRequest, StreamSource) -> Unit,
    onRememberSubtitleLanguage: (String) -> Unit = {},
    onRememberAudioLanguage: (String) -> Unit = {},
    onReloadSources: (PlayerLaunchRequest) -> Unit = {},
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }

    val seekMs = (settings.seekStepSeconds.coerceIn(5, 60) * 1000L)
    val currentEpisodeKey = remember(request.mediaId, request.episodeData, request.season, request.episode) {
        com.scold.app.data.model.episodeProgressKey(
            mediaId = request.mediaId,
            episodeData = request.episodeData,
            season = request.season,
            episode = request.episode
        )
    }
    var activeStreamIndex by remember(currentEpisodeKey) { mutableIntStateOf(0) }
    var activeStreamUrl by remember(currentEpisodeKey) { mutableStateOf<String?>(null) }
    var hasUserSelectedSource by remember(currentEpisodeKey) { mutableStateOf(false) }
    var manualSourceLocked by remember(currentEpisodeKey) { mutableStateOf(false) }
    var exoPlaybackState by remember(currentEpisodeKey) { mutableIntStateOf(Player.STATE_IDLE) }
    var hasRenderedFirstFrame by remember(currentEpisodeKey) { mutableStateOf(false) }
    var upNextDismissed by remember(currentEpisodeKey) { mutableStateOf(false) }
    var autoQualityMode by remember(currentEpisodeKey) { mutableStateOf(true) }
    // Keep activeStreamIndex aligned with the currently selected URL if preloadedStreams list grows/reorders
    LaunchedEffect(request.preloadedStreams, activeStreamUrl) {
        val wantedUrl = activeStreamUrl
        if (!wantedUrl.isNullOrBlank()) {
            val idx = request.preloadedStreams.indexOfFirst { it.url == wantedUrl }
            if (idx >= 0 && idx != activeStreamIndex) {
                activeStreamIndex = idx
            }
        }
    }
    val safeStreamIndex = if (request.preloadedStreams.isNotEmpty()) {
        activeStreamIndex.coerceIn(0, request.preloadedStreams.lastIndex)
    } else 0
    val activeStream = request.preloadedStreams.getOrNull(safeStreamIndex)
    val failedStreamUrls = remember(currentEpisodeKey) { mutableStateListOf<String>() }
    val bufferingStreamUrls = remember(currentEpisodeKey) { mutableStateListOf<String>() }
    val nonSeekableStreamUrls = remember(currentEpisodeKey) { mutableStateListOf<String>() }
    val mainHandler = remember { android.os.Handler(android.os.Looper.getMainLooper()) }
    var lastRangeWarnedUrl by remember(currentEpisodeKey) { mutableStateOf<String?>(null) }
    val isLiveStream = request.type.contains("Live", ignoreCase = true)
    val isSourcesScanningNow = request.isLoadingStreams ||
        request.sourceLoadState == com.scold.app.data.model.SourceLoadState.LOADING
    val hasActiveSelectionForUi = !isSourcesScanningNow || hasUserSelectedSource ||
        (!request.waitForAllSourcesBeforePlay && request.preloadedStreams.isNotEmpty() && !request.awaitManualSourceSelection)

    var selectedSubtitleUrl by remember(currentEpisodeKey, request.preloadedSubtitles, settings.autoSubtitles, settings.preferredSubtitleLanguage, request.savedSubtitleLang) {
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
    var forceAutoMime by remember(currentEpisodeKey, activeStreamIndex) { mutableStateOf(false) }
    var headerFallbackMode by remember(currentEpisodeKey, activeStreamIndex) { mutableIntStateOf(0) }
    var streamUrlOverride by remember(currentEpisodeKey, activeStreamIndex) { mutableStateOf<String?>(null) }
    var mirrorAttemptIndex by remember(currentEpisodeKey, activeStreamIndex) { mutableIntStateOf(0) }
    var isDiagnosing403 by remember(currentEpisodeKey, activeStreamIndex) { mutableStateOf(false) }
    var diagnosed403Reason by remember(currentEpisodeKey, activeStreamIndex) { mutableStateOf<String?>(null) }
    var autoSwitchedFromError by remember(currentEpisodeKey) { mutableStateOf(false) }
    var audioTrackFallbackAttempted by remember(currentEpisodeKey, activeStreamIndex) { mutableStateOf(false) }
    var retryCounter by remember(currentEpisodeKey, activeStreamIndex) { mutableIntStateOf(0) }
    var triedServersCount by remember(currentEpisodeKey) { mutableIntStateOf(1) }
    var recoveryNote by remember(currentEpisodeKey, activeStreamIndex) { mutableStateOf<String?>(null) }

    var isPlaying by remember { mutableStateOf(true) }
    var isPlayWhenReady by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var controlsVisible by remember { mutableStateOf(true) }
    var isLocked by remember { mutableStateOf(false) }
    var positionMs by remember(currentEpisodeKey) { mutableLongStateOf(0L) }
    var bufferedMs by remember(currentEpisodeKey) { mutableLongStateOf(0L) }
    var durationMs by remember(currentEpisodeKey) { mutableLongStateOf(0L) }
    var isMediaSeekable by remember(currentEpisodeKey) { mutableStateOf(!isLiveStream) }
    var seekLockUntilMs by remember(currentEpisodeKey) { mutableLongStateOf(0L) }
    var lastSeekTargetMs by remember(currentEpisodeKey) { mutableLongStateOf(-1L) }
    var seekIssuedAtMs by remember(currentEpisodeKey) { mutableLongStateOf(0L) }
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
    var handledSidebarToken by remember { mutableIntStateOf(request.openSourcesSidebarToken) }
    LaunchedEffect(request.openSourcesSidebarToken) {
        if (request.openSourcesSidebarToken > handledSidebarToken) {
            handledSidebarToken = request.openSourcesSidebarToken
            activeMenuTab = PlayerMenuTab.Sources
        }
    }
    var audioTracks by remember { mutableStateOf<List<AudioTrackOption>>(emptyList()) }
    var textTracks by remember { mutableStateOf<List<AudioTrackOption>>(emptyList()) }
    var pendingResumeSeekMs by remember(currentEpisodeKey) {
        mutableStateOf(
            if (request.startPositionMs > 2_000L && !isLiveStream) {
                request.startPositionMs
            } else null
        )
    }
    var bufferingStalled by remember(currentEpisodeKey, activeStreamIndex, retryCounter) { mutableStateOf(false) }

    // Gesture feedback & interactive slider state
    var seekBadgeText by remember { mutableStateOf<String?>(null) }
    var seekBadgeIsForward by remember { mutableStateOf(true) }
    var hudIndicator by remember { mutableStateOf<Pair<Boolean, Float>?>(null) }
    var isDraggingSlider by remember { mutableStateOf(false) }

    val playerPrefs = remember(context) {
        context.getSharedPreferences("scold_player_prefs", android.content.Context.MODE_PRIVATE)
    }
    val initialBrightness = remember(activity, context, settings.streamingPrefs.rememberBrightnessOverride) {
        if (settings.streamingPrefs.rememberBrightnessOverride) {
            val savedB = playerPrefs.getFloat("last_brightness", -1f)
            val savedAt = playerPrefs.getLong("last_brightness_at", 0L)
            if (savedB in 0.02f..1f && (System.currentTimeMillis() - savedAt) < 2L * 60L * 60L * 1000L) {
                savedB
            } else {
                val winB = activity?.window?.attributes?.screenBrightness ?: -1f
                if (winB in 0f..1f) winB
                else runCatching {
                    val sysB = Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)
                    (sysB / 255f).coerceIn(0.02f, 1f)
                }.getOrDefault(0.5f)
            }
        } else {
            val winB = activity?.window?.attributes?.screenBrightness ?: -1f
            if (winB in 0f..1f) winB
            else runCatching {
                val sysB = Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)
                (sysB / 255f).coerceIn(0.02f, 1f)
            }.getOrDefault(0.5f)
        }
    }
    var brightnessLevel by remember { mutableFloatStateOf(initialBrightness) }
    var isHoldBoosting by remember { mutableStateOf(false) }
    var showPauseDetails by remember { mutableStateOf(false) }
    var skipIntroDismissed by remember(request.episodeData) { mutableStateOf(false) }
    var autoPlayedCount by remember(request.mediaId) { mutableIntStateOf(0) }
    var showStillWatchingDialog by remember { mutableStateOf(false) }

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
        if (settings.streamingPrefs.rememberBrightnessOverride) {
            playerPrefs.edit()
                .putFloat("last_brightness", clamped)
                .putLong("last_brightness_at", System.currentTimeMillis())
                .apply()
        }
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
                    .setAllowAudioMixedMimeTypeAdaptiveness(true)
                    .setAllowAudioMixedSampleRateAdaptiveness(true)
                    .setAllowAudioMixedChannelCountAdaptiveness(true)
                    .setAllowInvalidateSelectionsOnRendererCapabilitiesChange(true)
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
            "Low Latency" -> listOf(10_000, 50_000, 600, 1_200)
            "Smooth" -> listOf(32_000, 140_000, 1_000, 2_200)
            else -> listOf(20_000, 100_000, 750, 1_500)
        }
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(minBuf, maxBuf, startBuf, rebuf)
            .setTargetBufferBytes(C.LENGTH_UNSET)
            .setBackBuffer(settings.streamingPrefs.rewindBufferSeconds.coerceIn(10, 120) * 1000, true)
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()
        val bandwidthMeter = androidx.media3.exoplayer.upstream.DefaultBandwidthMeter.Builder(context)
            .setInitialBitrateEstimate(50_000_000L)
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
            .setBandwidthMeter(bandwidthMeter)
            .build().apply {
                playWhenReady = true
                playbackParameters = PlaybackParameters(settings.defaultPlaybackSpeed)
                setSeekParameters(androidx.media3.exoplayer.SeekParameters.DEFAULT)
            }
    }

    val extractorsFactory = remember {
        androidx.media3.extractor.mkv.ScoldExtractorsFactory(
            DefaultExtractorsFactory()
                .setConstantBitrateSeekingEnabled(true)
                .setConstantBitrateSeekingAlwaysEnabled(false)
                .setMp4ExtractorFlags(Mp4Extractor.FLAG_WORKAROUND_IGNORE_EDIT_LISTS)
                .setFragmentedMp4ExtractorFlags(FragmentedMp4Extractor.FLAG_WORKAROUND_IGNORE_EDIT_LISTS)
                .setTsExtractorTimestampSearchBytes(TsExtractor.DEFAULT_TIMESTAMP_SEARCH_BYTES * 10)
                .setTsExtractorFlags(
                    DefaultTsPayloadReaderFactory.FLAG_ALLOW_NON_IDR_KEYFRAMES or
                        DefaultTsPayloadReaderFactory.FLAG_DETECT_ACCESS_UNITS
                )
        )
    }

    val latestRequest by rememberUpdatedState(request)
    val latestPlayer by rememberUpdatedState(exoPlayer)
    val latestActiveStream by rememberUpdatedState(activeStream)
    val latestStreamUrlOverride by rememberUpdatedState(streamUrlOverride)
    var lastPreparedEpisodeKey by remember(exoPlayer) { mutableStateOf(currentEpisodeKey) }
    var lastPreparedMediaKey by remember(exoPlayer) { mutableStateOf("") }
    var readyEpisodeKey by remember(exoPlayer) { mutableStateOf<String?>(null) }

    val computeEffectiveStreamUrl: () -> String = {
        val ov = latestStreamUrlOverride
        if (!ov.isNullOrBlank()) ov
        else latestActiveStream?.url?.let { StreamUrlHelper.normalizeStreamUrl(it) }.orEmpty()
    }
    val computeIsStreamSeekable: () -> Boolean = {
        val s = latestActiveStream
        val urlNow = computeEffectiveStreamUrl()
        val isAdaptiveNow = exoPlayer.currentManifest != null ||
            (s != null && StreamUrlHelper.isAdaptiveStreamUrl(urlNow.ifBlank { s.url }, s.isM3u8, s.isDash))
        val liveAllowed = StreamUrlHelper.isSeekAllowed(
            isLiveType = isLiveStream,
            isCurrentMediaItemLive = exoPlayer.isCurrentMediaItemLive,
            isCurrentMediaItemSeekable = exoPlayer.isCurrentMediaItemSeekable
        )
        val rangeRejected = urlNow.isNotBlank() && urlNow in nonSeekableStreamUrls
        val unindexedProgressive = !isAdaptiveNow &&
            exoPlayer.playbackState == Player.STATE_READY &&
            !exoPlayer.isCurrentMediaItemSeekable
        liveAllowed && !rangeRejected && !unindexedProgressive
    }

    val activeSourceIdFor: (PlayerLaunchRequest, StreamSource?) -> String? = { req, stream ->
        stream?.let { com.scold.app.data.store.SelectedSourceTempStore.stableSourceId(req.providerName, it) }
            ?: req.selectedStableSourceId?.takeIf { it.isNotBlank() }
            ?: req.selectedSourceKey?.takeIf { it.isNotBlank() }
    }

    val safePlayerDurationMs: () -> Long = {
        val d = exoPlayer.duration
        if (d > 0L && d != C.TIME_UNSET) d else durationMs.coerceAtLeast(0L)
    }

    val saveCurrentProgressSafe: (PlayerLaunchRequest, Long, Long, Boolean) -> Unit = { req, pos, dur, force ->
        val reqKey = com.scold.app.data.model.episodeProgressKey(
            mediaId = req.mediaId,
            episodeData = req.episodeData,
            season = req.season,
            episode = req.episode
        )
        val validDur = if (dur > 0L && dur != C.TIME_UNSET) dur else durationMs.coerceAtLeast(0L)
        val validPos = pos.coerceAtLeast(0L).let { p ->
            if (p <= 0L && lastPreparedEpisodeKey == reqKey && positionMs > 0L) positionMs else p
        }
        val canSave = (readyEpisodeKey == reqKey || force) &&
            lastPreparedEpisodeKey == reqKey &&
            validDur > 0L &&
            !req.type.contains("Live", ignoreCase = true)
        if (canSave) {
            val streamForReq = if (reqKey == currentEpisodeKey) activeStream else req.preloadedStreams.firstOrNull()
            onSaveProgress(req, validPos, validDur, activeSourceIdFor(req, streamForReq), force)
        }
    }

    val performSeekTo: (Long, Boolean) -> Boolean = { rawTargetMs, showFeedbackIfUnseekable ->
        val dur = safePlayerDurationMs()
        val liveAllowed = StreamUrlHelper.isSeekAllowed(
            isLiveType = isLiveStream,
            isCurrentMediaItemLive = exoPlayer.isCurrentMediaItemLive,
            isCurrentMediaItemSeekable = exoPlayer.isCurrentMediaItemSeekable
        )
        val seekable = computeIsStreamSeekable()
        if (!seekable) {
            isMediaSeekable = false
            if (showFeedbackIfUnseekable) {
                val msg = if (!liveAllowed) {
                    "Seeking is not supported for live streams"
                } else {
                    "This server doesn't support seeking — try another source"
                }
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
            false
        } else {
            val clamped = if (dur > 0L) rawTargetMs.coerceIn(0L, dur) else rawTargetMs.coerceAtLeast(0L)
            lastSeekTargetMs = clamped
            seekIssuedAtMs = android.os.SystemClock.elapsedRealtime()
            seekLockUntilMs = seekIssuedAtMs + 5_000L
            positionMs = clamped
            exoPlayer.seekTo(clamped)
            true
        }
    }

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, exoPlayer, isInPipMode) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_PAUSE ||
                event == androidx.lifecycle.Lifecycle.Event.ON_STOP
            ) {
                if (!isInPipMode) {
                    val pos = if (lastSeekTargetMs >= 0L && android.os.SystemClock.elapsedRealtime() < seekLockUntilMs) {
                        lastSeekTargetMs
                    } else {
                        exoPlayer.currentPosition.coerceAtLeast(0L)
                    }
                    val dur = safePlayerDurationMs()
                    saveCurrentProgressSafe(latestRequest, pos, dur, true)
                    exoPlayer.pause()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            val pos = if (lastSeekTargetMs >= 0L && android.os.SystemClock.elapsedRealtime() < seekLockUntilMs) {
                lastSeekTargetMs
            } else {
                exoPlayer.currentPosition.coerceAtLeast(0L)
            }
            val dur = safePlayerDurationMs()
            saveCurrentProgressSafe(latestRequest, pos, dur, true)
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
        val win = activity?.window
        val prevCutoutMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && win != null) {
            win.attributes.layoutInDisplayCutoutMode
        } else 0
        if (win != null) {
            WindowCompat.setDecorFitsSystemWindows(win, false)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val lp = win.attributes
                lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                win.attributes = lp
            }
            win.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        val insetsController = win?.let {
            WindowCompat.getInsetsController(it, it.decorView)
        }
        insetsController?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insetsController?.hide(WindowInsetsCompat.Type.systemBars())

        onDispose {
            activity?.requestedOrientation = originalOrientation
            win?.let { w ->
                val lp = w.attributes
                lp.screenBrightness = originalBrightness
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    lp.layoutInDisplayCutoutMode = prevCutoutMode
                }
                w.attributes = lp
                w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
            insetsController?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    // Build and prepare media source ONLY when episode/stream/subtitle/retry/header mode/mirror genuinely changes.
    // Never re-prepare or reset position just because background source loading flags changed!
    val currentEffectiveUrl = activeStream?.let { raw ->
        streamUrlOverride ?: StreamUrlHelper.normalizeStreamUrl(raw.url)
    }.orEmpty()
    LaunchedEffect(
        exoPlayer,
        currentEpisodeKey,
        currentEffectiveUrl,
        selectedSubtitleUrl,
        forceAutoMime,
        headerFallbackMode,
        retryCounter,
        request.sourceLoadState,
        request.streamLoadError,
        request.awaitManualSourceSelection,
        hasUserSelectedSource
    ) {
        val episodeChanged = currentEpisodeKey != lastPreparedEpisodeKey
        if (episodeChanged) {
            // Episode switched: clear old player state so Ep 1's position NEVER leaks into Ep 2
            lastPreparedEpisodeKey = currentEpisodeKey
            lastPreparedMediaKey = ""
            readyEpisodeKey = null
            positionMs = 0L
            bufferedMs = 0L
            durationMs = 0L
            lastSeekTargetMs = -1L
            seekLockUntilMs = 0L
            seekIssuedAtMs = 0L
            lastRangeWarnedUrl = null
            isMediaSeekable = !isLiveStream
            pendingResumeSeekMs = if (request.startPositionMs > 2_000L && !isLiveStream) {
                request.startPositionMs
            } else null
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
        }

        if (request.awaitManualSourceSelection) {
            isBuffering = false
            bufferingStalled = false
            playerError = null
            return@LaunchedEffect
        }

        val rawStream = activeStream
        val isStillDiscovering = request.isLoadingStreams ||
            request.sourceLoadState == com.scold.app.data.model.SourceLoadState.LOADING
        if (rawStream == null) {
            if (isStillDiscovering) {
                isBuffering = true
                bufferingStalled = false
                playerError = null
                return@LaunchedEffect
            }
            isBuffering = false
            bufferingStalled = false
            playerError = when (request.sourceLoadState) {
                com.scold.app.data.model.SourceLoadState.EMPTY ->
                    request.streamLoadError ?: "No playable streams available for this title."
                com.scold.app.data.model.SourceLoadState.ERROR ->
                    request.streamLoadError ?: "Failed to load streams."
                else -> request.streamLoadError
            }
            return@LaunchedEffect
        }

        // Wait until source discovery completes before auto-selecting/playing a stream.
        // If the user explicitly selects a source in the sidebar, play it immediately!
        if (isStillDiscovering && !hasUserSelectedSource && lastPreparedMediaKey.isEmpty() && request.waitForAllSourcesBeforePlay) {
            isBuffering = true
            bufferingStalled = false
            playerError = null
            return@LaunchedEffect
        }

        // Once scan completes and user has not manually picked a source, choose the best non-buffering stream
        if (!isStillDiscovering && !hasUserSelectedSource && autoQualityMode && lastPreparedMediaKey.isEmpty() && request.preloadedStreams.size > 1 && request.selectedSourceKey.isNullOrBlank()) {
            val bestIdx = StreamUrlHelper.pickBestAutoStreamIndex(
                streams = request.preloadedStreams,
                preferredQuality = if (ScoldApp.instance.isOnWifi()) settings.wifiQuality else settings.mobileDataQuality,
                onWifi = ScoldApp.instance.isOnWifi(),
                dataSaverMode = settings.dataSaverMode,
                failedUrls = failedStreamUrls.toSet(),
                bufferingUrls = bufferingStreamUrls.toSet()
            )
            if (bestIdx != null && bestIdx != safeStreamIndex) {
                activeStreamIndex = bestIdx
                activeStreamUrl = request.preloadedStreams[bestIdx].url
                return@LaunchedEffect
            }
        }

        val effectiveUrl = currentEffectiveUrl.ifBlank { StreamUrlHelper.normalizeStreamUrl(rawStream.url) }
        val mediaKey = "$currentEpisodeKey|$effectiveUrl|${selectedSubtitleUrl.orEmpty()}|$forceAutoMime|$headerFallbackMode|$retryCounter"
        if (!episodeChanged && mediaKey == lastPreparedMediaKey) {
            return@LaunchedEffect
        }

        val stream = if (effectiveUrl != rawStream.url) rawStream.copy(url = effectiveUrl) else rawStream
        val isSameEpisodeSwap = !episodeChanged && lastPreparedMediaKey.isNotEmpty()
        activeStreamUrl = rawStream.url

        // Determine exact start position to preserve across source/subtitle/header/retry reloads
        val livePos = if (lastSeekTargetMs >= 0L && android.os.SystemClock.elapsedRealtime() < seekLockUntilMs) {
            lastSeekTargetMs
        } else {
            exoPlayer.currentPosition.coerceAtLeast(0L)
        }
        val preservePosMs = when {
            isLiveStream -> 0L
            isSameEpisodeSwap && livePos > 1_000L -> livePos
            isSameEpisodeSwap && positionMs > 1_000L -> positionMs
            pendingResumeSeekMs != null && (pendingResumeSeekMs ?: 0L) > 1_000L -> pendingResumeSeekMs ?: 0L
            else -> 0L
        }
        if (preservePosMs > 1_000L && !isLiveStream) {
            pendingResumeSeekMs = preservePosMs
        }

        lastPreparedMediaKey = mediaKey
        playerError = null
        isBuffering = exoPlayer.playWhenReady
        bufferingStalled = false

        val isLocalStream = stream.url.startsWith("file://") ||
            (request.isOfflineLocal && !stream.url.startsWith("http", ignoreCase = true))
        val dataSourceFactory = if (isLocalStream) {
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
            val effectiveHost = runCatching { URI(effectiveUrl).host?.lowercase().orEmpty() }.getOrDefault("")
            val useCleanClientDirectly = StreamUrlHelper.isPresignedCloudStorageUrl(effectiveUrl) ||
                StreamUrlHelper.isStrictCdnHost(effectiveHost)
            val videoFactory: DataSource.Factory = when {
                headerFallbackMode == 3 || headerFallbackMode == 4 -> DefaultHttpDataSource.Factory()
                    .setUserAgent(
                        if (headerFallbackMode == 4) StreamUrlHelper.ALT_MEDIA_USER_AGENT else ua
                    )
                    .setAllowCrossProtocolRedirects(true)
                    .setConnectTimeoutMs(15_000)
                    .setReadTimeoutMs(30_000)
                    .setDefaultRequestProperties(videoHeaders.filterKeys { !it.equals("User-Agent", ignoreCase = true) })
                headerFallbackMode == 1 || headerFallbackMode == 2 || useCleanClientDirectly ->
                    OkHttpDataSource.Factory(ScoldApp.instance.playerFallbackHttpClient)
                        .setDefaultRequestProperties(videoHeaders)
                else -> OkHttpDataSource.Factory(ScoldApp.instance.playerHttpClient)
                    .setDefaultRequestProperties(videoHeaders)
            }
            val subFactory = OkHttpDataSource.Factory(ScoldApp.instance.playerHttpClient)
                .setDefaultRequestProperties(subHeaders)

            val isAdaptiveEffective = StreamUrlHelper.isAdaptiveStreamUrl(
                url = effectiveUrl,
                isM3u8Hint = stream.isM3u8,
                isDashHint = stream.isDash
            )
            DataSource.Factory {
                RoutingDataSource(
                    videoSource = videoFactory.createDataSource(),
                    subtitleSource = subFactory.createDataSource(),
                    subtitleUrls = subUrls,
                    streamKey = effectiveUrl,
                    isAdaptiveStream = isAdaptiveEffective,
                    onRangeRejected = { rejectedUrl ->
                        mainHandler.post {
                            if (rejectedUrl !in nonSeekableStreamUrls) {
                                nonSeekableStreamUrls.add(rejectedUrl)
                            }
                            if (computeEffectiveStreamUrl() == rejectedUrl) {
                                isMediaSeekable = false
                                if (lastRangeWarnedUrl != rejectedUrl && lastSeekTargetMs >= 10_000L) {
                                    lastRangeWarnedUrl = rejectedUrl
                                    Toast.makeText(
                                        context,
                                        "This server doesn't support seeking — try another source",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    }
                )
            }
        }

        val mediaSourceFactory = DefaultMediaSourceFactory(dataSourceFactory, extractorsFactory)
        val mediaSource = mediaSourceFactory.createMediaSource(
            buildMediaItem(stream, selectedSubtitleUrl, request, forceAutoMime)
        )
        // Pass preservePosMs directly instead of resetPosition = true so HLS/DASH/MP4 start cleanly at the right timestamp
        if (preservePosMs > 1_000L && !isLiveStream) {
            exoPlayer.setMediaSource(mediaSource, preservePosMs)
            positionMs = preservePosMs
        } else {
            exoPlayer.setMediaSource(mediaSource, true)
        }
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
        isPlayWhenReady = true
    }

    // Buffering stall watchdog (marks slow/buffering streams and switches to best non-buffering source)
    LaunchedEffect(isBuffering, isPlayWhenReady, durationMs, playerError, activeStreamIndex, retryCounter, activeStream?.url, headerFallbackMode, autoQualityMode) {
        if (isBuffering && isPlayWhenReady && playerError == null && activeStream != null) {
            val waitMs = when {
                autoQualityMode && !request.isOfflineLocal -> 8_500L
                headerFallbackMode > 0 && !request.isOfflineLocal -> 9_500L
                else -> 13_000L
            }
            delay(waitMs)
            if (isBuffering && isPlayWhenReady && playerError == null && activeStream != null) {
                val curUrl = streamUrlOverride ?: activeStream.url
                if (curUrl.isNotBlank() && curUrl !in bufferingStreamUrls) {
                    bufferingStreamUrls.add(curUrl)
                }
                val canAutoSwitch = !request.isOfflineLocal &&
                    !manualSourceLocked &&
                    (autoQualityMode || (settings.autoTryNextServer && headerFallbackMode > 0)) &&
                    request.preloadedStreams.size > 1 &&
                    triedServersCount < request.preloadedStreams.size
                if (canAutoSwitch) {
                    val nextIdx = StreamUrlHelper.pickBestAutoStreamIndex(
                        streams = request.preloadedStreams,
                        preferredQuality = if (ScoldApp.instance.isOnWifi()) settings.wifiQuality else settings.mobileDataQuality,
                        onWifi = ScoldApp.instance.isOnWifi(),
                        dataSaverMode = settings.dataSaverMode,
                        failedUrls = failedStreamUrls.toSet(),
                        bufferingUrls = bufferingStreamUrls.toSet(),
                        excludeIndex = safeStreamIndex
                    )
                    if (nextIdx != null && nextIdx != safeStreamIndex) {
                        val nextStream = request.preloadedStreams[nextIdx]
                        autoSwitchedFromError = true
                        triedServersCount++
                        headerFallbackMode = 0
                        streamUrlOverride = null
                        mirrorAttemptIndex = 0
                        diagnosed403Reason = null
                        audioTrackFallbackAttempted = false
                        recoveryNote = "Skipping buffering server · switching to ${nextStream.qualityLabel}"
                        activeStreamIndex = nextIdx
                        activeStreamUrl = nextStream.url
                        return@LaunchedEffect
                    }
                }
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
                    val dur = safePlayerDurationMs()
                    val pos = if (lastSeekTargetMs >= 0L && android.os.SystemClock.elapsedRealtime() < seekLockUntilMs) {
                        lastSeekTargetMs
                    } else {
                        exoPlayer.currentPosition.coerceAtLeast(0L)
                    }
                    saveCurrentProgressSafe(latestRequest, pos, dur, true)
                }
            }

            override fun onTimelineChanged(timeline: androidx.media3.common.Timeline, reason: Int) {
                val dur = exoPlayer.duration
                if (dur > 0L && dur != C.TIME_UNSET) {
                    durationMs = dur
                }
                val seekable = computeIsStreamSeekable()
                isMediaSeekable = seekable
                val resumeTarget = pendingResumeSeekMs
                if (resumeTarget != null && seekable && durationMs > resumeTarget + 1_500L && exoPlayer.playbackState == Player.STATE_READY) {
                    pendingResumeSeekMs = null
                    val cur = exoPlayer.currentPosition.coerceAtLeast(0L)
                    if (kotlin.math.abs(cur - resumeTarget) > 2_000L) {
                        performSeekTo(resumeTarget, false)
                    }
                }
            }

            override fun onPositionDiscontinuity(
                oldPosition: Player.PositionInfo,
                newPosition: Player.PositionInfo,
                reason: Int
            ) {
                if (reason == Player.DISCONTINUITY_REASON_SEEK || reason == Player.DISCONTINUITY_REASON_SEEK_ADJUSTMENT) {
                    val np = newPosition.positionMs.coerceAtLeast(0L)
                    val nowMs = android.os.SystemClock.elapsedRealtime()
                    val urlNow = computeEffectiveStreamUrl()
                    if (lastSeekTargetMs >= 10_000L && np <= 1_500L && exoPlayer.playbackState == Player.STATE_READY) {
                        // Server silently restarted at 0:00 despite a seek request — flag stream as unseekable
                        if (urlNow.isNotBlank() && urlNow !in nonSeekableStreamUrls) {
                            nonSeekableStreamUrls.add(urlNow)
                        }
                        isMediaSeekable = false
                        lastSeekTargetMs = -1L
                        seekLockUntilMs = 0L
                        positionMs = np
                        if (lastRangeWarnedUrl != urlNow) {
                            lastRangeWarnedUrl = urlNow
                            Toast.makeText(
                                context,
                                "This server reset playback on seek — try another source",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } else if (lastSeekTargetMs >= 0L && np > 1_500L && kotlin.math.abs(np - lastSeekTargetMs) <= 15_000L) {
                        positionMs = np
                        seekLockUntilMs = 0L
                        lastSeekTargetMs = -1L
                    } else if (lastSeekTargetMs < 0L || nowMs >= seekLockUntilMs) {
                        positionMs = np
                    }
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

            override fun onRenderedFirstFrame() {
                hasRenderedFirstFrame = true
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                exoPlaybackState = playbackState
                isBuffering = playbackState == Player.STATE_BUFFERING && exoPlayer.playWhenReady
                if (playbackState == Player.STATE_IDLE) {
                    hasRenderedFirstFrame = false
                }
                if (playbackState == Player.STATE_READY) {
                    val dur = exoPlayer.duration
                    if (dur > 0L && dur != C.TIME_UNSET) {
                        durationMs = dur
                    }
                    isMediaSeekable = computeIsStreamSeekable()
                    val nowReadyMs = android.os.SystemClock.elapsedRealtime()
                    if (lastSeekTargetMs >= 10_000L &&
                        exoPlayer.currentPosition <= 1_500L &&
                        seekIssuedAtMs > 0L &&
                        nowReadyMs - seekIssuedAtMs > 1_500L
                    ) {
                        val urlNow = computeEffectiveStreamUrl()
                        if (urlNow.isNotBlank() && urlNow !in nonSeekableStreamUrls) {
                            nonSeekableStreamUrls.add(urlNow)
                        }
                        isMediaSeekable = false
                        lastSeekTargetMs = -1L
                        seekLockUntilMs = 0L
                        positionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                        if (lastRangeWarnedUrl != urlNow) {
                            lastRangeWarnedUrl = urlNow
                            Toast.makeText(
                                context,
                                "This server reset playback on seek — try another source",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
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
                        val effectiveDur = durationMs
                        if (isMediaSeekable && (effectiveDur <= 0L || effectiveDur > resumeTarget + 1_500L)) {
                            pendingResumeSeekMs = null
                            val cur = exoPlayer.currentPosition.coerceAtLeast(0L)
                            if (kotlin.math.abs(cur - resumeTarget) > 2_000L) {
                                performSeekTo(resumeTarget, false)
                            }
                        } else if (!isMediaSeekable || (effectiveDur > 0L && effectiveDur <= resumeTarget + 1_500L)) {
                            pendingResumeSeekMs = null
                        }
                    }
                    if (currentEpisodeKey == lastPreparedEpisodeKey) {
                        readyEpisodeKey = currentEpisodeKey
                    }
                } else if (playbackState == Player.STATE_ENDED) {
                    bufferingStalled = false
                    val finalDur = safePlayerDurationMs()
                    if (finalDur > 0L) {
                        saveCurrentProgressSafe(request, finalDur, finalDur, true)
                    }
                    if (settings.autoPlayNext && request.nextEpisode != null) {
                        val limit = settings.streamingPrefs.stillWatchingPromptEpisodes
                        if (limit > 0 && autoPlayedCount >= limit) {
                            showStillWatchingDialog = true
                        } else {
                            autoPlayedCount++
                            val activeKey = activeStream?.let { com.scold.app.data.store.SelectedSourceTempStore.canonicalSourceKey(it) }
                                ?.takeIf { it.isNotBlank() }
                            val activeStable = activeStream?.let { com.scold.app.data.store.SelectedSourceTempStore.stableSourceId(request.providerName, it) }
                            val reqWithSource = request.copy(
                                selectedSourceKey = activeKey ?: request.selectedSourceKey,
                                selectedStableSourceId = activeStable ?: request.selectedStableSourceId
                            )
                            onPlayNextEpisode(reqWithSource)
                        }
                    }
                }
            }

            private fun switchToNextServerOrFail(reasonText: String, error: PlaybackException) {
                val curUrl = streamUrlOverride ?: activeStream?.url.orEmpty()
                if (curUrl.isNotBlank() && curUrl !in failedStreamUrls) {
                    failedStreamUrls.add(curUrl)
                }
                val nextIdx = StreamUrlHelper.pickBestAutoStreamIndex(
                    streams = request.preloadedStreams,
                    preferredQuality = if (ScoldApp.instance.isOnWifi()) settings.wifiQuality else settings.mobileDataQuality,
                    onWifi = ScoldApp.instance.isOnWifi(),
                    dataSaverMode = settings.dataSaverMode,
                    failedUrls = failedStreamUrls.toSet(),
                    bufferingUrls = bufferingStreamUrls.toSet(),
                    excludeIndex = safeStreamIndex
                )

                if (nextIdx != null && nextIdx != safeStreamIndex && triedServersCount < request.preloadedStreams.size) {
                    autoSwitchedFromError = true
                    triedServersCount++
                    headerFallbackMode = 0
                    streamUrlOverride = null
                    mirrorAttemptIndex = 0
                    diagnosed403Reason = null
                    audioTrackFallbackAttempted = false
                    lastPreparedMediaKey = ""
                    activeStreamIndex = nextIdx
                    val nextStream = request.preloadedStreams.getOrNull(nextIdx)
                    activeStreamUrl = nextStream?.url
                    val nextName = nextStream?.name?.ifBlank { "Server ${nextIdx + 1}" }
                        ?: "Server ${nextIdx + 1}"
                    recoveryNote = "Switching to $nextName…"
                    return
                }
                isBuffering = false
                bufferingStalled = false
                recoveryNote = null
                val host = curUrl.let { runCatching { URI(it).host }.getOrNull() }.orEmpty()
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
                    recoveryNote = null
                    selectedSubtitleUrl = null
                    return
                }

                // Fast, non-looping HTTP 401/403 recovery:
                // Strict CDN / presigned links ALREADY start on the cookie-free HTTP/1.1 client,
                // so never cycle through pointless cookie/UA/Referer/network-stack retry loops.
                val statusCode = (error.cause as? HttpDataSource.InvalidResponseCodeException)?.responseCode
                val isHttp401 = statusCode == 401 ||
                    (error.errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS && statusCode == null && msgBlob.contains("Response code: 401"))
                val isHttp403 = statusCode == 403 ||
                    (error.errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS && statusCode == null && msgBlob.contains("Response code: 403"))
                val currentUrl = streamUrlOverride ?: activeStream?.url.orEmpty()
                val currentHost = runCatching { URI(currentUrl).host?.lowercase().orEmpty() }.getOrDefault("")
                val isPresignedUrl = currentUrl.isNotBlank() && StreamUrlHelper.isPresignedCloudStorageUrl(currentUrl)
                val isStrictCdn = isPresignedUrl || StreamUrlHelper.isStrictCdnHost(currentHost)

                if ((isHttp401 || isHttp403) && !request.isOfflineLocal) {
                    // For Pixeldrain links, jump straight across official mirrors (cookie-free mode 1) then fail over
                    val baseUrl = activeStream?.url.orEmpty()
                    if (isHttp403 && baseUrl.isNotBlank() && StreamUrlHelper.isPixeldrainUrl(baseUrl)) {
                        val mirrors = StreamUrlHelper.getAlternateMirrorUrls(baseUrl)
                        if (mirrorAttemptIndex < mirrors.size) {
                            val mirror = mirrors[mirrorAttemptIndex]
                            mirrorAttemptIndex++
                            streamUrlOverride = mirror
                            headerFallbackMode = 1
                            recoveryNote = "Trying backup mirror…"
                            return
                        }
                        switchToNextServerOrFail("Pixeldrain blocked or rate-limited (403)", error)
                        return
                    }
                    // For presigned R2/S3 or strict CDNs, we already used the clean cookie-free client — fail over immediately
                    if (isStrictCdn) {
                        val reason = if (isHttp401) "Stream link expired (401)" else "Server blocked request (403)"
                        switchToNextServerOrFail(reason, error)
                        return
                    }
                    // For regular HTTP hosts: try AT MOST one clean cookie-free retry (mode 1), then fail over
                    if (headerFallbackMode == 0) {
                        recoveryNote = "Switching connection mode…"
                        headerFallbackMode = 1
                        return
                    }
                    val reason = diagnosed403Reason ?: if (isHttp401) "Server rejected request (401)" else "Server blocked request (403)"
                    switchToNextServerOrFail(reason, error)
                    return
                }

                // Also fail over cleanly on HTTP 500/5xx (e.g. ts.fuckingfast.net), 404/410/429/400/408/451.
                // Never stall on "Server error (500) — retrying cleanly..." when another server is ready.
                val resolvedStatus = StreamUrlHelper.extractHttpStatusCode(statusCode, msgBlob)
                if (!request.isOfflineLocal && StreamUrlHelper.shouldFailoverOnHttpStatus(resolvedStatus)) {
                    val hasOtherServer = request.preloadedStreams.size > 1 &&
                        triedServersCount < request.preloadedStreams.size
                    if (StreamUrlHelper.isTransientServerError(resolvedStatus) && !hasOtherServer && headerFallbackMode == 0) {
                        recoveryNote = "Server error ($resolvedStatus) — retrying…"
                        headerFallbackMode = 1
                        return
                    }
                    switchToNextServerOrFail("Server unavailable (HTTP $resolvedStatus)", error)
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
                    StreamUrlHelper.isAdaptiveStreamUrl(streamUrlOverride ?: it.url, it.isM3u8, it.isDash)
                } == true
                if (!forceAutoMime && isAdaptiveUrl) {
                    recoveryNote = "Retrying with auto-detected stream format…"
                    forceAutoMime = true
                    return
                }
                // For parsing/container/IO errors on non-strict streams (e.g. HubCloud MGT / proxy redirects),
                // try one clean cookie-free HTTP/1.1 fallback before failing over to the next working server.
                val retryableRuntimeError = error.errorCode in setOf(
                    PlaybackException.ERROR_CODE_UNSPECIFIED,
                    PlaybackException.ERROR_CODE_IO_UNSPECIFIED,
                    PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
                    PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED,
                    PlaybackException.ERROR_CODE_PARSING_MANIFEST_UNSUPPORTED
                )
                if (!request.isOfflineLocal && retryableRuntimeError && headerFallbackMode == 0) {
                    recoveryNote = "Retrying stream connection…"
                    headerFallbackMode = 1
                    return
                }
                val hasUntriedServer = request.preloadedStreams.size > 1 &&
                    triedServersCount < request.preloadedStreams.size
                if (!request.isOfflineLocal && !manualSourceLocked && settings.autoTryNextServer && hasUntriedServer) {
                    switchToNextServerOrFail(formatPlaybackError(error, activeStream), error)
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

    LaunchedEffect(exoPlayer, currentEpisodeKey, isPlaying, controlsVisible) {
        var elapsedMs = 0L
        while (true) {
            val playing = exoPlayer.isPlaying
            val isReadyForCurrent = readyEpisodeKey == currentEpisodeKey &&
                lastPreparedEpisodeKey == currentEpisodeKey &&
                exoPlayer.playbackState == Player.STATE_READY
            val isBufferingForCurrent = lastPreparedEpisodeKey == currentEpisodeKey &&
                exoPlayer.playbackState == Player.STATE_BUFFERING
            val inSeekLock = lastSeekTargetMs >= 0L && android.os.SystemClock.elapsedRealtime() < seekLockUntilMs
            if ((isReadyForCurrent || isBufferingForCurrent) && (playing || controlsVisible || isBuffering)) {
                val dur = exoPlayer.duration
                if (dur > 0L && dur != C.TIME_UNSET && dur != durationMs) durationMs = dur
                val curBuf = exoPlayer.bufferedPosition.coerceAtLeast(0L)
                if (curBuf != bufferedMs) bufferedMs = curBuf
                val seekable = computeIsStreamSeekable()
                if (seekable != isMediaSeekable) isMediaSeekable = seekable
                if (isReadyForCurrent) {
                    if (!inSeekLock && !isDraggingSlider) {
                        val curPos = exoPlayer.currentPosition.coerceAtLeast(0L)
                        if (curPos != positionMs) positionMs = curPos
                    } else if (inSeekLock) {
                        val curPos = exoPlayer.currentPosition.coerceAtLeast(0L)
                        if (curPos > 1_500L && kotlin.math.abs(curPos - lastSeekTargetMs) <= 15_000L) {
                            seekLockUntilMs = 0L
                            lastSeekTargetMs = -1L
                            positionMs = curPos
                        }
                    }
                }
            }
            val stepMs = when {
                playing && controlsVisible -> 350L
                playing -> 1000L
                else -> 1500L
            }
            if (isReadyForCurrent && playing && durationMs > 0L) {
                elapsedMs += stepMs
                if (elapsedMs >= 4000L) {
                    elapsedMs = 0L
                    saveCurrentProgressSafe(latestRequest, positionMs, durationMs, false)
                }
            }
            delay(stepMs)
        }
    }

    LaunchedEffect(controlsVisible, isPlaying, isLocked, activeMenuTab, isDraggingSlider, settings.playerAutoHideSeconds) {
        if (isLocked) {
            if (controlsVisible) {
                delay(2_500L)
                controlsVisible = false
            }
        } else {
            val hideSec = settings.playerAutoHideSeconds
            if (hideSec > 0 && controlsVisible && isPlaying && activeMenuTab == null && !isDraggingSlider) {
                delay(hideSec * 1000L)
                controlsVisible = false
            }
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
            val pos = if (lastSeekTargetMs >= 0L && android.os.SystemClock.elapsedRealtime() < seekLockUntilMs) {
                lastSeekTargetMs
            } else {
                exoPlayer.currentPosition.coerceAtLeast(0L)
            }
            saveCurrentProgressSafe(latestRequest, pos, safePlayerDurationMs(), true)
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
    val extra = settings.streamingPrefs
    val edgeType = when (extra.subtitleEdgeStyle) {
        "None" -> CaptionStyleCompat.EDGE_TYPE_NONE
        "Drop Shadow" -> CaptionStyleCompat.EDGE_TYPE_DROP_SHADOW
        "Raised" -> CaptionStyleCompat.EDGE_TYPE_RAISED
        "Depressed" -> CaptionStyleCompat.EDGE_TYPE_DEPRESSED
        else -> if (settings.subtitleEdgeOutline) CaptionStyleCompat.EDGE_TYPE_OUTLINE else CaptionStyleCompat.EDGE_TYPE_NONE
    }
    val subtitleTypeface = remember(extra.subtitleFontStyle, extra.subtitleBold) {
        val base = when (extra.subtitleFontStyle) {
            "Mono" -> android.graphics.Typeface.MONOSPACE
            "Serif" -> android.graphics.Typeface.SERIF
            "Display" -> android.graphics.Typeface.create("sans-serif-condensed", android.graphics.Typeface.NORMAL)
            else -> android.graphics.Typeface.SANS_SERIF
        }
        android.graphics.Typeface.create(base, if (extra.subtitleBold) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL)
    }

    val upNextWindowMs = if (extra.autoSkipOutroSeconds > 0) (extra.autoSkipOutroSeconds * 1000L).coerceAtLeast(20_000L) else 20_000L
    val showUpNextBanner = request.nextEpisode != null &&
        durationMs > 60_000L &&
        (durationMs - positionMs) in 1..upNextWindowMs &&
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
    val playerMetaLabel = remember(
        activeStream?.qualityLabel,
        request.providerName,
        request.type,
        request.season,
        request.episode,
        request.subtitle,
        request.allEpisodes,
        request.episodeData,
        settings.streamingPrefs.showEpisodeTitleInPlayer
    ) {
        val isSeries = (request.season != null && request.episode != null) ||
            request.type.contains("series", ignoreCase = true) ||
            request.type.contains("tv", ignoreCase = true) ||
            request.type.contains("anime", ignoreCase = true) ||
            request.type.contains("ova", ignoreCase = true) ||
            request.type.contains("drama", ignoreCase = true)
        val rawEpTitle = if (isSeries && settings.streamingPrefs.showEpisodeTitleInPlayer) {
            val matchedEp = request.allEpisodes.firstOrNull {
                (request.episodeData.isNotBlank() && it.data == request.episodeData) ||
                    (request.season != null && request.episode != null && it.season == request.season && it.episode == request.episode)
            }
            val candidate = matchedEp?.name?.takeIf { it.isNotBlank() }
                ?: request.subtitle
                    .substringAfter("•", "")
                    .ifBlank { request.subtitle.substringAfter("·", "") }
                    .ifBlank { request.subtitle }
            val (_, cleanedTitle) = StreamUrlHelper.formatEpisodeDisplay(
                season = request.season,
                episode = request.episode,
                rawName = candidate.trim()
            )
            cleanedTitle
                ?.replace(Regex("""^(?i)(?:s\d+\s*e\d+|ep(?:isode)?\s*\d+)\s*[-:•·]*\s*"""), "")
                ?.trim()
                ?.takeIf { it.isNotBlank() && !it.equals(request.providerName, ignoreCase = true) && !it.equals(request.title, ignoreCase = true) }
        } else null
        buildList {
            activeStream?.qualityLabel?.takeIf { it.isNotBlank() }?.let { add(it) }
            request.providerName.takeIf { it.isNotBlank() }?.let { add(it) }
            if (isSeries) {
                when {
                    request.season != null && request.episode != null -> add("S${request.season} E${request.episode}")
                    request.season != null -> add("S${request.season}")
                    request.episode != null -> add("E${request.episode}")
                }
                if (!rawEpTitle.isNullOrBlank()) {
                    add(rawEpTitle)
                }
            }
        }.joinToString(" · ")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(exoPlayer, isLocked, isInPipMode, settings.doubleTapToSeek, seekMs, durationMs, activeMenuTab, settings.streamingPrefs.holdToBoostSpeed) {
                if (isInPipMode) return@pointerInput
                detectTapGestures(
                    onTap = {
                        if (isHoldBoosting) {
                            isHoldBoosting = false
                        } else if (activeMenuTab != null) {
                            activeMenuTab = null
                        } else {
                            controlsVisible = !controlsVisible
                        }
                    },
                    onLongPress = {
                        if (!isLocked && activeMenuTab == null && settings.streamingPrefs.holdToBoostSpeed && isPlaying) {
                            isHoldBoosting = true
                        }
                    },
                    onDoubleTap = { offset ->
                        if (isLocked || !settings.doubleTapToSeek || activeMenuTab != null) return@detectTapGestures
                        val forward = offset.x > size.width / 2f
                        val cur = if (lastSeekTargetMs >= 0L && android.os.SystemClock.elapsedRealtime() < seekLockUntilMs) {
                            lastSeekTargetMs
                        } else {
                            latestPlayer.currentPosition.coerceAtLeast(0L)
                        }
                        val dur = safePlayerDurationMs()
                        val target = if (forward) {
                            if (dur > 0L) (cur + seekMs).coerceAtMost(dur) else cur + seekMs
                        } else {
                            (cur - seekMs).coerceAtLeast(0L)
                        }
                        if (performSeekTo(target, true)) {
                            seekBadgeIsForward = forward
                            seekBadgeText = if (forward) "+${settings.seekStepSeconds}s" else "-${settings.seekStepSeconds}s"
                        }
                    }
                )
            }
            .pointerInput(settings.streamingPrefs.holdToBoostSpeed) {
                awaitPointerEventScope {
                    while (true) {
                        val ev = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Final)
                        if (isHoldBoosting && ev.changes.none { it.pressed }) {
                            isHoldBoosting = false
                        }
                    }
                }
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
                var gestureIgnored = false
                var gestureActivated = false
                var cumulativeDrag = 0f
                val topExcludePx = 76.dp.toPx()
                val bottomExcludePx = 56.dp.toPx()
                val sideExcludePx = 22.dp.toPx()
                val dragSlopPx = 16.dp.toPx()
                detectVerticalDragGestures(
                    onDragStart = { offset ->
                        cumulativeDrag = 0f
                        gestureActivated = false
                        val inSystemEdge = offset.y < topExcludePx ||
                            offset.y > size.height - bottomExcludePx ||
                            offset.x < sideExcludePx ||
                            offset.x > size.width - sideExcludePx
                        if (isLocked || activeMenuTab != null || inSystemEdge) {
                            gestureIgnored = true
                            return@detectVerticalDragGestures
                        }
                        gestureIgnored = false
                        gestureIsRight = offset.x > size.width / 2f
                    },
                    onDragEnd = {
                        gestureIgnored = false
                        gestureActivated = false
                        isDraggingSlider = false
                    },
                    onDragCancel = {
                        gestureIgnored = false
                        gestureActivated = false
                        isDraggingSlider = false
                    },
                    onVerticalDrag = { change, dragAmount ->
                        if (gestureIgnored || isLocked || activeMenuTab != null) return@detectVerticalDragGestures
                        cumulativeDrag += kotlin.math.abs(dragAmount)
                        if (!gestureActivated) {
                            if (cumulativeDrag < dragSlopPx) return@detectVerticalDragGestures
                            gestureActivated = true
                            if (gestureIsRight && settings.playerVolumeGesture && audioManager != null) {
                                volumeLevel = (audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxMusicVol.toFloat()).coerceIn(0f, 1f)
                            }
                            isDraggingSlider = true
                        }
                        val delta = (-dragAmount / size.height.coerceAtLeast(1)) * (1.25f * settings.playerGestureSensitivity.coerceIn(0.5f, 2.0f))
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
                    subtitleView?.setBottomPaddingFraction(
                        when (extra.subtitleVerticalPosition) {
                            "Elevated" -> 0.16f
                            "Top" -> 0.78f
                            else -> 0.08f
                        }
                    )
                    subtitleView?.setStyle(
                        CaptionStyleCompat(
                            subtitleFg,
                            subtitleBg,
                            android.graphics.Color.TRANSPARENT,
                            edgeType,
                            android.graphics.Color.BLACK,
                            subtitleTypeface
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
                view.subtitleView?.setBottomPaddingFraction(
                    when (extra.subtitleVerticalPosition) {
                        "Elevated" -> 0.16f
                        "Top" -> 0.78f
                        else -> 0.08f
                    }
                )
                view.subtitleView?.setStyle(
                    CaptionStyleCompat(
                        subtitleFg,
                        subtitleBg,
                        android.graphics.Color.TRANSPARENT,
                        edgeType,
                        android.graphics.Color.BLACK,
                        subtitleTypeface
                    )
                )
            },
            modifier = Modifier.fillMaxSize()
        )

        val isDiscoveringSources = request.isLoadingStreams ||
            request.sourceLoadState == com.scold.app.data.model.SourceLoadState.LOADING
        val isPlayerLoading = (isDiscoveringSources && (activeStream == null || readyEpisodeKey != currentEpisodeKey)) ||
            (isBuffering && playerError == null)

        // Single centered buffering / loading indicator (never overlaps Pause/Skip buttons!)
        if (isPlayerLoading && settings.playerShowBufferSpinner && activeMenuTab == null && !isInPipMode) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                com.scold.app.ui.components.ReloadIconGraphic(
                    style = settings.reloadIconStyle,
                    size = 46.dp,
                    color = ScoldColors.CrimsonBright,
                    secondaryColor = Color.White,
                    isSpinning = true
                )
                val statusHint = if (isDiscoveringSources && (activeStream == null || readyEpisodeKey != currentEpisodeKey)) {
                    request.loadingStatusText.takeIf { it.isNotBlank() }
                        ?: if (request.preloadedStreams.isNotEmpty()) "Found ${request.preloadedStreams.size} source${if (request.preloadedStreams.size == 1) "" else "s"} · loading more…" else "Loading sources…"
                } else recoveryNote
                // Hidden per UI preference — preserved here so it can be re-enabled anytime without refactoring.
                val showLoadingStatusPill = false
                if (showLoadingStatusPill) {
                    statusHint?.takeIf { it.isNotBlank() }?.let { note ->
                        Surface(
                            shape = CircleShape,
                            color = PlayerGlassBg,
                            border = BorderStroke(0.75.dp, PlayerGlassBorder)
                        ) {
                            Text(
                                note,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        // Gentle optional audio LoudnessEnhancer boost (streamingPrefs.playerDefaultVolumeBoost)
        DisposableEffect(exoPlayer, settings.streamingPrefs.playerDefaultVolumeBoost) {
            val enhancer = if (settings.streamingPrefs.playerDefaultVolumeBoost) {
                runCatching {
                    android.media.audiofx.LoudnessEnhancer(exoPlayer.audioSessionId).apply {
                        setTargetGain(350)
                        enabled = true
                    }
                }.getOrNull()
            } else null
            onDispose { runCatching { enhancer?.release() } }
        }

        // Delayed Pause Details Card overlay (streamlah-style) — only when genuinely paused after loading
        LaunchedEffect(
            isPlaying,
            isPlayWhenReady,
            isBuffering,
            isSourcesScanningNow,
            exoPlaybackState,
            readyEpisodeKey,
            currentEpisodeKey,
            hasRenderedFirstFrame,
            positionMs,
            controlsVisible,
            activeMenuTab,
            playerError,
            settings.streamingPrefs.showPauseDetailsOverlay,
            settings.streamingPrefs.pauseDetailsDelaySeconds
        ) {
            val isLoadedAndPaused = !isPlayWhenReady &&
                !isPlaying &&
                !isBuffering &&
                !isSourcesScanningNow &&
                exoPlaybackState == Player.STATE_READY &&
                readyEpisodeKey == currentEpisodeKey &&
                (hasRenderedFirstFrame || positionMs > 0L)
            if (isLoadedAndPaused && !controlsVisible && activeMenuTab == null && playerError == null && settings.streamingPrefs.showPauseDetailsOverlay) {
                delay(settings.streamingPrefs.pauseDetailsDelaySeconds.coerceIn(1, 10) * 1000L)
                showPauseDetails = true
            } else {
                showPauseDetails = false
            }
        }

        // Hold-to-boost live playback speed
        LaunchedEffect(isHoldBoosting, settings.streamingPrefs.boostSpeedMultiplier, exoPlayer) {
            val target = if (isHoldBoosting) settings.streamingPrefs.boostSpeedMultiplier.coerceIn(1.25f, 3.0f) else playbackSpeed
            runCatching { exoPlayer.playbackParameters = PlaybackParameters(target) }
        }

        // Glowing Boost Speed indicator pill at top center
        AnimatedVisibility(
            visible = isHoldBoosting && !isInPipMode,
            enter = fadeIn(tween(120)) + scaleIn(initialScale = 0.90f),
            exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.92f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 18.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xD90A0B0E), CircleShape)
                    .border(0.9.dp, ScoldColors.CrimsonBright.copy(alpha = 0.55f), CircleShape)
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                com.scold.app.ui.theme.ScoldIcon(
                    kind = com.scold.app.ui.theme.ScoldIconKind.BOLT,
                    tint = ScoldColors.CrimsonBright,
                    size = 15.dp
                )
                Text(
                    text = "${"%.1f".format(settings.streamingPrefs.boostSpeedMultiplier)}x Speed",
                    style = com.scold.app.ui.theme.ScoldType.Telemetry.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }

        // Skip Intro quick action pill (appears during first 5 minutes when configured > 0s)
        val skipSec = settings.streamingPrefs.skipIntroSeconds
        val showSkipIntro = !isInPipMode &&
            skipSec > 0 &&
            !skipIntroDismissed &&
            !isPlayerLoading &&
            playerError == null &&
            activeMenuTab == null &&
            !isLocked &&
            isMediaSeekable &&
            durationMs > 180_000L &&
            positionMs in 2_000L..300_000L
        AnimatedVisibility(
            visible = showSkipIntro,
            enter = fadeIn(tween(180)) + slideInVertically { it / 2 },
            exit = fadeOut(tween(140)) + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomStart)
                .displayCutoutPadding()
                .padding(start = 24.dp, bottom = if (controlsVisible) 108.dp else 28.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xD90E1015), CircleShape)
                    .border(0.9.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                    .liquidClickable(pressedScale = 0.94f, haptic = true) {
                        val target = (positionMs + skipSec * 1000L).coerceAtMost(durationMs)
                        performSeekTo(target, true)
                        skipIntroDismissed = true
                    }
                    .padding(horizontal = 15.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                com.scold.app.ui.theme.ScoldIcon(
                    kind = com.scold.app.ui.theme.ScoldIconKind.SKIP_FORWARD,
                    tint = Color.White,
                    size = 15.dp
                )
                Text(
                    text = "Skip Intro +${skipSec}s",
                    style = com.scold.app.ui.theme.ScoldType.TileLabel.copy(fontSize = 12.5.sp, fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }

        // Translucent Pause Details Overlay (handset-store style)
        AnimatedVisibility(
            visible = showPauseDetails && !isInPipMode && !controlsVisible && activeMenuTab == null,
            enter = fadeIn(tween(260)) + scaleIn(initialScale = 0.96f),
            exit = fadeOut(tween(180)),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .displayCutoutPadding()
                .padding(start = 28.dp, end = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .clip(RoundedCornerShape(com.scold.app.ui.theme.ScoldDimens.CardRadius))
                    .background(Color(0xCC0A0B0E), RoundedCornerShape(com.scold.app.ui.theme.ScoldDimens.CardRadius))
                    .border(0.9.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(com.scold.app.ui.theme.ScoldDimens.CardRadius))
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "PAUSED",
                    style = com.scold.app.ui.theme.ScoldType.Telemetry.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp),
                    color = ScoldColors.CrimsonBright
                )
                Text(
                    text = request.title,
                    style = com.scold.app.ui.theme.ScoldType.PostTitle,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (request.subtitle.isNotBlank()) {
                    Text(
                        text = request.subtitle,
                        style = com.scold.app.ui.theme.ScoldType.BodySmall,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (durationMs > 0L) {
                    val leftStr = formatTime((durationMs - positionMs).coerceAtLeast(0L))
                    val endClock = if (settings.streamingPrefs.showEndTimeClock) {
                        val cal = java.util.Calendar.getInstance()
                        cal.add(java.util.Calendar.MILLISECOND, (durationMs - positionMs).coerceAtLeast(0L).toInt())
                        " · Ends ${"%02d:%02d".format(cal.get(java.util.Calendar.HOUR_OF_DAY), cal.get(java.util.Calendar.MINUTE))}"
                    } else ""
                    Text(
                        text = "${formatTime(positionMs)} / ${formatTime(durationMs)} · $leftStr left$endClock",
                        style = com.scold.app.ui.theme.ScoldType.MonoData.copy(fontSize = 11.5.sp),
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }
            }
        }

        if (showStillWatchingDialog && request.nextEpisode != null) {
            com.scold.app.ui.components.ScoldGlassDialog(
                onDismissRequest = { showStillWatchingDialog = false },
                title = { Text("Are you still watching?", style = com.scold.app.ui.theme.ScoldType.PostTitle, color = ScoldColors.TextPrimary) },
                text = {
                    Text(
                        "You've watched $autoPlayedCount episodes in a row. Continue to the next episode?",
                        style = com.scold.app.ui.theme.ScoldType.Body,
                        color = ScoldColors.TextSecondary
                    )
                },
                confirmButton = {
                    com.scold.app.ui.components.ScoldPillButton(
                        label = "Continue Watching",
                        icon = com.scold.app.ui.theme.ScoldIconKind.PLAY_FILLED,
                        onClick = {
                            showStillWatchingDialog = false
                            autoPlayedCount = 0
                            val activeKey = activeStream?.let { com.scold.app.data.store.SelectedSourceTempStore.canonicalSourceKey(it) }
                                ?.takeIf { it.isNotBlank() }
                            val activeStable = activeStream?.let { com.scold.app.data.store.SelectedSourceTempStore.stableSourceId(request.providerName, it) }
                            val reqWithSource = request.copy(
                                selectedSourceKey = activeKey ?: request.selectedSourceKey,
                                selectedStableSourceId = activeStable ?: request.selectedStableSourceId
                            )
                            onPlayNextEpisode(reqWithSource)
                        }
                    )
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(onClick = { showStillWatchingDialog = false }) {
                        Text("Pause", color = ScoldColors.TextSecondary, style = com.scold.app.ui.theme.ScoldType.TileLabel)
                    }
                }
            )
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
                                    streamUrlOverride = null
                                    mirrorAttemptIndex = 0
                                    diagnosed403Reason = null
                                    isDiagnosing403 = false
                                    audioTrackFallbackAttempted = false
                                    recoveryNote = null
                                    playerError = null
                                    bufferingStalled = false
                                    autoSwitchedFromError = false
                                    activeStreamIndex = (safeStreamIndex + 1) % request.preloadedStreams.size
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
                            ) {
                                Text("Next Server", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                failedStreamUrls.clear()
                                headerFallbackMode = 0
                                streamUrlOverride = null
                                mirrorAttemptIndex = 0
                                diagnosed403Reason = null
                                isDiagnosing403 = false
                                audioTrackFallbackAttempted = false
                                recoveryNote = null
                                playerError = null
                                bufferingStalled = false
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
                                saveCurrentProgressSafe(latestRequest, exoPlayer.currentPosition.coerceAtLeast(0L), safePlayerDurationMs(), true)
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
            val showLabels = false

            val dispatchPlayerAction: (String) -> Unit = { id ->
                when (id) {
                    "pip" -> enterPip()
                    "aspect" -> cycleAspect()
                    "rotate" -> cycleOrientation()
                    "lock" -> isLocked = true
                    "next" -> {
                        if (request.nextEpisode != null) {
                            saveCurrentProgressSafe(request, exoPlayer.currentPosition.coerceAtLeast(0L), safePlayerDurationMs(), true)
                            val activeKey = activeStream?.let { com.scold.app.data.store.SelectedSourceTempStore.canonicalSourceKey(it) }
                                ?.takeIf { it.isNotBlank() }
                            val activeStable = activeStream?.let { com.scold.app.data.store.SelectedSourceTempStore.stableSourceId(request.providerName, it) }
                            val reqWithSource = request.copy(
                                selectedSourceKey = activeKey ?: request.selectedSourceKey,
                                selectedStableSourceId = activeStable ?: request.selectedStableSourceId
                            )
                            onPlayNextEpisode(reqWithSource)
                        } else if (request.allEpisodes.isNotEmpty()) activeMenuTab = PlayerMenuTab.Episodes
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
                val pos = if (lastSeekTargetMs >= 0L && android.os.SystemClock.elapsedRealtime() < seekLockUntilMs) {
                    lastSeekTargetMs
                } else {
                    exoPlayer.currentPosition.coerceAtLeast(0L)
                }
                saveCurrentProgressSafe(latestRequest, pos, safePlayerDurationMs(), true)
                onClose()
            }

            val leftTimeText = formatTime(positionMs)
            val rightTimeText = if (durationMs > 0L) {
                val base = if (settings.playerShowTimeRemaining) "-${formatTime((durationMs - positionMs).coerceAtLeast(0L))}"
                else formatTime(durationMs)
                if (settings.streamingPrefs.showEndTimeClock && (durationMs - positionMs) > 60_000L) {
                    val cal = java.util.Calendar.getInstance()
                    cal.add(java.util.Calendar.MILLISECOND, (durationMs - positionMs).coerceAtLeast(0L).toInt())
                    "$base · Ends ${"%02d:%02d".format(cal.get(java.util.Calendar.HOUR_OF_DAY), cal.get(java.util.Calendar.MINUTE))}"
                } else base
            } else "--:--"

            @Composable
            fun ActionIconWithOptionalLabel(id: String, @Suppress("UNUSED_PARAMETER") forceLabel: Boolean = false) {
                if (id == "episodes" && request.allEpisodes.isEmpty()) return
                if (id == "next" && request.allEpisodes.isEmpty() && request.nextEpisode == null) return
                PlayerActionRegistry.get(id)?.let { spec ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size((36f * iScale.coerceAtMost(1.15f)).dp)
                            .clip(CircleShape)
                            .liquidClickable(pressedScale = 0.88f, haptic = true) { dispatchPlayerAction(id) }
                    ) {
                        Icon(
                            imageVector = spec.icon,
                            contentDescription = if (id == "aspect") "Aspect ($aspectLabel)" else spec.label,
                            tint = iconTintFor(id),
                            modifier = Modifier.size((20f * iScale).dp)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .let { m ->
                        if (isLocked) m else m.background(
                            Brush.verticalGradient(
                                0.0f to Color.Black.copy(alpha = design.topScrimAlpha.coerceIn(0f, 0.90f)),
                                0.35f to Color.Transparent,
                                0.68f to Color.Transparent,
                                1.0f to Color.Black.copy(alpha = design.bottomScrimAlpha.coerceIn(0f, 0.92f))
                            )
                        )
                    }
                    .displayCutoutPadding()
                    .padding(horizontal = hPad, vertical = vPad)
            ) {
                if (isLocked) {
                    var expandedLockPill by remember { mutableStateOf(false) }
                    LaunchedEffect(isLocked, controlsVisible) {
                        if (isLocked && controlsVisible) {
                            expandedLockPill = false
                            kotlinx.coroutines.delay(90L)
                            expandedLockPill = true
                        }
                    }
                    val pillHPad by androidx.compose.animation.core.animateDpAsState(
                        targetValue = if (expandedLockPill) 18.dp else 13.dp,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 340f),
                        label = "lock_pill_hpad"
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color(0xCC181B22),
                        border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.28f)),
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 12.dp)
                            .height(48.dp)
                            .liquidClickable(pressedScale = 0.92f, haptic = true) { isLocked = false }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = pillHPad),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Unlock",
                                tint = Color.White,
                                modifier = Modifier.size(21.dp)
                            )
                            androidx.compose.animation.AnimatedVisibility(
                                visible = expandedLockPill,
                                enter = androidx.compose.animation.expandHorizontally(
                                    animationSpec = spring(dampingRatio = 0.76f, stiffness = 360f),
                                    expandFrom = Alignment.Start
                                ) + fadeIn(tween(150)),
                                exit = androidx.compose.animation.shrinkHorizontally(
                                    animationSpec = tween(140),
                                    shrinkTowards = Alignment.Start
                                ) + fadeOut(tween(100))
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Spacer(Modifier.width(9.dp))
                                    Text(
                                        text = "Tap to unlock",
                                        color = Color.White,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // ===== TOP BAR (Varies structurally per Layout Design!) =====
                    when (design.id) {
                        "Netflix" -> {
                            Row(
                                modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .liquidClickable(pressedScale = 0.90f, haptic = true, onClick = closePlayerNow),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(24.dp))
                                }
                                if (settings.playerShowTitleLogo) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                                    ) {
                                        com.scold.app.ui.components.ScoldLogoImage(url = request.logoUrl, title = request.title, alignment = Alignment.Center, modifier = Modifier.widthIn(max = 190.dp).height(26.dp)) { Text(request.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                        if (playerMetaLabel.isNotBlank()) {
                                            Text(playerMetaLabel, color = Color.White.copy(alpha = 0.78f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                } else {
                                    Spacer(Modifier.weight(1f))
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    settings.playerTopIcons.forEach { id ->
                                        PlayerActionRegistry.get(id)?.let { spec ->
                                            TopBarIconButton(spec.icon, if (id == "aspect") "Aspect ($aspectLabel)" else spec.label, iconTintFor(id)) { dispatchPlayerAction(id) }
                                        }
                                    }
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
                                            com.scold.app.ui.components.ScoldLogoImage(url = request.logoUrl, title = request.title, alignment = Alignment.CenterStart, modifier = Modifier.widthIn(max = 190.dp).height(26.dp)) { Text(request.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                            if (playerMetaLabel.isNotBlank()) {
                                                Text(playerMetaLabel, color = Color.White.copy(alpha = 0.75f), fontSize = 10.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    settings.playerTopIcons.forEach { id ->
                                        PlayerActionRegistry.get(id)?.let { spec ->
                                            TopBarIconButton(spec.icon, spec.label, iconTintFor(id)) { dispatchPlayerAction(id) }
                                        }
                                    }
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
                                            shape = RoundedCornerShape(22.dp),
                                            color = surfaceBg,
                                            border = borderStroke,
                                            modifier = Modifier
                                                .widthIn(max = 320.dp)
                                                .let { m -> if (design.useGlassSheen) m.adaptiveGlassSheen(cornerRadius = 22.dp, topAlpha = 0.18f, isLight = false) else m }
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                com.scold.app.ui.components.ScoldLogoImage(url = request.logoUrl, title = request.title, alignment = Alignment.CenterStart, modifier = Modifier.widthIn(max = 220.dp).height(24.dp)) { Text(request.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                                if (playerMetaLabel.isNotBlank()) {
                                                    Text(playerMetaLabel, color = Color.White.copy(alpha = 0.78f), fontSize = 10.5.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                            }
                                        }
                                    }
                                }
                                if (settings.playerTopIcons.isNotEmpty()) {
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
                                        Column(modifier = Modifier.weight(1f, fill = false)) {
                                            com.scold.app.ui.components.ScoldLogoImage(url = request.logoUrl, title = request.title, alignment = Alignment.CenterStart, modifier = Modifier.widthIn(max = 190.dp).height(26.dp)) { Text(request.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                            if (playerMetaLabel.isNotBlank()) {
                                                Text(playerMetaLabel, color = Color(0xFFA78BFA), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    settings.playerTopIcons.forEach { id ->
                                        PlayerActionRegistry.get(id)?.let { spec ->
                                            TopBarIconButton(spec.icon, spec.label, iconTintFor(id)) { dispatchPlayerAction(id) }
                                        }
                                    }
                                }
                            }
                        }
                        "Minimal Clean" -> {
                            Row(
                                modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f, fill = false)) {
                                    Box(
                                        modifier = Modifier.size(36.dp).clip(CircleShape).liquidClickable(pressedScale = 0.90f, haptic = true, onClick = closePlayerNow),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White.copy(0.88f), modifier = Modifier.size(20.dp))
                                    }
                                    if (settings.playerShowTitleLogo) {
                                        Column(modifier = Modifier.weight(1f, fill = false)) {
                                            com.scold.app.ui.components.ScoldLogoImage(url = request.logoUrl, title = request.title, alignment = Alignment.CenterStart, modifier = Modifier.widthIn(max = 180.dp).height(24.dp)) { Text(request.title.uppercase(), color = Color.White.copy(0.84f), fontWeight = FontWeight.Medium, fontSize = 13.sp, letterSpacing = 1.6.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                            if (playerMetaLabel.isNotBlank()) {
                                                Text(playerMetaLabel, color = Color.White.copy(0.72f), fontSize = 10.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    settings.playerTopIcons.forEach { id ->
                                        PlayerActionRegistry.get(id)?.let { spec ->
                                            TopBarIconButton(spec.icon, spec.label, iconTintFor(id).copy(0.85f)) { dispatchPlayerAction(id) }
                                        }
                                    }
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
                                        .widthIn(max = 360.dp)
                                        .let { m ->
                                            if (!isMinimalLayout && design.useGlassSheen) {
                                                m.adaptiveGlassSheen(cornerRadius = 24.dp, topAlpha = 0.19f, isLight = false)
                                            } else m
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            start = if (isMinimalLayout) 2.dp else 10.dp,
                                            end = if (settings.playerShowTitleLogo) 16.dp else 6.dp,
                                            top = 7.dp,
                                            bottom = 8.dp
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
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f, fill = false)) {
                                                com.scold.app.ui.components.ScoldLogoImage(
                                                    url = request.logoUrl,
                                                    title = request.title,
                                                    alignment = Alignment.CenterStart,
                                                    modifier = Modifier.height(30.dp).widthIn(min = 80.dp, max = 220.dp)
                                                ) {
                                                    Text(request.title.uppercase(), color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp, letterSpacing = 0.6.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                                if (playerMetaLabel.isNotBlank()) {
                                                    Text(
                                                        text = playerMetaLabel,
                                                        color = Color.White.copy(alpha = 0.82f),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                if (settings.playerTopIcons.isNotEmpty()) {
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
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // ===== LEFT & RIGHT SIDE SLIDERS =====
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
                                .padding(start = 8.dp, top = 66.dp, bottom = 84.dp)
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
                                .padding(end = 8.dp, top = 66.dp, bottom = 84.dp)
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

                    // ===== CENTER CONTROLS (hidden while loading; Stremio puts transport inside bottom dock) =====
                    if (!isPlayerLoading && design.id != "Stremio") {
                        PlayerCenterTransportButtons(
                            isPlaying = isPlaying,
                            showSeekButtons = settings.playerShowCenterSeekButtons && design.id != "Minimal Clean",
                            centerButtonStyle = settings.playerCenterButtonStyle,
                            buttonShape = settings.playerButtonShape,
                            design = design,
                            scale = cScale,
                            seekStepSeconds = settings.seekStepSeconds,
                            onRewind = {
                                val cur = if (lastSeekTargetMs >= 0L && android.os.SystemClock.elapsedRealtime() < seekLockUntilMs) {
                                    lastSeekTargetMs
                                } else {
                                    exoPlayer.currentPosition.coerceAtLeast(0L)
                                }
                                performSeekTo((cur - seekMs).coerceAtLeast(0L), true)
                            },
                            onTogglePlay = togglePlayPause,
                            onForward = {
                                val cur = if (lastSeekTargetMs >= 0L && android.os.SystemClock.elapsedRealtime() < seekLockUntilMs) {
                                    lastSeekTargetMs
                                } else {
                                    exoPlayer.currentPosition.coerceAtLeast(0L)
                                }
                                val dur = safePlayerDurationMs()
                                val target = if (dur > 0L) (cur + seekMs).coerceAtMost(dur) else cur + seekMs
                                performSeekTo(target, true)
                            },
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    // ===== BOTTOM CONTROLS (Truly Distinct Layouts Per Design!) =====
                    val seekElem: @Composable (Modifier) -> Unit = { mod ->
                        ReferenceSeekBar(
                            positionMs = positionMs,
                            bufferedMs = bufferedMs,
                            durationMs = durationMs,
                            isSeekable = isMediaSeekable,
                            design = design,
                            onSeek = { targetMs ->
                                performSeekTo(targetMs, true)
                            },
                            onUnseekableTap = {
                                val msg = when {
                                    isLiveStream || exoPlayer.isCurrentMediaItemLive -> "Seeking is not supported for live streams"
                                    durationMs <= 0L -> "Waiting for stream duration…"
                                    else -> "This server doesn't support seeking — try another source"
                                }
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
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
                                            if (!isPlayerLoading) {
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
                                                    val cur = if (lastSeekTargetMs >= 0L && android.os.SystemClock.elapsedRealtime() < seekLockUntilMs) {
                                                        lastSeekTargetMs
                                                    } else {
                                                        exoPlayer.currentPosition.coerceAtLeast(0L)
                                                    }
                                                    performSeekTo((cur - seekMs).coerceAtLeast(0L), true)
                                                }
                                                TopBarIconButton(Icons.Rounded.Forward10, "+${settings.seekStepSeconds}s", Color.White) {
                                                    val cur = if (lastSeekTargetMs >= 0L && android.os.SystemClock.elapsedRealtime() < seekLockUntilMs) {
                                                        lastSeekTargetMs
                                                    } else {
                                                        exoPlayer.currentPosition.coerceAtLeast(0L)
                                                    }
                                                    val dur = safePlayerDurationMs()
                                                    val target = if (dur > 0L) (cur + seekMs).coerceAtMost(dur) else cur + seekMs
                                                    performSeekTo(target, true)
                                                }
                                            }
                                            if (settings.playerShowTimestamp) {
                                                Text("$leftTimeText / $rightTimeText", color = Color.White.copy(0.88f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                                            }
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Row(
                                            modifier = Modifier.weight(1f, fill = false).horizontalScroll(rememberScrollState()),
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

        // Up Next Floating Card near end of episode — fully theme-adaptive across all Appearance themes
        AnimatedVisibility(
            visible = !isInPipMode && showUpNextBanner && !controlsVisible && !upNextDismissed,
            enter = fadeIn(tween(220)) + slideInVertically(spring(dampingRatio = 0.82f, stiffness = 320f)) { it / 2 },
            exit = fadeOut(tween(160)) + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .displayCutoutPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            request.nextEpisode?.let { next ->
                val isLight = ScoldColors.isLightMode
                val isSolid = ScoldColors.surfaceStyle == "Solid"
                val accent = ScoldColors.Crimson
                val accentBright = ScoldColors.CrimsonBright
                val onAccent = ScoldColors.OnAccent
                val (epCode, epTitle) = remember(next.season, next.episode, next.name) {
                    StreamUrlHelper.formatEpisodeDisplay(next.season, next.episode, next.name)
                }
                val thumbUrl = next.posterUrl?.takeIf { it.isNotBlank() }
                    ?: request.backgroundUrl?.takeIf { it.isNotBlank() }
                    ?: request.posterUrl
                val remainingFrac = if (durationMs > 0L) {
                    ((durationMs - positionMs).coerceIn(0L, 45_000L) / 45_000f).coerceIn(0f, 1f)
                } else 0f
                val cardFill = when {
                    isSolid -> Brush.verticalGradient(listOf(ScoldColors.SurfaceElevated, ScoldColors.Background))
                    isLight -> Brush.verticalGradient(listOf(Color(0xF0FFFFFF), Color(0xE0EDF1F8)))
                    ScoldColors.isAmoledMode -> Brush.verticalGradient(listOf(Color(0xEB0E1015), Color(0xF2050608)))
                    else -> Brush.linearGradient(
                        listOf(
                            ScoldColors.GlassFillElevated.copy(alpha = 0.90f),
                            ScoldColors.Surface.copy(alpha = 0.88f)
                        )
                    )
                }
                val cardBorder = if (isSolid) {
                    Brush.verticalGradient(listOf(ScoldColors.Border, ScoldColors.Border))
                } else {
                    Brush.linearGradient(
                        listOf(
                            ScoldColors.GlassPearlHighlight.copy(alpha = if (isLight) 0.85f else 0.34f),
                            accentBright.copy(alpha = 0.38f),
                            ScoldColors.Border
                        )
                    )
                }
                val playBrush = if (ScoldColors.gradientsEnabled) {
                    Brush.linearGradient(listOf(accent, ScoldColors.AccentEnd))
                } else {
                    Brush.verticalGradient(listOf(accent, accent))
                }
                val playNextNow = {
                    saveCurrentProgressSafe(request, exoPlayer.currentPosition.coerceAtLeast(0L), safePlayerDurationMs(), true)
                    val activeKey = activeStream?.let { com.scold.app.data.store.SelectedSourceTempStore.canonicalSourceKey(it) }
                        ?.takeIf { it.isNotBlank() }
                    val activeStable = activeStream?.let { com.scold.app.data.store.SelectedSourceTempStore.stableSourceId(request.providerName, it) }
                    val reqWithSource = request.copy(
                        selectedSourceKey = activeKey ?: request.selectedSourceKey,
                        selectedStableSourceId = activeStable ?: request.selectedStableSourceId
                    )
                    onPlayNextEpisode(reqWithSource)
                }

                Box(
                    modifier = Modifier
                        .widthIn(min = 290.dp, max = 384.dp)
                        .adaptiveShadow(elevation = 16.dp, shape = RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .background(cardFill, RoundedCornerShape(22.dp))
                        .border(0.95.dp, cardBorder, RoundedCornerShape(22.dp))
                        .let { m -> if (!isSolid) m.adaptiveGlassSheen(cornerRadius = 22.dp, topAlpha = 0.18f, isLight = isLight) else m }
                        .clickable { playNextNow() }
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 10.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Episode Thumbnail Preview
                            Box(
                                modifier = Modifier
                                    .size(width = 76.dp, height = 52.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(if (isLight) Color(0xFFE4E8F0) else Color(0xFF1A1D24))
                                    .border(0.6.dp, ScoldColors.Border, RoundedCornerShape(13.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!thumbUrl.isNullOrBlank()) {
                                    ScoldImage(
                                        url = thumbUrl,
                                        contentDescription = epCode,
                                        contentScale = ContentScale.Crop,
                                        sizePx = 220,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.28f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            // Episode Metadata
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "UP NEXT",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = accentBright,
                                        letterSpacing = 0.9.sp
                                    )
                                    if (settings.autoPlayNext && durationMs > 0L) {
                                        val secsLeft = ((durationMs - positionMs) / 1000L).coerceIn(1L, 99L)
                                        Text(
                                            text = "· ${secsLeft}s",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ScoldColors.TextMuted
                                        )
                                    }
                                }
                                Text(
                                    text = epCode,
                                    color = ScoldColors.TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!epTitle.isNullOrBlank()) {
                                    Text(
                                        text = epTitle,
                                        color = ScoldColors.TextSecondary,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // High-Contrast Theme-Adaptive Play Pill
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(playBrush, CircleShape)
                                    .liquidClickable(pressedScale = 0.93f, haptic = true) { playNextNow() }
                                    .padding(horizontal = 14.dp, vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = "Play next",
                                        tint = onAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Play",
                                        color = onAccent,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            // Dismiss Button
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(if (isLight) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.12f))
                                    .clickable { upNextDismissed = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Dismiss",
                                    tint = ScoldColors.TextSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        // Subtle Auto-Play Countdown Progress Strip
                        if (settings.autoPlayNext && durationMs > 0L) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .background(if (isLight) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.10f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(1f - remainingFrac)
                                        .fillMaxHeight()
                                        .background(playBrush)
                                )
                            }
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
            hasSelectionActive = hasActiveSelectionForUi,
            manualSourceLocked = manualSourceLocked,
            bufferingSkippedCount = bufferingStreamUrls.size,
            failedUrls = failedStreamUrls.toSet(),
            bufferingUrls = bufferingStreamUrls.toSet(),
            autoQualityMode = autoQualityMode,
            selectedSubtitleUrl = selectedSubtitleUrl,
            textTracks = textTracks,
            audioTracks = audioTracks,
            playbackSpeed = playbackSpeed,
            resizeMode = resizeMode,
            onSelectTab = { activeMenuTab = it },
            onClose = { activeMenuTab = null },
            onSelectAutoQuality = {
                val curPos = exoPlayer.currentPosition.coerceAtLeast(0L)
                val curDur = safePlayerDurationMs()
                autoQualityMode = true
                manualSourceLocked = false
                hasUserSelectedSource = true
                triedServersCount = 1
                headerFallbackMode = 0
                streamUrlOverride = null
                mirrorAttemptIndex = 0
                diagnosed403Reason = null
                isDiagnosing403 = false
                audioTrackFallbackAttempted = false
                autoSwitchedFromError = false
                recoveryNote = null
                playerError = null
                bufferingStalled = false
                lastPreparedMediaKey = ""
                val bestIdx = StreamUrlHelper.pickBestAutoStreamIndex(
                    streams = request.preloadedStreams,
                    preferredQuality = if (ScoldApp.instance.isOnWifi()) settings.wifiQuality else settings.mobileDataQuality,
                    onWifi = ScoldApp.instance.isOnWifi(),
                    dataSaverMode = settings.dataSaverMode,
                    failedUrls = failedStreamUrls.toSet(),
                    bufferingUrls = bufferingStreamUrls.toSet()
                ) ?: 0
                activeStreamIndex = bestIdx
                val best = request.preloadedStreams.getOrNull(bestIdx)
                activeStreamUrl = best?.url
                activeMenuTab = null
                saveCurrentProgressSafe(request, curPos, curDur, true)
                best?.let { onSourceSelected(request, it) }
            },
            onSelectQualityGroup = { firstIdx, stream ->
                val curPos = exoPlayer.currentPosition.coerceAtLeast(0L)
                val curDur = safePlayerDurationMs()
                autoQualityMode = false
                manualSourceLocked = false
                hasUserSelectedSource = true
                failedStreamUrls.clear()
                triedServersCount = 1
                headerFallbackMode = 0
                streamUrlOverride = null
                mirrorAttemptIndex = 0
                diagnosed403Reason = null
                isDiagnosing403 = false
                audioTrackFallbackAttempted = false
                autoSwitchedFromError = false
                recoveryNote = null
                playerError = null
                bufferingStalled = false
                lastPreparedMediaKey = ""
                activeStreamIndex = firstIdx
                activeStreamUrl = stream.url
                activeMenuTab = null
                saveCurrentProgressSafe(request, curPos, curDur, true)
                onSourceSelected(request, stream)
            },
            onSelectSource = { idx, stream ->
                val curPos = exoPlayer.currentPosition.coerceAtLeast(0L)
                val curDur = safePlayerDurationMs()
                autoQualityMode = false
                manualSourceLocked = true
                hasUserSelectedSource = true
                failedStreamUrls.clear()
                triedServersCount = 1
                headerFallbackMode = 0
                streamUrlOverride = null
                mirrorAttemptIndex = 0
                diagnosed403Reason = null
                isDiagnosing403 = false
                audioTrackFallbackAttempted = false
                autoSwitchedFromError = false
                recoveryNote = null
                playerError = null
                bufferingStalled = false
                lastPreparedMediaKey = ""
                activeStreamIndex = idx
                activeStreamUrl = stream.url
                activeMenuTab = null
                saveCurrentProgressSafe(request, curPos, curDur, true)
                onSourceSelected(request, stream)
            },
            onSelectEpisode = { ep ->
                val selected = ep.season == request.season &&
                    ep.episode == request.episode &&
                    ep.data == request.episodeData
                activeMenuTab = null
                if (!selected) {
                    saveCurrentProgressSafe(request, exoPlayer.currentPosition.coerceAtLeast(0L), safePlayerDurationMs(), true)
                    val activeKey = activeStream?.let { com.scold.app.data.store.SelectedSourceTempStore.canonicalSourceKey(it) }
                        ?.takeIf { it.isNotBlank() }
                    val activeStable = activeStream?.let { com.scold.app.data.store.SelectedSourceTempStore.stableSourceId(request.providerName, it) }
                    val reqWithSource = request.copy(
                        selectedSourceKey = activeKey ?: request.selectedSourceKey,
                        selectedStableSourceId = activeStable ?: request.selectedStableSourceId
                    )
                    onSelectEpisode(reqWithSource, ep)
                }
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
            onReloadSources = {
                onReloadSources(latestRequest)
            },
            showStreamRawNames = settings.streamingPrefs.showStreamRawNames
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
    isSeekable: Boolean = true,
    design: PlayerActionRegistry.PlayerDesignSpec,
    onSeek: (Long) -> Unit,
    onUnseekableTap: () -> Unit = {},
    onDragActiveChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    val currentDurationMs by rememberUpdatedState(durationMs)
    val currentIsSeekable by rememberUpdatedState(isSeekable)
    val currentOnSeek by rememberUpdatedState(onSeek)
    val currentOnUnseekableTap by rememberUpdatedState(onUnseekableTap)
    val currentOnDragActiveChange by rememberUpdatedState(onDragActiveChange)

    DisposableEffect(Unit) {
        onDispose { currentOnDragActiveChange(false) }
    }

    val activeFraction = when {
        isDragging -> dragFraction
        durationMs > 0L -> (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        else -> 0f
    }
    val bufferedFraction = if (durationMs > 0L) {
        (bufferedMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val canSeek = durationMs > 0L && isSeekable

    BoxWithConstraints(
        modifier = modifier
            .height(38.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val dur = currentDurationMs
                    if (!currentIsSeekable || dur <= 0L) {
                        currentOnUnseekableTap()
                        return@detectTapGestures
                    }
                    val frac = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    currentOnSeek((frac * dur).toLong())
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        val dur = currentDurationMs
                        if (!currentIsSeekable || dur <= 0L) {
                            currentOnUnseekableTap()
                            return@detectHorizontalDragGestures
                        }
                        isDragging = true
                        currentOnDragActiveChange(true)
                        dragFraction = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    },
                    onHorizontalDrag = { change, _ ->
                        if (!isDragging) return@detectHorizontalDragGestures
                        change.consume()
                        dragFraction = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    },
                    onDragEnd = {
                        if (!isDragging) return@detectHorizontalDragGestures
                        val dur = currentDurationMs
                        val target = (dragFraction * dur).toLong().coerceIn(0L, dur.coerceAtLeast(0L))
                        isDragging = false
                        currentOnDragActiveChange(false)
                        if (currentIsSeekable && dur > 0L) {
                            currentOnSeek(target)
                        }
                    },
                    onDragCancel = {
                        if (isDragging) {
                            isDragging = false
                            currentOnDragActiveChange(false)
                        }
                    }
                )
            },
        contentAlignment = Alignment.CenterStart
    ) {
        PlayerSeekTrackVisual(
            activeFraction = activeFraction,
            bufferedFraction = bufferedFraction,
            design = design,
            isDragging = isDragging,
            showThumb = canSeek,
            compact = false,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private fun buildVideoHeaders(
    stream: StreamSource,
    defaultUa: String,
    fallbackMode: Int = 0
): Map<String, String> {
    val blocked = StreamUrlHelper.BLOCKED_STREAM_HEADERS
    val streamUri = runCatching { URI(stream.url) }.getOrNull()
    val streamHost = streamUri?.host?.lowercase().orEmpty()
    val streamOrigin = if (streamUri?.scheme != null && streamUri.host != null) {
        val portSuffix = if (streamUri.port != -1 && streamUri.port != 80 && streamUri.port != 443) ":${streamUri.port}" else ""
        "${streamUri.scheme}://${streamUri.host}$portSuffix"
    } else ""

    val isPresigned = StreamUrlHelper.isPresignedCloudStorageUrl(stream.url)
    val isCdnDirectHost = isPresigned || StreamUrlHelper.isStrictCdnHost(streamHost)

    val out = linkedMapOf<String, String>()
    if (isPresigned) {
        // Presigned S3/Cloudflare R2 URLs validate signature in query string and reject
        // requests carrying extra Referer/Origin/Cookie/Authorization headers with HTTP 401/403.
        out["User-Agent"] = if (fallbackMode == 2 || fallbackMode == 4) {
            StreamUrlHelper.ALT_MEDIA_USER_AGENT
        } else {
            defaultUa
        }
        out["Accept"] = "*/*"
        return out
    }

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
            // Mode 3: send self-origin Referer + Origin matching the stream host (never on strict CDNs)
            out["User-Agent"] = defaultUa
            out["Accept"] = "*/*"
            out["Accept-Language"] = "en-US,en;q=0.9"
            if (!isCdnDirectHost && streamOrigin.isNotBlank()) {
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
            StreamUrlHelper.isHlsStreamUrl(stream.url, stream.isM3u8) ->
                builder.setMimeType(MimeTypes.APPLICATION_M3U8)
            StreamUrlHelper.isDashStreamUrl(stream.url, stream.isDash) ->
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
        error.errorCode == PlaybackException.ERROR_CODE_UNSPECIFIED -> {
            val detail = causeMsg.ifBlank { error.cause?.javaClass?.simpleName.orEmpty() }
            if (detail.isNotBlank()) "Stream error: ${detail.take(120)}"
            else error.localizedMessage?.take(140) ?: "Stream temporarily unavailable"
        }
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
