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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.scold.app.ui.theme.ScoldColors

/**
 * Shared physics and motion constants inspired by iOS 26 Liquid Glass.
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
        dampingRatio = 0.62f,
        stiffness = 420f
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
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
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
 * Draws a subtle glossy inner top sheen & edge reflection reminiscent of iOS 26 Liquid Glass.
 */
fun Modifier.liquidInnerSheen(
    cornerRadius: Dp = 22.dp,
    topAlpha: Float = 0.14f,
    isLight: Boolean = false
): Modifier = this.drawWithContent {
    drawContent()
    val r = cornerRadius.toPx()
    val sheenColor = if (isLight) Color.White.copy(alpha = (topAlpha * 2.4f).coerceAtMost(0.55f))
    else Color.White.copy(alpha = topAlpha)
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(sheenColor, Color.Transparent),
            startY = 0f,
            endY = (size.height * 0.42f).coerceAtLeast(16f)
        ),
        cornerRadius = CornerRadius(r, r),
        size = Size(size.width, (size.height * 0.48f).coerceAtLeast(1f))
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
    val style = ScoldColors.surfaceStyle
    return remember(isLight, style, elevated, accentTinted, accentColor) {
        val fill = when (style) {
            "Solid" -> when {
                accentTinted -> Brush.verticalGradient(
                    listOf(
                        accentColor.copy(alpha = if (isLight) 0.14f else 0.22f),
                        accentColor.copy(alpha = if (isLight) 0.14f else 0.22f)
                    )
                )
                elevated && isLight -> Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFFFFFFF)))
                elevated -> Brush.verticalGradient(listOf(Color(0xFF1A1D24), Color(0xFF1A1D24)))
                isLight -> Brush.verticalGradient(listOf(Color(0xFFF6F8FC), Color(0xFFF6F8FC)))
                else -> Brush.verticalGradient(listOf(Color(0xFF121419), Color(0xFF121419)))
            }
            "Frosted Glass" -> when {
                accentTinted -> Brush.verticalGradient(
                    listOf(
                        accentColor.copy(alpha = if (isLight) 0.18f else 0.24f),
                        accentColor.copy(alpha = if (isLight) 0.16f else 0.20f)
                    )
                )
                elevated && isLight -> Brush.verticalGradient(listOf(Color(0xEEFAFBFD), Color(0xE6EEF2F8)))
                elevated -> Brush.verticalGradient(listOf(Color(0xEA222630), Color(0xE61C2029)))
                isLight -> Brush.verticalGradient(listOf(Color(0xE0F5F7FC), Color(0xDAEBF0F8)))
                else -> Brush.verticalGradient(listOf(Color(0xDD1A1E28), Color(0xD6161922)))
            }
            else -> when { // Liquid Glass
                accentTinted -> Brush.linearGradient(
                    listOf(
                        accentColor.copy(alpha = if (isLight) 0.18f else 0.26f),
                        accentColor.copy(alpha = if (isLight) 0.08f else 0.10f)
                    )
                )
                elevated && isLight -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.88f), Color(0xD4F0F4FC)))
                elevated -> Brush.verticalGradient(listOf(Color(0xCC1B2232), Color(0xBA0F1420)))
                isLight -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.78f), Color(0xC2F3F6FC)))
                else -> Brush.verticalGradient(listOf(Color(0xAD171E2E), Color(0x960D121D)))
            }
        }
        val border = when (style) {
            "Solid" -> when {
                accentTinted -> Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.7f), accentColor.copy(alpha = 0.7f)))
                isLight -> Brush.verticalGradient(listOf(Color(0x1A0E121B), Color(0x1A0E121B)))
                else -> Brush.verticalGradient(listOf(Color(0xFF282C36), Color(0xFF282C36)))
            }
            "Frosted Glass" -> when {
                accentTinted -> Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.6f), accentColor.copy(alpha = 0.45f)))
                isLight -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.9f), Color(0x260E121B)))
                else -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.10f)))
            }
            else -> when { // Liquid Glass
                accentTinted -> Brush.linearGradient(
                    listOf(
                        accentColor.copy(alpha = 0.74f),
                        Color.White.copy(alpha = 0.28f),
                        accentColor.copy(alpha = 0.38f)
                    )
                )
                isLight -> Brush.verticalGradient(listOf(Color.White, Color(0x280E121B)))
                else -> Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = if (elevated) 0.32f else 0.24f),
                        Color.White.copy(alpha = 0.06f),
                        ScoldColors.AccentEnd.copy(alpha = if (elevated) 0.22f else 0.12f)
                    )
                )
            }
        }
        LiquidGlassSpec(
            fillBrush = fill,
            borderBrush = border,
            shadowElevation = when (style) {
                "Solid" -> if (elevated) 4.dp else 1.dp
                "Frosted Glass" -> if (elevated) 12.dp else 6.dp
                else -> if (elevated) 20.dp else 10.dp
            }
        )
    }
}

