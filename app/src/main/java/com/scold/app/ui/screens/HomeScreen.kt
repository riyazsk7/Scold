package com.scold.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.MediaItem
import com.scold.app.data.model.ProviderError
import com.scold.app.ui.components.ContinueWatchingCard
import com.scold.app.ui.components.GlassCircleButton
import com.scold.app.ui.components.HeroCarousel
import com.scold.app.ui.components.HomeShimmerPlaceholder
import com.scold.app.ui.components.MediaPosterCard
import com.scold.app.ui.components.ScoldBrandMark
import com.scold.app.ui.components.SectionRow
import com.scold.app.ui.state.ScoldUiState
import com.scold.app.ui.theme.ScoldColors

@Composable
fun HomeScreen(
    state: ScoldUiState,
    onItemClick: (MediaItem) -> Unit,
    onHeroPlay: (MediaItem) -> Unit,
    onToggleMyList: (MediaItem) -> Unit,
    onSelectCategory: (String) -> Unit,
    onSelectProvider: (String) -> Unit,
    onRefresh: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToRepos: () -> Unit,
    onAddRepoShortcut: (String, Boolean) -> Unit,
    onAddOfficialRepo: () -> Unit,
    onRemoveContinueWatching: (String) -> Unit,
    onResumeContinueWatching: (String, String) -> Unit
) {
    val visibleCats = remember(state.settings.visibleCategories) {
        val base = state.settings.visibleCategories.filter { it in listOf("Movies", "Series", "Anime", "Live") }
        listOf("All") + base.ifEmpty { listOf("Movies", "Series", "Anime", "Live") }
    }
    var providerMenuExpanded by remember { mutableStateOf(false) }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var localSort by remember(state.settings.homeContentSort) { mutableStateOf(state.settings.homeContentSort) }

    val myListIds = remember(state.myList) { state.myList.map { it.id }.toSet() }

    // Smart category filtering: inspects BOTH item.type AND section title so CloudStream plugins
    // with inconsistent TvType tags still filter accurately!
    val filteredSections = remember(state.homeSections, state.selectedHomeCategory, localSort) {
        val cat = state.selectedHomeCategory
        val baseSections = if (cat == "All") {
            state.homeSections
        } else {
            state.homeSections.mapNotNull { sec ->
                val secLower = sec.title.lowercase()
                val secMatches = matchesCategoryTitle(secLower, cat)
                val matchedItems = if (secMatches) {
                    sec.items
                } else {
                    sec.items.filter { item -> matchesCategoryType(item.type, cat) }
                }
                if (matchedItems.isEmpty()) null else sec.copy(items = matchedItems)
            }
        }

        when (localSort) {
            "Rating" -> baseSections.map { sec ->
                sec.copy(items = sec.items.sortedByDescending { it.rating?.toDoubleOrNull() ?: 0.0 })
            }
            "Title" -> baseSections.map { sec ->
                sec.copy(items = sec.items.sortedBy { it.title.lowercase() })
            }
            "Year" -> baseSections.map { sec ->
                sec.copy(items = sec.items.sortedByDescending { it.year ?: 0 })
            }
            else -> baseSections
        }
    }

    // Hero carousel stays in sync with the active category filter!
    val heroSlides = remember(filteredSections, state.heroItems, state.heroItem, state.selectedHomeCategory) {
        if (state.selectedHomeCategory == "All") {
            state.heroItems.ifEmpty { listOfNotNull(state.heroItem) }
        } else {
            filteredSections
                .flatMap { it.items }
                .filter { !it.posterUrl.isNullOrBlank() || !it.backgroundUrl.isNullOrBlank() }
                .distinctBy { it.id }
                .take(6)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScoldColors.Background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item(key = "hero_or_onboarding", contentType = "hero") {
                if (heroSlides.isNotEmpty()) {
                    HeroCarousel(
                        items = heroSlides,
                        myListIds = myListIds,
                        onPlayClick = onHeroPlay,
                        onMyListClick = onToggleMyList,
                        onInfoClick = onItemClick
                    )
                } else {
                    HomeOnboardingHero(
                        hasInstalledPlugins = state.activeProviders.isNotEmpty(),
                        isLoading = state.isLoadingHome,
                        homeErrors = state.homeErrors,
                        emptyFilteredCategory = if (state.homeSections.isNotEmpty() && state.selectedHomeCategory != "All") {
                            state.selectedHomeCategory
                        } else null,
                        onResetFilter = { onSelectCategory("All") },
                        onBrowseRepos = onNavigateToRepos,
                        onAddOfficialRepo = onAddOfficialRepo,
                        onAddRepoShortcut = onAddRepoShortcut,
                        onRefresh = onRefresh
                    )
                }
            }

            if (state.activeProviders.isNotEmpty()) {
                item(key = "category_chips", contentType = "chips") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LazyRow(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(start = 16.dp, end = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(visibleCats, key = { it }) { category ->
                                val selected = category == state.selectedHomeCategory
                                Surface(
                                    shape = CircleShape,
                                    color = if (selected) ScoldColors.TextPrimary else ScoldColors.SurfaceElevated,
                                    border = BorderStroke(
                                        0.8.dp,
                                        if (selected) ScoldColors.TextPrimary else ScoldColors.Border
                                    ),
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { onSelectCategory(category) }
                                ) {
                                    Text(
                                        text = category,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) ScoldColors.Background else ScoldColors.TextSecondary,
                                        modifier = Modifier.padding(horizontal = 15.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        // Compact Sort pill
                        Box(modifier = Modifier.padding(end = 16.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = if (localSort != "Default") ScoldColors.CrimsonSoft else ScoldColors.SurfaceElevated,
                                border = BorderStroke(
                                    0.8.dp,
                                    if (localSort != "Default") ScoldColors.Crimson else ScoldColors.Border
                                ),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { sortMenuExpanded = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.Sort,
                                        contentDescription = "Sort",
                                        tint = if (localSort != "Default") ScoldColors.CrimsonBright else ScoldColors.TextSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (localSort == "Default") "Sort" else localSort,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (localSort != "Default") ScoldColors.CrimsonBright else ScoldColors.TextSecondary
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = sortMenuExpanded,
                                onDismissRequest = { sortMenuExpanded = false },
                                containerColor = ScoldColors.SurfaceElevated
                            ) {
                                listOf("Default", "Rating", "Title", "Year").forEach { option ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                option,
                                                color = if (localSort == option) ScoldColors.CrimsonBright else ScoldColors.TextPrimary,
                                                fontWeight = if (localSort == option) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        onClick = {
                                            localSort = option
                                            sortMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if ((state.settings.showContinueWatching || state.settings.showRecentlyWatched) &&
                state.continueWatching.isNotEmpty()
            ) {
                item(key = "continue_watching", contentType = "cw") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HomeSectionHeader(
                            title = if (state.settings.showContinueWatching) "Continue Watching" else "Recently Watched"
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(state.continueWatching, key = { it.id }) { item ->
                                ContinueWatchingCard(
                                    item = item,
                                    onResumeClick = { onResumeContinueWatching(item.url, item.providerName) },
                                    onRemoveClick = { onRemoveContinueWatching(item.id) }
                                )
                            }
                        }
                    }
                }
            }

            if (state.settings.showFavoritesOnHome && state.myList.isNotEmpty()) {
                item(key = "home_favorites", contentType = "favorites") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HomeSectionHeader(title = "My Favorites")
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(state.myList.take(15), key = { "fav_${it.id}" }) { item ->
                                MediaPosterCard(
                                    item = item,
                                    width = 122.dp,
                                    showRatingBadge = state.settings.showRatingBadges,
                                    showProviderBadge = state.settings.showProviderBadges,
                                    onClick = { onItemClick(item) }
                                )
                            }
                        }
                    }
                }
            }

            if (state.isLoadingHome && filteredSections.isEmpty()) {
                item(key = "loading_shimmer", contentType = "shimmer") {
                    HomeShimmerPlaceholder()
                }
            }

            if (state.homeErrors.isNotEmpty() && filteredSections.isNotEmpty()) {
                item(key = "partial_errors", contentType = "banner") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0x1AFBBF24),
                        border = BorderStroke(0.7.dp, ScoldColors.Warning.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Rounded.CloudOff,
                                contentDescription = null,
                                tint = ScoldColors.Warning,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${state.homeErrors.size} source${if (state.homeErrors.size == 1) "" else "s"} failed: ${state.homeErrors.joinToString { it.providerName }}",
                                fontSize = 11.5.sp,
                                color = ScoldColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Retry",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = ScoldColors.Warning,
                                modifier = Modifier.clickable(onClick = onRefresh)
                            )
                        }
                    }
                }
            }

            items(
                items = filteredSections,
                key = { "${it.providerName}_${it.title}_${it.items.size}" },
                contentType = { "section_row" }
            ) { section ->
                SectionRow(
                    section = section,
                    showRatingBadges = state.settings.showRatingBadges,
                    showProviderBadges = state.settings.showProviderBadges,
                    onItemClick = onItemClick
                )
            }
        }

        // Translucent Nuvio Floating Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ScoldColors.Background.copy(alpha = 0.86f),
                            Color.Transparent
                        )
                    )
                )
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ScoldBrandMark()

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (state.activeProviders.isNotEmpty()) {
                    Box {
                        Surface(
                            shape = CircleShape,
                            color = Color(0x9911131B),
                            border = BorderStroke(0.8.dp, ScoldColors.GlassEdgeBrush),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { providerMenuExpanded = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Tune,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = state.selectedHomeProvider,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = providerMenuExpanded,
                            onDismissRequest = { providerMenuExpanded = false },
                            containerColor = ScoldColors.SurfaceElevated
                        ) {
                            DropdownMenuItem(
                                text = { Text("All Providers", color = ScoldColors.TextPrimary) },
                                onClick = {
                                    providerMenuExpanded = false
                                    onSelectProvider("All")
                                }
                            )
                            state.activeProviders.forEach { name ->
                                DropdownMenuItem(
                                    text = { Text(name, color = ScoldColors.TextPrimary) },
                                    onClick = {
                                        providerMenuExpanded = false
                                        onSelectProvider(name)
                                    }
                                )
                            }
                        }
                    }
                }
                GlassCircleButton(
                    icon = Icons.Rounded.Refresh,
                    contentDescription = "Refresh",
                    onClick = onRefresh,
                    size = 36.dp,
                    iconSize = 18.dp
                )
                GlassCircleButton(
                    icon = Icons.Rounded.Search,
                    contentDescription = "Search",
                    onClick = onNavigateToSearch,
                    size = 36.dp,
                    iconSize = 18.dp
                )
            }
        }
    }
}

