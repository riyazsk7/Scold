package com.scold.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.HomeSection
import com.scold.app.data.model.MediaItem
import com.scold.app.ui.components.GlassCircleButton
import com.scold.app.ui.components.HeroCarousel
import com.scold.app.ui.components.HomeShimmerPlaceholder
import com.scold.app.ui.components.LiquidGlassPanel
import com.scold.app.ui.components.LiquidGlassPill
import com.scold.app.ui.components.LiquidModalBackdrop
import com.scold.app.ui.components.MediaPosterCard
import com.scold.app.ui.components.SectionRow
import com.scold.app.ui.components.liquidClickable
import com.scold.app.ui.state.ScoldUiState
import com.scold.app.ui.theme.ScoldColors
import com.scold.app.ui.components.liquidStretchable

/**
 * Dedicated iOS 26 Liquid Glass browse screen for Movies, TV Series, Anime, or Live TV,
 * dynamically curated from real loaded CloudStream extension catalogs.
 */
@Composable
fun CategoryBrowseScreen(
    category: String, // "Movies", "Series", "Anime", "Live"
    state: ScoldUiState,
    onItemClick: (MediaItem) -> Unit,
    onToggleMyList: (MediaItem) -> Unit,
    onRefresh: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToRepos: () -> Unit,
    embedded: Boolean = false
) {
    var localSort by remember { mutableStateOf("Default") }
    var selectedGenre by remember(category) { mutableStateOf("All") }
    var sortModalOpen by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val headerSolid by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 30
        }
    }
    val scrollParallax by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex == 0) listState.firstVisibleItemScrollOffset.toFloat() else 0f
        }
    }

    val myListIds = remember(state.myList) { state.myList.map { it.id }.toSet() }

    // Filter real loaded sections to the target category
    val categorySections = remember(state.homeSections, category) {
        state.homeSections.mapNotNull { sec ->
            val secMatches = matchesCategorySectionTitle(sec.title.lowercase(), category)
            val matched = if (secMatches) {
                sec.items
            } else {
                sec.items.filter { matchesCategoryItemType(it.type, category) }
            }
            if (matched.isEmpty()) null else sec.copy(items = matched)
        }
    }

    // All unique items in this category
    val allItems = remember(categorySections) {
        categorySections.flatMap { it.items }.distinctBy { it.id }
    }

    // Dynamic genre/tag chips derived strictly from loaded metadata
    val genreChips = remember(allItems) {
        val counts = mutableMapOf<String, Int>()
        allItems.forEach { item ->
            item.tags.forEach { tag ->
                val clean = tag.trim()
                if (clean.length in 3..18) counts[clean] = (counts[clean] ?: 0) + 1
            }
        }
        val top = counts.entries.sortedByDescending { it.value }.take(8).map { it.key }
        if (top.isEmpty()) emptyList() else listOf("All") + top
    }

    // Apply genre + sort
    val displayedSections = remember(categorySections, selectedGenre, localSort) {
        val genreFiltered = if (selectedGenre == "All") {
            categorySections
        } else {
            categorySections.mapNotNull { sec ->
                val filtered = sec.items.filter { item ->
                    item.tags.any { it.equals(selectedGenre, ignoreCase = true) }
                }
                if (filtered.isEmpty()) null else sec.copy(items = filtered)
            }
        }
        when (localSort) {
            "Rating" -> genreFiltered.map { sec ->
                sec.copy(items = sec.items.sortedByDescending { it.rating?.toDoubleOrNull() ?: 0.0 })
            }
            "Title" -> genreFiltered.map { sec ->
                sec.copy(items = sec.items.sortedBy { it.title.lowercase() })
            }
            "Year" -> genreFiltered.map { sec ->
                sec.copy(items = sec.items.sortedByDescending { it.year ?: 0 })
            }
            else -> genreFiltered
        }
    }

    // Curated Top Rated row when enough rated items exist
    val topRatedRow = remember(allItems, selectedGenre) {
        val base = if (selectedGenre == "All") allItems
        else allItems.filter { it.tags.any { t -> t.equals(selectedGenre, ignoreCase = true) } }
        val rated = base.filter { (it.rating?.toDoubleOrNull() ?: 0.0) >= 6.0 }
            .sortedByDescending { it.rating?.toDoubleOrNull() ?: 0.0 }
            .take(15)
        if (rated.size >= 4) {
            HomeSection(
                title = "Top Rated $category",
                providerName = "Curated",
                items = rated
            )
        } else null
    }

    val heroItems = remember(displayedSections) {
        displayedSections
            .flatMap { it.items }
            .filter { !it.backgroundUrl.isNullOrBlank() || !it.posterUrl.isNullOrBlank() }
            .distinctBy { it.id }
            .take(6)
    }

    val headerTitle = when (category) {
        "Series" -> "TV Series"
        "Live" -> "Live TV"
        else -> category
    }

    val headerBrush = remember(ScoldColors.Background, headerSolid, heroItems.isEmpty()) {
        if (headerSolid || heroItems.isEmpty()) {
            Brush.verticalGradient(
                listOf(
                    ScoldColors.Background.copy(alpha = 0.94f),
                    ScoldColors.Background.copy(alpha = 0.80f)
                )
            )
        } else {
            Brush.verticalGradient(
                listOf(Color(0xB804060B), Color.Transparent)
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            if (heroItems.isNotEmpty()) {
                item(key = "cat_hero_$category", contentType = "hero") {
                    HeroCarousel(
                        items = heroItems,
                        myListIds = myListIds,
                        onPlayClick = onItemClick,
                        onMyListClick = onToggleMyList,
                        onInfoClick = onItemClick,
                        scrollParallaxPx = scrollParallax
                    )
                }
            } else if (!embedded) {
                item(key = "cat_spacer_$category") {
                    Spacer(
                        modifier = Modifier
                            .statusBarsPadding()
                            .height(74.dp)
                    )
                }
            } else {
                item(key = "cat_spacer_embedded_$category") {
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            // Dynamic genre chips + sort pill
            if (allItems.isNotEmpty()) {
                item(key = "cat_filters_$category", contentType = "chips") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (genreChips.isNotEmpty()) {
                            LazyRow(
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(start = 16.dp, end = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(genreChips, key = { it }) { g ->
                                    val selected = g == selectedGenre
                                    LiquidGlassPill(
                                        selected = selected,
                                        onClick = { selectedGenre = g }
                                    ) {
                                        Text(
                                            text = g,
                                            fontSize = 12.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) ScoldColors.TextPrimary else ScoldColors.TextSecondary,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = "${allItems.size} title${if (allItems.size == 1) "" else "s"} available",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 16.dp)
                            )
                        }
                        Box(modifier = Modifier.padding(end = 16.dp)) {
                            LiquidGlassPill(
                                selected = localSort != "Default",
                                onClick = { sortModalOpen = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.Sort,
                                        contentDescription = "Sort",
                                        tint = if (localSort != "Default") ScoldColors.CrimsonBright else ScoldColors.TextSecondary,
                                        modifier = Modifier.size(14.dp).liquidStretchable()
                                    )
                                    Text(
                                        text = if (localSort == "Default") "Sort" else localSort,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (localSort != "Default") ScoldColors.CrimsonBright else ScoldColors.TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (state.isLoadingHome && displayedSections.isEmpty()) {
                item(key = "cat_shimmer") {
                    HomeShimmerPlaceholder()
                }
            } else if (displayedSections.isEmpty()) {
                item(key = "cat_empty") {
                    CategoryEmptyState(
                        category = headerTitle,
                        hasProviders = state.activeProviders.isNotEmpty(),
                        onRefresh = onRefresh,
                        onBrowseRepos = onNavigateToRepos
                    )
                }
            } else {
                if (topRatedRow != null && localSort == "Default") {
                    item(key = "top_rated_$category", contentType = "section_row") {
                        SectionRow(
                            section = topRatedRow,
                            showRatingBadges = state.settings.showRatingBadges,
                            showProviderBadges = state.settings.showProviderBadges,
                            onItemClick = onItemClick
                        )
                    }
                }

                items(
                    items = displayedSections,
                    key = { "cat_${category}_${it.providerName}_${it.title}_${it.items.size}" },
                    contentType = { "section_row" }
                ) { section ->
                    SectionRow(
                        section = section,
                        showRatingBadges = state.settings.showRatingBadges,
                        showProviderBadges = state.settings.showProviderBadges,
                        onItemClick = onItemClick
                    )
                }

                // Responsive All Titles grid for quick browsing
                if (allItems.size >= 6) {
                    item(key = "cat_grid_title_$category") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.5.dp)
                                    .height(17.dp)
                                    .clip(CircleShape)
                                    .background(ScoldColors.AccentBrush)
                            )
                            Text("All $headerTitle", style = MaterialTheme.typography.titleLarge)
                        }
                    }
                    val cols = state.settings.posterGridColumns.coerceIn(2, 4)
                    val chunked = allItems.take(24).chunked(cols)
                    items(
                        items = chunked,
                        key = { row -> row.joinToString("|") { it.id } }
                    ) { rowItems ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { item ->
                                MediaPosterCard(
                                    item = item,
                                    onClick = { onItemClick(item) },
                                    showProviderBadge = state.settings.showProviderBadges,
                                    showRatingBadge = state.settings.showRatingBadges,
                                    imageSizePx = 380,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(cols - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Scroll-aware floating header (suppressed when embedded inside DiscoverScreen)
        if (!embedded) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBrush)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = headerTitle,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp
                        ),
                        color = if (heroItems.isNotEmpty() && !headerSolid) Color.White else ScoldColors.TextPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassCircleButton(
                            icon = Icons.Rounded.Refresh,
                            contentDescription = "Refresh",
                            onClick = onRefresh,
                            size = 38.dp,
                            iconSize = 18.dp,
                            containerColor = if (heroItems.isNotEmpty() && !headerSolid) Color(0x66101521) else Color(0x99151C2A)
                        )
                        GlassCircleButton(
                            icon = Icons.Rounded.Search,
                            contentDescription = "Search",
                            onClick = onNavigateToSearch,
                            size = 38.dp,
                            iconSize = 18.dp,
                            containerColor = if (heroItems.isNotEmpty() && !headerSolid) Color(0x66101521) else Color(0x99151C2A)
                        )
                    }
                }
            }
        }

        // Liquid Glass Sort Modal
        AnimatedVisibility(
            visible = sortModalOpen,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(120))
        ) {
            LiquidModalBackdrop(onDismiss = { sortModalOpen = false }) {
                LiquidGlassPanel(
                    elevated = true,
                    shape = RoundedCornerShape(28.dp),
                    cornerRadiusForSheen = 28.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 30.dp)
                        .animateEnterExit(
                            enter = scaleIn(tween(180), initialScale = 0.92f),
                            exit = scaleOut(tween(120), targetScale = 0.95f)
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {}
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Sort $headerTitle",
                                style = MaterialTheme.typography.titleLarge,
                                color = ScoldColors.TextPrimary
                            )
                            GlassCircleButton(
                                icon = Icons.Rounded.Close,
                                contentDescription = "Close",
                                onClick = { sortModalOpen = false },
                                size = 30.dp,
                                iconSize = 15.dp
                            )
                        }
                        listOf("Default", "Rating", "Title", "Year").forEach { option ->
                            val selected = localSort == option
                            LiquidGlassPill(
                                selected = selected,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    localSort = option
                                    sortModalOpen = false
                                }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        option,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = ScoldColors.TextPrimary,
                                        fontSize = 14.sp
                                    )
                                    if (selected) {
                                        Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = ScoldColors.CrimsonBright,
                                            modifier = Modifier.size(18.dp).liquidStretchable()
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

@Composable
private fun CategoryEmptyState(
    category: String,
    hasProviders: Boolean,
    onRefresh: () -> Unit,
    onBrowseRepos: () -> Unit
) {
    LiquidGlassPanel(
        shape = RoundedCornerShape(28.dp),
        cornerRadiusForSheen = 28.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(ScoldColors.CrimsonSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (category == "TV Series") Icons.Rounded.Tv else Icons.Rounded.Movie,
                    contentDescription = null,
                    tint = ScoldColors.CrimsonBright,
                    modifier = Modifier.size(28.dp).liquidStretchable()
                )
            }
            Text(
                text = if (hasProviders) "No $category in current feed" else "No sources installed",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (hasProviders) {
                    "Try refreshing or install an extension that provides $category catalogs."
                } else {
                    "Connect a CloudStream repository in Profile → Repositories to start browsing $category."
                },
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (hasProviders) {
                    Button(
                        onClick = onRefresh,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ScoldColors.TextPrimary,
                            contentColor = ScoldColors.Background
                        )
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp).liquidStretchable())
                        Spacer(Modifier.width(6.dp))
                        Text("Refresh", fontWeight = FontWeight.Bold)
                    }
                }
                Button(
                    onClick = onBrowseRepos,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ScoldColors.CrimsonSoft,
                        contentColor = ScoldColors.CrimsonBright
                    ),
                    border = BorderStroke(0.8.dp, ScoldColors.Crimson.copy(alpha = 0.55f))
                ) {
                    Icon(Icons.Rounded.Extension, contentDescription = null, modifier = Modifier.size(16.dp).liquidStretchable())
                    Spacer(Modifier.width(6.dp))
                    Text("Repositories", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun matchesCategorySectionTitle(titleLower: String, category: String): Boolean = when (category) {
    "Movies" -> listOf("movie", "film", "cinema", "hollywood", "bollywood", "south").any { it in titleLower }
    "Series" -> listOf("series", "show", "tv", "drama", "season", "web ").any { it in titleLower }
    "Anime" -> listOf("anime", "ova", "donghua", "cartoon", "hentai").any { it in titleLower }
    "Live" -> listOf("live", "iptv", "channel", "sport", "news").any { it in titleLower }
    else -> true
}

private fun matchesCategoryItemType(type: String, category: String): Boolean {
    val t = type.lowercase()
    return when (category) {
        "Movies" -> "movie" in t || "film" in t || "documentary" in t
        "Series" -> "tvseries" in t || "series" in t || "drama" in t || "tv" in t
        "Anime" -> "anime" in t || "ova" in t || "cartoon" in t
        "Live" -> "live" in t
        else -> true
    }
}
