package com.scold.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.scold.app.ui.theme.ScoldColors
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val RELOAD_ICON_STYLES: List<String> = listOf(
    "Circular",
    "Orbit",
    "Pulse",
    "Bounce Dots",
    "Bars",
    "Arrow Spin",
    "Scold Glow",
    "Film Reel"
)

/**
 * Reusable Liquid Glass pull-to-refresh wrapper used across every scrollable page.
 * Renders the user's selected reload icon style from Settings -> Appearance.
 */
@Composable
fun ScoldPullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    iconStyle: String = "Circular",
    topOffset: Dp = 64.dp,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    if (!enabled) {
        Box(modifier = modifier) { content() }
        return
    }
    var localHold by remember { mutableStateOf(false) }
    var userPulled by remember { mutableStateOf(false) }
    val showIndicator = userPulled && (isRefreshing || localHold)

    LaunchedEffect(localHold) {
        if (localHold) {
            delay(750L)
            localHold = false
        }
    }

    LaunchedEffect(isRefreshing, localHold) {
        if (!isRefreshing && !localHold) {
            userPulled = false
        }
    }

    val state: PullToRefreshState = rememberPullToRefreshState()
    val handleRefresh: () -> Unit = {
        userPulled = true
        localHold = true
        onRefresh()
    }

    PullToRefreshBox(
        isRefreshing = showIndicator,
        onRefresh = handleRefresh,
        state = state,
        modifier = modifier,
        indicator = {
            ScoldRefreshIndicator(
                state = state,
                isRefreshing = showIndicator,
                iconStyle = iconStyle,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = topOffset)
            )
        }
    ) {
        content()
    }
}

@Composable
private fun ScoldRefreshIndicator(
    state: PullToRefreshState,
    isRefreshing: Boolean,
    iconStyle: String,
    modifier: Modifier = Modifier
) {
    val fraction = state.distanceFraction.coerceIn(0f, 1.4f)
    if (!isRefreshing && fraction <= 0.02f) return

    val translateY = if (isRefreshing) 12f else (fraction * 36f - 24f)
    val scale = if (isRefreshing) 1f else fraction.coerceIn(0.3f, 1.0f)
    val alpha = if (isRefreshing) 1f else (fraction * 1.4f).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .graphicsLayer {
                translationY = translateY * density
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .adaptiveShadow(elevation = 10.dp, shape = CircleShape, ambientAlpha = 0.55f)
            .size(44.dp)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        ScoldColors.SurfaceElevated.copy(alpha = 0.94f),
                        ScoldColors.Background.copy(alpha = 0.94f)
                    )
                ),
                CircleShape
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.30f),
                        ScoldColors.CrimsonBright.copy(alpha = 0.38f)
                    )
                ),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        ReloadIconGraphic(
            style = iconStyle,
            size = 24.dp,
            isSpinning = isRefreshing,
            pullProgress = fraction.coerceIn(0f, 1f)
        )
    }
}

/**
 * Renders one of the 8 customizable animated reload icons.
 * Used both in the pull-to-refresh bubble and in Settings live preview tiles.
 */
