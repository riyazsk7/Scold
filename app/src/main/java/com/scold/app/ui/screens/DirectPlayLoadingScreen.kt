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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.StreamSource
import com.scold.app.data.store.SelectedSourceTempStore
import com.scold.app.ui.components.GlassCircleButton
import com.scold.app.ui.components.LiquidGlassPanel
import com.scold.app.ui.components.ScoldImage
import com.scold.app.ui.components.ScoldLogoImage
import com.scold.app.ui.components.adaptiveShadow
import com.scold.app.ui.components.liquidClickable
import com.scold.app.ui.components.rememberReducedMotion
import com.scold.app.ui.state.DirectPlayOverlayState
import com.scold.app.ui.theme.ScoldColors
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import java.util.Locale
import kotlin.math.sin

/**
 * Clean, modern **full-screen poster** loading screen supporting 7 distinct animated designs:
 * Horizontal Dock, Centered Cinema, Minimal Pulse, Orbital Ring, Spotlight Split,
 * Wave Equalizer, and Neon Glass.
 */
@OptIn(ExperimentalLayoutApi::class)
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
    val transition = rememberInfiniteTransition(label = "dp_horizontal")

    val bgScale by if (reducedMotion) {
        remember { mutableFloatStateOf(1.01f) }
    } else {
        transition.animateFloat(
            initialValue = 1.00f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(
                animation = tween(12_000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "dp_bg_scale"
        )
    }

    val pulseAlpha by if (reducedMotion || !overlay.isFetching) {
        remember { mutableFloatStateOf(1f) }
    } else {
        transition.animateFloat(
            initialValue = 0.42f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(850, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "dp_pulse"
        )
    }

    val shimmerShift by if (reducedMotion || !overlay.isFetching) {
        remember { mutableFloatStateOf(0.5f) }
    } else {
        transition.animateFloat(
            initialValue = -0.35f,
            targetValue = 1.25f,
            animationSpec = infiniteRepeatable(
                animation = tween(1350, easing = LinearEasing),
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

    val displayQuality = activeStream?.qualityLabel?.takeIf { it.isNotBlank() }
        ?: overlay.preferredQuality.takeIf { it.isNotBlank() }
        ?: "Auto"

    val displaySize = when {
        activeStream != null && !activeStream.sizeLabel.isNullOrBlank() -> activeStream.sizeLabel
        activeStream?.isM3u8 == true -> "HLS"
        activeStream?.isDash == true -> "DASH"
        activeStream != null -> "Direct"
        overlay.isFetching -> "Checking…"
        else -> "—"
    }

    val resumeBadge = remember(overlay.resumePositionMs, overlay.durationMs) {
        if (overlay.resumePositionMs <= 15_000L) null
        else {
            val pos = formatClock(overlay.resumePositionMs)
            if (overlay.durationMs > overlay.resumePositionMs) {
                val leftMin = ((overlay.durationMs - overlay.resumePositionMs) / 60_000L).toInt()
                if (leftMin > 0) "Resume $pos · ${leftMin}m left" else "Resume $pos"
            } else {
                "Resume $pos"
            }
        }
    }

    val artworkUrl = overlay.backgroundUrl?.takeIf { it.isNotBlank() } ?: overlay.posterUrl
    val gradOn = ScoldColors.gradientsEnabled
    val accent = ScoldColors.Crimson
    val accentBright = ScoldColors.CrimsonBright
    val accentInk = if (accent.luminance() > 0.56f) Color(0xFF0A0C12) else Color.White
    val isSolid = ScoldColors.surfaceStyle == "Solid"

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ScoldColors.Background)
    ) {
        val isWide = maxWidth >= 500.dp || maxWidth > maxHeight

        // 1. FULL-SCREEN EDGE-TO-EDGE POSTER / BACKDROP (clean & unblurred so artwork shines!)
        if (!artworkUrl.isNullOrBlank()) {
            ScoldImage(
                url = artworkUrl,
                contentDescription = overlay.title,
                contentScale = ContentScale.Crop,
                sizePx = 1280,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = bgScale
                        scaleY = bgScale
                    }
            )
        }

        // Clean cinema scrim so full-screen poster stays bright on top and text pops cleanly below
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (gradOn) {
                        Brush.verticalGradient(
                            0.00f to Color(0x660A0705),
                            0.28f to Color(0x140A0705),
                            0.58f to Color(0x7A0A0807),
                            1.00f to Color(0xEB0A0807)
                        )
                    } else {
                        Brush.verticalGradient(
                            listOf(Color(0x400A0807), Color(0xB80A0807))
                        )
                    }
                )
        )

        // Subtle left vignette on wide horizontal screens for editorial contrast
        if (isWide && gradOn) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.00f to Color(0x990A0807),
                            0.55f to Color.Transparent,
                            1.00f to Color(0x550A0807)
                        )
                    )
            )
        }

        // 2. MINIMAL FLOATING TOP BAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .displayCutoutPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassCircleButton(
                icon = Icons.Rounded.Close,
                contentDescription = "Cancel",
                onClick = onCancel,
                size = 40.dp,
                iconSize = 20.dp,
                tint = Color.White,
                containerColor = if (isSolid) Color(0xDD1E1814) else Color(0x70221A15)
            )

            Row(
                modifier = Modifier
                    .adaptiveShadow(elevation = 10.dp, shape = CircleShape, ambientAlpha = 0.65f)
                    .clip(CircleShape)
                    .background(if (isSolid) Color(0xDD1E1814) else Color(0x7A221A15))
                    .border(0.8.dp, ScoldColors.GlassPearlHighlight.copy(alpha = 0.28f), CircleShape)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                overlay.streams.isNotEmpty() -> Color(0xFF22C55E)
                                overlay.isFetching -> accentBright.copy(alpha = pulseAlpha)
                                else -> ScoldColors.Warning
                            }
                        )
                )
                Text(
                    text = when {
                        overlay.manualSelectionMode && overlay.isFetching -> "Scanning · ${overlay.streams.size}"
                        overlay.manualSelectionMode -> "${overlay.streams.size} source${if (overlay.streams.size == 1) "" else "s"}"
                        overlay.streams.isNotEmpty() -> "${overlay.streams.size} ready"
                        overlay.isFetching -> "Connecting"
                        else -> "Ready"
                    },
                    color = Color.White,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // 2B. ALTERNATE LOADING DESIGNS (6 additional full-screen cinema designs!)
        val spinAngle by if (reducedMotion) {
            remember { mutableFloatStateOf(0f) }
        } else {
            transition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
                label = "dp_spin"
            )
        }
        if (!overlay.manualSelectionMode && loadingDesign != "Horizontal Dock") {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp)
                    .padding(bottom = 110.dp),
                contentAlignment = Alignment.Center
            ) {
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
                                Text(
                                    text = overlay.title,
                                    color = ScoldColors.TextPrimary,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Black,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$displaySource · $displayQuality · $displaySize",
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
                            Text(
                                text = overlay.title.uppercase(),
                                color = Color.White.copy(alpha = pulseAlpha),
                                fontSize = if (isWide) 30.sp else 24.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 2.6.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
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
                                text = overlay.statusText.ifBlank { "Preparing $displayQuality stream…" },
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
                                    Text(displayQuality, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Black)
                                    Text(displaySize, color = Color.White.copy(alpha = 0.7f), fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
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
                                Text(
                                    text = overlay.title,
                                    color = Color.White,
                                    fontSize = if (isWide) 28.sp else 22.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$displaySource · $displayQuality · $displaySize",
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
                                    val wave = ((sin((spinAngle * Math.PI / 180.0) + i * 0.65) + 1.0) * 0.5).toFloat()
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
                            Text(
                                text = overlay.title,
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Syncing $displaySource · $displayQuality",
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
                                    Text(
                                        text = overlay.title,
                                        color = Color.White,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$displayQuality · $displaySource · $displaySize",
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

        // 3. BOTTOM HORIZONTAL GLASS DOCK + EXPANDABLE SOURCE PICKER
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .displayCutoutPadding()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Optional Clean Source Selection Panel (appears above bottom dock)
            val screenMaxH = this@BoxWithConstraints.maxHeight
            val drawerMaxH = if (isWide) (screenMaxH - 170.dp).coerceIn(130.dp, 260.dp)
                else (screenMaxH * 0.45f).coerceIn(180.dp, 360.dp)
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

            // MAIN CLEAN HORIZONTAL GLASS BAR
            LiquidGlassPanel(
                elevated = true,
                shape = RoundedCornerShape(24.dp),
                cornerRadiusForSheen = 24.dp,
                borderWidth = 0.9.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (isWide) Modifier.widthIn(max = 880.dp) else Modifier)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Left: Title / Logo + Subtitle + Inline Source / Quality / Size Chips
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ScoldLogoImage(
                                url = overlay.details?.logoUrl,
                                title = overlay.title,
                                alignment = Alignment.CenterStart,
                                modifier = Modifier
                                    .fillMaxWidth(0.75f)
                                    .height(if (isWide) 38.dp else 32.dp)
                            ) {
                                Text(
                                    text = overlay.title,
                                    style = TextStyle(
                                        color = ScoldColors.TextPrimary,
                                        fontSize = if (isWide) 22.sp else 19.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = (-0.4).sp,
                                        shadow = Shadow(
                                            color = Color(0x88000000),
                                            offset = Offset(0f, 1.5f),
                                            blurRadius = 6f
                                        )
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            val metaLine = buildString {
                                if (overlay.subtitle.isNotBlank()) append(overlay.subtitle)
                                if (overlay.providerName.isNotBlank()) {
                                    if (isNotEmpty()) append(" · ")
                                    append(overlay.providerName)
                                }
                            }
                            if (metaLine.isNotBlank()) {
                                Text(
                                    text = metaLine,
                                    color = ScoldColors.TextSecondary,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Clean Inline Icon Chips: Source • Quality • Size • Resume
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                CleanMetaPill(
                                    icon = Icons.Rounded.Cloud,
                                    label = displaySource,
                                    tint = ScoldColors.TextPrimary
                                )
                                CleanMetaPill(
                                    icon = qualityChipIcon(displayQuality),
                                    label = displayQuality,
                                    tint = if (displayQuality.equals("4K", true)) ScoldColors.Gold
                                    else if (displayQuality.equals("1080p", true)) accentBright
                                    else ScoldColors.TextPrimary,
                                    accented = displayQuality.equals("4K", true) || displayQuality.equals("1080p", true)
                                )
                                CleanMetaPill(
                                    icon = Icons.Rounded.Storage,
                                    label = displaySize,
                                    tint = ScoldColors.TextSecondary
                                )
                                resumeBadge?.let { rb ->
                                    CleanMetaPill(
                                        icon = Icons.Rounded.Schedule,
                                        label = rb,
                                        tint = accentBright,
                                        accented = true
                                    )
                                }
                            }
                        }

                        // Right: Horizontal Compact Controls
                        if (isWide) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                PrimaryDockAction(
                                    manualMode = overlay.manualSelectionMode,
                                    streamCount = overlay.streams.size,
                                    activeStream = activeStream,
                                    accentInk = accentInk,
                                    onOpenSourceSelection = onOpenSourceSelection,
                                    onSelectStream = onSelectStream
                                )
                                Box(
                                    modifier = Modifier
                                        .height(42.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .border(0.8.dp, ScoldColors.Border, CircleShape)
                                        .liquidClickable(pressedScale = 0.94f, haptic = true, onClick = onCancel)
                                        .padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Cancel",
                                        color = ScoldColors.TextPrimary,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        } else {
                            PrimaryDockAction(
                                manualMode = overlay.manualSelectionMode,
                                streamCount = overlay.streams.size,
                                activeStream = activeStream,
                                accentInk = accentInk,
                                compact = true,
                                onOpenSourceSelection = onOpenSourceSelection,
                                onSelectStream = onSelectStream
                            )
                        }
                    }

                    // Slim non-intrusive status & shimmer edge while fetching
                    if (overlay.isFetching) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.5.dp)
                                .background(Color.White.copy(alpha = 0.08f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight()
                                    .background(
                                        Brush.horizontalGradient(
                                            0f to Color.Transparent,
                                            (shimmerShift - 0.18f).coerceIn(0f, 1f) to Color.Transparent,
                                            shimmerShift.coerceIn(0f, 1f) to accentBright,
                                            (shimmerShift + 0.18f).coerceIn(0f, 1f) to Color.Transparent,
                                            1f to Color.Transparent
                                        )
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrimaryDockAction(
    manualMode: Boolean,
    streamCount: Int,
    activeStream: StreamSource?,
    accentInk: Color,
    compact: Boolean = false,
    onOpenSourceSelection: () -> Unit,
    onSelectStream: (StreamSource) -> Unit
) {
    val bgBrush = if (ScoldColors.gradientsEnabled) {
        ScoldColors.AccentBrush
    } else {
        Brush.verticalGradient(listOf(ScoldColors.Crimson, ScoldColors.Crimson))
    }

    if (!manualMode) {
        Box(
            modifier = Modifier
                .height(42.dp)
                .clip(CircleShape)
                .background(bgBrush, CircleShape)
                .border(0.75.dp, Color.White.copy(alpha = 0.36f), CircleShape)
                .liquidClickable(pressedScale = 0.94f, haptic = true, onClick = onOpenSourceSelection)
                .padding(horizontal = if (compact) 13.dp else 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Tune, contentDescription = null, tint = accentInk, modifier = Modifier.size(16.dp))
                Text(
                    text = if (compact) {
                        if (streamCount > 0) "Sources ($streamCount)" else "Sources"
                    } else {
                        if (streamCount > 0) "Select Source ($streamCount)" else "Select Source"
                    },
                    color = accentInk,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }
    } else if (activeStream != null) {
        Box(
            modifier = Modifier
                .height(42.dp)
                .clip(CircleShape)
                .background(bgBrush, CircleShape)
                .border(0.75.dp, Color.White.copy(alpha = 0.36f), CircleShape)
                .liquidClickable(pressedScale = 0.94f, haptic = true) { onSelectStream(activeStream) }
                .padding(horizontal = if (compact) 13.dp else 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = accentInk, modifier = Modifier.size(18.dp))
                Text(
                    text = if (compact) "Play" else "Play Best (${activeStream.qualityLabel})",
                    color = accentInk,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }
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

private fun formatClock(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
    else String.format(Locale.US, "%d:%02d", m, s)
}
