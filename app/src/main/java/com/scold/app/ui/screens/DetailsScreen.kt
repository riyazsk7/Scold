package com.scold.app.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Download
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.EpisodeItem
import com.scold.app.data.model.MediaDetails
import com.scold.app.data.model.MediaItem
import com.scold.app.data.model.StreamSource
import com.scold.app.ui.components.GlassCircleButton
import com.scold.app.ui.components.MediaPosterCard
import com.scold.app.ui.components.ScoldImage
import com.scold.app.ui.components.SmallPill
import com.scold.app.ui.state.ScoldUiState
import com.scold.app.ui.theme.ScoldColors
import com.scold.app.ui.components.liquidStretchable

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailsOverlay(
    state: ScoldUiState,
    onDismiss: () -> Unit,
    onToggleMyList: (MediaItem) -> Unit,
    onPlayClicked: (MediaDetails, String, EpisodeItem?, Boolean, Boolean) -> Unit,
    onStreamSelected: (MediaDetails, StreamSource, EpisodeItem?) -> Unit,
    onStreamDownload: (MediaDetails, StreamSource, EpisodeItem?) -> Unit,
    onDismissStreamPicker: () -> Unit,
    onRecommendationClick: (MediaItem) -> Unit
) {
    val context = LocalContext.current
    BackHandler { onDismiss() }

    val preview = state.selectedPreviewItem
    val listState = rememberLazyListState()
    val scrolledPastHero by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 300 }
    }
    val topBarBg by animateColorAsState(
        targetValue = if (scrolledPastHero) ScoldColors.Background.copy(alpha = 0.92f) else Color.Transparent,
        label = "details_topbar_bg"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScoldColors.Background)
    ) {
        when {
            state.detailsError != null -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = ScoldColors.Surface,
                        border = BorderStroke(0.8.dp, ScoldColors.GlassBorder)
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
                                modifier = Modifier.size(36.dp).liquidStretchable()
                            )
                            Text("Unable to load title", style = MaterialTheme.typography.titleLarge)
                            Text(
                                state.detailsError,
                                style = MaterialTheme.typography.bodyMedium,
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

            state.selectedDetails != null || (state.isLoadingDetails && preview != null) -> {
                val isStillLoading = state.selectedDetails == null
                val details = state.selectedDetails ?: MediaDetails(
                    title = preview?.title.orEmpty().ifBlank { "Loading…" },
                    url = preview?.url.orEmpty(),
                    providerName = preview?.providerName.orEmpty(),
                    type = preview?.type ?: "Movie",
                    posterUrl = preview?.posterUrl,
                    backgroundUrl = preview?.backgroundUrl ?: preview?.posterUrl,
                    posterHeaders = preview?.posterHeaders.orEmpty(),
                    year = preview?.year,
                    rating = preview?.rating,
                    plot = preview?.plot
                )
                val mediaId = "${details.providerName}::${details.url}"
                val mediaItem = MediaItem(
                    title = details.title,
                    url = details.url,
                    providerName = details.providerName,
                    posterUrl = details.posterUrl,
                    backgroundUrl = details.backgroundUrl,
                    posterHeaders = details.posterHeaders,
                    type = details.type,
                    year = details.year,
                    rating = details.rating,
                    plot = details.plot
                )
                val inMyList = state.myList.any { it.id == mediaId }
                val cwItem = state.continueWatching.firstOrNull { it.id == mediaId }
                val hasEpisodes = details.episodes.isNotEmpty()
                val seasons = remember(details.episodes) {
                    details.episodes.map { it.season }.distinct().sorted()
                }
                var selectedSeason by remember(seasons) {
                    mutableIntStateOf(cwItem?.season?.takeIf { it in seasons } ?: seasons.firstOrNull() ?: 1)
                }
                var reverseEpisodes by remember { mutableStateOf(false) }
                var plotExpanded by remember(details.url) { mutableStateOf(false) }

                val tabs = remember(hasEpisodes, details.recommendations.isNotEmpty()) {
                    buildList {
                        add("Overview")
                        if (hasEpisodes) add("Episodes")
                        if (details.recommendations.isNotEmpty()) add("Related")
                    }
                }
                var activeTabIndex by remember(details.url) {
                    mutableIntStateOf(if (hasEpisodes) 1 else 0)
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

                // iOS 26 real-time blurred ambient backdrop (gracefully falls back on API 24–30)
                Box(modifier = Modifier.fillMaxSize()) {
                    ScoldImage(
                        url = details.backgroundUrl ?: details.posterUrl,
                        headers = details.posterHeaders,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(500.dp)
                            .alpha(0.42f)
                            .let {
                                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                                    it.blur(32.dp)
                                } else it
                            }
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                if (ScoldColors.gradientsEnabled) {
                                    Brush.verticalGradient(
                                        listOf(
                                            ScoldColors.Background.copy(alpha = 0.36f),
                                            ScoldColors.Background.copy(alpha = 0.86f),
                                            ScoldColors.Background
                                        )
                                    )
                                } else {
                                    Brush.verticalGradient(
                                        listOf(
                                            ScoldColors.Background.copy(alpha = 0.82f),
                                            ScoldColors.Background.copy(alpha = 0.82f)
                                        )
                                    )
                                }
                            )
                    )
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 64.dp)
                ) {
                    // 1. Unique Editorial Split-Poster Cinematic Hero
                    item(key = "details_hero") {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            ScoldImage(
                                url = details.backgroundUrl ?: details.posterUrl,
                                headers = details.posterHeaders,
                                contentDescription = details.title,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(310.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(310.dp)
                                    .background(
                                        if (ScoldColors.gradientsEnabled) {
                                            Brush.verticalGradient(
                                                listOf(
                                                    ScoldColors.Background.copy(alpha = 0.65f),
                                                    ScoldColors.Background.copy(alpha = 0.22f),
                                                    ScoldColors.Background.copy(alpha = 0.90f),
                                                    ScoldColors.Background
                                                )
                                            )
                                        } else {
                                            Brush.verticalGradient(
                                                listOf(
                                                    ScoldColors.Background.copy(alpha = 0.58f),
                                                    ScoldColors.Background.copy(alpha = 0.58f)
                                                )
                                            )
                                        }
                                    )
                            )

                            // Signature Asymmetrical Poster + Editorial Stack
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 128.dp, start = 16.dp, end = 16.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    shadowElevation = 20.dp,
                                    border = BorderStroke(1.dp, ScoldColors.GlassEdgeBrush),
                                    color = ScoldColors.SurfaceElevated,
                                    modifier = Modifier
                                        .width(126.dp)
                                        .aspectRatio(2f / 3f)
                                ) {
                                    ScoldImage(
                                        url = details.posterUrl ?: details.backgroundUrl,
                                        headers = details.posterHeaders,
                                        contentDescription = details.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(bottom = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        SmallPill(details.providerName, highlight = true)
                                        SmallPill(details.type)
                                    }

                                    if (!details.logoUrl.isNullOrBlank()) {
                                        ScoldImage(
                                            url = details.logoUrl,
                                            headers = details.posterHeaders,
                                            contentDescription = details.title,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxWidth(0.9f)
                                                .height(54.dp)
                                        )
                                    } else {
                                        Text(
                                            text = details.title,
                                            style = MaterialTheme.typography.headlineMedium.copy(
                                                fontSize = 24.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                lineHeight = 28.sp
                                            ),
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        details.rating?.let { r ->
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Icon(
                                                    Icons.Rounded.Star,
                                                    contentDescription = null,
                                                    tint = ScoldColors.Gold,
                                                    modifier = Modifier.size(14.dp).liquidStretchable()
                                                )
                                                Text(
                                                    r,
                                                    color = ScoldColors.Gold,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp
                                                )
                                            }
                                        }
                                        details.year?.let {
                                            Text(
                                                it.toString(),
                                                color = ScoldColors.TextSecondary,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                        details.durationMinutes?.let { mins ->
                                            val label = if (mins >= 60) "${mins / 60}h ${mins % 60}m" else "${mins}m"
                                            Text(
                                                label,
                                                color = ScoldColors.TextSecondary,
                                                fontSize = 12.5.sp
                                            )
                                        }
                                        details.contentRating?.let { cr ->
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = Color.White.copy(alpha = 0.08f),
                                                border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.2f))
                                            ) {
                                                Text(
                                                    cr,
                                                    color = ScoldColors.TextPrimary,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Quick-Stats Glass Strip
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
                            if (details.isComingSoon) {
                                add(Triple(Icons.Rounded.Schedule, "Soon", "Status"))
                            }
                        }
                        if (statItems.size >= 2) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = ScoldColors.Surface,
                                border = BorderStroke(0.7.dp, ScoldColors.GlassBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    statItems.forEach { (icon, value, label) ->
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
                                                    modifier = Modifier.size(14.dp).liquidStretchable()
                                                )
                                                Text(
                                                    value,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                            Text(
                                                label,
                                                fontSize = 10.sp,
                                                color = ScoldColors.TextMuted
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Primary Action Dock: White pill Watch/Resume + Glass actions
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
                                Button(
                                    onClick = {
                                        if (!primaryData.isNullOrBlank()) {
                                            onPlayClicked(details, primaryData, primaryEp, false, false)
                                        }
                                    },
                                    enabled = !isStillLoading && !primaryData.isNullOrBlank(),
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = Color(0xFF07080B),
                                        disabledContainerColor = Color.White.copy(alpha = 0.25f),
                                        disabledContentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                ) {
                                    if (isStillLoading) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text("Loading…", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    } else {
                                        Icon(
                                            Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(22.dp).liquidStretchable()
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = when {
                                                cwItem != null && primaryEp != null -> "Resume S${primaryEp.season} E${primaryEp.episode}"
                                                cwItem != null -> "Resume"
                                                primaryEp != null -> "Play S${primaryEp.season} E${primaryEp.episode}"
                                                else -> "Watch Now"
                                            },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }
                                }

                                GlassCircleButton(
                                    icon = androidx.compose.material.icons.Icons.Rounded.Tune,
                                    contentDescription = "Choose Source",
                                    onClick = {
                                        if (!primaryData.isNullOrBlank()) {
                                            onPlayClicked(details, primaryData, primaryEp, false, true)
                                        }
                                    },
                                    size = 50.dp,
                                    iconSize = 20.dp,
                                    tint = if (!primaryData.isNullOrBlank()) Color.White else ScoldColors.TextMuted,
                                    containerColor = ScoldColors.SurfaceElevated
                                )

                                GlassCircleButton(
                                    icon = if (inMyList) Icons.Rounded.Check else Icons.Rounded.Add,
                                    contentDescription = if (inMyList) "Saved" else "Add to List",
                                    onClick = { onToggleMyList(mediaItem) },
                                    size = 50.dp,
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
                                        }
                                    },
                                    size = 50.dp,
                                    iconSize = 21.dp,
                                    tint = if (!primaryData.isNullOrBlank()) Color.White else ScoldColors.TextMuted,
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

                    // 4. Segmented Glass Tab Switcher
                    item(key = "segmented_tabs") {
                        Surface(
                            shape = CircleShape,
                            color = ScoldColors.Surface,
                            border = BorderStroke(0.7.dp, ScoldColors.GlassBorder),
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
                                    Surface(
                                        shape = CircleShape,
                                        color = if (selected) Color.White else Color.Transparent,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(CircleShape)
                                            .clickable { activeTabIndex = idx }
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 12.5.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) Color(0xFF07080B) else ScoldColors.TextSecondary,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 9.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    when (tabs.getOrNull(activeTabIndex)) {
                        "Overview" -> {
                            if (!details.plot.isNullOrBlank()) {
                                item(key = "plot") {
                                    Column(
                                        modifier = Modifier
                                            .padding(horizontal = 16.dp, vertical = 4.dp)
                                            .clickable { plotExpanded = !plotExpanded }
                                    ) {
                                        Text(
                                            text = "Synopsis",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = details.plot,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                lineHeight = 22.sp,
                                                color = ScoldColors.TextSecondary
                                            ),
                                            maxLines = if (plotExpanded) Int.MAX_VALUE else 4,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (details.plot.length > 180) {
                                            Text(
                                                text = if (plotExpanded) "Show less" else "Read more",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = ScoldColors.CrimsonBright,
                                                modifier = Modifier.padding(top = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            if (details.tags.isNotEmpty()) {
                                item(key = "tags") {
                                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                                        Text("Genres", style = MaterialTheme.typography.titleMedium)
                                        Spacer(Modifier.height(8.dp))
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            details.tags.take(12).forEach { tag ->
                                                Surface(
                                                    shape = CircleShape,
                                                    color = ScoldColors.SurfaceElevated,
                                                    border = BorderStroke(0.7.dp, ScoldColors.GlassBorder)
                                                ) {
                                                    Text(
                                                        tag,
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = ScoldColors.TextPrimary,
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (details.cast.isNotEmpty()) {
                                item(key = "cast") {
                                    Column(modifier = Modifier.padding(top = 6.dp, bottom = 12.dp)) {
                                        Text(
                                            "Cast",
                                            style = MaterialTheme.typography.titleMedium,
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        )
                                        Spacer(Modifier.height(10.dp))
                                        LazyRow(
                                            contentPadding = PaddingValues(horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            items(details.cast.take(15)) { actor ->
                                                CastPillCard(actor)
                                            }
                                        }
                                    }
                                }
                            }

                            item(key = "source_info") {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = ScoldColors.Surface,
                                    border = BorderStroke(0.7.dp, ScoldColors.GlassBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.Layers,
                                                contentDescription = null,
                                                tint = ScoldColors.CrimsonBright,
                                                modifier = Modifier.size(16.dp).liquidStretchable()
                                            )
                                            Text("Source Information", style = MaterialTheme.typography.titleMedium)
                                        }
                                        Text(
                                            "Extension: ${details.providerName}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Text(
                                            "Format: ${details.type}${if (hasEpisodes) " • ${seasons.size} season(s), ${details.episodes.size} episode(s)" else ""}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Text(
                                            "Tip: Tap Watch Now to choose the best quality server (4K / 1080p / HLS).",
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
                                                Surface(
                                                    shape = CircleShape,
                                                    color = if (selected) ScoldColors.CrimsonSoft else ScoldColors.SurfaceElevated,
                                                    border = BorderStroke(
                                                        0.8.dp,
                                                        if (selected) ScoldColors.Crimson else ScoldColors.GlassBorder
                                                    ),
                                                    modifier = Modifier
                                                        .clip(CircleShape)
                                                        .clickable { selectedSeason = season }
                                                ) {
                                                    Text(
                                                        "Season $season",
                                                        fontSize = 12.sp,
                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (selected) ScoldColors.CrimsonBright else ScoldColors.TextSecondary,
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
                                            "${visibleEpisodes.size} Episodes",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ScoldColors.TextSecondary
                                        )
                                        Surface(
                                            shape = CircleShape,
                                            color = ScoldColors.SurfaceElevated,
                                            border = BorderStroke(0.6.dp, ScoldColors.GlassBorder),
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .clickable { reverseEpisodes = !reverseEpisodes }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    Icons.Rounded.SwapVert,
                                                    contentDescription = "Sort",
                                                    tint = ScoldColors.TextSecondary,
                                                    modifier = Modifier.size(14.dp).liquidStretchable()
                                                )
                                                Text(
                                                    if (reverseEpisodes) "Newest" else "Oldest",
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

                // Unique Nuvio-Style Stream Selector Sheet with quality filters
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
                                    Surface(
                                        shape = CircleShape,
                                        color = ScoldColors.SurfaceBright,
                                        border = BorderStroke(0.6.dp, ScoldColors.GlassBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.Subtitles,
                                                contentDescription = null,
                                                tint = ScoldColors.CrimsonBright,
                                                modifier = Modifier.size(13.dp).liquidStretchable()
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
                                        Surface(
                                            shape = CircleShape,
                                            color = if (selected) Color.White else ScoldColors.Surface,
                                            border = BorderStroke(
                                                0.7.dp,
                                                if (selected) Color.White else ScoldColors.GlassBorder
                                            ),
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .clickable { streamFilter = opt }
                                        ) {
                                            Text(
                                                opt,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) Color(0xFF07080B) else ScoldColors.TextSecondary,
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
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = Color(0x1AFBBF24),
                                        border = BorderStroke(0.8.dp, ScoldColors.Warning.copy(alpha = 0.4f)),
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
                                        modifier = Modifier.height((filteredStreams.size * 72).coerceIn(80, 380).dp)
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

        // Scroll-aware floating glass top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(topBarBg)
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            GlassCircleButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                onClick = onDismiss,
                size = 38.dp,
                iconSize = 20.dp
            )

            AnimatedVisibility(
                visible = scrolledPastHero && state.selectedDetails != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    text = state.selectedDetails?.title.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }

            if (state.selectedDetails != null) {
                val details = state.selectedDetails
                GlassCircleButton(
                    icon = Icons.Rounded.Share,
                    contentDescription = "Share",
                    onClick = {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "${details.title}${details.year?.let { " ($it)" }.orEmpty()} — ${details.url}"
                            )
                        }
                        runCatching { context.startActivity(Intent.createChooser(send, "Share title")) }
                    },
                    size = 38.dp,
                    iconSize = 18.dp
                )
            } else {
                Spacer(Modifier.size(38.dp))
            }
        }
    }
}

@Composable
private fun CastPillCard(name: String) {
    val initials = remember(name) {
        name.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "?" }
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ScoldColors.Surface,
        border = BorderStroke(0.7.dp, ScoldColors.GlassBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(ScoldColors.SurfaceBright),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    initials,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ScoldColors.CrimsonBright
                )
            }
            Text(
                name,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = ScoldColors.TextPrimary,
                maxLines = 1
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
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ScoldColors.Surface,
        border = BorderStroke(0.7.dp, ScoldColors.GlassBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onPlay)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(126.dp)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(11.dp))
            ) {
                ScoldImage(
                    url = episode.posterUrl ?: fallbackPoster,
                    contentDescription = episode.name,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x44000000)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(0xCCFFFFFF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.PlayArrow,
                            contentDescription = "Play",
                            tint = Color(0xFF07080B),
                            modifier = Modifier.size(18.dp).liquidStretchable()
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
                    modifier = Modifier.size(19.dp).liquidStretchable()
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
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ScoldColors.Surface,
        border = BorderStroke(
            0.8.dp,
            if (stream.quality >= 2160) ScoldColors.Gold.copy(alpha = 0.5f)
            else if (isUltra) ScoldColors.Crimson.copy(alpha = 0.45f)
            else ScoldColors.GlassBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onPrimaryClick)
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
                    stream.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    buildString {
                        append(stream.source)
                        append(" • ")
                        when {
                            stream.isM3u8 -> append("HLS Stream")
                            stream.isDash -> append("DASH Stream")
                            else -> append("Direct Video")
                        }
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
                    modifier = Modifier.size(22.dp).liquidStretchable()
                )
            }
        }
    }
}
