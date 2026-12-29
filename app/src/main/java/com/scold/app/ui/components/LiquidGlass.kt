package com.scold.app.ui.components

import android.content.Context
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.scold.app.ui.theme.ScoldColors
import kotlinx.coroutines.launch
import kotlin.math.abs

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
 * Scroll-safe elastic liquid stretch modifier for icons & small glass controls across all pages.
 * Observes pointer downs and drags without consuming events, so clickable(), combinedClickable(),
 * LazyColumn, LazyRow, and LazyVerticalGrid all keep working smoothly.
 * Stretching follows finger pull direction with volume-preserving squash-and-stretch and snaps
 * back with juicy liquid-mercury spring physics.
 */
fun Modifier.liquidStretchable(
    enabled: Boolean = true,
    maxShiftPx: Float = 16f,
    maxStretch: Float = 1.34f
): Modifier = composed {
    if (!enabled) return@composed this
    val reducedMotion = rememberReducedMotion()
    if (reducedMotion) return@composed this

    val scope = rememberCoroutineScope()
    val scaleXAnim = remember { Animatable(1f) }
    val scaleYAnim = remember { Animatable(1f) }
    val txAnim = remember { Animatable(0f) }
    val tyAnim = remember { Animatable(0f) }

    val bounceSpec = spring<Float>(dampingRatio = 0.42f, stiffness = 360f)

    this
        .graphicsLayer {
            scaleX = scaleXAnim.value
            scaleY = scaleYAnim.value
            translationX = txAnim.value
            translationY = tyAnim.value
        }
        .pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val startPos = down.position

                // Instant juicy press squash pulse
                scope.launch { scaleXAnim.animateTo(1.13f, spring(dampingRatio = 0.55f, stiffness = 620f)) }
                scope.launch { scaleYAnim.animateTo(0.89f, spring(dampingRatio = 0.55f, stiffness = 620f)) }

                val pointerId = down.id
                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                    if (!change.pressed) break

                    val dx = change.position.x - startPos.x
                    val dy = change.position.y - startPos.y
                    val adx = abs(dx)
                    val ady = abs(dy)

                    val shiftX = (dx * 0.22f).coerceIn(-maxShiftPx, maxShiftPx)
                    val shiftY = (dy * 0.22f).coerceIn(-maxShiftPx, maxShiftPx)

                    val fx = (adx / 110f).coerceIn(0f, 1f)
                    val fy = (ady / 110f).coerceIn(0f, 1f)

                    val targetSX = if (fx + fy < 0.05f) 1.13f else (1f + fx * (maxStretch - 1f) - fy * 0.14f).coerceIn(0.82f, maxStretch)
                    val targetSY = if (fx + fy < 0.05f) 0.89f else (1f + fy * (maxStretch - 1f) - fx * 0.14f).coerceIn(0.82f, maxStretch)

                    scope.launch {
                        txAnim.snapTo(shiftX)
                        tyAnim.snapTo(shiftY)
                        scaleXAnim.snapTo(targetSX)
                        scaleYAnim.snapTo(targetSY)
                    }
                }

                // Liquid mercury elastic snap-back
                scope.launch { txAnim.animateTo(0f, bounceSpec) }
                scope.launch { tyAnim.animateTo(0f, bounceSpec) }
                scope.launch { scaleXAnim.animateTo(1f, bounceSpec) }
                scope.launch { scaleYAnim.animateTo(1f, bounceSpec) }
            }
        }
}

