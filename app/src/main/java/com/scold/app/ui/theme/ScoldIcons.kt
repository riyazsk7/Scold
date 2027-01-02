package com.scold.app.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Clean geometric stroke icon set adapted to match handset-store's crisp 1.85dp icon language.
 * Uniform rounded/crisp stroke weight across navigation, media controls, sheets, and settings.
 */
enum class ScoldIconKind {
    // Navigation
    HOME,
    HOME_FILLED,
    SEARCH,
    LIBRARY,
    LIBRARY_FILLED,
    SETTINGS,
    EXTENSIONS,
    PROFILE,
    // Actions
    BACK,
    CLOSE,
    CHEVRON_RIGHT,
    CHEVRON_DOWN,
    SHARE,
    BOOKMARK,
    BOOKMARK_FILLED,
    DOWNLOAD,
    CHECK,
    CHECK_CIRCLE,
    ADD,
    REMOVE,
    TRASH,
    REFRESH,
    MORE,
    INFO,
    FILTER,
    SORT,
    EXTERNAL,
    LOCK,
    UNLOCK,
    // Media / Player
    PLAY,
    PLAY_FILLED,
    PAUSE,
    SKIP_BACK,
    SKIP_FORWARD,
    NEXT,
    PREV,
    SOURCES,
    EPISODES,
    SUBTITLES,
    AUDIO,
    SPEED,
    ASPECT,
    PIP,
    ROTATE,
    BRIGHTNESS,
    VOLUME,
    FULLSCREEN,
    HISTORY,
    MOVIE,
    SERIES,
    ANIME,
    LIVE,
    SPARKLES,
    STAR,
    GLOBE,
    SHIELD,
    BOLT,
    PALETTE,
    EYE,
    EYE_OFF,
    BELL,
    DATABASE,
    SYNC,
    SLIDERS
}