/**
 * Multi-layer adaptive container transforming smoothly between Liquid Glass, Frosted Glass, and Solid.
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
    content: @Composable BoxScope.() -> Unit
) {
    val spec = rememberGlassSpec(
        elevated = elevated,
        accentTinted = accentTinted,
        accentColor = accentColor
    )
    val showSheen = ScoldColors.surfaceStyle == "Liquid Glass"
    val base = modifier
        .clip(shape)
        .background(spec.fillBrush, shape)
        .border(borderWidth, spec.borderBrush, shape)
    val finalMod = if (showSheen) {
        base.liquidInnerSheen(
            cornerRadius = cornerRadiusForSheen,
            topAlpha = if (elevated) 0.14f else 0.09f,
            isLight = ScoldColors.isLightMode
        )
    } else base
    Box(modifier = finalMod, content = content)
}

/**
 * Pill-shaped adaptive surface transforming smoothly between Liquid Glass, Frosted Glass, and Solid.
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
    val fill = when (style) {
        "Solid" -> when {
            selected -> Brush.verticalGradient(listOf(accentColor, accentColor))
            isLight -> Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFFFFFFF)))
            else -> Brush.verticalGradient(listOf(Color(0xFF1A1D24), Color(0xFF1A1D24)))
        }
        "Frosted Glass" -> when {
            selected -> Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.28f), accentColor.copy(alpha = 0.24f)))
            isLight -> Brush.verticalGradient(listOf(Color(0xE8FFFFFF), Color(0xDCEEF2F9)))
            else -> Brush.verticalGradient(listOf(Color(0xD6222631), Color(0xCC1B1F29)))
        }
        else -> when {
            selected -> Brush.linearGradient(
                listOf(
                    accentColor.copy(alpha = if (isLight) 0.22f else 0.30f),
                    ScoldColors.AccentEnd.copy(alpha = if (isLight) 0.14f else 0.22f)
                )
            )
            isLight -> Brush.verticalGradient(listOf(Color(0xD9FFFFFF), Color(0xC2F1F5FC)))
            else -> Brush.verticalGradient(listOf(Color(0x991C2434), Color(0x80121824)))
        }
    }
    val border = when (style) {
        "Solid" -> when {
            selected -> Brush.verticalGradient(listOf(accentColor, accentColor))
            isLight -> Brush.verticalGradient(listOf(Color(0x1F0E121B), Color(0x1F0E121B)))
            else -> Brush.verticalGradient(listOf(Color(0xFF2D323E), Color(0xFF2D323E)))
        }
        "Frosted Glass" -> when {
            selected -> Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.65f), accentColor.copy(alpha = 0.45f)))
            isLight -> Brush.verticalGradient(listOf(Color.White, Color(0x220E121B)))
            else -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.10f)))
        }
        else -> when {
            selected -> Brush.linearGradient(listOf(Color.White.copy(alpha = 0.48f), accentColor.copy(alpha = 0.72f)))
            isLight -> Brush.verticalGradient(listOf(Color.White, Color(0x220E121B)))
            else -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.26f), Color.White.copy(alpha = 0.08f)))
        }
    }
    val base = modifier
        .clip(CircleShape)
        .background(fill, CircleShape)
        .border(0.85.dp, border, CircleShape)
    val finalMod = if (onClick != null) {
        base.liquidClickable(pressedScale = 0.94f, haptic = true, onClick = onClick)
    } else base
    Box(modifier = finalMod, contentAlignment = Alignment.Center, content = content)
}

/**
 * Dynamic ambient backdrop adapting to Liquid Glass (drifting orbs), Frosted Glass (calm soft tint),
 * and Solid (clean flat canvas).
 */
@Composable
fun LiquidAtmosphereBackdrop(
    modifier: Modifier = Modifier,
    subtleOrbs: Boolean = true
) {
    val isLight = ScoldColors.isLightMode
    val style = ScoldColors.surfaceStyle
    if (style == "Solid" || (!subtleOrbs && !isLight)) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(if (!subtleOrbs && !isLight) Color(0xFF050507) else ScoldColors.Background)
        )
        return
    }
    val reducedMotion = rememberReducedMotion() || style == "Frosted Glass"
    val drift = if (!reducedMotion) {
        val transition = rememberInfiniteTransition(label = "ambient_drift")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 18_000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "drift_phase"
        )
        anim
    } else 0.35f

    val bg = ScoldColors.Background
    val orbScale = if (style == "Frosted Glass") 0.50f else 1.0f
    val orbA = ScoldColors.Crimson.copy(alpha = (if (isLight) 0.14f else 0.16f) * orbScale)
    val orbB = ScoldColors.AccentEnd.copy(alpha = (if (isLight) 0.11f else 0.14f) * orbScale)

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(bg)
    ) {
        val w = size.width
        val h = size.height
        val x1 = w * (0.15f + 0.18f * drift)
        val y1 = h * (0.08f + 0.06f * drift)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(orbA, Color.Transparent),
                center = Offset(x1, y1),
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = Offset(x1, y1)
        )
        val x2 = w * (0.88f - 0.16f * drift)
        val y2 = h * (0.58f - 0.09f * drift)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(orbB, Color.Transparent),
                center = Offset(x2, y2),
                radius = w * 0.68f
            ),
            radius = w * 0.68f,
            center = Offset(x2, y2)
        )
        val x3 = w * (0.35f + 0.12f * drift)
        val y3 = h * 0.94f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(orbA.copy(alpha = orbA.alpha * 0.55f), Color.Transparent),
                center = Offset(x3, y3),
                radius = w * 0.60f
            ),
            radius = w * 0.60f,
            center = Offset(x3, y3)
        )
    }
}

/**
 * Reusable Liquid Glass dimmed backdrop for floating dialogs & pickers.
 */
@Composable
fun LiquidModalBackdrop(
    onDismiss: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (ScoldColors.isLightMode) Color(0x660E121B) else Color(0xA6030509))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center,
        content = content
    )
}
