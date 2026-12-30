package com.scold.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.KeyboardArrowDown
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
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
import kotlin.math.sin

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
        "ColorOS Fluid",
        "ColorOS Pill",
        "Capsule White",
        "Accent Glow",
        "Thin Line",
        "Segmented",
        "YouTube Red",
        "Netflix Red",
        "Prime Blue",
        "Stremio Violet",
        "Neon Pulse",
        "Frosted Glass"
    )

    val buttonShapes = listOf("Circle", "Rounded", "Square", "Minimal")
    val centerButtonStyles = listOf(
        "Classic Solid",
        "Glass Ring",
        "Minimal Icon",
        "Capsule Split",
        "Halo Glow",
        "Soft Square",
        "Outlined Pro",
        "Cinema Filled"
    )
    val controlBarStyles = listOf("Auto", "Floating Pills", "Docked Bar", "Borderless")
    val loadingDesigns = listOf(
        "Horizontal Dock",
        "Centered Cinema",
        "Minimal Pulse",
        "Orbital Ring",
        "Spotlight Split",
        "Wave Equalizer",
        "Neon Glass"
    )

    @Immutable
    data class PlayerDesignSpec(
        val id: String,
        val displayAccent: Color,
        val seekStyleName: String,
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
        val useDockedBar: Boolean,
        val useIconLabelsByDefault: Boolean,
        val inlineSeekTimestamps: Boolean,
        val topScrimAlpha: Float,
        val bottomScrimAlpha: Float
    )

    fun resolveDesignSpec(
        layoutStyle: String,
        seekBarStyle: String,
        opacity: Float,
        seekBarHeightOverride: Float = 0f,
        controlBarStyle: String = "Auto",
        scrimStrength: Float = 1.0f
    ): PlayerDesignSpec {
        val op = opacity.coerceIn(0.35f, 1.0f)
        val scrimMul = scrimStrength.coerceIn(0.0f, 1.0f)
        val normalizedLayout = when (layoutStyle) {
            "Netflix Classic" -> "Netflix"
            "Compact Pro" -> "Minimal Clean"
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
            normalizedLayout == "Minimal Clean" -> "Thin Line"
            else -> "Capsule White"
        }
        val seekColors = when (resolvedSeekStyle) {
            "ColorOS Fluid" -> listOf(Color(0xFF4ADE80), Color(0xFF38BDF8))
            "ColorOS Pill" -> listOf(Color.White, Color(0xFFE2E8F0))
            "Neon Pulse" -> listOf(Color(0xFF22D3EE), Color(0xFFA855F7), Color(0xFFEC4899))
            "Frosted Glass" -> listOf(Color.White.copy(alpha = 0.88f), Color.White.copy(alpha = 0.58f))
            "YouTube Red" -> listOf(Color(0xFFFF0000), Color(0xFFFF2E2E))
            "Netflix Red" -> listOf(Color(0xFFE50914), Color(0xFFFF3838))
            "Prime Blue" -> listOf(Color(0xFF00A8E1), Color(0xFF4CD3FF))
            "Stremio Violet" -> listOf(Color(0xFF7B5BF5), Color(0xFFA78BFA))
            "Accent Glow" -> listOf(ScoldColors.Crimson, ScoldColors.GradientMid, ScoldColors.AccentEnd)
            else -> listOf(Color.White, Color.White)
        }
        val seekThumb = when (resolvedSeekStyle) {
            "ColorOS Fluid" -> Color.White
            "ColorOS Pill" -> Color.White
            "Neon Pulse" -> Color(0xFF22D3EE)
            "Frosted Glass" -> Color.White
            "YouTube Red" -> Color(0xFFFF0000)
            "Netflix Red" -> Color(0xFFE50914)
            "Prime Blue" -> Color(0xFF00A8E1)
            "Stremio Violet" -> Color(0xFFA78BFA)
            "Accent Glow" -> ScoldColors.CrimsonBright
            else -> Color.White
        }
        val defaultTrackH = when (resolvedSeekStyle) {
            "ColorOS Fluid" -> 6f
            "ColorOS Pill" -> 8f
            "Frosted Glass" -> 7f
            "Neon Pulse" -> 4.5f
            "Thin Line" -> 2.5f
            "Segmented" -> 6f
            "YouTube Red" -> 3.5f
            "Netflix Red" -> 4f
            "Prime Blue" -> 3.5f
            "Stremio Violet" -> 4.5f
            else -> 4f
        }
        val trackH = if (seekBarHeightOverride > 0.5f && resolvedSeekStyle !in setOf("ColorOS Pill", "ColorOS Fluid")) {
            seekBarHeightOverride.coerceIn(2f, 8f)
        } else if (seekBarHeightOverride > 0.5f) {
            maxOf(seekBarHeightOverride.coerceIn(3f, 9f), defaultTrackH * 0.75f)
        } else defaultTrackH
        val thumbS = when (resolvedSeekStyle) {
            "ColorOS Pill" -> 0f
            "ColorOS Fluid" -> (trackH * 2.2f).coerceIn(11f, 16f)
            else -> (trackH * 3.0f).coerceIn(10f, 18f)
        }

        val baseSpec = when (normalizedLayout) {
            "YouTube" -> PlayerDesignSpec(
                id = "YouTube",
                displayAccent = Color(0xFFFF0000),
                seekStyleName = resolvedSeekStyle,
                seekFillColors = seekColors,
                seekThumbColor = seekThumb,
                trackHeightDp = trackH,
                thumbSizeDp = thumbS,
                spinnerColor = Color.White,
                panelBg = Color.Transparent,
                centerBtnBg = Color.Black.copy(alpha = (op * 0.50f).coerceIn(0.20f, 0.65f)),
                playBtnBg = Color.Black.copy(alpha = (op * 0.58f).coerceIn(0.24f, 0.72f)),
                panelBorder = null,
                useGlassSheen = false,
                isFlatControls = true,
                centerTitleTop = false,
                showXRayTag = false,
                useDockedBar = false,
                useIconLabelsByDefault = false,
                inlineSeekTimestamps = false,
                topScrimAlpha = 0.72f * scrimMul,
                bottomScrimAlpha = 0.84f * scrimMul
            )
            "Netflix" -> PlayerDesignSpec(
                id = "Netflix",
                displayAccent = Color(0xFFE50914),
                seekStyleName = resolvedSeekStyle,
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
                useDockedBar = false,
                useIconLabelsByDefault = true,
                inlineSeekTimestamps = true,
                topScrimAlpha = 0.78f * scrimMul,
                bottomScrimAlpha = 0.88f * scrimMul
            )
            "Prime Video" -> PlayerDesignSpec(
                id = "Prime Video",
                displayAccent = Color(0xFF00A8E1),
                seekStyleName = resolvedSeekStyle,
                seekFillColors = seekColors,
                seekThumbColor = seekThumb,
                trackHeightDp = trackH,
                thumbSizeDp = thumbS,
                spinnerColor = Color(0xFF00A8E1),
                panelBg = Color(0xFF0F171E).copy(alpha = (op * 0.78f).coerceIn(0.28f, 0.90f)),
                centerBtnBg = Color(0xFF0F171E).copy(alpha = (op * 0.62f).coerceIn(0.20f, 0.75f)),
                playBtnBg = Color(0xFF00A8E1).copy(alpha = (op * 0.28f).coerceIn(0.14f, 0.45f)),
                panelBorder = BorderStroke(0.8.dp, Color(0xFF00A8E1).copy(alpha = 0.36f)),
                useGlassSheen = false,
                isFlatControls = false,
                centerTitleTop = false,
                showXRayTag = true,
                useDockedBar = false,
                useIconLabelsByDefault = true,
                inlineSeekTimestamps = true,
                topScrimAlpha = 0.76f * scrimMul,
                bottomScrimAlpha = 0.86f * scrimMul
            )
            "Stremio" -> PlayerDesignSpec(
                id = "Stremio",
                displayAccent = Color(0xFF7B5BF5),
                seekStyleName = resolvedSeekStyle,
                seekFillColors = seekColors,
                seekThumbColor = seekThumb,
                trackHeightDp = trackH,
                thumbSizeDp = thumbS,
                spinnerColor = Color(0xFF9F87FF),
                panelBg = Color(0xFF0F0D1D).copy(alpha = (op * 0.88f).coerceIn(0.32f, 0.94f)),
                centerBtnBg = Color(0xFF17132D).copy(alpha = (op * 0.72f).coerceIn(0.24f, 0.84f)),
                playBtnBg = Color(0xFF7B5BF5).copy(alpha = (op * 0.88f).coerceIn(0.35f, 0.95f)),
                panelBorder = BorderStroke(0.9.dp, Color(0xFF9F87FF).copy(alpha = 0.42f)),
                useGlassSheen = false,
                isFlatControls = false,
                centerTitleTop = false,
                showXRayTag = false,
                useDockedBar = true,
                useIconLabelsByDefault = false,
                inlineSeekTimestamps = false,
                topScrimAlpha = 0.68f * scrimMul,
                bottomScrimAlpha = 0.82f * scrimMul
            )
            "Nuvio" -> PlayerDesignSpec(
                id = "Nuvio",
                displayAccent = ScoldColors.CrimsonBright,
                seekStyleName = resolvedSeekStyle,
                seekFillColors = seekColors,
                seekThumbColor = seekThumb,
                trackHeightDp = trackH,
                thumbSizeDp = thumbS,
                spinnerColor = ScoldColors.CrimsonBright,
                panelBg = Color(0xFF181312).copy(alpha = (op * 0.84f).coerceIn(0.32f, 0.94f)),
                centerBtnBg = Color(0xFF211A16).copy(alpha = (op * 0.72f).coerceIn(0.28f, 0.86f)),
                playBtnBg = ScoldColors.Crimson.copy(alpha = (op * 0.30f).coerceIn(0.18f, 0.48f)),
                panelBorder = BorderStroke(0.95.dp, ScoldColors.GlassPearlHighlight.copy(alpha = 0.36f)),
                useGlassSheen = true,
                isFlatControls = false,
                centerTitleTop = false,
                showXRayTag = false,
                useDockedBar = true,
                useIconLabelsByDefault = false,
                inlineSeekTimestamps = true,
                topScrimAlpha = 0.62f * scrimMul,
                bottomScrimAlpha = 0.78f * scrimMul
            )
            "Minimal Clean" -> PlayerDesignSpec(
                id = "Minimal Clean",
                displayAccent = baseAccent,
                seekStyleName = resolvedSeekStyle,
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
                useDockedBar = false,
                useIconLabelsByDefault = false,
                inlineSeekTimestamps = false,
                topScrimAlpha = 0.52f * scrimMul,
                bottomScrimAlpha = 0.66f * scrimMul
            )
            "Apple TV" -> PlayerDesignSpec(
                id = "Apple TV",
                displayAccent = Color.White,
                seekStyleName = resolvedSeekStyle,
                seekFillColors = seekColors,
                seekThumbColor = seekThumb,
                trackHeightDp = trackH,
                thumbSizeDp = thumbS,
                spinnerColor = Color.White,
                panelBg = Color(0xFF221D1A).copy(alpha = (op * 0.76f).coerceIn(0.28f, 0.90f)),
                centerBtnBg = Color(0xFF221D1A).copy(alpha = (op * 0.70f).coerceIn(0.24f, 0.84f)),
                playBtnBg = Color(0xFF2A2420).copy(alpha = (op * 0.86f).coerceIn(0.32f, 0.94f)),
                panelBorder = BorderStroke(0.95.dp, Color.White.copy(alpha = 0.34f)),
                useGlassSheen = true,
                isFlatControls = false,
                centerTitleTop = false,
                showXRayTag = false,
                useDockedBar = true,
                useIconLabelsByDefault = false,
                inlineSeekTimestamps = true,
                topScrimAlpha = 0.58f * scrimMul,
                bottomScrimAlpha = 0.72f * scrimMul
            )
            else -> PlayerDesignSpec( // Cinema Glass
                id = "Cinema Glass",
                displayAccent = ScoldColors.CrimsonBright,
                seekStyleName = resolvedSeekStyle,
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
                useDockedBar = false,
                useIconLabelsByDefault = false,
                inlineSeekTimestamps = false,
                topScrimAlpha = 0.62f * scrimMul,
                bottomScrimAlpha = 0.74f * scrimMul
            )
        }

        // Apply optional Control Bar Style override
        return when (controlBarStyle) {
            "Borderless" -> baseSpec.copy(
                panelBg = Color.Transparent,
                panelBorder = null,
                useGlassSheen = false,
                isFlatControls = true
            )
            "Floating Pills" -> baseSpec.copy(
                panelBg = if (baseSpec.panelBg == Color.Transparent) Color(0xFF181412).copy(alpha = (op * 0.78f).coerceIn(0.28f, 0.92f)) else baseSpec.panelBg,
                panelBorder = baseSpec.panelBorder ?: BorderStroke(0.85.dp, Color.White.copy(alpha = 0.28f)),
                isFlatControls = false,
                useDockedBar = false
            )
            "Docked Bar" -> baseSpec.copy(
                panelBg = if (baseSpec.panelBg == Color.Transparent) Color(0xFF151211).copy(alpha = (op * 0.88f).coerceIn(0.32f, 0.95f)) else baseSpec.panelBg,
                panelBorder = baseSpec.panelBorder ?: BorderStroke(0.85.dp, Color.White.copy(alpha = 0.24f)),
                isFlatControls = false,
                useDockedBar = true
            )
            else -> baseSpec
        }
    }

    fun resolveShape(shapeName: String, radiusDp: Dp = 14.dp): Shape = when (shapeName) {
        "Rounded" -> RoundedCornerShape(radiusDp)
        "Square" -> RoundedCornerShape(6.dp)
        "Minimal" -> RoundedCornerShape(10.dp)
        else -> CircleShape
    }

    fun presetPlacement(name: String): Pair<List<String>, List<String>> = when (name) {
        "Cinema" -> Pair(
            listOf("lock", "rotate"),
            listOf("episodes", "subtitles", "audio", "speed", "aspect", "next")
        )
        "All Bottom" -> Pair(
            emptyList(),
            listOf("episodes", "subtitles", "audio", "quality", "sources", "speed", "aspect", "pip", "lock", "next")
        )
        "All Top" -> Pair(
            listOf("pip", "aspect", "rotate", "lock", "subtitles", "audio", "quality", "speed", "next"),
            listOf("episodes")
        )
        "Minimal" -> Pair(
            listOf("lock"),
            listOf("subtitles", "audio", "next")
        )
        else -> Pair( // Default
            listOf("pip", "aspect", "rotate", "lock", "next"),
            listOf("episodes", "subtitles", "speed", "audio")
        )
    }

    fun unusedIcons(settings: ScoldSettings): List<String> {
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
    val trackHeight = if (compact) 68.dp else 128.dp
    val trackWidth = if (compact) 3.5.dp else 6.dp
    val containerPadH = if (compact) 6.dp else 10.dp
    val containerPadV = if (compact) 7.dp else 12.dp
    val iconSize = if (compact) 12.dp else 18.dp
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
            .pointerInput(isVolume, compact) {
                detectVerticalDragGestures(
                    onDragStart = { offset ->
                        latestOnDragActiveChange.value(true)
                        val padV = containerPadV.toPx() + iconSize.toPx()
                        val usable = (size.height - padV * 2f).coerceAtLeast(1f)
                        val frac = (1f - ((offset.y - padV) / usable)).coerceIn(0f, 1f)
                        latestOnValueChange.value(frac)
                    },
                    onDragEnd = { latestOnDragActiveChange.value(false) },
                    onDragCancel = { latestOnDragActiveChange.value(false) },
                    onVerticalDrag = { change, _ ->
                        change.consume()
                        val padV = containerPadV.toPx() + iconSize.toPx()
                        val usable = (size.height - padV * 2f).coerceAtLeast(1f)
                        val frac = (1f - ((change.position.y - padV) / usable)).coerceIn(0f, 1f)
                        latestOnValueChange.value(frac)
                    }
                )
            }
            .pointerInput(isVolume, compact) {
                detectTapGestures { offset ->
                    val padV = containerPadV.toPx() + iconSize.toPx()
                    val usable = (size.height - padV * 2f).coerceAtLeast(1f)
                    val frac = (1f - ((offset.y - padV) / usable)).coerceIn(0f, 1f)
                    latestOnValueChange.value(frac)
                }
            }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = containerPadH, vertical = containerPadV),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 7.dp)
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
                fontSize = if (compact) 7.sp else 9.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

