package com.scold.app.ui.components

import android.graphics.RuntimeShader as AndroidRuntimeShader
import android.os.Build
import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseIn
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.MutatorMutex
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastCoerceAtMost
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.fastFirstOrNull
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.util.lerp
import androidx.compose.ui.window.DialogProperties
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberBackdrop
import com.kyant.backdrop.backdrops.rememberCanvasBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.highlight.HighlightStyle
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.scold.app.ui.theme.LocalHapticsEnabled
import com.scold.app.ui.theme.LocalListStaggerEnabled
import com.scold.app.ui.theme.LocalReducedMotionOverride
import com.scold.app.ui.theme.LocalStatusBarBlurEnabled
import com.scold.app.ui.theme.ScoldColors
import com.scold.app.ui.theme.ScoldDimens
import com.scold.app.ui.theme.ScoldIcon
import com.scold.app.ui.theme.ScoldIconKind
import com.scold.app.ui.theme.ScoldType
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Motion springs & physics adapted 1:1 from handset-store's 120Hz HardwareMotion.kt.
 * Automatically snaps when either system reduced motion or Scold's reducedMotion setting is active.
 */
object ScoldMotion {
    fun fastSpatial(reduced: Boolean = false): FiniteAnimationSpec<Float> =
        if (reduced) snap() else spring(dampingRatio = 0.74f, stiffness = 1200f)

    fun defaultSpatial(reduced: Boolean = false): FiniteAnimationSpec<Float> =
        if (reduced) snap() else spring(dampingRatio = 0.82f, stiffness = 420f)

    fun slowSpatial(reduced: Boolean = false): FiniteAnimationSpec<Float> =
        if (reduced) snap() else spring(dampingRatio = 0.84f, stiffness = 310f)

    fun stretchySpatial(reduced: Boolean = false): FiniteAnimationSpec<Float> =
        if (reduced) snap() else spring(dampingRatio = 0.54f, stiffness = 360f)

    fun fastEffects(reduced: Boolean = false): FiniteAnimationSpec<Float> =
        if (reduced) snap() else spring(dampingRatio = 1.0f, stiffness = 1100f)

    fun intOffsetSpring(reduced: Boolean = false): FiniteAnimationSpec<IntOffset> =
        if (reduced) snap() else spring(dampingRatio = 0.84f, stiffness = 420f)
}

@Composable
fun rememberScoldReducedMotion(): Boolean {
    val systemReduced = rememberReducedMotion()
    val userReduced = LocalReducedMotionOverride.current
    return systemReduced || userReduced
}

@Composable
fun rememberScoldHaptics(): (HapticFeedbackType) -> Unit {
    val haptics = LocalHapticFeedback.current
    val enabled = LocalHapticsEnabled.current
    return remember(haptics, enabled) {
        { type: HapticFeedbackType ->
            if (enabled) runCatching { haptics.performHapticFeedback(type) }
        }
    }
}

/** Watches a drag without swallowing taps underneath. */
internal suspend fun PointerInputScope.inspectDragGestures(
    onDragStart: (down: PointerInputChange) -> Unit = {},
    onDragEnd: (change: PointerInputChange) -> Unit = {},
    onDragCancel: () -> Unit = {},
    onDrag: (change: PointerInputChange, dragAmount: Offset) -> Unit
) {
    awaitEachGesture {
        val initialDown = awaitFirstDown(false, PointerEventPass.Initial)
        val down = awaitFirstDown(false)
        onDragStart(down)
        onDrag(initialDown, Offset.Zero)
        val up = awaitDragLoop(initialDown.id) { onDrag(it, it.positionChange()) }
        if (up == null) onDragCancel() else onDragEnd(up)
    }
}

private suspend inline fun AwaitPointerEventScope.awaitDragLoop(
    pointerId: PointerId,
    onDrag: (PointerInputChange) -> Unit
): PointerInputChange? {
    if (currentEvent.changes.fastFirstOrNull { it.id == pointerId }?.pressed != true) return null
    var pointer = pointerId
    while (true) {
        val change = awaitSingleDragOrUp(pointer) ?: return null
        if (change.isConsumed) return null
        if (change.changedToUpIgnoreConsumed()) return change
        onDrag(change)
        pointer = change.id
    }
}

private suspend inline fun AwaitPointerEventScope.awaitSingleDragOrUp(pointerId: PointerId): PointerInputChange? {
    var pointer = pointerId
    while (true) {
        val event = awaitPointerEvent()
        val change = event.changes.fastFirstOrNull { it.id == pointer } ?: return null
        if (change.changedToUpIgnoreConsumed()) {
            pointer = event.changes.fastFirstOrNull { it.pressed }?.id ?: return change
        } else if (change.previousPosition != change.position) {
            return change
        }
    }
}

