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
        "Minimal Clean",
        "Netflix Classic",
        "Apple TV",
        "Compact Pro"
    )

    val seekBarStyles = listOf(
        "Capsule White",
        "Accent Glow",
        "Thin Line",
        "Segmented"
    )

    val buttonShapes = listOf("Circle", "Rounded", "Minimal")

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
        "Side Wings" -> Triple(
            listOf("pip", "rotate", "lock"),
            listOf("subtitles", "audio", "quality", "speed"),
            listOf("episodes", "sources", "aspect", "next")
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
        val used = (settings.playerTopIcons + settings.playerCenterIcons + settings.playerBottomIcons).toSet()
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
    else Color(0xFF10131A).copy(alpha = (controlsOpacity * 0.88f).coerceIn(0.30f, 0.94f))

    val borderStroke = if (isMinimal) null else BorderStroke(0.85.dp, Color.White.copy(alpha = 0.24f))

    val activeTint by animateColorAsState(
        targetValue = if (accentGlow) ScoldColors.CrimsonBright else Color.White,
        animationSpec = tween(150),
        label = "slider_tint"
    )

    Surface(
        shape = containerShape,
        color = bgColor,
        border = borderStroke,
        modifier = modifier
            .let { mod ->
                if (!isMinimal) mod.adaptiveGlassSheen(cornerRadius = if (buttonShape == "Circle") 26.dp else 16.dp, topAlpha = 0.22f, isLight = false)
                else mod
            }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val frac = (1f - (offset.y / size.height.coerceAtLeast(1))).coerceIn(0f, 1f)
                    onValueChange(frac)
                }
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { offset ->
                        onDragActiveChange(true)
                        val frac = (1f - (offset.y / size.height.coerceAtLeast(1))).coerceIn(0f, 1f)
                        onValueChange(frac)
                    },
                    onDragEnd = { onDragActiveChange(false) },
                    onDragCancel = { onDragActiveChange(false) },
                    onVerticalDrag = { change, _ ->
                        change.consume()
                        val frac = (1f - (change.position.y / size.height.coerceAtLeast(1))).coerceIn(0f, 1f)
                        onValueChange(frac)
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
                modifier = Modifier.size(iconSize).liquidStretchable()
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

    val layout = settings.playerLayoutStyle
    val isMinimalLayout = layout == "Minimal Clean"
    val isNetflixLayout = layout == "Netflix Classic"
    val isAppleLayout = layout == "Apple TV"
    val isCompactLayout = layout == "Compact Pro"
    val btnShape = PlayerActionRegistry.resolveShape(settings.playerButtonShape, 10.dp)
    val isMinimalBtn = settings.playerButtonShape == "Minimal" || isMinimalLayout

    val glassBg = when {
        isMinimalLayout -> Color.Transparent
        isNetflixLayout -> Color(0xFF0A0C10).copy(alpha = (settings.playerControlsOpacity * 0.70f).coerceIn(0.25f, 0.85f))
        isAppleLayout -> Color(0xFF1A202D).copy(alpha = (settings.playerControlsOpacity * 0.80f).coerceIn(0.30f, 0.90f))
        else -> Color(0xFF11151E).copy(alpha = (settings.playerControlsOpacity * 0.90f).coerceIn(0.32f, 0.95f))
    }
    val glassBorder = when {
        isMinimalBtn || isNetflixLayout -> null
        isAppleLayout -> BorderStroke(0.8.dp, Color.White.copy(alpha = 0.28f))
        else -> BorderStroke(0.7.dp, Color.White.copy(alpha = 0.22f))
    }
    val barPadding = if (isCompactLayout) 6.dp else 10.dp
    val iconSize = if (isCompactLayout) 12.dp else 14.dp
    val centerScale = settings.playerCenterButtonScale.coerceIn(0.80f, 1.25f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF132238),
                        Color(0xFF0A0F1A),
                        ScoldColors.AccentEnd.copy(alpha = 0.28f)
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
                        0f to Color(0xAA000000),
                        0.45f to Color.Transparent,
                        1f to Color(0xCC000000)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = ((1f - previewBrightness) * 0.45f).coerceIn(0f, 0.45f)))
        )

        // TOP BAR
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
                            modifier = Modifier.size(12.dp).liquidStretchable()
                        )
                        Column {
                            Text(
                                "INTERSTELLAR",
                                color = Color.White,
                                fontSize = if (isCompactLayout) 8.sp else 9.5.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1
                            )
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
                    modifier = Modifier.size(14.dp).liquidStretchable()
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
                        horizontalArrangement = Arrangement.spacedBy(if (isCompactLayout) 5.dp else 7.dp)
                    ) {
                        settings.playerTopIcons.take(6).forEach { id ->
                            PlayerActionRegistry.get(id)?.let { spec ->
                                Icon(
                                    spec.icon,
                                    contentDescription = spec.label,
                                    tint = Color.White,
                                    modifier = Modifier.size(iconSize).liquidStretchable()
                                )
                            }
                        }
                    }
                }
            }
        }

        // LEFT BRIGHTNESS SLIDER
        if (settings.playerShowSideSliders && settings.playerBrightnessGesture) {
            PlayerVerticalSlider(
                value = previewBrightness,
                isVolume = false,
                controlsOpacity = settings.playerControlsOpacity,
                buttonShape = settings.playerButtonShape,
                accentGlow = settings.playerSeekBarStyle == "Accent Glow",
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
                accentGlow = settings.playerSeekBarStyle == "Accent Glow",
                onValueChange = { previewVolume = it },
                compact = true,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp)
            )
        }

        // CENTER CONTROLS + OPTIONAL CUSTOM CENTER ICONS
        Row(
            modifier = Modifier.align(Alignment.Center),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy((8 * centerScale).dp)
        ) {
            val leftCenter = settings.playerCenterIcons.take((settings.playerCenterIcons.size + 1) / 2)
            val rightCenter = settings.playerCenterIcons.drop((settings.playerCenterIcons.size + 1) / 2)
            leftCenter.take(3).forEach { id ->
                PlayerActionRegistry.get(id)?.let { spec ->
                    Surface(shape = btnShape, color = glassBg, border = glassBorder) {
                        Box(modifier = Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                            Icon(spec.icon, contentDescription = spec.label, tint = Color.White, modifier = Modifier.size(11.dp).liquidStretchable())
                        }
                    }
                }
            }
            Surface(
                shape = btnShape,
                color = if (isMinimalLayout) Color.Transparent else Color(0x8015171A),
                border = glassBorder
            ) {
                Box(modifier = Modifier.size((24 * centerScale).dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Replay10, contentDescription = null, tint = Color.White, modifier = Modifier.size((13 * centerScale).dp).liquidStretchable())
                }
            }
            Box(contentAlignment = Alignment.Center) {
                if (settings.playerShowBufferSpinner) {
                    CircularProgressIndicator(
                        color = if (settings.playerSeekBarStyle == "Accent Glow") ScoldColors.CrimsonBright else Color.White.copy(alpha = 0.75f),
                        strokeWidth = 1.6.dp,
                        modifier = Modifier.size((40 * centerScale).dp)
                    )
                }
                Surface(
                    shape = btnShape,
                    color = if (isMinimalLayout) Color.White.copy(alpha = 0.16f) else Color(0x9A17191D),
                    border = if (isMinimalBtn) null else BorderStroke(0.9.dp, Color.White.copy(alpha = 0.35f)),
                    modifier = Modifier.liquidClickable(pressedScale = 0.9f) { previewPlaying = !previewPlaying }
                ) {
                    Box(modifier = Modifier.size((34 * centerScale).dp), contentAlignment = Alignment.Center) {
                        Icon(
                            if (previewPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size((19 * centerScale).dp).liquidStretchable()
                        )
                    }
                }
            }
            Surface(
                shape = btnShape,
                color = if (isMinimalLayout) Color.Transparent else Color(0x8015171A),
                border = glassBorder
            ) {
                Box(modifier = Modifier.size((24 * centerScale).dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Forward10, contentDescription = null, tint = Color.White, modifier = Modifier.size((13 * centerScale).dp).liquidStretchable())
                }
            }
            rightCenter.take(3).forEach { id ->
                PlayerActionRegistry.get(id)?.let { spec ->
                    Surface(shape = btnShape, color = glassBg, border = glassBorder) {
                        Box(modifier = Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                            Icon(spec.icon, contentDescription = spec.label, tint = Color.White, modifier = Modifier.size(11.dp).liquidStretchable())
                        }
                    }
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
            // Seek bar preview
            val trackH = when (settings.playerSeekBarStyle) {
                "Thin Line" -> 2.dp
                "Segmented" -> 5.dp
                else -> 3.5.dp
            }
            val barBrush = if (settings.playerSeekBarStyle == "Accent Glow") {
                Brush.horizontalGradient(listOf(ScoldColors.Crimson, ScoldColors.AccentEnd))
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
                        .background(Color.White.copy(alpha = if (settings.playerSeekBarStyle == "Segmented") 0.55f else 0.38f))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.36f)
                        .height(trackH)
                        .clip(CircleShape)
                        .background(barBrush)
                )
                val thumbSize = if (settings.playerSeekBarStyle == "Thin Line") 6.dp else 9.dp
                Box(
                    modifier = Modifier
                        .offset(x = (maxWidth - thumbSize) * 0.36f)
                        .size(thumbSize)
                        .clip(CircleShape)
                        .background(if (settings.playerSeekBarStyle == "Accent Glow") ScoldColors.CrimsonBright else Color.White)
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
                            horizontalArrangement = Arrangement.spacedBy(if (isCompactLayout) 5.dp else 6.dp)
                        ) {
                            settings.playerBottomIcons.take(6).forEach { id ->
                                PlayerActionRegistry.get(id)?.let { spec ->
                                    Icon(
                                        spec.icon,
                                        contentDescription = spec.label,
                                        tint = Color.White,
                                        modifier = Modifier.size(iconSize - 1.dp).liquidStretchable()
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