/**
 * Shared Pause/Play & Skip button suite supporting 8 distinct designs,
 * rendered identically in both PlayerScreen and Settings Live Player Preview.
 */
@Composable
fun PlayerCenterTransportButtons(
    isPlaying: Boolean,
    showSeekButtons: Boolean,
    centerButtonStyle: String,
    buttonShape: String,
    design: PlayerActionRegistry.PlayerDesignSpec,
    scale: Float,
    seekStepSeconds: Int,
    onRewind: () -> Unit,
    onTogglePlay: () -> Unit,
    onForward: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val unit = if (compact) 0.48f else 1.0f
    val m = scale.coerceIn(0.80f, 1.25f) * unit
    val btnShape: Shape = when (centerButtonStyle) {
        "Soft Square" -> RoundedCornerShape((18f * m).dp)
        "Glass Ring", "Halo Glow" -> CircleShape
        "Capsule Split" -> CircleShape
        else -> PlayerActionRegistry.resolveShape(buttonShape, (16f * m).dp)
    }
    val playSize = (if (design.id == "Netflix") 74f else 72f) * m
    val skipSize = 52f * m
    val playIconSize = (if (design.id == "Netflix") 46f else 38f) * m
    val skipIconSize = 25f * m
    val gap = (if (design.id == "Netflix") 30f else 18f) * m
    val isMinimal = centerButtonStyle == "Minimal Icon" || buttonShape == "Minimal" || design.isFlatControls

    val renderPlayBg: Color
    val renderPlayBorder: BorderStroke?
    val renderSkipBg: Color
    val renderSkipBorder: BorderStroke?
    when (centerButtonStyle) {
        "Glass Ring" -> {
            renderPlayBg = Color.White.copy(alpha = 0.14f)
            renderPlayBorder = BorderStroke((2.0f * unit).coerceAtLeast(1f).dp, Color.White.copy(alpha = 0.85f))
            renderSkipBg = Color.White.copy(alpha = 0.10f)
            renderSkipBorder = BorderStroke((1.1f * unit).coerceAtLeast(0.7f).dp, Color.White.copy(alpha = 0.45f))
        }
        "Minimal Icon" -> {
            renderPlayBg = Color.Transparent
            renderPlayBorder = null
            renderSkipBg = Color.Transparent
            renderSkipBorder = null
        }
        "Halo Glow" -> {
            renderPlayBg = design.displayAccent.copy(alpha = 0.28f)
            renderPlayBorder = BorderStroke((1.6f * unit).coerceAtLeast(0.9f).dp, design.displayAccent.copy(alpha = 0.90f))
            renderSkipBg = Color.Black.copy(alpha = 0.42f)
            renderSkipBorder = BorderStroke((0.9f * unit).coerceAtLeast(0.6f).dp, design.displayAccent.copy(alpha = 0.45f))
        }
        "Soft Square" -> {
            renderPlayBg = Color(0xCC16181D)
            renderPlayBorder = BorderStroke((1.1f * unit).coerceAtLeast(0.7f).dp, Color.White.copy(alpha = 0.34f))
            renderSkipBg = Color(0xAA16181D)
            renderSkipBorder = BorderStroke((0.9f * unit).coerceAtLeast(0.6f).dp, Color.White.copy(alpha = 0.22f))
        }
        "Outlined Pro" -> {
            renderPlayBg = Color.Black.copy(alpha = 0.26f)
            renderPlayBorder = BorderStroke((1.8f * unit).coerceAtLeast(1f).dp, Color.White.copy(alpha = 0.92f))
            renderSkipBg = Color.Black.copy(alpha = 0.18f)
            renderSkipBorder = BorderStroke((1.2f * unit).coerceAtLeast(0.8f).dp, Color.White.copy(alpha = 0.58f))
        }
        "Cinema Filled" -> {
            renderPlayBg = Color.White
            renderPlayBorder = null
            renderSkipBg = Color.White.copy(alpha = 0.20f)
            renderSkipBorder = BorderStroke((0.9f * unit).coerceAtLeast(0.6f).dp, Color.White.copy(alpha = 0.34f))
        }
        else -> { // Classic Solid, Capsule Split
            renderPlayBg = design.playBtnBg
            renderPlayBorder = if (isMinimal) null else BorderStroke((1.05f * unit).coerceAtLeast(0.6f).dp, design.displayAccent.copy(alpha = 0.55f))
            renderSkipBg = design.centerBtnBg
            renderSkipBorder = if (isMinimal) null else BorderStroke((0.9f * unit).coerceAtLeast(0.6f).dp, Color.White.copy(alpha = 0.28f))
        }
    }
    val playIconTint = if (centerButtonStyle == "Cinema Filled") Color(0xFF0A0C10) else Color.White

    if (centerButtonStyle == "Capsule Split") {
        Surface(
            shape = CircleShape,
            color = design.panelBg.takeIf { it != Color.Transparent } ?: Color(0xAA16181D),
            border = BorderStroke((1.0f * unit).coerceAtLeast(0.7f).dp, Color.White.copy(alpha = 0.28f)),
            modifier = modifier
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy((10f * m).dp),
                modifier = Modifier.padding(horizontal = (16f * m).dp, vertical = (9f * m).dp)
            ) {
                if (showSeekButtons && design.id != "Minimal Clean") {
                    Box(
                        modifier = Modifier
                            .size((42f * m).dp)
                            .clip(CircleShape)
                            .liquidClickable(pressedScale = 0.88f, haptic = !compact, onClick = onRewind),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Replay10, "-${seekStepSeconds}s", tint = Color.White, modifier = Modifier.size(skipIconSize.dp))
                    }
                    Box(
                        modifier = Modifier
                            .width((1f * unit).coerceAtLeast(0.6f).dp)
                            .height((22f * m).dp)
                            .background(Color.White.copy(alpha = 0.22f))
                    )
                }
                Box(
                    modifier = Modifier
                        .size((54f * m).dp)
                        .clip(CircleShape)
                        .background(design.displayAccent.copy(alpha = 0.88f))
                        .liquidClickable(pressedScale = 0.90f, haptic = !compact, onClick = onTogglePlay),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        "Play/Pause",
                        tint = Color.White,
                        modifier = Modifier.size((32f * m).dp)
                    )
                }
                if (showSeekButtons && design.id != "Minimal Clean") {
                    Box(
                        modifier = Modifier
                            .width((1f * unit).coerceAtLeast(0.6f).dp)
                            .height((22f * m).dp)
                            .background(Color.White.copy(alpha = 0.22f))
                    )
                    Box(
                        modifier = Modifier
                            .size((42f * m).dp)
                            .clip(CircleShape)
                            .liquidClickable(pressedScale = 0.88f, haptic = !compact, onClick = onForward),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Forward10, "+${seekStepSeconds}s", tint = Color.White, modifier = Modifier.size(skipIconSize.dp))
                    }
                }
            }
        }
    } else {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(gap.dp)
        ) {
            if (showSeekButtons && design.id != "Minimal Clean") {
                Surface(
                    shape = btnShape,
                    color = renderSkipBg,
                    border = renderSkipBorder,
                    modifier = Modifier
                        .size(skipSize.dp)
                        .let { mod -> if (!isMinimal && centerButtonStyle != "Minimal Icon") mod.adaptiveShadow(elevation = (8f * unit).dp, shape = btnShape, ambientAlpha = 0.55f) else mod }
                        .liquidClickable(pressedScale = 0.90f, haptic = !compact, onClick = onRewind)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Replay10, "-${seekStepSeconds}s", tint = Color.White, modifier = Modifier.size(skipIconSize.dp))
                    }
                }
            }
            Box(contentAlignment = Alignment.Center) {
                if (centerButtonStyle == "Halo Glow") {
                    Box(
                        modifier = Modifier
                            .size((playSize * 1.24f).dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(design.displayAccent.copy(alpha = 0.42f), Color.Transparent)
                                )
                            )
                    )
                }
                Surface(
                    shape = btnShape,
                    color = renderPlayBg,
                    border = renderPlayBorder,
                    modifier = Modifier
                        .size(playSize.dp)
                        .let { mod -> if (!isMinimal && centerButtonStyle != "Minimal Icon") mod.adaptiveShadow(elevation = (12f * unit).dp, shape = btnShape, ambientAlpha = 0.65f) else mod }
                        .let { mod -> if (!isMinimal && design.useGlassSheen && centerButtonStyle != "Cinema Filled") mod.adaptiveGlassSheen(cornerRadius = (playSize / 2f).dp, topAlpha = 0.24f, isLight = false) else mod }
                        .liquidClickable(pressedScale = 0.91f, haptic = !compact, onClick = onTogglePlay)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            "Play/Pause",
                            tint = playIconTint,
                            modifier = Modifier.size(playIconSize.dp)
                        )
                    }
                }
            }
            if (showSeekButtons && design.id != "Minimal Clean") {
                Surface(
                    shape = btnShape,
                    color = renderSkipBg,
                    border = renderSkipBorder,
                    modifier = Modifier
                        .size(skipSize.dp)
                        .let { mod -> if (!isMinimal && centerButtonStyle != "Minimal Icon") mod.adaptiveShadow(elevation = (8f * unit).dp, shape = btnShape, ambientAlpha = 0.55f) else mod }
                        .liquidClickable(pressedScale = 0.90f, haptic = !compact, onClick = onForward)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Forward10, "+${seekStepSeconds}s", tint = Color.White, modifier = Modifier.size(skipIconSize.dp))
                    }
                }
            }
        }
    }
}