@Composable
fun ReloadIconGraphic(
    style: String,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    color: Color = ScoldColors.CrimsonBright,
    secondaryColor: Color = Color.White,
    isSpinning: Boolean = true,
    pullProgress: Float = 1f
) {
    val reducedMotion = rememberReducedMotion()
    val animateNow = isSpinning && !reducedMotion

    val activeSpin = if (animateNow && style != "Pulse" && style != "Bounce Dots" && style != "Bars") {
        val transition = rememberInfiniteTransition(label = "reload_spin_$style")
        val spin by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1050, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "reload_spin"
        )
        spin
    } else pullProgress * 270f

    val pulse = if (animateNow && style == "Pulse") {
        val transition = rememberInfiniteTransition(label = "reload_pulse")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "reload_pulse_val"
        )
        p
    } else pullProgress * 0.8f

    val wave = if (animateNow && (style == "Bounce Dots" || style == "Bars")) {
        val transition = rememberInfiniteTransition(label = "reload_wave_$style")
        val w by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "reload_wave_val"
        )
        w
    } else 0f

    when (style) {
        "Orbit" -> {
            Canvas(modifier = modifier.size(size)) {
                val strokeW = this.size.minDimension * 0.11f
                rotate(activeSpin) {
                    drawArc(
                        color = color,
                        startAngle = 0f,
                        sweepAngle = 120f,
                        useCenter = false,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = secondaryColor.copy(alpha = 0.85f),
                        startAngle = 180f,
                        sweepAngle = 120f,
                        useCenter = false,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }
                rotate(-activeSpin * 0.7f) {
                    val r = this.size.minDimension * 0.12f
                    drawCircle(
                        color = color,
                        radius = r,
                        center = Offset(this.size.width / 2f, this.size.height / 2f)
                    )
                }
            }
        }

        "Pulse" -> {
            val p1 = pulse
            val p2 = (p1 + 0.5f) % 1f
            Canvas(modifier = modifier.size(size)) {
                val maxR = this.size.minDimension * 0.46f
                drawCircle(
                    color = color.copy(alpha = (1f - p1).coerceIn(0f, 1f)),
                    radius = (maxR * p1).coerceAtLeast(2f),
                    style = Stroke(width = this.size.minDimension * 0.09f)
                )
                drawCircle(
                    color = secondaryColor.copy(alpha = ((1f - p2) * 0.8f).coerceIn(0f, 1f)),
                    radius = (maxR * p2).coerceAtLeast(2f),
                    style = Stroke(width = this.size.minDimension * 0.07f)
                )
                drawCircle(
                    color = color,
                    radius = this.size.minDimension * 0.14f
                )
            }
        }

        "Bounce Dots" -> {
            Row(
                modifier = modifier.height(size),
                horizontalArrangement = Arrangement.spacedBy((size.value * 0.14f).dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { i ->
                    val phase = ((wave + i * 0.22f) % 1f) * 2f * PI
                    val offsetY = if (isSpinning && !reducedMotion) {
                        (-sin(phase).toFloat().coerceAtLeast(0f)) * (size.value * 0.26f)
                    } else 0f
                    Box(
                        modifier = Modifier
                            .size((size.value * 0.22f).dp)
                            .graphicsLayer { translationY = offsetY * density }
                            .clip(CircleShape)
                            .background(if (i == 1) secondaryColor else color)
                    )
                }
            }
        }

        "Bars" -> {
            Row(
                modifier = modifier.height(size),
                horizontalArrangement = Arrangement.spacedBy((size.value * 0.10f).dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(4) { i ->
                    val phase = ((wave + i * 0.18f) % 1f) * 2f * PI
                    val hFrac = if (isSpinning && !reducedMotion) {
                        (0.32f + ((sin(phase) + 1.0) * 0.5).toFloat() * 0.68f)
                    } else (0.35f + pullProgress * 0.5f)
                    Box(
                        modifier = Modifier
                            .width((size.value * 0.13f).dp)
                            .height((size.value * hFrac).dp)
                            .clip(CircleShape)
                            .background(if (i % 2 == 0) color else secondaryColor.copy(alpha = 0.85f))
                    )
                }
            }
        }

        "Arrow Spin" -> {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = "Refreshing",
                tint = color,
                modifier = modifier
                    .size(size)
                    .graphicsLayer { rotationZ = activeSpin }
            )
        }

        "Scold Glow" -> {
            Canvas(modifier = modifier.size(size)) {
                val strokeW = this.size.minDimension * 0.12f
                rotate(activeSpin) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(
                                Color.Transparent,
                                color.copy(alpha = 0.5f),
                                color,
                                secondaryColor
                            )
                        ),
                        startAngle = 0f,
                        sweepAngle = 290f,
                        useCenter = false,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }
                rotate(-activeSpin * 0.5f) {
                    val c = Offset(this.size.width / 2f, this.size.height / 2f)
                    val arm = this.size.minDimension * 0.18f
                    drawLine(secondaryColor, Offset(c.x - arm, c.y), Offset(c.x + arm, c.y), strokeWidth = strokeW * 0.7f, cap = StrokeCap.Round)
                    drawLine(color, Offset(c.x, c.y - arm), Offset(c.x, c.y + arm), strokeWidth = strokeW * 0.7f, cap = StrokeCap.Round)
                }
            }
        }

        "Film Reel" -> {
            Canvas(modifier = modifier.size(size)) {
                val c = Offset(this.size.width / 2f, this.size.height / 2f)
                val outerR = this.size.minDimension * 0.44f
                val strokeW = this.size.minDimension * 0.08f
                rotate(activeSpin) {
                    drawCircle(color = secondaryColor.copy(alpha = 0.75f), radius = outerR, center = c, style = Stroke(width = strokeW))
                    repeat(5) { idx ->
                        val angle = idx * (2f * PI.toFloat() / 5f)
                        val dotOffset = Offset(
                            c.x + cos(angle) * outerR * 0.52f,
                            c.y + sin(angle) * outerR * 0.52f
                        )
                        drawCircle(
                            color = if (idx == 0) color else secondaryColor.copy(alpha = 0.9f),
                            radius = this.size.minDimension * 0.105f,
                            center = dotOffset
                        )
                    }
                    drawCircle(color = color, radius = this.size.minDimension * 0.08f, center = c)
                }
            }
        }

        else -> { // "Circular"
            Canvas(modifier = modifier.size(size)) {
                val inset = this.size.minDimension * 0.08f
                val arcSize = Size(this.size.width - inset * 2f, this.size.height - inset * 2f)
                val strokeW = this.size.minDimension * 0.12f
                drawArc(
                    color = secondaryColor.copy(alpha = 0.18f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeW)
                )
                rotate(activeSpin) {
                    drawArc(
                        color = color,
                        startAngle = -90f,
                        sweepAngle = if (isSpinning) 250f else (pullProgress * 280f).coerceAtLeast(30f),
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }
            }
        }
    }
}
