package com.scold.app.ui.screens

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.MediaItem
import com.scold.app.ui.components.MediaPosterCard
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
            .background(ScoldColors.Background)
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Text("Search", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onQueryChange,
            placeholder = { Text("Search movies, series, anime…", color = ScoldColors.TextMuted, fontSize = 14.sp) },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = ScoldColors.TextSecondary)
            },
            trailingIcon = {
                if (state.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = ScoldColors.TextSecondary)
                    }
                }
            },
            singleLine = true,
            shape = CircleShape,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSubmitSearch() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = ScoldColors.SurfaceElevated,
                unfocusedContainerColor = ScoldColors.Surface,
                focusedBorderColor = ScoldColors.GlassBorderStrong,
                unfocusedBorderColor = ScoldColors.GlassBorder,
                focusedTextColor = ScoldColors.TextPrimary,
                unfocusedTextColor = ScoldColors.TextPrimary,
                cursorColor = ScoldColors.Crimson
            ),
            modifier = Modifier.fillMaxWidth()
        )

        if (providers.size > 1) {
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(providers, key = { it }, contentType = { "search_provider" }) { provider ->
                    val selected = provider == state.searchProviderFilter
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectProvider(provider) },
                        label = {
                            Text(
                                provider,
                                fontSize = 11.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ScoldColors.TextPrimary,
                            selectedLabelColor = ScoldColors.Background,
                            containerColor = ScoldColors.SurfaceElevated,
                            labelColor = ScoldColors.TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = ScoldColors.Border,
                            selectedBorderColor = ScoldColors.TextPrimary
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        when {
            state.activeProviders.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Install at least one CloudStream extension in the Repos tab to search across catalogs.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            }

            state.isSearching -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ScoldColors.Crimson, strokeWidth = 2.5.dp)
                }
            }

            state.searchResults.isNotEmpty() -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(state.settings.posterGridColumns.coerceIn(2, 4)),
                    contentPadding = PaddingValues(bottom = 122.dp),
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
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No results found for \"${state.searchQuery}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }

            else -> {
                if (state.recentSearches.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Recent Searches", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = onClearRecent) {
                            Text("Clear", color = ScoldColors.CrimsonBright, fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        state.recentSearches.forEach { term ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ScoldColors.Surface,
                                border = androidx.compose.foundation.BorderStroke(0.6.dp, ScoldColors.Border),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onQueryChange(term)
                                        onSubmitSearch()
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = ScoldColors.TextMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(term, style = MaterialTheme.typography.bodyMedium, color = ScoldColors.TextPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