/** Velocity-coupled elastic drag animation adapted from handset-store's GlassMotion.kt. */
internal class DampedDragAnimation(
    private val animationScope: CoroutineScope,
    initialValue: Float,
    private val valueRange: ClosedRange<Float>,
    visibilityThreshold: Float,
    private val initialScale: Float,
    private val pressedScale: Float,
    val onDragStopped: DampedDragAnimation.() -> Unit,
    val onDrag: DampedDragAnimation.(size: IntSize, dragAmount: Offset) -> Unit
) {
    private val valueSpec = spring(1f, 1000f, visibilityThreshold)
    private val velocitySpec = spring(0.5f, 300f, visibilityThreshold * 10f)
    private val pressSpec = spring(1f, 1000f, 0.001f)
    private val scaleXSpec = spring(0.58f, 260f, 0.001f)
    private val scaleYSpec = spring(0.68f, 260f, 0.001f)

    private val valueAnimation = Animatable(initialValue, visibilityThreshold)
    private val velocityAnimation = Animatable(0f, 5f)
    private val pressAnimation = Animatable(0f, 0.001f)
    private val scaleXAnimation = Animatable(initialScale, 0.001f)
    private val scaleYAnimation = Animatable(initialScale, 0.001f)
    private val mutex = MutatorMutex()
    private val velocityTracker = VelocityTracker()

    val value: Float get() = valueAnimation.value
    val progress: Float
        get() = ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f))
            .coerceIn(0f, 1f)
    val targetValue: Float get() = valueAnimation.targetValue
    val pressProgress: Float get() = pressAnimation.value
    val scaleX: Float get() = scaleXAnimation.value
    val scaleY: Float get() = scaleYAnimation.value
    val velocity: Float get() = velocityAnimation.value

    val modifier: Modifier = Modifier.pointerInput(Unit) {
        inspectDragGestures(
            onDragStart = { press() },
            onDragEnd = {
                onDragStopped()
                release()
            },
            onDragCancel = {
                onDragStopped()
                release()
            }
        ) { _, dragAmount -> onDrag(size, dragAmount) }
    }

    fun press() {
        velocityTracker.resetTracking()
        animationScope.launch {
            launch { pressAnimation.animateTo(1f, pressSpec) }
            launch { scaleXAnimation.animateTo(pressedScale, scaleXSpec) }
            launch { scaleYAnimation.animateTo(pressedScale, scaleYSpec) }
        }
    }

    fun release() {
        animationScope.launch {
            withFrameNanos {}
            if (value != targetValue) {
                val threshold = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.001f) * 0.03f
                snapshotFlow { valueAnimation.value }
                    .filter { abs(it - valueAnimation.targetValue) < threshold }
                    .first()
            }
            launch { pressAnimation.animateTo(0f, pressSpec) }
            launch { scaleXAnimation.animateTo(initialScale, scaleXSpec) }
            launch { scaleYAnimation.animateTo(initialScale, scaleYSpec) }
        }
    }

    fun updateValue(value: Float) {
        val target = value.coerceIn(valueRange)
        animationScope.launch { valueAnimation.animateTo(target, valueSpec) { updateVelocity() } }
    }

    fun animateToValue(value: Float) {
        animationScope.launch {
            mutex.mutate {
                press()
                val target = value.coerceIn(valueRange)
                launch { valueAnimation.animateTo(target, valueSpec) }
                if (velocity != 0f) launch { velocityAnimation.animateTo(0f, velocitySpec) }
                release()
            }
        }
    }

    private fun updateVelocity() {
        velocityTracker.addPosition(SystemClock.uptimeMillis(), Offset(value, 0f))
        val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.001f)
        val target = velocityTracker.calculateVelocity().x / span
        animationScope.launch { velocityAnimation.animateTo(target, velocitySpec) }
    }
}

/**
 * Finger-following radial glass specular light (uses native Android 13+ AGSL RuntimeShader
 * with clean translucent alpha fallback on older Android versions).
 */
internal class InteractiveHighlight(
    private val animationScope: CoroutineScope,
    private val position: (size: Size, offset: Offset) -> Offset = { _, offset -> offset }
) {
    private val pressSpec = spring(0.55f, 320f, 0.001f)
    private val positionSpec = spring(0.55f, 320f, Offset.VisibilityThreshold)
    private val pressAnimation = Animatable(0f, 0.001f)
    private val positionAnimation = Animatable(Offset.Zero, Offset.VectorConverter, Offset.VisibilityThreshold)
    private var start = Offset.Zero

    val pressProgress: Float get() = pressAnimation.value
    val offset: Offset get() = positionAnimation.value - start

    private val shaderObj: Any? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !com.scold.app.ScoldApp.instance.isLowEndDevice) {
            runCatching {
                AndroidRuntimeShader(
                    """
uniform float2 size;
layout(color) uniform half4 color;
uniform float radius;
uniform float2 position;
half4 main(float2 coord) {
    float dist = distance(coord, position);
    float intensity = smoothstep(radius, radius * 0.45, dist);
    return color * intensity;
}"""
                )
            }.getOrNull()
        } else null
    }

    val modifier: Modifier = Modifier.drawWithContent {
        val progress = pressAnimation.value
        if (progress > 0.01f) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shaderObj is AndroidRuntimeShader) {
                val rs = shaderObj as AndroidRuntimeShader
                val at = position(size, positionAnimation.value)
                drawRect(Color.White.copy(alpha = 0.06f * progress), blendMode = BlendMode.Plus)
                runCatching {
                    rs.setFloatUniform("size", size.width.coerceAtLeast(1f), size.height.coerceAtLeast(1f))
                    rs.setColorUniform("color", android.graphics.Color.argb((0.15f * progress * 255).toInt().coerceIn(0, 255), 255, 255, 255))
                    rs.setFloatUniform("radius", size.minDimension.coerceAtLeast(1f) * 1.45f)
                    rs.setFloatUniform("position", at.x.fastCoerceIn(0f, size.width), at.y.fastCoerceIn(0f, size.height))
                    drawRect(ShaderBrush(rs), blendMode = BlendMode.Plus)
                }.onFailure {
                    drawRect(Color.White.copy(alpha = 0.10f * progress), blendMode = BlendMode.Plus)
                }
            } else {
                drawRect(Color.White.copy(alpha = 0.10f * progress), blendMode = BlendMode.Plus)
            }
        }
        drawContent()
    }

    val gestureModifier: Modifier = Modifier.pointerInput(animationScope) {
        fun release() {
            animationScope.launch {
                launch { pressAnimation.animateTo(0f, pressSpec) }
                launch { positionAnimation.animateTo(start, positionSpec) }
            }
        }
        inspectDragGestures(
            onDragStart = { down ->
                start = down.position
                animationScope.launch {
                    launch { pressAnimation.animateTo(1f, pressSpec) }
                    launch { positionAnimation.snapTo(start) }
                }
            },
            onDragEnd = { release() },
            onDragCancel = { release() }
        ) { change, _ -> animationScope.launch { positionAnimation.snapTo(change.position) } }
    }
}