/**
 * Shared visual renderer for all player seek bar styles including latest ColorOS-like
 * ColorOS Fluid & ColorOS Pill styles, Segmented, Frosted Glass, and Neon Pulse.
 */
@Composable
fun PlayerSeekTrackVisual(
    activeFraction: Float,
    bufferedFraction: Float,
    design: PlayerActionRegistry.PlayerDesignSpec,
    isDragging: Boolean,
    showThumb: Boolean,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val active = activeFraction.coerceIn(0f, 1f)
    val buffered = bufferedFraction.coerceIn(0f, 1f)
    val scale = if (compact) 0.62f else 1.0f
    val style = design.seekStyleName
    val baseH = (design.trackHeightDp * scale).coerceAtLeast(2f)
    val trackHeight = (if (isDragging) baseH + 2.2f * scale else baseH).dp
    val thumbSize = (if (isDragging) design.thumbSizeDp * scale + 3.5f * scale else design.thumbSizeDp * scale).dp
    val fillBrush = if (design.seekFillColors.size >= 2) {
        ScoldColors.buildGradientBrush(design.seekFillColors, "Horizontal")
    } else {
        Brush.horizontalGradient(listOf(design.seekFillColors.first(), design.seekFillColors.first()))
    }

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.CenterStart
    ) {
        when (style) {
            "ColorOS Pill" -> {
                // Latest ColorOS-style thick frameless pill progress bar that expands gracefully on drag
                val pillH = ((if (isDragging) 12f else 8.5f) * scale).dp
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(pillH)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f))
                        .border((0.6f * scale).dp, Color.White.copy(alpha = 0.16f), CircleShape)
                ) {
                    if (buffered > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(buffered)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.28f))
                        )
                    }
                    if (active > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(active.coerceAtLeast(0.03f))
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color.White.copy(alpha = 0.92f), Color.White)
                                    )
                                ),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            // Subtle vertical notch inside head of pill (ColorOS signature touch)
                            if (isDragging || !compact) {
                                Box(
                                    modifier = Modifier
                                        .padding(end = (3f * scale).dp)
                                        .width((2.5f * scale).dp)
                                        .height((pillH.value * 0.48f).dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.28f))
                                )
                            }
                        }
                    }
                }
            }
            "ColorOS Fluid" -> {
                // ColorOS 15/16 fluid glowing bar with luminous rounded pill-capsule thumb
                val fluidH = ((if (isDragging) 8.5f else 6.0f) * scale).dp
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(fluidH)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.20f))
                )
                if (buffered > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(buffered)
                            .height(fluidH)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.34f))
                    )
                }
                if (active > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(active)
                            .height(fluidH)
                            .clip(CircleShape)
                            .background(fillBrush)
                    )
                }
                if (showThumb) {
                    val capW = ((if (isDragging) 14f else 10f) * scale).dp
                    val capH = ((if (isDragging) 18f else 14f) * scale).dp
                    val usableW = (maxWidth - capW).coerceAtLeast(0.dp)
                    Box(
                        modifier = Modifier
                            .offset(x = usableW * active)
                            .width(capW)
                            .height(capH)
                            .adaptiveShadow(elevation = (8f * scale).dp, shape = CircleShape, ambientAlpha = 0.6f)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border((0.8f * scale).dp, Color(0xFF38BDF8).copy(alpha = 0.6f), CircleShape)
                    )
                }
            }
            "Segmented" -> {
                val segCount = if (compact) 14 else 22
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy((2.2f * scale).dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(segCount) { i ->
                        val frac = (i + 1) / segCount.toFloat()
                        val segColor = when {
                            frac <= active -> design.seekFillColors.first()
                            frac <= buffered -> Color.White.copy(alpha = 0.44f)
                            else -> Color.White.copy(alpha = 0.22f)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(trackHeight)
                                .clip(CircleShape)
                                .background(segColor)
                        )
                    }
                }
                if (showThumb && thumbSize > 0.dp) {
                    val usableW = (maxWidth - thumbSize).coerceAtLeast(0.dp)
                    Box(
                        modifier = Modifier
                            .offset(x = usableW * active)
                            .size(thumbSize)
                            .clip(CircleShape)
                            .background(design.seekThumbColor)
                    )
                }
            }
            "Frosted Glass" -> {
                val frostH = ((if (isDragging) 9.5f else 7.2f) * scale).dp
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(frostH)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .border((0.7f * scale).dp, Color.White.copy(alpha = 0.28f), CircleShape)
                )
                if (buffered > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(buffered)
                            .height(frostH)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.26f))
                    )
                }
                if (active > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(active)
                            .height(frostH)
                            .clip(CircleShape)
                            .background(fillBrush)
                    )
                }
                if (showThumb && thumbSize > 0.dp) {
                    val usableW = (maxWidth - thumbSize).coerceAtLeast(0.dp)
                    Box(
                        modifier = Modifier
                            .offset(x = usableW * active)
                            .size(thumbSize)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border((0.8f * scale).dp, Color.White.copy(alpha = 0.7f), CircleShape)
                    )
                }
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(trackHeight)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f))
                )
                if (buffered > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(buffered)
                            .height(trackHeight)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.44f))
                    )
                }
                if (active > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(active)
                            .height(trackHeight)
                            .clip(CircleShape)
                            .background(fillBrush)
                    )
                }
                if (showThumb && thumbSize > 0.dp) {
                    val usableW = (maxWidth - thumbSize).coerceAtLeast(0.dp)
                    Box(
                        modifier = Modifier
                            .offset(x = usableW * active)
                            .size(thumbSize)
                            .adaptiveShadow(elevation = (5f * scale).dp, shape = CircleShape, ambientAlpha = 0.55f)
                            .clip(CircleShape)
                            .background(design.seekThumbColor)
                            .then(
                                if (style == "Neon Pulse" || style == "Accent Glow") {
                                    Modifier.border((1.1f * scale).dp, Color.White.copy(alpha = 0.85f), CircleShape)
                                } else Modifier
                            )
                    )
                }
            }
        }
    }
}