@Composable
fun ScoldIcon(
    kind: ScoldIconKind,
    tint: Color,
    size: Dp = 20.dp,
    strokeWidth: Dp = 1.85.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val sw = strokeWidth.toPx()
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val sharpStroke = Stroke(width = sw, cap = StrokeCap.Square, join = StrokeJoin.Miter)
        val w = this.size.width
        val h = this.size.height

        when (kind) {
            ScoldIconKind.HOME -> {
                val b = w * 0.29f
                val r = CornerRadius(w * 0.06f, w * 0.06f)
                drawRoundRect(tint, Offset(w * 0.14f, h * 0.14f), Size(b, b), r, style = stroke)
                drawRoundRect(tint, Offset(w * 0.57f, h * 0.14f), Size(b, b), r, style = stroke)
                drawRoundRect(tint, Offset(w * 0.14f, h * 0.57f), Size(b, b), r, style = stroke)
                drawRoundRect(tint, Offset(w * 0.57f, h * 0.57f), Size(b, b), r, style = stroke)
            }
            ScoldIconKind.HOME_FILLED -> {
                val b = w * 0.29f
                val r = CornerRadius(w * 0.06f, w * 0.06f)
                drawRoundRect(tint, Offset(w * 0.14f, h * 0.14f), Size(b, b), r, style = Fill)
                drawRoundRect(tint, Offset(w * 0.57f, h * 0.14f), Size(b, b), r, style = Fill)
                drawRoundRect(tint, Offset(w * 0.14f, h * 0.57f), Size(b, b), r, style = Fill)
                drawRoundRect(tint, Offset(w * 0.57f, h * 0.57f), Size(b, b), r, style = stroke)
            }
            ScoldIconKind.SEARCH -> {
                drawCircle(tint, radius = w * 0.26f, center = Offset(w * 0.43f, h * 0.43f), style = stroke)
                drawLine(tint, Offset(w * 0.62f, h * 0.62f), Offset(w * 0.84f, h * 0.84f), sw, StrokeCap.Round)
            }
            ScoldIconKind.LIBRARY, ScoldIconKind.BOOKMARK -> {
                val p = Path().apply {
                    moveTo(w * 0.26f, h * 0.16f)
                    lineTo(w * 0.74f, h * 0.16f)
                    lineTo(w * 0.74f, h * 0.85f)
                    lineTo(w * 0.50f, h * 0.66f)
                    lineTo(w * 0.26f, h * 0.85f)
                    close()
                }
                drawPath(p, tint, style = stroke)
            }
            ScoldIconKind.LIBRARY_FILLED, ScoldIconKind.BOOKMARK_FILLED -> {
                val p = Path().apply {
                    moveTo(w * 0.26f, h * 0.16f)
                    lineTo(w * 0.74f, h * 0.16f)
                    lineTo(w * 0.74f, h * 0.85f)
                    lineTo(w * 0.50f, h * 0.66f)
                    lineTo(w * 0.26f, h * 0.85f)
                    close()
                }
                drawPath(p, tint, style = Fill)
            }
            ScoldIconKind.SETTINGS -> {
                drawCircle(tint, radius = w * 0.15f, center = Offset(w * 0.50f, h * 0.50f), style = stroke)
                drawCircle(tint, radius = w * 0.30f, center = Offset(w * 0.50f, h * 0.50f), style = Stroke(sw * 0.75f))
                val pts = listOf(
                    Offset(w * 0.50f, h * 0.11f) to Offset(w * 0.50f, h * 0.21f),
                    Offset(w * 0.50f, h * 0.79f) to Offset(w * 0.50f, h * 0.89f),
                    Offset(w * 0.11f, h * 0.50f) to Offset(w * 0.21f, h * 0.50f),
                    Offset(w * 0.79f, h * 0.50f) to Offset(w * 0.89f, h * 0.50f),
                    Offset(w * 0.22f, h * 0.22f) to Offset(w * 0.30f, h * 0.30f),
                    Offset(w * 0.70f, h * 0.70f) to Offset(w * 0.78f, h * 0.78f),
                    Offset(w * 0.78f, h * 0.22f) to Offset(w * 0.70f, h * 0.30f),
                    Offset(w * 0.30f, h * 0.70f) to Offset(w * 0.22f, h * 0.78f)
                )
                pts.forEach { (a, b) -> drawLine(tint, a, b, sw, StrokeCap.Round) }
            }
            ScoldIconKind.EXTENSIONS -> {
                val p = Path().apply {
                    moveTo(w * 0.20f, h * 0.32f)
                    lineTo(w * 0.50f, h * 0.16f)
                    lineTo(w * 0.80f, h * 0.32f)
                    lineTo(w * 0.80f, h * 0.68f)
                    lineTo(w * 0.50f, h * 0.84f)
                    lineTo(w * 0.20f, h * 0.68f)
                    close()
                }
                drawPath(p, tint, style = stroke)
                drawLine(tint, Offset(w * 0.20f, h * 0.32f), Offset(w * 0.50f, h * 0.48f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.80f, h * 0.32f), Offset(w * 0.50f, h * 0.48f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.50f, h * 0.48f), Offset(w * 0.50f, h * 0.84f), sw, StrokeCap.Round)
            }
            ScoldIconKind.PROFILE -> {
                drawCircle(tint, radius = w * 0.17f, center = Offset(w * 0.50f, h * 0.33f), style = stroke)
                drawArc(
                    tint, startAngle = 200f, sweepAngle = 140f, useCenter = false,
                    topLeft = Offset(w * 0.18f, h * 0.56f), size = Size(w * 0.64f, h * 0.52f), style = stroke
                )
            }
            ScoldIconKind.BACK -> {
                drawLine(tint, Offset(w * 0.78f, h * 0.50f), Offset(w * 0.22f, h * 0.50f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.45f, h * 0.26f), Offset(w * 0.22f, h * 0.50f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.45f, h * 0.74f), Offset(w * 0.22f, h * 0.50f), sw, StrokeCap.Round)
            }
            ScoldIconKind.CLOSE -> {
                drawLine(tint, Offset(w * 0.26f, h * 0.26f), Offset(w * 0.74f, h * 0.74f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.74f, h * 0.26f), Offset(w * 0.26f, h * 0.74f), sw, StrokeCap.Round)
            }
            ScoldIconKind.CHEVRON_RIGHT -> {
                val p = Path().apply {
                    moveTo(w * 0.38f, h * 0.24f)
                    lineTo(w * 0.64f, h * 0.50f)
                    lineTo(w * 0.38f, h * 0.76f)
                }
                drawPath(p, tint, style = stroke)
            }
            ScoldIconKind.CHEVRON_DOWN -> {
                val p = Path().apply {
                    moveTo(w * 0.24f, h * 0.38f)
                    lineTo(w * 0.50f, h * 0.64f)
                    lineTo(w * 0.76f, h * 0.38f)
                }
                drawPath(p, tint, style = stroke)
            }
            ScoldIconKind.SHARE -> {
                drawCircle(tint, w * 0.105f, Offset(w * 0.73f, h * 0.24f), style = stroke)
                drawCircle(tint, w * 0.105f, Offset(w * 0.27f, h * 0.50f), style = stroke)
                drawCircle(tint, w * 0.105f, Offset(w * 0.73f, h * 0.76f), style = stroke)
                drawLine(tint, Offset(w * 0.37f, h * 0.44f), Offset(w * 0.63f, h * 0.30f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.37f, h * 0.56f), Offset(w * 0.63f, h * 0.70f), sw, StrokeCap.Round)
            }
            ScoldIconKind.DOWNLOAD -> {
                drawLine(tint, Offset(w * 0.50f, h * 0.18f), Offset(w * 0.50f, h * 0.66f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.29f, h * 0.47f), Offset(w * 0.50f, h * 0.68f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.71f, h * 0.47f), Offset(w * 0.50f, h * 0.68f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.20f, h * 0.82f), Offset(w * 0.80f, h * 0.82f), sw, StrokeCap.Round)
            }
            ScoldIconKind.CHECK -> {
                val p = Path().apply {
                    moveTo(w * 0.22f, h * 0.52f)
                    lineTo(w * 0.42f, h * 0.72f)
                    lineTo(w * 0.79f, h * 0.30f)
                }
                drawPath(p, tint, style = stroke)
            }
            ScoldIconKind.CHECK_CIRCLE -> {
                drawCircle(tint, w * 0.34f, Offset(w * 0.50f, h * 0.50f), style = stroke)
                val p = Path().apply {
                    moveTo(w * 0.33f, h * 0.51f)
                    lineTo(w * 0.45f, h * 0.63f)
                    lineTo(w * 0.68f, h * 0.38f)
                }
                drawPath(p, tint, style = stroke)
            }
            ScoldIconKind.ADD -> {
                drawLine(tint, Offset(w * 0.50f, h * 0.22f), Offset(w * 0.50f, h * 0.78f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.22f, h * 0.50f), Offset(w * 0.78f, h * 0.50f), sw, StrokeCap.Round)
            }
            ScoldIconKind.REMOVE -> {
                drawLine(tint, Offset(w * 0.22f, h * 0.50f), Offset(w * 0.78f, h * 0.50f), sw, StrokeCap.Round)
            }
            ScoldIconKind.TRASH -> {
                drawLine(tint, Offset(w * 0.20f, h * 0.28f), Offset(w * 0.80f, h * 0.28f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.40f, h * 0.16f), Offset(w * 0.60f, h * 0.16f), sw, StrokeCap.Round)
                val p = Path().apply {
                    moveTo(w * 0.28f, h * 0.28f)
                    lineTo(w * 0.33f, h * 0.82f)
                    lineTo(w * 0.67f, h * 0.82f)
                    lineTo(w * 0.72f, h * 0.28f)
                }
                drawPath(p, tint, style = stroke)
                drawLine(tint, Offset(w * 0.44f, h * 0.44f), Offset(w * 0.44f, h * 0.68f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.56f, h * 0.44f), Offset(w * 0.56f, h * 0.68f), sw, StrokeCap.Round)
            }
            ScoldIconKind.REFRESH -> {
                drawArc(
                    tint, startAngle = 35f, sweepAngle = 290f, useCenter = false,
                    topLeft = Offset(w * 0.17f, h * 0.17f), size = Size(w * 0.66f, h * 0.66f), style = stroke
                )
                drawLine(tint, Offset(w * 0.71f, h * 0.23f), Offset(w * 0.84f, h * 0.34f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.84f, h * 0.19f), Offset(w * 0.84f, h * 0.34f), sw, StrokeCap.Round)
            }
            ScoldIconKind.MORE -> {
                drawCircle(tint, w * 0.065f, Offset(w * 0.24f, h * 0.50f), style = Fill)
                drawCircle(tint, w * 0.065f, Offset(w * 0.50f, h * 0.50f), style = Fill)
                drawCircle(tint, w * 0.065f, Offset(w * 0.76f, h * 0.50f), style = Fill)
            }
            ScoldIconKind.INFO -> {
                drawCircle(tint, w * 0.34f, Offset(w * 0.50f, h * 0.50f), style = stroke)
                drawCircle(tint, w * 0.045f, Offset(w * 0.50f, h * 0.34f), style = Fill)
                drawLine(tint, Offset(w * 0.50f, h * 0.48f), Offset(w * 0.50f, h * 0.70f), sw, StrokeCap.Round)
            }
            ScoldIconKind.FILTER -> {
                drawLine(tint, Offset(w * 0.16f, h * 0.28f), Offset(w * 0.84f, h * 0.28f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.27f, h * 0.50f), Offset(w * 0.73f, h * 0.50f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.40f, h * 0.72f), Offset(w * 0.60f, h * 0.72f), sw, StrokeCap.Round)
            }
            ScoldIconKind.SORT -> {
                drawLine(tint, Offset(w * 0.32f, h * 0.22f), Offset(w * 0.32f, h * 0.78f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.20f, h * 0.34f), Offset(w * 0.32f, h * 0.22f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.44f, h * 0.34f), Offset(w * 0.32f, h * 0.22f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.68f, h * 0.78f), Offset(w * 0.68f, h * 0.22f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.56f, h * 0.66f), Offset(w * 0.68f, h * 0.78f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.80f, h * 0.66f), Offset(w * 0.68f, h * 0.78f), sw, StrokeCap.Round)
            }
            ScoldIconKind.EXTERNAL -> {
                drawLine(tint, Offset(w * 0.56f, h * 0.18f), Offset(w * 0.82f, h * 0.18f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.82f, h * 0.18f), Offset(w * 0.82f, h * 0.44f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.82f, h * 0.18f), Offset(w * 0.44f, h * 0.56f), sw, StrokeCap.Round)
                val p = Path().apply {
                    moveTo(w * 0.46f, h * 0.24f)
                    lineTo(w * 0.20f, h * 0.24f)
                    lineTo(w * 0.20f, h * 0.80f)
                    lineTo(w * 0.76f, h * 0.80f)
                    lineTo(w * 0.76f, h * 0.54f)
                }
                drawPath(p, tint, style = stroke)
            }
            ScoldIconKind.LOCK -> {
                drawRoundRect(
                    tint, Offset(w * 0.22f, h * 0.44f), Size(w * 0.56f, h * 0.38f),
                    CornerRadius(w * 0.08f, w * 0.08f), style = stroke
                )
                drawArc(
                    tint, startAngle = 180f, sweepAngle = 180f, useCenter = false,
                    topLeft = Offset(w * 0.32f, h * 0.18f), size = Size(w * 0.36f, h * 0.42f), style = stroke
                )
            }
            ScoldIconKind.UNLOCK -> {
                drawRoundRect(
                    tint, Offset(w * 0.22f, h * 0.44f), Size(w * 0.56f, h * 0.38f),
                    CornerRadius(w * 0.08f, w * 0.08f), style = stroke
                )
                drawArc(
                    tint, startAngle = 180f, sweepAngle = 150f, useCenter = false,
                    topLeft = Offset(w * 0.32f, h * 0.16f), size = Size(w * 0.36f, h * 0.42f), style = stroke
                )
            }
            ScoldIconKind.PLAY -> {
                val p = Path().apply {
                    moveTo(w * 0.30f, h * 0.20f)
                    lineTo(w * 0.78f, h * 0.50f)
                    lineTo(w * 0.30f, h * 0.80f)
                    close()
                }
                drawPath(p, tint, style = stroke)
            }
            ScoldIconKind.PLAY_FILLED -> {
                val p = Path().apply {
                    moveTo(w * 0.28f, h * 0.18f)
                    lineTo(w * 0.80f, h * 0.50f)
                    lineTo(w * 0.28f, h * 0.82f)
                    close()
                }
                drawPath(p, tint, style = Fill)
            }
            ScoldIconKind.PAUSE -> {
                drawRoundRect(tint, Offset(w * 0.26f, h * 0.20f), Size(w * 0.16f, h * 0.60f), CornerRadius(w * 0.05f), style = Fill)
                drawRoundRect(tint, Offset(w * 0.58f, h * 0.20f), Size(w * 0.16f, h * 0.60f), CornerRadius(w * 0.05f), style = Fill)
            }
            ScoldIconKind.SKIP_BACK -> {
                drawArc(
                    tint, startAngle = 110f, sweepAngle = 250f, useCenter = false,
                    topLeft = Offset(w * 0.20f, h * 0.22f), size = Size(w * 0.60f, h * 0.60f), style = stroke
                )
                drawLine(tint, Offset(w * 0.36f, h * 0.15f), Offset(w * 0.22f, h * 0.26f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.36f, h * 0.34f), Offset(w * 0.22f, h * 0.26f), sw, StrokeCap.Round)
            }
            ScoldIconKind.SKIP_FORWARD -> {
                drawArc(
                    tint, startAngle = 180f, sweepAngle = 250f, useCenter = false,
                    topLeft = Offset(w * 0.20f, h * 0.22f), size = Size(w * 0.60f, h * 0.60f), style = stroke
                )
                drawLine(tint, Offset(w * 0.64f, h * 0.15f), Offset(w * 0.78f, h * 0.26f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.64f, h * 0.34f), Offset(w * 0.78f, h * 0.26f), sw, StrokeCap.Round)
            }
            ScoldIconKind.NEXT -> {
                val p = Path().apply {
                    moveTo(w * 0.24f, h * 0.22f)
                    lineTo(w * 0.64f, h * 0.50f)
                    lineTo(w * 0.24f, h * 0.78f)
                    close()
                }
                drawPath(p, tint, style = Fill)
                drawLine(tint, Offset(w * 0.74f, h * 0.22f), Offset(w * 0.74f, h * 0.78f), sw, StrokeCap.Round)
            }
            ScoldIconKind.PREV -> {
                val p = Path().apply {
                    moveTo(w * 0.76f, h * 0.22f)
                    lineTo(w * 0.36f, h * 0.50f)
                    lineTo(w * 0.76f, h * 0.78f)
                    close()
                }
                drawPath(p, tint, style = Fill)
                drawLine(tint, Offset(w * 0.26f, h * 0.22f), Offset(w * 0.26f, h * 0.78f), sw, StrokeCap.Round)
            }
            ScoldIconKind.SOURCES -> {
                val p1 = Path().apply {
                    moveTo(w * 0.50f, h * 0.18f)
                    lineTo(w * 0.84f, h * 0.36f)
                    lineTo(w * 0.50f, h * 0.54f)
                    lineTo(w * 0.16f, h * 0.36f)
                    close()
                }
                drawPath(p1, tint, style = stroke)
                val p2 = Path().apply {
                    moveTo(w * 0.16f, h * 0.52f)
                    lineTo(w * 0.50f, h * 0.70f)
                    lineTo(w * 0.84f, h * 0.52f)
                }
                drawPath(p2, tint, style = stroke)
                val p3 = Path().apply {
                    moveTo(w * 0.16f, h * 0.68f)
                    lineTo(w * 0.50f, h * 0.86f)
                    lineTo(w * 0.84f, h * 0.68f)
                }
                drawPath(p3, tint, style = stroke)
            }
            ScoldIconKind.EPISODES -> {
                drawLine(tint, Offset(w * 0.20f, h * 0.28f), Offset(w * 0.80f, h * 0.28f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.20f, h * 0.50f), Offset(w * 0.80f, h * 0.50f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.20f, h * 0.72f), Offset(w * 0.60f, h * 0.72f), sw, StrokeCap.Round)
            }
            ScoldIconKind.SUBTITLES -> {
                drawRoundRect(tint, Offset(w * 0.14f, h * 0.24f), Size(w * 0.72f, h * 0.52f), CornerRadius(w * 0.10f), style = stroke)
                drawLine(tint, Offset(w * 0.28f, h * 0.48f), Offset(w * 0.48f, h * 0.48f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.58f, h * 0.48f), Offset(w * 0.72f, h * 0.48f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.28f, h * 0.62f), Offset(w * 0.40f, h * 0.62f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.50f, h * 0.62f), Offset(w * 0.72f, h * 0.62f), sw, StrokeCap.Round)
            }
            ScoldIconKind.AUDIO, ScoldIconKind.VOLUME -> {
                val p = Path().apply {
                    moveTo(w * 0.20f, h * 0.40f)
                    lineTo(w * 0.36f, h * 0.40f)
                    lineTo(w * 0.54f, h * 0.24f)
                    lineTo(w * 0.54f, h * 0.76f)
                    lineTo(w * 0.36f, h * 0.60f)
                    lineTo(w * 0.20f, h * 0.60f)
                    close()
                }
                drawPath(p, tint, style = stroke)
                drawArc(tint, -50f, 100f, false, Offset(w * 0.56f, h * 0.34f), Size(w * 0.20f, h * 0.32f), style = stroke)
                drawArc(tint, -50f, 100f, false, Offset(w * 0.62f, h * 0.22f), Size(w * 0.26f, h * 0.56f), style = stroke)
            }
            ScoldIconKind.SPEED -> {
                drawArc(tint, 150f, 240f, false, Offset(w * 0.16f, h * 0.18f), Size(w * 0.68f, h * 0.68f), style = stroke)
                drawLine(tint, Offset(w * 0.50f, h * 0.56f), Offset(w * 0.70f, h * 0.36f), sw, StrokeCap.Round)
                drawCircle(tint, w * 0.055f, Offset(w * 0.50f, h * 0.56f), style = Fill)
            }
            ScoldIconKind.ASPECT, ScoldIconKind.FULLSCREEN -> {
                val c = w * 0.20f
                drawLine(tint, Offset(w * 0.18f, h * 0.18f + c), Offset(w * 0.18f, h * 0.18f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.18f, h * 0.18f), Offset(w * 0.18f + c, h * 0.18f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.82f - c, h * 0.18f), Offset(w * 0.82f, h * 0.18f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.82f, h * 0.18f), Offset(w * 0.82f, h * 0.18f + c), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.18f, h * 0.82f - c), Offset(w * 0.18f, h * 0.82f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.18f, h * 0.82f), Offset(w * 0.18f + c, h * 0.82f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.82f - c, h * 0.82f), Offset(w * 0.82f, h * 0.82f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.82f, h * 0.82f), Offset(w * 0.82f, h * 0.82f - c), sw, StrokeCap.Round)
            }
            ScoldIconKind.PIP -> {
                drawRoundRect(tint, Offset(w * 0.14f, h * 0.22f), Size(w * 0.72f, h * 0.56f), CornerRadius(w * 0.08f), style = stroke)
                drawRoundRect(tint, Offset(w * 0.48f, h * 0.48f), Size(w * 0.28f, h * 0.20f), CornerRadius(w * 0.04f), style = Fill)
            }
            ScoldIconKind.ROTATE -> {
                drawRoundRect(tint, Offset(w * 0.20f, h * 0.36f), Size(w * 0.60f, h * 0.42f), CornerRadius(w * 0.06f), style = stroke)
                drawArc(tint, -120f, 110f, false, Offset(w * 0.26f, h * 0.14f), Size(w * 0.48f, h * 0.36f), style = stroke)
            }
            ScoldIconKind.BRIGHTNESS -> {
                drawCircle(tint, w * 0.18f, Offset(w * 0.50f, h * 0.50f), style = stroke)
                for (i in 0 until 8) {
                    val ang = Math.toRadians((i * 45).toDouble())
                    val cos = kotlin.math.cos(ang).toFloat()
                    val sin = kotlin.math.sin(ang).toFloat()
                    drawLine(
                        tint,
                        Offset(w * 0.50f + cos * w * 0.29f, h * 0.50f + sin * h * 0.29f),
                        Offset(w * 0.50f + cos * w * 0.38f, h * 0.50f + sin * h * 0.38f),
                        sw, StrokeCap.Round
                    )
                }
            }
            ScoldIconKind.HISTORY -> {
                drawCircle(tint, w * 0.33f, Offset(w * 0.50f, h * 0.50f), style = stroke)
                drawLine(tint, Offset(w * 0.50f, h * 0.31f), Offset(w * 0.50f, h * 0.52f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.50f, h * 0.52f), Offset(w * 0.64f, h * 0.60f), sw, StrokeCap.Round)
            }
            ScoldIconKind.MOVIE -> {
                drawRoundRect(tint, Offset(w * 0.16f, h * 0.20f), Size(w * 0.68f, h * 0.60f), CornerRadius(w * 0.08f), style = stroke)
                drawLine(tint, Offset(w * 0.16f, h * 0.38f), Offset(w * 0.84f, h * 0.38f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.32f, h * 0.20f), Offset(w * 0.42f, h * 0.38f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.58f, h * 0.20f), Offset(w * 0.68f, h * 0.38f), sw, StrokeCap.Round)
            }
            ScoldIconKind.SERIES -> {
                drawRoundRect(tint, Offset(w * 0.16f, h * 0.24f), Size(w * 0.68f, h * 0.50f), CornerRadius(w * 0.08f), style = stroke)
                drawLine(tint, Offset(w * 0.32f, h * 0.82f), Offset(w * 0.68f, h * 0.82f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.50f, h * 0.74f), Offset(w * 0.50f, h * 0.82f), sw, StrokeCap.Round)
            }
            ScoldIconKind.ANIME -> {
                val p = Path().apply {
                    moveTo(w * 0.50f, h * 0.14f)
                    lineTo(w * 0.59f, h * 0.41f)
                    lineTo(w * 0.86f, h * 0.50f)
                    lineTo(w * 0.59f, h * 0.59f)
                    lineTo(w * 0.50f, h * 0.86f)
                    lineTo(w * 0.41f, h * 0.59f)
                    lineTo(w * 0.14f, h * 0.50f)
                    lineTo(w * 0.41f, h * 0.41f)
                    close()
                }
                drawPath(p, tint, style = stroke)
            }
            ScoldIconKind.LIVE -> {
                drawCircle(tint, w * 0.09f, Offset(w * 0.50f, h * 0.50f), style = Fill)
                drawArc(tint, -40f, 80f, false, Offset(w * 0.24f, h * 0.24f), Size(w * 0.52f, h * 0.52f), style = stroke)
                drawArc(tint, 140f, 80f, false, Offset(w * 0.24f, h * 0.24f), Size(w * 0.52f, h * 0.52f), style = stroke)
                drawArc(tint, -45f, 90f, false, Offset(w * 0.12f, h * 0.12f), Size(w * 0.76f, h * 0.76f), style = stroke)
                drawArc(tint, 135f, 90f, false, Offset(w * 0.12f, h * 0.12f), Size(w * 0.76f, h * 0.76f), style = stroke)
            }
            ScoldIconKind.SPARKLES -> {
                val p = Path().apply {
                    moveTo(w * 0.46f, h * 0.16f)
                    lineTo(w * 0.54f, h * 0.39f)
                    lineTo(w * 0.77f, h * 0.47f)
                    lineTo(w * 0.54f, h * 0.55f)
                    lineTo(w * 0.46f, h * 0.78f)
                    lineTo(w * 0.38f, h * 0.55f)
                    lineTo(w * 0.15f, h * 0.47f)
                    lineTo(w * 0.38f, h * 0.39f)
                    close()
                }
                drawPath(p, tint, style = stroke)
                drawLine(tint, Offset(w * 0.78f, h * 0.18f), Offset(w * 0.78f, h * 0.32f), sw * 0.85f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.71f, h * 0.25f), Offset(w * 0.85f, h * 0.25f), sw * 0.85f, StrokeCap.Round)
            }
            ScoldIconKind.STAR -> {
                val p = Path().apply {
                    moveTo(w * 0.50f, h * 0.16f)
                    lineTo(w * 0.60f, h * 0.38f)
                    lineTo(w * 0.84f, h * 0.41f)
                    lineTo(w * 0.66f, h * 0.57f)
                    lineTo(w * 0.71f, h * 0.81f)
                    lineTo(w * 0.50f, h * 0.69f)
                    lineTo(w * 0.29f, h * 0.81f)
                    lineTo(w * 0.34f, h * 0.57f)
                    lineTo(w * 0.16f, h * 0.41f)
                    lineTo(w * 0.40f, h * 0.38f)
                    close()
                }
                drawPath(p, tint, style = Fill)
            }
            ScoldIconKind.GLOBE -> {
                drawCircle(tint, w * 0.34f, Offset(w * 0.50f, h * 0.50f), style = stroke)
                drawOval(tint, Offset(w * 0.34f, h * 0.16f), Size(w * 0.32f, h * 0.68f), style = stroke)
                drawLine(tint, Offset(w * 0.16f, h * 0.50f), Offset(w * 0.84f, h * 0.50f), sw, StrokeCap.Round)
            }
            ScoldIconKind.SHIELD -> {
                val p = Path().apply {
                    moveTo(w * 0.50f, h * 0.15f)
                    lineTo(w * 0.80f, h * 0.27f)
                    lineTo(w * 0.80f, h * 0.52f)
                    cubicTo(w * 0.80f, h * 0.69f, w * 0.65f, h * 0.79f, w * 0.50f, h * 0.85f)
                    cubicTo(w * 0.35f, h * 0.79f, w * 0.20f, h * 0.69f, w * 0.20f, h * 0.52f)
                    lineTo(w * 0.20f, h * 0.27f)
                    close()
                }
                drawPath(p, tint, style = stroke)
            }
            ScoldIconKind.BOLT -> {
                val p = Path().apply {
                    moveTo(w * 0.54f, h * 0.14f)
                    lineTo(w * 0.24f, h * 0.54f)
                    lineTo(w * 0.50f, h * 0.54f)
                    lineTo(w * 0.44f, h * 0.86f)
                    lineTo(w * 0.76f, h * 0.44f)
                    lineTo(w * 0.50f, h * 0.44f)
                    close()
                }
                drawPath(p, tint, style = stroke)
            }
            ScoldIconKind.PALETTE -> {
                drawCircle(tint, w * 0.34f, Offset(w * 0.50f, h * 0.50f), style = stroke)
                drawCircle(tint, w * 0.055f, Offset(w * 0.38f, h * 0.40f), style = Fill)
                drawCircle(tint, w * 0.055f, Offset(w * 0.56f, h * 0.34f), style = Fill)
                drawCircle(tint, w * 0.055f, Offset(w * 0.66f, h * 0.50f), style = Fill)
                drawCircle(tint, w * 0.06f, Offset(w * 0.44f, h * 0.64f), style = Fill)
            }
            ScoldIconKind.EYE -> {
                val p = Path().apply {
                    moveTo(w * 0.14f, h * 0.50f)
                    quadraticTo(w * 0.50f, h * 0.16f, w * 0.86f, h * 0.50f)
                    quadraticTo(w * 0.50f, h * 0.84f, w * 0.14f, h * 0.50f)
                    close()
                }
                drawPath(p, tint, style = stroke)
                drawCircle(tint, w * 0.10f, Offset(w * 0.50f, h * 0.50f), style = stroke)
            }
            ScoldIconKind.EYE_OFF -> {
                val p = Path().apply {
                    moveTo(w * 0.16f, h * 0.50f)
                    quadraticTo(w * 0.50f, h * 0.20f, w * 0.84f, h * 0.50f)
                }
                drawPath(p, tint, style = stroke)
                drawLine(tint, Offset(w * 0.20f, h * 0.20f), Offset(w * 0.80f, h * 0.80f), sw, StrokeCap.Round)
            }
            ScoldIconKind.BELL -> {
                val p = Path().apply {
                    moveTo(w * 0.24f, h * 0.66f)
                    lineTo(w * 0.28f, h * 0.40f)
                    cubicTo(w * 0.28f, h * 0.24f, w * 0.72f, h * 0.24f, w * 0.72f, h * 0.40f)
                    lineTo(w * 0.76f, h * 0.66f)
                    close()
                }
                drawPath(p, tint, style = stroke)
                drawArc(tint, 0f, 180f, false, Offset(w * 0.40f, h * 0.66f), Size(w * 0.20f, h * 0.16f), style = stroke)
            }
            ScoldIconKind.DATABASE -> {
                drawOval(tint, Offset(w * 0.22f, h * 0.18f), Size(w * 0.56f, h * 0.20f), style = stroke)
                drawLine(tint, Offset(w * 0.22f, h * 0.28f), Offset(w * 0.22f, h * 0.72f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.78f, h * 0.28f), Offset(w * 0.78f, h * 0.72f), sw, StrokeCap.Round)
                drawArc(tint, 0f, 180f, false, Offset(w * 0.22f, h * 0.40f), Size(w * 0.56f, h * 0.20f), style = stroke)
                drawArc(tint, 0f, 180f, false, Offset(w * 0.22f, h * 0.62f), Size(w * 0.56f, h * 0.20f), style = stroke)
            }
            ScoldIconKind.SYNC -> {
                drawArc(tint, 20f, 140f, false, Offset(w * 0.18f, h * 0.18f), Size(w * 0.64f, h * 0.64f), style = stroke)
                drawArc(tint, 200f, 140f, false, Offset(w * 0.18f, h * 0.18f), Size(w * 0.64f, h * 0.64f), style = stroke)
                drawLine(tint, Offset(w * 0.73f, h * 0.40f), Offset(w * 0.83f, h * 0.56f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.27f, h * 0.60f), Offset(w * 0.17f, h * 0.44f), sw, StrokeCap.Round)
            }
            ScoldIconKind.SLIDERS -> {
                drawLine(tint, Offset(w * 0.16f, h * 0.30f), Offset(w * 0.84f, h * 0.30f), sw, StrokeCap.Round)
                drawCircle(tint, w * 0.085f, Offset(w * 0.36f, h * 0.30f), style = sharpStroke)
                drawLine(tint, Offset(w * 0.16f, h * 0.50f), Offset(w * 0.84f, h * 0.50f), sw, StrokeCap.Round)
                drawCircle(tint, w * 0.085f, Offset(w * 0.66f, h * 0.50f), style = sharpStroke)
                drawLine(tint, Offset(w * 0.16f, h * 0.70f), Offset(w * 0.84f, h * 0.70f), sw, StrokeCap.Round)
                drawCircle(tint, w * 0.085f, Offset(w * 0.44f, h * 0.70f), style = sharpStroke)
            }
        }
    }
}