/** Stretchy glass press response: swells slightly, leans toward finger, and lights up clipped cleanly inside [shape]. */
fun Modifier.liquidPress(enabled: Boolean = true, shape: Shape? = null): Modifier = composed {
    val reduced = rememberScoldReducedMotion()
    val cfg = LocalLiquidGlassConfig.current
    if (!enabled || reduced || cfg.profile == GlassPerformanceProfile.BATTERY_SAVER || cfg.profile == GlassPerformanceProfile.PERFORMANCE || com.scold.app.ScoldApp.instance.isLowEndDevice) {
        return@composed this
    }
    val scope = rememberCoroutineScope()
    val highlight = remember(scope) { InteractiveHighlight(scope) }
    this
        .graphicsLayer {
            val w = size.width.coerceAtLeast(1f)
            val h = size.height.coerceAtLeast(1f)
            val progress = highlight.pressProgress
            val pressScale = lerp(1f, 1f + (3.5.dp.toPx() / h).coerceAtMost(0.06f), progress)
            val maxOffset = size.minDimension.coerceAtLeast(1f)
            val offset = highlight.offset
            translationX = maxOffset * tanh(0.045f * offset.x / maxOffset)
            translationY = maxOffset * tanh(0.045f * offset.y / maxOffset)
            val maxDragScale = (3.5.dp.toPx() / h).coerceAtMost(0.05f)
            val angle = atan2(offset.y, offset.x)
            scaleX = pressScale + maxDragScale * abs(cos(angle) * offset.x / size.maxDimension.coerceAtLeast(1f)) * (w / h).fastCoerceAtMost(1f)
            scaleY = pressScale + maxDragScale * abs(sin(angle) * offset.y / size.maxDimension.coerceAtLeast(1f)) * (h / w).fastCoerceAtMost(1f)
        }
        .let { m -> if (shape != null) m.clip(shape) else m }
        .then(highlight.modifier)
        .then(highlight.gestureModifier)
}

/** Crisp top lit rim matching handset-store's glassRim(). */
fun Modifier.glassRim(shape: Shape): Modifier = border(
    0.8.dp,
    Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = if (ScoldColors.isLightMode) 0.72f else 0.30f),
            Color.White.copy(alpha = if (ScoldColors.isLightMode) 0.14f else 0.05f),
            Color.White.copy(alpha = if (ScoldColors.isLightMode) 0.36f else 0.14f)
        )
    ),
    shape
)

/**
 * Lightweight staggered entrance animation (adapted from handset-store HardwareMotion.kt).
 * Uses rememberSaveable so returning from Details or scrolling back never replays.
 */
fun Modifier.reveal(index: Int, enabled: Boolean = true): Modifier = composed {
    val reduced = rememberScoldReducedMotion()
    val staggerOn = LocalListStaggerEnabled.current
    if (!enabled || reduced || !staggerOn || index < 0) return@composed this
    val cappedIndex = index.coerceAtMost(7)
    var done by rememberSaveable { mutableStateOf(false) }
    val progress = remember { Animatable(if (done) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!done) {
            if (cappedIndex > 0) delay(cappedIndex * 34L)
            progress.animateTo(1f, ScoldMotion.defaultSpatial(false))
            done = true
        }
    }
    graphicsLayer {
        val p = progress.value
        alpha = p.coerceIn(0f, 1f)
        translationY = (1f - p) * 20.dp.toPx()
        val s = 0.965f + 0.035f * p
        scaleX = s
        scaleY = s
    }
}

/** Smooth spring modal/overlay entrance & exit matching handset-store. */
@Composable
fun AnimatedOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit
) {
    val reduced = rememberScoldReducedMotion()
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = if (reduced) fadeIn(tween(120))
        else fadeIn(tween(180)) +
            slideInVertically(animationSpec = ScoldMotion.intOffsetSpring(false)) { it / 14 } +
            scaleIn(initialScale = 0.955f, animationSpec = ScoldMotion.defaultSpatial(false)),
        exit = if (reduced) fadeOut(tween(100))
        else fadeOut(tween(140)) +
            slideOutVertically(animationSpec = ScoldMotion.intOffsetSpring(false)) { it / 18 } +
            scaleOut(targetScale = 0.965f, animationSpec = ScoldMotion.fastSpatial(false)),
        content = content
    )
}

