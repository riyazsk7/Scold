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
    val categories = listOf("All", "Movies", "Series", "Anime", "Live")
    var providerMenuExpanded by remember { mutableStateOf(false) }

    val myListIds = remember(state.myList) { state.myList.map { it.id }.toSet() }
    val filteredSections = remember(state.homeSections, state.selectedHomeCategory) {
        if (state.selectedHomeCategory == "All") {
            state.homeSections
        } else {
            state.homeSections.mapNotNull { sec ->
                val items = sec.items.filter { item ->
                    when (state.selectedHomeCategory) {
                        "Movies" -> item.type.contains("Movie", ignoreCase = true)
                        "Series" -> item.type.contains("TvSeries", ignoreCase = true) ||
                            item.type.contains("AsianDrama", ignoreCase = true)
                        "Anime" -> item.type.contains("Anime", ignoreCase = true) ||
                            item.type.contains("OVA", ignoreCase = true)
                        "Live" -> item.type.contains("Live", ignoreCase = true)
                        else -> true
                    }
                }
                if (items.isEmpty()) null else sec.copy(items = items)
            }
        }
    }

    val heroSlides = remember(state.heroItems, state.heroItem) {
        state.heroItems.ifEmpty { listOfNotNull(state.heroItem) }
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
            item(key = "hero_or_onboarding") {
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
                        onBrowseRepos = onNavigateToRepos,
                        onAddOfficialRepo = onAddOfficialRepo,
                        onAddRepoShortcut = onAddRepoShortcut,
                        onRefresh = onRefresh
                    )
                }
            }

            if (state.activeProviders.isNotEmpty()) {
                item(key = "category_chips") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(categories) { category ->
                            val selected = category == state.selectedHomeCategory
                            Surface(
                                shape = CircleShape,
                                color = if (selected) Color.White else ScoldColors.SurfaceElevated,
                                border = BorderStroke(
                                    0.8.dp,
                                    if (selected) Color.White else ScoldColors.GlassBorder
                                ),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onSelectCategory(category) }
                            ) {
                                Text(
                                    text = category,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) Color(0xFF07080B) else ScoldColors.TextSecondary,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (state.continueWatching.isNotEmpty()) {
                item(key = "continue_watching") {
                    Column(modifier = Modifier.fillMaxWidth()) {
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
                                text = "Continue Watching",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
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

            if (state.isLoadingHome && filteredSections.isEmpty()) {
                item(key = "loading_shimmer") {
                    HomeShimmerPlaceholder()
                }
            }

            // Show subtle diagnostic pill if some providers failed while others loaded
            if (state.homeErrors.isNotEmpty() && filteredSections.isNotEmpty()) {
                item(key = "partial_errors") {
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

            if (!state.isLoadingHome && filteredSections.isEmpty() && state.homeSections.isNotEmpty()) {
                item(key = "empty_category") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp, horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No ${state.selectedHomeCategory} titles in current feeds. Switch filter or refresh.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            items(
                items = filteredSections,
                key = { "${it.providerName}_${it.title}_${it.items.size}" }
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
                        listOf(Color(0xD907080B), Color(0x0007080B))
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
                                text = { Text("All Providers", color = Color.White) },
                                onClick = {
                                    providerMenuExpanded = false
                                    onSelectProvider("All")
                                }
                            )
                            state.activeProviders.forEach { name ->
                                DropdownMenuItem(
                                    text = { Text(name, color = Color.White) },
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeOnboardingHero(
    hasInstalledPlugins: Boolean,
    isLoading: Boolean,
    homeErrors: List<ProviderError>,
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
                        Color(0xFF0E1729),
                        Color(0xFF0A0D16),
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
                    homeErrors.isNotEmpty() -> "Your extensions returned an error. Try retrying, switching DNS in Settings, or installing another source."
                    hasInstalledPlugins -> "Tap below to fetch the latest trending movies and shows from your active extensions."
                    else -> "Connect any CloudStream repository to turn Scold into a fast, cinematic streaming hub."
                },
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 6.dp)
            )

            if (homeErrors.isNotEmpty()) {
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

            Spacer(modifier = Modifier.height(6.dp))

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
                            containerColor = Color.White,
                            contentColor = Color(0xFF07080B)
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
                        border = BorderStroke(1.dp, ScoldColors.GlassBorderStrong),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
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
                        containerColor = Color.White,
                        contentColor = Color(0xFF07080B)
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
                    border = BorderStroke(1.dp, ScoldColors.GlassBorderStrong),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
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
                            border = BorderStroke(0.7.dp, ScoldColors.GlassBorder),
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
