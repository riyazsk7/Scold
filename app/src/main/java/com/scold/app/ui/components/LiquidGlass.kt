package com.scold.app.ui.components

import android.content.Context
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.scold.app.ui.theme.ScoldColors
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

/**
 * Shared physics and motion constants inspired by iOS 26/27 Liquid Glass.
 */
object LiquidMotion {
    val SpringSnappy = spring<Float>(
        dampingRatio = 0.72f,
        stiffness = 460f
    )
    val SpringGentle = spring<Float>(
        dampingRatio = 0.84f,
        stiffness = 280f
    )
    val SpringBouncy = spring<Float>(
        dampingRatio = 0.56f,
        stiffness = 390f
    )
    val SpringFluid = spring<Float>(
        dampingRatio = 0.74f,
        stiffness = 310f
    )
    val SpringDockStretch = spring<Float>(
        dampingRatio = 0.58f,
        stiffness = 340f
    )
    val SpringIconExpand = spring<Float>(
        dampingRatio = 0.82f,
        stiffness = 270f
    )
}

/**
 * Detects Android's system reduced-motion preference (Animator duration scale == 0).
 */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) { isReducedMotionEnabled(context) }
}

fun isReducedMotionEnabled(context: Context): Boolean = runCatching {
    val scale = Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f
    )
    scale <= 0.01f
}.getOrDefault(false)

/**
 * Applies native real-time RenderEffect blur on Android 12+ (API 31+) with zero crash risk
 * on older OS versions (which gracefully fall back to multi-layer translucent frosted glass).
 */
fun Modifier.liquidBlur(radius: Dp): Modifier =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && radius > 0.dp) {
        this.blur(radius)
    } else {
        this
    }

/**
 * Subtle tactile iOS spring press scale + optional haptic tick for Liquid Glass controls.
 */
fun Modifier.liquidClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.95f,
    haptic: Boolean = false,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val reducedMotion = rememberReducedMotion()
    val haptics = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !reducedMotion) pressedScale else 1f,
        animationSpec = LiquidMotion.SpringSnappy,
        label = "liquid_press_scale"
    )
    val pressGlow by animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec = tween(durationMillis = if (pressed) 80 else 220),
        label = "liquid_press_glow"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .drawWithContent {
            drawContent()
            if (pressGlow > 0.01f && ScoldColors.opticalSheenEnabled && ScoldColors.surfaceStyle != "Solid") {
                val r = minOf(size.width, size.height) * 0.45f
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ScoldColors.GlassPearlHighlight.copy(alpha = 0.14f * pressGlow),
                            ScoldColors.GlassAmberRim.copy(alpha = 0.05f * pressGlow),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.35f),
                        radius = maxOf(size.width, size.height) * 0.72f
                    ),
                    cornerRadius = CornerRadius(r, r)
                )
            }
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled
        ) {
            if (haptic) {
                runCatching { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
            }
            onClick()
        }
}

/**
 * Tactile iOS spring press scale + subtle glass reflection glint + optional haptic tick supporting both tap and long-press.
 */
fun Modifier.liquidCombinedClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.95f,
    haptic: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val reducedMotion = rememberReducedMotion()
    val haptics = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !reducedMotion) pressedScale else 1f,
        animationSpec = LiquidMotion.SpringSnappy,
        label = "liquid_combined_press_scale"
    )
    val pressGlow by animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec = tween(durationMillis = if (pressed) 80 else 220),
        label = "liquid_combined_press_glow"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .drawWithContent {
            drawContent()
            if (pressGlow > 0.01f && ScoldColors.opticalSheenEnabled && ScoldColors.surfaceStyle != "Solid") {
                val r = minOf(size.width, size.height) * 0.45f
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ScoldColors.GlassPearlHighlight.copy(alpha = 0.14f * pressGlow),
                            ScoldColors.GlassAmberRim.copy(alpha = 0.05f * pressGlow),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.35f),
                        radius = maxOf(size.width, size.height) * 0.72f
                    ),
                    cornerRadius = CornerRadius(r, r)
                )
            }
        }
        .combinedClickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onLongClick = onLongClick?.let { longAction ->
                {
                    if (haptic) {
                        runCatching { haptics.performHapticFeedback(HapticFeedbackType.LongPress) }
                    }
                    longAction()
                }
            },
            onClick = {
                if (haptic) {
                    runCatching { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
                }
                onClick()
            }
        )
}

/**
 * Ultra-realistic multi-layer iOS-inspired smoky Liquid Glass optical overlay:
 * 1. Curved upper Fresnel crown reflection (warm pearl-white to champagne)
 * 2. Concentrated top specular meniscus arc
 * 3. Subtle lower rim specular lip
 * 4. Warm brown / amber corner refraction caustics inside curved glass bevels
 * 5. Internal smoky charcoal-espresso lens depth shading
 * 6. Soft bottom bounce caustic
 * 7. Dual-stroke bevel border: crisp low-opacity white outer edge + inner pearl/amber dispersion rim
 * Scales dynamically with ScoldColors.glassRefractionStrength.
 */
