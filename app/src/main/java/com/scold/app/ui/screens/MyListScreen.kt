package com.scold.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.DownloadItem
import com.scold.app.data.model.DownloadStatus
import com.scold.app.data.model.MediaItem
import com.scold.app.ui.components.ContinueWatchingCard
import com.scold.app.ui.components.MediaPosterCard
import com.scold.app.ui.components.ScoldImage
import com.scold.app.ui.state.ScoldUiState
import com.scold.app.ui.theme.ScoldColors

@Composable
fun MyListScreen(
    state: ScoldUiState,
    onItemClick: (MediaItem) -> Unit,
    onResume: (com.scold.app.data.model.ContinueWatchingItem) -> Unit,
    onRemoveHistory: (String) -> Unit,
    onPauseDownload: (String) -> Unit,
    onResumeDownload: (String) -> Unit,
    onDeleteDownload: (String) -> Unit,
    onPlayOffline: (DownloadItem) -> Unit,
    onClearAllDownloads: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showClearDownloadsDialog by remember { mutableStateOf(false) }

    if (showClearDownloadsDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showClearDownloadsDialog = false },
            containerColor = ScoldColors.SurfaceElevated,
            shape = RoundedCornerShape(22.dp),
            title = { Text("Clear all downloads?", color = ScoldColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This will permanently delete all ${state.downloads.size} downloaded item${if (state.downloads.size == 1) "" else "s"} (${formatBytes(state.downloadStorageBytes)}) from your device.",
                    color = ScoldColors.TextSecondary,
                    fontSize = 13.5.sp
                )
            },
            confirmButton = {
                androidx.compose.material3.Button(
                    onClick = {
                        showClearDownloadsDialog = false
                        onClearAllDownloads()
                    },
                    shape = CircleShape,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = ScoldColors.Danger,
                        contentColor = Color.White
                    )
                ) { Text("Clear All", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showClearDownloadsDialog = false }) {
                    Text("Cancel", color = ScoldColors.TextSecondary)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScoldColors.Background)
            .statusBarsPadding()
    ) {
        Text(
            "Library",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        )

        Surface(
            shape = CircleShape,
            color = ScoldColors.Surface,
            border = BorderStroke(0.7.dp, ScoldColors.Border),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    "Saved (${state.myList.size})",
                    "History (${state.continueWatching.size})",
                    "Downloads (${state.downloads.size})"
                ).forEachIndexed { idx, label ->
                    val selected = idx == selectedTab
                    Surface(
                        shape = CircleShape,
                        color = if (selected) ScoldColors.TextPrimary else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .clickable { selectedTab = idx }
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) ScoldColors.Background else ScoldColors.TextSecondary,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(vertical = 9.dp, horizontal = 4.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        when (selectedTab) {
            0 -> {
                if (state.myList.isEmpty()) {
                    EmptyLibraryMessage("Movies & shows you save will appear here.")
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(state.settings.posterGridColumns.coerceIn(2, 4)),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 122.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(state.myList, key = { it.id }, contentType = { "saved_poster" }) { item ->
                            MediaPosterCard(
                                item = item,
                                onClick = { onItemClick(item) },
                                showProviderBadge = state.settings.showProviderBadges,
                                showRatingBadge = state.settings.showRatingBadges,
                                imageSizePx = 380
                            )
                        }
                    }
                }
            }

            1 -> {
                if (state.continueWatching.isEmpty()) {
                    EmptyLibraryMessage("Start watching anything to track progress here.")
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 122.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.continueWatching, key = { it.id }, contentType = { "cw_grid" }) { cw ->
                            ContinueWatchingCard(
                                item = cw,
                                onResumeClick = { onResume(cw) },
                                onRemoveClick = { onRemoveHistory(cw.id) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            else -> {
                if (state.downloads.isEmpty()) {
                    EmptyLibraryMessage("Tap the Download icon on any movie, episode, or stream to watch offline.")
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 122.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item(key = "dl_header", contentType = "dl_header") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Storage used: ${formatBytes(state.downloadStorageBytes)}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                TextButton(onClick = { showClearDownloadsDialog = true }) {
                                    Text("Clear All", color = ScoldColors.Danger, fontSize = 12.sp)
                                }
                            }
                        }

                        items(state.downloads, key = { it.id }, contentType = { "dl_row" }) { dl ->
                            DownloadRowCard(
                                item = dl,
                                onPause = { onPauseDownload(dl.id) },
                                onResume = { onResumeDownload(dl.id) },
                                onDelete = { onDeleteDownload(dl.id) },
                                onPlay = { onPlayOffline(dl) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyLibraryMessage(text: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(24.dp)
        )
    }
}

@Composable
private fun DownloadRowCard(
    item: DownloadItem,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onDelete: () -> Unit,
    onPlay: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ScoldColors.Surface,
        border = BorderStroke(0.7.dp, ScoldColors.Border),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = item.status == DownloadStatus.COMPLETED, onClick = onPlay)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ScoldImage(
                url = item.posterUrl ?: item.backgroundUrl,
                contentDescription = item.title,
                modifier = Modifier
                    .width(56.dp)
                    .height(82.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    item.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    buildString {
                        if (item.subtitle.isNotBlank()) append("${item.subtitle} • ")
                        append(item.qualityLabel)
                        if (item.isM3u8) append(" • HLS")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.status == DownloadStatus.DOWNLOADING || item.status == DownloadStatus.PAUSED || item.status == DownloadStatus.QUEUED) {
                    LinearProgressIndicator(
                        progress = { item.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape),
                        color = if (item.status == DownloadStatus.PAUSED) ScoldColors.Warning else ScoldColors.Crimson,
                        trackColor = ScoldColors.SurfaceBright
                    )
                }
                Text(
                    text = when (item.status) {
                        DownloadStatus.COMPLETED -> "Downloaded • ${formatBytes(item.bytesDownloaded)}"
                        DownloadStatus.DOWNLOADING -> {
                            val pct = (item.progress * 100).toInt()
                            val speed = if (item.speedBytesPerSec > 0) " • ${formatBytes(item.speedBytesPerSec)}/s" else ""
                            if (item.isM3u8 && item.segmentsTotal > 0) {
                                "$pct% (${item.segmentsDone}/${item.segmentsTotal} segs)$speed"
                            } else {
                                "$pct% • ${formatBytes(item.bytesDownloaded)}$speed"
                            }
                        }
                        DownloadStatus.PAUSED -> "Paused • ${(item.progress * 100).toInt()}%"
                        DownloadStatus.QUEUED -> "Queued…"
                        DownloadStatus.FAILED -> "Failed: ${item.errorMessage ?: "error"}"
                        DownloadStatus.CANCELLED -> "Cancelled"
                    },
                    fontSize = 11.sp,
                    color = when (item.status) {
                        DownloadStatus.COMPLETED -> ScoldColors.Success
                        DownloadStatus.FAILED -> ScoldColors.Danger
                        DownloadStatus.PAUSED -> ScoldColors.Warning
                        else -> ScoldColors.TextSecondary
                    },
                    maxLines = if (item.status == DownloadStatus.FAILED) 2 else 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                when (item.status) {
                    DownloadStatus.COMPLETED -> {
                        IconButton(
                            onClick = onPlay,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(ScoldColors.CrimsonSoft)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Play offline", tint = ScoldColors.CrimsonBright)
                        }
                    }
                    DownloadStatus.DOWNLOADING, DownloadStatus.QUEUED -> {
                        IconButton(onClick = onPause) {
                            Icon(Icons.Rounded.Pause, contentDescription = "Pause", tint = ScoldColors.TextPrimary)
                        }
                    }
                    DownloadStatus.PAUSED, DownloadStatus.FAILED -> {
                        IconButton(onClick = onResume) {
                            Icon(
                                if (item.status == DownloadStatus.FAILED) Icons.Rounded.Refresh else Icons.Rounded.PlayArrow,
                                contentDescription = "Resume",
                                tint = ScoldColors.CrimsonBright
                            )
                        }
                    }
                    else -> {
                        Icon(Icons.Rounded.DownloadDone, contentDescription = null, tint = ScoldColors.TextMuted)
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = ScoldColors.TextMuted, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val units = arrayOf("B", "KB", "MB", "GB")
    var value = bytes.toDouble()
    var idx = 0
    while (value >= 1024.0 && idx < units.lastIndex) {
        value /= 1024.0
        idx++
    }
    return String.format("%.1f %s", value, units[idx])
}