/**
 * Progressive iOS-style frosted status bar blur using Haze 1.7.2's native HazeProgressive.verticalGradient.
 * Falls back cleanly to a subtle vertical scrim on Android < 12 or Battery Saver.
 */
@OptIn(ExperimentalHazeApi::class)
@Composable
fun ProgressiveStatusBarBlur(
    hazeState: HazeState?,
    modifier: Modifier = Modifier,
    extraHeight: Dp = 22.dp
) {
    val enabled = LocalStatusBarBlurEnabled.current
    if (!enabled) return
    val cfg = LocalLiquidGlassConfig.current
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val totalHeight = statusTop + extraHeight
    val bg = ScoldColors.Background
    val useHaze = hazeState != null && cfg.canHardwareBlur

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(totalHeight)
            .then(
                if (useHaze) {
                    Modifier.hazeEffect(state = hazeState!!) {
                        blurEnabled = true
                        blurRadius = (cfg.effectiveBlurRadiusDp * 0.95f).coerceIn(10f, 28f).dp
                        inputScale = HazeInputScale.Fixed(cfg.profile.hazeScale.coerceIn(0.45f, 0.90f))
                        tints = listOf(HazeTint(bg.copy(alpha = if (cfg.isLightGlass) 0.56f else 0.44f)))
                        progressive = HazeProgressive.verticalGradient(
                            easing = EaseIn,
                            startY = 0f,
                            startIntensity = 1f,
                            endY = Float.POSITIVE_INFINITY,
                            endIntensity = 0f,
                            preferPerformance = true
                        )
                    }
                } else {
                    Modifier.background(
                        Brush.verticalGradient(
                            listOf(
                                bg.copy(alpha = if (cfg.isLightGlass) 0.88f else 0.84f),
                                bg.copy(alpha = if (cfg.isLightGlass) 0.42f else 0.36f),
                                Color.Transparent
                            )
                        )
                    )
                }
            )
    )
}

@Composable
fun ScoldHorizontalHairline(
    modifier: Modifier = Modifier,
    color: Color = ScoldColors.Border.copy(alpha = if (ScoldColors.isLightMode) 0.35f else 0.22f)
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(0.6.dp)
            .background(color)
    )
}

