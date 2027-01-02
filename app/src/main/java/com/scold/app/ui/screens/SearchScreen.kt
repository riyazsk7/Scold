package com.scold.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.MediaItem
import com.scold.app.ui.components.GlassCircleButton
import com.scold.app.ui.components.LiquidGlassPanel
import com.scold.app.ui.components.LiquidGlassPill
import com.scold.app.ui.components.LiquidModalBackdrop
import com.scold.app.ui.components.MediaPosterCard
import com.scold.app.ui.components.ShimmerBox
import com.scold.app.ui.components.glassBackdropSource
import com.scold.app.ui.components.liquidClickable
import com.scold.app.ui.state.ScoldUiState
import com.scold.app.ui.theme.ScoldColors
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

private val SortOptions = listOf(
    "Default",
    "Latest Year",
    "Oldest Year",
    "Highest Rated",
    "Lowest Rated",
    "Title (A–Z)",
    "Title (Z–A)",
    "Quality (4K→SD)",
    "Provider (A–Z)"
)

private val ContentTypeOptions = listOf(
    "All", "Movies", "TV Series", "Anime", "Live TV", "Documentary", "OVA"
)

private val QualityFilterOptions = listOf(
    "All", "4K / UHD", "1080p", "720p", "HD", "SD / CAM"
)

private val RatingFilterOptions = listOf(
    "Any", "5.0+", "6.0+", "7.0+", "8.0+", "9.0+"
)

private val YearFilterOptions = listOf(
    "Any", "2026", "2025", "2024", "2023", "2020s", "2010s", "2000s", "Classic"
)

/**
 * Search & Unlimited Scroll Catalog with a very detailed Sorting & Filtering panel.
 * Replaces the previous Discover tab and Grid/List toggle.
 * Adapts automatically to Liquid Glass, Frosted Glass, and Solid UI surface themes.
 */