/**
 * Ultra-realistic 5-layer Liquid Glass optical overlay:
 * 1. Curved upper Fresnel crown reflection
 * 2. Crisp concentrated top specular meniscus arc
 * 3. Subtle lower internal glass depth shading
 * 4. Soft internal bottom bounce caustic
 * 5. Sharp bevel border with opposing-corner cyan/violet micro chromatic dispersion rim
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
    val strokePx = (1.15.dp.toPx() * (0.78f + 0.28f * strength))

    // 1. Curved upper Fresnel crown reflection
    val crownAlpha = ((if (isLight) topAlpha * 2.6f else topAlpha * 1.15f) * strength).coerceAtMost(0.68f)
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = crownAlpha),
                Color.White.copy(alpha = crownAlpha * 0.30f),
                Color.Transparent
            ),
            startY = 0f,
            endY = (size.height * 0.42f).coerceAtLeast(16f)
        ),
        cornerRadius = CornerRadius(r, r),
        size = Size(size.width, (size.height * 0.48f).coerceAtLeast(1f))
    )

    // 2. Concentrated top specular meniscus highlight line
    val arcInset = (r * 0.45f).coerceAtLeast(6f)
    if (size.width > arcInset * 2.4f && size.height > 14f) {
        val meniscusAlpha = ((if (isLight) 0.72f else 0.42f) * strength).coerceAtMost(0.85f)
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = meniscusAlpha),
                    Color.Transparent
                ),
                startX = arcInset,
                endX = size.width - arcInset
            ),
            start = Offset(arcInset, strokePx * 0.9f),
            end = Offset(size.width - arcInset, strokePx * 0.9f),
            strokeWidth = 1.05.dp.toPx()
        )
    }

    // 3. Subtle internal lens depth shadow near midsection for thick-glass volume
    if (!isLight) {
        val depthAlpha = (0.14f * strength).coerceAtMost(0.24f)
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = depthAlpha), Color.Transparent),
                startY = size.height * 0.35f,
                endY = size.height * 0.78f
            ),
            cornerRadius = CornerRadius(r, r),
            topLeft = Offset(0f, size.height * 0.35f),
            size = Size(size.width, (size.height * 0.44f).coerceAtLeast(1f))
        )
    }

    // 4. Soft internal bottom bounce caustic
    val bounceAlpha = ((if (isLight) 0.24f else 0.11f) * strength).coerceAtMost(0.42f)
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, Color.White.copy(alpha = bounceAlpha)),
            startY = (size.height * 0.58f),
            endY = size.height
        ),
        cornerRadius = CornerRadius(r, r),
        topLeft = Offset(0f, (size.height * 0.54f).coerceAtLeast(0f)),
        size = Size(size.width, (size.height * 0.46f).coerceAtLeast(1f))
    )

    // 5. Sharp curved glass bevel + opposing-corner cyan/violet micro chromatic dispersion rim
    val rimWhite = ((if (isLight) 0.80f else 0.44f) * strength).coerceAtMost(0.92f)
    val rimCyan = (0.24f * strength).coerceAtMost(0.46f)
    val rimAccent = (0.22f * strength).coerceAtMost(0.42f)
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = rimWhite),
                Color(0xFFC7E9FF).copy(alpha = rimCyan),
                Color.Transparent,
                Color(0xFFE7D0FF).copy(alpha = rimAccent * 0.75f),
                Color.White.copy(alpha = rimWhite * 0.54f)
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
    val style = ScoldColors.surfaceStyle
    val gradOn = ScoldColors.gradientsEnabled
    val baseSurface = if (elevated) ScoldColors.SurfaceElevated else ScoldColors.Surface
    val baseGlass = if (elevated) ScoldColors.GlassFillElevated else ScoldColors.GlassFill
    val borderColor = ScoldColors.Border
    val accentEnd = ScoldColors.AccentEnd
    val refraction = ScoldColors.glassRefractionStrength.coerceIn(0.3f, 1.5f)

    return remember(isLight, style, gradOn, elevated, accentTinted, accentColor, baseSurface, baseGlass, borderColor, accentEnd, refraction) {
        val fill = when (style) {
            "Solid" -> when {
                accentTinted -> {
                    val c = accentColor.copy(alpha = if (isLight) 0.14f else 0.22f)
                    Brush.verticalGradient(listOf(c, c))
                }
                else -> Brush.verticalGradient(listOf(baseSurface, baseSurface))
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
                else -> {
                    val top = baseSurface.copy(alpha = if (elevated) 0.94f else 0.88f)
                    val bot = if (gradOn) baseGlass.copy(alpha = if (elevated) 0.90f else 0.84f) else top
                    Brush.verticalGradient(listOf(top, bot))
                }
            }
            else -> when { // Liquid Glass
                accentTinted -> if (gradOn) {
                    Brush.linearGradient(
                        listOf(
                            accentColor.copy(alpha = if (isLight) 0.18f else 0.26f),
                            accentEnd.copy(alpha = if (isLight) 0.08f else 0.12f)
                        )
                    )
                } else {
                    val c = accentColor.copy(alpha = if (isLight) 0.16f else 0.22f)
                    Brush.verticalGradient(listOf(c, c))
                }
                else -> {
                    val top = baseGlass.copy(alpha = if (elevated) 0.82f else 0.72f)
                    val bot = if (gradOn) ScoldColors.Background.copy(alpha = if (elevated) 0.72f else 0.62f) else top
                    Brush.verticalGradient(listOf(top, bot))
                }
            }
        }
        val border = when (style) {
            "Solid" -> when {
                accentTinted -> Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.75f), accentColor.copy(alpha = 0.75f)))
                else -> Brush.verticalGradient(listOf(borderColor, borderColor))
            }
            "Frosted Glass" -> when {
                accentTinted -> if (gradOn) {
                    Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.65f), accentEnd.copy(alpha = 0.40f)))
                } else {
                    Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.55f), accentColor.copy(alpha = 0.55f)))
                }
                else -> if (gradOn) {
                    Brush.verticalGradient(listOf(Color.White.copy(alpha = if (isLight) 0.85f else 0.18f), borderColor))
                } else {
                    Brush.verticalGradient(listOf(borderColor, borderColor))
                }
            }
            else -> when { // Liquid Glass
                accentTinted -> if (gradOn) {
                    Brush.linearGradient(
                        listOf(
                            accentColor.copy(alpha = (0.74f * refraction).coerceAtMost(0.95f)),
                            Color.White.copy(alpha = (0.28f * refraction).coerceAtMost(0.60f)),
                            accentEnd.copy(alpha = (0.42f * refraction).coerceAtMost(0.70f))
                        )
                    )
                } else {
                    Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.65f), accentColor.copy(alpha = 0.65f)))
                }
                isLight -> if (gradOn) {
                    Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = (0.95f * refraction).coerceAtMost(1f)),
                            Color(0xFFCDE9FF).copy(alpha = (0.45f * refraction).coerceAtMost(0.75f)),
                            borderColor
                        )
                    )
                } else {
                    Brush.verticalGradient(listOf(borderColor, borderColor))
                }
                else -> if (gradOn) {
                    Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = ((if (elevated) 0.36f else 0.25f) * refraction).coerceAtMost(0.82f)),
                            Color(0xFFC7E6FF).copy(alpha = (0.14f * refraction).coerceAtMost(0.32f)),
                            Color.White.copy(alpha = 0.06f),
                            accentEnd.copy(alpha = ((if (elevated) 0.26f else 0.15f) * refraction).coerceAtMost(0.52f))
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
                "Frosted Glass" -> if (elevated) 12.dp else 6.dp
                else -> if (elevated) 20.dp else 10.dp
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
    content: @Composable BoxScope.() -> Unit
) {
    val spec = rememberGlassSpec(
        elevated = elevated,
        accentTinted = accentTinted,
        accentColor = accentColor
    )
    val showSheen = ScoldColors.surfaceStyle == "Liquid Glass" && ScoldColors.gradientsEnabled
    val base = modifier
        .clip(shape)
        .background(spec.fillBrush, shape)
        .border(borderWidth, spec.borderBrush, shape)
    val finalMod = if (showSheen) {
        base.liquidInnerSheen(
            cornerRadius = cornerRadiusForSheen,
            topAlpha = if (elevated) 0.19f else 0.13f,
            isLight = ScoldColors.isLightMode
        )
    } else base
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

    val fill = when (style) {
        "Solid" -> when {
            selected -> Brush.verticalGradient(listOf(accentColor, accentColor))
            else -> Brush.verticalGradient(listOf(surf, surf))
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
                        accentColor.copy(alpha = if (isLight) 0.22f else 0.30f),
                        accentEnd.copy(alpha = if (isLight) 0.14f else 0.22f)
                    )
                )
            } else {
                val c = accentColor.copy(alpha = if (isLight) 0.20f else 0.28f)
                Brush.verticalGradient(listOf(c, c))
            }
            else -> if (gradOn) {
                Brush.verticalGradient(listOf(glass.copy(alpha = 0.78f), ScoldColors.GlassFill.copy(alpha = 0.62f)))
            } else {
                val c = glass.copy(alpha = 0.72f)
                Brush.verticalGradient(listOf(c, c))
            }
        }
    }
    val border = when (style) {
        "Solid" -> if (selected) Brush.verticalGradient(listOf(accentColor, accentColor))
        else Brush.verticalGradient(listOf(borderCol, borderCol))
        "Frosted Glass" -> if (selected) {
            if (gradOn) Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.65f), accentEnd.copy(alpha = 0.45f)))
            else Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.6f), accentColor.copy(alpha = 0.6f)))
        } else Brush.verticalGradient(listOf(borderCol, borderCol))
        else -> if (selected) {
            if (gradOn) Brush.linearGradient(listOf(Color.White.copy(alpha = 0.56f), accentColor.copy(alpha = 0.78f)))
            else Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.7f), accentColor.copy(alpha = 0.7f)))
        } else if (gradOn) {
            Brush.verticalGradient(listOf(Color.White.copy(alpha = if (isLight) 0.92f else 0.30f), borderCol))
        } else {
            Brush.verticalGradient(listOf(borderCol, borderCol))
        }
    }
    val showSheen = style == "Liquid Glass" && gradOn
    val base = modifier
        .clip(CircleShape)
        .background(fill, CircleShape)
        .border(0.85.dp, border, CircleShape)
        .let { if (showSheen) it.liquidInnerSheen(cornerRadius = 24.dp, topAlpha = if (selected) 0.22f else 0.14f, isLight = isLight) else it }
    val finalMod = if (onClick != null) {
        base.liquidClickable(pressedScale = 0.94f, haptic = true, onClick = onClick)
    } else base
    Box(modifier = finalMod, contentAlignment = Alignment.Center, content = content)
}

/**
 * Dynamic ambient backdrop adapting to Background Style, Theme Mode, Surface Style,
 * and Gradients On/Off. Always honors ScoldColors.Background.
 */
