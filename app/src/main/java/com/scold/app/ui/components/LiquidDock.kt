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
    else if (settings.dockCornerRadius >= 26) RoundedCornerShape(percent = 50)
    else RoundedCornerShape(cornerRadius)
    val borderWidth = if (settings.dockBorderWidth in 0.9f..1.1f) 1.1.dp else settings.dockBorderWidth.coerceIn(0.5f, 2.2f).dp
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

    val dockFill = when {
        isLight -> {
            val top = Color(0xE8F3F5F8)
            val bot = Color(0xDCE6E9EF)
            Brush.verticalGradient(listOf(top, bot))
        }
        surfaceStyle == "Solid" -> {
            val c = Color(0xFF1F2125).copy(alpha = if (isMinimal) 0.72f else userAlpha.coerceAtLeast(0.90f))
            Brush.verticalGradient(listOf(c, c))
        }
        isLightTone -> {
            val top = Color.White.copy(alpha = (userAlpha * 0.42f).coerceIn(0.22f, 0.56f))
            val bot = Color(0xFFE4E8F0).copy(alpha = (userAlpha * 0.30f).coerceIn(0.16f, 0.42f))
            Brush.verticalGradient(listOf(top, bot))
        }
        else -> {
            // Exact Image 3 smoky translucent neutral charcoal glass (zero warm/brown cast)
            val baseA = if (isMinimal) userAlpha * 0.68f else userAlpha.coerceIn(0.68f, 0.90f)
            val top = Color(0xFF282B30).copy(alpha = baseA)
            val mid = Color(0xFF1D1F23).copy(alpha = (baseA + 0.04f).coerceAtMost(0.92f))
            val bot = Color(0xFF17181B).copy(alpha = (baseA + 0.08f).coerceAtMost(0.94f))
            Brush.verticalGradient(listOf(top, mid, bot))
        }
    }

    val dockBorder = when {
        isMinimal -> Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
        isLight -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.95f), Color.Black.copy(alpha = 0.14f)))
        else -> Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.40f),
                Color.White.copy(alpha = 0.18f),
                Color.White.copy(alpha = 0.24f),
                Color.White.copy(alpha = 0.14f),
                Color.White.copy(alpha = 0.34f)
            )
        )
    }

    val dockElevation = when {
        isMinimal -> 4.dp
        surfaceStyle == "Solid" -> 8.dp
        else -> 22.dp
    }

    val showSheen = false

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
                .adaptiveShadow(
                    elevation = dockElevation,
                    shape = dockShape,
                    ambientAlpha = 0.72f,
                    spotAlpha = 0.80f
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
                    else -> { // "Liquid Lens" — Exact Image 3 frosted neutral smoky capsule (no brown/warm tint)
                        Box(
                            modifier = Modifier
                                .offset(x = indicatorOffsetDp)
                                .width(slotWidth)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            val lensShape = RoundedCornerShape(percent = 50)
                            val lensBg = if (isLight) {
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.88f),
                                        Color(0xFFDDE2EB).copy(alpha = 0.72f)
                                    )
                                )
                            } else {
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFF565960).copy(alpha = 0.72f),
                                        Color(0xFF3E4046).copy(alpha = 0.68f),
                                        Color(0xFF323439).copy(alpha = 0.74f)
                                    )
                                )
                            }
                            val lensRim = if (isLight) {
                                Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.95f), Color.Black.copy(alpha = 0.12f))
                                )
                            } else {
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.34f),
                                        Color.White.copy(alpha = 0.12f),
                                        Color.White.copy(alpha = 0.22f)
                                    )
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.92f)
                                    .fillMaxHeight(0.94f)
                                    .graphicsLayer {
                                        scaleX = lensScaleX
                                        scaleY = lensScaleY
                                    }
                                    .clip(lensShape)
                                    .background(lensBg, lensShape)
                                    .border(0.95.dp, lensRim, lensShape)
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
                                selected && surfaceStyle == "Solid" -> Color.White
                                selected && isLight -> ScoldColors.TextPrimary
                                selected -> Color(0xFFECEDF1)
                                isLight -> ScoldColors.TextSecondary
                                else -> Color(0xFFB5B9C2)
                            },
                            animationSpec = tween(150),
                            label = "dock_tint_$idx"
                        )
                        val iconScale by animateFloatAsState(
                            targetValue = if (selected && !reducedMotion) 1.06f else 1f,
                            animationSpec = LiquidMotion.SpringBouncy,
                            label = "dock_scale_$idx"
                        )
                        val iconSize = when (settings.dockSize) {
                            "Compact" -> 22.dp
                            "Large" -> 27.dp
                            else -> 24.dp
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(percent = 50))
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
                                .clip(RoundedCornerShape(percent = 50))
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
                                    tint = if (isLight) ScoldColors.TextSecondary else Color(0xFFB5B9C2),
                                    modifier = Modifier.size(
                                        when (settings.dockSize) {
                                            "Compact" -> 22.dp
                                            "Large" -> 27.dp
                                            else -> 24.dp
                                        }
                                    )
                                )
                                if (settings.dockShowLabels) {
                                    Text(
                                        text = "Settings",
                                        color = if (isLight) ScoldColors.TextSecondary else Color(0xFFB5B9C2),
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

        // Detached circular floating Settings gear button (exact Image 3 match)
        if (!isUnified && showGear) {
            val gearShape = CircleShape
            Surface(
                shape = gearShape,
                color = Color.Transparent,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .size(baseHeight)
                    .adaptiveShadow(
                        elevation = dockElevation,
                        shape = gearShape,
                        ambientAlpha = 0.72f,
                        spotAlpha = 0.80f
                    )
                    .clip(gearShape)
                    .background(dockFill, gearShape)
                    .let { mod ->
                        if (!isMinimal) mod.border(borderWidth, dockBorder, gearShape) else mod
                    }
                    .liquidClickable(pressedScale = 0.90f, haptic = settings.dockHaptics, onClick = onSettingsClick)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Settings",
                        tint = if (isLight) ScoldColors.TextPrimary else Color(0xFFDCDFE5),
                        modifier = Modifier.size(
                            when (settings.dockSize) {
                                "Compact" -> 22.dp
                                "Large" -> 27.dp
                                else -> 25.dp
                            }
                        )
                    )
                }
            }
        }
    }
}
