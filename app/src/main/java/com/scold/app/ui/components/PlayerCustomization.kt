package com.scold.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeMute
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.FitScreen
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hd
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.ScoldSettings
import com.scold.app.ui.theme.ScoldColors
import kotlin.math.roundToInt

@Immutable
data class PlayerActionSpec(
    val id: String,
    val label: String,
    val icon: ImageVector
)

object PlayerActionRegistry {
    val all: List<PlayerActionSpec> = listOf(
        PlayerActionSpec("pip", "PiP", Icons.Rounded.PictureInPictureAlt),
        PlayerActionSpec("aspect", "Aspect", Icons.Rounded.FitScreen),
        PlayerActionSpec("rotate", "Rotate", Icons.Rounded.ScreenRotation),
        PlayerActionSpec("lock", "Lock", Icons.Rounded.LockOpen),
        PlayerActionSpec("next", "Next", Icons.Rounded.SkipNext),
        PlayerActionSpec("episodes", "Episodes", Icons.Rounded.VideoLibrary),
        PlayerActionSpec("subtitles", "Subtitles", Icons.Rounded.ClosedCaption),
        PlayerActionSpec("audio", "Audio", Icons.Rounded.GraphicEq),
        PlayerActionSpec("speed", "More", Icons.Rounded.Tune),
        PlayerActionSpec("sources", "Sources", Icons.Rounded.Cloud),
        PlayerActionSpec("quality", "Quality", Icons.Rounded.Hd)
    )

    private val byId = all.associateBy { it.id }

    fun get(id: String): PlayerActionSpec? = byId[id]

    val layoutStyles = listOf(
        "Cinema Glass",
        "Stremio",
        "Nuvio",
        "YouTube",
        "Netflix",
        "Prime Video",
        "Minimal Clean",
        "Apple TV"
    )

    val seekBarStyles = listOf(
        "Auto",
        "Capsule White",
        "Accent Glow",
        "Thin Line",
        "Segmented",
        "YouTube Red",
        "Netflix Red",
        "Prime Blue",
        "Stremio Violet"
    )

    val buttonShapes = listOf("Circle", "Rounded", "Minimal")

    @Immutable
    data class PlayerDesignSpec(
        val id: String,
        val displayAccent: Color,
        val seekFillColors: List<Color>,
        val seekThumbColor: Color,
        val trackHeightDp: Float,
        val thumbSizeDp: Float,
        val spinnerColor: Color,
        val panelBg: Color,
        val centerBtnBg: Color,
        val playBtnBg: Color,
        val panelBorder: BorderStroke?,
        val useGlassSheen: Boolean,
        val isFlatControls: Boolean,
        val centerTitleTop: Boolean,
        val showXRayTag: Boolean,
        val topScrimAlpha: Float,
        val bottomScrimAlpha: Float
    )