fun Modifier.liquidInnerSheen(
    cornerRadius: Dp = 22.dp,
    topAlpha: Float = 0.15f,
    isLight: Boolean = false
): Modifier = this.drawWithContent {
    drawContent()
    val strength = ScoldColors.glassRefractionStrength.coerceIn(0.3f, 1.5f)
    val r = cornerRadius.toPx().coerceAtMost(minOf(size.width, size.height) / 2f)
    val strokePx = (1.1.dp.toPx() * (0.76f + 0.26f * strength))
    val pearl = ScoldColors.GlassPearlHighlight
    val amber = ScoldColors.GlassAmberRim

    // 1. Curved upper Fresnel crown reflection (warm pearl-white wash)
    val crownAlpha = ((if (isLight) topAlpha * 2.5f else topAlpha * 1.25f) * strength).coerceAtMost(0.66f)
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                pearl.copy(alpha = crownAlpha),
                pearl.copy(alpha = crownAlpha * 0.34f),
                amber.copy(alpha = crownAlpha * 0.08f),
                Color.Transparent
            ),
            startY = 0f,
            endY = (size.height * 0.44f).coerceAtLeast(14f)
        ),
        cornerRadius = CornerRadius(r, r),
        size = Size(size.width, (size.height * 0.48f).coerceAtLeast(1f))
    )

    // 2. Concentrated top specular meniscus highlight arc
    val arcInset = (r * 0.42f).coerceAtLeast(6f)
    if (size.width > arcInset * 2.2f && size.height > 14f) {
        val meniscusAlpha = ((if (isLight) 0.78f else 0.50f) * strength).coerceAtMost(0.90f)
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    pearl.copy(alpha = meniscusAlpha * 0.75f),
                    pearl.copy(alpha = meniscusAlpha),
                    amber.copy(alpha = meniscusAlpha * 0.62f),
                    Color.Transparent
                ),
                startX = arcInset,
                endX = size.width - arcInset
            ),
            start = Offset(arcInset, strokePx * 0.85f),
            end = Offset(size.width - arcInset, strokePx * 0.85f),
            strokeWidth = 1.05.dp.toPx()
        )
    }

    // 3. Subtle warm amber/espresso corner refraction caustics inside thick smoky glass bevels
    if (!isLight && size.width > 24f && size.height > 20f) {
        val cornerGlow = (0.14f * strength).coerceAtMost(0.24f)
        drawRoundRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    amber.copy(alpha = cornerGlow * 0.85f),
                    ScoldColors.GlassWarmTint.copy(alpha = cornerGlow * 0.55f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.14f, size.height * 0.92f),
                radius = maxOf(size.width * 0.48f, size.height * 0.85f)
            ),
            cornerRadius = CornerRadius(r, r)
        )
        drawRoundRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    amber.copy(alpha = cornerGlow * 0.68f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.88f, size.height * 0.18f),
                radius = maxOf(size.width * 0.42f, size.height * 0.72f)
            ),
            cornerRadius = CornerRadius(r, r)
        )
    }

    // 4. Internal thick-glass smoky charcoal-espresso depth shading near midsection
    if (!isLight) {
        val depthAlpha = (0.16f * strength).coerceAtMost(0.26f)
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    ScoldColors.GlassShadowColor.copy(alpha = depthAlpha),
                    Color.Transparent
                ),
                startY = size.height * 0.30f,
                endY = size.height * 0.78f
            ),
            cornerRadius = CornerRadius(r, r),
            topLeft = Offset(0f, size.height * 0.30f),
            size = Size(size.width, (size.height * 0.48f).coerceAtLeast(1f))
        )
    }

    // 5. Soft internal bottom bounce caustic
    val bounceAlpha = ((if (isLight) 0.28f else 0.14f) * strength).coerceAtMost(0.44f)
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                amber.copy(alpha = bounceAlpha * 0.35f),
                pearl.copy(alpha = bounceAlpha)
            ),
            startY = (size.height * 0.56f),
            endY = size.height
        ),
        cornerRadius = CornerRadius(r, r),
        topLeft = Offset(0f, (size.height * 0.52f).coerceAtLeast(0f)),
        size = Size(size.width, (size.height * 0.48f).coerceAtLeast(1f))
    )

    // 6. Delicate lower lip specular reflection line
    if (size.width > arcInset * 2.8f && size.height > 26f) {
        val lipAlpha = ((if (isLight) 0.40f else 0.22f) * strength).coerceAtMost(0.48f)
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    amber.copy(alpha = lipAlpha * 0.65f),
                    pearl.copy(alpha = lipAlpha),
                    Color.Transparent
                ),
                startX = arcInset * 1.15f,
                endX = size.width - arcInset * 1.15f
            ),
            start = Offset(arcInset * 1.15f, size.height - strokePx * 0.9f),
            end = Offset(size.width - arcInset * 1.15f, size.height - strokePx * 0.9f),
            strokeWidth = 0.75.dp.toPx()
        )
    }

    // 7. Inner soft highlight ring just inside the bevel for real thick-glass layering
    val innerInset = strokePx * 1.45f
    if (size.width > innerInset * 3f && size.height > innerInset * 3f) {
        val innerAlpha = ((if (isLight) 0.24f else 0.11f) * strength).coerceAtMost(0.28f)
        val innerR = (r - innerInset).coerceAtLeast(1f)
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(
                    pearl.copy(alpha = innerAlpha),
                    Color.Transparent,
                    amber.copy(alpha = innerAlpha * 0.48f)
                )
            ),
            cornerRadius = CornerRadius(innerR, innerR),
            topLeft = Offset(innerInset, innerInset),
            size = Size(
                (size.width - innerInset * 2f).coerceAtLeast(1f),
                (size.height - innerInset * 2f).coerceAtLeast(1f)
            ),
            style = Stroke(width = 0.65.dp.toPx())
        )
    }

    // 8. Sharp outer glass bevel border with warm pearl-white & amber/champagne optical dispersion
    val rimWhite = ((if (isLight) 0.84f else 0.46f) * strength).coerceAtMost(0.92f)
    val rimAmber = (0.24f * strength).coerceAtMost(0.46f)
    val rimWarm = (0.16f * strength).coerceAtMost(0.32f)
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                pearl.copy(alpha = rimWhite),
                amber.copy(alpha = rimAmber),
                Color.White.copy(alpha = rimWhite * 0.14f),
                amber.copy(alpha = rimWarm),
                pearl.copy(alpha = rimWhite * 0.52f)
            ),
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height)
        ),
        cornerRadius = CornerRadius(r, r),
        topLeft = Offset(strokePx / 2f, strokePx / 2f),
        size = Size((size.width - strokePx).coerceAtLeast(1f), (size.height - strokePx).coerceAtLeast(1f)),
        style = Stroke(width = strokePx)
    )
}

