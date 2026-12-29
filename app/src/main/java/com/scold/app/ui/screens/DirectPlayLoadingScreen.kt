package com.scold.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Hd
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sd
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.StreamSource
import com.scold.app.data.store.SelectedSourceTempStore
import com.scold.app.ui.components.LiquidGlassPanel
import com.scold.app.ui.components.ScoldImage
import com.scold.app.ui.components.ScoldLogoImage
import com.scold.app.ui.components.adaptiveShadow
import com.scold.app.ui.components.liquidClickable
import com.scold.app.ui.components.rememberReducedMotion
import com.scold.app.ui.state.DirectPlayOverlayState
import com.scold.app.ui.theme.ScoldColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-screen cinematic loading screen matching the sleek centered reference layout:
 * - Floating top bar: Circular X button, centered ring-spinner status pill, right status + quality pill
 * - Center hero: Movie/show logo or classic serif uppercase title + glowing horizontal pill progress bar
 * - Bottom floating glass capsule dock with 5 distinct pills:
 *   Source, Auto, Checking..., Select Source (highlighted), and Cancel
 * - Smooth expandable Select Source drawer above the dock when manual selection is opened.
 * Supports 7 animated designs while defaulting to the exact reference layout ("Horizontal Dock").
 */
@Composable
fun DirectPlayLoadingScreen(
    overlay: DirectPlayOverlayState,
    loadingDesign: String = "Horizontal Dock",
    onCancel: () -> Unit,
    onOpenSourceSelection: () -> Unit,
    onRefreshSources: () -> Unit,
    onSelectStream: (StreamSource) -> Unit
) {
    BackHandler(onBack = onCancel)

    val reducedMotion = rememberReducedMotion()
    val transition = rememberInfiniteTransition(label = "dp_loader")

    val bgScale by if (reducedMotion) {
        remember { mutableFloatStateOf(1.01f) }
    } else {
        transition.animateFloat(
            initialValue = 1.00f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(
                animation = tween(14_000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "dp_bg_scale"
        )
    }

    val pulseAlpha by if (reducedMotion || !overlay.isFetching) {
        remember { mutableFloatStateOf(1f) }
    } else {
        transition.animateFloat(
            initialValue = 0.45f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "dp_pulse"
        )
    }

    val spinAngle by if (reducedMotion) {
        remember { mutableFloatStateOf(0f) }
    } else {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(1500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "dp_spin"
        )
    }

    val barProgress by if (reducedMotion || !overlay.isFetching) {
        remember { mutableFloatStateOf(if (overlay.streams.isNotEmpty()) 1f else 0.48f) }
    } else {
        transition.animateFloat(
            initialValue = 0.14f,
            targetValue = 0.92f,
            animationSpec = infiniteRepeatable(
                animation = tween(2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "dp_bar_progress"
        )
    }

    val shimmerShift by if (reducedMotion || !overlay.isFetching) {
        remember { mutableFloatStateOf(0.6f) }
    } else {
        transition.animateFloat(
            initialValue = -0.2f,
            targetValue = 1.2f,
            animationSpec = infiniteRepeatable(
                animation = tween(1500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "dp_shimmer"
        )
    }

    // Bracket-safe normalized matching using SelectedSourceTempStore
    val activeStream = remember(overlay.streams, overlay.lockedSourceKey) {
        val pref = overlay.lockedSourceKey?.trim().orEmpty()
        if (pref.isNotEmpty()) {
            SelectedSourceTempStore.findBestMatch(overlay.streams, pref)
                ?: overlay.streams.firstOrNull()
        } else {
            overlay.streams.firstOrNull()
        }
    }

    val displaySource = activeStream?.let { SelectedSourceTempStore.canonicalSourceKey(it) }
        ?: overlay.lockedSourceKey?.takeIf { it.isNotBlank() }
        ?: overlay.providerName.ifBlank { "Auto" }

    val displayQualityRaw = activeStream?.qualityLabel?.takeIf { it.isNotBlank() }
        ?: overlay.preferredQuality.takeIf { it.isNotBlank() }
        ?: "Auto"

    val displayQualityTag = when {
        displayQualityRaw.equals("4K", ignoreCase = true) || displayQualityRaw == "2160p" -> "4K UHD"
        displayQualityRaw.equals("Auto", ignoreCase = true) -> "AUTO"
        else -> displayQualityRaw.uppercase()
    }

    val displaySize = when {
        activeStream != null && !activeStream.sizeLabel.isNullOrBlank() -> activeStream.sizeLabel
        activeStream?.isM3u8 == true -> "HLS"
        activeStream?.isDash == true -> "DASH"
        activeStream != null -> "Direct"
        overlay.isFetching -> "Checking…"
        else -> "—"
    }

    val centerStatusLabel = when {
        overlay.manualSelectionMode && overlay.isFetching -> "Scanning sources..."
        overlay.manualSelectionMode -> "Select a source..."
        overlay.resumePositionMs > 15_000L -> "Resuming playback..."
        overlay.statusText.isNotBlank() -> overlay.statusText.trimEnd('…', '.') + "..."
        overlay.streams.isNotEmpty() -> "Starting playback..."
        else -> "Loading playback..."
    }

    val rightStatusLabel = when {
        overlay.manualSelectionMode && overlay.isFetching -> "Scanning"
        overlay.manualSelectionMode -> "${overlay.streams.size} source${if (overlay.streams.size == 1) "" else "s"}"
        overlay.streams.isNotEmpty() -> "Ready"
        overlay.isFetching -> "Connecting"
        else -> "Ready"
    }

    val dotColor = when {
        overlay.streams.isNotEmpty() -> Color(0xFF34D399)
        overlay.isFetching -> ScoldColors.CrimsonBright.copy(alpha = pulseAlpha)
        else -> ScoldColors.Warning
    }

    val artworkUrl = overlay.backgroundUrl?.takeIf { it.isNotBlank() } ?: overlay.posterUrl
    val gradOn = ScoldColors.gradientsEnabled
    val accent = ScoldColors.Crimson
    val accentBright = ScoldColors.CrimsonBright
    val isSolid = ScoldColors.surfaceStyle == "Solid"
    val isAmoled = ScoldColors.isAmoledMode

    // Neutral dark translucent glass tokens (no warm brown tint)
    val pillFillColor = when {
        isSolid -> Color(0xE816181D)
        isAmoled -> Color(0xCC060608)
        else -> Color(0x8A15171C)
    }
    val pillBorderBrush = Brush.linearGradient(
        listOf(
            Color.White.copy(alpha = 0.34f),
            Color.White.copy(alpha = 0.14f),
            Color.White.copy(alpha = 0.24f)
        )
    )
    val outerDockFill = when {
        isSolid -> Color(0xEE14161B)
        isAmoled -> Color(0xD6050507)
        else -> Color(0x94121418)
    }

    val isReferenceLayout = loadingDesign == "Horizontal Dock"

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF06070A))
    ) {
        val isWide = maxWidth >= 500.dp || maxWidth > maxHeight
        val screenMaxH = maxHeight

        // 1. FULL-SCREEN EDGE-TO-EDGE BACKDROP (clean neutral cinema vignette, zero warm cast)
        if (!artworkUrl.isNullOrBlank()) {
            ScoldImage(
                url = artworkUrl,
                contentDescription = overlay.title,
                contentScale = ContentScale.Crop,
                sizePx = 1440,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = bgScale
                        scaleY = bgScale
                    }
            )
        }

        // Neutral vertical cinema scrim so backdrop stays vivid in center and pills pop top/bottom
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.00f to Color(0x88000000),
                        0.24f to Color(0x28000000),
                        0.50f to Color(0x34000000),
                        0.76f to Color(0x85000000),
                        1.00f to Color(0xE0000000)
                    )
                )
        )

        // Neutral horizontal edge vignette for cinematic focus in landscape
        if (isWide) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.00f to Color(0xA6000000),
                            0.28f to Color(0x24000000),
                            0.50f to Color.Transparent,
                            0.72f to Color(0x24000000),
                            1.00f to Color(0xA6000000)
                        )
                    )
            )
        }

        // 2. FLOATING TOP BAR: [ X ]  ---  [ (o) Resuming playback... ]  ---  [ • Connecting · 4K UHD ]
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .displayCutoutPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .align(Alignment.TopCenter)
        ) {
            // Top-left circular Close button
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(42.dp)
                    .adaptiveShadow(elevation = 10.dp, shape = CircleShape, ambientAlpha = 0.55f)
                    .clip(CircleShape)
                    .background(pillFillColor, CircleShape)
                    .border(0.9.dp, pillBorderBrush, CircleShape)
                    .liquidClickable(pressedScale = 0.92f, haptic = true, onClick = onCancel),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Cancel",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Top-center status pill (visible in wide screens directly centered; compact on portrait)
            if (isWide) {
                Row(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .adaptiveShadow(elevation = 12.dp, shape = CircleShape, ambientAlpha = 0.6f)
                        .clip(CircleShape)
                        .background(pillFillColor, CircleShape)
                        .border(0.9.dp, pillBorderBrush, CircleShape)
                        .padding(horizontal = 18.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ThinArcSpinner(
                        angle = spinAngle,
                        active = overlay.isFetching,
                        accentColor = accentBright,
                        size = 18.dp
                    )
                    Text(
                        text = centerStatusLabel,
                        color = Color.White.copy(alpha = 0.95f),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Top-right status + quality pill
            Row(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .adaptiveShadow(elevation = 12.dp, shape = CircleShape, ambientAlpha = 0.6f)
                    .clip(CircleShape)
                    .background(pillFillColor, CircleShape)
                    .border(0.9.dp, pillBorderBrush, CircleShape)
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(dotColor.copy(alpha = 0.34f))
                    )
                    Box(
                        modifier = Modifier
                            .size(6.5.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        ) {
                            append(rightStatusLabel)
                        }
                        withStyle(
                            SpanStyle(
                                color = Color.White.copy(alpha = 0.56f),
                                fontWeight = FontWeight.Normal
                            )
                        ) {
                            append("  •  ")
                            append(displayQualityTag)
                        }
                    },
                    fontSize = 12.5.sp,
                    maxLines = 1
                )
            }
        }

        // 3. CENTER HERO: Exact Reference Image Layout OR Alternate Selected Designs
        if (!overlay.manualSelectionMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp)
                    .padding(top = if (isWide) 52.dp else 72.dp, bottom = if (isWide) 84.dp else 112.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isReferenceLayout) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Show centered status pill above title on narrow portrait screens
                        if (!isWide) {
                            Row(
                                modifier = Modifier
                                    .adaptiveShadow(elevation = 10.dp, shape = CircleShape, ambientAlpha = 0.55f)
                                    .clip(CircleShape)
                                    .background(pillFillColor, CircleShape)
                                    .border(0.9.dp, pillBorderBrush, CircleShape)
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                ThinArcSpinner(
                                    angle = spinAngle,
                                    active = overlay.isFetching,
                                    accentColor = accentBright,
                                    size = 17.dp
                                )
                                Text(
                                    text = centerStatusLabel,
                                    color = Color.White.copy(alpha = 0.95f),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.height(22.dp))
                        }

                        // Hero Logo OR Classic Cinematic Serif Title (exact reference look)
                        ScoldLogoImage(
                            url = overlay.logoUrl ?: overlay.details?.logoUrl,
                            title = overlay.title,
                            alignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth(if (isWide) 0.58f else 0.82f)
                                .heightIn(min = 48.dp, max = if (isWide) 118.dp else 92.dp)
                        ) {
                            Text(
                                text = overlay.title.uppercase(),
                                style = TextStyle(
                                    brush = Brush.verticalGradient(
                                        listOf(
                                            Color.White,
                                            Color(0xFFE4E7EE),
                                            Color(0xFFB8BFCC)
                                        )
                                    ),
                                    fontFamily = FontFamily.Serif,
                                    fontSize = if (isWide) 46.sp else 32.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = if (isWide) 3.4.sp else 2.2.sp,
                                    lineHeight = if (isWide) 52.sp else 38.sp,
                                    shadow = Shadow(
                                        color = Color(0xCC000000),
                                        offset = Offset(0f, 4f),
                                        blurRadius = 18f
                                    )
                                ),
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(Modifier.height(if (isWide) 20.dp else 18.dp))

                        // Sleek centered glowing pill progress bar
                        GlowingPillProgressBar(
                            progress = if (overlay.streams.isNotEmpty() && !overlay.isFetching) 1f else barProgress,
                            shimmerShift = shimmerShift,
                            accentColor = accent,
                            accentBright = accentBright,
                            modifier = Modifier
                                .widthIn(min = 180.dp, max = if (isWide) 268.dp else 230.dp)
                                .fillMaxWidth(if (isWide) 0.34f else 0.62f)
                        )
                    }
                } else {
                    when (loadingDesign) {
                        "Centered Cinema" -> {
                            LiquidGlassPanel(
                                elevated = true,
                                shape = RoundedCornerShape(28.dp),
                                cornerRadiusForSheen = 28.dp,
                                modifier = Modifier.widthIn(max = 380.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(
                                            color = accentBright,
                                            strokeWidth = 3.dp,
                                            modifier = Modifier.size(64.dp)
                                        )
                                        Icon(
                                            Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                    ScoldLogoImage(
                                        url = overlay.logoUrl ?: overlay.details?.logoUrl,
                                        title = overlay.title,
                                        alignment = Alignment.Center,
                                        modifier = Modifier.fillMaxWidth(0.8f).heightIn(max = 58.dp)
                                    ) {
                                        Text(
                                            text = overlay.title,
                                            color = ScoldColors.TextPrimary,
                                            fontSize = 19.sp,
                                            fontWeight = FontWeight.Black,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = "$displaySource · $displayQualityRaw · $displaySize",
                                        color = accentBright,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        "Minimal Pulse" -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                ScoldLogoImage(
                                    url = overlay.logoUrl ?: overlay.details?.logoUrl,
                                    title = overlay.title,
                                    alignment = Alignment.Center,
                                    modifier = Modifier.fillMaxWidth(0.65f).heightIn(max = 72.dp).graphicsLayer { alpha = pulseAlpha }
                                ) {
                                    Text(
                                        text = overlay.title.uppercase(),
                                        color = Color.White.copy(alpha = pulseAlpha),
                                        fontSize = if (isWide) 30.sp else 24.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 2.6.sp,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .widthIn(max = 260.dp)
                                        .fillMaxWidth(0.58f)
                                        .height(3.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.16f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.45f)
                                            .fillMaxHeight()
                                            .clip(CircleShape)
                                            .background(accentBright.copy(alpha = pulseAlpha))
                                    )
                                }
                                Text(
                                    text = overlay.statusText.ifBlank { "Preparing $displayQualityRaw stream…" },
                                    color = Color.White.copy(alpha = 0.72f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        "Orbital Ring" -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Canvas(modifier = Modifier.size(116.dp)) {
                                        rotate(spinAngle) {
                                            drawArc(
                                                brush = Brush.sweepGradient(listOf(Color.Transparent, accentBright, Color.White)),
                                                startAngle = 0f,
                                                sweepAngle = 230f,
                                                useCenter = false,
                                                style = Stroke(width = 8f, cap = StrokeCap.Round)
                                            )
                                        }
                                        rotate(-spinAngle * 0.72f) {
                                            val inset = 22f
                                            drawArc(
                                                color = accent.copy(alpha = 0.78f),
                                                startAngle = 35f,
                                                sweepAngle = 155f,
                                                useCenter = false,
                                                topLeft = Offset(inset, inset),
                                                size = Size(size.width - inset * 2, size.height - inset * 2),
                                                style = Stroke(width = 5.5f, cap = StrokeCap.Round)
                                            )
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(displayQualityRaw, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Black)
                                        Text(displaySize, color = Color.White.copy(alpha = 0.7f), fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                ScoldLogoImage(
                                    url = overlay.logoUrl ?: overlay.details?.logoUrl,
                                    title = overlay.title,
                                    alignment = Alignment.Center,
                                    modifier = Modifier.fillMaxWidth(0.55f).heightIn(max = 54.dp)
                                ) {
                                    Text(
                                        text = overlay.title,
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        "Spotlight Split" -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 680.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "NOW LOADING",
                                        color = accentBright,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.6.sp
                                    )
                                    ScoldLogoImage(
                                        url = overlay.logoUrl ?: overlay.details?.logoUrl,
                                        title = overlay.title,
                                        alignment = Alignment.CenterStart,
                                        modifier = Modifier.fillMaxWidth(0.75f).heightIn(max = 62.dp)
                                    ) {
                                        Text(
                                            text = overlay.title,
                                            color = Color.White,
                                            fontSize = if (isWide) 28.sp else 22.sp,
                                            fontWeight = FontWeight.Black,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = "$displaySource · $displayQualityRaw · $displaySize",
                                        color = Color.White.copy(alpha = 0.78f),
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Spacer(Modifier.width(18.dp))
                                LiquidGlassPanel(
                                    elevated = true,
                                    shape = RoundedCornerShape(22.dp),
                                    cornerRadiusForSheen = 22.dp
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CircularProgressIndicator(color = accentBright, strokeWidth = 2.8.dp, modifier = Modifier.size(34.dp))
                                        Text(
                                            text = if (overlay.streams.isNotEmpty()) "${overlay.streams.size} Ready" else "Scanning",
                                            color = ScoldColors.TextPrimary,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                        "Wave Equalizer" -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.height(64.dp)
                                ) {
                                    repeat(11) { i ->
                                        val wave = ((sin((spinAngle * PI / 180.0) + i * 0.65) + 1.0) * 0.5).toFloat()
                                        val h = (14f + wave * 46f).dp
                                        Box(
                                            modifier = Modifier
                                                .width(7.dp)
                                                .height(h)
                                                .clip(CircleShape)
                                                .background(Brush.verticalGradient(listOf(accentBright, accent.copy(alpha = 0.45f))))
                                        )
                                    }
                                }
                                ScoldLogoImage(
                                    url = overlay.logoUrl ?: overlay.details?.logoUrl,
                                    title = overlay.title,
                                    alignment = Alignment.Center,
                                    modifier = Modifier.fillMaxWidth(0.55f).heightIn(max = 54.dp)
                                ) {
                                    Text(
                                        text = overlay.title,
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "Syncing $displaySource · $displayQualityRaw",
                                    color = Color.White.copy(alpha = 0.72f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        "Neon Glass" -> {
                            Surface(
                                shape = RoundedCornerShape(26.dp),
                                color = Color.Black.copy(alpha = 0.56f),
                                border = BorderStroke(
                                    1.6.dp,
                                    Brush.sweepGradient(listOf(accentBright, Color(0xFF4CD3FF), accent, accentBright))
                                ),
                                modifier = Modifier.widthIn(max = 380.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = Color(0xFF4CD3FF),
                                        strokeWidth = 3.dp,
                                        modifier = Modifier.size(38.dp)
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        ScoldLogoImage(
                                            url = overlay.logoUrl ?: overlay.details?.logoUrl,
                                            title = overlay.title,
                                            alignment = Alignment.CenterStart,
                                            modifier = Modifier.widthIn(max = 200.dp).heightIn(max = 42.dp)
                                        ) {
                                            Text(
                                                text = overlay.title,
                                                color = Color.White,
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.Black,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = "$displayQualityRaw · $displaySource · $displaySize",
                                            color = Color(0xFF4CD3FF),
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. BOTTOM EXPANDABLE SOURCE PICKER + 5-PILL FLOATING CAPSULE DOCK
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .displayCutoutPadding()
                .padding(horizontal = 16.dp, vertical = if (isWide) 16.dp else 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Optional expandable Select Source drawer above bottom capsule dock
            val drawerMaxH = if (isWide) (screenMaxH - 168.dp).coerceIn(140.dp, 280.dp)
            else (screenMaxH * 0.48f).coerceIn(200.dp, 380.dp)

            AnimatedVisibility(
                visible = overlay.manualSelectionMode,
                enter = fadeIn(tween(180)) + expandVertically(tween(240)),
                exit = fadeOut(tween(120)) + shrinkVertically(tween(180)),
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (isWide) Modifier.widthIn(max = 760.dp) else Modifier)
            ) {
                LiquidGlassPanel(
                    elevated = true,
                    shape = RoundedCornerShape(24.dp),
                    cornerRadiusForSheen = 24.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = drawerMaxH)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Select Source",
                                    color = ScoldColors.TextPrimary,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = if (overlay.isFetching) "Discovering servers live…"
                                    else "${overlay.streams.size} playable link${if (overlay.streams.size == 1) "" else "s"}",
                                    color = ScoldColors.TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            IconButton(onClick = onRefreshSources) {
                                Icon(
                                    Icons.Rounded.Refresh,
                                    contentDescription = "Rescan",
                                    tint = accentBright,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.6f), thickness = 0.7.dp)

                        if (overlay.streams.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (overlay.isFetching) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            color = accentBright,
                                            strokeWidth = 2.2.dp,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            "Scanning provider servers…",
                                            color = ScoldColors.TextSecondary,
                                            fontSize = 12.5.sp
                                        )
                                    }
                                } else {
                                    Text(
                                        "No playable sources found.",
                                        color = ScoldColors.TextSecondary,
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(10.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                itemsIndexed(
                                    items = overlay.streams,
                                    key = { _, s -> s.url }
                                ) { index, stream ->
                                    val pref = overlay.lockedSourceKey?.trim().orEmpty()
                                    val isLockedMatch = pref.isNotEmpty() &&
                                        SelectedSourceTempStore.matchScore(stream, pref) >= 640
                                    CleanSourceRow(
                                        stream = stream,
                                        isBest = index == 0,
                                        isLocked = isLockedMatch,
                                        onClick = { onSelectStream(stream) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Floating bottom glass capsule dock holding the 5 exact pills from the reference image
            Box(
                modifier = Modifier
                    .adaptiveShadow(elevation = 18.dp, shape = CircleShape, ambientAlpha = 0.65f, spotAlpha = 0.8f)
                    .clip(CircleShape)
                    .background(outerDockFill, CircleShape)
                    .border(
                        0.9.dp,
                        Brush.linearGradient(
                            listOf(
                                Color.White.copy(alpha = 0.28f),
                                Color.White.copy(alpha = 0.10f),
                                Color.White.copy(alpha = 0.20f)
                            )
                        ),
                        CircleShape
                    )
            ) {
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Pill 1: Cloud + Source name
                    DockActionPill(
                        highlighted = false,
                        accentColor = accent,
                        accentBright = accentBright,
                        gradOn = gradOn,
                        onClick = onOpenSourceSelection
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Cloud,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = displaySource,
                            color = Color.White,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 170.dp)
                        )
                    }

                    // Pill 2: Sparkle + Auto / Manual
                    DockActionPill(
                        highlighted = false,
                        accentColor = accent,
                        accentBright = accentBright,
                        gradOn = gradOn,
                        onClick = onOpenSourceSelection
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (overlay.manualSelectionMode) "Manual" else "Auto",
                            color = Color.White.copy(alpha = 0.95f),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }

                    // Pill 3: Dotted spinner + Checking... / Ready
                    DockActionPill(
                        highlighted = false,
                        accentColor = accent,
                        accentBright = accentBright,
                        gradOn = gradOn,
                        subtleContent = overlay.isFetching,
                        onClick = onRefreshSources
                    ) {
                        if (overlay.isFetching) {
                            DottedRingSpinner(
                                angle = spinAngle,
                                size = 16.dp
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(7.5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (overlay.streams.isNotEmpty()) Color(0xFF34D399)
                                        else ScoldColors.Warning
                                    )
                            )
                        }
                        Text(
                            text = when {
                                overlay.isFetching && overlay.streams.isNotEmpty() -> "${overlay.streams.size} Found…"
                                overlay.isFetching -> "Checking..."
                                overlay.streams.isNotEmpty() -> "${overlay.streams.size} Ready"
                                else -> "No Sources"
                            },
                            color = Color.White.copy(alpha = if (overlay.isFetching) 0.72f else 0.95f),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }

                    // Pill 4: Highlighted Select Source / Play Best pill
                    val playBestMode = overlay.manualSelectionMode && activeStream != null
                    DockActionPill(
                        highlighted = true,
                        accentColor = accent,
                        accentBright = accentBright,
                        gradOn = gradOn,
                        onClick = {
                            if (playBestMode && activeStream != null) onSelectStream(activeStream)
                            else onOpenSourceSelection()
                        }
                    ) {
                        Icon(
                            imageVector = if (playBestMode) Icons.Rounded.PlayArrow else Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (playBestMode) "Play Best" else "Select Source",
                            color = Color.White,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }

                    // Pill 5: Cancel pill
                    DockActionPill(
                        highlighted = false,
                        accentColor = accent,
                        accentBright = accentBright,
                        gradOn = gradOn,
                        onClick = onCancel
                    ) {
                        Text(
                            text = "Cancel",
                            color = Color.White.copy(alpha = 0.95f),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DockActionPill(
    highlighted: Boolean,
    accentColor: Color,
    accentBright: Color,
    gradOn: Boolean,
    subtleContent: Boolean = false,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val fillBrush = when {
        highlighted && gradOn -> Brush.verticalGradient(
            listOf(
                accentColor.copy(alpha = 0.28f),
                Color(0xB8181B22)
            )
        )
        highlighted -> Brush.verticalGradient(
            listOf(accentColor.copy(alpha = 0.24f), accentColor.copy(alpha = 0.18f))
        )
        subtleContent -> Brush.verticalGradient(
            listOf(Color(0x661C1F26), Color(0x7814161B))
        )
        else -> Brush.verticalGradient(
            listOf(Color(0x9A23262E), Color(0xA8181A20))
        )
    }

    val borderBrush = if (highlighted) {
        Brush.linearGradient(
            listOf(
                accentBright.copy(alpha = 0.90f),
                Color.White.copy(alpha = 0.65f),
                accentColor.copy(alpha = 0.72f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = if (subtleContent) 0.16f else 0.30f),
                Color.White.copy(alpha = if (subtleContent) 0.08f else 0.14f)
            )
        )
    }

    Row(
        modifier = Modifier
            .height(38.dp)
            .clip(CircleShape)
            .background(fillBrush, CircleShape)
            .border(if (highlighted) 1.1.dp else 0.8.dp, borderBrush, CircleShape)
            .liquidClickable(pressedScale = 0.95f, haptic = true, onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        content()
    }
}

@Composable
private fun ThinArcSpinner(
    angle: Float,
    active: Boolean,
    accentColor: Color,
    size: Dp
) {
    Canvas(modifier = Modifier.size(size)) {
        val strokePx = 2.dp.toPx()
        // Faint full ring track
        drawCircle(
            color = Color.White.copy(alpha = 0.18f),
            style = Stroke(width = strokePx)
        )
        if (active) {
            rotate(angle) {
                drawArc(
                    brush = Brush.sweepGradient(
                        0.0f to Color.Transparent,
                        0.45f to accentColor.copy(alpha = 0.75f),
                        0.82f to Color.White,
                        1.0f to Color.Transparent
                    ),
                    startAngle = 0f,
                    sweepAngle = 290f,
                    useCenter = false,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        } else {
            drawCircle(
                color = Color(0xFF34D399),
                radius = (this.size.minDimension * 0.24f)
            )
        }
    }
}

@Composable
private fun DottedRingSpinner(
    angle: Float,
    size: Dp
) {
    Canvas(modifier = Modifier.size(size)) {
        val dotCount = 10
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val orbitR = (this.size.minDimension / 2f) - 1.8.dp.toPx()
        val baseAngle = angle * (PI / 180.0)
        for (i in 0 until dotCount) {
            val theta = baseAngle + (i.toDouble() / dotCount) * (2.0 * PI)
            val dx = center.x + (cos(theta) * orbitR).toFloat()
            val dy = center.y + (sin(theta) * orbitR).toFloat()
            val fade = ((i + 1).toFloat() / dotCount).coerceIn(0.18f, 1f)
            drawCircle(
                color = Color.White.copy(alpha = fade * 0.85f),
                radius = (0.9.dp.toPx() + 0.55.dp.toPx() * fade),
                center = Offset(dx, dy)
            )
        }
    }
}

@Composable
private fun GlowingPillProgressBar(
    progress: Float,
    shimmerShift: Float,
    accentColor: Color,
    accentBright: Color,
    modifier: Modifier = Modifier
) {
    val clamped = progress.coerceIn(0.08f, 1f)
    Canvas(
        modifier = modifier
            .height(6.dp)
            .clip(CircleShape)
    ) {
        val h = size.height
        val w = size.width
        val r = CornerRadius(h / 2f, h / 2f)

        // Track background + subtle glass rim
        drawRoundRect(
            color = Color.White.copy(alpha = 0.14f),
            cornerRadius = r
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.22f),
            cornerRadius = r,
            style = Stroke(width = 0.75.dp.toPx())
        )

        // Active glowing pill fill
        val fillW = (w * clamped).coerceAtLeast(h * 1.4f)
        drawRoundRect(
            brush = Brush.horizontalGradient(
                0.0f to accentColor.copy(alpha = 0.55f),
                0.65f to accentBright,
                1.0f to Color.White
            ),
            size = Size(fillW, h),
            cornerRadius = r
        )

        // Travelling luminous sheen along active fill
        val sCenter = (fillW * shimmerShift).coerceIn(0f, fillW)
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.88f), Color.Transparent),
                startX = (sCenter - fillW * 0.24f).coerceAtLeast(0f),
                endX = (sCenter + fillW * 0.24f).coerceAtMost(fillW)
            ),
            size = Size(fillW, h),
            cornerRadius = r
        )
    }
}

@Composable
private fun CleanMetaPill(
    icon: ImageVector,
    label: String,
    tint: Color,
    accented: Boolean = false
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (accented) tint.copy(alpha = 0.16f)
                else Color.White.copy(alpha = 0.08f)
            )
            .border(
                0.6.dp,
                if (accented) tint.copy(alpha = 0.42f)
                else ScoldColors.Border.copy(alpha = 0.72f),
                RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(11.5.dp))
        Text(
            text = label,
            color = tint,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CleanSourceRow(
    stream: StreamSource,
    isBest: Boolean,
    isLocked: Boolean,
    onClick: () -> Unit
) {
    val accent = ScoldColors.Crimson
    val accentBright = ScoldColors.CrimsonBright
    val formatTag = when {
        stream.isM3u8 -> "HLS"
        stream.isDash -> "DASH"
        else -> "Direct"
    }
    val sizeText = when {
        !stream.sizeLabel.isNullOrBlank() -> stream.sizeLabel
        stream.isM3u8 || stream.isDash -> formatTag
        else -> "Direct"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isLocked) accent.copy(alpha = 0.22f)
                else Color.White.copy(alpha = 0.06f)
            )
            .border(
                width = if (isLocked) 1.dp else 0.7.dp,
                color = if (isLocked) accentBright.copy(alpha = 0.65f) else ScoldColors.Border.copy(alpha = 0.7f),
                shape = RoundedCornerShape(16.dp)
            )
            .liquidClickable(pressedScale = 0.98f, haptic = true, onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stream.source.ifBlank { stream.name },
                    color = ScoldColors.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (isLocked) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.28f))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = accentBright, modifier = Modifier.size(9.dp))
                        Text("SAVED", color = accentBright, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold)
                    }
                } else if (isBest) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0x3322C55E))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("BEST", color = Color(0xFF4ADE80), fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CleanMetaPill(
                    icon = qualityChipIcon(stream.qualityLabel),
                    label = stream.qualityLabel,
                    tint = if (stream.quality >= 2160) ScoldColors.Gold
                    else if (stream.quality >= 1080) accentBright
                    else ScoldColors.TextSecondary,
                    accented = stream.quality >= 1080
                )
                CleanMetaPill(
                    icon = Icons.Rounded.Storage,
                    label = sizeText,
                    tint = ScoldColors.TextPrimary
                )
                CleanMetaPill(
                    icon = if (stream.isM3u8 || stream.isDash) Icons.Rounded.LiveTv else Icons.Rounded.Bolt,
                    label = formatTag,
                    tint = ScoldColors.TextSecondary
                )
            }
        }

        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (isLocked) accent else Color.White.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.PlayArrow,
                contentDescription = "Play",
                tint = Color.White,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

private fun qualityChipIcon(qualityLabel: String): ImageVector = when (qualityLabel) {
    "4K" -> Icons.Rounded.HighQuality
    "1440p", "1080p" -> Icons.Rounded.Hd
    "720p", "480p", "360p" -> Icons.Rounded.Sd
    else -> Icons.Rounded.AutoAwesome
}