/** Circular frosted/translucent icon button matching handset-store's GlassCircleButton. */
@Composable
fun ScoldCircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 40.dp,
    accentTinted: Boolean = false,
    contentDescription: String? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val performHaptic = rememberScoldHaptics()
    val cfg = LocalLiquidGlassConfig.current
    Box(
        modifier = modifier
            .size(sizeDp)
            .liquidPress(enabled = true, shape = CircleShape)
            .unifiedGlassSurface(
                shape = CircleShape,
                cornerRadiusForSheen = sizeDp / 2,
                elevated = true,
                accentTinted = accentTinted,
                preferRefraction = cfg.canBackdropRefract,
                borderWidth = 0.85.dp
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button
            ) {
                performHaptic(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        contentAlignment = Alignment.Center,
        content = content
    )
}

/** Clean pill action button matching handset-store's crisp primary/secondary pill aesthetic. */
@Composable
fun ScoldPillButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ScoldIconKind? = null,
    filled: Boolean = true,
    enabled: Boolean = true,
    containerColor: Color = if (filled) ScoldColors.Crimson else ScoldColors.SurfaceElevated,
    contentColor: Color = if (filled) ScoldColors.OnAccent else ScoldColors.TextPrimary,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
) {
    val performHaptic = rememberScoldHaptics()
    val shape = CircleShape
    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .liquidPress(enabled = enabled, shape = shape)
            .then(
                if (filled) {
                    Modifier
                        .clip(shape)
                        .background(containerColor, shape)
                        .border(0.75.dp, Color.White.copy(alpha = 0.22f), shape)
                } else {
                    Modifier.unifiedGlassSurface(
                        shape = shape,
                        cornerRadiusForSheen = 24.dp,
                        elevated = true,
                        preferRefraction = false,
                        borderWidth = 0.8.dp
                    )
                }
            )
            .clickable(enabled = enabled, role = Role.Button) {
                performHaptic(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        if (icon != null) {
            ScoldIcon(kind = icon, tint = contentColor, size = 16.dp)
        }
        Text(
            text = label,
            style = ScoldType.TileLabel.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Exact handset-store LargeScreenHeader with Space/Jakarta 34sp bold display title & circular glass actions. */
@Composable
fun ScoldLargeHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    includeStatusBarPadding: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (includeStatusBarPadding) Modifier.statusBarsPadding() else Modifier)
            .padding(horizontal = ScoldDimens.ScreenPad)
            .padding(top = 12.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = ScoldType.HeroTotal,
                color = ScoldColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = ScoldType.BodySmall.copy(fontSize = 13.5.sp),
                    color = ScoldColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = actions
        )
    }
}

/**
 * Handset-store sliding segmented capsule with stretchy droplet thumb,
 * horizontal drag scrubbing, velocity squash/stretch, and optional icons.
 */
@Composable
fun ScoldSegmentedTabs(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    icons: List<ScoldIconKind>? = null,
    heightDp: Dp = 44.dp
) {
    if (labels.isEmpty()) return
    val reduced = rememberScoldReducedMotion()
    val performHaptic = rememberScoldHaptics()
    val safeSelected = selectedIndex.coerceIn(0, labels.lastIndex)
    val count = labels.size
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(safeSelected.toFloat()) }
    var lastHapticSlot by remember { mutableIntStateOf(safeSelected) }
    var tapPulse by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(safeSelected) {
        if (!isDragging && !reduced) {
            tapPulse = 1f
            delay(180L)
            tapPulse = 0f
        }
    }

    val targetPos = if (isDragging) dragFraction else safeSelected.toFloat()
    val animatedPos by animateFloatAsState(
        targetValue = targetPos,
        animationSpec = if (isDragging || reduced) ScoldMotion.fastSpatial(reduced) else ScoldMotion.stretchySpatial(false),
        label = "seg_pos"
    )
    val stretch = if (!reduced) {
        val travel = abs(animatedPos - targetPos).coerceIn(0f, 1.3f)
        maxOf(travel * 0.48f, tapPulse * 0.24f, if (isDragging) 0.20f else 0f)
    } else 0f
    val pillScaleX by animateFloatAsState(
        targetValue = 1f + stretch * 0.28f,
        animationSpec = ScoldMotion.stretchySpatial(reduced),
        label = "seg_sx"
    )
    val pillScaleY by animateFloatAsState(
        targetValue = (1f - stretch * 0.10f).coerceAtLeast(0.84f),
        animationSpec = ScoldMotion.stretchySpatial(reduced),
        label = "seg_sy"
    )

    val capsuleShape = CircleShape
    val isLight = ScoldColors.isLightMode
    val surfaceStyle = ScoldColors.surfaceStyle
    val gradOn = ScoldColors.gradientsEnabled
    val glowOn = ScoldColors.glowEnabled
    val glowAmt = ScoldColors.glowIntensity.coerceIn(0f, 2f)
    val sheenOn = ScoldColors.opticalSheenEnabled
    val isSolid = surfaceStyle == "Solid"
    val pearl = ScoldColors.GlassPearlHighlight
    val amber = ScoldColors.GlassAmberRim
    val thumbBg = when {
        isSolid -> Brush.verticalGradient(listOf(ScoldColors.Crimson, ScoldColors.Crimson))
        isLight -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.96f), Color(0xFFF3F6FA).copy(alpha = 0.90f)))
        gradOn && glowOn && glowAmt > 0.04f -> Brush.verticalGradient(
            listOf(pearl.copy(alpha = 0.24f), ScoldColors.Crimson.copy(alpha = (0.14f * glowAmt).coerceAtMost(0.26f)))
        )
        ScoldColors.isAmoledMode -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.20f), Color.White.copy(alpha = 0.11f)))
        else -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.12f)))
    }
    val thumbBorder = when {
        isSolid -> Brush.verticalGradient(listOf(ScoldColors.CrimsonBright.copy(alpha = 0.55f), ScoldColors.Crimson.copy(alpha = 0.45f)))
        isLight -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.95f), Color(0xFF94A3B8).copy(alpha = 0.26f)))
        glowOn && glowAmt > 0.04f -> Brush.verticalGradient(
            listOf(pearl.copy(alpha = 0.44f), ScoldColors.CrimsonBright.copy(alpha = (0.28f * glowAmt).coerceAtMost(0.55f)))
        )
        else -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.36f), amber.copy(alpha = 0.14f), Color.White.copy(alpha = 0.08f))
        )
    }
    val activeTextInk = if (isSolid) ScoldColors.OnAccent else ScoldColors.TextPrimary

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp)
            .unifiedGlassSurface(
                shape = capsuleShape,
                cornerRadiusForSheen = heightDp / 2,
                elevated = false,
                preferRefraction = false,
                borderWidth = 0.85.dp
            )
            .padding(4.dp)
            .pointerInput(count) {
                val slotPx = (size.width / count.toFloat()).coerceAtLeast(1f)
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        val frac = ((offset.x / slotPx) - 0.5f).coerceIn(0f, (count - 1).toFloat())
                        dragFraction = frac
                        lastHapticSlot = frac.roundToInt()
                    },
                    onDragEnd = {
                        val target = dragFraction.roundToInt().coerceIn(0, count - 1)
                        isDragging = false
                        if (target != safeSelected) {
                            performHaptic(HapticFeedbackType.TextHandleMove)
                            onSelect(target)
                        }
                    },
                    onDragCancel = { isDragging = false },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        val frac = ((change.position.x / slotPx) - 0.5f).coerceIn(0f, (count - 1).toFloat())
                        dragFraction = frac
                        val nearest = frac.roundToInt().coerceIn(0, count - 1)
                        if (nearest != lastHapticSlot) {
                            lastHapticSlot = nearest
                            performHaptic(HapticFeedbackType.TextHandleMove)
                            onSelect(nearest)
                        }
                    }
                )
            }
    ) {
        val slotWidth = maxWidth / count
        // Sliding liquid thumb
        Box(
            modifier = Modifier
                .offset(x = slotWidth * animatedPos)
                .width(slotWidth)
                .fillMaxHeight()
                .graphicsLayer {
                    scaleX = pillScaleX
                    scaleY = pillScaleY
                }
                .clip(capsuleShape)
                .background(thumbBg, capsuleShape)
                .let { m ->
                    if (sheenOn && !isSolid) {
                        m.adaptiveGlassSheen(cornerRadius = heightDp / 2, topAlpha = if (isLight) 0.28f else 0.16f, isLight = isLight)
                    } else m
                }
                .border(0.75.dp, thumbBorder, capsuleShape)
        )

        Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            labels.forEachIndexed { idx, label ->
                val selected = idx == safeSelected
                val tint by animateColorAsState(
                    targetValue = if (selected) activeTextInk else ScoldColors.TextSecondary,
                    animationSpec = tween(if (reduced) 0 else 150),
                    label = "seg_tint_$idx"
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(capsuleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (idx != safeSelected) {
                                performHaptic(HapticFeedbackType.TextHandleMove)
                                onSelect(idx)
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    val ic = icons?.getOrNull(idx)
                    if (ic != null) {
                        ScoldIcon(kind = ic, tint = tint, size = 14.dp)
                        Spacer(Modifier.width(5.dp))
                    }
                    Text(
                        text = label,
                        style = ScoldType.TileLabel.copy(
                            fontSize = 12.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = tint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Immutable
data class ScoldTileAction(
    val label: String,
    val icon: ScoldIconKind,
    val active: Boolean = false,
    val enabled: Boolean = true,
    val tintOverride: Color? = null,
    val onClick: () -> Unit
)

/** Equal-width 4-column action tile row matching handset-store's LayoutKit.ActionTileGrid. */
@Composable
fun ScoldActionTileGrid(
    actions: List<ScoldTileAction>,
    modifier: Modifier = Modifier,
    perRow: Int = 4
) {
    val performHaptic = rememberScoldHaptics()
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        actions.chunked(perRow).forEach { line ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                line.forEach { action ->
                    val shape = RoundedCornerShape(ScoldDimens.WellRadius)
                    val iconTint = action.tintOverride ?: if (action.active) ScoldColors.OnAccent else ScoldColors.CrimsonBright
                    val labelColor = if (action.active) ScoldColors.OnAccent else ScoldColors.TextPrimary
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .heightIn(min = 62.dp)
                            .alpha(if (action.enabled) 1f else 0.42f)
                            .liquidPress(enabled = action.enabled, shape = shape)
                            .then(
                                if (action.active) {
                                    Modifier
                                        .clip(shape)
                                        .background(ScoldColors.Crimson, shape)
                                        .border(0.8.dp, Color.White.copy(alpha = 0.28f), shape)
                                } else {
                                    Modifier.unifiedGlassSurface(
                                        shape = shape,
                                        cornerRadiusForSheen = ScoldDimens.WellRadius,
                                        elevated = false,
                                        preferRefraction = false,
                                        borderWidth = 0.75.dp
                                    )
                                }
                            )
                            .clickable(enabled = action.enabled, role = Role.Button) {
                                performHaptic(HapticFeedbackType.TextHandleMove)
                                action.onClick()
                            }
                            .padding(horizontal = 4.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        ScoldIcon(kind = action.icon, tint = iconTint, size = 19.dp)
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = action.label,
                            style = ScoldType.TileLabel.copy(fontSize = 11.5.sp),
                            color = labelColor,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (actions.size > perRow) repeat(perRow - line.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Immutable
data class ScoldFact(
    val label: String,
    val value: String,
    val icon: ScoldIconKind? = null
)

/** Crisp horizontal metric ledger with tabular numerals & vertical hairlines (handset-store style). */
@Composable
fun ScoldFactStrip(
    facts: List<ScoldFact>,
    modifier: Modifier = Modifier
) {
    if (facts.isEmpty()) return
    val shape = RoundedCornerShape(ScoldDimens.CardRadius)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .unifiedGlassSurface(
                shape = shape,
                cornerRadiusForSheen = ScoldDimens.CardRadius,
                elevated = false,
                preferRefraction = false,
                borderWidth = 0.8.dp
            )
            .padding(vertical = 12.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        facts.forEachIndexed { idx, fact ->
            if (idx > 0) {
                Box(
                    modifier = Modifier
                        .width(0.75.dp)
                        .height(30.dp)
                        .background(ScoldColors.Border.copy(alpha = 0.35f))
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (fact.icon != null) {
                        ScoldIcon(
                            kind = fact.icon,
                            tint = ScoldColors.Gold,
                            size = 12.dp,
                            strokeWidth = 1.6.dp
                        )
                    }
                    Text(
                        text = fact.value,
                        style = ScoldType.FactValue.copy(fontSize = 14.sp),
                        color = ScoldColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = fact.label.uppercase(),
                    style = ScoldType.Telemetry.copy(fontSize = 9.5.sp, letterSpacing = 0.6.sp),
                    color = ScoldColors.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Stretchy Liquid Glass toggle switch adapted from handset-store's GlassControls.kt (Kyant0).
 * Uses hardware AGSL lens distortion on API 33+ and falls back to crisp damped elastic spring thumb below API 33 or low-end.
 */
@Composable
fun ScoldLiquidToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val cfg = LocalLiquidGlassConfig.current
    val reduced = rememberScoldReducedMotion()
    val performHaptic = rememberScoldHaptics()
    val accent = ScoldColors.Success
    val trackOff = if (ScoldColors.isLightMode) Color(0xFF787880).copy(alpha = 0.28f) else Color(0xFF787880).copy(alpha = 0.36f)
    val useLens = cfg.canBackdropRefract && !reduced && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    if (!useLens) {
        val pos by animateFloatAsState(
            targetValue = if (checked) 1f else 0f,
            animationSpec = ScoldMotion.stretchySpatial(reduced),
            label = "toggle_pos"
        )
        val stretch = if (!reduced) abs(pos - (if (checked) 1f else 0f)) * 0.28f else 0f
        val trackColor by animateColorAsState(
            targetValue = if (checked) accent else trackOff,
            animationSpec = tween(if (reduced) 0 else 180),
            label = "toggle_track"
        )
        Box(
            modifier = modifier
                .alpha(if (enabled) 1f else 0.45f)
                .size(54.dp, 30.dp)
                .clip(CircleShape)
                .background(trackColor, CircleShape)
                .border(0.75.dp, Color.White.copy(alpha = if (checked) 0.24f else 0.14f), CircleShape)
                .toggleable(
                    value = checked,
                    enabled = enabled,
                    role = Role.Switch,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onValueChange = {
                        performHaptic(HapticFeedbackType.TextHandleMove)
                        onCheckedChange(it)
                    }
                ),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .padding(3.dp)
                    .graphicsLayer {
                        translationX = pos * 24.dp.toPx()
                        scaleX = 1f + stretch
                        scaleY = 1f - stretch * 0.35f
                    }
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color.White, CircleShape)
            )
        }
        return
    }

    val surface = ScoldColors.Surface
    val backdrop = rememberCanvasBackdrop { drawRect(surface) }
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val dragWidth = with(LocalDensity.current) { 22.dp.toPx() }
    val scope = rememberCoroutineScope()
    val selected by rememberUpdatedState(checked)
    val select by rememberUpdatedState(onCheckedChange)
    var didDrag by remember { mutableStateOf(false) }
    var fraction by remember { mutableFloatStateOf(if (checked) 1f else 0f) }
    val drag = remember(scope) {
        DampedDragAnimation(
            animationScope = scope,
            initialValue = fraction,
            valueRange = 0f..1f,
            visibilityThreshold = 0.001f,
            initialScale = 1f,
            pressedScale = 1.42f,
            onDragStopped = {
                if (didDrag) {
                    fraction = if (targetValue >= 0.5f) 1f else 0f
                    performHaptic(HapticFeedbackType.TextHandleMove)
                    select(fraction == 1f)
                    didDrag = false
                }
            },
            onDrag = { _, amount ->
                if (!didDrag) didDrag = amount.x != 0f
                val delta = amount.x / dragWidth
                fraction = (if (isLtr) fraction + delta else fraction - delta).fastCoerceIn(0f, 1f)
            }
        )
    }
    LaunchedEffect(drag) { snapshotFlow { fraction }.collectLatest { drag.updateValue(it) } }
    LaunchedEffect(drag) {
        snapshotFlow { selected }.collectLatest { on ->
            val target = if (on) 1f else 0f
            if (target != fraction) {
                fraction = target
                drag.animateToValue(target)
            }
        }
    }
    val trackBackdrop = rememberLayerBackdrop()
    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .toggleable(
                value = checked,
                enabled = enabled,
                interactionSource = null,
                indication = null,
                role = Role.Switch,
                onValueChange = {
                    performHaptic(HapticFeedbackType.TextHandleMove)
                    onCheckedChange(it)
                }
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier
                .layerBackdrop(trackBackdrop)
                .clip(CircleShape)
                .drawBehind { drawRect(lerp(trackOff, accent, drag.value.coerceIn(0f, 1f))) }
                .size(58.dp, 28.dp)
        )
        Box(
            Modifier
                .graphicsLayer {
                    val pad = 2.dp.toPx()
                    translationX = if (isLtr) lerp(pad, pad + dragWidth, drag.value) else lerp(-pad, -(pad + dragWidth), drag.value)
                }
                .then(drag.modifier)
                .drawBackdrop(
                    backdrop = rememberCombinedBackdrop(
                        backdrop,
                        rememberBackdrop(trackBackdrop) { drawTrack ->
                            val press = drag.pressProgress
                            scale(lerp(0.68f, 0.78f, press), lerp(0.1f, 0.78f, press)) { drawTrack() }
                        }
                    ),
                    shape = { CircleShape },
                    effects = {
                        val press = drag.pressProgress
                        val blurPx = (6.dp.toPx() * (1f - press)).coerceAtLeast(0.1f)
                        blur(blurPx)
                        if (size.minDimension > 8f) {
                            val refH = (4.dp.toPx() * press).coerceIn(0f, size.minDimension * 0.35f)
                            val refAmt = (8.dp.toPx() * press).coerceIn(0f, size.minDimension * 0.40f)
                            if (refH >= 0.5f && refAmt >= 0.5f) {
                                lens(refH, refAmt, depthEffect = false, chromaticAberration = true)
                            }
                        }
                    },
                    highlight = {
                        Highlight(
                            width = 0.75.dp,
                            blurRadius = 0.6.dp,
                            alpha = drag.pressProgress,
                            style = HighlightStyle.Ambient()
                        )
                    },
                    shadow = { Shadow(radius = 4.dp, color = Color.Black.copy(alpha = 0.10f)) },
                    innerShadow = { InnerShadow(radius = 4.dp * drag.pressProgress, alpha = drag.pressProgress) },
                    layerBlock = {
                        scaleX = drag.scaleX
                        scaleY = drag.scaleY
                        val v = drag.velocity / 50f
                        scaleX /= 1f - (v * 0.75f).fastCoerceIn(-0.20f, 0.20f)
                        scaleY *= 1f - (v * 0.25f).fastCoerceIn(-0.20f, 0.20f)
                    },
                    onDrawSurface = { drawRect(Color.White.copy(alpha = 1f - drag.pressProgress * 0.9f)) }
                )
                .size(32.dp, 24.dp)
        )
    }
}

/** Stretchy Liquid Glass slider adapted from handset-store's GlassControls.kt. */
@Composable
fun ScoldLiquidSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier
) {
    val cfg = LocalLiquidGlassConfig.current
    val reduced = rememberScoldReducedMotion()
    val accent = ScoldColors.CrimsonBright
    val track = Color(0xFF787880).copy(alpha = 0.36f)
    val current by rememberUpdatedState(value)
    val change by rememberUpdatedState(onValueChange)
    var dragging by remember { mutableStateOf(false) }
    var widthPx by remember { mutableIntStateOf(1) }
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val scope = rememberCoroutineScope()
    val drag = remember(scope) {
        DampedDragAnimation(
            animationScope = scope,
            initialValue = current,
            valueRange = valueRange,
            visibilityThreshold = 0.001f,
            initialScale = 1f,
            pressedScale = if (reduced) 1f else 1.38f,
            onDragStopped = {},
            onDrag = { _, _ -> }
        )
    }
    fun moveTo(x: Float) {
        val across = (x / widthPx.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
        val target = valueRange.start + (valueRange.endInclusive - valueRange.start) * if (isLtr) across else 1f - across
        drag.updateValue(target)
        change(target)
    }
    LaunchedEffect(drag) {
        snapshotFlow { current }.collectLatest { if (!dragging && drag.targetValue != it) drag.updateValue(it) }
    }
    val useLens = cfg.canBackdropRefract && !reduced && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(38.dp)
            .onSizeChanged { widthPx = it.width.coerceAtLeast(1) }
            .pointerInput(drag) { detectTapGestures { moveTo(it.x) } }
            .pointerInput(drag) {
                fun end() {
                    dragging = false
                    drag.release()
                }
                detectHorizontalDragGestures(
                    onDragStart = {
                        dragging = true
                        drag.press()
                        moveTo(it.x)
                    },
                    onDragEnd = ::end,
                    onDragCancel = ::end
                ) { ptr, _ ->
                    ptr.consume()
                    moveTo(ptr.position.x)
                }
            }
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(value, valueRange)
                setProgress { change(it.coerceIn(valueRange)); true }
            },
        contentAlignment = Alignment.CenterStart
    ) {
        val length = constraints.maxWidth
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                Modifier
                    .clip(CircleShape)
                    .background(track)
                    .height(6.dp)
                    .fillMaxWidth()
            )
            Box(
                Modifier
                    .clip(CircleShape)
                    .background(accent)
                    .height(6.dp)
                    .layout { measurable, cs ->
                        val p = measurable.measure(cs)
                        val filled = (cs.maxWidth * drag.progress).fastRoundToInt()
                        layout(filled, p.height) { p.place(0, 0) }
                    }
            )
        }
        Box(
            Modifier
                .graphicsLayer {
                    val thumbW = size.width
                    translationX = (-thumbW / 2f + length * drag.progress)
                        .fastCoerceIn(-thumbW / 4f, (length - thumbW * 3f / 4f).coerceAtLeast(0f)) * if (isLtr) 1f else -1f
                    scaleX = drag.scaleX
                    scaleY = drag.scaleY
                    val v = drag.velocity / 10f
                    scaleX /= 1f - (v * 0.6f).fastCoerceIn(-0.18f, 0.18f)
                    scaleY *= 1f - (v * 0.22f).fastCoerceIn(-0.18f, 0.18f)
                }
                .size(if (useLens) 34.dp else 24.dp, 22.dp)
                .clip(CircleShape)
                .background(if (useLens) Color.White.copy(alpha = 0.92f - drag.pressProgress * 0.3f) else Color.White, CircleShape)
                .border(0.75.dp, Color.White.copy(alpha = 0.55f), CircleShape)
        )
    }
}

/** Rimmed translucent glass alert dialog matching handset-store's HandsetAlertDialog. */
@Composable
fun ScoldGlassDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    shape: Shape = RoundedCornerShape(ScoldDimens.SheetRadius),
    properties: DialogProperties = DialogProperties()
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = confirmButton,
        modifier = modifier.glassRim(shape),
        dismissButton = dismissButton,
        icon = icon,
        title = title,
        text = text,
        containerColor = ScoldColors.SurfaceElevated.copy(alpha = if (ScoldColors.isLightMode) 0.96f else 0.92f),
        titleContentColor = ScoldColors.TextPrimary,
        textContentColor = ScoldColors.TextSecondary,
        shape = shape,
        properties = properties
    )
}