@Immutable
data class LiquidGlassSpec(
    val fillBrush: Brush,
    val borderBrush: Brush,
    val shadowElevation: Dp
)

@Composable
fun rememberGlassSpec(
    elevated: Boolean = false,
    accentTinted: Boolean = false,
    accentColor: Color = ScoldColors.Crimson
): LiquidGlassSpec {
    val isLight = ScoldColors.isLightMode
    val isAmoled = ScoldColors.isAmoledMode
    val isLightTone = ScoldColors.glassColorTone == "Light Translucent"
    val style = ScoldColors.surfaceStyle
    val gradOn = ScoldColors.gradientsEnabled
    val glowOn = ScoldColors.glowEnabled
    val sheenOn = ScoldColors.opticalSheenEnabled
    val glowAmt = ScoldColors.glowIntensity.coerceIn(0f, 2.0f)
    val baseSurface = if (elevated) ScoldColors.SurfaceElevated else ScoldColors.Surface
    val baseGlass = if (elevated) ScoldColors.GlassFillElevated else ScoldColors.GlassFill
    val borderColor = ScoldColors.Border
    val accentEnd = ScoldColors.AccentEnd
    val pearl = ScoldColors.GlassPearlHighlight
    val amber = ScoldColors.GlassAmberRim
    val warmTint = ScoldColors.GlassWarmTint
    val refraction = ScoldColors.glassRefractionStrength.coerceIn(0.3f, 1.5f)

    return remember(isLight, isAmoled, isLightTone, style, gradOn, glowOn, sheenOn, glowAmt, elevated, accentTinted, accentColor, baseSurface, baseGlass, borderColor, accentEnd, pearl, amber, warmTint, refraction) {
        val fill = when (style) {
            "Solid" -> when {
                accentTinted -> {
                    val c = accentColor.copy(alpha = if (isLight) 0.14f else 0.22f)
                    Brush.verticalGradient(listOf(c, c))
                }
                else -> Brush.verticalGradient(listOf(baseSurface, baseSurface))
            }
            "Soft Glass" -> when {
                accentTinted -> Brush.verticalGradient(
                    listOf(
                        accentColor.copy(alpha = if (isLight) 0.14f else 0.20f),
                        (if (isLight) Color(0xFFF6F7FB) else Color(0xFF1F232C)).copy(alpha = if (isLight) 0.86f else 0.72f)
                    )
                )
                isLight -> Brush.verticalGradient(
                    listOf(Color(0xE6FFFFFF), Color(0xD8EEF2F8))
                )
                isAmoled -> Brush.verticalGradient(
                    listOf(Color(0x38FFFFFF), Color(0x1CFFFFFF))
                )
                else -> Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = if (elevated) 0.18f else 0.13f),
                        Color(0xFFE2E8F0).copy(alpha = if (elevated) 0.10f else 0.06f)
                    )
                )
            }
            "Smoky Glass" -> when {
                accentTinted -> Brush.verticalGradient(
                    listOf(
                        accentColor.copy(alpha = if (isLight) 0.16f else 0.22f),
                        Color(if (isLight) 0xFFE6E9EF else 0xFF1D1F23).copy(alpha = 0.78f)
                    )
                )
                isLight -> Brush.verticalGradient(
                    listOf(Color(0xE8F4F6F9), Color(0xDCE8EBF0), Color(0xE2DFE3EA))
                )
                else -> Brush.verticalGradient(
                    listOf(
                        Color(if (elevated) 0xFF303339 else 0xFF282B30).copy(alpha = if (elevated) 0.88f else 0.80f),
                        Color(if (elevated) 0xFF202227 else 0xFF1D1F23).copy(alpha = if (elevated) 0.90f else 0.84f),
                        Color(if (elevated) 0xFF17191D else 0xFF16171A).copy(alpha = if (elevated) 0.92f else 0.88f)
                    )
                )
            }
            "Frosted Glass" -> when {
                accentTinted -> if (gradOn) {
                    Brush.verticalGradient(
                        listOf(
                            accentColor.copy(alpha = if (isLight) 0.18f else 0.24f),
                            accentEnd.copy(alpha = if (isLight) 0.10f else 0.16f)
                        )
                    )
                } else {
                    val c = accentColor.copy(alpha = if (isLight) 0.16f else 0.20f)
                    Brush.verticalGradient(listOf(c, c))
                }
                isAmoled && !isLightTone -> {
                    val top = if (elevated) Color(0xF5050507) else Color(0xF0000000)
                    Brush.verticalGradient(listOf(top, Color(0xF0000000)))
                }
                isLightTone && !isLight -> {
                    Brush.verticalGradient(listOf(Color(0x42FFFFFF), Color(0x2AE8EEF6)))
                }
                else -> {
                    val top = baseSurface.copy(alpha = if (elevated) 0.94f else 0.88f)
                    val bot = if (gradOn) baseGlass.copy(alpha = if (elevated) 0.90f else 0.84f) else top
                    Brush.verticalGradient(listOf(top, bot))
                }
            }
            else -> when { // Liquid Glass — adapts cleanly to AMOLED, Dark Translucent, Light Translucent, and all glass tones
                accentTinted -> if (gradOn) {
                    Brush.linearGradient(
                        listOf(
                            accentColor.copy(alpha = if (isLight) 0.20f else 0.26f),
                            (if (isAmoled) Color.Black else warmTint).copy(alpha = if (isLight) 0.08f else 0.24f),
                            accentEnd.copy(alpha = if (isLight) 0.10f else 0.14f)
                        )
                    )
                } else {
                    val c = accentColor.copy(alpha = if (isLight) 0.16f else 0.22f)
                    Brush.verticalGradient(listOf(c, c))
                }
                isLightTone && !isLight -> {
                    // Airy frosted milky-white translucent glass overlay keeping white text readable
                    val top = Color(if (elevated) 0x45FFFFFF else 0x33FFFFFF)
                    val bot = if (gradOn) Color(if (elevated) 0x26E6EDF7 else 0x1CDCE5F2) else top
                    Brush.verticalGradient(listOf(top, bot))
                }
                isAmoled -> {
                    // Pure OLED pitch-black translucent glass surface
                    val top = if (elevated) Color(0xE0060608) else Color(0xD4000000)
                    val bot = if (gradOn && elevated) Color(0xEB000000) else Color(0xE6000000)
                    Brush.verticalGradient(listOf(top, bot))
                }
                isLight -> {
                    val top = baseGlass.copy(alpha = if (elevated) 0.88f else 0.80f)
                    val mid = if (gradOn) ScoldColors.Surface.copy(alpha = if (elevated) 0.78f else 0.68f) else top
                    val bot = if (gradOn) amber.copy(alpha = if (elevated) 0.12f else 0.08f) else top
                    Brush.verticalGradient(listOf(top, mid, bot))
                }
                else -> {
                    val top = baseGlass.copy(alpha = if (elevated) 0.82f else 0.72f)
                    val mid = if (gradOn) ScoldColors.Background.copy(alpha = if (elevated) 0.70f else 0.60f) else top
                    val bot = if (gradOn) warmTint.copy(alpha = if (elevated) 0.56f else 0.44f) else top
                    Brush.verticalGradient(listOf(top, mid, bot))
                }
            }
        }
        val border = when (style) {
            "Solid" -> when {
                accentTinted -> Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.75f), accentColor.copy(alpha = 0.75f)))
                else -> Brush.verticalGradient(listOf(borderColor, borderColor))
            }
            "Soft Glass" -> if (isLight) {
                Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.92f), Color(0xFF94A3B8).copy(alpha = 0.22f)))
            } else {
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = if (elevated) 0.34f else 0.24f),
                        Color.White.copy(alpha = 0.08f)
                    )
                )
            }
            "Smoky Glass" -> if (isLight) {
                Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.96f), Color.Black.copy(alpha = 0.14f)))
            } else {
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = if (elevated) 0.44f else 0.36f),
                        Color.White.copy(alpha = 0.16f),
                        Color.White.copy(alpha = 0.24f),
                        Color.White.copy(alpha = 0.13f),
                        Color.White.copy(alpha = if (elevated) 0.36f else 0.28f)
                    )
                )
            }
            "Frosted Glass" -> when {
                accentTinted -> if (gradOn) {
                    Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.65f), accentEnd.copy(alpha = 0.40f)))
                } else {
                    Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.55f), accentColor.copy(alpha = 0.55f)))
                }
                else -> if (gradOn) {
                    Brush.verticalGradient(listOf(pearl.copy(alpha = if (isLight) 0.88f else 0.22f), borderColor))
                } else {
                    Brush.verticalGradient(listOf(borderColor, borderColor))
                }
            }
            else -> when { // Liquid Glass — low-opacity white & warm amber optical rim
                accentTinted -> if (gradOn) {
                    Brush.linearGradient(
                        listOf(
                            accentColor.copy(alpha = (0.74f * refraction).coerceAtMost(0.95f)),
                            pearl.copy(alpha = (0.34f * refraction).coerceAtMost(0.66f)),
                            amber.copy(alpha = (0.28f * refraction).coerceAtMost(0.54f)),
                            accentEnd.copy(alpha = (0.42f * refraction).coerceAtMost(0.70f))
                        )
                    )
                } else {
                    Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.65f), accentColor.copy(alpha = 0.65f)))
                }
                isLight -> if (gradOn) {
                    Brush.linearGradient(
                        listOf(
                            pearl.copy(alpha = (0.96f * refraction).coerceAtMost(1f)),
                            amber.copy(alpha = (0.34f * refraction).coerceAtMost(0.62f)),
                            borderColor,
                            pearl.copy(alpha = (0.68f * refraction).coerceAtMost(0.92f))
                        )
                    )
                } else {
                    Brush.verticalGradient(listOf(borderColor, borderColor))
                }
                else -> if (gradOn) {
                    Brush.linearGradient(
                        listOf(
                            pearl.copy(alpha = ((if (elevated) 0.42f else 0.30f) * refraction).coerceAtMost(0.84f)),
                            amber.copy(alpha = ((if (elevated) 0.22f else 0.14f) * refraction).coerceAtMost(0.42f)),
                            Color.White.copy(alpha = 0.08f),
                            amber.copy(alpha = ((if (elevated) 0.18f else 0.12f) * refraction).coerceAtMost(0.36f)),
                            pearl.copy(alpha = ((if (elevated) 0.28f else 0.18f) * refraction).coerceAtMost(0.54f))
                        )
                    )
                } else {
                    Brush.verticalGradient(listOf(borderColor, borderColor))
                }
            }
        }
        LiquidGlassSpec(
            fillBrush = fill,
            borderBrush = border,
            shadowElevation = when (style) {
                "Solid" -> if (elevated) 4.dp else 1.dp
                "Soft Glass" -> if (elevated) 14.dp else 6.dp
                "Smoky Glass" -> if (elevated) 20.dp else 10.dp
                "Frosted Glass" -> if (elevated) 10.dp else 4.dp
                else -> if (elevated) 18.dp else 8.dp
            }
        )
    }
}

