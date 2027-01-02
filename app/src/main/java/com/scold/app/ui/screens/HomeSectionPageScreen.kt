package com.scold.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.ContinueWatchingItem
import com.scold.app.data.model.MediaItem
import com.scold.app.ui.components.GlassCircleButton
import com.scold.app.ui.components.LiquidAtmosphereBackdrop
import com.scold.app.ui.components.MediaPosterCard
import com.scold.app.ui.components.PosterQuickActionsModal
import com.scold.app.ui.components.ShimmerBox
import com.scold.app.ui.state.HomeSectionPageState
import com.scold.app.ui.theme.ScoldColors
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

/**
 * In-Home "View more" section page with unlimited title scroll (infinite pagination).
 * Adapts automatically to Liquid Glass, Frosted Glass, and Solid UI surface themes.
 */
@Composable
fun HomeSectionPageScreen(
    pageState: HomeSectionPageState,
    gridColumns: Int,
    showProviderBadges: Boolean,
    showRatingBadges: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onItemClick: (MediaItem) -> Unit,
    reloadIconStyle: String = "Circular",
    myListIds: Set<String> = emptySet(),
    continueWatching: List<ContinueWatchingItem> = emptyList(),
    onToggleMyList: (MediaItem) -> Unit = {},
    onChooseStream: (MediaItem) -> Unit = onItemClick,
    onResumeContinueWatching: (ContinueWatchingItem) -> Unit = {}
) {
    var quickActionItem by remember { mutableStateOf<MediaItem?>(null) }
    BackHandler(onBack = {
        if (quickActionItem != null) quickActionItem = null else onBack()
    })

    val cols = gridColumns.coerceIn(2, 4)
    val gridState = rememberLazyGridState()

    // Trigger infinite scroll when within 8 cards of the bottom
    LaunchedEffect(gridState, pageState.hasMore, pageState.isLoadingMore) {
        snapshotFlow {
            val info = gridState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible to info.totalItemsCount
        }
            .distinctUntilChanged()
            .filter { (last, total) -> total > 0 && last >= (total - 8).coerceAtLeast(0) }
            .collect {
                if (pageState.hasMore && !pageState.isLoadingMore) {
                    onLoadMore()
                }
            }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidAtmosphereBackdrop(subtleOrbs = true)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Header bar: Back + Section Title + Count + Refresh
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassCircleButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to Home",
                    onClick = onBack,
                    size = 40.dp,
                    iconSize = 20.dp,
                    tint = ScoldColors.TextPrimary,
                    containerColor = ScoldColors.GlassFillElevated
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pageState.section.title.ifBlank { "All Titles" },
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp,
                            fontSize = 21.sp
                        ),
                        color = ScoldColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            append("${pageState.items.size}")
                            if (pageState.hasMore) append("+")
                            append(" titles • Page ${pageState.page.coerceAtLeast(1)}")
                            if (pageState.section.providerName.isNotBlank() &&
                                !pageState.section.providerName.equals("Curated", ignoreCase = true)
                            ) {
                                append(" • ${pageState.section.providerName}")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = ScoldColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                GlassCircleButton(
                    icon = Icons.Rounded.Refresh,
                    contentDescription = "Refresh section",
                    onClick = onRefresh,
                    size = 38.dp,
                    iconSize = 18.dp,
                    tint = ScoldColors.TextPrimary,
                    containerColor = ScoldColors.GlassFillElevated
                )
            }

            if (pageState.items.isEmpty() && pageState.isLoadingMore) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(cols),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 40.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(12) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            ShimmerBox(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(2f / 3f)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                            ShimmerBox(
                                modifier = Modifier
                                    .fillMaxWidth(0.72f)
                                    .height(11.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }
            } else {
                com.scold.app.ui.components.ScoldPullToRefresh(
                    isRefreshing = pageState.isLoadingMore && pageState.items.isEmpty(),
                    onRefresh = onRefresh,
                    iconStyle = reloadIconStyle,
                    topOffset = 12.dp,
                    modifier = Modifier.weight(1f)
                ) {
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(cols),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 64.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = pageState.items,
                        key = { it.id },
                        contentType = { "home_sec_poster" }
                    ) { item ->
                        MediaPosterCard(
                            item = item,
                            onClick = { onItemClick(item) },
                            onLongClick = { quickActionItem = item },
                            showProviderBadge = showProviderBadges,
                            showRatingBadge = showRatingBadges,
                            imageSizePx = 380
                        )
                    }

                    item(span = { GridItemSpan(cols) }, key = "home_sec_footer") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                pageState.isLoadingMore -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        com.scold.app.ui.components.ReloadIconGraphic(
                                            style = reloadIconStyle,
                                            size = 20.dp,
                                            color = ScoldColors.CrimsonBright,
                                            secondaryColor = Color.White,
                                            isSpinning = true
                                        )
                                        Text(
                                            "Loading more titles…",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = ScoldColors.TextSecondary
                                        )
                                    }
                                }
                                pageState.hasMore -> {
                                    OutlinedButton(
                                        onClick = onLoadMore,
                                        shape = CircleShape,
                                        border = BorderStroke(0.9.dp, ScoldColors.Border)
                                    ) {
                                        Text(
                                            "Load More Titles",
                                            color = ScoldColors.TextPrimary,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                else -> {
                                    Text(
                                        "All ${pageState.items.size} titles loaded • Tap Refresh to reload",
                                        fontSize = 11.5.sp,
                                        color = ScoldColors.TextMuted,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.clickable(onClick = onRefresh)
                                    )
                                }
                            }
                        }
                    }
                }
                }
            }
        }

        quickActionItem?.let { item ->
            val cwMatch = continueWatching.firstOrNull {
                it.id == item.id || (it.url == item.url && it.providerName.equals(item.providerName, ignoreCase = true))
            }
            PosterQuickActionsModal(
                item = item,
                inMyList = item.id in myListIds,
                keepWatchingItem = cwMatch,
                onDismiss = { quickActionItem = null },
                onResume = cwMatch?.let { cw -> { onResumeContinueWatching(cw) } },
                onChooseStream = { onChooseStream(item) },
                onToggleMyList = { onToggleMyList(item) },
                onOpenDetails = { onItemClick(item) }
            )
        }
    }
}
