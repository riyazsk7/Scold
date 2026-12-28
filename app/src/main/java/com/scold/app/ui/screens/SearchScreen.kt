package com.scold.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.MediaItem
import com.scold.app.ui.components.LiquidGlassPanel
import com.scold.app.ui.components.LiquidGlassPill
import com.scold.app.ui.components.MediaPosterCard
import com.scold.app.ui.components.ShimmerBox
import com.scold.app.ui.components.liquidClickable
import com.scold.app.ui.state.ScoldUiState
import com.scold.app.ui.theme.ScoldColors

@Composable
fun SearchScreen(
    state: ScoldUiState,
    onQueryChange: (String) -> Unit,
    onSubmitSearch: () -> Unit,
    onSelectProvider: (String) -> Unit,
    onClearRecent: () -> Unit,
    onItemClick: (MediaItem) -> Unit
) {
    val providers = listOf("All") + state.activeProviders

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Text(
            "Search",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp
            )
        )
        Spacer(Modifier.height(12.dp))

        // Floating Liquid Glass search bar
        LiquidGlassPanel(
            shape = CircleShape,
            cornerRadiusForSheen = 28.dp,
            elevated = true,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        "Movies, series, anime, live…",
                        color = ScoldColors.TextMuted,
                        fontSize = 14.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Rounded.Search,
                        contentDescription = null,
                        tint = ScoldColors.CrimsonBright
                    )
                },
                trailingIcon = {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = state.searchQuery.isNotEmpty(),
                        enter = fadeIn() + scaleIn(),
                        exit = fadeOut() + scaleOut()
                    ) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Clear",
                                tint = ScoldColors.TextSecondary
                            )
                        }
                    }
                },
                singleLine = true,
                shape = CircleShape,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSubmitSearch() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedBorderColor = ScoldColors.Crimson.copy(alpha = 0.55f),
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = ScoldColors.TextPrimary,
                    unfocusedTextColor = ScoldColors.TextPrimary,
                    cursorColor = ScoldColors.Crimson
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (providers.size > 1) {
            Spacer(Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(providers, key = { it }, contentType = { "search_provider" }) { provider ->
                    val selected = provider == state.searchProviderFilter
                    LiquidGlassPill(
                        selected = selected,
                        onClick = { onSelectProvider(provider) }
                    ) {
                        Text(
                            provider,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) ScoldColors.TextPrimary else ScoldColors.TextSecondary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        when {
            state.activeProviders.isEmpty() -> {
                SearchGlassMessage(
                    icon = Icons.Rounded.Search,
                    title = "No sources connected",
                    subtitle = "Install a CloudStream extension from Profile → Sources to search across catalogs."
                )
            }

            state.isSearching -> {
                val cols = state.settings.posterGridColumns.coerceIn(2, 4)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(cols),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 128.dp)
                ) {
                    items(9) {
                        ShimmerBox(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(2f / 3f)
                                .clip(RoundedCornerShape(18.dp))
                        )
                    }
                }
            }

            state.searchResults.isNotEmpty() -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(state.settings.posterGridColumns.coerceIn(2, 4)),
                    contentPadding = PaddingValues(bottom = 128.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(
                        items = state.searchResults,
                        key = { it.id },
                        contentType = { "search_poster" }
                    ) { item ->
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

            state.searchQuery.isNotBlank() && state.searchQuery.length >= 2 -> {
                SearchGlassMessage(
                    icon = Icons.Rounded.SearchOff,
                    title = "No matches found",
                    subtitle = "Nothing matched \"${state.searchQuery}\". Try another keyword or switch provider."
                )
            }

            else -> {
                if (state.recentSearches.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Recent Searches", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        TextButton(onClick = onClearRecent) {
                            Text("Clear", color = ScoldColors.CrimsonBright, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.recentSearches.forEach { term ->
                            LiquidGlassPanel(
                                shape = RoundedCornerShape(18.dp),
                                cornerRadiusForSheen = 18.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .liquidClickable(pressedScale = 0.97f, haptic = true) {
                                        onQueryChange(term)
                                        onSubmitSearch()
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 15.dp, vertical = 13.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = ScoldColors.CrimsonBright,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        term,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ScoldColors.TextPrimary
                                    )
                                }
                            }
                        }
                    }
                } else {
                    SearchGlassMessage(
                        icon = Icons.Rounded.Search,
                        title = "Discover anything",
                        subtitle = "Search movies, TV series, anime, and live channels across all your loaded extensions."
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchGlassMessage(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 24.dp),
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
                        .size(54.dp)
                        .clip(RoundedCornerShape(17.dp))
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
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            }
        }
    }
}