/**
 * Multi-layer adaptive container transforming smoothly between Liquid Glass, Frosted Glass, and Solid,
 * and following Background Style, Theme Mode, Accent, and Gradients On/Off.
 */
@Composable
fun LiquidGlassPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    cornerRadiusForSheen: Dp = 24.dp,
    elevated: Boolean = false,
    accentTinted: Boolean = false,
    accentColor: Color = ScoldColors.Crimson,
    borderWidth: Dp = 0.9.dp,
    preferRefraction: Boolean = false,
    surfaceAlphaOverride: Float? = null,
    fallbackBorderBrush: Brush? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val spec = rememberGlassSpec(
        elevated = elevated,
        accentTinted = accentTinted,
        accentColor = accentColor
    )
    val finalMod = modifier.unifiedGlassSurface(
        shape = shape,
        cornerRadiusForSheen = cornerRadiusForSheen,
        elevated = elevated,
        accentTinted = accentTinted,
        accentColor = accentColor,
        preferRefraction = preferRefraction,
        surfaceAlphaOverride = surfaceAlphaOverride,
        borderWidth = borderWidth,
        fallbackFillBrush = spec.fillBrush,
        fallbackBorderBrush = fallbackBorderBrush ?: spec.borderBrush
    )
    Box(modifier = finalMod, content = content)
}

