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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Hd
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.StreamSource
import com.scold.app.ui.components.GlassCircleButton
import com.scold.app.ui.components.LiquidGlassPanel
import com.scold.app.ui.components.ScoldImage
import com.scold.app.ui.components.liquidBlur
import com.scold.app.ui.components.liquidClickable
import com.scold.app.ui.components.rememberReducedMotion
import com.scold.app.ui.state.DirectPlayOverlayState
import com.scold.app.ui.theme.ScoldColors
import java.util.Locale
import com.scold.app.ui.components.liquidStretchable

/**
 * Full-screen cinematic playback loading experience featuring:
 * - Full-bleed blurred background poster/artwork with smooth vignette
 * - Rounded portrait poster hero, title, episode metadata & resume timestamp
 * - Live Source / Quality / Size telemetry card
 * - Expandable "Select Source" live drawer to pick any discovered stream immediately
 * - Adaptive styling across Liquid Glass, Frosted Glass, and Solid UI surface themes
 */
@Composable
fun DirectPlayLoadingScreen(
    overlay: DirectPlayOverlayState,
    onCancel: () -> Unit,
    onOpenSourceSelection: () -> Unit,
    onRefreshSources: () -> Unit,
    onSelectStream: (StreamSource) -> Unit
) {
    BackHandler(onBack = onCancel)

    val reducedMotion = rememberReducedMotion()
    val transition = rememberInfiniteTransition(label = "dp_loading")

    val bgScale by if (reducedMotion) {
        remember { androidx.compose.runtime.mutableFloatStateOf(1.03f) }
    } else {
        transition.animateFloat(
            initialValue = 1.02f,
            targetValue = 1.10f,
            animationSpec = infiniteRepeatable(
                animation = tween(11_000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "dp_bg_scale"
        )
    }

    val pulseAlpha by if (reducedMotion || !overlay.isFetching) {
        remember { androidx.compose.runtime.mutableFloatStateOf(1f) }
    } else {
        transition.animateFloat(
            initialValue = 0.45f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "dp_pulse"
        )
    }

    // Pick the active preview stream (matched locked source if found, else highest priority stream)
    val activeStream = remember(overlay.streams, overlay.lockedSourceKey) {
        val pref = overlay.lockedSourceKey?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }
        if (pref != null) {
            overlay.streams.firstOrNull { s ->
                s.source.lowercase().contains(pref) || s.name.lowercase().contains(pref)
            } ?: overlay.streams.firstOrNull()
        } else {
            overlay.streams.firstOrNull()
        }
    }

    val displaySource = activeStream?.source?.ifBlank { activeStream.name }
        ?: overlay.lockedSourceKey?.takeIf { it.isNotBlank() }
        ?: overlay.providerName.ifBlank { "Auto" }

    val displayQuality = activeStream?.qualityLabel?.takeIf { it.isNotBlank() }
        ?: overlay.preferredQuality.takeIf { it.isNotBlank() }
        ?: "Auto"

    val displaySize = when {
        !activeStream?.sizeLabel.isNullOrBlank() -> activeStream!!.sizeLabel!!
        activeStream?.isM3u8 == true -> "HLS Stream"
        activeStream?.isDash == true -> "DASH Stream"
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
                if (leftMin > 0) "Resume $pos • ${leftMin}m left" else "Resume $pos"
            } else {
                "Resume $pos"
            }
        }
    }

    val artworkUrl = overlay.backgroundUrl?.takeIf { it.isNotBlank() } ?: overlay.posterUrl
    val isSolid = ScoldColors.surfaceStyle == "Solid"
    val gradOn = ScoldColors.gradientsEnabled
    val canvasBg = ScoldColors.Background

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasBg)
    ) {
        // Full-bleed cinematic background poster / backdrop
        if (!artworkUrl.isNullOrBlank()) {
            ScoldImage(
                url = artworkUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                sizePx = 900,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = bgScale
                        scaleY = bgScale
                    }
                    .let { mod ->
                        if (isSolid) mod.alpha(0.22f)
                        else mod.liquidBlur(18.dp).alpha(0.58f)
                    }
            )
        }

        // Rich multi-stop cinematic scrim anchored to active Background Style
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (gradOn) {
                        Brush.verticalGradient(
                            0.0f to canvasBg.copy(alpha = 0.80f),
                            0.32f to canvasBg.copy(alpha = 0.54f),
                            0.68f to canvasBg.copy(alpha = 0.86f),
                            1.0f to canvasBg.copy(alpha = 0.98f)
                        )
                    } else {
                        Brush.verticalGradient(listOf(canvasBg.copy(alpha = 0.82f), canvasBg.copy(alpha = 0.82f)))
                    }
                )
        )

        // Subtle accent halo behind the poster hero when gradients are enabled and not Solid
        if (gradOn && !isSolid) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                ScoldColors.Crimson.copy(alpha = 0.20f),
                                Color.Transparent
                            ),
                            radius = 900f
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar: Back/Cancel button + Live status badge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassCircleButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Cancel playback",
                    onClick = onCancel,
                    size = 40.dp,
                    iconSize = 20.dp,
                    tint = Color.White,
                    containerColor = if (isSolid) Color(0xFF191C24) else Color(0x70151923)
                )

                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isSolid) Color(0xFF191C24) else Color(0x7A121620))
                        .border(0.85.dp, Color.White.copy(alpha = if (isSolid) 0.14f else 0.24f), CircleShape)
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
                                    overlay.isFetching -> ScoldColors.CrimsonBright.copy(alpha = pulseAlpha)
                                    else -> ScoldColors.Warning
                                }
                            )
                    )
                    Text(
                        text = when {
                            overlay.manualSelectionMode && overlay.isFetching -> "Scanning • ${overlay.streams.size} found"
                            overlay.manualSelectionMode -> "${overlay.streams.size} source${if (overlay.streams.size == 1) "" else "s"} ready"
                            overlay.streams.isNotEmpty() -> "${overlay.streams.size} ready"
                            overlay.isFetching -> "Connecting"
                            else -> "Idle"
                        },
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Hero Poster & Metadata (compacts smoothly when Select Source drawer is expanded)
            Spacer(modifier = Modifier.weight(if (overlay.manualSelectionMode) 0.15f else 0.75f))

            if (!overlay.manualSelectionMode) {
                Box(
                    modifier = Modifier
                        .width(152.dp)
                        .aspectRatio(2f / 3f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFF141821))
                        .border(
                            1.1.dp,
                            Brush.linearGradient(
                                listOf(Color.White.copy(alpha = 0.36f), Color.White.copy(alpha = 0.08f))
                            ),
                            RoundedCornerShape(22.dp)
                        )
                ) {
                    ScoldImage(
                        url = overlay.posterUrl ?: overlay.backgroundUrl,
                        contentDescription = overlay.title,
                        contentScale = ContentScale.Crop,
                        sizePx = 520,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Subtle quality badge overlay on poster
                    if (displayQuality != "Auto") {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xC8080A10))
                                .border(0.6.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = displayQuality.uppercase(Locale.US),
                                color = Color.White,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.4.sp
                            )
                        }
                    }
                }
                Spacer(Modifier.height(22.dp))
            } else {
                // Compact horizontal header when Select Source list is expanded
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(56.dp)
                            .aspectRatio(2f / 3f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF141821))
                            .border(0.8.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(12.dp))
                    ) {
                        ScoldImage(
                            url = overlay.posterUrl ?: overlay.backgroundUrl,
                            contentDescription = overlay.title,
                            contentScale = ContentScale.Crop,
                            sizePx = 220,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = overlay.title,
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (overlay.subtitle.isNotBlank()) {
                            Text(
                                text = overlay.subtitle,
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (resumeBadge != null) {
                            Text(
                                text = resumeBadge,
                                color = ScoldColors.CrimsonBright,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            if (!overlay.manualSelectionMode) {
                Text(
                    text = overlay.title,
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = buildString {
                        if (overlay.subtitle.isNotBlank()) append(overlay.subtitle)
                        if (overlay.providerName.isNotBlank()) {
                            if (isNotEmpty()) append("  •  ")
                            append(overlay.providerName)
                        }
                    },
                    color = Color.White.copy(alpha = 0.74f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (resumeBadge != null) {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(ScoldColors.Crimson.copy(alpha = 0.22f))
                            .border(0.75.dp, ScoldColors.CrimsonBright.copy(alpha = 0.45f), CircleShape)
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = ScoldColors.CrimsonBright,
                            modifier = Modifier.size(13.dp).liquidStretchable()
                        )
                        Text(
                            text = resumeBadge,
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))
            }

            // 3-Column Stream Detail Telemetry Card: Source • Quality • Size
            LiquidGlassPanel(
                elevated = true,
                shape = RoundedCornerShape(22.dp),
                cornerRadiusForSheen = 22.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 14.dp, horizontal = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TelemetryCell(
                            icon = Icons.Rounded.Cloud,
                            label = "SOURCE",
                            value = displaySource,
                            modifier = Modifier.weight(1.25f)
                        )
                        TelemetryDivider()
                        TelemetryCell(
                            icon = Icons.Rounded.Hd,
                            label = "QUALITY",
                            value = displayQuality,
                            highlight = displayQuality.equals("4K", true) || displayQuality.equals("1080p", true),
                            modifier = Modifier.weight(0.85f)
                        )
                        TelemetryDivider()
                        TelemetryCell(
                            icon = Icons.Rounded.DataUsage,
                            label = "SIZE",
                            value = displaySize,
                            modifier = Modifier.weight(0.95f)
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    if (overlay.isFetching) {
                        LinearProgressIndicator(
                            color = ScoldColors.CrimsonBright,
                            trackColor = Color.White.copy(alpha = 0.14f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .clip(CircleShape)
                        )
                        Spacer(Modifier.height(8.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (overlay.isFetching) {
                            CircularProgressIndicator(
                                color = ScoldColors.CrimsonBright,
                                strokeWidth = 1.8.dp,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(
                            text = overlay.statusText.ifBlank {
                                if (overlay.isFetching) "Preparing stream…" else "Ready to play"
                            },
                            color = Color.White.copy(alpha = 0.80f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Expandable Interactive "Select Source" List
            AnimatedVisibility(
                visible = overlay.manualSelectionMode,
                enter = fadeIn(tween(180)) + expandVertically(tween(240)),
                exit = fadeOut(tween(120)) + shrinkVertically(tween(180)),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = true)
                    .padding(top = 14.dp)
            ) {
                LiquidGlassPanel(
                    elevated = true,
                    shape = RoundedCornerShape(24.dp),
                    cornerRadiusForSheen = 24.dp,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Select Source",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (overlay.isFetching) "More servers appearing live…"
                                    else "${overlay.streams.size} playable link${if (overlay.streams.size == 1) "" else "s"} available",
                                    color = Color.White.copy(alpha = 0.62f),
                                    fontSize = 11.sp
                                )
                            }
                            IconButton(onClick = onRefreshSources) {
                                Icon(
                                    Icons.Rounded.Refresh,
                                    contentDescription = "Scan all sources",
                                    tint = ScoldColors.CrimsonBright,
                                    modifier = Modifier.size(20.dp).liquidStretchable()
                                )
                            }
                        }

                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                        if (overlay.streams.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(24.dp)
                                ) {
                                    if (overlay.isFetching) {
                                        CircularProgressIndicator(
                                            color = ScoldColors.CrimsonBright,
                                            strokeWidth = 2.6.dp,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Text(
                                            "Scanning provider servers…",
                                            color = Color.White.copy(alpha = 0.78f),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    } else {
                                        Text(
                                            "No playable sources found.",
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            "Try scanning again or go back to pick another provider.",
                                            color = Color.White.copy(alpha = 0.65f),
                                            fontSize = 12.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                itemsIndexed(
                                    items = overlay.streams,
                                    key = { _, s -> s.url }
                                ) { index, stream ->
                                    val pref = overlay.lockedSourceKey?.trim()?.lowercase().orEmpty()
                                    val isLockedMatch = pref.isNotEmpty() && (
                                        stream.source.lowercase().contains(pref) ||
                                            stream.name.lowercase().contains(pref)
                                        )
                                    DirectPlaySourceRow(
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

            if (!overlay.manualSelectionMode) {
                Spacer(modifier = Modifier.weight(1f))
            } else {
                Spacer(Modifier.height(14.dp))
            }

            // Bottom Action Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!overlay.manualSelectionMode) {
                    Button(
                        onClick = onOpenSourceSelection,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF07080B)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp).liquidStretchable())
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (overlay.streams.isNotEmpty()) {
                                "Select Source (${overlay.streams.size})"
                            } else {
                                "Select Source"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 1
                        )
                    }
                } else if (activeStream != null) {
                    Button(
                        onClick = { onSelectStream(activeStream) },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF07080B)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp).liquidStretchable())
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Play Best (${activeStream.qualityLabel})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 1
                        )
                    }
                }

                OutlinedButton(
                    onClick = onCancel,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isSolid) Color(0xFF171A22) else Color.White.copy(alpha = 0.08f),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .height(52.dp)
                        .then(
                            if (overlay.manualSelectionMode && activeStream == null) Modifier.weight(1f)
                            else Modifier.width(108.dp)
                        )
                ) {
                    Text("Cancel", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun TelemetryCell(
    icon: ImageVector,
    label: String,
    value: String,
    highlight: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.56f),
                modifier = Modifier.size(12.dp).liquidStretchable()
            )
            Text(
                label,
                color = Color.White.copy(alpha = 0.56f),
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.7.sp
            )
        }
        Text(
            text = value,
            color = if (highlight) ScoldColors.CrimsonBright else Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun TelemetryDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(30.dp)
            .background(Color.White.copy(alpha = 0.12f))
    )
}

@Composable
private fun DirectPlaySourceRow(
    stream: StreamSource,
    isBest: Boolean,
    isLocked: Boolean,
    onClick: () -> Unit
) {
    val formatTag = when {
        stream.isM3u8 -> "HLS"
        stream.isDash -> "DASH"
        else -> "MP4"
    }
    val sizeText = when {
        !stream.sizeLabel.isNullOrBlank() -> stream.sizeLabel
        stream.isM3u8 || stream.isDash -> "Stream"
        else -> null
    }
    val isSolid = ScoldColors.surfaceStyle == "Solid"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                when {
                    isLocked -> ScoldColors.Crimson.copy(alpha = 0.22f)
                    isSolid -> Color(0xFF1F232C)
                    else -> Color.White.copy(alpha = 0.08f)
                }
            )
            .border(
                width = if (isLocked) 1.dp else 0.7.dp,
                color = if (isLocked) ScoldColors.CrimsonBright.copy(alpha = 0.6f)
                else Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(16.dp)
            )
            .liquidClickable(pressedScale = 0.97f, haptic = true, onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 12.dp),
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
                    color = Color.White,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (isLocked) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(ScoldColors.Crimson.copy(alpha = 0.3f))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = ScoldColors.CrimsonBright, modifier = Modifier.size(9.dp).liquidStretchable())
                        Text("LOCKED", color = ScoldColors.CrimsonBright, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold)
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

            if (stream.name.isNotBlank() && stream.name != stream.source) {
                Text(
                    text = stream.name,
                    color = Color.White.copy(alpha = 0.62f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                SourceSpecChip(stream.qualityLabel, accent = stream.quality >= 1080)
                SourceSpecChip(formatTag)
                if (sizeText != null) {
                    SourceSpecChip(sizeText)
                }
            }
        }

        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (isLocked) ScoldColors.Crimson else Color.White.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.PlayArrow,
                contentDescription = "Play this source",
                tint = Color.White,
                modifier = Modifier.size(19.dp).liquidStretchable()
            )
        }
    }
}

@Composable
private fun SourceSpecChip(label: String, accent: Boolean = false) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(if (accent) ScoldColors.Crimson.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.10f))
            .padding(horizontal = 7.dp, vertical = 2.5.dp)
    ) {
        Text(
            text = label,
            color = if (accent) ScoldColors.CrimsonBright else Color.White.copy(alpha = 0.85f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun formatClock(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
    else String.format(Locale.US, "%d:%02d", m, s)
}