    fun resolveDesignSpec(
        layoutStyle: String,
        seekBarStyle: String,
        opacity: Float
    ): PlayerDesignSpec {
        val op = opacity.coerceIn(0.35f, 1.0f)
        val normalizedLayout = when (layoutStyle) {
            "Netflix Classic" -> "Netflix"
            else -> layoutStyle
        }
        val baseAccent = when (normalizedLayout) {
            "YouTube" -> Color(0xFFFF0000)
            "Netflix" -> Color(0xFFE50914)
            "Prime Video" -> Color(0xFF00A8E1)
            "Stremio" -> Color(0xFF7B5BF5)
            "Nuvio" -> ScoldColors.CrimsonBright
            else -> ScoldColors.CrimsonBright
        }
        val resolvedSeekStyle = when {
            seekBarStyle != "Auto" -> seekBarStyle
            normalizedLayout == "YouTube" -> "YouTube Red"
            normalizedLayout == "Netflix" -> "Netflix Red"
            normalizedLayout == "Prime Video" -> "Prime Blue"
            normalizedLayout == "Stremio" -> "Stremio Violet"
            normalizedLayout == "Nuvio" -> "Accent Glow"
            else -> "Capsule White"
        }
        val seekColors = when (resolvedSeekStyle) {
            "YouTube Red" -> listOf(Color(0xFFFF0000), Color(0xFFFF2E2E))
            "Netflix Red" -> listOf(Color(0xFFE50914), Color(0xFFFF3838))
            "Prime Blue" -> listOf(Color(0xFF00A8E1), Color(0xFF4CD3FF))
            "Stremio Violet" -> listOf(Color(0xFF7B5BF5), Color(0xFFA78BFA))
            "Accent Glow" -> listOf(ScoldColors.Crimson, ScoldColors.GradientMid, ScoldColors.AccentEnd)
            else -> listOf(Color.White, Color.White)
        }
        val seekThumb = when (resolvedSeekStyle) {
            "YouTube Red" -> Color(0xFFFF0000)
            "Netflix Red" -> Color(0xFFE50914)
            "Prime Blue" -> Color(0xFF00A8E1)
            "Stremio Violet" -> Color(0xFFA78BFA)
            "Accent Glow" -> ScoldColors.CrimsonBright
            else -> Color.White
        }
        val trackH = when (resolvedSeekStyle) {
            "Thin Line" -> 2.5f
            "Segmented" -> 6f
            "YouTube Red" -> 3.5f
            "Netflix Red" -> 4f
            "Prime Blue" -> 3.5f
            "Stremio Violet" -> 4.5f
            else -> 4f
        }
        val thumbS = when (resolvedSeekStyle) {
            "Thin Line" -> 10f
            "Segmented" -> 15f
            "YouTube Red" -> 15f
            "Netflix Red" -> 16f
            "Prime Blue" -> 13f
            else -> 14f
        }
        return when (normalizedLayout) {
            "YouTube" -> PlayerDesignSpec(
                id = "YouTube",
                displayAccent = Color(0xFFFF0000),
                seekFillColors = seekColors,
                seekThumbColor = seekThumb,
                trackHeightDp = trackH,
                thumbSizeDp = thumbS,
                spinnerColor = Color.White,
                panelBg = Color.Transparent,
                centerBtnBg = Color.Black.copy(alpha = (op * 0.48f).coerceIn(0.20f, 0.62f)),
                playBtnBg = Color.Black.copy(alpha = (op * 0.56f).coerceIn(0.24f, 0.72f)),
                panelBorder = null,
                useGlassSheen = false,
                isFlatControls = true,
                centerTitleTop = false,
                showXRayTag = false,
                topScrimAlpha = 0.72f,
                bottomScrimAlpha = 0.82f
            )
            "Netflix" -> PlayerDesignSpec(
                id = "Netflix",
                displayAccent = Color(0xFFE50914),
                seekFillColors = seekColors,
                seekThumbColor = seekThumb,
                trackHeightDp = trackH,
                thumbSizeDp = thumbS,
                spinnerColor = Color(0xFFE50914),
                panelBg = Color.Transparent,
                centerBtnBg = Color.Transparent,
                playBtnBg = Color.Transparent,
                panelBorder = null,
                useGlassSheen = false,
                isFlatControls = true,
                centerTitleTop = true,
                showXRayTag = false,
                topScrimAlpha = 0.78f,
                bottomScrimAlpha = 0.88f
            )
            "Prime Video" -> PlayerDesignSpec(
                id = "Prime Video",
                displayAccent = Color(0xFF00A8E1),
                seekFillColors = seekColors,
                seekThumbColor = seekThumb,
                trackHeightDp = trackH,
                thumbSizeDp = thumbS,
                spinnerColor = Color(0xFF00A8E1),
                panelBg = Color(0xFF0F171E).copy(alpha = (op * 0.72f).coerceIn(0.28f, 0.86f)),
                centerBtnBg = Color(0xFF0F171E).copy(alpha = (op * 0.56f).coerceIn(0.20f, 0.72f)),
                playBtnBg = Color(0xFF00A8E1).copy(alpha = (op * 0.24f).coerceIn(0.14f, 0.40f)),
                panelBorder = BorderStroke(0.75.dp, Color(0xFF00A8E1).copy(alpha = 0.34f)),
                useGlassSheen = false,
                isFlatControls = false,
                centerTitleTop = false,
                showXRayTag = true,
                topScrimAlpha = 0.76f,
                bottomScrimAlpha = 0.86f
            )
            "Stremio" -> PlayerDesignSpec(
                id = "Stremio",
                displayAccent = Color(0xFF7B5BF5),
                seekFillColors = seekColors,
                seekThumbColor = seekThumb,
                trackHeightDp = trackH,
                thumbSizeDp = thumbS,
                spinnerColor = Color(0xFF9F87FF),
                panelBg = Color(0xFF100E1B).copy(alpha = (op * 0.76f).coerceIn(0.28f, 0.88f)),
                centerBtnBg = Color(0xFF141126).copy(alpha = (op * 0.68f).coerceIn(0.24f, 0.82f)),
                playBtnBg = Color(0xFF7B5BF5).copy(alpha = (op * 0.34f).coerceIn(0.20f, 0.52f)),
                panelBorder = BorderStroke(0.85.dp, Color(0xFF9F87FF).copy(alpha = 0.38f)),
                useGlassSheen = false,
                isFlatControls = false,
                centerTitleTop = false,
                showXRayTag = false,
                topScrimAlpha = 0.68f,
                bottomScrimAlpha = 0.80f
            )
            "Nuvio" -> PlayerDesignSpec(
                id = "Nuvio",
                displayAccent = ScoldColors.CrimsonBright,
                seekFillColors = seekColors,
                seekThumbColor = seekThumb,
                trackHeightDp = trackH,
                thumbSizeDp = thumbS,
                spinnerColor = ScoldColors.CrimsonBright,
                panelBg = Color(0xFF1C1613).copy(alpha = (op * 0.86f).coerceIn(0.32f, 0.94f)),
                centerBtnBg = Color(0xFF211A16).copy(alpha = (op * 0.78f).coerceIn(0.28f, 0.88f)),
                playBtnBg = ScoldColors.Crimson.copy(alpha = (op * 0.28f).coerceIn(0.18f, 0.45f)),
                panelBorder = BorderStroke(0.9.dp, ScoldColors.GlassPearlHighlight.copy(alpha = 0.34f)),
                useGlassSheen = true,
                isFlatControls = false,
                centerTitleTop = false,
                showXRayTag = false,
                topScrimAlpha = 0.64f,
                bottomScrimAlpha = 0.78f
            )
            "Minimal Clean" -> PlayerDesignSpec(
                id = "Minimal Clean",
                displayAccent = baseAccent,
                seekFillColors = seekColors,
                seekThumbColor = seekThumb,
                trackHeightDp = trackH,
                thumbSizeDp = thumbS,
                spinnerColor = Color.White,
                panelBg = Color.Transparent,
                centerBtnBg = Color.Transparent,
                playBtnBg = Color.White.copy(alpha = 0.14f),
                panelBorder = null,
                useGlassSheen = false,
                isFlatControls = true,
                centerTitleTop = false,
                showXRayTag = false,
                topScrimAlpha = 0.56f,
                bottomScrimAlpha = 0.68f
            )
            "Apple TV" -> PlayerDesignSpec(
                id = "Apple TV",
                displayAccent = Color.White,
                seekFillColors = seekColors,
                seekThumbColor = seekThumb,
                trackHeightDp = trackH,
                thumbSizeDp = thumbS,
                spinnerColor = Color.White,
                panelBg = Color(0xFF231B16).copy(alpha = (op * 0.84f).coerceIn(0.32f, 0.92f)),
                centerBtnBg = Color(0xFF231B16).copy(alpha = (op * 0.76f).coerceIn(0.28f, 0.88f)),
                playBtnBg = Color(0xFF2A211C).copy(alpha = (op * 0.90f).coerceIn(0.34f, 0.95f)),
                panelBorder = BorderStroke(0.95.dp, ScoldColors.GlassPearlHighlight.copy(alpha = 0.34f)),
                useGlassSheen = true,
                isFlatControls = false,
                centerTitleTop = false,
                showXRayTag = false,
                topScrimAlpha = 0.62f,
                bottomScrimAlpha = 0.74f
            )
            else -> PlayerDesignSpec( // Cinema Glass
                id = "Cinema Glass",
                displayAccent = ScoldColors.CrimsonBright,
                seekFillColors = seekColors,
                seekThumbColor = seekThumb,
                trackHeightDp = trackH,
                thumbSizeDp = thumbS,
                spinnerColor = Color.White,
                panelBg = ScoldColors.GlassFill.copy(alpha = (op * 0.94f).coerceIn(0.32f, 0.96f)),
                centerBtnBg = Color(0x80211914).copy(alpha = (op * 0.72f).coerceIn(0.28f, 0.85f)),
                playBtnBg = Color(0x94261D17).copy(alpha = (op * 0.88f).coerceIn(0.32f, 0.95f)),
                panelBorder = BorderStroke(0.85.dp, Color.White.copy(alpha = if (ScoldColors.gradientsEnabled) 0.30f else 0.18f)),
                useGlassSheen = true,
                isFlatControls = false,
                centerTitleTop = false,
                showXRayTag = false,
                topScrimAlpha = 0.62f,
                bottomScrimAlpha = 0.74f
            )
        }
    }

