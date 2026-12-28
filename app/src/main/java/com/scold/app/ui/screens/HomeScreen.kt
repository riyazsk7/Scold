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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.MediaItem
import com.scold.app.data.model.ScoldSettings
import com.scold.app.ui.components.ContinueWatchingCard
import com.scold.app.ui.components.HeroBanner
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
    onAddOfficialRepo: () -> Unit,
    onRemoveContinueWatching: (String) -> Unit,
    onResumeContinueWatching: (String, String) -> Unit
) {
    val categories = listOf("All", "Movies", "Series", "Anime", "Live")
    var providerMenuExpanded by remember { mutableStateOf(false) }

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

    Box(modifier = Modifier.fillMaxSize().background(ScoldColors.Background)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item(key = "hero_or_onboarding") {
                if (state.heroItem != null) {
                    HeroBanner(
                        item = state.heroItem,
                        inMyList = state.myList.any { it.id == state.heroItem.id },
                        onPlayClick = { onHeroPlay(state.heroItem) },
                        onMyListClick = { onToggleMyList(state.heroItem) },
                        onInfoClick = { onItemClick(state.heroItem) }
                    )
                } else {
                    HomeOnboardingHero(
                        hasInstalledPlugins = state.activeProviders.isNotEmpty(),
                        isLoading = state.isLoadingHome,
                        onBrowseRepos = onNavigateToRepos,
                        onAddOfficialRepo = { onAddOfficialRepo() },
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
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectCategory(category) },
                                label = {
                                    Text(
                                        category,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 12.sp
                                    )
                                },
                                shape = CircleShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color.White,
                                    selectedLabelColor = Color.Black,
                                    containerColor = ScoldColors.SurfaceElevated,
                                    labelColor = ScoldColors.TextPrimary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = ScoldColors.Border,
                                    selectedBorderColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            if (state.continueWatching.isNotEmpty()) {
                item(key = "continue_watching") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Continue Watching",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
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

            if (state.isLoadingHome && filteredSections.isEmpty()) {
                item(key = "loading_indicator") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = ScoldColors.Crimson)
                            Text("Loading catalogs from extensions…", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            items(
                items = filteredSections,
                key = { "${it.providerName}_${it.title}_${it.items.size}" }
            ) { section ->
                SectionRow(section = section, onItemClick = onItemClick)
            }
        }

        // Translucent top overlay header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xDD0A0A0D), Color(0x000A0A0D))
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
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (state.activeProviders.isNotEmpty()) {
                    Box {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xAA1D1D26),
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.2f)),
                            modifier = Modifier.clickable { providerMenuExpanded = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.FilterList,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = state.selectedHomeProvider,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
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
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = Color.White)
                }
                IconButton(onClick = onNavigateToSearch) {
                    Icon(Icons.Rounded.Search, contentDescription = "Search", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun HomeOnboardingHero(
    hasInstalledPlugins: Boolean,
    isLoading: Boolean,
    onBrowseRepos: () -> Unit,
    onAddOfficialRepo: () -> Unit,
    onRefresh: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(440.dp)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF28070B),
                        Color(0xFF14090C),
                        ScoldColors.Background
                    )
                )
            )
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(top = 52.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = ScoldColors.CrimsonSoft,
                border = BorderStroke(1.dp, ScoldColors.Crimson.copy(alpha = 0.6f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.Extension,
                    contentDescription = null,
                    tint = ScoldColors.CrimsonBright,
                    modifier = Modifier
                        .padding(18.dp)
                        .size(40.dp)
                )
            }

            Text(
                text = if (hasInstalledPlugins) "Ready to Stream" else "Welcome to Scold",
                style = MaterialTheme.typography.displaySmall,
                textAlign = TextAlign.Center
            )

            Text(
                text = if (hasInstalledPlugins) {
                    "Your CloudStream extensions are active. Pull fresh catalogs below."
                } else {
                    "A fast, modern streaming player built for all CloudStream repositories and .cs3 extensions."
                },
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            if (isLoading) {
                CircularProgressIndicator(color = ScoldColors.Crimson)
            } else if (hasInstalledPlugins) {
                Button(
                    onClick = onRefresh,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ScoldColors.Crimson),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Load Home Feed", fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = onBrowseRepos,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ScoldColors.Crimson),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.Extension, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Browse All Repositories", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onAddOfficialRepo,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ScoldColors.Border),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Text("Quick Add Official CS3 Repo", fontWeight = FontWeight.SemiBold)
                }

                Text(
                    text = "Tip: Scold supports any repo.json, plugins.json, or cloudstreamrepo:// link.",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