@Composable
private fun HomeSectionHeader(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(16.dp)
                .clip(CircleShape)
                .background(ScoldColors.AccentBrush)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge
        )
    }
}

private fun matchesCategoryTitle(titleLower: String, category: String): Boolean = when (category) {
    "Movies" -> listOf("movie", "film", "cinema", "hollywood", "bollywood", "south").any { it in titleLower }
    "Series" -> listOf("series", "show", "tv", "drama", "season", "web ").any { it in titleLower }
    "Anime" -> listOf("anime", "ova", "donghua", "cartoon", "hentai").any { it in titleLower }
    "Live" -> listOf("live", "iptv", "channel", "sport", "news").any { it in titleLower }
    else -> true
}

private fun matchesCategoryType(type: String, category: String): Boolean {
    val t = type.lowercase()
    return when (category) {
        "Movies" -> "movie" in t || "film" in t || "documentary" in t
        "Series" -> "tvseries" in t || "series" in t || "drama" in t || "tv" in t
        "Anime" -> "anime" in t || "ova" in t || "cartoon" in t
        "Live" -> "live" in t
        else -> true
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeOnboardingHero(
    hasInstalledPlugins: Boolean,
    isLoading: Boolean,
    homeErrors: List<ProviderError>,
    emptyFilteredCategory: String?,
    onResetFilter: () -> Unit,
    onBrowseRepos: () -> Unit,
    onAddOfficialRepo: () -> Unit,
    onAddRepoShortcut: (String, Boolean) -> Unit,
    onRefresh: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        if (ScoldColors.isLightMode) Color(0xFFE4ECF8) else Color(0xFF0E1729),
                        ScoldColors.Background
                    )
                )
            )
            .padding(horizontal = 24.dp)
            .padding(top = 120.dp, bottom = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = if (homeErrors.isNotEmpty()) Color(0x22FBBF24) else ScoldColors.CrimsonSoft,
                border = BorderStroke(
                    1.dp,
                    if (homeErrors.isNotEmpty()) ScoldColors.Warning.copy(alpha = 0.45f)
                    else ScoldColors.Crimson.copy(alpha = 0.45f)
                )
            ) {
                Icon(
                    imageVector = when {
                        homeErrors.isNotEmpty() -> Icons.Rounded.CloudOff
                        emptyFilteredCategory != null -> Icons.Rounded.Tune
                        hasInstalledPlugins -> Icons.Rounded.AutoAwesome
                        else -> Icons.Rounded.Extension
                    },
                    contentDescription = null,
                    tint = if (homeErrors.isNotEmpty()) ScoldColors.Warning else ScoldColors.CrimsonBright,
                    modifier = Modifier
                        .padding(18.dp)
                        .size(38.dp)
                )
            }

            Text(
                text = when {
                    isLoading -> "Loading your library…"
                    emptyFilteredCategory != null -> "No $emptyFilteredCategory found"
                    homeErrors.isNotEmpty() -> "Catalogs didn't load"
                    hasInstalledPlugins -> "Your sources are ready"
                    else -> "Stream everything, cleanly."
                },
                style = MaterialTheme.typography.displaySmall,
                textAlign = TextAlign.Center
            )

            Text(
                text = when {
                    isLoading -> "Pulling movies, series, and trending rails from your active extensions."
                    emptyFilteredCategory != null -> "Your active provider didn't return any $emptyFilteredCategory titles. Switch back to All to browse everything."
                    homeErrors.isNotEmpty() -> "Your extensions returned an error. Try retrying, switching DNS in Settings, or installing another source."
                    hasInstalledPlugins -> "Tap below to fetch the latest trending movies and shows from your active extensions."
                    else -> "Connect any CloudStream repository to turn Scold into a fast, cinematic streaming hub."
                },
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 6.dp)
            )

            if (emptyFilteredCategory != null) {
                Button(
                    onClick = onResetFilter,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ScoldColors.TextPrimary,
                        contentColor = ScoldColors.Background
                    )
                ) {
                    Text("Show All Categories", fontWeight = FontWeight.Bold)
                }
            } else if (homeErrors.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ScoldColors.Surface,
                    border = BorderStroke(0.8.dp, ScoldColors.Warning.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        homeErrors.take(5).forEach { err ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("•", color = ScoldColors.Warning, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${err.providerName}: ${err.message}",
                                    fontSize = 11.5.sp,
                                    color = ScoldColors.TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            if (emptyFilteredCategory == null) {
                Spacer(modifier = Modifier.height(4.dp))
                if (isLoading) {
                    HomeShimmerPlaceholder()
                } else if (hasInstalledPlugins) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onRefresh,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ScoldColors.TextPrimary,
                                contentColor = ScoldColors.Background
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Load Feed", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onBrowseRepos,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, ScoldColors.Border),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ScoldColors.TextPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Extension, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Repos", fontWeight = FontWeight.SemiBold)
                        }
                    }
                } else {
                    Button(
                        onClick = onBrowseRepos,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ScoldColors.TextPrimary,
                            contentColor = ScoldColors.Background
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Extension, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Browse All Repositories", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onAddOfficialRepo,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, ScoldColors.Border),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ScoldColors.TextPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Text("Quick Add Official CS3 Repo", fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Popular shortcuts",
                        style = MaterialTheme.typography.labelSmall,
                        color = ScoldColors.TextMuted
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("phisher", "csx", "cnc", "mega").forEach { code ->
                            Surface(
                                shape = CircleShape,
                                color = ScoldColors.SurfaceElevated,
                                border = BorderStroke(0.7.dp, ScoldColors.Border),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onAddRepoShortcut(code, false) }
                            ) {
                                Text(
                                    text = "+ $code",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ScoldColors.TextPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
