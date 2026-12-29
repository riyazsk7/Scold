package com.scold.app.ui.screens

import android.content.Intent
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.CastMember
import com.scold.app.data.model.EpisodeItem
import com.scold.app.data.model.MediaDetails
import com.scold.app.data.model.MediaItem
import com.scold.app.data.model.StreamSource
import com.scold.app.ui.components.GlassCircleButton
import com.scold.app.ui.components.LiquidAtmosphereBackdrop
import com.scold.app.ui.components.LiquidGlassPanel
import com.scold.app.ui.components.LiquidGlassPill
import com.scold.app.ui.components.MediaPosterCard
import com.scold.app.ui.components.ScoldImage
import com.scold.app.ui.components.ScoldLogoImage
import com.scold.app.ui.components.adaptiveGlassSheen
import com.scold.app.ui.components.liquidClickable
import com.scold.app.ui.state.ScoldUiState
import com.scold.app.ui.theme.ScoldColors

@Composable
internal fun NonBlockingShimmerBar(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "top_sync_shimmer")
    val shift by transition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sync_shift"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(2.5.dp)
            .background(Color.White.copy(alpha = 0.06f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .background(
                    Brush.horizontalGradient(
                        0f to Color.Transparent,
                        (shift - 0.18f).coerceIn(0f, 1f) to Color.Transparent,
                        shift.coerceIn(0f, 1f) to ScoldColors.CrimsonBright,
                        (shift + 0.18f).coerceIn(0f, 1f) to Color.Transparent,
                        1f to Color.Transparent
                    )
                )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailsOverlay(
    state: ScoldUiState,
    onDismiss: () -> Unit,
    onToggleMyList: (MediaItem) -> Unit,
    onPlayClicked: (MediaDetails, String, EpisodeItem?, Boolean, Boolean) -> Unit,
    onTriggerPrimaryAction: (MediaItem, Boolean, Boolean) -> Unit,
    onStreamSelected: (MediaDetails, StreamSource, EpisodeItem?) -> Unit,
    onStreamDownload: (MediaDetails, StreamSource, EpisodeItem?) -> Unit,
    onDismissStreamPicker: () -> Unit,
    onRecommendationClick: (MediaItem) -> Unit,
    onCastClick: (CastMember) -> Unit
) {
    val context = LocalContext.current
    BackHandler { onDismiss() }

    val preview = state.selectedPreviewItem
    val listState = rememberLazyListState()
    val scrolledPastHero by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 300 }
    }
    val topBarBg by animateColorAsState(
        targetValue = if (scrolledPastHero) ScoldColors.Background.copy(alpha = 0.88f) else Color.Transparent,
        label = "details_topbar_bg"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScoldColors.Background)
    ) {
        LiquidAtmosphereBackdrop(subtleOrbs = true)

        when {
            state.detailsError != null && state.selectedDetails == null -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassPanel(
                        shape = RoundedCornerShape(26.dp),
                        cornerRadiusForSheen = 26.dp,
                        elevated = true
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Rounded.CloudOff,
                                contentDescription = null,
                                tint = ScoldColors.Warning,
                                modifier = Modifier.size(36.dp)
                            )
                            Text("Unable to load title", style = MaterialTheme.typography.titleLarge)
                            Text(
                                state.detailsError,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ScoldColors.TextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = onDismiss,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ScoldColors.TextPrimary,
                                    contentColor = ScoldColors.Background
                                )
                            ) { Text("Go Back", fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }

            state.selectedDetails != null || preview != null -> {
                val details = state.selectedDetails ?: MediaDetails(
                    title = preview?.title.orEmpty(),
                    url = preview?.url.orEmpty(),
                    providerName = preview?.providerName.orEmpty(),
                    type = preview?.type ?: "Movie",
                    posterUrl = preview?.posterUrl,
                    backgroundUrl = preview?.backgroundUrl ?: preview?.posterUrl,
                    posterHeaders = preview?.posterHeaders.orEmpty(),
                    year = preview?.year,
                    rating = preview?.rating,
                    plot = preview?.plot,
                    tags = preview?.tags.orEmpty()
                )
                val mediaId = "${details.providerName}::${details.url}"
                val mediaItem = preview ?: MediaItem(
                    title = details.title,
                    url = details.url,
                    providerName = details.providerName,
                    posterUrl = details.posterUrl,
                    backgroundUrl = details.backgroundUrl,
                    posterHeaders = details.posterHeaders,
                    type = details.type,
                    year = details.year,
                    rating = details.rating,
                    plot = details.plot,
                    tags = details.tags
                )
                val inMyList = state.myList.any { it.id == mediaId }
                val cwItem = state.continueWatching.firstOrNull { it.id == mediaId }
                val hasEpisodes = details.episodes.isNotEmpty()
                val castMembers = remember(details.castMembers, details.cast) {
                    if (details.castMembers.isNotEmpty()) details.castMembers
                    else details.cast.map { CastMember(name = it, role = "Cast") }
                }
                val hasCast = castMembers.isNotEmpty()
                val seasons = remember(details.episodes) {
                    details.episodes.map { it.season }.distinct().sorted()
                }
                var selectedSeason by remember(seasons) {
                    mutableIntStateOf(cwItem?.season?.takeIf { it in seasons } ?: seasons.firstOrNull() ?: 1)
                }
                var reverseEpisodes by remember { mutableStateOf(false) }
                var plotExpanded by remember(details.url) { mutableStateOf(false) }

                val tabs = remember(hasEpisodes, hasCast, details.recommendations.isNotEmpty()) {
                    buildList {
                        add("Overview")
                        if (hasEpisodes) add("Episodes")
                        if (hasCast) add("Cast")
                        if (details.recommendations.isNotEmpty()) add("Related")
                    }
                }
                var activeTabIndex by remember(details.url) { mutableIntStateOf(0) }
                LaunchedEffect(tabs.size) {
                    if (activeTabIndex >= tabs.size) activeTabIndex = 0
                }

                val visibleEpisodes = remember(details.episodes, selectedSeason, reverseEpisodes) {
                    val base = details.episodes.filter { it.season == selectedSeason }
                    if (reverseEpisodes) base.reversed() else base
                }

                val resumeEp = remember(details.episodes, cwItem) {
                    if (cwItem?.episodeData != null) {
                        details.episodes.firstOrNull { it.data == cwItem.episodeData }
                    } else null
                }
                val primaryEp = if (details.movieDataUrl == null) {
                    resumeEp ?: details.episodes.firstOrNull()
                } else null
                val primaryData = primaryEp?.data ?: details.movieDataUrl ?: details.episodes.firstOrNull()?.data

                val heroBackdrop = details.backgroundUrl ?: details.posterUrl

                // iOS 26/27 Real-Time Blurred Ambient Backdrop extending smoothly across full screen
                Box(modifier = Modifier.fillMaxSize()) {
                    ScoldImage(
                        url = heroBackdrop,
                        headers = details.posterHeaders,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(580.dp)
                            .alpha(0.45f)
                            .let {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) it.blur(36.dp) else it
                            }
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                if (ScoldColors.gradientsEnabled) {
                                    Brush.verticalGradient(
                                        0f to ScoldColors.Background.copy(alpha = 0.25f),
                                        0.38f to ScoldColors.Background.copy(alpha = 0.72f),
                                        0.72f to ScoldColors.Background.copy(alpha = 0.94f),
                                        1f to ScoldColors.Background
                                    )
                                } else {
                                    Brush.verticalGradient(
                                        listOf(
                                            ScoldColors.Background.copy(alpha = 0.80f),
                                            ScoldColors.Background.copy(alpha = 0.80f)
                                        )
                                    )
                                }
                            )
                    )
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 72.dp)
                ) {
                    // 1. Edge-to-Edge Immersive Hero + Floating Glass Poster + Transparent Title PNG
                    item(key = "details_hero") {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            ScoldImage(
                                url = heroBackdrop,
                                headers = details.posterHeaders,
                                contentDescription = details.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(356.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(356.dp)
                                    .background(
                                        if (ScoldColors.gradientsEnabled) {
                                            Brush.verticalGradient(
                                                0f to ScoldColors.Background.copy(alpha = 0.56f),
                                                0.30f to ScoldColors.Background.copy(alpha = 0.14f),
                                                0.72f to ScoldColors.Background.copy(alpha = 0.80f),
                                                1f to ScoldColors.Background
                                            )
                                        } else {
                                            Brush.verticalGradient(
                                                listOf(
                                                    ScoldColors.Background.copy(alpha = 0.52f),
                                                    ScoldColors.Background.copy(alpha = 0.52f)
                                                )
                                            )
                                        }
                                    )
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 152.dp, start = 16.dp, end = 16.dp, bottom = 10.dp),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // Floating 5-layer Glass Poster
                                Box(
                                    modifier = Modifier
                                        .width(124.dp)
                                        .aspectRatio(2f / 3f)
                                        .clip(RoundedCornerShape(20.dp))
                                        .border(1.1.dp, ScoldColors.GlassEdgeBrush, RoundedCornerShape(20.dp))
                                        .adaptiveGlassSheen(cornerRadius = 20.dp, topAlpha = 0.22f)
                                ) {
                                    ScoldImage(
                                        url = details.posterUrl ?: details.backgroundUrl,
                                        headers = details.posterHeaders,
                                        contentDescription = details.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    details.rating?.let { r ->
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xCC07090F),
                                            border = BorderStroke(0.6.dp, ScoldColors.Gold.copy(alpha = 0.45f)),
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(7.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Icon(
                                                    Icons.Rounded.Star,
                                                    contentDescription = null,
                                                    tint = ScoldColors.Gold,
                                                    modifier = Modifier.size(10.dp)
                                                )
                                                Text(
                                                    text = r,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = ScoldColors.Gold
                                                )
                                            }
                                        }
                                    }
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(bottom = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(9.dp)
                                ) {
                                    // Clean glass provider & format chips
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        LiquidGlassPill(selected = true, accentColor = ScoldColors.Crimson) {
                                            Text(
                                                text = details.providerName.ifBlank { "Source" },
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                            )
                                        }
                                        LiquidGlassPill {
                                            Text(
                                                text = details.type,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = ScoldColors.TextPrimary,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                            )
                                        }
                                        details.contentRating?.let { cr ->
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = Color.White.copy(alpha = 0.10f),
                                                border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.24f))
                                            ) {
                                                Text(
                                                    text = cr,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Transparent crisp Title PNG Logo (with zero dark rectangle + styled text fallback!)
                                    ScoldLogoImage(
                                        url = details.logoUrl,
                                        title = details.title,
                                        headers = details.posterHeaders,
                                        alignment = Alignment.CenterStart,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(64.dp)
                                    ) {
                                        Text(
                                            text = details.title,
                                            style = MaterialTheme.typography.headlineMedium.copy(
                                                fontSize = 25.sp,
                                                fontWeight = FontWeight.Black,
                                                lineHeight = 29.sp,
                                                letterSpacing = (-0.4).sp,
                                                color = Color.White,
                                                shadow = Shadow(
                                                    color = Color(0xCC000000),
                                                    offset = Offset(0f, 3f),
                                                    blurRadius = 10f
                                                )
                                            ),
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    // Compact metadata row
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        details.year?.let {
                                            Text(
                                                text = it.toString(),
                                                color = ScoldColors.TextPrimary.copy(alpha = 0.88f),
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        details.durationMinutes?.let { mins ->
                                            Text("•", color = ScoldColors.TextMuted, fontSize = 11.sp)
                                            val label = if (mins >= 60) "${mins / 60}h ${mins % 60}m" else "${mins}m"
                                            Text(
                                                text = label,
                                                color = ScoldColors.TextSecondary,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                        if (hasEpisodes) {
                                            Text("•", color = ScoldColors.TextMuted, fontSize = 11.sp)
                                            Text(
                                                text = "${seasons.size}S · ${details.episodes.size}E",
                                                color = ScoldColors.TextSecondary,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Elevated 5-Layer Liquid Glass Quick-Stats Strip
                    item(key = "quick_stats") {
                        val statItems = buildList {
                            details.rating?.let { add(Triple(Icons.Rounded.Star, "$it / 10", "Rating")) }
                            details.year?.let { add(Triple(Icons.Rounded.CalendarMonth, it.toString(), "Year")) }
                            if (details.durationMinutes != null) {
                                val mins = details.durationMinutes
                                add(
                                    Triple(
                                        Icons.Rounded.Schedule,
                                        if (mins >= 60) "${mins / 60}h ${mins % 60}m" else "${mins}m",
                                        "Runtime"
                                    )
                                )
                            } else if (hasEpisodes) {
                                add(
                                    Triple(
                                        Icons.Rounded.Tv,
                                        "${details.episodes.size} eps",
                                        "${seasons.size} season${if (seasons.size == 1) "" else "s"}"
                                    )
                                )
                            }
                            if (hasCast) {
                                add(Triple(Icons.Rounded.Groups, "${castMembers.size}", "Cast"))
                            }
                            if (details.isComingSoon) {
                                add(Triple(Icons.Rounded.Schedule, "Soon", "Status"))
                            }
                        }
                        if (statItems.size >= 2) {
                            LiquidGlassPanel(
                                shape = RoundedCornerShape(22.dp),
                                cornerRadiusForSheen = 22.dp,
                                elevated = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 13.dp, horizontal = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    statItems.take(4).forEachIndexed { idx, (icon, value, label) ->
                                        if (idx > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .width(0.7.dp)
                                                    .height(26.dp)
                                                    .background(ScoldColors.GlassBorder)
                                            )
                                        }
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    icon,
                                                    contentDescription = null,
                                                    tint = if (label == "Rating") ScoldColors.Gold else ScoldColors.CrimsonBright,
                                                    modifier = Modifier.size(13.5.dp)
                                                )
                                                Text(
                                                    text = value,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ScoldColors.TextPrimary
                                                )
                                            }
                                            Text(
                                                text = label,
                                                fontSize = 10.sp,
                                                color = ScoldColors.TextMuted
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Always-Active Action Dock (ZERO dead "Loading..." button!)
                    item(key = "actions") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Luminous Instant Play / Resume Pill
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    Color.White,
                                                    Color(0xFFEAEFF7)
                                                )
                                            )
                                        )
                                        .border(
                                            0.9.dp,
                                            Color.White.copy(alpha = 0.85f),
                                            CircleShape
                                        )
                                        .liquidClickable(pressedScale = 0.96f, haptic = true) {
                                            if (!primaryData.isNullOrBlank()) {
                                                onPlayClicked(details, primaryData, primaryEp, false, false)
                                            } else {
                                                onTriggerPrimaryAction(mediaItem, false, false)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            tint = Color(0xFF07090F),
                                            modifier = Modifier.size(23.dp)
                                        )
                                        Text(
                                            text = when {
                                                cwItem != null && primaryEp != null -> "Resume S${primaryEp.season} E${primaryEp.episode}"
                                                cwItem != null -> "Resume"
                                                primaryEp != null -> "Play S${primaryEp.season} E${primaryEp.episode}"
                                                else -> "Watch Now"
                                            },
                                            color = Color(0xFF07090F),
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.5.sp
                                        )
                                    }
                                }

                                GlassCircleButton(
                                    icon = Icons.Rounded.Tune,
                                    contentDescription = "Choose Source",
                                    onClick = {
                                        if (!primaryData.isNullOrBlank()) {
                                            onPlayClicked(details, primaryData, primaryEp, false, true)
                                        } else {
                                            onTriggerPrimaryAction(mediaItem, false, true)
                                        }
                                    },
                                    size = 52.dp,
                                    iconSize = 20.dp,
                                    tint = Color.White,
                                    containerColor = ScoldColors.SurfaceElevated
                                )

                                GlassCircleButton(
                                    icon = if (inMyList) Icons.Rounded.Check else Icons.Rounded.Add,
                                    contentDescription = if (inMyList) "Saved" else "Add to List",
                                    onClick = { onToggleMyList(mediaItem) },
                                    size = 52.dp,
                                    iconSize = 22.dp,
                                    tint = if (inMyList) ScoldColors.CrimsonBright else Color.White,
                                    containerColor = if (inMyList) ScoldColors.CrimsonSoft else ScoldColors.SurfaceElevated
                                )

                                GlassCircleButton(
                                    icon = Icons.Rounded.Download,
                                    contentDescription = "Download",
                                    onClick = {
                                        if (!primaryData.isNullOrBlank()) {
                                            onPlayClicked(details, primaryData, primaryEp, true, false)
                                        } else {
                                            onTriggerPrimaryAction(mediaItem, true, false)
                                        }
                                    },
                                    size = 52.dp,
                                    iconSize = 21.dp,
                                    tint = Color.White,
                                    containerColor = ScoldColors.SurfaceElevated
                                )
                            }

                            if (cwItem != null && cwItem.durationMs > 0L) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(4.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.14f))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(cwItem.progress.coerceIn(0.03f, 1f))
                                                .height(4.dp)
                                                .background(ScoldColors.AccentBrush)
                                        )
                                    }
                                    cwItem.remainingLabel?.let { left ->
                                        Text(
                                            text = left,
                                            fontSize = 11.sp,
                                            color = ScoldColors.TextSecondary,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4. Ultra-Modern Glass Segmented Tab Bar (Overview | Episodes | Cast | Related)
                    if (tabs.size > 1) {
                        item(key = "segmented_tabs") {
                            LiquidGlassPanel(
                                shape = CircleShape,
                                cornerRadiusForSheen = 28.dp,
                                elevated = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    tabs.forEachIndexed { idx, label ->
                                        val selected = idx == activeTabIndex
                                        val pillColor by animateColorAsState(
                                            targetValue = if (selected) Color.White else Color.Transparent,
                                            label = "tab_pill_bg"
                                        )
                                        val textColor by animateColorAsState(
                                            targetValue = if (selected) Color(0xFF07090F) else ScoldColors.TextSecondary,
                                            label = "tab_pill_text"
                                        )
                                        Surface(
                                            shape = CircleShape,
                                            color = pillColor,
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(CircleShape)
                                                .clickable { activeTabIndex = idx }
                                        ) {
                                            Text(
                                                text = label,
                                                fontSize = 12.sp,
                                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                color = textColor,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                modifier = Modifier.padding(vertical = 9.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        item(key = "tabs_spacer") {
                            Spacer(Modifier.height(10.dp))
                        }
                    }

                    when (tabs.getOrNull(activeTabIndex)) {
                        "Overview" -> {
                            // Synopsis in 5-layer Liquid Glass Panel
                            if (!details.plot.isNullOrBlank()) {
                                item(key = "plot") {
                                    LiquidGlassPanel(
                                        shape = RoundedCornerShape(22.dp),
                                        cornerRadiusForSheen = 22.dp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 6.dp)
                                            .liquidClickable(pressedScale = 0.99f, haptic = false) {
                                                plotExpanded = !plotExpanded
                                            }
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(7.dp)
                                        ) {
                                            Text(
                                                text = "Synopsis",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = ScoldColors.TextPrimary
                                                )
                                            )
                                            Text(
                                                text = details.plot,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    lineHeight = 22.sp,
                                                    color = ScoldColors.TextSecondary
                                                ),
                                                maxLines = if (plotExpanded) Int.MAX_VALUE else 4,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (details.plot.length > 170) {
                                                Text(
                                                    text = if (plotExpanded) "Show less" else "Read more",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = ScoldColors.CrimsonBright
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Genres
                            if (details.tags.isNotEmpty()) {
                                item(key = "tags") {
                                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                                        Text(
                                            text = "Genres",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = ScoldColors.TextPrimary
                                            )
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            details.tags.take(12).forEach { tag ->
                                                LiquidGlassPill {
                                                    Text(
                                                        text = tag,
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = ScoldColors.TextPrimary,
                                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Cast Photo Rail (tap any actor -> Cast Profile!)
                            if (hasCast) {
                                item(key = "cast_rail") {
                                    Column(modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .width(3.5.dp)
                                                        .height(17.dp)
                                                        .clip(CircleShape)
                                                        .background(ScoldColors.AccentBrush)
                                                )
                                                Text(
                                                    text = "Cast & Crew",
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        color = ScoldColors.TextPrimary
                                                    )
                                                )
                                            }
                                            val castTabIdx = tabs.indexOf("Cast")
                                            if (castTabIdx >= 0 && castMembers.size > 4) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier
                                                        .clip(CircleShape)
                                                        .clickable { activeTabIndex = castTabIdx }
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = "View all",
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = ScoldColors.CrimsonBright
                                                    )
                                                    Icon(
                                                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                                        contentDescription = null,
                                                        tint = ScoldColors.CrimsonBright,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(Modifier.height(12.dp))
                                        LazyRow(
                                            contentPadding = PaddingValues(horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            items(castMembers.take(18), key = { it.name }) { member ->
                                                CastPortraitCard(
                                                    member = member,
                                                    onClick = { onCastClick(member) },
                                                    modifier = Modifier.width(96.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Source Information Card
                            item(key = "source_info") {
                                LiquidGlassPanel(
                                    shape = RoundedCornerShape(22.dp),
                                    cornerRadiusForSheen = 22.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.Layers,
                                                contentDescription = null,
                                                tint = ScoldColors.CrimsonBright,
                                                modifier = Modifier.size(17.dp)
                                            )
                                            Text(
                                                text = "Source Information",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = ScoldColors.TextPrimary
                                                )
                                            )
                                        }
                                        Text(
                                            text = "Extension: ${details.providerName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ScoldColors.TextSecondary
                                        )
                                        Text(
                                            text = "Format: ${details.type}${if (hasEpisodes) " • ${seasons.size} season(s), ${details.episodes.size} episode(s)" else ""}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ScoldColors.TextSecondary
                                        )
                                        details.imdbId?.let { id ->
                                            Text(
                                                text = "IMDb ID: $id",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ScoldColors.TextSecondary
                                            )
                                        }
                                        Text(
                                            text = "Tip: Tap the sliders icon beside Watch Now to pick a server (4K / 1080p / HLS).",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ScoldColors.TextMuted
                                        )
                                    }
                                }
                            }
                        }

                        "Episodes" -> {
                            item(key = "season_controls") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (seasons.size > 1) {
                                        LazyRow(
                                            contentPadding = PaddingValues(horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            items(seasons) { season ->
                                                val selected = season == selectedSeason
                                                LiquidGlassPill(
                                                    selected = selected,
                                                    onClick = { selectedSeason = season }
                                                ) {
                                                    Text(
                                                        text = "Season $season",
                                                        fontSize = 12.sp,
                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (selected) Color.White else ScoldColors.TextSecondary,
                                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${visibleEpisodes.size} Episodes",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ScoldColors.TextSecondary
                                        )
                                        LiquidGlassPill(onClick = { reverseEpisodes = !reverseEpisodes }) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    Icons.Rounded.SwapVert,
                                                    contentDescription = "Sort",
                                                    tint = ScoldColors.TextSecondary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = if (reverseEpisodes) "Newest" else "Oldest",
                                                    fontSize = 11.sp,
                                                    color = ScoldColors.TextPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            items(
                                visibleEpisodes,
                                key = { "${it.season}_${it.episode}_${it.data}" }
                            ) { ep ->
                                val epProgress = if (cwItem?.episodeData == ep.data) cwItem.progress else 0f
                                EpisodeCard(
                                    episode = ep,
                                    fallbackPoster = details.backgroundUrl ?: details.posterUrl,
                                    progress = epProgress,
                                    onPlay = { onPlayClicked(details, ep.data, ep, false, false) },
                                    onDownload = { onPlayClicked(details, ep.data, ep, true, false) }
                                )
                            }
                        }

                        "Cast" -> {
                            val rows = castMembers.chunked(3)
                            items(rows.size, key = { idx -> "cast_grid_row_$idx" }) { idx ->
                                val rowItems = rows[idx]
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowItems.forEach { member ->
                                        CastPortraitCard(
                                            member = member,
                                            onClick = { onCastClick(member) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(3 - rowItems.size) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        "Related" -> {
                            item(key = "related_grid") {
                                Column(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    details.recommendations.chunked(3).forEach { rowItems ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            rowItems.forEach { rec ->
                                                MediaPosterCard(
                                                    item = rec,
                                                    showRatingBadge = state.settings.showRatingBadges,
                                                    onClick = { onRecommendationClick(rec) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            repeat(3 - rowItems.size) {
                                                Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Stream Selector Bottom Sheet (5-layer Liquid Glass)
                if (state.streamPickerVisible) {
                    var streamFilter by remember(state.foundStreams) { mutableStateOf("All") }
                    val filterOptions = remember(state.foundStreams) {
                        buildList {
                            add("All")
                            if (state.foundStreams.any { it.qualityLabel == "4K" }) add("4K")
                            if (state.foundStreams.any { it.qualityLabel == "1080p" }) add("1080p")
                            if (state.foundStreams.any { it.qualityLabel == "720p" }) add("720p")
                            if (state.foundStreams.any { it.isM3u8 }) add("HLS")
                            if (state.foundStreams.any { !it.isM3u8 && !it.isDash }) add("Direct")
                        }
                    }
                    val filteredStreams = remember(state.foundStreams, streamFilter) {
                        when (streamFilter) {
                            "4K", "1080p", "720p" -> state.foundStreams.filter { it.qualityLabel == streamFilter }
                            "HLS" -> state.foundStreams.filter { it.isM3u8 }
                            "Direct" -> state.foundStreams.filter { !it.isM3u8 && !it.isDash }
                            else -> state.foundStreams
                        }
                    }

                    ModalBottomSheet(
                        onDismissRequest = onDismissStreamPicker,
                        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                        containerColor = ScoldColors.SurfaceElevated,
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 18.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        if (state.streamPickerDownloadMode) "Choose Stream to Download" else "Select Source",
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    Text(
                                        state.pendingStreamTitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (state.foundSubtitles.isNotEmpty()) {
                                    LiquidGlassPill {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.Subtitles,
                                                contentDescription = null,
                                                tint = ScoldColors.CrimsonBright,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                "${state.foundSubtitles.size} CC",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }

                            if (!state.isLoadingStreams && filterOptions.size > 2) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    items(filterOptions) { opt ->
                                        val selected = opt == streamFilter
                                        LiquidGlassPill(
                                            selected = selected,
                                            onClick = { streamFilter = opt }
                                        ) {
                                            Text(
                                                text = opt,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) Color.White else ScoldColors.TextSecondary,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            when {
                                state.isLoadingStreams -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 36.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                color = ScoldColors.Crimson,
                                                strokeWidth = 2.5.dp
                                            )
                                            Text(
                                                "Finding playable streams from ${details.providerName}…",
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                }

                                state.streamError != null && state.foundStreams.isEmpty() -> {
                                    LiquidGlassPanel(
                                        shape = RoundedCornerShape(16.dp),
                                        accentTinted = true,
                                        accentColor = ScoldColors.Warning,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            state.streamError,
                                            color = ScoldColors.Warning,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.padding(16.dp)
                                        )
                                    }
                                }

                                else -> {
                                    LazyColumn(
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.height((filteredStreams.size * 74).coerceIn(80, 380).dp)
                                    ) {
                                        items(filteredStreams, key = { it.url }) { stream ->
                                            StreamSourceCard(
                                                stream = stream,
                                                downloadMode = state.streamPickerDownloadMode,
                                                onPrimaryClick = {
                                                    if (state.streamPickerDownloadMode) {
                                                        onStreamDownload(details, stream, state.pendingEpisodeItem)
                                                    } else {
                                                        onStreamSelected(details, stream, state.pendingEpisodeItem)
                                                    }
                                                },
                                                onDownloadClick = {
                                                    onStreamDownload(details, stream, state.pendingEpisodeItem)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                        }
                    }
                }
            }
        }

        // Scroll-aware floating glass top bar + subtle non-blocking sync line
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(topBarBg)
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                GlassCircleButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    onClick = onDismiss,
                    size = 40.dp,
                    iconSize = 20.dp
                )

                val barTitle = state.selectedDetails?.title ?: preview?.title.orEmpty()
                AnimatedVisibility(
                    visible = scrolledPastHero && barTitle.isNotBlank(),
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = barTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = ScoldColors.TextPrimary
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }

                val shareDetails = state.selectedDetails
                if (shareDetails != null) {
                    GlassCircleButton(
                        icon = Icons.Rounded.Share,
                        contentDescription = "Share",
                        onClick = {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "${shareDetails.title}${shareDetails.year?.let { " ($it)" }.orEmpty()} — ${shareDetails.url}"
                                )
                            }
                            runCatching { context.startActivity(Intent.createChooser(send, "Share title")) }
                        },
                        size = 40.dp,
                        iconSize = 18.dp
                    )
                } else {
                    Spacer(Modifier.size(40.dp))
                }
            }
            if (state.isLoadingDetails) {
                NonBlockingShimmerBar()
            }
        }
    }
}

@Composable
private fun CastPortraitCard(
    member: CastMember,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .liquidClickable(pressedScale = 0.95f, haptic = true, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
                .clip(RoundedCornerShape(16.dp))
                .border(0.9.dp, ScoldColors.GlassEdgeBrush, RoundedCornerShape(16.dp))
                .adaptiveGlassSheen(cornerRadius = 16.dp, topAlpha = 0.14f)
        ) {
            ActorPortraitImage(
                url = member.imageUrl,
                name = member.name,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(listOf(Color.Transparent, Color(0x8805060A)))
                    )
            )
        }
        Text(
            text = member.name,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = ScoldColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        member.character?.takeIf { it.isNotBlank() }?.let { ch ->
            Text(
                text = ch,
                fontSize = 10.sp,
                color = ScoldColors.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun EpisodeCard(
    episode: EpisodeItem,
    fallbackPoster: String?,
    progress: Float,
    onPlay: () -> Unit,
    onDownload: () -> Unit
) {
    LiquidGlassPanel(
        shape = RoundedCornerShape(18.dp),
        cornerRadiusForSheen = 18.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .liquidClickable(pressedScale = 0.985f, haptic = true, onClick = onPlay)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(128.dp)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(12.dp))
                    .border(0.6.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
            ) {
                ScoldImage(
                    url = episode.posterUrl ?: fallbackPoster,
                    contentDescription = episode.name,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x40000000)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xDDFFFFFF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.PlayArrow,
                            contentDescription = "Play",
                            tint = Color(0xFF07080B),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xCC07080B),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(5.dp)
                ) {
                    Text(
                        "E${episode.episode}",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
                if (progress > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .align(Alignment.BottomCenter)
                            .background(Color.White.copy(alpha = 0.25f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress.coerceIn(0.04f, 1f))
                                .height(3.dp)
                                .background(ScoldColors.AccentBrush)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = episode.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    episode.rating?.let { r ->
                        Text("★ $r", fontSize = 10.5.sp, color = ScoldColors.Gold, fontWeight = FontWeight.Bold)
                    }
                    episode.dubStatus?.let { d ->
                        Text(d, fontSize = 10.5.sp, color = ScoldColors.CrimsonBright, fontWeight = FontWeight.SemiBold)
                    }
                }
                if (!episode.description.isNullOrBlank()) {
                    Text(
                        text = episode.description,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(onClick = onDownload, modifier = Modifier.size(34.dp)) {
                Icon(
                    Icons.Rounded.Download,
                    contentDescription = "Download episode",
                    tint = ScoldColors.TextSecondary,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun StreamSourceCard(
    stream: StreamSource,
    downloadMode: Boolean,
    onPrimaryClick: () -> Unit,
    onDownloadClick: () -> Unit
) {
    val isUltra = stream.quality >= 1080
    val accent = when {
        stream.quality >= 2160 -> ScoldColors.Gold
        isUltra -> ScoldColors.Crimson
        else -> ScoldColors.TextSecondary
    }
    LiquidGlassPanel(
        shape = RoundedCornerShape(18.dp),
        cornerRadiusForSheen = 18.dp,
        accentTinted = isUltra,
        accentColor = accent,
        modifier = Modifier
            .fillMaxWidth()
            .liquidClickable(pressedScale = 0.985f, haptic = true, onClick = onPrimaryClick)
    ) {
        Row(
            modifier = Modifier.padding(13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = when {
                    stream.quality >= 2160 -> Color(0x33FCD34D)
                    isUltra -> ScoldColors.CrimsonSoft
                    else -> ScoldColors.SurfaceBright
                },
                modifier = Modifier.width(56.dp)
            ) {
                Text(
                    text = stream.qualityLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (stream.quality >= 2160) ScoldColors.Gold else if (isUltra) ScoldColors.CrimsonBright else Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stream.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append(stream.source)
                        append(" • ")
                        when {
                            stream.isM3u8 -> append("HLS Stream")
                            stream.isDash -> append("DASH Stream")
                            else -> append("Direct Video")
                        }
                        stream.sizeLabel?.takeIf { it.isNotBlank() }?.let { append(" • $it") }
                    },
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (!downloadMode) {
                GlassCircleButton(
                    icon = Icons.Rounded.Download,
                    contentDescription = "Download",
                    onClick = onDownloadClick,
                    size = 36.dp,
                    iconSize = 17.dp,
                    containerColor = ScoldColors.SurfaceBright
                )
            } else {
                Icon(
                    Icons.Rounded.Download,
                    contentDescription = "Download",
                    tint = ScoldColors.CrimsonBright,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