@Composable
fun LiquidAtmosphereBackdrop(
    modifier: Modifier = Modifier,
    subtleOrbs: Boolean = true
) {
    val isLight = ScoldColors.isLightMode
    val style = ScoldColors.surfaceStyle
    val bg = ScoldColors.Background
    val showOrbs = ScoldColors.gradientsEnabled && style != "Solid" && (subtleOrbs || isLight)

    if (!showOrbs) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(bg)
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

    val orbScale = if (style == "Frosted Glass") 0.50f else 1.0f
    val refraction = ScoldColors.glassRefractionStrength.coerceIn(0.3f, 1.5f)
    val orbA = ScoldColors.Crimson.copy(alpha = ((if (isLight) 0.14f else 0.18f) * orbScale * refraction).coerceAtMost(0.34f))
    val orbB = ScoldColors.AccentEnd.copy(alpha = ((if (isLight) 0.11f else 0.15f) * orbScale * refraction).coerceAtMost(0.30f))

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
        // Subtle diagonal refractive caustic sheen across Liquid Glass canvas
        if (style == "Liquid Glass") {
            val causticAlpha = ((if (isLight) 0.12f else 0.055f) * refraction).coerceAtMost(0.18f)
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFFC7E9FF).copy(alpha = causticAlpha),
                        Color.White.copy(alpha = causticAlpha * 0.75f),
                        Color.Transparent
                    ),
                    start = Offset(w * (-0.1f + 0.25f * drift), 0f),
                    end = Offset(w * (0.85f + 0.20f * drift), h * 0.72f)
                )
            )
        }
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

/**
 * Convenience modifier that applies the ultra-realistic 5-layer Liquid Glass sheen ONLY when
 * Surface Style is "Liquid Glass" and Gradients & Glow is enabled.
 */
fun Modifier.adaptiveGlassSheen(
    cornerRadius: Dp = 22.dp,
    topAlpha: Float = 0.16f,
    isLight: Boolean = ScoldColors.isLightMode
): Modifier = if (ScoldColors.surfaceStyle == "Liquid Glass" && ScoldColors.gradientsEnabled) {
    this.liquidInnerSheen(cornerRadius = cornerRadius, topAlpha = topAlpha, isLight = isLight)
} else {
    this
}
