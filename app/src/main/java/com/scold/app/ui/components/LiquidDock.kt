package com.scold.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.ScoldSettings
import com.scold.app.ui.theme.ScoldColors
import kotlinx.coroutines.delay
import kotlin.math.abs

@Immutable
data class DockItemSpec(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
)

/**
 * Ultra-realistic iOS 27-inspired sliding Liquid Glass navigation dock.
 * Supports tap AND horizontal finger-slide with elastic mercury droplet stretch,
 * live refraction specular sheen, haptic ticks, 4 dock styles, 4 indicator styles,
 * 3 sizes, optional labels, custom opacity/radius/border, and Settings gear toggle.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LiquidGlassDock(
    items: List<DockItemSpec>,
    selectedIndex: Int,
    settings: ScoldSettings,
    onSelectIndex: (Int) -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPreview: Boolean = false
) {
    val isLight = ScoldColors.isLightMode
    val surfaceStyle = ScoldColors.surfaceStyle
    val gradOn = ScoldColors.gradientsEnabled
    val glowOn = ScoldColors.glowEnabled
    val sheenOn = ScoldColors.opticalSheenEnabled
    val glowAmt = ScoldColors.glowIntensity.coerceIn(0f, 2.0f)
    val isAmoled = ScoldColors.isAmoledMode
    val isLightTone = ScoldColors.glassColorTone == "Light Translucent"
    val reducedMotion = rememberReducedMotion()
    val haptics = LocalHapticFeedback.current

    val style = settings.dockStyle
    val isUnified = style == "Unified Bar" || style == "Full Width"
    val isFullWidth = style == "Full Width"
    val isMinimal = style == "Minimal"
    val showGear = settings.dockShowSettingsGear

    val baseHeight = when (settings.dockSize) {
        "Compact" -> if (settings.dockShowLabels) 56.dp else 50.dp
        "Large" -> if (settings.dockShowLabels) 72.dp else 66.dp
        else -> if (settings.dockShowLabels) 64.dp else 60.dp
    }
    val cornerRadius = if (isFullWidth) 0.dp else settings.dockCornerRadius.coerceIn(14, 36).dp
    val dockShape = if (isFullWidth) RoundedCornerShape(topStart = settings.dockCornerRadius.coerceIn(14, 28).dp, topEnd = settings.dockCornerRadius.coerceIn(14, 28).dp)
    else RoundedCornerShape(cornerRadius)
    val borderWidth = settings.dockBorderWidth.coerceIn(0.5f, 2.2f).dp
    val userAlpha = settings.dockOpacity.coerceIn(0.35f, 1.0f)

    // When Unified / Full Width and gear is shown, include Settings slot inside the main bar
    val internalGearSlot = isUnified && showGear
    val totalSlots = items.size + if (internalGearSlot) 1 else 0
    val safeSelected = selectedIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))

    // Track elastic droplet stretch while sliding or switching tabs
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(safeSelected.toFloat()) }
    var lastHapticSlot by remember { mutableIntStateOf(safeSelected) }
    var tapStretchPulse by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(safeSelected) {
        if (!isDragging && settings.dockLiquidStretch && !reducedMotion) {
            tapStretchPulse = 1f
            delay(170L)
            tapStretchPulse = 0f
        }
    }

    val targetPos = if (isDragging) dragFraction else safeSelected.toFloat()
    val animatedPos by animateFloatAsState(
        targetValue = targetPos,
        animationSpec = if (isDragging || reducedMotion) {
            spring(dampingRatio = 0.95f, stiffness = 1200f)
        } else {
            LiquidMotion.SpringDockStretch
        },
        label = "ios27_dock_pos"
    )

    val stretchAmount = if (settings.dockLiquidStretch && !reducedMotion) {
        val travel = abs(animatedPos - targetPos).coerceIn(0f, 1.2f)
        maxOf(travel * 0.55f, tapStretchPulse * 0.36f, if (isDragging) 0.22f else 0f)
    } else 0f

    val lensScaleX by animateFloatAsState(
        targetValue = 1f + stretchAmount * 0.58f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 420f),
        label = "lens_sx"
    )
    val lensScaleY by animateFloatAsState(
        targetValue = 1f - stretchAmount * 0.16f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
        label = "lens_sy"
    )

    val pearl = ScoldColors.GlassPearlHighlight
    val amber = ScoldColors.GlassAmberRim
    val warmTint = ScoldColors.GlassWarmTint

    val dockFill = when (surfaceStyle) {
        "Solid" -> {
            val c = ScoldColors.SurfaceElevated.copy(alpha = if (isMinimal) 0.65f else userAlpha.coerceAtLeast(0.85f))
            Brush.verticalGradient(listOf(c, c))
        }
        "Frosted Glass" -> {
            val top = ScoldColors.SurfaceElevated.copy(alpha = (userAlpha * 1.02f).coerceIn(0.4f, 0.96f))
            val bot = if (gradOn) ScoldColors.Surface.copy(alpha = (userAlpha * 0.94f).coerceIn(0.35f, 0.94f)) else top
            Brush.verticalGradient(listOf(top, bot))
        }
        else -> {
            val baseA = if (isMinimal) userAlpha * 0.64f else userAlpha
            if (isLight) {
                val top = ScoldColors.GlassFillElevated.copy(alpha = (baseA * 0.98f).coerceIn(0.32f, 0.92f))
                val mid = if (gradOn) ScoldColors.Surface.copy(alpha = (baseA * 0.86f).coerceIn(0.28f, 0.86f)) else top
                val bot = if (gradOn) amber.copy(alpha = (baseA * 0.14f).coerceIn(0.05f, 0.18f)) else top
                Brush.verticalGradient(listOf(top, mid, bot))
            } else if (isLightTone) {
                val top = Color.White.copy(alpha = (baseA * 0.42f).coerceIn(0.20f, 0.56f))
                val bot = Color(0xFFE8EEF7).copy(alpha = (baseA * 0.28f).coerceIn(0.14f, 0.40f))
                Brush.verticalGradient(listOf(top, bot))
            } else if (isAmoled) {
                Brush.verticalGradient(listOf(Color(0xEB050507), Color(0xF5000000)))
            } else {
                val top = ScoldColors.GlassFillElevated.copy(alpha = (baseA * 0.88f).coerceIn(0.30f, 0.92f))
                val mid = if (gradOn) ScoldColors.Background.copy(alpha = (baseA * 0.76f).coerceIn(0.24f, 0.86f)) else top
                val bot = if (gradOn) warmTint.copy(alpha = (baseA * 0.68f).coerceIn(0.20f, 0.78f)) else top
                Brush.verticalGradient(listOf(top, mid, bot))
            }
        }
    }

    val dockBorder = when {
        isMinimal -> Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
        surfaceStyle == "Solid" -> Brush.verticalGradient(listOf(ScoldColors.Border, ScoldColors.Border))
        surfaceStyle == "Frosted Glass" -> if (gradOn) {
            Brush.verticalGradient(listOf(pearl.copy(alpha = if (isLight) 0.90f else 0.26f), ScoldColors.Border))
        } else Brush.verticalGradient(listOf(ScoldColors.Border, ScoldColors.Border))
        else -> if (gradOn || sheenOn) {
            val strength = ScoldColors.glassRefractionStrength.coerceIn(0.3f, 1.5f)
            Brush.linearGradient(
                listOf(
                    pearl.copy(alpha = ((if (isLight) 0.96f else 0.48f) * strength).coerceAtMost(0.95f)),
                    amber.copy(alpha = (0.28f * strength).coerceAtMost(0.48f)),
                    Color.White.copy(alpha = 0.10f),
                    amber.copy(alpha = (0.22f * strength).coerceAtMost(0.40f)),
                    pearl.copy(alpha = ((if (isLight) 0.72f else 0.30f) * strength).coerceAtMost(0.75f))
                )
            )
        } else Brush.verticalGradient(listOf(ScoldColors.Border, ScoldColors.Border))
    }

    val dockElevation = when {
        isMinimal -> 4.dp
        surfaceStyle == "Solid" -> 6.dp
        surfaceStyle == "Frosted Glass" -> 16.dp
        else -> 26.dp
    }

    val showSheen = surfaceStyle == "Liquid Glass" && sheenOn && !isMinimal

    val hMargin = if (isPreview || isFullWidth) 0.dp else settings.dockHorizontalMargin.coerceIn(10, 44).dp
    val bOffset = if (isPreview || isFullWidth) 0.dp else settings.dockBottomOffset.coerceIn(6, 28).dp

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = hMargin)
            .padding(bottom = bOffset),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Main sliding dock pill / bar
        Surface(
            shape = dockShape,
            color = Color.Transparent,
            shadowElevation = 0.dp,
            modifier = Modifier
                .weight(1f)
                .height(baseHeight)
                .shadow(
                    elevation = dockElevation,
                    shape = dockShape,
                    clip = false,
                    ambientColor = ScoldColors.GlassShadowColor.copy(alpha = 0.72f),
                    spotColor = Color.Black.copy(alpha = 0.80f)
                )
                .clip(dockShape)
                .background(dockFill, dockShape)
                .let { mod ->
                    if (!isMinimal) mod.border(borderWidth, dockBorder, dockShape) else mod
                }
                .let { mod ->
                    if (showSheen) mod.liquidInnerSheen(cornerRadius = cornerRadius, topAlpha = 0.21f, isLight = isLight)
                    else mod
                }
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 5.dp)
                    .pointerInput(totalSlots, settings.dockHaptics, items.size) {
                        if (isPreview) return@pointerInput
                        val slotPx = (size.width / totalSlots.toFloat()).coerceAtLeast(1f)
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                isDragging = true
                                val frac = ((offset.x / slotPx) - 0.5f).coerceIn(0f, (items.size - 1).toFloat())
                                dragFraction = frac
                                lastHapticSlot = frac.toInt()
                            },
                            onDragEnd = {
                                val target = kotlin.math.round(dragFraction).toInt().coerceIn(0, items.lastIndex)
                                isDragging = false
                                onSelectIndex(target)
                            },
                            onDragCancel = {
                                isDragging = false
                            },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                val frac = ((change.position.x / slotPx) - 0.5f).coerceIn(0f, (items.size - 1).toFloat())
                                dragFraction = frac
                                val nearest = kotlin.math.round(frac).toInt().coerceIn(0, items.lastIndex)
                                if (nearest != lastHapticSlot) {
                                    lastHapticSlot = nearest
                                    if (settings.dockHaptics) {
                                        runCatching { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
                                    }
                                    onSelectIndex(nearest)
                                }
                            }
                        )
                    }
            ) {
                val slotWidth = maxWidth / totalSlots
                val indicatorOffsetDp = slotWidth * animatedPos

                // Active Indicator (4 distinct live styles!)
                when (settings.dockIndicatorStyle) {
                    "Dot" -> {
                        Box(
                            modifier = Modifier
                                .offset(x = indicatorOffsetDp)
                                .width(slotWidth)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(bottom = 2.dp)
                                    .size(5.dp)
                                    .graphicsLayer { scaleX = lensScaleX }
                                    .clip(CircleShape)
                                    .background(ScoldColors.CrimsonBright)
                            )
                        }
                    }
                    "Bar" -> {
                        Box(
                            modifier = Modifier
                                .offset(x = indicatorOffsetDp)
                                .width(slotWidth)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(bottom = 2.dp)
                                    .width(24.dp)
                                    .height(3.5.dp)
                                    .graphicsLayer { scaleX = lensScaleX }
                                    .clip(CircleShape)
                                    .background(ScoldColors.AccentBrush)
                            )
                        }
                    }
                    "Glow Pill" -> {
                        Box(
                            modifier = Modifier
                                .offset(x = indicatorOffsetDp)
                                .width(slotWidth)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.86f)
                                    .fillMaxHeight(0.88f)
                                    .graphicsLayer {
                                        scaleX = lensScaleX
                                        scaleY = lensScaleY
                                    }
                                    .clip(RoundedCornerShape(cornerRadius))
                                    .background(
                                        if (gradOn) Brush.linearGradient(
                                            listOf(
                                                ScoldColors.Crimson.copy(alpha = if (isLight) 0.24f else 0.34f),
                                                ScoldColors.AccentEnd.copy(alpha = if (isLight) 0.16f else 0.24f)
                                            )
                                        ) else Brush.verticalGradient(
                                            listOf(
                                                ScoldColors.Crimson.copy(alpha = if (isLight) 0.20f else 0.30f),
                                                ScoldColors.Crimson.copy(alpha = if (isLight) 0.20f else 0.30f)
                                            )
                                        ),
                                        RoundedCornerShape(cornerRadius)
                                    )
                                    .border(
                                        0.8.dp,
                                        ScoldColors.CrimsonBright.copy(alpha = 0.50f),
                                        RoundedCornerShape(cornerRadius)
                                    )
                            )
                        }
                    }
                    else -> { // "Liquid Lens" — translucent circular/pill optical glass lens with soft illumination
                        val lensSize = if (settings.dockShowLabels) slotWidth * 0.90f else (baseHeight - 12.dp)
                        Box(
                            modifier = Modifier
                                .offset(x = indicatorOffsetDp)
                                .width(slotWidth)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            val lensShape = if (settings.dockShowLabels) RoundedCornerShape((cornerRadius - 4.dp).coerceAtLeast(12.dp)) else CircleShape
                            val lensRadius = if (settings.dockShowLabels) (cornerRadius - 4.dp).coerceAtLeast(12.dp) else (baseHeight - 12.dp) / 2
                            val lensBg = when (surfaceStyle) {
                                "Solid" -> Brush.verticalGradient(
                                    listOf(
                                        ScoldColors.Crimson.copy(alpha = if (isLight) 0.16f else 0.26f),
                                        ScoldColors.Crimson.copy(alpha = if (isLight) 0.16f else 0.26f)
                                    )
                                )
                                "Frosted Glass" -> Brush.verticalGradient(
                                    listOf(
                                        pearl.copy(alpha = if (isLight) 0.68f else 0.22f),
                                        pearl.copy(alpha = if (isLight) 0.44f else 0.10f)
                                    )
                                )
                                else -> if (gradOn) Brush.verticalGradient(
                                    listOf(
                                        pearl.copy(alpha = if (isLight) 0.78f else 0.30f),
                                        amber.copy(alpha = if (isLight) 0.20f else 0.10f),
                                        pearl.copy(alpha = if (isLight) 0.32f else 0.12f)
                                    )
                                ) else Brush.verticalGradient(
                                    listOf(
                                        pearl.copy(alpha = if (isLight) 0.48f else 0.18f),
                                        pearl.copy(alpha = if (isLight) 0.48f else 0.18f)
                                    )
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .width(lensSize)
                                    .fillMaxHeight(0.94f)
                                    .graphicsLayer {
                                        scaleX = lensScaleX
                                        scaleY = lensScaleY
                                    }
                                    .drawWithContent {
                                        // Soft internal illumination halo beneath active optical glass lens
                                        if (glowOn && glowAmt > 0.02f && surfaceStyle != "Solid" && !isLight) {
                                            drawCircle(
                                                brush = Brush.radialGradient(
                                                    colors = listOf(
                                                        pearl.copy(alpha = (0.22f * glowAmt).coerceAtMost(0.48f)),
                                                        amber.copy(alpha = (0.10f * glowAmt).coerceAtMost(0.28f)),
                                                        Color.Transparent
                                                    ),
                                                    center = Offset(size.width * 0.5f, size.height * 0.48f),
                                                    radius = maxOf(size.width, size.height) * 0.85f
                                                ),
                                                radius = maxOf(size.width, size.height) * 0.85f,
                                                center = Offset(size.width * 0.5f, size.height * 0.48f)
                                            )
                                        }
                                        drawContent()
                                    }
                                    .clip(lensShape)
                                    .background(lensBg, lensShape)
                                    .let { mod ->
                                        if (surfaceStyle == "Liquid Glass" && gradOn) {
                                            mod.liquidInnerSheen(cornerRadius = lensRadius, topAlpha = 0.28f, isLight = isLight)
                                        } else if (surfaceStyle == "Solid") {
                                            mod.border(0.9.dp, ScoldColors.Crimson.copy(alpha = 0.5f), lensShape)
                                        } else {
                                            mod.border(0.85.dp, pearl.copy(alpha = if (isLight) 0.78f else 0.30f), lensShape)
                                        }
                                    }
                            )
                        }
                    }
                }

                // Icon Row
                Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    items.forEachIndexed { idx, tab ->
                        val selected = idx == safeSelected
                        val tint by animateColorAsState(
                            targetValue = when {
                                selected && surfaceStyle == "Solid" -> ScoldColors.CrimsonBright
                                selected && isLight -> ScoldColors.TextPrimary
                                selected -> Color.White.copy(alpha = 0.98f)
                                isLight -> ScoldColors.TextSecondary
                                else -> Color.White.copy(alpha = 0.72f)
                            },
                            animationSpec = tween(150),
                            label = "dock_tint_$idx"
                        )
                        val iconScale by animateFloatAsState(
                            targetValue = if (selected && !reducedMotion) 1.12f else 1f,
                            animationSpec = LiquidMotion.SpringBouncy,
                            label = "dock_scale_$idx"
                        )
                        val iconSize = when (settings.dockSize) {
                            "Compact" -> 20.dp
                            "Large" -> 25.dp
                            else -> 22.dp
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(cornerRadius))
                                .combinedClickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {
                                        if (!selected && settings.dockHaptics) {
                                            runCatching { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
                                        }
                                        onSelectIndex(idx)
                                    },
                                    onLongClick = {
                                        if (!showGear) onSettingsClick()
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.icon,
                                    contentDescription = tab.label,
                                    tint = tint,
                                    modifier = Modifier
                                        .size(iconSize)
                                        .graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        }
                                )
                                if (settings.dockShowLabels) {
                                    Text(
                                        text = tab.label,
                                        color = tint,
                                        fontSize = 9.5.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Internal Settings slot for Unified Bar / Full Width modes
                    if (internalGearSlot) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(cornerRadius))
                                .liquidClickable(pressedScale = 0.90f, haptic = settings.dockHaptics, onClick = onSettingsClick),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Settings,
                                    contentDescription = "Settings",
                                    tint = if (isLight) ScoldColors.TextSecondary else Color.White.copy(alpha = 0.78f),
                                    modifier = Modifier.size(
                                        when (settings.dockSize) {
                                            "Compact" -> 20.dp
                                            "Large" -> 25.dp
                                            else -> 22.dp
                                        }
                                    )
                                )
                                if (settings.dockShowLabels) {
                                    Text(
                                        text = "Settings",
                                        color = if (isLight) ScoldColors.TextSecondary else Color.White.copy(alpha = 0.78f),
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Detached circular / squircle floating Settings gear button (Floating Pill & Minimal modes)
        if (!isUnified && showGear) {
            val gearRadius = cornerRadius.coerceAtMost(baseHeight / 2)
            val gearShape = RoundedCornerShape(gearRadius)
            Surface(
                shape = gearShape,
                color = Color.Transparent,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .size(baseHeight)
                    .shadow(
                        elevation = dockElevation,
                        shape = gearShape,
                        clip = false,
                        ambientColor = ScoldColors.GlassShadowColor.copy(alpha = 0.72f),
                        spotColor = Color.Black.copy(alpha = 0.80f)
                    )
                    .clip(gearShape)
                    .background(dockFill, gearShape)
                    .let { mod ->
                        if (!isMinimal) mod.border(borderWidth, dockBorder, gearShape) else mod
                    }
                    .let { mod ->
                        if (showSheen) mod.liquidInnerSheen(cornerRadius = gearRadius, topAlpha = 0.24f, isLight = isLight)
                        else mod
                    }
                    .liquidClickable(pressedScale = 0.90f, haptic = settings.dockHaptics, onClick = onSettingsClick)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Settings",
                        tint = if (isLight) ScoldColors.TextPrimary else Color.White.copy(alpha = 0.92f),
                        modifier = Modifier.size(
                            when (settings.dockSize) {
                                "Compact" -> 20.dp
                                "Large" -> 26.dp
                                else -> 23.dp
                            }
                        )
                    )
                }
            }
        }
    }
}