    fun resolveShape(shapeName: String, radiusDp: Dp = 14.dp): Shape = when (shapeName) {
        "Rounded" -> RoundedCornerShape(radiusDp)
        "Minimal" -> RoundedCornerShape(10.dp)
        else -> CircleShape
    }

    fun presetPlacement(name: String): Triple<List<String>, List<String>, List<String>> = when (name) {
        "Cinema" -> Triple(
            listOf("lock", "rotate"),
            emptyList(),
            listOf("episodes", "subtitles", "audio", "speed", "aspect", "next")
        )
        "All Bottom" -> Triple(
            emptyList(),
            emptyList(),
            listOf("episodes", "subtitles", "audio", "quality", "sources", "speed", "aspect", "pip", "lock", "next")
        )
        "All Top" -> Triple(
            listOf("pip", "aspect", "rotate", "lock", "subtitles", "audio", "quality", "speed", "next"),
            emptyList(),
            listOf("episodes")
        )
        "Minimal" -> Triple(
            listOf("lock"),
            emptyList(),
            listOf("subtitles", "audio", "next")
        )
        else -> Triple( // Default
            listOf("pip", "aspect", "rotate", "lock", "next"),
            emptyList(),
            listOf("episodes", "subtitles", "speed", "audio")
        )
    }

