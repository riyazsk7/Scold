package com.scold.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Downloading
import androidx.compose.material.icons.rounded.Hd
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.ContinueWatchingItem
import com.scold.app.data.model.DownloadItem
import com.scold.app.data.model.DownloadStatus
import com.scold.app.data.model.MediaItem
import com.scold.app.ui.components.ContinueWatchingCard
import com.scold.app.ui.components.GlassCircleButton
import com.scold.app.ui.components.LiquidGlassPanel
import com.scold.app.ui.components.LiquidGlassPill
import com.scold.app.ui.components.LiquidModalBackdrop
import com.scold.app.ui.components.MediaPosterCard
import com.scold.app.ui.components.ScoldImage
import com.scold.app.ui.components.liquidClickable
import com.scold.app.ui.state.ScoldUiState
import com.scold.app.ui.theme.ScoldColors

@Composable
fun MyListScreen(
    state: ScoldUiState,
    onItemClick: (MediaItem) -> Unit,
    onResume: (ContinueWatchingItem) -> Unit,
    onRemoveHistory: (String) -> Unit,
    onPauseDownload: (String) -> Unit,
    onResumeDownload: (String) -> Unit,
    onDeleteDownload: (String) -> Unit,
    onPlayOffline: (DownloadItem) -> Unit,
    onClearAllDownloads: () -> Unit,
    embeddedInProfile: Boolean = false,
    initialTab: Int = 0,
    tabRequestToken: Int = 0,
    onRemoveSavedItems: (Set<String>) -> Unit = {},
    onUpdateSortOrder: (String) -> Unit = {},
    onRefresh: () -> Unit = {},
    onTabChanged: (Int) -> Unit = {}
) {
    val s = state.settings
    var selectedTab by remember { mutableIntStateOf((if (tabRequestToken > 0) initialTab else s.libraryDefaultTab).coerceIn(0, 2)) }
    var showClearDownloadsDialog by remember { mutableStateOf(false) }
    var selectedPlaylistMediaId by remember { mutableStateOf<String?>(null) }
    var selectedSavedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    val isSelectingSaved = selectedTab == 0 && selectedSavedIds.isNotEmpty()
    val savedSort = s.savedSortOrder
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current

    androidx.compose.runtime.LaunchedEffect(tabRequestToken) {
        if (tabRequestToken > 0) {
            selectedTab = initialTab.coerceIn(0, 2)
        }
    }
    androidx.compose.runtime.LaunchedEffect(selectedTab) {
        if (selectedTab != 0) selectedSavedIds = emptySet()
        onTabChanged(selectedTab)
    }
    androidx.activity.compose.BackHandler(enabled = isSelectingSaved) {
        selectedSavedIds = emptySet()
    }

    if (showClearDownloadsDialog) {
        AlertDialog(
            onDismissRequest = { showClearDownloadsDialog = false },
            containerColor = if (ScoldColors.isLightMode) Color(0xF5F7F8FA) else Color(0xEB14161A),
            shape = RoundedCornerShape(28.dp),
            title = { Text("Clear all downloads?", color = ScoldColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This will permanently delete all ${state.downloads.size} downloaded item${if (state.downloads.size == 1) "" else "s"} (${formatBytes(state.downloadStorageBytes)}) from your device.",
                    color = ScoldColors.TextSecondary,
                    fontSize = 13.5.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearDownloadsDialog = false
                        onClearAllDownloads()
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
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
            .then(if (embeddedInProfile) Modifier else Modifier.statusBarsPadding())
    ) {
        if (!embeddedInProfile && s.libraryShowHeaderTitle) {
            Text(
                "Library",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
            )
        } else if (!embeddedInProfile) {
            Spacer(Modifier.height(10.dp))
        }

        // Clean 3-section segmented pill bar with optional counts and smooth sliding pill
        val tabLabels = remember(s.libraryShowTabCounts, state.myList.size, state.continueWatching.size, state.downloads.size) {
            if (s.libraryShowTabCounts) {
                listOf(
                    "Saved (${state.myList.size})",
                    "History (${state.continueWatching.size})",
                    "Downloads (${state.downloads.size})"
                )
            } else {
                listOf("Saved", "History", "Downloads")
            }
        }
        val animTabPos by androidx.compose.animation.core.animateFloatAsState(
            targetValue = selectedTab.toFloat(),
            animationSpec = com.scold.app.ui.components.LiquidMotion.SpringDockStretch,
            label = "lib_tab_pos"
        )
        LiquidGlassPanel(
            shape = CircleShape,
            cornerRadiusForSheen = 28.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            androidx.compose.foundation.layout.BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .padding(4.dp)
            ) {
                val slotW = maxWidth / tabLabels.size
                Box(
                    modifier = Modifier
                        .offset(x = slotW * animTabPos)
                        .width(slotW)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(ScoldColors.TextPrimary, CircleShape)
                )
                Row(modifier = Modifier.fillMaxSize()) {
                    tabLabels.forEachIndexed { idx, label ->
                        val selected = idx == selectedTab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .liquidClickable(pressedScale = 0.95f, haptic = true) { selectedTab = idx },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = if (s.libraryShowTabCounts) 11.5.sp else 12.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) ScoldColors.Background else ScoldColors.TextSecondary,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Sliding Remove action bar emerging straight from bottom of the 3-section pill (Saved multi-select ONLY!)
        androidx.compose.animation.AnimatedVisibility(
            visible = isSelectingSaved,
            enter = androidx.compose.animation.expandVertically(
                expandFrom = Alignment.Top,
                animationSpec = tween(220)
            ) + androidx.compose.animation.fadeIn(tween(180)),
            exit = androidx.compose.animation.shrinkVertically(
                shrinkTowards = Alignment.Top,
                animationSpec = tween(170)
            ) + androidx.compose.animation.fadeOut(tween(120))
        ) {
            LiquidGlassPanel(
                shape = RoundedCornerShape(18.dp),
                cornerRadiusForSheen = 18.dp,
                elevated = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${selectedSavedIds.size} selected",
                        color = ScoldColors.TextPrimary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (selectedSavedIds.size == state.myList.size) "None" else "All",
                        color = ScoldColors.CrimsonBright,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                selectedSavedIds = if (selectedSavedIds.size == state.myList.size) emptySet()
                                else state.myList.map { it.id }.toSet()
                            }
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                    Text(
                        text = "Cancel",
                        color = ScoldColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { selectedSavedIds = emptySet() }
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(ScoldColors.Danger)
                            .liquidClickable(pressedScale = 0.94f, haptic = true) {
                                onRemoveSavedItems(selectedSavedIds)
                                selectedSavedIds = emptySet()
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Remove",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(if (isSelectingSaved) 6.dp else 14.dp))

        com.scold.app.ui.components.ScoldPullToRefresh(
            isRefreshing = state.isSyncing,
            onRefresh = onRefresh,
            iconStyle = state.settings.reloadIconStyle,
            topOffset = 10.dp,
            modifier = Modifier.weight(1f)
        ) {
        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
            label = "library_tab_fade",
            modifier = Modifier.fillMaxSize()
        ) { tab ->
            when (tab) {
                0 -> {
                    if (state.myList.isEmpty()) {
                        EmptyLibraryMessage(
                            icon = Icons.Rounded.BookmarkBorder,
                            title = "Your Watchlist is empty",
                            subtitle = "Save movies, series, and anime to find them instantly here."
                        )
                    } else {
                        val sortedSaved = remember(state.myList, savedSort) {
                            if (savedSort == "Oldest") state.myList.reversed() else state.myList
                        }
                        Column(modifier = Modifier.fillMaxSize()) {
                            // New / Old saved sorting row
                            if (s.libraryShowSortRow) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .padding(bottom = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (isSelectingSaved) "Tap posters to toggle" else "Hold a poster to select",
                                        fontSize = 11.5.sp,
                                        color = ScoldColors.TextMuted
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("Newest", "Oldest").forEach { order ->
                                            val active = savedSort == order
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(if (active) ScoldColors.Crimson.copy(alpha = 0.24f) else ScoldColors.GlassFill)
                                                    .border(
                                                        0.8.dp,
                                                        if (active) ScoldColors.CrimsonBright.copy(alpha = 0.7f) else ScoldColors.Border,
                                                        CircleShape
                                                    )
                                                    .clickable { onUpdateSortOrder(order) }
                                                    .padding(horizontal = 11.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = if (order == "Newest") "New Saved" else "Old Saved",
                                                    color = if (active) ScoldColors.CrimsonBright else ScoldColors.TextSecondary,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            val libCorner = s.libraryCardCornerRadius.coerceIn(6, 24).dp
                            if (s.libraryLayoutMode == "List") {
                                androidx.compose.foundation.lazy.LazyColumn(
                                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 128.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    items(sortedSaved, key = { it.id }, contentType = { "saved_list" }) { item ->
                                        val isSelected = item.id in selectedSavedIds
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(libCorner))
                                                .background(if (isSelected) ScoldColors.Crimson.copy(alpha = 0.16f) else ScoldColors.GlassFill)
                                                .border(
                                                    width = if (isSelected) 1.5.dp else 0.75.dp,
                                                    color = if (isSelected) ScoldColors.CrimsonBright else ScoldColors.Border,
                                                    shape = RoundedCornerShape(libCorner)
                                                )
                                                .combinedClickable(
                                                    onClick = {
                                                        if (selectedSavedIds.isNotEmpty()) {
                                                            selectedSavedIds = if (isSelected) selectedSavedIds - item.id
                                                            else selectedSavedIds + item.id
                                                        } else {
                                                            onItemClick(item)
                                                        }
                                                    },
                                                    onLongClick = {
                                                        runCatching { haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress) }
                                                        selectedSavedIds = if (isSelected) selectedSavedIds - item.id
                                                        else selectedSavedIds + item.id
                                                    }
                                                )
                                                .padding(8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            ScoldImage(
                                                url = item.posterUrl ?: item.backgroundUrl,
                                                headers = item.posterHeaders,
                                                contentDescription = item.title,
                                                sizePx = 220,
                                                modifier = Modifier
                                                    .width(56.dp)
                                                    .aspectRatio(2f / 3f)
                                                    .clip(RoundedCornerShape((libCorner.value * 0.75f).dp))
                                            )
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Text(
                                                    text = item.title,
                                                    color = ScoldColors.TextPrimary,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                val meta = buildList {
                                                    if (s.libraryShowProviderBadges && item.providerName.isNotBlank()) add(item.providerName)
                                                    if (item.year != null) add(item.year.toString())
                                                    if (s.libraryShowRatingBadges && !item.rating.isNullOrBlank()) add("★ ${item.rating}")
                                                }.joinToString(" · ")
                                                if (meta.isNotBlank()) {
                                                    Text(meta, color = ScoldColors.TextSecondary, fontSize = 11.5.sp, maxLines = 1)
                                                }
                                            }
                                            if (isSelectingSaved && isSelected) {
                                                Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = ScoldColors.CrimsonBright, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(s.libraryGridColumns.coerceIn(2, 4)),
                                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 128.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    items(sortedSaved, key = { it.id }, contentType = { "saved_poster" }) { item ->
                                        val isSelected = item.id in selectedSavedIds
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(libCorner))
                                                .border(
                                                    width = if (isSelected) 2.dp else 0.dp,
                                                    color = if (isSelected) ScoldColors.CrimsonBright else Color.Transparent,
                                                    shape = RoundedCornerShape(libCorner)
                                                )
                                        ) {
                                            MediaPosterCard(
                                                item = item,
                                                onClick = {},
                                                showProviderBadge = s.libraryShowProviderBadges,
                                                showRatingBadge = s.libraryShowRatingBadges,
                                                imageSizePx = 380
                                            )
                                            // Gesture overlay reliably handles both tap & long-press for Saved multi-select
                                            Box(
                                                modifier = Modifier
                                                    .matchParentSize()
                                                    .combinedClickable(
                                                        interactionSource = remember { MutableInteractionSource() },
                                                        indication = null,
                                                        onClick = {
                                                            if (selectedSavedIds.isNotEmpty()) {
                                                                selectedSavedIds = if (isSelected) selectedSavedIds - item.id
                                                                else selectedSavedIds + item.id
                                                            } else {
                                                                onItemClick(item)
                                                            }
                                                        },
                                                        onLongClick = {
                                                            runCatching { haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress) }
                                                            selectedSavedIds = if (isSelected) selectedSavedIds - item.id
                                                            else selectedSavedIds + item.id
                                                        }
                                                    )
                                            )
                                            if (isSelectingSaved) {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(7.dp)
                                                        .size(22.dp)
                                                        .clip(CircleShape)
                                                        .background(if (isSelected) ScoldColors.CrimsonBright else Color(0x990A0C12))
                                                        .border(1.2.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (isSelected) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Check,
                                                            contentDescription = "Selected",
                                                            tint = Color(0xFF0A0C12),
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    if (state.continueWatching.isEmpty()) {
                        EmptyLibraryMessage(
                            icon = Icons.Rounded.History,
                            title = "No watch history yet",
                            subtitle = "Start watching anything to pick up right where you left off."
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 128.dp),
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
                        EmptyLibraryMessage(
                            icon = Icons.Rounded.OfflinePin,
                            title = "No offline downloads",
                            subtitle = "Tap Download on any movie, episode, or stream to watch offline."
                        )
                    } else {
                        val activeDownloads = remember(state.downloads) {
                            state.downloads.filter {
                                it.status == DownloadStatus.DOWNLOADING ||
                                    it.status == DownloadStatus.QUEUED ||
                                    it.status == DownloadStatus.PAUSED
                            }
                        }
                        val failedDownloads = remember(state.downloads) {
                            state.downloads.filter { it.status == DownloadStatus.FAILED }
                        }
                        val completedDownloads = remember(state.downloads) {
                            state.downloads.filter { it.status == DownloadStatus.COMPLETED }
                        }
                        val hasActiveDownloading = activeDownloads.isNotEmpty()
                        val groupedCompleted = remember(completedDownloads) {
                            completedDownloads.groupBy { it.mediaId }
                                .values
                                .map { eps ->
                                    eps.sortedWith(compareBy({ it.season ?: 0 }, { it.episode ?: 0 }, { it.createdAt }))
                                }
                                .sortedByDescending { list -> list.maxOf { it.createdAt } }
                        }
                        val gridCols = state.settings.posterGridColumns.coerceIn(2, 4)

                        Box(modifier = Modifier.fillMaxSize()) {
                            LazyColumn(
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 128.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item(key = "dl_header", contentType = "dl_header") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        LiquidGlassPill {
                                            Text(
                                                "Storage: ${formatBytes(state.downloadStorageBytes)}",
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                            )
                                        }
                                        TextButton(onClick = { showClearDownloadsDialog = true }) {
                                            Text("Clear All", color = ScoldColors.Danger, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                // 1. Active Downloading section (shown whenever files are downloading/queued/paused)
                                if (hasActiveDownloading) {
                                    item(key = "dl_active_hdr", contentType = "dl_sec_hdr") {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.Downloading,
                                                contentDescription = null,
                                                tint = ScoldColors.CrimsonBright,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "Downloading (${activeDownloads.size})",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = ScoldColors.TextPrimary
                                                )
                                            )
                                        }
                                    }
                                    items(activeDownloads, key = { "act_${it.id}" }, contentType = { "dl_row" }) { dl ->
                                        DownloadRowCard(
                                            item = dl,
                                            onPause = { onPauseDownload(dl.id) },
                                            onResume = { onResumeDownload(dl.id) },
                                            onDelete = { onDeleteDownload(dl.id) },
                                            onPlay = { onPlayOffline(dl) }
                                        )
                                    }
                                }

                                // 2. Failed items (if any)
                                if (failedDownloads.isNotEmpty()) {
                                    item(key = "dl_failed_hdr", contentType = "dl_sec_hdr") {
                                        Text(
                                            text = "Failed (${failedDownloads.size})",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = ScoldColors.Danger
                                            )
                                        )
                                    }
                                    items(failedDownloads, key = { "fail_${it.id}" }, contentType = { "dl_row" }) { dl ->
                                        DownloadRowCard(
                                            item = dl,
                                            onPause = { onPauseDownload(dl.id) },
                                            onResume = { onResumeDownload(dl.id) },
                                            onDelete = { onDeleteDownload(dl.id) },
                                            onPlay = { onPlayOffline(dl) }
                                        )
                                    }
                                }

                                // 3. "Download Complete" header — ONLY shown when a file is actively downloading!
                                if (hasActiveDownloading && completedDownloads.isNotEmpty()) {
                                    item(key = "dl_complete_hdr", contentType = "dl_sec_hdr") {
                                        Spacer(Modifier.height(2.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.DownloadDone,
                                                contentDescription = null,
                                                tint = ScoldColors.Success,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "Download Complete (${completedDownloads.size})",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = ScoldColors.TextPrimary
                                                )
                                            )
                                        }
                                    }
                                }

                                // 4. Grouped Poster Playlist Grid (shows episode count badge in corner!)
                                val rows = groupedCompleted.chunked(gridCols)
                                items(rows, key = { row -> "grp_row_${row.first().first().mediaId}" }) { rowGroups ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        rowGroups.forEach { group ->
                                            val first = group.first()
                                            val isSeriesGroup = group.size > 1
                                            DownloadGroupPosterCard(
                                                items = group,
                                                modifier = Modifier.weight(1f),
                                                onClick = {
                                                    if (isSeriesGroup) {
                                                        selectedPlaylistMediaId = first.mediaId
                                                    } else {
                                                        onPlayOffline(first)
                                                    }
                                                }
                                            )
                                        }
                                        repeat((gridCols - rowGroups.size).coerceAtLeast(0)) {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }

                            // Simple Playlist Modal when clicking a multi-episode downloaded poster
                            val playlistItems = remember(selectedPlaylistMediaId, completedDownloads) {
                                val targetId = selectedPlaylistMediaId ?: return@remember emptyList()
                                completedDownloads
                                    .filter { it.mediaId == targetId }
                                    .sortedWith(compareBy({ it.season ?: 0 }, { it.episode ?: 0 }, { it.createdAt }))
                            }
                            if (selectedPlaylistMediaId != null && playlistItems.isNotEmpty()) {
                                DownloadPlaylistModal(
                                    episodes = playlistItems,
                                    onDismiss = { selectedPlaylistMediaId = null },
                                    onPlayEpisode = { ep ->
                                        selectedPlaylistMediaId = null
                                        onPlayOffline(ep)
                                    },
                                    onDeleteEpisode = { ep ->
                                        onDeleteDownload(ep.id)
                                        if (playlistItems.size <= 1) selectedPlaylistMediaId = null
                                    },
                                    onDeleteAll = {
                                        playlistItems.forEach { onDeleteDownload(it.id) }
                                        selectedPlaylistMediaId = null
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun EmptyLibraryMessage(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        LiquidGlassPanel(
            shape = RoundedCornerShape(26.dp),
            cornerRadiusForSheen = 26.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ScoldColors.CrimsonSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = ScoldColors.CrimsonBright,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        }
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
    LiquidGlassPanel(
        shape = RoundedCornerShape(20.dp),
        cornerRadiusForSheen = 20.dp,
        modifier = Modifier
            .fillMaxWidth()
            .liquidClickable(
                enabled = item.status == DownloadStatus.COMPLETED,
                pressedScale = 0.97f,
                haptic = true,
                onClick = onPlay
            )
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
                    .clip(RoundedCornerShape(12.dp))
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    item.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.subtitle.isNotBlank()) {
                    Text(
                        item.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                // Crisp icon-backed Quality & Size label badges
                val sizeLabelText = when {
                    item.totalBytes > 0L && item.status != DownloadStatus.COMPLETED ->
                        "${formatBytes(item.bytesDownloaded)} / ${formatBytes(item.totalBytes)}"
                    item.bytesDownloaded > 0L -> formatBytes(item.bytesDownloaded)
                    item.isM3u8 && item.segmentsTotal > 0 -> "${item.segmentsDone}/${item.segmentsTotal} segs"
                    else -> "Size pending"
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = ScoldColors.Crimson.copy(alpha = 0.16f),
                        border = BorderStroke(0.6.dp, ScoldColors.CrimsonBright.copy(alpha = 0.42f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Hd,
                                contentDescription = "Quality",
                                tint = ScoldColors.CrimsonBright,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = item.qualityLabel.ifBlank { "Auto" },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = ScoldColors.TextPrimary,
                                maxLines = 1
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(0.6.dp, ScoldColors.Border.copy(alpha = 0.72f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storage,
                                contentDescription = "Size",
                                tint = ScoldColors.TextSecondary,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = sizeLabelText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ScoldColors.TextSecondary,
                                maxLines = 1
                            )
                        }
                    }
                    if (item.isM3u8) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.06f),
                            border = BorderStroke(0.5.dp, ScoldColors.Border.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "HLS",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = ScoldColors.TextMuted,
                                modifier = Modifier.padding(horizontal = 5.5.dp, vertical = 2.5.dp)
                            )
                        }
                    }
                }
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
                        DownloadStatus.COMPLETED -> "Downloaded"
                        DownloadStatus.DOWNLOADING -> {
                            val pct = (item.progress * 100).toInt()
                            val speed = if (item.speedBytesPerSec > 0) " • ${formatBytes(item.speedBytesPerSec)}/s" else ""
                            if (item.isM3u8 && item.segmentsTotal > 0) {
                                "$pct% (${item.segmentsDone}/${item.segmentsTotal} segs)$speed"
                            } else {
                                "$pct%$speed"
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
                                .size(38.dp)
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

@Composable
private fun DownloadGroupPosterCard(
    items: List<DownloadItem>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val first = items.first()
    val count = items.size
    val totalBytes = remember(items) { items.sumOf { it.bytesDownloaded } }
    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .clip(shape)
            .liquidClickable(pressedScale = 0.95f, haptic = true, onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(shape)
                .border(0.8.dp, Color.White.copy(alpha = 0.16f), shape)
        ) {
            ScoldImage(
                url = first.posterUrl ?: first.backgroundUrl,
                contentDescription = first.title,
                sizePx = 420,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .align(Alignment.BottomCenter)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC000000))))
            )

            // Top-right corner badge: Episode count for multi-episode playlists, or quality badge for single movie
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(7.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (count > 1) ScoldColors.Crimson else Color(0xCC0E121A))
                    .border(
                        0.7.dp,
                        if (count > 1) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.22f),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text(
                    text = if (count > 1) "$count EP" else first.qualityLabel,
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            // Bottom-left size pill
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(7.dp)
                    .clip(CircleShape)
                    .background(Color(0xB80A0C12))
                    .padding(horizontal = 7.dp, vertical = 2.5.dp)
            ) {
                Text(
                    text = formatBytes(totalBytes),
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = first.title,
            color = ScoldColors.TextPrimary,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = if (count > 1) "$count episodes · Tap for playlist" else "${first.qualityLabel} · Offline",
            color = ScoldColors.TextSecondary,
            fontSize = 10.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DownloadPlaylistModal(
    episodes: List<DownloadItem>,
    onDismiss: () -> Unit,
    onPlayEpisode: (DownloadItem) -> Unit,
    onDeleteEpisode: (DownloadItem) -> Unit,
    onDeleteAll: () -> Unit
) {
    val first = episodes.first()
    val totalBytes = remember(episodes) { episodes.sumOf { it.bytesDownloaded } }

    LiquidModalBackdrop(onDismiss = onDismiss) {
        LiquidGlassPanel(
            elevated = true,
            shape = RoundedCornerShape(28.dp),
            cornerRadiusForSheen = 28.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {}
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ScoldImage(
                        url = first.posterUrl ?: first.backgroundUrl,
                        contentDescription = first.title,
                        sizePx = 220,
                        modifier = Modifier
                            .width(52.dp)
                            .height(76.dp)
                            .clip(RoundedCornerShape(11.dp))
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = first.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = ScoldColors.TextPrimary
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${episodes.size} episode${if (episodes.size == 1) "" else "s"} · ${formatBytes(totalBytes)}",
                            fontSize = 11.5.sp,
                            color = ScoldColors.TextSecondary
                        )
                    }
                    GlassCircleButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = "Close",
                        onClick = onDismiss,
                        size = 34.dp,
                        iconSize = 17.dp,
                        containerColor = ScoldColors.GlassFillElevated
                    )
                }

                HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.6f))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(episodes, key = { it.id }) { ep ->
                        Surface(
                            shape = RoundedCornerShape(15.dp),
                            color = ScoldColors.GlassFill,
                            border = BorderStroke(0.7.dp, ScoldColors.Border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidClickable(pressedScale = 0.98f, haptic = true) { onPlayEpisode(ep) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(ScoldColors.CrimsonSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, "Play", tint = ScoldColors.CrimsonBright, modifier = Modifier.size(19.dp))
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = ep.subtitle.ifBlank {
                                            if (ep.season != null && ep.episode != null) "S${ep.season} E${ep.episode}" else ep.title
                                        },
                                        color = ScoldColors.TextPrimary,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${ep.qualityLabel} · ${formatBytes(ep.bytesDownloaded)}",
                                        color = ScoldColors.TextSecondary,
                                        fontSize = 10.5.sp
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteEpisode(ep) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Rounded.Delete, "Delete episode", tint = ScoldColors.TextMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { onPlayEpisode(episodes.first()) },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ScoldColors.TextPrimary,
                            contentColor = ScoldColors.Background
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Play First", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                    TextButton(onClick = onDeleteAll) {
                        Text("Delete All", color = ScoldColors.Danger, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