/**
 * Real-time interactive 16:9 miniature Video Player preview inside Settings.
 * Renders genuinely DISTINCT structural layouts for all 8 layout designs!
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
        opacity = settings.playerControlsOpacity,
        seekBarHeightOverride = settings.playerSeekBarHeight,
        controlBarStyle = settings.playerControlBarStyle,
        scrimStrength = settings.playerScrimStrength
    )
    val btnShape = PlayerActionRegistry.resolveShape(settings.playerButtonShape, 10.dp)
    val isMinimalBtn = settings.playerButtonShape == "Minimal" || design.isFlatControls
    val glassBg = design.panelBg
    val glassBorder = if (isMinimalBtn) null else design.panelBorder
    val barPadding = 9.dp
    val iScale = settings.playerIconSizeScale.coerceIn(0.8f, 1.3f)
    val iconSize = (12.5f * iScale).dp
    val centerScale = settings.playerCenterButtonScale.coerceIn(0.80f, 1.25f)
    val hasAccentBar = design.seekFillColors.first() != Color.White
    val showLabels = settings.playerUseIconLabels || design.useIconLabelsByDefault
    val timeLeftText = "14:22"
    val timeRightText = if (settings.playerShowTimeRemaining) "-26:02" else "40:24"

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .adaptiveShadow(elevation = 12.dp, shape = RoundedCornerShape(18.dp), ambientAlpha = 0.62f)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        design.displayAccent.copy(alpha = 0.22f),
                        Color(0xFF141112),
                        ScoldColors.GlassAmberRim.copy(alpha = 0.16f)
                    )
                )
            )
            .border(0.9.dp, ScoldColors.Border, RoundedCornerShape(18.dp))
    ) {
        // Scrim & simulated brightness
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
                .background(Color.Black.copy(alpha = ((1f - previewBrightness) * 0.40f).coerceIn(0f, 0.40f)))
        )

        // ===== TOP BAR (Varies structurally per Layout Design!) =====
        when (design.id) {
            "Netflix" -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = barPadding, vertical = 7.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = Color.White, modifier = Modifier.size(14.dp).align(Alignment.CenterStart))
                    if (settings.playerShowTitleLogo) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.align(Alignment.Center)) {
                            Text("INTERSTELLAR", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                            Text("S1:E1 · \"The Drift\"", color = Color.White.copy(alpha = 0.72f), fontSize = 6.sp)
                        }
                    }
                    Row(modifier = Modifier.align(Alignment.CenterEnd), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        settings.playerTopIcons.take(3).forEach { id ->
                            PlayerActionRegistry.get(id)?.let { Icon(it.icon, null, tint = Color.White, modifier = Modifier.size(iconSize - 1.dp)) }
                        }
                    }
                }
            }
            "YouTube" -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = barPadding, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(Icons.Rounded.KeyboardArrowDown, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        if (settings.playerShowTitleLogo) {
                            Text("Interstellar · 4K HDR", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                        settings.playerTopIcons.take(4).forEach { id ->
                            PlayerActionRegistry.get(id)?.let { Icon(it.icon, null, tint = Color.White, modifier = Modifier.size(iconSize - 1.dp)) }
                        }
                    }
                }
            }
            "Apple TV" -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = barPadding, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = CircleShape, color = glassBg, border = glassBorder) {
                            Box(modifier = Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = Color.White, modifier = Modifier.size(12.dp))
                            }
                        }
                        if (settings.playerShowTitleLogo) {
                            Surface(shape = CircleShape, color = glassBg, border = glassBorder) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("Interstellar", color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                                    if (settings.playerShowQualityBadge) {
                                        Text("4K DV", color = Color.White.copy(0.75f), fontSize = 5.5.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }
                    }
                    if (settings.playerTopIcons.isNotEmpty()) {
                        Surface(shape = CircleShape, color = glassBg, border = glassBorder) {
                            Row(modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                settings.playerTopIcons.take(4).forEach { id ->
                                    PlayerActionRegistry.get(id)?.let { Icon(it.icon, null, tint = Color.White, modifier = Modifier.size(iconSize - 1.dp)) }
                                }
                            }
                        }
                    }
                }
            }
            "Stremio" -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = barPadding, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = Color.White, modifier = Modifier.size(14.dp))
                        if (settings.playerShowTitleLogo) {
                            Column {
                                Text("Interstellar", color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                                Text("Season 1 · Episode 1", color = Color(0xFFA78BFA), fontSize = 6.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (settings.playerShowQualityBadge) {
                            Text(
                                "4K",
                                color = Color.White,
                                fontSize = 5.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF7B5BF5).copy(alpha = 0.55f))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                        settings.playerTopIcons.take(3).forEach { id ->
                            PlayerActionRegistry.get(id)?.let { Icon(it.icon, null, tint = Color.White, modifier = Modifier.size(iconSize - 1.dp)) }
                        }
                    }
                }
            }
            "Minimal Clean" -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = barPadding, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = Color.White.copy(0.85f), modifier = Modifier.size(13.dp))
                        if (settings.playerShowTitleLogo) {
                            Text("INTERSTELLAR", color = Color.White.copy(0.82f), fontSize = 8.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.2.sp)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        settings.playerTopIcons.take(2).forEach { id ->
                            PlayerActionRegistry.get(id)?.let { Icon(it.icon, null, tint = Color.White.copy(0.80f), modifier = Modifier.size(iconSize - 2.dp)) }
                        }
                    }
                }
            }
            else -> { // Cinema Glass, Prime Video, Nuvio
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = barPadding, vertical = barPadding),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(shape = btnShape, color = glassBg, border = glassBorder) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = Color.White, modifier = Modifier.size(12.dp))
                            if (settings.playerShowTitleLogo) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("INTERSTELLAR", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black)
                                        if (design.showXRayTag) {
                                            Text(
                                                "X-Ray",
                                                color = Color(0xFF4CD3FF),
                                                fontSize = 5.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier
                                                    .border(0.5.dp, Color(0xFF00A8E1).copy(0.65f), RoundedCornerShape(3.dp))
                                                    .padding(horizontal = 2.5.dp, vertical = 0.5.dp)
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("S1 E1", color = Color.White.copy(0.75f), fontSize = 6.sp)
                                        if (settings.playerShowRatingBadge) {
                                            Text("U/A 13+", color = Color.White.copy(0.88f), fontSize = 5.sp, modifier = Modifier.border(0.5.dp, Color.White.copy(0.4f), RoundedCornerShape(3.dp)).padding(horizontal = 2.dp))
                                        }
                                        if (settings.playerShowQualityBadge) {
                                            Text("4K", color = design.displayAccent, fontSize = 5.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (settings.playerTopIcons.isNotEmpty()) {
                        Surface(shape = btnShape, color = glassBg, border = glassBorder) {
                            Row(modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                settings.playerTopIcons.take(5).forEach { id ->
                                    PlayerActionRegistry.get(id)?.let { Icon(it.icon, null, tint = Color.White, modifier = Modifier.size(iconSize)) }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Layout tag pill
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = if (design.centerTitleTop) 30.dp else 7.dp)
                .clip(CircleShape)
                .background(design.displayAccent.copy(alpha = 0.24f))
                .border(0.5.dp, design.displayAccent.copy(alpha = 0.55f), CircleShape)
                .padding(horizontal = 6.dp, vertical = 1.dp)
        ) {
            Text(design.id.uppercase(), color = Color.White, fontSize = 5.5.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.6.sp)
        }

        // ===== SIDE SLIDERS (cleanly bounded between top and bottom bars) =====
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
                    .padding(start = 7.dp, top = 26.dp, bottom = 30.dp)
            )
        }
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
                    .padding(end = 7.dp, top = 26.dp, bottom = 30.dp)
            )
        }

        // ===== CENTER CONTROLS (exact shared component — Stremio moves Play/Pause into bottom bar!) =====
        if (design.id != "Stremio") {
            PlayerCenterTransportButtons(
                isPlaying = previewPlaying,
                showSeekButtons = settings.playerShowCenterSeekButtons,
                centerButtonStyle = settings.playerCenterButtonStyle,
                buttonShape = settings.playerButtonShape,
                design = design,
                scale = centerScale,
                seekStepSeconds = settings.seekStepSeconds,
                onRewind = {},
                onTogglePlay = { previewPlaying = !previewPlaying },
                onForward = {},
                compact = true,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // ===== BOTTOM CONTROLS (Truly Distinct Layouts Per Design!) =====
        @Composable
        fun MiniSeekTrack(modifier: Modifier = Modifier) {
            PlayerSeekTrackVisual(
                activeFraction = 0.38f,
                bufferedFraction = 0.62f,
                design = design,
                isDragging = false,
                showThumb = true,
                compact = true,
                modifier = modifier.height(12.dp)
            )
        }

        @Composable
        fun MiniIconItem(id: String, withLabel: Boolean) {
            PlayerActionRegistry.get(id)?.let { spec ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Icon(
                        spec.icon,
                        contentDescription = spec.label,
                        tint = if (id == "subtitles") design.displayAccent else Color.White,
                        modifier = Modifier.size(iconSize - 1.dp)
                    )
                    if (withLabel) {
                        Text(spec.label.take(7), color = Color.White.copy(0.84f), fontSize = 5.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                    }
                }
            }
        }

        when (design.id) {
            "Stremio" -> {
                // Signature Stremio unified bottom control dock (Play/Skip/Time left, icons right)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = glassBg,
                    border = glassBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 8.dp, vertical = 7.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        MiniSeekTrack(modifier = Modifier.fillMaxWidth())
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF7B5BF5))
                                        .liquidClickable(pressedScale = 0.9f) { previewPlaying = !previewPlaying },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(if (previewPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(12.dp))
                                }
                                Icon(Icons.Rounded.Replay10, null, tint = Color.White.copy(0.85f), modifier = Modifier.size(12.dp))
                                Icon(Icons.Rounded.Forward10, null, tint = Color.White.copy(0.85f), modifier = Modifier.size(12.dp))
                                if (settings.playerShowTimestamp) {
                                    Text("$timeLeftText / $timeRightText", color = Color.White.copy(0.85f), fontSize = 6.5.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                settings.playerBottomIcons.take(5).forEach { MiniIconItem(it, showLabels) }
                            }
                        }
                    }
                }
            }
            "YouTube" -> {
                // Signature YouTube: Timestamp ABOVE full-width red seekbar, action icons BELOW
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    if (settings.playerShowTimestamp) {
                        Text("$timeLeftText / $timeRightText", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.SemiBold)
                    }
                    MiniSeekTrack(modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            settings.playerBottomIcons.take(4).forEach { MiniIconItem(it, false) }
                        }
                        if (settings.playerShowSourceBadge) {
                            Text("Server 1 · 4K", color = Color.White.copy(0.80f), fontSize = 6.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            "Netflix" -> {
                // Signature Netflix: Red seekbar inline with time remaining, centered icon-over-label bottom bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MiniSeekTrack(modifier = Modifier.weight(1f))
                        if (settings.playerShowTimestamp) {
                            Text(timeRightText, color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        settings.playerBottomIcons.take(5).forEach { MiniIconItem(it, showLabels) }
                    }
                }
            }
            "Apple TV" -> {
                // Signature Apple TV: Glossy floating pill deck [time  seek  -rem] + detached icon pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = CircleShape, color = glassBg, border = glassBorder, modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (settings.playerShowTimestamp) {
                                Text(timeLeftText, color = Color.White, fontSize = 6.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                            MiniSeekTrack(modifier = Modifier.weight(1f))
                            if (settings.playerShowTimestamp) {
                                Text(timeRightText, color = Color.White.copy(0.75f), fontSize = 6.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    if (settings.playerBottomIcons.isNotEmpty()) {
                        Surface(shape = CircleShape, color = glassBg, border = glassBorder) {
                            Row(modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                settings.playerBottomIcons.take(4).forEach { MiniIconItem(it, false) }
                            }
                        }
                    }
                }
            }
            "Nuvio" -> {
                // Signature Nuvio: Centered glowing pill seek deck ABOVE centered icon row
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(shape = CircleShape, color = glassBg, border = glassBorder, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (settings.playerShowTimestamp) {
                                Text(timeLeftText, color = Color.White, fontSize = 6.5.sp, fontWeight = FontWeight.Bold)
                            }
                            MiniSeekTrack(modifier = Modifier.weight(1f))
                            if (settings.playerShowTimestamp) {
                                Text(timeRightText, color = design.displayAccent, fontSize = 6.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        settings.playerBottomIcons.take(6).forEach { MiniIconItem(it, showLabels) }
                    }
                }
            }
            "Prime Video" -> {
                // Signature Prime Video: Blue seekbar flanked by timestamps + right-aligned icon row
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 9.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (settings.playerShowTimestamp) Text(timeLeftText, color = Color.White, fontSize = 6.5.sp, fontWeight = FontWeight.SemiBold)
                        MiniSeekTrack(modifier = Modifier.weight(1f))
                        if (settings.playerShowTimestamp) Text(timeRightText, color = Color.White.copy(0.8f), fontSize = 6.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        if (settings.playerShowSourceBadge) {
                            Text("HD · Prime Stream", color = Color(0xFF4CD3FF), fontSize = 6.sp, fontWeight = FontWeight.Bold)
                        } else Spacer(Modifier.width(1.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            settings.playerBottomIcons.take(5).forEach { MiniIconItem(it, showLabels) }
                        }
                    }
                }
            }
            "Minimal Clean" -> {
                // Ultra-sparse hairline seekbar flush at bottom with ghost labels
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        if (settings.playerShowTimestamp) {
                            Text("$timeLeftText / $timeRightText", color = Color.White.copy(0.75f), fontSize = 6.5.sp)
                        } else Spacer(Modifier.width(1.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            settings.playerBottomIcons.take(4).forEach { MiniIconItem(it, false) }
                        }
                    }
                    MiniSeekTrack(modifier = Modifier.fillMaxWidth())
                }
            }
            else -> { // Cinema Glass
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = barPadding, vertical = barPadding),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    MiniSeekTrack(modifier = Modifier.fillMaxWidth())
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (settings.playerShowTimestamp) {
                            Surface(shape = btnShape, color = glassBg, border = glassBorder) {
                                Text(
                                    text = "$timeLeftText / $timeRightText",
                                    color = Color.White,
                                    fontSize = 7.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        } else Spacer(Modifier.width(1.dp))
                        if (settings.playerBottomIcons.isNotEmpty() || settings.playerShowSourceBadge) {
                            Surface(shape = btnShape, color = glassBg, border = glassBorder) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    settings.playerBottomIcons.take(5).forEach { MiniIconItem(it, showLabels) }
                                    if (settings.playerShowSourceBadge) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(Color(0xFF22C55E)))
                                            Text("Server 1", color = Color.White, fontSize = 6.sp, fontWeight = FontWeight.SemiBold)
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

/**
 * Live animated miniature preview of the selected Direct Play Loading Design inside Settings.
 */
