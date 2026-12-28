package com.scold.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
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
import com.scold.app.ui.components.MediaPosterCard
import com.scold.app.ui.components.ScoldImage
import com.scold.app.ui.components.ShimmerBox
import com.scold.app.ui.components.liquidClickable
import com.scold.app.ui.state.ScoldUiState
import com.scold.app.ui.theme.ScoldColors

/**
 * Premium, clean Search experience across installed extension sources only.
 * Adapts automatically to Liquid Glass, Frosted Glass, and Solid UI surface themes.
 */
@Composable
fun SearchScreen(
    state: ScoldUiState,
    onQueryChange: (String) -> Unit,
    onSubmitSearch: () -> Unit,
    onSelectProvider: (String) -> Unit,
    onRemoveRecent: (String) -> Unit,
    onClearRecent: () -> Unit,
    onItemClick: (MediaItem) -> Unit,
    onNavigateToRepos: () -> Unit = {}
) {
    val providers = remember(state.activeProviders) { listOf("All") + state.activeProviders }
    var isGridView by remember { mutableStateOf(true) }
    var isFieldFocused by remember { mutableStateOf(false) }

    val catalogPreview = remember(state.homeSections) {
        state.homeSections
            .flatMap { it.items }
            .distinctBy { it.id }
            .take(12)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(10.dp))

        // Clean Header Row: Title + Source Count Badge + Grid/List Toggle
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
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.6).sp
                    ),
                    color = ScoldColors.TextPrimary
                )
                if (state.activeProviders.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(ScoldColors.CrimsonSoft)
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${state.activeProviders.size} source${if (state.activeProviders.size == 1) "" else "s"}",
                            color = ScoldColors.CrimsonBright,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            GlassCircleButton(
                icon = if (isGridView) Icons.AutoMirrored.Rounded.ViewList else Icons.Rounded.GridView,
                contentDescription = if (isGridView) "Switch to list view" else "Switch to grid view",
                onClick = { isGridView = !isGridView },
                size = 38.dp,
                iconSize = 19.dp,
                tint = ScoldColors.TextPrimary,
                containerColor = ScoldColors.GlassFillElevated
            )
        }

        Spacer(Modifier.height(14.dp))

        // Premium Floating Search Capsule with Focus Border & Submit Pill
        LiquidGlassPanel(
            shape = CircleShape,
            cornerRadiusForSheen = 28.dp,
            elevated = true,
            accentTinted = isFieldFocused,
            accentColor = ScoldColors.Crimson,
            borderWidth = if (isFieldFocused) 1.25.dp else 0.9.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        "Search movies, series, anime, live…",
                        color = ScoldColors.TextMuted,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Rounded.Search,
                        contentDescription = null,
                        tint = if (isFieldFocused) ScoldColors.CrimsonBright else ScoldColors.TextSecondary,
                        modifier = Modifier.size(21.dp)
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
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Clear",
                                    tint = ScoldColors.TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(ScoldColors.Crimson)
                                    .liquidClickable(pressedScale = 0.9f, haptic = true, onClick = onSubmitSearch),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Search",
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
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

        // Provider Filter Chips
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
                            color = when {
                                selected && ScoldColors.surfaceStyle == "Solid" -> Color.White
                                selected -> ScoldColors.TextPrimary
                                else -> ScoldColors.TextSecondary
                            },
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        when {
            state.activeProviders.isEmpty() -> {
                SearchStateCard(
                    icon = Icons.Rounded.Extension,
                    title = "No sources connected",
                    subtitle = "Install a CloudStream extension from Repositories to search across movies, series, anime, and live TV.",
                    actionLabel = "Open Repositories",
                    onAction = onNavigateToRepos
                )
            }

            state.isSearching -> {
                if (isGridView) {
                    val cols = state.settings.posterGridColumns.coerceIn(2, 4)
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(cols),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(bottom = 128.dp)
                    ) {
                        items(9) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                ShimmerBox(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(2f / 3f)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                                ShimmerBox(
                                    modifier = Modifier
                                        .fillMaxWidth(0.7f)
                                        .height(12.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 128.dp)
                    ) {
                        items(6) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ShimmerBox(
                                    modifier = Modifier
                                        .width(56.dp)
                                        .aspectRatio(2f / 3f)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    ShimmerBox(modifier = Modifier.fillMaxWidth(0.65f).height(14.dp).clip(RoundedCornerShape(4.dp)))
                                    ShimmerBox(modifier = Modifier.fillMaxWidth(0.42f).height(11.dp).clip(RoundedCornerShape(4.dp)))
                                }
                            }
                        }
                    }
                }
            }

            state.searchResults.isNotEmpty() -> {
                // Concise Results Summary Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = buildString {
                            append("${state.searchResults.size} result")
                            if (state.searchResults.size != 1) append("s")
                            if (state.searchQuery.isNotBlank()) append(" for \"${state.searchQuery.trim()}\"")
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = ScoldColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (state.searchProviderFilter != "All") {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(ScoldColors.CrimsonSoft)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                state.searchProviderFilter,
                                fontSize = 10.5.sp,
                                color = ScoldColors.CrimsonBright,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                AnimatedContent(
                    targetState = isGridView,
                    transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(120)) },
                    label = "search_layout_switch",
                    modifier = Modifier.weight(1f)
                ) { grid ->
                    if (grid) {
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
                    } else {
                        LiquidGlassPanel(
                            shape = RoundedCornerShape(22.dp),
                            cornerRadiusForSheen = 22.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            LazyColumn(
                                contentPadding = PaddingValues(bottom = 128.dp)
                            ) {
                                items(
                                    items = state.searchResults,
                                    key = { it.id },
                                    contentType = { "search_row" }
                                ) { item ->
                                    SearchResultRow(
                                        item = item,
                                        showProviderBadge = state.settings.showProviderBadges,
                                        onClick = { onItemClick(item) }
                                    )
                                    HorizontalDivider(
                                        color = ScoldColors.Border.copy(alpha = 0.5f),
                                        modifier = Modifier.padding(start = 82.dp, end = 14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            state.searchQuery.isNotBlank() && state.searchQuery.length >= 2 -> {
                SearchStateCard(
                    icon = Icons.Rounded.SearchOff,
                    title = "No matches found",
                    subtitle = "Nothing matched \"${state.searchQuery.trim()}\". Try a different keyword or switch the source filter above."
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 128.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    if (state.recentSearches.isNotEmpty()) {
                        item(key = "recent_searches_section") {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Recent Searches",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = ScoldColors.TextPrimary
                                    )
                                    TextButton(onClick = onClearRecent) {
                                        Text(
                                            "Clear all",
                                            color = ScoldColors.CrimsonBright,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                LiquidGlassPanel(
                                    shape = RoundedCornerShape(22.dp),
                                    cornerRadiusForSheen = 22.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column {
                                        state.recentSearches.forEachIndexed { index, term ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .liquidClickable(pressedScale = 0.98f, haptic = true) {
                                                        onQueryChange(term)
                                                        onSubmitSearch()
                                                    }
                                                    .padding(start = 15.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(32.dp)
                                                        .clip(CircleShape)
                                                        .background(ScoldColors.CrimsonSoft),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.History,
                                                        contentDescription = null,
                                                        tint = ScoldColors.CrimsonBright,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                                Text(
                                                    term,
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                                    color = ScoldColors.TextPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                IconButton(
                                                    onClick = { onRemoveRecent(term) },
                                                    modifier = Modifier.size(34.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.Close,
                                                        contentDescription = "Remove $term",
                                                        tint = ScoldColors.TextMuted,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                            if (index < state.recentSearches.lastIndex) {
                                                HorizontalDivider(
                                                    color = ScoldColors.Border.copy(alpha = 0.5f),
                                                    modifier = Modifier.padding(start = 59.dp, end = 14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // From Your Catalog (strictly from loaded extension homeSections — no TMDB)
                    if (catalogPreview.isNotEmpty()) {
                        item(key = "catalog_preview_section") {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    "From Your Catalog",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = ScoldColors.TextPrimary
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(catalogPreview, key = { it.id }) { item ->
                                        MediaPosterCard(
                                            item = item,
                                            onClick = { onItemClick(item) },
                                            showProviderBadge = state.settings.showProviderBadges,
                                            showRatingBadge = state.settings.showRatingBadges,
                                            imageSizePx = 320,
                                            modifier = Modifier.width(118.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (state.recentSearches.isEmpty() && catalogPreview.isEmpty()) {
                        item(key = "search_idle_empty") {
                            SearchStateCard(
                                icon = Icons.Rounded.Search,
                                title = "Search your sources",
                                subtitle = "Type a title to search movies, TV series, anime, and live channels across all your active extensions."
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(
    item: MediaItem,
    showProviderBadge: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidClickable(pressedScale = 0.985f, haptic = true, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .width(56.dp)
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(10.dp))
                .background(ScoldColors.SurfaceElevated)
                .border(0.6.dp, ScoldColors.Border, RoundedCornerShape(10.dp))
        ) {
            ScoldImage(
                url = item.posterUrl ?: item.backgroundUrl,
                contentDescription = item.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                sizePx = 220
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                item.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = ScoldColors.TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            val meta = listOfNotNull(
                item.type.takeIf { it.isNotBlank() },
                item.year?.toString(),
                item.quality?.takeIf { it.isNotBlank() }
            ).joinToString(" • ")
            if (meta.isNotEmpty()) {
                Text(
                    meta,
                    fontSize = 11.5.sp,
                    color = ScoldColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (showProviderBadge && item.providerName.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(ScoldColors.CrimsonSoft)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            item.providerName,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ScoldColors.CrimsonBright,
                            maxLines = 1
                        )
                    }
                }
                item.rating?.takeIf { it.isNotBlank() }?.let { r ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = ScoldColors.Gold, modifier = Modifier.size(12.dp))
                        Text(r, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ScoldColors.TextPrimary)
                    }
                }
            }
        }
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = ScoldColors.TextMuted,
            modifier = Modifier.size(20.dp)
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
                            contentColor = Color.White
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
