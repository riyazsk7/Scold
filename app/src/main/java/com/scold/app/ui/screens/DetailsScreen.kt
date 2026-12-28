package com.scold.app.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.EpisodeItem
import com.scold.app.data.model.MediaDetails
import com.scold.app.data.model.MediaItem
import com.scold.app.data.model.StreamSource
import com.scold.app.ui.components.MediaPosterCard
import com.scold.app.ui.components.ScoldImage
import com.scold.app.ui.components.SmallPill
import com.scold.app.ui.state.ScoldUiState
import com.scold.app.ui.theme.ScoldColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailsOverlay(
    state: ScoldUiState,
    onDismiss: () -> Unit,
    onToggleMyList: (MediaItem) -> Unit,
    onPlayClicked: (MediaDetails, String, EpisodeItem?, Boolean) -> Unit,
    onStreamSelected: (MediaDetails, StreamSource, EpisodeItem?) -> Unit,
    onStreamDownload: (MediaDetails, StreamSource, EpisodeItem?) -> Unit,
    onDismissStreamPicker: () -> Unit,
    onRecommendationClick: (MediaItem) -> Unit
) {
    BackHandler { onDismiss() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScoldColors.Background)
    ) {
        when {
            state.isLoadingDetails -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = ScoldColors.Crimson)
                        Text("Loading details…", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            state.detailsError != null -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Unable to load title", style = MaterialTheme.typography.titleLarge)
                        Text(state.detailsError, style = MaterialTheme.typography.bodyMedium)
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = ScoldColors.Crimson)
                        ) { Text("Go Back") }
                    }
                }
            }

            state.selectedDetails != null -> {
                val details = state.selectedDetails
                val mediaItem = MediaItem(
                    title = details.title,
                    url = details.url,
                    providerName = details.providerName,
                    posterUrl = details.posterUrl,
                    backgroundUrl = details.backgroundUrl,
                    posterHeaders = details.posterHeaders,
                    type = details.type,
                    year = details.year,
                    rating = details.rating
                )
                val inMyList = state.myList.any { it.id == mediaItem.id }
                val seasons = remember(details.episodes) {
                    details.episodes.map { it.season }.distinct().sorted()
                }
                var selectedSeason by remember(seasons) { mutableIntStateOf(seasons.firstOrNull() ?: 1) }
                var seasonMenuOpen by remember { mutableStateOf(false) }
                val visibleEpisodes = remember(details.episodes, selectedSeason) {
                    details.episodes.filter { it.season == selectedSeason }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 60.dp)
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(320.dp)
                        ) {
                            ScoldImage(
                                url = details.backgroundUrl ?: details.posterUrl,
                                headers = details.posterHeaders,
                                contentDescription = details.title,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color(0x990A0A0D),
                                                Color(0x220A0A0D),
                                                ScoldColors.Background
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    SmallPill(details.providerName, highlight = true)
                                    SmallPill(details.type)
                                    details.year?.let { SmallPill(it.toString()) }
                                    details.rating?.let { SmallPill("★ $it") }
                                    details.durationMinutes?.let { SmallPill("${it}m") }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    details.title,
                                    style = MaterialTheme.typography.displaySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Primary Play / My List / Download controls
                    item {
                        val primaryData = details.movieDataUrl ?: details.episodes.firstOrNull()?.data
                        val primaryEp = if (details.movieDataUrl == null) details.episodes.firstOrNull() else null
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (!primaryData.isNullOrBlank()) {
                                        onPlayClicked(details, primaryData, primaryEp, false)
                                    }
                                },
                                enabled = !primaryData.isNullOrBlank(),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color.Black
                                ),
                                modifier = Modifier
                                    .weight(1.35f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    if (primaryEp != null) "Play S${primaryEp.season}E${primaryEp.episode}" else "Play",
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedButton(
                                onClick = { onToggleMyList(mediaItem) },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, ScoldColors.Border),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(if (inMyList) Icons.Rounded.Check else Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (inMyList) "Saved" else "List", fontWeight = FontWeight.SemiBold)
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ScoldColors.CrimsonSoft,
                                border = BorderStroke(1.dp, ScoldColors.Crimson.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(enabled = !primaryData.isNullOrBlank()) {
                                        if (!primaryData.isNullOrBlank()) {
                                            onPlayClicked(details, primaryData, primaryEp, true)
                                        }
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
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

                    if (!details.plot.isNullOrBlank()) {
                        item {
                            Text(
                                text = details.plot,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ScoldColors.TextPrimary.copy(alpha = 0.88f),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                    }

                    if (details.tags.isNotEmpty()) {
                        item {
                            FlowRow(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                details.tags.take(8).forEach { tag -> SmallPill(tag) }
                            }
                        }
                    }

                    if (details.cast.isNotEmpty()) {
                        item {
                            Text(
                                text = "Cast: ${details.cast.take(8).joinToString(", ")}",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (details.episodes.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Episodes (${visibleEpisodes.size})", style = MaterialTheme.typography.titleLarge)
                                if (seasons.size > 1) {
                                    Box {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = ScoldColors.SurfaceElevated,
                                            border = BorderStroke(0.8.dp, ScoldColors.Border),
                                            modifier = Modifier.clickable { seasonMenuOpen = true }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("Season $selectedSeason", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                                            }
                                        }
                                        DropdownMenu(
                                            expanded = seasonMenuOpen,
                                            onDismissRequest = { seasonMenuOpen = false },
                                            containerColor = ScoldColors.SurfaceElevated
                                        ) {
                                            seasons.forEach { season ->
                                                DropdownMenuItem(
                                                    text = { Text("Season $season", color = Color.White) },
                                                    onClick = {
                                                        selectedSeason = season
                                                        seasonMenuOpen = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        items(visibleEpisodes, key = { "${it.season}_${it.episode}_${it.data}" }) { ep ->
                            EpisodeRow(
                                episode = ep,
                                fallbackPoster = details.backgroundUrl ?: details.posterUrl,
                                onPlay = { onPlayClicked(details, ep.data, ep, false) },
                                onDownload = { onPlayClicked(details, ep.data, ep, true) }
                            )
                        }
                    }

                    if (details.recommendations.isNotEmpty()) {
                        item {
                            Text(
                                "More Like This",
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 10.dp)
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(details.recommendations, key = { it.id }) { rec ->
                                    MediaPosterCard(
                                        item = rec,
                                        width = 120.dp,
                                        onClick = { onRecommendationClick(rec) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Stream selector bottom sheet (supports both Play & Download!)
                if (state.streamPickerVisible) {
                    ModalBottomSheet(
                        onDismissRequest = onDismissStreamPicker,
                        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                        containerColor = ScoldColors.SurfaceElevated
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                if (state.streamPickerDownloadMode) "Select Stream to Download" else "Select Stream",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(state.pendingStreamTitle, style = MaterialTheme.typography.bodySmall)

                            when {
                                state.isLoadingStreams -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 28.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            CircularProgressIndicator(color = ScoldColors.Crimson)
                                            Text("Extracting playable links…", style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }

                                state.streamError != null && state.foundStreams.isEmpty() -> {
                                    Text(
                                        state.streamError,
                                        color = ScoldColors.Warning,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(vertical = 18.dp)
                                    )
                                }

                                else -> {
                                    state.foundStreams.forEach { stream ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = ScoldColors.Surface,
                                            border = BorderStroke(0.8.dp, ScoldColors.Border),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    if (state.streamPickerDownloadMode) {
                                                        onStreamDownload(details, stream, state.pendingEpisodeItem)
                                                    } else {
                                                        onStreamSelected(details, stream, state.pendingEpisodeItem)
                                                    }
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(stream.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text(
                                                        buildString {
                                                            append(stream.source)
                                                            if (stream.isM3u8) append(" • HLS")
                                                            else if (stream.isDash) append(" • DASH")
                                                            else append(" • Direct")
                                                        },
                                                        style = MaterialTheme.typography.bodySmall
                                                    )
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = ScoldColors.CrimsonSoft
                                                ) {
                                                    Text(
                                                        stream.qualityLabel,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                                IconButton(
                                                    onClick = { onStreamDownload(details, stream, state.pendingEpisodeItem) },
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(CircleShape)
                                                        .background(ScoldColors.SurfaceBright)
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.Download,
                                                        contentDescription = "Download stream",
                                                        tint = ScoldColors.CrimsonBright,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    if (state.foundSubtitles.isNotEmpty()) {
                                        Text(
                                            "${state.foundSubtitles.size} subtitle track${if (state.foundSubtitles.size == 1) "" else "s"} available",
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                        }
                    }
                }
            }
        }

        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .statusBarsPadding()
                .padding(12.dp)
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0xAA0A0A0D))
                .border(0.7.dp, Color.White.copy(alpha = 0.2f), CircleShape)
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
        }
    }
}

@Composable
private fun EpisodeRow(
    episode: EpisodeItem,
    fallbackPoster: String?,
    onPlay: () -> Unit,
    onDownload: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPlay)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .width(120.dp)
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(8.dp))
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
                Icon(
                    Icons.Rounded.PlayArrow,
                    contentDescription = "Play",
                    tint = Color.White,
                    modifier = Modifier
                        .size(28.dp)
                        .background(Color(0xAA0A0A0D), CircleShape)
                        .padding(4.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${episode.episode}. ${episode.name}",
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!episode.description.isNullOrBlank()) {
                Text(
                    text = episode.description,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            } else if (!episode.dubStatus.isNullOrBlank()) {
                Text(
                    text = episode.dubStatus,
                    style = MaterialTheme.typography.bodySmall,
                    color = ScoldColors.CrimsonBright
                )
            }
        }
        IconButton(onClick = onDownload) {
            Icon(
                Icons.Rounded.Download,
                contentDescription = "Download episode",
                tint = ScoldColors.TextSecondary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
