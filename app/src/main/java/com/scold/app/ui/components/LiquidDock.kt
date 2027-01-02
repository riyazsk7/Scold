package com.scold.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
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
import com.scold.app.ui.theme.ScoldIcon
import com.scold.app.ui.theme.ScoldIconKind
import com.scold.app.ui.theme.ScoldType
import kotlinx.coroutines.delay
import kotlin.math.abs

@Immutable
data class DockItemSpec(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val iconKind: ScoldIconKind? = null,
    val selectedIconKind: ScoldIconKind? = null
)

/**
 * Ultra-realistic handset-store + iOS Liquid Glass sliding navigation dock.
 * Supports tap AND horizontal finger-slide with elastic droplet stretch,
 * real-time Haze/AGSL lens refraction, unified ScoldIcons, and haptic ticks.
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
    val reducedMotion = rememberScoldReducedMotion()
    val performHaptic = rememberScoldHaptics()
    val dockHapticsOn = settings.dockHaptics
    val haptics = LocalHapticFeedback.current

    val style = settings.dockStyle
    val isUnified = style == "Unified Bar" || style == "Full Width" || style == "Cyber Bar" || style == "Neon Rail" || style == "Crystal Notch"
    val isFullWidth = style == "Full Width"
    val isMinimal = style == "Minimal"
    val isSplitCapsule = style == "Split Capsule"
    val isCyberBar = style == "Cyber Bar"
    val isNeonRail = style == "Neon Rail"
    val isOrbitalIsland = style == "Orbital Island"
    val isCrystalNotch = style == "Crystal Notch"
    val isSoftGlass = style == "Soft Glass"
    val isFloatingTray = style == "Floating Tray"
    val showGear = settings.dockShowSettingsGear

    val baseHeight = when (settings.dockSize) {
        "Compact" -> if (settings.dockShowLabels) 56.dp else 50.dp
        "Large" -> if (settings.dockShowLabels) 72.dp else 66.dp
        else -> if (settings.dockShowLabels) 64.dp else 60.dp
    }
    val cornerRadius = when {
        isFullWidth -> 0.dp
        isCyberBar -> 14.dp
        isNeonRail -> 18.dp
        isOrbitalIsland -> 34.dp
        isCrystalNotch -> 26.dp
        isFloatingTray -> 22.dp
        else -> settings.dockCornerRadius.coerceIn(14, 36).dp
    }
    val dockShape = when {
        isFullWidth -> RoundedCornerShape(topStart = settings.dockCornerRadius.coerceIn(14, 28).dp, topEnd = settings.dockCornerRadius.coerceIn(14, 28).dp)
        isCyberBar -> RoundedCornerShape(14.dp)
        isNeonRail -> RoundedCornerShape(18.dp)
        isOrbitalIsland -> CircleShape
        isCrystalNotch -> RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 18.dp, bottomEnd = 18.dp)
        isFloatingTray -> RoundedCornerShape(22.dp)
        settings.dockCornerRadius >= 26 -> RoundedCornerShape(percent = 50)
        else -> RoundedCornerShape(cornerRadius)
    }
    val borderWidth = if (isNeonRail) 1.4.dp else if (settings.dockBorderWidth in 0.9f..1.1f) 1.1.dp else settings.dockBorderWidth.coerceIn(0.5f, 2.2f).dp
    val userAlpha = settings.dockOpacity.coerceIn(0.35f, 1.0f)

    // When Unified / Full Width and gear is shown, include Settings slot inside the main bar
    val internalGearSlot = isUnified && showGear
    val totalSlots = items.size + if (internalGearSlot) 1 else 0
    val safeSelected = selectedIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))

    // Track elastic droplet & jelly wobble physics while sliding or switching tabs
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(safeSelected.toFloat()) }
    var lastHapticSlot by remember { mutableIntStateOf(safeSelected) }
    var tapStretchPulse by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(safeSelected) {
        if (!isDragging && (settings.dockLiquidStretch || settings.dockJellyAnimation) && !reducedMotion) {
            tapStretchPulse = 1f
            delay(if (settings.dockJellyAnimation) 220L else 170L)
            tapStretchPulse = 0f
        }
    }

    val targetPos = if (isDragging) dragFraction else safeSelected.toFloat()
    val animatedPos by animateFloatAsState(
        targetValue = targetPos,
        animationSpec = when {
            isDragging || reducedMotion -> spring(dampingRatio = 0.95f, stiffness = 1200f)
            settings.dockJellyAnimation -> spring(dampingRatio = 0.44f, stiffness = 360f)
            else -> LiquidMotion.SpringDockStretch
        },
        label = "ios27_dock_pos"
    )

    val stretchAmount = if ((settings.dockLiquidStretch || settings.dockJellyAnimation) && !reducedMotion) {
        val travel = abs(animatedPos - targetPos).coerceIn(0f, 1.4f)
        val jellyBoost = if (settings.dockJellyAnimation) 1.38f else 1.0f
        maxOf(travel * 0.58f * jellyBoost, tapStretchPulse * 0.36f * jellyBoost, if (isDragging) 0.24f * jellyBoost else 0f)
    } else 0f

    val lensScaleX by animateFloatAsState(
        targetValue = 1f + stretchAmount * (if (settings.dockJellyAnimation) 0.68f else 0.50f),
        animationSpec = spring(
            dampingRatio = if (settings.dockJellyAnimation) 0.38f else 0.60f,
            stiffness = if (settings.dockJellyAnimation) 380f else 420f
        ),
        label = "lens_sx"
    )
    val lensScaleY by animateFloatAsState(
        targetValue = (1f - stretchAmount * (if (settings.dockJellyAnimation) 0.24f else 0.14f)).coerceAtLeast(0.70f),
        animationSpec = spring(
            dampingRatio = if (settings.dockJellyAnimation) 0.40f else 0.62f,
            stiffness = if (settings.dockJellyAnimation) 360f else 420f
        ),
        label = "lens_sy"
    )

    val pearl = ScoldColors.GlassPearlHighlight
    val amber = ScoldColors.GlassAmberRim
    val warmTint = ScoldColors.GlassWarmTint

    val dockFill = when {
        isCyberBar -> Brush.linearGradient(
            listOf(Color(0xF00B0D14), Color(0xF2121626), Color(0xF00A0C12))
        )
        isSoftGlass -> Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = (userAlpha * 0.22f).coerceIn(0.10f, 0.32f)),
                Color.White.copy(alpha = (userAlpha * 0.10f).coerceIn(0.05f, 0.18f))
            )
        )
        isFloatingTray -> Brush.verticalGradient(
            listOf(
                ScoldColors.SurfaceElevated.copy(alpha = (userAlpha * 0.96f).coerceIn(0.65f, 0.96f)),
                ScoldColors.Background.copy(alpha = (userAlpha * 0.98f).coerceIn(0.75f, 0.98f))
            )
        )
        isSplitCapsule -> Brush.verticalGradient(
            listOf(
                ScoldColors.GlassFillElevated.copy(alpha = (userAlpha * 0.85f).coerceIn(0.45f, 0.90f)),
                ScoldColors.Surface.copy(alpha = (userAlpha * 0.78f).coerceIn(0.40f, 0.88f))
            )
        )
        surfaceStyle == "Solid" -> {
            val c = ScoldColors.SurfaceElevated.copy(alpha = if (isMinimal) 0.72f else userAlpha.coerceAtLeast(0.88f))
            Brush.verticalGradient(listOf(c, c))
        }
        surfaceStyle == "Soft Glass" -> {
            if (isLight) {
                Brush.verticalGradient(listOf(Color(0xE6FFFFFF), Color(0xD8EDF1F7)))
            } else {
                val baseA = if (isMinimal) userAlpha * 0.16f else (userAlpha * 0.22f).coerceIn(0.12f, 0.26f)
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = baseA), Color(0xFFE2E8F0).copy(alpha = baseA * 0.55f))
                )
            }
        }
        surfaceStyle == "Smoky Glass" -> {
            if (isLight) {
                Brush.verticalGradient(listOf(Color(0xE8F3F5F8), Color(0xDCE6E9EF)))
            } else {
                // Neutral frosted smoky charcoal glass with crisp luminous silver-white rim
                val baseA = if (isMinimal) userAlpha * 0.68f else userAlpha.coerceIn(0.68f, 0.90f)
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF282B30).copy(alpha = baseA),
                        Color(0xFF1D1F23).copy(alpha = (baseA + 0.04f).coerceAtMost(0.92f)),
                        Color(0xFF17181B).copy(alpha = (baseA + 0.08f).coerceAtMost(0.94f))
                    )
                )
            }
        }
        surfaceStyle == "Frosted Glass" -> {
            val top = ScoldColors.SurfaceElevated.copy(alpha = (userAlpha * 1.02f).coerceIn(0.45f, 0.96f))
            val bot = if (gradOn) ScoldColors.Surface.copy(alpha = (userAlpha * 0.94f).coerceIn(0.40f, 0.94f)) else top
            Brush.verticalGradient(listOf(top, bot))
        }
        else -> { // "Liquid Glass" — full Appearance theme adaptation
            val baseA = if (isMinimal) userAlpha * 0.66f else userAlpha
            if (isLight) {
                val top = ScoldColors.GlassFillElevated.copy(alpha = (baseA * 0.96f).coerceIn(0.36f, 0.92f))
                val mid = if (gradOn) ScoldColors.Surface.copy(alpha = (baseA * 0.86f).coerceIn(0.30f, 0.86f)) else top
                val bot = if (gradOn) amber.copy(alpha = (baseA * 0.14f).coerceIn(0.05f, 0.18f)) else top
                Brush.verticalGradient(listOf(top, mid, bot))
            } else if (isLightTone) {
                val top = Color.White.copy(alpha = (baseA * 0.42f).coerceIn(0.22f, 0.56f))
                val bot = Color(0xFFE4E8F0).copy(alpha = (baseA * 0.30f).coerceIn(0.16f, 0.42f))
                Brush.verticalGradient(listOf(top, bot))
            } else if (isAmoled) {
                Brush.verticalGradient(listOf(Color(0xEB050507), Color(0xF5000000)))
            } else {
                val top = ScoldColors.GlassFillElevated.copy(alpha = (baseA * 0.88f).coerceIn(0.34f, 0.92f))
                val mid = if (gradOn) ScoldColors.Background.copy(alpha = (baseA * 0.78f).coerceIn(0.28f, 0.88f)) else top
                val bot = if (gradOn) warmTint.copy(alpha = (baseA * 0.68f).coerceIn(0.22f, 0.78f)) else top
                Brush.verticalGradient(listOf(top, mid, bot))
            }
        }
    }

    val dockBorder = when {
        isMinimal -> Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
        isCyberBar -> Brush.linearGradient(listOf(ScoldColors.CrimsonBright.copy(alpha = 0.75f), Color(0xFF38BDF8).copy(alpha = 0.65f)))
        isSoftGlass -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.48f), Color.White.copy(alpha = 0.12f)))
        isFloatingTray -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.24f), ScoldColors.Border))
        surfaceStyle == "Solid" -> Brush.verticalGradient(listOf(ScoldColors.Border, ScoldColors.Border))
        surfaceStyle == "Soft Glass" -> if (isLight) {
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.92f), Color(0xFF94A3B8).copy(alpha = 0.22f)))
        } else {
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.34f), Color.White.copy(alpha = 0.08f)))
        }
        surfaceStyle == "Smoky Glass" -> if (isLight) {
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.95f), Color.Black.copy(alpha = 0.14f)))
        } else {
            Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = 0.42f),
                    Color.White.copy(alpha = 0.18f),
                    Color.White.copy(alpha = 0.26f),
                    Color.White.copy(alpha = 0.14f),
                    Color.White.copy(alpha = 0.34f)
                )
            )
        }
        surfaceStyle == "Frosted Glass" -> if (gradOn) {
            Brush.verticalGradient(listOf(pearl.copy(alpha = if (isLight) 0.90f else 0.28f), ScoldColors.Border))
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
        surfaceStyle == "Solid" -> 8.dp
        surfaceStyle == "Soft Glass" -> 14.dp
        isFloatingTray -> 28.dp
        surfaceStyle == "Frosted Glass" -> 16.dp
        else -> 24.dp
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
        // Main sliding dock pill / bar powered by AndroidLiquidGlass (AGSL lens refraction) + Haze blur fallback
        Surface(
            shape = dockShape,
            color = Color.Transparent,
            shadowElevation = 0.dp,
            modifier = Modifier
                .weight(1f)
                .height(baseHeight)
                .unifiedGlassSurface(
                    shape = dockShape,
                    cornerRadiusForSheen = cornerRadius,
                    elevated = true,
                    preferRefraction = !isPreview && !isMinimal,
                    surfaceAlphaOverride = userAlpha,
                    borderWidth = if (isMinimal) 0.dp else borderWidth,
                    fallbackFillBrush = dockFill,
                    fallbackBorderBrush = if (isMinimal) null else dockBorder
                )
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
                    "Ring" -> {
                        Box(
                            modifier = Modifier
                                .offset(x = indicatorOffsetDp)
                                .width(slotWidth)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (settings.dockShowLabels) 38.dp else 44.dp)
                                    .graphicsLayer {
                                        scaleX = lensScaleX
                                        scaleY = lensScaleY
                                    }
                                    .clip(CircleShape)
                                    .border(1.8.dp, ScoldColors.CrimsonBright.copy(alpha = 0.85f), CircleShape)
                                    .background(ScoldColors.Crimson.copy(alpha = 0.12f), CircleShape)
                            )
                        }
                    }
                    "Aurora Pill" -> {
                        Box(
                            modifier = Modifier
                                .offset(x = indicatorOffsetDp)
                                .width(slotWidth)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.90f)
                                    .fillMaxHeight(0.88f)
                                    .graphicsLayer {
                                        scaleX = lensScaleX
                                        scaleY = lensScaleY
                                    }
                                    .clip(RoundedCornerShape(percent = 50))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                ScoldColors.CrimsonBright.copy(alpha = 0.42f),
                                                Color(0xFF38BDF8).copy(alpha = 0.34f),
                                                Color(0xFFA855F7).copy(alpha = 0.38f)
                                            )
                                        ),
                                        RoundedCornerShape(percent = 50)
                                    )
                                    .border(1.dp, Color.White.copy(alpha = 0.36f), RoundedCornerShape(percent = 50))
                            )
                        }
                    }
                    "Underline Glow" -> {
                        Box(
                            modifier = Modifier
                                .offset(x = indicatorOffsetDp)
                                .width(slotWidth)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(bottom = 1.dp)
                                    .width(30.dp)
                                    .height(4.dp)
                                    .graphicsLayer { scaleX = lensScaleX }
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color.Transparent, ScoldColors.CrimsonBright, Color.White, ScoldColors.CrimsonBright, Color.Transparent)
                                        )
                                    )
                            )
                        }
                    }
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
                    else -> { // "Liquid Lens" — adapts to all Appearance themes; Smoky Glass uses exact Image 3 neutral capsule
                        Box(
                            modifier = Modifier
                                .offset(x = indicatorOffsetDp)
                                .width(slotWidth)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            val lensShape = RoundedCornerShape(percent = 50)
                            val lensBg = when (surfaceStyle) {
                                "Solid" -> Brush.verticalGradient(
                                    listOf(
                                        ScoldColors.Crimson.copy(alpha = if (isLight) 0.18f else 0.30f),
                                        ScoldColors.Crimson.copy(alpha = if (isLight) 0.18f else 0.30f)
                                    )
                                )
                                "Soft Glass" -> if (isLight) {
                                    Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.88f), Color(0xFFE2E8F0).copy(alpha = 0.68f)))
                                } else {
                                    Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.26f), Color(0xFFE2E8F0).copy(alpha = 0.14f)))
                                }
                                "Smoky Glass" -> if (isLight) {
                                    Brush.verticalGradient(
                                        listOf(Color.White.copy(alpha = 0.90f), Color(0xFFDDE2EB).copy(alpha = 0.74f))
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
                                "Frosted Glass" -> Brush.verticalGradient(
                                    listOf(
                                        pearl.copy(alpha = if (isLight) 0.72f else 0.24f),
                                        pearl.copy(alpha = if (isLight) 0.46f else 0.12f)
                                    )
                                )
                                else -> if (gradOn) Brush.verticalGradient(
                                    listOf(
                                        pearl.copy(alpha = if (isLight) 0.78f else 0.30f),
                                        amber.copy(alpha = if (isLight) 0.20f else 0.12f),
                                        pearl.copy(alpha = if (isLight) 0.32f else 0.14f)
                                    )
                                ) else Brush.verticalGradient(
                                    listOf(
                                        pearl.copy(alpha = if (isLight) 0.50f else 0.20f),
                                        pearl.copy(alpha = if (isLight) 0.50f else 0.20f)
                                    )
                                )
                            }
                            val lensRim = when (surfaceStyle) {
                                "Solid" -> Brush.verticalGradient(
                                    listOf(ScoldColors.Crimson.copy(alpha = 0.58f), ScoldColors.Crimson.copy(alpha = 0.42f))
                                )
                                "Soft Glass" -> Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = if (isLight) 0.95f else 0.36f), Color.White.copy(alpha = 0.10f))
                                )
                                "Smoky Glass" -> if (isLight) {
                                    Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.95f), Color.Black.copy(alpha = 0.12f)))
                                } else {
                                    Brush.verticalGradient(
                                        listOf(Color.White.copy(alpha = 0.36f), Color.White.copy(alpha = 0.12f), Color.White.copy(alpha = 0.22f))
                                    )
                                }
                                else -> Brush.verticalGradient(
                                    listOf(pearl.copy(alpha = if (isLight) 0.85f else 0.34f), amber.copy(alpha = 0.22f), pearl.copy(alpha = 0.18f))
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
                                    .drawWithContent {
                                        if (glowOn && glowAmt > 0.02f && surfaceStyle == "Liquid Glass" && !isLight) {
                                            val haloRadius = maxOf(size.width, size.height) * 0.85f * ScoldColors.glowSpread.coerceIn(0.4f, 2.2f)
                                            drawCircle(
                                                brush = Brush.radialGradient(
                                                    colors = listOf(
                                                        pearl.copy(alpha = (0.20f * glowAmt).coerceAtMost(0.44f)),
                                                        amber.copy(alpha = (0.10f * glowAmt).coerceAtMost(0.24f)),
                                                        Color.Transparent
                                                    ),
                                                    center = Offset(size.width * 0.5f, size.height * 0.48f),
                                                    radius = haloRadius
                                                ),
                                                radius = haloRadius,
                                                center = Offset(size.width * 0.5f, size.height * 0.48f)
                                            )
                                        }
                                        drawContent()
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
                                val chosenKind = if (selected) tab.selectedIconKind ?: tab.iconKind else tab.iconKind
                                val iconLiftY by animateDpAsState(
                                    targetValue = if (selected && !reducedMotion) (-1.5).dp else 0.dp,
                                    animationSpec = spring(dampingRatio = 0.56f, stiffness = 360f),
                                    label = "dock_icon_lift_$idx"
                                )
                                val iconTilt by animateFloatAsState(
                                    targetValue = if (selected && !reducedMotion && tab.id == "Search") -10f else 0f,
                                    animationSpec = spring(dampingRatio = 0.50f, stiffness = 300f),
                                    label = "dock_icon_tilt_$idx"
                                )
                                if (chosenKind != null) {
                                    ScoldIcon(
                                        kind = chosenKind,
                                        tint = tint,
                                        size = iconSize,
                                        strokeWidth = if (selected) 2.1.dp else 1.85.dp,
                                        modifier = Modifier.graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                            translationY = iconLiftY.toPx()
                                            rotationZ = iconTilt
                                        }
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.icon,
                                        contentDescription = tab.label,
                                        tint = tint,
                                        modifier = Modifier
                                            .size(iconSize)
                                            .graphicsLayer {
                                                scaleX = iconScale
                                                scaleY = iconScale
                                                translationY = iconLiftY.toPx()
                                                rotationZ = iconTilt
                                            }
                                    )
                                }
                                if (settings.dockShowLabels) {
                                    Text(
                                        text = tab.label,
                                        style = ScoldType.TileLabel.copy(
                                            fontSize = 10.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = tint,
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
                                .liquidClickable(pressedScale = 0.90f, haptic = dockHapticsOn, onClick = onSettingsClick),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                ScoldIcon(
                                    kind = ScoldIconKind.SETTINGS,
                                    tint = if (isLight) ScoldColors.TextSecondary else Color(0xFFB5B9C2),
                                    size = when (settings.dockSize) {
                                        "Compact" -> 21.dp
                                        "Large" -> 25.dp
                                        else -> 23.dp
                                    },
                                    strokeWidth = 1.85.dp
                                )
                                if (settings.dockShowLabels) {
                                    Text(
                                        text = "Settings",
                                        style = ScoldType.TileLabel.copy(fontSize = 10.sp, fontWeight = FontWeight.Medium),
                                        color = if (isLight) ScoldColors.TextSecondary else Color(0xFFB5B9C2),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Detached circular floating Settings gear button (strictly clipped to CircleShape — zero square halo)
        if (!isUnified && showGear) {
            val gearShape = CircleShape
            var gearSpinCount by remember { mutableStateOf(0) }
            val gearAngle by animateFloatAsState(
                targetValue = gearSpinCount * 90f,
                animationSpec = if (reducedMotion) spring(stiffness = 1000f) else spring(dampingRatio = 0.58f, stiffness = 240f),
                label = "dock_gear_spin"
            )
            val gearFill = when {
                surfaceStyle == "Solid" -> Brush.verticalGradient(listOf(ScoldColors.SurfaceElevated, ScoldColors.SurfaceElevated))
                else -> dockFill
            }
            Box(
                modifier = Modifier
                    .size(baseHeight)
                    .liquidPress(enabled = !isPreview, shape = gearShape)
                    .clip(gearShape)
                    .background(gearFill, gearShape)
                    .then(
                        if (!isMinimal) {
                            Modifier.border(borderWidth, dockBorder, gearShape)
                        } else Modifier
                    )
                    .let { m ->
                        if (sheenOn && !isMinimal && surfaceStyle != "Solid") {
                            m.adaptiveGlassSheen(cornerRadius = baseHeight / 2, topAlpha = if (isLight) 0.24f else 0.16f, isLight = isLight)
                        } else m
                    }
                    .liquidClickable(pressedScale = 0.90f, haptic = dockHapticsOn) {
                        gearSpinCount++
                        onSettingsClick()
                    },
                contentAlignment = Alignment.Center
            ) {
                ScoldIcon(
                    kind = ScoldIconKind.SETTINGS,
                    tint = if (isLight) ScoldColors.TextPrimary else ScoldColors.TextPrimary.copy(alpha = 0.92f),
                    size = when (settings.dockSize) {
                        "Compact" -> 21.dp
                        "Large" -> 25.dp
                        else -> 23.dp
                    },
                    strokeWidth = 1.9.dp,
                    modifier = Modifier.graphicsLayer { rotationZ = gearAngle }
                )
            }
        }
    }
}