@Composable
fun LoadingDesignPreviewCard(
    designName: String,
    modifier: Modifier = Modifier
) {
    val accent = ScoldColors.Crimson
    val accentBright = ScoldColors.CrimsonBright
    val inf = rememberInfiniteTransition(label = "loading_prev")
    val spin by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "ld_spin"
    )
    val pulse by inf.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ld_pulse"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(112.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF1F1612), Color(0xFF0E0C0D), accent.copy(alpha = 0.24f))
                )
            )
            .border(0.85.dp, ScoldColors.Border, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        when (designName) {
            "Centered Cinema" -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = accentBright, strokeWidth = 2.dp, modifier = Modifier.size(40.dp))
                            Text("S", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black)
                        }
                        Text("INTERSTELLAR", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                        Text("Connecting to 4K source…", color = Color.White.copy(0.65f), fontSize = 8.sp)
                    }
                }
            }
            "Minimal Pulse" -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "INTERSTELLAR",
                            color = Color.White.copy(alpha = pulse),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.55f)
                                .height(2.5.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(0.14f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.45f)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(accentBright.copy(alpha = pulse))
                            )
                        }
                    }
                }
            }
            "Orbital Ring" -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(64.dp)) {
                        rotate(spin) {
                            drawArc(
                                brush = Brush.sweepGradient(listOf(Color.Transparent, accentBright, Color.White)),
                                startAngle = 0f,
                                sweepAngle = 220f,
                                useCenter = false,
                                style = Stroke(width = 5f, cap = StrokeCap.Round)
                            )
                        }
                        rotate(-spin * 0.7f) {
                            val inset = 14f
                            drawArc(
                                color = accent.copy(alpha = 0.7f),
                                startAngle = 40f,
                                sweepAngle = 150f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - inset * 2, size.height - inset * 2),
                                style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                            )
                        }
                    }
                    Text("4K", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                }
            }
            "Spotlight Split" -> {
                Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("NOW LOADING", color = accentBright, fontSize = 7.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                        Text("INTERSTELLAR", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black)
                        Text("HubCloud · 4K HDR · 6.2 GB", color = Color.White.copy(0.68f), fontSize = 8.sp)
                    }
                    Surface(shape = RoundedCornerShape(12.dp), color = Color.White.copy(0.10f), border = BorderStroke(0.7.dp, accentBright.copy(0.5f))) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = accentBright, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.height(3.dp))
                            Text("3 Ready", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            "Wave Equalizer" -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.height(34.dp)) {
                        repeat(9) { i ->
                            val wave = ((sin((spin * Math.PI / 180.0) + i * 0.75) + 1.0) * 0.5).toFloat()
                            val h = (10f + wave * 22f).dp
                            Box(
                                modifier = Modifier
                                    .width(5.dp)
                                    .height(h)
                                    .clip(CircleShape)
                                    .background(Brush.verticalGradient(listOf(accentBright, accent.copy(0.45f))))
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Preparing stream…", color = Color.White.copy(0.82f), fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            "Neon Glass" -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.Black.copy(0.45f),
                        border = BorderStroke(1.2.dp, Brush.sweepGradient(listOf(accentBright, Color(0xFF4CD3FF), accent, accentBright)))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(color = Color(0xFF4CD3FF), strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                            Column {
                                Text("INTERSTELLAR", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                                Text("4K · Direct · Ready", color = Color(0xFF4CD3FF), fontSize = 7.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            else -> { // Horizontal Dock (Reference Image 1 layout)
                Box(modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(Color(0x9915171C))
                                .border(0.6.dp, Color.White.copy(0.28f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("×", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0x9915171C))
                                .border(0.6.dp, Color.White.copy(0.26f), CircleShape)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("Resuming...", color = Color.White, fontSize = 6.5.sp, fontWeight = FontWeight.Medium)
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0x9915171C))
                                .border(0.6.dp, Color.White.copy(0.26f), CircleShape)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("● 4K UHD", color = Color.White, fontSize = 6.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(bottom = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            "INTERSTELLAR",
                            color = Color.White,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.2.sp
                        )
                        Box(
                            modifier = Modifier
                                .width(84.dp)
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(0.18f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(42.dp)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(Brush.horizontalGradient(listOf(accent.copy(0.6f), accentBright, Color.White)))
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .clip(CircleShape)
                            .background(Color(0xA6121418))
                            .border(0.6.dp, Color.White.copy(0.24f), CircleShape)
                            .padding(horizontal = 4.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("Source" to false, "Auto" to false, "Checking" to false, "Select" to true, "Cancel" to false).forEach { (label, hi) ->
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (hi) accent.copy(0.28f) else Color(0x9923262E))
                                    .border(0.5.dp, if (hi) accentBright.copy(0.8f) else Color.White.copy(0.22f), CircleShape)
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Text(label, color = Color.White, fontSize = 5.8.sp, fontWeight = if (hi) FontWeight.Bold else FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    }
}
