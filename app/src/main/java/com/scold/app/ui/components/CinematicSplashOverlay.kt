package com.scold.app.ui.components

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

val STARTUP_ANIMATION_STYLES = listOf(
    "Cinema Glow",
    "IMAX Letterbox",
    "Neon Pulse",
    "Curtain Reveal",
    "Film Reel Flare",
    "Prism Split",
    "Obsidian Rise",
    "Golden Horizon"
)

val HEADER_BRAND_STYLES = listOf(
    "Cinema Slash",
    "Emblem Badge",
    "Crown Minimal",
    "Neon Outline",
    "Film Ticket",
    "Apex Mono",
    "Aperture Mark",
    "Gold Crest"
)

/**
 * Renders 8 unique, crisp APK header name/icon lockups for "SCOLD".
 */
@Composable
fun ScoldHeaderBrand(
    style: String,
    primaryColor: Color = Color.White,
    accentColor: Color = Color(0xFFF5B942),
    height: Dp = 27.dp,
    modifier: Modifier = Modifier
) {
    val safeStyle = if (style in HEADER_BRAND_STYLES) style else HEADER_BRAND_STYLES.first()
    when (safeStyle) {
        "Emblem Badge" -> {
            androidx.compose.foundation.layout.Row(
                modifier = modifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(height + 3.dp)
                        .background(
                            Brush.linearGradient(listOf(accentColor, accentColor.copy(alpha = 0.70f))),
                            androidx.compose.foundation.shape.RoundedCornerShape(9.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "S",
                        color = Color(0xFF0A0B0E),
                        fontSize = (height.value * 0.64f).sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Text(
                    text = "SCOLD",
                    color = primaryColor,
                    fontSize = (height.value * 0.72f).sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.6.sp
                )
            }
        }
        "Crown Minimal" -> {
            Column(
                modifier = modifier,
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "SCOLD",
                    color = primaryColor,
                    fontSize = (height.value * 0.70f).sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 4.5.sp
                )
                Spacer(Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .width(height * 2.8f)
                        .height(2.2.dp)
                        .background(
                            Brush.horizontalGradient(listOf(accentColor, accentColor.copy(alpha = 0.15f))),
                            androidx.compose.foundation.shape.CircleShape
                        )
                )
            }
        }
        "Neon Outline" -> {
            Box(modifier = modifier, contentAlignment = Alignment.CenterStart) {
                ScoldWordmark(
                    height = height,
                    primaryColor = primaryColor,
                    accentColor = accentColor,
                    glowAlpha = 0.85f,
                    outlineOnly = true
                )
            }
        }
        "Film Ticket" -> {
            Box(
                modifier = modifier
                    .background(
                        Color.Black.copy(alpha = 0.34f),
                        androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawRoundRect(
                        color = accentColor.copy(alpha = 0.75f),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                    // Small ticket sprocket dots
                    val r = 2.dp.toPx()
                    drawCircle(accentColor, r, Offset(5.dp.toPx(), size.height * 0.5f))
                    drawCircle(accentColor, r, Offset(size.width - 5.dp.toPx(), size.height * 0.5f))
                }
                Text(
                    text = "SCOLD",
                    color = primaryColor,
                    fontSize = (height.value * 0.62f).sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.8.sp,
                    modifier = Modifier.padding(horizontal = 7.dp)
                )
            }
        }
        "Apex Mono" -> {
            androidx.compose.foundation.layout.Row(
                modifier = modifier,
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "SCOLD",
                    color = primaryColor,
                    fontSize = (height.value * 0.78f).sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    letterSpacing = (-0.5).sp
                )
                Box(
                    modifier = Modifier
                        .padding(bottom = 4.dp)
                        .width(6.dp)
                        .height((height.value * 0.68f).dp)
                        .graphicsLayer { rotationZ = 18f }
                        .background(accentColor, androidx.compose.foundation.shape.RoundedCornerShape(2.dp))
                )
            }
        }
        "Aperture Mark" -> {
            androidx.compose.foundation.layout.Row(
                modifier = modifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(7.dp)
            ) {
                Canvas(modifier = Modifier.size(height + 2.dp)) {
                    val r = size.minDimension * 0.44f
                    drawCircle(
                        color = accentColor,
                        radius = r,
                        style = Stroke(width = 2.3.dp.toPx())
                    )
                    drawCircle(color = primaryColor, radius = r * 0.36f)
                    drawLine(
                        color = accentColor,
                        start = Offset(size.width * 0.2f, size.height * 0.8f),
                        end = Offset(size.width * 0.8f, size.height * 0.2f),
                        strokeWidth = 1.6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                Text(
                    text = "Scold",
                    color = primaryColor,
                    fontSize = (height.value * 0.78f).sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.4).sp
                )
            }
        }
        "Gold Crest" -> {
            val gold = Brush.verticalGradient(listOf(Color(0xFFFFF3C7), Color(0xFFF5B942), Color(0xFFC27F1E)))
            androidx.compose.foundation.layout.Row(
                modifier = modifier,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(5.dp)
            ) {
                ScoldWordmark(
                    height = height,
                    primaryColor = Color(0xFFFFE599),
                    accentColor = Color.White,
                    brushOverride = gold,
                    glowAlpha = 0.55f,
                    letterSpacingFactor = 1.06f
                )
            }
        }
        else -> { // "Cinema Slash"
            ScoldWordmark(
                modifier = modifier,
                height = height,
                primaryColor = primaryColor,
                accentColor = accentColor,
                glowAlpha = 0.42f,
                letterSpacingFactor = 1.04f
            )
        }
    }
}

/**
 * Unique bespoke bold geometric cinema display wordmark for "SCOLD".
 * Drawn as crisp resolution-independent vector strokes with a signature
 * diagonal aperture slash on the 'O'. Supports per-letter choreography,
 * stroke-draw progress, chromatic offsets, and sweeping specular sheen.
 */
@Composable
fun ScoldWordmark(
    modifier: Modifier = Modifier,
    height: Dp = 26.dp,
    primaryColor: Color = Color.White,
    accentColor: Color = Color(0xFFF5B942),
    brushOverride: Brush? = null,
    letterSpacingFactor: Float = 1.0f,
    strokeDrawProgress: Float = 1f,
    letterAlpha: (Int) -> Float = { 1f },
    letterOffsetY: (Int) -> Float = { 0f },
    letterScale: (Int) -> Float = { 1f },
    glowAlpha: Float = 0f,
    shimmerProgress: Float = -1f, // 0..1 sweeps diagonally across wordmark
    outlineOnly: Boolean = false
) {
    // Aspect ratio: total normalized width ~ 388, height = 100
    val aspect = (388f * (0.86f + 0.14f * letterSpacingFactor)) / 100f
    val totalWidth = height * aspect

    Canvas(
        modifier = modifier
            .width(totalWidth)
            .height(height)
    ) {
        val unit = size.height / 100f
        val strokeW = 16.5f * unit
        val gap = 14f * letterSpacingFactor * unit
        val widths = floatArrayOf(62f, 58f, 66f, 50f, 60f)
        val totalRawW = widths.sum() * unit + gap * (widths.size - 1)
        val startX = (size.width - totalRawW) * 0.5f

        var curX = startX
        for (i in 0..4) {
            val lw = widths[i] * unit
            val a = letterAlpha(i).coerceIn(0f, 1f)
            val oy = letterOffsetY(i) * size.height
            val sc = letterScale(i)
            val cx = curX + lw * 0.5f
            val cy = size.height * 0.5f + oy

            if (a > 0.005f) {
                val path = buildScoldGlyphPath(i, curX, unit, lw)
                withTransform({
                    translate(left = 0f, top = oy)
                    scale(scaleX = sc, scaleY = sc, pivot = Offset(cx, size.height * 0.5f))
                }) {
                    val drawPath = if (strokeDrawProgress < 0.999f) {
                        val pm = PathMeasure()
                        pm.setPath(path, false)
                        val partial = Path()
                        pm.getSegment(0f, pm.length * strokeDrawProgress.coerceIn(0f, 1f), partial, true)
                        partial
                    } else path

                    // Ambient soft glow pass behind letter
                    if (glowAlpha > 0.01f) {
                        drawPath(
                            path = drawPath,
                            color = (if (i == 2) accentColor else primaryColor).copy(alpha = (glowAlpha * a * 0.28f).coerceAtMost(0.5f)),
                            style = Stroke(width = strokeW * 1.95f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }

                    if (!outlineOnly) {
                        val baseBrush = brushOverride
                        if (baseBrush != null) {
                            drawPath(
                                path = drawPath,
                                brush = baseBrush,
                                alpha = a,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        } else {
                            drawPath(
                                path = drawPath,
                                color = primaryColor.copy(alpha = a),
                                style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    } else {
                        drawPath(
                            path = drawPath,
                            color = (if (i == 2) accentColor else primaryColor).copy(alpha = a),
                            style = Stroke(width = strokeW * 0.28f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }

                    // Signature diagonal cinema accent slash inside the 'O'
                    if (i == 2 && strokeDrawProgress > 0.55f) {
                        val slashA = (((strokeDrawProgress - 0.55f) / 0.45f).coerceIn(0f, 1f)) * a
                        val sx1 = curX + lw * 0.72f
                        val sy1 = 16f * unit
                        val sx2 = curX + lw * 0.28f
                        val sy2 = 84f * unit
                        drawLine(
                            color = accentColor.copy(alpha = slashA),
                            start = Offset(sx1, sy1),
                            end = Offset(sx2, sy2),
                            strokeWidth = strokeW * 0.52f,
                            cap = StrokeCap.Round
                        )
                    }

                    // Optional metallic highlight shimmer sweep across wordmark
                    if (shimmerProgress in 0f..1f && !outlineOnly) {
                        val sweepX = -size.width * 0.25f + size.width * 1.5f * shimmerProgress
                        val sweepBrush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.72f * a),
                                Color.Transparent
                            ),
                            start = Offset(sweepX - 42f * unit, 0f),
                            end = Offset(sweepX + 42f * unit, size.height)
                        )
                        drawPath(
                            path = drawPath,
                            brush = sweepBrush,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }
            }
            curX += lw + gap
        }
    }
}

private fun buildScoldGlyphPath(index: Int, x: Float, u: Float, w: Float): Path {
    val path = Path()
    val top = 12f * u
    val bot = 88f * u
    val mid = 50f * u
    when (index) {
        0 -> { // S — sculpted bold geometric cinema S
            path.moveTo(x + w * 0.86f, top + 12f * u)
            path.cubicTo(
                x + w * 0.78f, top - 2f * u,
                x + w * 0.14f, top - 2f * u,
                x + w * 0.14f, top + 20f * u
            )
            path.cubicTo(
                x + w * 0.14f, mid - 2f * u,
                x + w * 0.88f, mid - 2f * u,
                x + w * 0.88f, bot - 20f * u
            )
            path.cubicTo(
                x + w * 0.88f, bot + 2f * u,
                x + w * 0.22f, bot + 2f * u,
                x + w * 0.14f, bot - 12f * u
            )
        }
        1 -> { // C — wide crisp bold open arc
            path.addArc(
                oval = Rect(left = x + 6f * u, top = top, right = x + w + 8f * u, bottom = bot),
                startAngleDegrees = 42f,
                sweepAngleDegrees = 276f
            )
        }
        2 -> { // O — balanced bold cinema ring
            path.addOval(
                oval = Rect(left = x + 6f * u, top = top, right = x + w - 6f * u, bottom = bot)
            )
        }
        3 -> { // L — grounded sharp minimal bold L
            path.moveTo(x + 12f * u, top)
            path.lineTo(x + 12f * u, bot)
            path.lineTo(x + w - 6f * u, bot)
        }
        4 -> { // D — bold architectural arch D
            path.moveTo(x + 10f * u, top)
            path.lineTo(x + w * 0.42f, top)
            path.cubicTo(
                x + w * 1.00f, top,
                x + w * 1.00f, bot,
                x + w * 0.42f, bot
            )
            path.lineTo(x + 10f * u, bot)
            path.close()
        }
    }
    return path
}

/**
 * Pure-Kotlin procedural cinema audio synthesizer (zero bundled binary assets).
 * Plays a tailored stereo-quality 44.1 kHz PCM cue matching each opening animation.
 */
object StartupSoundSynthesizer {
    private const val SAMPLE_RATE = 44100

    @Volatile
    private var activeTrack: AudioTrack? = null

    fun stop() {
        runCatching {
            activeTrack?.let { tr ->
                if (tr.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    tr.stop()
                }
                tr.release()
            }
        }
        activeTrack = null
    }

    fun play(style: String) {
        Thread {
            runCatching {
                stop()
                val durationSec = when (style) {
                    "IMAX Letterbox" -> 1.85
                    "Film Reel Flare" -> 1.75
                    "Curtain Reveal" -> 1.90
                    else -> 1.65
                }
                val numSamples = (SAMPLE_RATE * durationSec).toInt()
                val pcm = ShortArray(numSamples)
                val rng = Random(style.hashCode())
                var phase1 = 0.0
                var phase2 = 0.0
                var lp = 0.0

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    val p = t / durationSec
                    var sample = 0.0

                    when (style) {
                        "IMAX Letterbox" -> {
                            // Dramatic low brassy sub drop + wide air sweep + resonant sting
                            val f = 78.0 * exp(-1.1 * t) + 34.0
                            phase1 += 2.0 * PI * f / SAMPLE_RATE
                            val sub = (sin(phase1) + 0.35 * sin(phase1 * 2.0) + 0.14 * sin(phase1 * 3.0))
                            val subEnv = attackRelease(t, 0.14, 0.72, durationSec) * 0.56
                            val chord = sin(2 * PI * 146.83 * t) * 0.18 + sin(2 * PI * 220.0 * t) * 0.14 + sin(2 * PI * 293.66 * t) * 0.10
                            val chordEnv = attackRelease((t - 0.18).coerceAtLeast(0.0), 0.18, 0.65, durationSec - 0.18)
                            val noise = rng.nextDouble(-1.0, 1.0)
                            lp = lp * 0.94 + noise * 0.06
                            val whoosh = lp * attackRelease(t, 0.25, 0.55, durationSec) * 0.35
                            sample = sub * subEnv + chord * chordEnv + whoosh
                        }
                        "Neon Pulse" -> {
                            // Clean synth pulse + shimmering ascending arpeggio chimes
                            val bass = sin(2 * PI * (55.0 + 18.0 * sin(2 * PI * 1.6 * t)) * t) * attackRelease(t, 0.08, 0.60, durationSec) * 0.34
                            val notes = doubleArrayOf(587.33, 880.0, 1174.66, 1318.51)
                            var arp = 0.0
                            for (n in notes.indices) {
                                val nt = t - (0.14 + n * 0.11)
                                if (nt > 0.0) {
                                    val e = exp(-4.2 * nt) * (1.0 - exp(-90.0 * nt))
                                    arp += (sin(2 * PI * notes[n] * nt) + 0.25 * sin(2 * PI * notes[n] * 2.0 * nt)) * e * 0.18
                                }
                            }
                            sample = bass + arp
                        }
                        "Curtain Reveal" -> {
                            // Soft velvet air swoosh + warm orchestral major-9th swell
                            val noise = rng.nextDouble(-1.0, 1.0)
                            lp = lp * 0.92 + noise * 0.08
                            val swoosh = lp * attackRelease(t, 0.32, 0.58, durationSec) * 0.42
                            val freqs = doubleArrayOf(130.81, 196.0, 246.94, 293.66, 392.0)
                            var pad = 0.0
                            for (idx in freqs.indices) {
                                val e = attackRelease((t - 0.12 - idx * 0.04).coerceAtLeast(0.0), 0.28, 0.72, durationSec)
                                pad += sin(2 * PI * freqs[idx] * t) * e * (0.13 / (1.0 + idx * 0.12))
                            }
                            sample = swoosh + pad
                        }
                        "Film Reel Flare" -> {
                            // Vintage subtle shutter clicks settling into a lush warm cinema chord
                            var clicks = 0.0
                            if (t < 0.48) {
                                val tickPos = (t * 16.0) % 1.0
                                if (tickPos < 0.06) {
                                    clicks = rng.nextDouble(-1.0, 1.0) * (1.0 - tickPos / 0.06) * 0.16 * (1.0 - t / 0.52)
                                }
                            }
                            val warmT = (t - 0.28).coerceAtLeast(0.0)
                            val wEnv = attackRelease(warmT, 0.18, 0.66, durationSec - 0.28)
                            val chord = (sin(2 * PI * 110.0 * t) * 0.28 + sin(2 * PI * 164.81 * t) * 0.18 + sin(2 * PI * 220.0 * t) * 0.14 + sin(2 * PI * 329.63 * t) * 0.09) * wEnv
                            sample = clicks + chord
                        }
                        "Prism Split" -> {
                            // Sparkling crystal glass harmonics + delicate low thump
                            val thump = sin(2 * PI * (68.0 * exp(-3.5 * t) + 38.0) * t) * exp(-4.8 * t) * 0.44
                            val chimes = doubleArrayOf(659.25, 830.61, 987.77, 1318.51, 1661.22)
                            var sparkle = 0.0
                            for (c in chimes.indices) {
                                val ct = t - (0.06 + c * 0.065)
                                if (ct > 0.0) {
                                    val e = exp(-3.6 * ct) * (1.0 - exp(-120.0 * ct))
                                    sparkle += sin(2 * PI * chimes[c] * ct) * e * 0.13
                                }
                            }
                            sample = thump + sparkle
                        }
                        "Obsidian Rise" -> {
                            // Deep atmospheric swell + rising glassy harmonic tones
                            val f = 44.0 + 18.0 * p.pow(1.4)
                            phase2 += 2.0 * PI * f / SAMPLE_RATE
                            val drone = sin(phase2) * attackRelease(t, 0.30, 0.60, durationSec) * 0.40
                            val bellT = (t - 0.36).coerceAtLeast(0.0)
                            val bell = if (t > 0.36) (sin(2 * PI * 523.25 * bellT) * 0.16 + sin(2 * PI * 783.99 * bellT) * 0.10) * exp(-3.4 * bellT) else 0.0
                            sample = drone + bell
                        }
                        "Golden Horizon" -> {
                            // Warm luminous fifth swell with airy shimmer
                            val env = attackRelease(t, 0.26, 0.65, durationSec)
                            val fifth = sin(2 * PI * 146.83 * t) * 0.24 + sin(2 * PI * 220.0 * t) * 0.18 + sin(2 * PI * 293.66 * t) * 0.12 + sin(2 * PI * 440.0 * t) * 0.08
                            val shimmer = sin(2 * PI * 880.0 * t) * attackRelease((t - 0.25).coerceAtLeast(0.0), 0.22, 0.72, durationSec) * 0.07
                            sample = (fifth + shimmer) * env
                        }
                        else -> { // "Cinema Glow" — iconic warm sub bloom + crisp chime
                            val f = 62.0 * exp(-0.9 * t) + 38.0
                            phase1 += 2.0 * PI * f / SAMPLE_RATE
                            val sub = sin(phase1) * attackRelease(t, 0.12, 0.62, durationSec) * 0.50
                            val chimeT = (t - 0.16).coerceAtLeast(0.0)
                            val chime = if (t > 0.16) {
                                (sin(2 * PI * 523.25 * chimeT) * 0.17 +
                                    sin(2 * PI * 659.25 * chimeT) * 0.12 +
                                    sin(2 * PI * 783.99 * chimeT) * 0.11 +
                                    sin(2 * PI * 1046.5 * chimeT) * 0.06) *
                                    exp(-2.8 * chimeT) * (1.0 - exp(-65.0 * chimeT))
                            } else 0.0
                            val noise = rng.nextDouble(-1.0, 1.0)
                            lp = lp * 0.95 + noise * 0.05
                            val air = lp * attackRelease(t, 0.20, 0.45, durationSec) * 0.22
                            sample = sub + chime + air
                        }
                    }

                    // Master gentle tail fade + soft clip
                    val masterFade = if (p > 0.84) ((1.0 - p) / 0.16).coerceIn(0.0, 1.0) else 1.0
                    val soft = tanh(sample * 1.15) * masterFade * 0.78
                    pcm[i] = (soft * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }

                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                val format = AudioFormat.Builder()
                    .setSampleRate(SAMPLE_RATE)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
                val byteSize = pcm.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(attrs)
                    .setAudioFormat(format)
                    .setBufferSizeInBytes(byteSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                activeTrack = track
                track.write(pcm, 0, pcm.size)
                track.play()
                Thread.sleep((durationSec * 1000).toLong() + 180L)
                if (activeTrack === track) {
                    runCatching { track.stop() }
                    runCatching { track.release() }
                    activeTrack = null
                } else {
                    runCatching { track.release() }
                }
            }
        }.start()
    }

    private fun attackRelease(t: Double, attack: Double, sustainEnd: Double, total: Double): Double {
        if (t <= 0.0) return 0.0
        return when {
            t < attack -> (t / attack).pow(0.85)
            t < sustainEnd * total -> 1.0
            else -> {
                val rem = (total - sustainEnd * total).coerceAtLeast(0.05)
                (1.0 - (t - sustainEnd * total) / rem).coerceIn(0.0, 1.0).pow(1.6)
            }
        }
    }
}

/**
 * Full-screen butter-smooth cinematic opening overlay featuring 8 unique
 * animated introductions using the bespoke SCOLD display wordmark + sound.
 * Tap anywhere to skip instantly.
 */
@Composable
fun CinematicSplashOverlay(
    style: String,
    soundEnabled: Boolean,
    accentColor: Color,
    onFinished: () -> Unit
) {
    val progress = remember { Animatable(0f) }
    val safeStyle = if (style in STARTUP_ANIMATION_STYLES) style else STARTUP_ANIMATION_STYLES.first()
    val cinemaEase = remember { CubicBezierEasing(0.16f, 1f, 0.3f, 1f) }

    LaunchedEffect(safeStyle) {
        if (soundEnabled) {
            StartupSoundSynthesizer.play(safeStyle)
        }
        val durationMs = when (safeStyle) {
            "IMAX Letterbox" -> 1950
            "Curtain Reveal" -> 2000
            "Obsidian Rise" -> 1900
            else -> 1800
        }
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = durationMs, easing = LinearEasing)
        )
        delay(120L)
        onFinished()
    }

    val t = progress.value

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF06070A))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                StartupSoundSynthesizer.stop()
                onFinished()
            },
        contentAlignment = Alignment.Center
    ) {
        when (safeStyle) {
            "IMAX Letterbox" -> {
                val flare = ((t - 0.10f) / 0.50f).coerceIn(0f, 1f)
                val reveal = cinemaEase.transform(((t - 0.18f) / 0.56f).coerceIn(0f, 1f))
                val barClose = cinemaEase.transform((t / 0.34f).coerceIn(0f, 1f))
                val sheen = ((t - 0.42f) / 0.46f).coerceIn(0f, 1f)
                val zoom = 0.84f + 0.22f * cinemaEase.transform(t)

                Canvas(Modifier.fillMaxSize()) {
                    // Wide anamorphic horizon lens flare
                    val fw = size.width * (0.25f + 1.1f * flare)
                    val fa = (1f - abs(t - 0.45f) * 2.1f).coerceIn(0f, 1f)
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF6BB2FF).copy(alpha = 0.34f * fa),
                                accentColor.copy(alpha = 0.14f * fa),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.5f),
                            radius = size.width * 0.65f
                        )
                    )
                    drawRect(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = 0.8f * fa), Color(0xFF9AC8FF).copy(alpha = 0.65f * fa), Color.Transparent),
                            startX = (size.width - fw) * 0.5f,
                            endX = (size.width + fw) * 0.5f
                        ),
                        topLeft = Offset((size.width - fw) * 0.5f, size.height * 0.5f - 1.5.dp.toPx()),
                        size = Size(fw, 3.dp.toPx())
                    )
                }

                Box(
                    modifier = Modifier.graphicsLayer {
                        scaleX = zoom
                        scaleY = zoom
                        alpha = reveal
                    },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ScoldWordmark(
                            height = 46.dp,
                            primaryColor = Color.White,
                            accentColor = Color(0xFF8CC5FF),
                            letterSpacingFactor = 1.45f - 0.35f * reveal,
                            glowAlpha = 0.85f * reveal,
                            shimmerProgress = if (t > 0.40f) sheen else -1f
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "CINEMA EXPERIENCE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 5.sp,
                            color = Color.White.copy(alpha = 0.45f * reveal)
                        )
                    }
                }

                // Opening letterbox shutters
                val barFraction = (0.5f * (1f - barClose) + 0.11f * barClose).coerceIn(0f, 0.5f)
                Canvas(Modifier.fillMaxSize()) {
                    val bh = size.height * barFraction
                    drawRect(Color.Black, topLeft = Offset.Zero, size = Size(size.width, bh))
                    drawRect(Color.Black, topLeft = Offset(0f, size.height - bh), size = Size(size.width, bh))
                }
            }

            "Neon Pulse" -> {
                val drawP = cinemaEase.transform((t / 0.52f).coerceIn(0f, 1f))
                val fillP = cinemaEase.transform(((t - 0.44f) / 0.34f).coerceIn(0f, 1f))
                val pulse = (sin(t * PI * 4.0) * 0.5 + 0.5).toFloat()
                val neonA = Color(0xFF00E5FF)
                val neonB = Color(0xFFFF2E93)

                Canvas(Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(neonA.copy(alpha = 0.18f + 0.12f * pulse), Color.Transparent),
                            center = Offset(size.width * 0.35f, size.height * 0.48f),
                            radius = size.width * 0.65f
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(neonB.copy(alpha = 0.16f + 0.12f * pulse), Color.Transparent),
                            center = Offset(size.width * 0.68f, size.height * 0.52f),
                            radius = size.width * 0.6f
                        )
                    )
                }

                Box(contentAlignment = Alignment.Center) {
                    // Neon trace outline layer
                    ScoldWordmark(
                        height = 48.dp,
                        primaryColor = neonA,
                        accentColor = neonB,
                        strokeDrawProgress = drawP,
                        glowAlpha = 1.0f,
                        outlineOnly = true
                    )
                    // Igniting luminous solid fill
                    if (fillP > 0.01f) {
                        ScoldWordmark(
                            height = 48.dp,
                            primaryColor = Color.White,
                            accentColor = neonB,
                            glowAlpha = 0.9f * fillP,
                            shimmerProgress = ((t - 0.55f) / 0.38f).coerceIn(-1f, 1f),
                            letterAlpha = { fillP }
                        )
                    }
                }
            }

            "Curtain Reveal" -> {
                val curtainOpen = cinemaEase.transform(((t - 0.12f) / 0.62f).coerceIn(0f, 1f))
                val rise = cinemaEase.transform(((t - 0.22f) / 0.52f).coerceIn(0f, 1f))
                val sheen = ((t - 0.50f) / 0.42f).coerceIn(0f, 1f)

                Box(
                    modifier = Modifier.fillMaxSize().background(
                        Brush.radialGradient(
                            listOf(Color(0xFF281E12), Color(0xFF06070A))
                        )
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier.graphicsLayer {
                            translationY = (1f - rise) * 48f
                            alpha = rise
                            scaleX = 0.94f + 0.06f * rise
                            scaleY = 0.94f + 0.06f * rise
                        }
                    ) {
                        ScoldWordmark(
                            height = 46.dp,
                            primaryColor = Color(0xFFFDF7EC),
                            accentColor = Color(0xFFF5B942),
                            glowAlpha = 0.72f * rise,
                            shimmerProgress = if (t > 0.48f) sheen else -1f
                        )
                    }

                    // Dual velvet curtain panels splitting apart
                    Canvas(Modifier.fillMaxSize()) {
                        val half = size.width * 0.5f * (1f - curtainOpen)
                        if (half > 1f) {
                            drawRect(
                                brush = Brush.horizontalGradient(listOf(Color(0xFF0A0908), Color(0xFF1A1614))),
                                topLeft = Offset.Zero,
                                size = Size(half, size.height)
                            )
                            drawRect(
                                brush = Brush.horizontalGradient(listOf(Color(0xFF1A1614), Color(0xFF0A0908))),
                                topLeft = Offset(size.width - half, 0f),
                                size = Size(half, size.height)
                            )
                            // Thin gold light seam glowing along inner edge
                            val seamA = (1f - curtainOpen * 0.7f).coerceIn(0f, 1f)
                            drawRect(
                                color = Color(0xFFF5B942).copy(alpha = 0.55f * seamA),
                                topLeft = Offset(half - 1.dp.toPx(), 0f),
                                size = Size(2.dp.toPx(), size.height)
                            )
                            drawRect(
                                color = Color(0xFFF5B942).copy(alpha = 0.55f * seamA),
                                topLeft = Offset(size.width - half - 1.dp.toPx(), 0f),
                                size = Size(2.dp.toPx(), size.height)
                            )
                        }
                    }
                }
            }

            "Film Reel Flare" -> {
                val focus = cinemaEase.transform((t / 0.58f).coerceIn(0f, 1f))
                val flash = (exp(-((t - 0.30f) * 9f).pow(2f))).coerceIn(0f, 1f)
                val sheen = ((t - 0.46f) / 0.42f).coerceIn(0f, 1f)

                Canvas(Modifier.fillMaxSize()) {
                    // Subtle film sprocket rail markers along top & bottom edges
                    val scroll = t * 220f
                    val step = 48.dp.toPx()
                    var x = -(scroll % step)
                    while (x < size.width + step) {
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.14f * (1f - 0.5f * t)),
                            topLeft = Offset(x, 22.dp.toPx()),
                            size = Size(22.dp.toPx(), 14.dp.toPx()),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        )
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.14f * (1f - 0.5f * t)),
                            topLeft = Offset(x, size.height - 36.dp.toPx()),
                            size = Size(22.dp.toPx(), 14.dp.toPx()),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        )
                        x += step
                    }
                    // Warm projector flash flare
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFFD89B).copy(alpha = 0.36f * flash), Color.Transparent),
                            center = Offset(size.width * 0.5f, size.height * 0.5f),
                            radius = size.width * 0.72f
                        )
                    )
                    // Hairline frame crosshair brackets
                    val m = 28.dp.toPx() + (1f - focus) * 18.dp.toPx()
                    val bl = 26.dp.toPx()
                    val c = Color.White.copy(alpha = 0.28f * focus)
                    drawLine(c, Offset(m, m), Offset(m + bl, m), 1.5.dp.toPx())
                    drawLine(c, Offset(m, m), Offset(m, m + bl), 1.5.dp.toPx())
                    drawLine(c, Offset(size.width - m, size.height - m), Offset(size.width - m - bl, size.height - m), 1.5.dp.toPx())
                    drawLine(c, Offset(size.width - m, size.height - m), Offset(size.width - m, size.height - bl), 1.5.dp.toPx())
                }

                Box(
                    modifier = Modifier.graphicsLayer {
                        scaleX = 1.18f - 0.18f * focus
                        scaleY = 1.18f - 0.18f * focus
                        alpha = focus
                    }
                ) {
                    ScoldWordmark(
                        height = 46.dp,
                        primaryColor = Color(0xFFFFF8EE),
                        accentColor = Color(0xFFE69D38),
                        glowAlpha = 0.65f * focus,
                        shimmerProgress = if (t > 0.44f) sheen else -1f
                    )
                }
            }

            "Prism Split" -> {
                val converge = cinemaEase.transform(((t - 0.08f) / 0.56f).coerceIn(0f, 1f))
                val splitPx = (1f - converge) * 58f
                val ringP = ((t - 0.42f) / 0.52f).coerceIn(0f, 1f)

                Canvas(Modifier.fillMaxSize()) {
                    if (ringP > 0.01f && ringP < 0.99f) {
                        val r = size.width * (0.08f + 0.72f * ringP)
                        drawCircle(
                            color = Color.White.copy(alpha = (1f - ringP) * 0.28f),
                            radius = r,
                            style = Stroke(width = (3f * (1f - ringP) + 0.5f).dp.toPx())
                        )
                    }
                }

                Box(contentAlignment = Alignment.Center) {
                    if (splitPx > 0.8f) {
                        Box(Modifier.graphicsLayer { translationX = -splitPx; alpha = (0.72f * (1f - converge) + 0.0f).coerceIn(0f, 0.75f) }) {
                            ScoldWordmark(height = 48.dp, primaryColor = Color(0xFFFF3B6B), accentColor = Color(0xFFFF3B6B))
                        }
                        Box(Modifier.graphicsLayer { translationX = splitPx; alpha = (0.72f * (1f - converge) + 0.0f).coerceIn(0f, 0.75f) }) {
                            ScoldWordmark(height = 48.dp, primaryColor = Color(0xFF00E5FF), accentColor = Color(0xFF00E5FF))
                        }
                    }
                    ScoldWordmark(
                        height = 48.dp,
                        primaryColor = Color.White,
                        accentColor = accentColor,
                        glowAlpha = 0.72f * converge,
                        shimmerProgress = ((t - 0.50f) / 0.40f).coerceIn(-1f, 1f),
                        letterAlpha = { (0.25f + 0.75f * converge).coerceIn(0f, 1f) }
                    )
                }
            }

            "Obsidian Rise" -> {
                val sheen = ((t - 0.58f) / 0.36f).coerceIn(0f, 1f)
                val lineP = cinemaEase.transform((t / 0.38f).coerceIn(0f, 1f))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier.clipToBounds(),
                        contentAlignment = Alignment.Center
                    ) {
                        ScoldWordmark(
                            height = 50.dp,
                            primaryColor = Color.White,
                            accentColor = Color(0xFFF5B942),
                            letterAlpha = { idx ->
                                cinemaEase.transform(((t - idx * 0.08f) / 0.32f).coerceIn(0f, 1f))
                            },
                            letterOffsetY = { idx ->
                                val lp = cinemaEase.transform(((t - idx * 0.08f) / 0.38f).coerceIn(0f, 1f))
                                (1f - lp) * 1.15f
                            },
                            glowAlpha = 0.55f * ((t - 0.35f) / 0.45f).coerceIn(0f, 1f),
                            shimmerProgress = if (t > 0.56f) sheen else -1f
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Canvas(Modifier.width(220.dp).height(2.dp)) {
                        val lw = size.width * lineP
                        drawRect(
                            brush = Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.55f), Color.Transparent)),
                            topLeft = Offset((size.width - lw) * 0.5f, 0f),
                            size = Size(lw, size.height)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    // Subtle dark mirror reflection under the horizon line
                    Box(
                        modifier = Modifier
                            .alpha(0.18f * cinemaEase.transform(((t - 0.36f) / 0.44f).coerceIn(0f, 1f)))
                            .graphicsLayer { scaleY = -0.62f }
                    ) {
                        ScoldWordmark(
                            height = 50.dp,
                            primaryColor = Color.White,
                            accentColor = Color(0xFFF5B942)
                        )
                    }
                }
            }

            "Golden Horizon" -> {
                val arcP = cinemaEase.transform((t / 0.58f).coerceIn(0f, 1f))
                val wordP = cinemaEase.transform(((t - 0.22f) / 0.52f).coerceIn(0f, 1f))
                val sheen = ((t - 0.48f) / 0.46f).coerceIn(0f, 1f)
                val goldBrush = Brush.verticalGradient(listOf(Color(0xFFFFF0C2), Color(0xFFF5B942), Color(0xFFB8761A)))

                Canvas(Modifier.fillMaxSize()) {
                    val r = size.width * 0.38f
                    val center = Offset(size.width * 0.5f, size.height * 0.5f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFF5B942).copy(alpha = 0.26f * arcP), Color.Transparent),
                            center = center,
                            radius = r * 1.45f
                        )
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(Color.Transparent, Color(0xFFFFDF8A), Color(0xFFF5B942), Color.Transparent)
                        ),
                        startAngle = -180f + 90f * (1f - arcP),
                        sweepAngle = 360f * arcP,
                        useCenter = false,
                        topLeft = Offset(center.x - r, center.y - r),
                        size = Size(r * 2f, r * 2f),
                        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                Box(
                    modifier = Modifier.graphicsLayer {
                        scaleX = 0.88f + 0.12f * wordP
                        scaleY = 0.88f + 0.12f * wordP
                        alpha = wordP
                    }
                ) {
                    ScoldWordmark(
                        height = 48.dp,
                        primaryColor = Color(0xFFFFE599),
                        accentColor = Color.White,
                        brushOverride = goldBrush,
                        letterSpacingFactor = 1.32f - 0.26f * wordP,
                        glowAlpha = 0.82f * wordP,
                        shimmerProgress = if (t > 0.46f) sheen else -1f
                    )
                }
            }

            else -> { // "Cinema Glow"
                val reveal = cinemaEase.transform((t / 0.56f).coerceIn(0f, 1f))
                val bloom = cinemaEase.transform(((t - 0.08f) / 0.65f).coerceIn(0f, 1f))
                val sheen = ((t - 0.38f) / 0.48f).coerceIn(0f, 1f)

                Canvas(Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.26f * bloom),
                                Color.White.copy(alpha = 0.06f * bloom),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.5f),
                            radius = size.width * (0.28f + 0.48f * bloom)
                        )
                    )
                }

                Box(
                    modifier = Modifier.graphicsLayer {
                        scaleX = 0.84f + 0.16f * reveal
                        scaleY = 0.84f + 0.16f * reveal
                        alpha = reveal
                    }
                ) {
                    ScoldWordmark(
                        height = 50.dp,
                        primaryColor = Color.White,
                        accentColor = accentColor,
                        letterSpacingFactor = 1.42f - 0.36f * reveal,
                        glowAlpha = 0.90f * reveal,
                        shimmerProgress = if (t > 0.36f) sheen else -1f
                    )
                }
            }
        }
    }
}