/**
 * Pill-shaped adaptive surface transforming smoothly between Liquid Glass, Frosted Glass, and Solid,
 * following Background Style and Gradients On/Off.
 */
@Composable
fun LiquidGlassPill(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    accentColor: Color = ScoldColors.Crimson,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val isLight = ScoldColors.isLightMode
    val style = ScoldColors.surfaceStyle
    val gradOn = ScoldColors.gradientsEnabled
    val surf = ScoldColors.SurfaceElevated
    val glass = ScoldColors.GlassFillElevated
    val borderCol = ScoldColors.Border
    val accentEnd = ScoldColors.AccentEnd
    val pearl = ScoldColors.GlassPearlHighlight
    val amber = ScoldColors.GlassAmberRim

    val fill = when (style) {
        "Solid" -> when {
            selected -> Brush.verticalGradient(listOf(accentColor, accentColor))
            else -> Brush.verticalGradient(listOf(surf, surf))
        }
        "Soft Glass" -> when {
            selected -> Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.28f), accentColor.copy(alpha = 0.16f)))
            isLight -> Brush.verticalGradient(listOf(Color(0xE6FFFFFF), Color(0xD8EDF1F7)))
            else -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.18f), Color(0xFFE2E8F0).copy(alpha = 0.08f)))
        }
        "Smoky Glass" -> when {
            selected -> Brush.verticalGradient(
                listOf(accentColor.copy(alpha = if (isLight) 0.30f else 0.38f), accentEnd.copy(alpha = if (isLight) 0.18f else 0.24f))
            )
            isLight -> Brush.verticalGradient(listOf(Color(0xE8F3F5F8), Color(0xDCE6E9EF)))
            else -> Brush.verticalGradient(
                listOf(Color(0xCC2A2D33), Color(0xD41B1D21))
            )
        }
        "Frosted Glass" -> when {
            selected -> if (gradOn) {
                Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.28f), accentEnd.copy(alpha = 0.20f)))
            } else {
                val c = accentColor.copy(alpha = 0.24f)
                Brush.verticalGradient(listOf(c, c))
            }
            else -> if (gradOn) {
                Brush.verticalGradient(listOf(surf.copy(alpha = 0.90f), ScoldColors.Surface.copy(alpha = 0.84f)))
            } else {
                val c = surf.copy(alpha = 0.88f)
                Brush.verticalGradient(listOf(c, c))
            }
        }
        else -> when {
            selected -> if (gradOn) {
                Brush.linearGradient(
                    listOf(
                        accentColor.copy(alpha = if (isLight) 0.22f else 0.24f),
                        ScoldColors.GlassFillElevated.copy(alpha = if (isLight) 0.38f else 0.42f),
                        accentEnd.copy(alpha = if (isLight) 0.14f else 0.18f)
                    )
                )
            } else {
                val c = accentColor.copy(alpha = if (isLight) 0.18f else 0.22f)
                Brush.verticalGradient(listOf(c, c))
            }
            else -> if (gradOn) {
                Brush.verticalGradient(
                    listOf(
                        glass.copy(alpha = if (isLight) 0.80f else 0.62f),
                        ScoldColors.GlassFill.copy(alpha = if (isLight) 0.66f else 0.48f),
                        ScoldColors.GlassWarmTint.copy(alpha = if (isLight) 0.08f else 0.24f)
                    )
                )
            } else {
                val c = glass.copy(alpha = if (isLight) 0.72f else 0.56f)
                Brush.verticalGradient(listOf(c, c))
            }
        }
    }
    val border = when (style) {
        "Solid" -> if (selected) Brush.verticalGradient(listOf(accentColor, accentColor))
        else Brush.verticalGradient(listOf(borderCol, borderCol))
        "Soft Glass" -> if (isLight) {
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.92f), Color(0xFF94A3B8).copy(alpha = 0.22f)))
        } else {
            Brush.verticalGradient(listOf(Color.White.copy(alpha = if (selected) 0.46f else 0.30f), Color.White.copy(alpha = 0.10f)))
        }
        "Smoky Glass" -> if (isLight) {
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.95f), Color.Black.copy(alpha = 0.14f)))
        } else {
            Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = if (selected) 0.46f else 0.32f),
                    Color.White.copy(alpha = 0.14f),
                    accentColor.copy(alpha = if (selected) 0.40f else 0.10f)
                )
            )
        }
        "Frosted Glass" -> if (selected) {
            if (gradOn) Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.72f), accentEnd.copy(alpha = 0.48f)))
            else Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.66f), accentColor.copy(alpha = 0.66f)))
        } else Brush.verticalGradient(listOf(borderCol, borderCol))
        else -> if (selected) {
            if (gradOn) Brush.linearGradient(
                listOf(
                    pearl.copy(alpha = 0.68f),
                    accentColor.copy(alpha = 0.70f),
                    accentEnd.copy(alpha = 0.56f)
                )
            ) else Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.68f), accentColor.copy(alpha = 0.68f)))
        } else if (gradOn) {
            Brush.linearGradient(
                listOf(
                    pearl.copy(alpha = if (isLight) 0.92f else 0.38f),
                    amber.copy(alpha = if (isLight) 0.24f else 0.16f),
                    borderCol
                )
            )
        } else {
            Brush.verticalGradient(listOf(borderCol, borderCol))
        }
    }
    val pillAlphaOverride = when (style) {
        "Solid" -> 0.98f
        "Soft Glass" -> if (isLight) 0.68f else 0.42f
        "Smoky Glass" -> if (isLight) 0.74f else 0.58f
        "Frosted Glass" -> if (isLight) 0.78f else 0.66f
        else -> if (selected) {
            if (isLight) 0.36f else 0.28f
        } else {
            if (isLight) 0.60f else 0.44f
        }
    }
    val finalMod = modifier
        .unifiedGlassSurface(
            shape = CircleShape,
            cornerRadiusForSheen = 24.dp,
            elevated = selected,
            accentTinted = selected,
            accentColor = accentColor,
            preferRefraction = false,
            surfaceAlphaOverride = pillAlphaOverride,
            borderWidth = if (selected) 1.dp else 0.85.dp,
            fallbackFillBrush = fill,
            fallbackBorderBrush = border
        )
        .let { m ->
            if (onClick != null) m.liquidClickable(pressedScale = 0.94f, haptic = true, onClick = onClick) else m
        }
    Box(modifier = finalMod, contentAlignment = Alignment.Center, content = content)
}

