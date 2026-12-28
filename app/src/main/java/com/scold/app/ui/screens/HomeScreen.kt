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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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

private val SourceAvatarColors = listOf(
    Color(0xFF38BDF8),
    Color(0xFF8B5CF6),
    Color(0xFF10B981),
    Color(0xFFF59E0B),
    Color(0xFFFB7185),
    Color(0xFF06B6D4),
    Color(0xFFEC4899)
)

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
    onResumeContinueWatching: (com.scold.app.data.model.ContinueWatchingItem) -> Unit
) {
    val visibleCats = remember(state.settings.visibleCategories) {
        val base = state.settings.visibleCategories.filter { it in listOf("Movies", "Series", "Anime", "Live") }
        listOf("All") + base.ifEmpty { listOf("Movies", "Series", "Anime", "Live") }
    }
    var providerMenuExpanded by remember { mutableStateOf(false) }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var localSort by remember(state.settings.homeContentSort) { mutableStateOf(state.settings.homeContentSort) }

    androidx.activity.compose.BackHandler(enabled = providerMenuExpanded || sortMenuExpanded) {
        providerMenuExpanded = false
        sortMenuExpanded = false
    }

    val myListIds = remember(state.myList) { state.myList.map { it.id }.toSet() }
    val listState = rememberLazyListState()
    val headerSolid by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 36
        }
    }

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

    val topHeaderBrush = remember(ScoldColors.Background, headerSolid, heroSlides.isEmpty()) {
        if (headerSolid || heroSlides.isEmpty()) {
            Brush.verticalGradient(
                listOf(
                    ScoldColors.Background.copy(alpha = 0.96f),
                    ScoldColors.Background.copy(alpha = 0.90f)
                )
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    ScoldColors.Background.copy(alpha = 0.84f),
                    Color.Transparent
                )
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScoldColors.Background)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 122.dp),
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
                            items(visibleCats, key = { it }, contentType = { "cat_chip" }) { category ->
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

                        // Compact glass Sort pill
                        Box(modifier = Modifier.padding(end = 16.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = if (localSort != "Default") ScoldColors.CrimsonSoft else ScoldColors.SurfaceElevated,
                                border = BorderStroke(
                                    0.8.dp,
                                    if (localSort != "Default") ScoldColors.Crimson.copy(alpha = 0.7f) else ScoldColors.GlassEdgeBrush.let { ScoldColors.GlassBorder }
                                ),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { sortMenuExpanded = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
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
                            items(
                                items = state.continueWatching,
                                key = { it.id },
                                contentType = { "cw_card" }
                            ) { item ->
                                ContinueWatchingCard(
                                    item = item,
                                    onResumeClick = { onResumeContinueWatching(item) },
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
                            items(
                                items = state.myList.take(15),
                                key = { "fav_${it.id}" },
                                contentType = { "fav_card" }
                            ) { item ->
                                MediaPosterCard(
                                    item = item,
                                    width = 122.dp,
                                    showRatingBadge = state.settings.showRatingBadges,
                                    showProviderBadge = state.settings.showProviderBadges,
                                    imageSizePx = 380,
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
                        shape = RoundedCornerShape(18.dp),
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

        // Scroll-aware frosted obsidian header bar (never overlaps unreadable content)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(topHeaderBrush)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ScoldBrandMark(
                    textColor = if (heroSlides.isNotEmpty() && !headerSolid) Color.White else ScoldColors.TextPrimary
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (state.activeProviders.isNotEmpty()) {
                        Surface(
                            shape = CircleShape,
                            color = if (state.selectedHomeProvider != "All") {
                                ScoldColors.CrimsonSoft
                            } else {
                                Color(0xB811141E)
                            },
                            border = BorderStroke(
                                0.85.dp,
                                if (state.selectedHomeProvider != "All") {
                                    ScoldColors.Crimson.copy(alpha = 0.65f)
                                } else {
                                    Color.White.copy(alpha = 0.18f)
                                }
                            ),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { providerMenuExpanded = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (state.selectedHomeProvider != "All") ScoldColors.CrimsonBright
                                            else ScoldColors.Success
                                        )
                                )
                                Text(
                                    text = state.selectedHomeProvider,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 1.dp)
                                )
                                Icon(
                                    Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Switch source",
                                    tint = Color.White.copy(alpha = 0.8f),
                                    modifier = Modifier.size(15.dp)
                                )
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
            if (headerSolid || heroSlides.isEmpty()) {
                HorizontalDivider(color = Color.White.copy(alpha = 0.06f), thickness = 0.6.dp)
            }
        }

        // Premium Frosted Glass Rounded Source Switcher Modal
        AnimatedVisibility(
            visible = providerMenuExpanded,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(120))
        ) {
            GlassPickerBackdrop(onDismiss = { providerMenuExpanded = false }) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color(0xF00E121B),
                    border = BorderStroke(1.dp, ScoldColors.GlassEdgeBrush),
                    shadowElevation = 24.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp)
                        .animateEnterExit(
                            enter = scaleIn(tween(170), initialScale = 0.94f),
                            exit = scaleOut(tween(120), targetScale = 0.95f)
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {}
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Switch Source",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "${state.activeProviders.size} active extension${if (state.activeProviders.size == 1) "" else "s"}",
                                    fontSize = 12.sp,
                                    color = ScoldColors.TextSecondary
                                )
                            }
                            GlassCircleButton(
                                icon = Icons.Rounded.Close,
                                contentDescription = "Close",
                                onClick = { providerMenuExpanded = false },
                                size = 32.dp,
                                iconSize = 16.dp,
                                containerColor = Color.White.copy(alpha = 0.08f)
                            )
                        }

                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 360.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GlassSourceOptionRow(
                                label = "All Providers",
                                subtitle = "Combined feed from all active sources",
                                isSelected = state.selectedHomeProvider == "All",
                                accentColor = ScoldColors.Crimson,
                                isAllIcon = true,
                                onClick = {
                                    providerMenuExpanded = false
                                    onSelectProvider("All")
                                }
                            )
                            state.activeProviders.forEachIndexed { idx, name ->
                                val avatarColor = SourceAvatarColors[idx % SourceAvatarColors.size]
                                val sectionCount = state.homeSections.count {
                                    it.providerName.equals(name, ignoreCase = true)
                                }
                                GlassSourceOptionRow(
                                    label = name,
                                    subtitle = if (sectionCount > 0) "$sectionCount rail${if (sectionCount == 1) "" else "s"} loaded" else "Tap to load catalog",
                                    isSelected = state.selectedHomeProvider.equals(name, ignoreCase = true),
                                    accentColor = avatarColor,
                                    isAllIcon = false,
                                    onClick = {
                                        providerMenuExpanded = false
                                        onSelectProvider(name)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Matching Frosted Glass Rounded Sort Modal
        AnimatedVisibility(
            visible = sortMenuExpanded,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(120))
        ) {
            GlassPickerBackdrop(onDismiss = { sortMenuExpanded = false }) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color(0xF00E121B),
                    border = BorderStroke(1.dp, ScoldColors.GlassEdgeBrush),
                    shadowElevation = 22.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp)
                        .animateEnterExit(
                            enter = scaleIn(tween(160), initialScale = 0.94f),
                            exit = scaleOut(tween(110), targetScale = 0.95f)
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {}
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Sort Rails",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            GlassCircleButton(
                                icon = Icons.Rounded.Close,
                                contentDescription = "Close",
                                onClick = { sortMenuExpanded = false },
                                size = 30.dp,
                                iconSize = 15.dp,
                                containerColor = Color.White.copy(alpha = 0.08f)
                            )
                        }
                        listOf(
                            "Default" to "Original provider order",
                            "Rating" to "Highest rated first",
                            "Title" to "Alphabetical A–Z",
                            "Year" to "Newest releases first"
                        ).forEach { (option, desc) ->
                            val selected = localSort == option
                            Surface(
                                shape = CircleShape,
                                color = if (selected) ScoldColors.CrimsonSoft else Color.White.copy(alpha = 0.05f),
                                border = BorderStroke(
                                    0.8.dp,
                                    if (selected) ScoldColors.Crimson.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.09f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(CircleShape)
                                    .clickable {
                                        localSort = option
                                        sortMenuExpanded = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = option,
                                            fontSize = 13.5.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) Color.White else ScoldColors.TextPrimary
                                        )
                                        Text(
                                            text = desc,
                                            fontSize = 11.sp,
                                            color = ScoldColors.TextSecondary
                                        )
                                    }
                                    if (selected) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(ScoldColors.Crimson),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = Color(0xFF07080B),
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
}

@Composable
private fun GlassPickerBackdrop(
    onDismiss: () -> Unit,
    content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x99040508))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center,
        content = content
    )
}

@Composable
private fun GlassSourceOptionRow(
    label: String,
    subtitle: String,
    isSelected: Boolean,
    accentColor: Color,
    isAllIcon: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) accentColor.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.05f),
        border = BorderStroke(
            0.9.dp,
            if (isSelected) accentColor.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.09f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                if (isAllIcon) {
                    Icon(
                        Icons.Rounded.GridView,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(19.dp)
                    )
                } else {
                    Text(
                        text = label.take(2).uppercase(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accentColor
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = ScoldColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(accentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = "Selected",
                        tint = Color(0xFF07080B),
                        modifier = Modifier.size(15.dp)
                    )
                }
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
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(top = 82.dp, bottom = 24.dp),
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