    fun hiddenIcons(settings: ScoldSettings): List<String> {
        val used = (settings.playerTopIcons + settings.playerBottomIcons).toSet()
        return all.map { it.id }.filter { it !in used }
    }
}

/**
 * Interactive draggable vertical glass slider used for BOTH Brightness (left) and Volume (right)
 * in the real Video Player AND inside the live Settings preview.
 */
@Composable
fun PlayerVerticalSlider(
    value: Float,
    isVolume: Boolean,
    controlsOpacity: Float,
    buttonShape: String,
    accentGlow: Boolean,
    onValueChange: (Float) -> Unit,
    onDragActiveChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val clamped = value.coerceIn(0f, 1f)
    val trackHeight = if (compact) 74.dp else 128.dp
    val trackWidth = if (compact) 4.dp else 6.dp
    val containerPadH = if (compact) 7.dp else 10.dp
    val containerPadV = if (compact) 8.dp else 12.dp
    val iconSize = if (compact) 13.dp else 18.dp
    val containerShape = PlayerActionRegistry.resolveShape(buttonShape, 16.dp)
    val isMinimal = buttonShape == "Minimal"

    val icon = if (isVolume) {
        when {
            clamped <= 0.01f -> Icons.AutoMirrored.Rounded.VolumeOff
            clamped < 0.45f -> Icons.AutoMirrored.Rounded.VolumeMute
            else -> Icons.AutoMirrored.Rounded.VolumeUp
        }
    } else {
        when {
            clamped < 0.30f -> Icons.Rounded.BrightnessLow
            clamped < 0.72f -> Icons.Rounded.BrightnessMedium
            else -> Icons.Rounded.BrightnessHigh
        }
    }

    val fillBrush = if (accentGlow && ScoldColors.gradientsEnabled) {
        Brush.verticalGradient(listOf(ScoldColors.CrimsonBright, ScoldColors.AccentEnd))
    } else {
        Brush.verticalGradient(listOf(Color.White, Color.White))
    }

    val bgColor = if (isMinimal) Color.Black.copy(alpha = (controlsOpacity * 0.45f).coerceIn(0.18f, 0.55f))
    else Color(0xFF1D1612).copy(alpha = (controlsOpacity * 0.86f).coerceIn(0.30f, 0.92f))

    val borderStroke = if (isMinimal) null else BorderStroke(0.85.dp, ScoldColors.GlassPearlHighlight.copy(alpha = 0.28f))

    val activeTint by animateColorAsState(
        targetValue = if (accentGlow) ScoldColors.CrimsonBright else Color.White,
        animationSpec = tween(150),
        label = "slider_tint"
    )

    val latestOnValueChange = androidx.compose.runtime.rememberUpdatedState(onValueChange)
    val latestOnDragActiveChange = androidx.compose.runtime.rememberUpdatedState(onDragActiveChange)

    Surface(
        shape = containerShape,
        color = bgColor,
        border = borderStroke,
        modifier = modifier
            .let { mod ->
                if (!isMinimal) mod.adaptiveGlassSheen(cornerRadius = if (buttonShape == "Circle") 26.dp else 16.dp, topAlpha = 0.22f, isLight = false)
                else mod
            }
            .pointerInput(isVolume) {
                detectTapGestures { offset ->
                    val frac = (1f - (offset.y / size.height.coerceAtLeast(1))).coerceIn(0f, 1f)
                    latestOnValueChange.value(frac)
                }
            }
            .pointerInput(isVolume) {
                detectVerticalDragGestures(
                    onDragStart = { offset ->
                        latestOnDragActiveChange.value(true)
                        val frac = (1f - (offset.y / size.height.coerceAtLeast(1))).coerceIn(0f, 1f)
                        latestOnValueChange.value(frac)
                    },
                    onDragEnd = { latestOnDragActiveChange.value(false) },
                    onDragCancel = { latestOnDragActiveChange.value(false) },
                    onVerticalDrag = { change, _ ->
                        change.consume()
                        val frac = (1f - (change.position.y / size.height.coerceAtLeast(1))).coerceIn(0f, 1f)
                        latestOnValueChange.value(frac)
                    }
                )
            }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = containerPadH, vertical = containerPadV),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = if (isVolume) "Volume" else "Brightness",
                tint = activeTint,
                modifier = Modifier.size(iconSize)
            )
            Box(
                modifier = Modifier
                    .width(trackWidth)
                    .height(trackHeight)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.22f)),
                contentAlignment = Alignment.BottomCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(clamped.coerceAtLeast(0.03f))
                        .clip(CircleShape)
                        .background(fillBrush)
                )
            }
            Text(
                text = "${(clamped * 100f).roundToInt()}%",
                color = Color.White.copy(alpha = 0.94f),
                fontSize = if (compact) 8.sp else 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Real-time interactive 16:9 miniature Video Player preview inside Settings.
 * Reflects EVERY player setting live: Layout Style, Seek Bar Style, Button Shape,
 * Opacity, Center Button Scale, Top / Center / Bottom icons, Brightness & Volume sliders,
 * Title/Logo, Rating Badge, Source Badge, Time Remaining, and Buffer Spinner.
 */
@Composable
fun PlayerPreviewCard(
    settings: ScoldSettings,
    modifier: Modifier = Modifier
) {
    var previewPlaying by remember { mutableStateOf(true) }
    var previewBrightness by remember { mutableFloatStateOf(0.72f) }
    var previewVolume by remember { mutableFloatStateOf(0.64f) }

    val design = PlayerActionRegistry.resolveDesignSpec(
        layoutStyle = settings.playerLayoutStyle,
        seekBarStyle = settings.playerSeekBarStyle,
        opacity = settings.playerControlsOpacity
    )
    val btnShape = PlayerActionRegistry.resolveShape(settings.playerButtonShape, 10.dp)
    val isMinimalBtn = settings.playerButtonShape == "Minimal" || design.isFlatControls
    val glassBg = design.panelBg
    val glassBorder = if (isMinimalBtn) null else design.panelBorder
    val barPadding = 10.dp
    val iconSize = 14.dp
    val centerScale = settings.playerCenterButtonScale.coerceIn(0.80f, 1.25f)
    val hasAccentBar = design.seekFillColors.first() != Color.White

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .adaptiveShadow(elevation = 12.dp, shape = RoundedCornerShape(18.dp), ambientAlpha = 0.62f)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        design.displayAccent.copy(alpha = 0.16f),
                        Color(0xFF120E0B),
                        ScoldColors.GlassAmberRim.copy(alpha = 0.18f)
                    )
                )
            )
            .border(0.9.dp, ScoldColors.Border, RoundedCornerShape(18.dp))
    ) {
        // Subtle simulated cinema backdrop + brightness overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = design.topScrimAlpha),
                        0.45f to Color.Transparent,
                        1f to Color.Black.copy(alpha = design.bottomScrimAlpha)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = ((1f - previewBrightness) * 0.45f).coerceIn(0f, 0.45f)))
        )

        // TOP BAR (centered title for Netflix, Prime X-Ray tag for Prime Video, flat for YouTube/Minimal)
        if (design.centerTitleTop) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = barPadding, vertical = barPadding)
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(14.dp)
                        .align(Alignment.CenterStart)
                )
                if (settings.playerShowTitleLogo) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Text(
                            "INTERSTELLAR",
                            color = Color.White,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.7.sp,
                            maxLines = 1
                        )
                        Text(
                            "S1:E1 · 4K HDR",
                            color = Color.White.copy(alpha = 0.74f),
                            fontSize = 6.5.sp,
                            maxLines = 1
                        )
                    }
                }
                if (settings.playerTopIcons.isNotEmpty()) {
                    Row(
                        modifier = Modifier.align(Alignment.CenterEnd),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        settings.playerTopIcons.take(3).forEach { id ->
                            PlayerActionRegistry.get(id)?.let { spec ->
                                Icon(spec.icon, contentDescription = spec.label, tint = Color.White, modifier = Modifier.size(iconSize - 1.dp))
                            }
                        }
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = barPadding, vertical = barPadding),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                if (settings.playerShowTitleLogo) {
                    Surface(
                        shape = btnShape,
                        color = glassBg,
                        border = glassBorder
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        "INTERSTELLAR",
                                        color = Color.White,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1
                                    )
                                    if (design.showXRayTag) {
                                        Text(
                                            "X-Ray",
                                            color = Color(0xFF00A8E1),
                                            fontSize = 5.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier
                                                .border(0.5.dp, Color(0xFF00A8E1).copy(alpha = 0.6f), RoundedCornerShape(3.dp))
                                                .padding(horizontal = 2.5.dp, vertical = 0.5.dp)
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        "S1 E1 · 4K HDR",
                                        color = Color.White.copy(alpha = 0.78f),
                                        fontSize = 6.5.sp,
                                        maxLines = 1
                                    )
                                    if (settings.playerShowRatingBadge) {
                                        Text(
                                            "U/A 13+",
                                            color = Color.White.copy(alpha = 0.9f),
                                            fontSize = 5.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .border(0.5.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(3.dp))
                                                .padding(horizontal = 2.5.dp, vertical = 0.5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }

                if (settings.playerTopIcons.isNotEmpty()) {
                    Surface(
                        shape = btnShape,
                        color = glassBg,
                        border = glassBorder
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            settings.playerTopIcons.take(6).forEach { id ->
                                PlayerActionRegistry.get(id)?.let { spec ->
                                    Icon(
                                        spec.icon,
                                        contentDescription = spec.label,
                                        tint = Color.White,
                                        modifier = Modifier.size(iconSize)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Design badge tag (top-left under title when flat)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = if (design.centerTitleTop) 32.dp else 8.dp)
                .clip(CircleShape)
                .background(design.displayAccent.copy(alpha = 0.22f))
                .border(0.5.dp, design.displayAccent.copy(alpha = 0.55f), CircleShape)
                .padding(horizontal = 6.dp, vertical = 1.5.dp)
        ) {
            Text(
                text = design.id.uppercase(),
                color = Color.White,
                fontSize = 6.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.6.sp
            )
        }

        // LEFT BRIGHTNESS SLIDER
        if (settings.playerShowSideSliders && settings.playerBrightnessGesture) {
            PlayerVerticalSlider(
                value = previewBrightness,
                isVolume = false,
                controlsOpacity = settings.playerControlsOpacity,
                buttonShape = settings.playerButtonShape,
                accentGlow = hasAccentBar,
                onValueChange = { previewBrightness = it },
                compact = true,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 8.dp)
            )
        }

        // RIGHT VOLUME SLIDER
        if (settings.playerShowSideSliders && settings.playerVolumeGesture) {
            PlayerVerticalSlider(
                value = previewVolume,
                isVolume = true,
                controlsOpacity = settings.playerControlsOpacity,
                buttonShape = settings.playerButtonShape,
                accentGlow = hasAccentBar,
                onValueChange = { previewVolume = it },
                compact = true,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp)
            )
        }

        // CENTER CONTROLS
        Row(
            modifier = Modifier.align(Alignment.Center),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy((10 * centerScale).dp)
        ) {
            Surface(
                shape = btnShape,
                color = design.centerBtnBg,
                border = glassBorder
            ) {
                Box(modifier = Modifier.size((24 * centerScale).dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Replay10, contentDescription = null, tint = Color.White, modifier = Modifier.size((14 * centerScale).dp))
                }
            }
            Box(contentAlignment = Alignment.Center) {
                if (settings.playerShowBufferSpinner) {
                    CircularProgressIndicator(
                        color = design.spinnerColor,
                        strokeWidth = 1.8.dp,
                        modifier = Modifier.size((42 * centerScale).dp)
                    )
                }
                Surface(
                    shape = btnShape,
                    color = design.playBtnBg,
                    border = if (isMinimalBtn) null else BorderStroke(0.95.dp, design.displayAccent.copy(alpha = 0.55f)),
                    modifier = Modifier.liquidClickable(pressedScale = 0.9f) { previewPlaying = !previewPlaying }
                ) {
                    Box(modifier = Modifier.size((34 * centerScale).dp), contentAlignment = Alignment.Center) {
                        Icon(
                            if (previewPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size((20 * centerScale).dp)
                        )
                    }
                }
            }
            Surface(
                shape = btnShape,
                color = design.centerBtnBg,
                border = glassBorder
            ) {
                Box(modifier = Modifier.size((24 * centerScale).dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Forward10, contentDescription = null, tint = Color.White, modifier = Modifier.size((14 * centerScale).dp))
                }
            }
        }

        // BOTTOM SEEK BAR + CONTROLS
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = barPadding, vertical = barPadding),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            val trackH = (design.trackHeightDp * 0.85f).dp
            val barBrush = if (design.seekFillColors.size >= 2) {
                ScoldColors.buildGradientBrush(design.seekFillColors, "Horizontal")
            } else {
                Brush.horizontalGradient(listOf(Color.White, Color.White))
            }
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(trackH)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.62f)
                        .height(trackH)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.42f))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.36f)
                        .height(trackH)
                        .clip(CircleShape)
                        .background(barBrush)
                )
                val thumbSize = (design.thumbSizeDp * 0.65f).dp
                Box(
                    modifier = Modifier
                        .offset(x = (maxWidth - thumbSize) * 0.36f)
                        .size(thumbSize)
                        .clip(CircleShape)
                        .background(design.seekThumbColor)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(shape = btnShape, color = glassBg, border = glassBorder) {
                    Text(
                        text = if (settings.playerShowTimeRemaining) "14:22 / -26:02" else "14:22 / 40:24",
                        color = Color.White,
                        fontSize = 7.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }

                if (settings.playerBottomIcons.isNotEmpty() || settings.playerShowSourceBadge) {
                    Surface(shape = btnShape, color = glassBg, border = glassBorder) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            settings.playerBottomIcons.take(6).forEach { id ->
                                PlayerActionRegistry.get(id)?.let { spec ->
                                    Icon(
                                        spec.icon,
                                        contentDescription = spec.label,
                                        tint = if (id == "subtitles") design.displayAccent else Color.White,
                                        modifier = Modifier.size(iconSize - 1.dp)
                                    )
                                }
                            }
                            if (settings.playerShowSourceBadge) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(4.5.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF22C55E))
                                    )
                                    Text(
                                        "Server 1",
                                        color = Color.White,
                                        fontSize = 6.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "4K",
                                        color = Color(0xFF0A0C0F),
                                        fontSize = 5.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(Color.White)
                                            .padding(horizontal = 3.dp, vertical = 0.5.dp)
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