/**
 * Dynamic ambient backdrop adapting to Background Style, Theme Mode, Surface Style,
 * and Gradients On/Off. Always honors ScoldColors.Background.
 * Uses real RenderEffect blur strictly on the background light orbs (never on foreground UI).
 */
@Composable
fun LiquidAtmosphereBackdrop(
    modifier: Modifier = Modifier,
    subtleOrbs: Boolean = true
) {
    val isLight = ScoldColors.isLightMode
    val isAmoled = ScoldColors.isAmoledMode
    val style = ScoldColors.surfaceStyle
    val bg = ScoldColors.Background
    val glowAmt = ScoldColors.glowIntensity.coerceIn(0f, 2.0f)
    val showOrbs = ScoldColors.glowEnabled && glowAmt > 0.02f && style != "Solid" && (subtleOrbs || isLight) && !(isAmoled && glowAmt < 0.25f)

    if (!showOrbs) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(bg)
        )
        return
    }

    val orbScale = (if (style == "Frosted Glass") 0.52f else 1.0f) * glowAmt * (if (isAmoled) 0.32f else 1.0f)
    val spread = ScoldColors.glowSpread.coerceIn(0.4f, 2.2f)
    val refraction = ScoldColors.glassRefractionStrength.coerceIn(0.3f, 1.5f)
    val opticalSheen = style == "Liquid Glass" && ScoldColors.opticalSheenEnabled && !isAmoled
    val warmOrb = ScoldColors.ThemeOrbA.copy(alpha = ((if (isLight) 0.14f else 0.18f) * orbScale * refraction).coerceAtMost(0.45f))
    val espressoOrb = ScoldColors.ThemeOrbB.copy(alpha = ((if (isLight) 0.12f else 0.30f) * orbScale * refraction).coerceAtMost(0.55f))
    val orbAccent = ScoldColors.Crimson.copy(alpha = ((if (isLight) 0.10f else 0.14f) * orbScale * refraction).coerceAtMost(0.36f))
    val causticAlpha = ((if (isLight) 0.12f else 0.055f) * refraction * glowAmt.coerceAtMost(1.4f)).coerceAtMost(0.18f)
    val gradStyle = ScoldColors.gradientStyle
    val amberRim = ScoldColors.GlassAmberRim
    val pearlHighlight = ScoldColors.GlassPearlHighlight

    // Zero-overhead cached soft radial gradients look identical to blurred ambient orbs
    // without running full-screen RenderEffect Gaussian blur passes at 60-120fps.
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bg)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val x1 = w * 0.20f
                val y1 = h * 0.11f
                val r1 = w * 0.88f * spread
                val brush1 = Brush.radialGradient(
                    0.0f to warmOrb,
                    0.45f to espressoOrb.copy(alpha = espressoOrb.alpha * 0.50f),
                    0.78f to warmOrb.copy(alpha = warmOrb.alpha * 0.12f),
                    1.0f to Color.Transparent,
                    center = Offset(x1, y1),
                    radius = r1
                )

                val x2 = w * 0.81f
                val y2 = h * 0.51f
                val r2 = w * 0.82f * spread
                val brush2 = Brush.radialGradient(
                    0.0f to espressoOrb,
                    0.45f to warmOrb.copy(alpha = warmOrb.alpha * 0.42f),
                    0.78f to espressoOrb.copy(alpha = espressoOrb.alpha * 0.10f),
                    1.0f to Color.Transparent,
                    center = Offset(x2, y2),
                    radius = r2
                )

                val x3 = w * 0.40f
                val y3 = h * 0.92f
                val r3 = w * 0.76f * spread
                val brush3 = Brush.radialGradient(
                    0.0f to orbAccent,
                    0.48f to warmOrb.copy(alpha = warmOrb.alpha * 0.34f),
                    0.80f to orbAccent.copy(alpha = orbAccent.alpha * 0.10f),
                    1.0f to Color.Transparent,
                    center = Offset(x3, y3),
                    radius = r3
                )

                val causticBrush = if (opticalSheen) {
                    ScoldColors.buildGradientBrush(
                        colors = listOf(
                            Color.Transparent,
                            amberRim.copy(alpha = causticAlpha),
                            pearlHighlight.copy(alpha = causticAlpha * 0.72f),
                            Color.Transparent
                        ),
                        style = gradStyle
                    )
                } else null

                onDrawBehind {
                    drawCircle(brush = brush1, radius = r1, center = Offset(x1, y1))
                    drawCircle(brush = brush2, radius = r2, center = Offset(x2, y2))
                    drawCircle(brush = brush3, radius = r3, center = Offset(x3, y3))
                    if (causticBrush != null) {
                        drawRect(brush = causticBrush)
                    }
                }
            }
    )
}