@Composable
fun SearchScreen(
    state: ScoldUiState,
    onQueryChange: (String) -> Unit,
    onSubmitSearch: () -> Unit,
    onSelectProvider: (String) -> Unit,
    onSelectCatalogFeed: (String) -> Unit,
    onEnsureCatalogLoaded: () -> Unit,
    onLoadMoreCatalog: () -> Unit,
    onReloadCatalog: () -> Unit,
    onRemoveRecent: (String) -> Unit,
    onClearRecent: () -> Unit,
    onItemClick: (MediaItem) -> Unit,
    onToggleMyList: (MediaItem) -> Unit = {},
    onChooseStream: (MediaItem) -> Unit = { onItemClick(it) },
    onPrefetchLogos: (List<MediaItem>) -> Unit = {},
    onResumeContinueWatching: (com.scold.app.data.model.ContinueWatchingItem) -> Unit = {},
    onNavigateToRepos: () -> Unit = {},
    initialGenre: String? = null,
    genreRequestToken: Int = 0,
    onSortPanelVisibilityChanged: (Boolean) -> Unit = {},
    gridState: androidx.compose.foundation.lazy.grid.LazyGridState = rememberLazyGridState()
) {
    val s = state.settings
    val providers = remember(state.activeProviders) { listOf("All") + state.activeProviders }
    val feedOptions = remember(state.catalogFeeds) {
        if (state.catalogFeeds.isEmpty()) listOf("All") else listOf("All") + state.catalogFeeds
    }

    var isFieldFocused by remember { mutableStateOf(false) }
    var sortPanelOpen by remember { mutableStateOf(false) }
    var quickActionItem by remember { mutableStateOf<MediaItem?>(null) }

    LaunchedEffect(sortPanelOpen) {
        onSortPanelVisibilityChanged(sortPanelOpen)
    }
    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose { onSortPanelVisibilityChanged(false) }
    }

    // Detailed Sort & Filter state (initialized from user's Search customization default)
    var sortBy by remember(s.searchDefaultSort) { mutableStateOf(s.searchDefaultSort.ifBlank { "Default" }) }
    var typeFilter by remember { mutableStateOf("All") }
    var qualityFilter by remember { mutableStateOf("All") }
    var ratingFilter by remember { mutableStateOf("Any") }
    var yearFilter by remember { mutableStateOf("Any") }
    var genreFilter by remember { mutableStateOf("All") }

    LaunchedEffect(initialGenre, genreRequestToken) {
        val g = initialGenre?.trim().orEmpty()
        if (g.isNotBlank()) {
            genreFilter = g
            onQueryChange(g)
            onSubmitSearch()
        }
    }

    val activeFilterCount = remember(
        sortBy, typeFilter, qualityFilter, ratingFilter, yearFilter, genreFilter,
        state.searchProviderFilter, state.selectedCatalogFeed
    ) {
        var count = 0
        if (sortBy != "Default") count++
        if (typeFilter != "All") count++
        if (qualityFilter != "All") count++
        if (ratingFilter != "Any") count++
        if (yearFilter != "Any") count++
        if (genreFilter != "All") count++
        if (state.searchProviderFilter != "All") count++
        if (state.selectedCatalogFeed != "All") count++
        count
    }

    val resetAllFilters = {
        sortBy = "Default"
        typeFilter = "All"
        qualityFilter = "All"
        ratingFilter = "Any"
        yearFilter = "Any"
        genreFilter = "All"
        // Fix: reset BOTH provider and catalog feed instead of else-if
        if (state.searchProviderFilter != "All") {
            onSelectProvider("All")
        }
        if (state.selectedCatalogFeed != "All") {
            onSelectCatalogFeed("All")
        }
    }

    BackHandler(enabled = sortPanelOpen) { sortPanelOpen = false }

    val isQueryMode = state.searchQuery.trim().length >= 2

    LaunchedEffect(state.activeProviders.size, isQueryMode) {
        if (state.activeProviders.isNotEmpty() && !isQueryMode) {
            onEnsureCatalogLoaded()
        }
    }

    val rawPool = if (isQueryMode) state.searchResults else state.catalogItems

    // Dynamic genre/tag chips derived strictly from real loaded metadata
    val genreOptions = remember(rawPool) {
        val counts = mutableMapOf<String, Int>()
        rawPool.forEach { item ->
            item.tags.forEach { t ->
                val clean = t.trim()
                if (clean.length in 3..20) counts[clean] = (counts[clean] ?: 0) + 1
            }
        }
        val top = counts.entries.sortedByDescending { it.value }.take(14).map { it.key }
        if (top.isEmpty()) emptyList() else listOf("All") + top
    }

    // Apply all detailed filters & sorting live (including provider filter for stale query results)
    val displayedItems = remember(
        rawPool, sortBy, typeFilter, qualityFilter, ratingFilter, yearFilter, genreFilter, state.searchProviderFilter
    ) {
        val filtered = rawPool.filter { item ->
            val providerOk = state.searchProviderFilter == "All" ||
                item.providerName.equals(state.searchProviderFilter, ignoreCase = true)
            if (!providerOk) return@filter false

            val typeOk = when (typeFilter) {
                "All" -> true
                "Movies" -> item.type.contains("movie", true) || item.type.contains("film", true)
                "TV Series" -> item.type.contains("tvseries", true) || item.type.contains("series", true) || item.type.contains("drama", true)
                "Anime" -> item.type.contains("anime", true) || item.type.contains("cartoon", true)
                "Live TV" -> item.type.contains("live", true)
                "Documentary" -> item.type.contains("doc", true)
                "OVA" -> item.type.contains("ova", true)
                else -> true
            }
            if (!typeOk) return@filter false

            val qRank = qualityRank(item.quality, item.title)
            val qualityOk = when (qualityFilter) {
                "All" -> true
                "4K / UHD" -> qRank >= 2160
                "1080p" -> qRank in 1080..2159
                "720p" -> qRank in 720..1079
                "HD" -> qRank >= 720
                "SD / CAM" -> qRank in 1..719
                else -> true
            }
            if (!qualityOk) return@filter false

            val ratingNum = com.scold.app.data.model.parseRatingValue(item.rating)
            val ratingOk = when (ratingFilter) {
                "Any" -> true
                "5.0+" -> ratingNum >= 5.0
                "6.0+" -> ratingNum >= 6.0
                "7.0+" -> ratingNum >= 7.0
                "8.0+" -> ratingNum >= 8.0
                "9.0+" -> ratingNum >= 9.0
                else -> true
            }
            if (!ratingOk) return@filter false

            val yr = extractItemYear(item)
            val yearOk = when (yearFilter) {
                "Any" -> true
                "2026" -> yr == 2026
                "2025" -> yr == 2025
                "2024" -> yr == 2024
                "2023" -> yr == 2023
                "2020s" -> yr != null && yr in 2020..2029
                "2010s" -> yr != null && yr in 2010..2019
                "2000s" -> yr != null && yr in 2000..2009
                "Classic" -> yr != null && yr < 2000
                else -> true
            }
            if (!yearOk) return@filter false

            val genreOk = if (genreFilter == "All") true
            else item.tags.any { it.equals(genreFilter, ignoreCase = true) }
            genreOk
        }

        when (sortBy) {
            "Latest Year" -> filtered.sortedWith(compareByDescending<MediaItem> { extractItemYear(it) ?: 0 }.thenBy { it.title.lowercase() })
            "Oldest Year" -> filtered.sortedWith(compareBy<MediaItem> { extractItemYear(it) ?: Int.MAX_VALUE }.thenBy { it.title.lowercase() })
            "Highest Rated" -> filtered.sortedWith(compareByDescending<MediaItem> { com.scold.app.data.model.parseRatingValue(it.rating) }.thenBy { it.title.lowercase() })
            "Lowest Rated" -> filtered.sortedWith(compareBy<MediaItem> { com.scold.app.data.model.parseRatingValue(it.rating).let { r -> if (r <= 0.0) Double.MAX_VALUE else r } }.thenBy { it.title.lowercase() })
            "Title (A–Z)" -> filtered.sortedBy { it.title.lowercase() }
            "Title (Z–A)" -> filtered.sortedByDescending { it.title.lowercase() }
            "Quality (4K→SD)" -> filtered.sortedWith(compareByDescending<MediaItem> { qualityRank(it.quality, it.title) }.thenBy { it.title.lowercase() })
            "Provider (A–Z)" -> filtered.sortedWith(compareBy<MediaItem> { it.providerName.lowercase() }.thenBy { it.title.lowercase() })
            else -> filtered
        }
    }

    // Jump to top when user changes sort or filter so new order is immediately visible
    LaunchedEffect(sortBy, typeFilter, qualityFilter, ratingFilter, yearFilter, genreFilter) {
        if (displayedItems.isNotEmpty() && gridState.firstVisibleItemIndex > 0) {
            gridState.scrollToItem(0)
        }
    }

    LaunchedEffect(displayedItems) {
        if (displayedItems.isNotEmpty()) {
            onPrefetchLogos(displayedItems.take(18))
        }
    }

    val cols = s.searchGridColumns.coerceIn(2, 4)

    // Infinite scroll trigger when user scrolls within 8 cards of the bottom
    LaunchedEffect(gridState, isQueryMode, state.hasMoreCatalog, state.isLoadingMoreCatalog, state.isLoadingCatalog) {
        snapshotFlow {
            val info = gridState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible to info.totalItemsCount
        }
            .distinctUntilChanged()
            .filter { (last, total) ->
                !isQueryMode && total > 0 && last >= (total - 8).coerceAtLeast(0)
            }
            .collect {
                if (state.hasMoreCatalog && !state.isLoadingMoreCatalog && !state.isLoadingCatalog) {
                    onLoadMoreCatalog()
                }
            }
    }

    val searchBarRadiusDp = s.searchBarRadius.coerceIn(8, 32).dp
    val searchBarShape = RoundedCornerShape(searchBarRadiusDp)

    val searchGlassCfg = com.scold.app.ui.components.LocalLiquidGlassConfig.current
    val searchBgHaze = com.scold.app.ui.components.LocalHazeState.current
    val searchContentHaze = remember { dev.chrisbanes.haze.HazeState() }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .glassBackdropSource(
                    hazeState = searchContentHaze,
                    layerBackdrop = null,
                    config = searchGlassCfg,
                    zIndex = 1f
                )
                .statusBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            com.scold.app.ui.components.ProvideLiquidGlassEnvironment(
                config = searchGlassCfg,
                hazeState = searchBgHaze,
                layerBackdrop = null
            ) {
            Column(modifier = Modifier.fillMaxSize()) {
            Spacer(Modifier.height(10.dp))

            // Handset-store Header: Title + Source Count + Sort & Filter Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Search",
                        style = com.scold.app.ui.theme.ScoldType.HeroTotal,
                        color = ScoldColors.TextPrimary
                    )
                    if (s.searchShowSourceBadge && state.activeProviders.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(ScoldColors.CrimsonSoft)
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${state.activeProviders.size}",
                                style = com.scold.app.ui.theme.ScoldType.Telemetry.copy(fontWeight = FontWeight.Bold),
                                color = ScoldColors.CrimsonBright
                            )
                        }
                    }
                }

                // Detailed Sorting & Filtering Pill Button
                if (s.searchShowSortButton) {
                    com.scold.app.ui.components.ScoldPillButton(
                        label = if (activeFilterCount > 0) "Filter · $activeFilterCount" else "Sort & Filter",
                        icon = com.scold.app.ui.theme.ScoldIconKind.SLIDERS,
                        filled = activeFilterCount > 0 || sortPanelOpen,
                        onClick = { sortPanelOpen = true },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Customizable Floating Search Capsule
            val searchFieldContent: @Composable () -> Unit = {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { q ->
                        onQueryChange(q)
                    },
                    placeholder = {
                        Text(
                            "Search movies, series, anime, live…",
                            style = com.scold.app.ui.theme.ScoldType.Body,
                            color = ScoldColors.TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        com.scold.app.ui.theme.ScoldIcon(
                            kind = com.scold.app.ui.theme.ScoldIconKind.SEARCH,
                            tint = if (isFieldFocused) ScoldColors.CrimsonBright else ScoldColors.TextSecondary,
                            size = 19.dp
                        )
                    },
                    trailingIcon = {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = state.searchQuery.isNotEmpty(),
                            enter = fadeIn(tween(150)) + scaleIn(tween(150)),
                            exit = fadeOut(tween(120)) + scaleOut(tween(120))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.padding(end = 6.dp)
                            ) {
                                IconButton(
                                    onClick = { onQueryChange("") },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    com.scold.app.ui.theme.ScoldIcon(
                                        kind = com.scold.app.ui.theme.ScoldIconKind.CLOSE,
                                        tint = ScoldColors.TextSecondary,
                                        size = 17.dp
                                    )
                                }
                                IconButton(
                                    onClick = onSubmitSearch,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    com.scold.app.ui.theme.ScoldIcon(
                                        kind = com.scold.app.ui.theme.ScoldIconKind.CHEVRON_RIGHT,
                                        tint = ScoldColors.TextPrimary,
                                        size = 18.dp
                                    )
                                }
                            }
                        }
                    },
                    singleLine = true,
                    shape = searchBarShape,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSubmitSearch() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = ScoldColors.TextPrimary,
                        unfocusedTextColor = ScoldColors.TextPrimary,
                        cursorColor = ScoldColors.Crimson
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFieldFocused = it.isFocused }
                )
            }
            when (s.searchBarStyle) {
                "Solid" -> Surface(
                    shape = searchBarShape,
                    color = ScoldColors.SurfaceElevated,
                    border = BorderStroke(if (isFieldFocused) 1.3.dp else 0.9.dp, if (isFieldFocused) ScoldColors.Crimson else ScoldColors.Border),
                    modifier = Modifier.fillMaxWidth()
                ) { searchFieldContent() }
                "Outline" -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(searchBarShape)
                        .border(if (isFieldFocused) 1.5.dp else 1.dp, if (isFieldFocused) ScoldColors.Crimson else ScoldColors.Border, searchBarShape)
                ) { searchFieldContent() }
                else -> LiquidGlassPanel(
                    shape = searchBarShape,
                    cornerRadiusForSheen = searchBarRadiusDp,
                    elevated = false,
                    accentTinted = false,
                    surfaceAlphaOverride = if (ScoldColors.isLightMode) 0.78f else if (ScoldColors.isAmoledMode) 0.86f else 0.72f,
                    borderWidth = if (isFieldFocused) 1.25.dp else 0.85.dp,
                    fallbackBorderBrush = if (isFieldFocused) {
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(
                                ScoldColors.Crimson.copy(alpha = 0.80f),
                                ScoldColors.CrimsonBright.copy(alpha = 0.55f)
                            )
                        )
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                ) { searchFieldContent() }
            }

            if (s.searchShowProviderChips || activeFilterCount > 0) {
                Spacer(Modifier.height(10.dp))

                // Quick Horizontal Provider + Active Sort/Filter Strip
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (s.searchShowProviderChips && providers.size > 1) {
                        items(providers, key = { "prov_$it" }) { provider ->
                            val selected = provider == state.searchProviderFilter
                            LiquidGlassPill(
                                selected = selected,
                                onClick = { onSelectProvider(provider) }
                            ) {
                                Text(
                                    provider,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = when {
                                        selected && ScoldColors.surfaceStyle == "Solid" -> Color.White
                                        selected -> ScoldColors.TextPrimary
                                        else -> ScoldColors.TextSecondary
                                    },
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    // Active non-default sort/filter chips so users can inspect & clear inline
                    if (sortBy != "Default") {
                        item(key = "active_sort") {
                            ActiveFilterTag("Sort: $sortBy") { sortBy = "Default" }
                        }
                    }
                    if (typeFilter != "All") {
                        item(key = "active_type") {
                            ActiveFilterTag(typeFilter) { typeFilter = "All" }
                        }
                    }
                    if (qualityFilter != "All") {
                        item(key = "active_quality") {
                            ActiveFilterTag(qualityFilter) { qualityFilter = "All" }
                        }
                    }
                    if (ratingFilter != "Any") {
                        item(key = "active_rating") {
                            ActiveFilterTag("★ $ratingFilter") { ratingFilter = "Any" }
                        }
                    }
                    if (yearFilter != "Any") {
                        item(key = "active_year") {
                            ActiveFilterTag(yearFilter) { yearFilter = "Any" }
                        }
                    }
                    if (genreFilter != "All") {
                        item(key = "active_genre") {
                            ActiveFilterTag(genreFilter) { genreFilter = "All" }
                        }
                    }
                    if (state.selectedCatalogFeed != "All") {
                        item(key = "active_feed") {
                            ActiveFilterTag(state.selectedCatalogFeed) { onSelectCatalogFeed("All") }
                        }
                    }
                    if (activeFilterCount > 0) {
                        item(key = "clear_all_filters") {
                            TextButton(
                                onClick = resetAllFilters,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("Reset", color = ScoldColors.CrimsonBright, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Compact Recent Searches Strip (when blank query & recents exist)
            if (s.searchShowRecentChips && s.streamingPrefs.searchSuggestionsEnabled && !isQueryMode && state.recentSearches.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item(key = "recents_icon") {
                        Icon(
                            Icons.Rounded.History,
                            contentDescription = "Recent searches",
                            tint = ScoldColors.TextMuted,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    items(state.recentSearches.take(10), key = { "rec_$it" }) { term ->
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(ScoldColors.GlassFillElevated)
                                .border(0.6.dp, ScoldColors.Border, CircleShape)
                                .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                term,
                                color = ScoldColors.TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.clickable {
                                    onQueryChange(term)
                                    onSubmitSearch()
                                }
                            )
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Remove $term",
                                tint = ScoldColors.TextMuted,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .clickable { onRemoveRecent(term) }
                                    .padding(2.dp)
                            )
                        }
                    }
                    item(key = "recents_clear") {
                        Text(
                            "Clear",
                            color = ScoldColors.CrimsonBright,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clickable(onClick = onClearRecent)
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Concise live count header (no page count clutter)
            if (s.searchShowResultCount && state.activeProviders.isNotEmpty() && displayedItems.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isQueryMode) {
                            "${displayedItems.size} result${if (displayedItems.size == 1) "" else "s"} for \"${state.searchQuery.trim()}\""
                        } else {
                            "${displayedItems.size}+ titles${if (sortBy != "Default") " • $sortBy" else ""}"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = ScoldColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (!isQueryMode) {
                        Icon(
                            Icons.Rounded.Refresh,
                            contentDescription = "Refresh catalog",
                            tint = ScoldColors.TextSecondary,
                            modifier = Modifier
                                .size(19.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onReloadCatalog)
                        )
                    }
                }
            }

            // Main Infinite Scroll Title Grid
            when {
                state.activeProviders.isEmpty() -> {
                    SearchStateCard(
                        icon = Icons.Rounded.Extension,
                        title = "No sources connected",
                        subtitle = "Install a CloudStream extension from Repositories to browse unlimited titles and search across catalogs.",
                        actionLabel = "Open Repositories",
                        onAction = onNavigateToRepos
                    )
                }

                (isQueryMode && state.isSearching) || (!isQueryMode && state.isLoadingCatalog && displayedItems.isEmpty()) -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(cols),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(bottom = 128.dp),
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
                }

                displayedItems.isEmpty() -> {
                    SearchStateCard(
                        icon = Icons.Rounded.SearchOff,
                        title = if (isQueryMode) "No matches found" else "No titles match these filters",
                        subtitle = if (activeFilterCount > 0) {
                            "Try relaxing your sort & filter options or tapping Reset."
                        } else if (isQueryMode) {
                            "Nothing matched \"${state.searchQuery.trim()}\". Try another keyword or switch provider."
                        } else {
                            "Tap Refresh to load titles from your connected sources."
                        },
                        actionLabel = if (activeFilterCount > 0) "Reset Filters" else "Refresh",
                        onAction = if (activeFilterCount > 0) resetAllFilters else onReloadCatalog
                    )
                }

                else -> {
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Fixed(cols),
                        contentPadding = PaddingValues(bottom = 132.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        itemsIndexed(
                            items = displayedItems,
                            key = { idx, it -> "${sortBy}_${idx}_${it.id}" },
                            contentType = { _, _ -> "search_infinite_poster" }
                        ) { _, item ->
                            MediaPosterCard(
                                item = item,
                                onClick = { onItemClick(item) },
                                onLongClick = { quickActionItem = item },
                                showProviderBadge = s.searchShowProviderBadges,
                                showRatingBadge = s.searchShowRatingBadges,
                                imageSizePx = 380
                            )
                        }

                        // Infinite Scroll Loading / Load More Footer
                        if (!isQueryMode) {
                            item(span = { GridItemSpan(cols) }, key = "infinite_footer") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 18.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    when {
                                        state.isLoadingMoreCatalog -> {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                CircularProgressIndicator(
                                                    color = ScoldColors.CrimsonBright,
                                                    strokeWidth = 2.2.dp,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    "Loading more titles…",
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = ScoldColors.TextSecondary
                                                )
                                            }
                                        }
                                        state.hasMoreCatalog -> {
                                            OutlinedButton(
                                                onClick = onLoadMoreCatalog,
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
                                                "All ${displayedItems.size} available titles loaded from your sources",
                                                fontSize = 11.5.sp,
                                                color = ScoldColors.TextMuted,
                                                textAlign = TextAlign.Center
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
        }

        // Very Detailed Sorting & Filtering Bottom Sheet Modal (dock hides cleanly while open)
        AnimatedVisibility(
            visible = sortPanelOpen,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150))
        ) {
            com.scold.app.ui.components.ProvideLiquidGlassEnvironment(
                config = searchGlassCfg,
                hazeState = searchContentHaze,
                layerBackdrop = null
            ) {
            LiquidModalBackdrop(onDismiss = { sortPanelOpen = false }) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(top = 48.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    LiquidGlassPanel(
                        elevated = true,
                        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
                        cornerRadiusForSheen = 30.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 720.dp)
                            .animateEnterExit(
                                enter = slideInVertically(
                                    animationSpec = tween(280, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                                    initialOffsetY = { it }
                                ),
                                exit = slideOutVertically(
                                    animationSpec = tween(220, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                                    targetOffsetY = { it }
                                )
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {}
                    ) {
                        DetailedSortFilterSheet(
                            sortBy = sortBy,
                            onSortChange = { sortBy = it },
                            typeFilter = typeFilter,
                            onTypeChange = { typeFilter = it },
                            providerFilter = state.searchProviderFilter,
                            providers = providers,
                            onProviderChange = onSelectProvider,
                            feedFilter = state.selectedCatalogFeed,
                            feeds = feedOptions,
                            onFeedChange = onSelectCatalogFeed,
                            qualityFilter = qualityFilter,
                            onQualityChange = { qualityFilter = it },
                            ratingFilter = ratingFilter,
                            onRatingChange = { ratingFilter = it },
                            yearFilter = yearFilter,
                            onYearChange = { yearFilter = it },
                            genreFilter = genreFilter,
                            genres = genreOptions,
                            onGenreChange = { genreFilter = it },
                            resultCount = displayedItems.size,
                            activeFilterCount = activeFilterCount,
                            onReset = resetAllFilters,
                            onClose = { sortPanelOpen = false }
                        )
                    }
                }
            }
            }
        }

        // Poster Hold Quick-Actions Popup on Search & Catalog posters
        quickActionItem?.let { item ->
            val cwMatch = state.continueWatching.firstOrNull {
                it.id == item.id || (it.url == item.url && it.providerName.equals(item.providerName, ignoreCase = true))
            }
            com.scold.app.ui.components.PosterQuickActionsModal(
                item = item,
                inMyList = state.myList.any { it.id == item.id },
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailedSortFilterSheet(
    sortBy: String,
    onSortChange: (String) -> Unit,
    typeFilter: String,
    onTypeChange: (String) -> Unit,
    providerFilter: String,
    providers: List<String>,
    onProviderChange: (String) -> Unit,
    feedFilter: String,
    feeds: List<String>,
    onFeedChange: (String) -> Unit,
    qualityFilter: String,
    onQualityChange: (String) -> Unit,
    ratingFilter: String,
    onRatingChange: (String) -> Unit,
    yearFilter: String,
    onYearChange: (String) -> Unit,
    genreFilter: String,
    genres: List<String>,
    onGenreChange: (String) -> Unit,
    resultCount: Int,
    activeFilterCount: Int,
    onReset: () -> Unit,
    onClose: () -> Unit
) {
    val cfg = com.scold.app.ui.components.LocalLiquidGlassConfig.current
    com.scold.app.ui.components.ProvideLiquidGlassEnvironment(
        config = cfg,
        hazeState = null,
        layerBackdrop = null
    ) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        // Drag handle
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(ScoldColors.TextMuted.copy(alpha = 0.45f))
            )
        }

        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ScoldColors.CrimsonSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = ScoldColors.CrimsonBright,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        "Sort & Filter",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = ScoldColors.TextPrimary
                    )
                    Text(
                        if (activeFilterCount == 0) "Showing all titles in default order"
                        else "$activeFilterCount active rule${if (activeFilterCount == 1) "" else "s"} • $resultCount matches",
                        style = MaterialTheme.typography.bodySmall,
                        color = ScoldColors.TextSecondary
                    )
                }
            }
            GlassCircleButton(
                icon = Icons.Rounded.Close,
                contentDescription = "Close",
                onClick = onClose,
                size = 34.dp,
                iconSize = 18.dp,
                tint = ScoldColors.TextPrimary,
                containerColor = ScoldColors.GlassFillElevated
            )
        }

        HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.6f))

        // Scrollable Detailed Sections
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            FilterChipGroup("SORT ORDER", SortOptions, sortBy, onSortChange)
            FilterChipGroup("CONTENT TYPE", ContentTypeOptions, typeFilter, onTypeChange)
            if (providers.size > 1) {
                FilterChipGroup("SOURCE / PROVIDER", providers, providerFilter, onProviderChange)
            }
            if (feeds.size > 1) {
                FilterChipGroup("CATALOG FEED", feeds, feedFilter, onFeedChange)
            }
            FilterChipGroup("VIDEO QUALITY", QualityFilterOptions, qualityFilter, onQualityChange)
            FilterChipGroup("MINIMUM RATING", RatingFilterOptions, ratingFilter, onRatingChange)
            FilterChipGroup("RELEASE YEAR / ERA", YearFilterOptions, yearFilter, onYearChange)
            if (genres.isNotEmpty()) {
                FilterChipGroup("GENRE / TAG", genres, genreFilter, onGenreChange)
            }
        }

        HorizontalDivider(color = ScoldColors.Border.copy(alpha = 0.6f))

        // Sticky Footer Actions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onReset,
                enabled = activeFilterCount > 0,
                shape = CircleShape,
                border = BorderStroke(1.dp, ScoldColors.Border),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(5.dp))
                Text("Reset", fontWeight = FontWeight.SemiBold)
            }
            Button(
                onClick = onClose,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ScoldColors.Crimson,
                    contentColor = ScoldColors.OnAccent
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text(
                    "Show $resultCount Title${if (resultCount == 1) "" else "s"}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterChipGroup(
    title: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    val isLight = ScoldColors.isLightMode
    val isSolid = ScoldColors.surfaceStyle == "Solid"
    val accent = ScoldColors.Crimson
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.9.sp,
            color = ScoldColors.TextMuted
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                val bgColor = when {
                    isSelected && isSolid -> accent
                    isSelected -> accent.copy(alpha = if (isLight) 0.22f else 0.28f)
                    isLight -> Color.Black.copy(alpha = 0.055f)
                    else -> Color.White.copy(alpha = 0.07f)
                }
                val borderColor = when {
                    isSelected -> accent.copy(alpha = if (isSolid) 1f else 0.65f)
                    else -> ScoldColors.Border.copy(alpha = if (isLight) 0.8f else 0.65f)
                }
                val textColor = when {
                    isSelected && isSolid -> ScoldColors.OnAccent
                    isSelected -> ScoldColors.TextPrimary
                    else -> ScoldColors.TextSecondary
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(bgColor, CircleShape)
                        .border(if (isSelected) 1.dp else 0.75.dp, borderColor, CircleShape)
                        .clickable { onSelect(option) }
                        .padding(horizontal = 13.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = option,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = textColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveFilterTag(label: String, onRemove: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(ScoldColors.CrimsonSoft)
            .border(0.75.dp, ScoldColors.Crimson.copy(alpha = 0.55f), CircleShape)
            .padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            label,
            color = ScoldColors.CrimsonBright,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Icon(
            Icons.Rounded.Close,
            contentDescription = "Remove $label",
            tint = ScoldColors.CrimsonBright,
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .clickable(onClick = onRemove)
        )
    }
}

@Composable
private fun SearchStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        LiquidGlassPanel(
            shape = RoundedCornerShape(26.dp),
            cornerRadiusForSheen = 26.dp,
            modifier = Modifier.fillMaxWidth()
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
                        .size(56.dp)
                        .clip(RoundedCornerShape(18.dp))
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
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = ScoldColors.TextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ScoldColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
                if (actionLabel != null && onAction != null) {
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = onAction,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ScoldColors.Crimson,
                            contentColor = ScoldColors.OnAccent
                        ),
                        border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.2f))
                    ) {
                        Text(actionLabel, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

private fun qualityRank(quality: String?, title: String): Int {
    val combined = "${quality.orEmpty()} $title".lowercase()
    return when {
        combined.contains("2160") || combined.contains("4k") || combined.contains("uhd") || combined.contains("fourk") -> 2160
        combined.contains("1440") -> 1440
        combined.contains("1080") || combined.contains("fhd") -> 1080
        combined.contains("720") || combined.contains("hd") -> 720
        combined.contains("480") || combined.contains("cam") || combined.contains("sd") || combined.contains("hdtc") -> 480
        else -> 0
    }
}

private fun extractItemYear(item: MediaItem): Int? {
    item.year?.let { if (it in 1900..2035) return it }
    val match = Regex("""\b(19\d{2}|20[0-3]\d)\b""").find(item.title)
    return match?.groupValues?.getOrNull(1)?.toIntOrNull()
}