/**
 * Reusable Liquid Glass dimmed backdrop for floating dialogs & pickers.
 */
@OptIn(dev.chrisbanes.haze.ExperimentalHazeApi::class)
@Composable
fun LiquidModalBackdrop(
    onDismiss: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    val cfg = LocalLiquidGlassConfig.current
    val hazeState = LocalHazeState.current
    val isLight = cfg.isLightGlass
    val scrimColor = if (isLight) Color(0x520E121B) else Color(0x9E000000)
    val baseMod = if (hazeState != null && cfg.canHardwareBlur) {
        val blurDp = (cfg.effectiveBlurRadiusDp * 0.68f).coerceIn(6f, 20f).dp
        val style = HazeStyle(
            backgroundColor = Color.Transparent,
            tints = listOf(HazeTint(scrimColor)),
            blurRadius = blurDp,
            fallbackTint = HazeTint(scrimColor)
        )
        Modifier
            .fillMaxSize()
            .hazeEffect(state = hazeState, style = style) {
                blurEnabled = true
                blurRadius = blurDp
                inputScale = HazeInputScale.Fixed(cfg.profile.hazeScale.coerceIn(0.35f, 0.75f))
            }
    } else {
        Modifier
            .fillMaxSize()
            .background(if (isLight) Color(0x660E121B) else Color(0xB3000000))
    }
    Box(
        modifier = baseMod.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onDismiss
        ),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/**
 * Convenience modifier that applies the ultra-realistic optical Liquid Glass sheen ONLY when
 * Surface Style is "Liquid Glass" and Optical Sheen is enabled.
 */
fun Modifier.adaptiveGlassSheen(
    cornerRadius: Dp = 22.dp,
    topAlpha: Float = 0.16f,
    isLight: Boolean = ScoldColors.isLightMode
): Modifier = if (ScoldColors.surfaceStyle == "Liquid Glass" && ScoldColors.opticalSheenEnabled) {
    this.liquidInnerSheen(cornerRadius = cornerRadius, topAlpha = topAlpha, isLight = isLight)
} else {
    this
}

/**
 * Global depth shadow modifier controlled by Appearance -> Shadows toggle.
 * Scales smoothly with glowSpread and adapts to Dark/Light/AMOLED modes.
 */
fun Modifier.adaptiveShadow(
    elevation: Dp = 10.dp,
    shape: Shape = RoundedCornerShape(18.dp),
    ambientAlpha: Float = 0.58f,
    spotAlpha: Float = 0.74f,
    clip: Boolean = false
): Modifier = if (ScoldColors.shadowsEnabled) {
    val spread = ScoldColors.glowSpread.coerceIn(0.4f, 2.2f)
    val scaledElev = (elevation.value * (0.72f + 0.28f * spread)).coerceIn(2f, 36f).dp
    val lightFactor = if (ScoldColors.isLightMode) 0.42f else 1.0f
    this.shadow(
        elevation = scaledElev,
        shape = shape,
        clip = clip,
        ambientColor = ScoldColors.GlassShadowColor.copy(alpha = (ambientAlpha * lightFactor).coerceIn(0f, 0.95f)),
        spotColor = Color.Black.copy(alpha = (spotAlpha * lightFactor).coerceIn(0f, 0.95f))
    )
} else {
    this
}
