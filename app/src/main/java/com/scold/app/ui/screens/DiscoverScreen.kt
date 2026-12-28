package com.scold.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.MediaItem
import com.scold.app.data.tmdb.TmdbGenre
import com.scold.app.data.tmdb.TmdbItem
import com.scold.app.data.tmdb.TmdbSection
import com.scold.app.ui.components.GlassCircleButton
import com.scold.app.ui.components.LiquidGlassPanel
import com.scold.app.ui.components.LiquidGlassPill
import com.scold.app.ui.components.LiquidModalBackdrop
import com.scold.app.ui.components.ScoldImage
import com.scold.app.ui.components.ShimmerBox
import com.scold.app.ui.components.liquidClickable
import com.scold.app.ui.state.ScoldUiState
import com.scold.app.ui.theme.ScoldColors

private val TmdbGreen = Color(0xFF01B4E4)
private val TmdbAccent = Color(0xFF90CEA1)

/**
 * Discover hub reachable from the Compass icon in the bottom navigation dock.
 * Integrates The Movie Database (TMDB) exclusively here alongside extension-backed
 * Movies, TV Series, Anime, and Live TV tabs — with zero header overlap.
 */
@Composable
fun DiscoverScreen(
    state: ScoldUiState,
    initialTab: Int = 0,
    onItemClick: (MediaItem) -> Unit,
    onToggleMyList: (MediaItem) -> Unit,
    onRefresh: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToRepos: () -> Unit,
    onLoadTmdb: (force: Boolean) -> Unit,
    onSaveTmdbKey: (String) -> Unit,
    onSelectTmdbGenre: (Int?) -> Unit,
    onSearchFromTmdb: (String) -> Unit
) {
    val tabLabels = remember { listOf("TMDB", "Movies", "Series", "Anime", "Live TV") }
    val categoryKeys = remember { listOf("", "Movies", "Series", "Anime", "Live") }
    var selectedIdx by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, tabLabels.lastIndex)) }
    var showKeyDialog by remember { mutableStateOf(false) }
    var selectedTmdbItem by remember { mutableStateOf<TmdbItem?>(null) }

    val hasTmdbKey = state.settings.tmdbApiKey.isNotBlank()

    LaunchedEffect(selectedIdx, hasTmdbKey) {
        if (selectedIdx == 0 && hasTmdbKey && state.tmdbSections.isEmpty() && !state.isLoadingTmdb && state.tmdbError == null) {
            onLoadTmdb(false)
        }
    }

    if (showKeyDialog) {
        TmdbApiKeyDialog(
            currentKey = state.settings.tmdbApiKey,
            onDismiss = { showKeyDialog = false },
            onSave = { newKey ->
                onSaveTmdbKey(newKey)
                showKeyDialog = false
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Single clean integrated header (no overlap with child screens)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Discover",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.6).sp
                        ),
                        color = ScoldColors.TextPrimary
                    )
                    Text(
                        text = if (selectedIdx == 0) {
                            if (hasTmdbKey) "Powered by TMDB" else "Connect TMDB or browse sources"
                        } else {
                            "${tabLabels[selectedIdx]} from your sources"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = ScoldColors.TextSecondary
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (selectedIdx == 0) {
                        LiquidGlassPill(
                            selected = hasTmdbKey,
                            accentColor = TmdbGreen,
                            onClick = { showKeyDialog = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Key,
                                    contentDescription = "TMDB API Key",
                                    tint = if (hasTmdbKey) TmdbGreen else ScoldColors.TextSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (hasTmdbKey) "Key" else "Set Key",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (hasTmdbKey) TmdbGreen else ScoldColors.TextPrimary
                                )
                            }
                        }
                    }
                    GlassCircleButton(
                        icon = Icons.Rounded.Refresh,
                        contentDescription = "Refresh",
                        onClick = {
                            if (selectedIdx == 0) {
                                if (hasTmdbKey) onLoadTmdb(true) else showKeyDialog = true
                            } else {
                                onRefresh()
                            }
                        },
                        size = 38.dp,
                        iconSize = 18.dp,
                        tint = ScoldColors.TextPrimary,
                        containerColor = ScoldColors.GlassFillElevated
                    )
                    GlassCircleButton(
                        icon = Icons.Rounded.Search,
                        contentDescription = "Search",
                        onClick = onNavigateToSearch,
                        size = 38.dp,
                        iconSize = 18.dp,
                        tint = ScoldColors.TextPrimary,
                        containerColor = ScoldColors.GlassFillElevated
                    )
                }
            }

            // Sleek horizontal tab bar
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tabLabels.size) { idx ->
                    val selected = idx == selectedIdx
                    val isTmdbTab = idx == 0
                    LiquidGlassPill(
                        selected = selected,
                        accentColor = if (isTmdbTab) TmdbGreen else ScoldColors.Crimson,
                        onClick = { selectedIdx = idx }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isTmdbTab) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) TmdbAccent else TmdbGreen)
                                )
                            }
                            Text(
                                text = tabLabels[idx],
                                fontSize = 12.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = when {
                                    selected && ScoldColors.surfaceStyle == "Solid" -> Color.White
                                    selected -> ScoldColors.TextPrimary
                                    else -> ScoldColors.TextSecondary
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Main body
            AnimatedContent(
                targetState = selectedIdx,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                label = "discover_content_switch",
                modifier = Modifier.weight(1f)
            ) { idx ->
                if (idx == 0) {
                    TmdbDiscoverTab(
                        state = state,
                        onConfigureKey = { showKeyDialog = true },
                        onRetry = { onLoadTmdb(true) },
                        onSelectGenre = onSelectTmdbGenre,
                        onItemClick = { selectedTmdbItem = it },
                        onSearchTitle = onSearchFromTmdb
                    )
                } else {
                    CategoryBrowseScreen(
                        category = categoryKeys[idx],
                        state = state,
                        onItemClick = onItemClick,
                        onToggleMyList = onToggleMyList,
                        onRefresh = onRefresh,
                        onNavigateToSearch = onNavigateToSearch,
                        onNavigateToRepos = onNavigateToRepos,
                        embedded = true
                    )
                }
            }
        }

        // TMDB Detail Sheet Modal
        AnimatedVisibility(
            visible = selectedTmdbItem != null,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(120))
        ) {
            selectedTmdbItem?.let { item ->
                TmdbDetailModal(
                    item = item,
                    genres = state.tmdbGenres,
                    onDismiss = { selectedTmdbItem = null },
                    onSearchInSources = {
                        selectedTmdbItem = null
                        onSearchFromTmdb(item.title)
                    }
                )
            }
        }
    }
}

@Composable
private fun TmdbDiscoverTab(
    state: ScoldUiState,
    onConfigureKey: () -> Unit,
    onRetry: () -> Unit,
    onSelectGenre: (Int?) -> Unit,
    onItemClick: (TmdbItem) -> Unit,
    onSearchTitle: (String) -> Unit
) {
    val context = LocalContext.current
    val hasKey = state.settings.tmdbApiKey.isNotBlank()

    if (!hasKey) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LiquidGlassPanel(
                shape = RoundedCornerShape(26.dp),
                cornerRadiusForSheen = 26.dp,
                elevated = true,
                accentTinted = true,
                accentColor = TmdbGreen,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.linearGradient(listOf(TmdbGreen, TmdbAccent))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            tint = Color(0xFF04222D),
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Text(
                        text = "The Movie Database",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = ScoldColors.TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Connect your free TMDB v3 API key to explore trending movies, TV shows, anime, ratings, and genre collections — then search any title across your installed sources.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ScoldColors.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = onConfigureKey,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TmdbGreen,
                            contentColor = Color(0xFF031822)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Enter TMDB API Key", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse("https://www.themoviedb.org/settings/api"))
                                )
                            }
                        },
                        shape = CircleShape,
                        border = BorderStroke(1.dp, ScoldColors.Border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            tint = ScoldColors.TextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Get Free API Key", color = ScoldColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            LiquidGlassPanel(
                shape = RoundedCornerShape(22.dp),
                cornerRadiusForSheen = 22.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Quick setup",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = ScoldColors.TextPrimary
                    )
                    Text(
                        "1. Sign in at themoviedb.org and open Settings → API.\n2. Copy your API Key (v3 auth) — not the Read Access Token.\n3. Tap \"Enter TMDB API Key\" above. Your key is stored locally on your device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ScoldColors.TextSecondary,
                        lineHeight = 19.sp
                    )
                    Text(
                        "Tip: The Movies, Series, Anime, and Live TV tabs above work immediately using your installed extensions.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TmdbGreen
                    )
                }
            }
            Spacer(Modifier.height(110.dp))
        }
        return
    }

    val spotlight = remember(state.tmdbSections) {
        state.tmdbSections.firstOrNull()?.items?.firstOrNull { !it.backdropUrl.isNullOrBlank() || !it.posterUrl.isNullOrBlank() }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 8.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        if (state.isLoadingTmdb && state.tmdbSections.isEmpty()) {
            item(key = "tmdb_shimmer_hero") {
                ShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(230.dp)
                        .clip(RoundedCornerShape(24.dp))
                )
            }
            items(2) { rowIdx ->
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ShimmerBox(
                        modifier = Modifier
                            .width(150.dp)
                            .height(18.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        repeat(3) {
                            ShimmerBox(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(2f / 3f)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                        }
                    }
                }
            }
            return@LazyColumn
        }

        if (state.tmdbError != null && state.tmdbSections.isEmpty()) {
            item(key = "tmdb_error") {
                LiquidGlassPanel(
                    shape = RoundedCornerShape(24.dp),
                    cornerRadiusForSheen = 24.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = ScoldColors.Warning,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            "Could not load TMDB",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = ScoldColors.TextPrimary
                        )
                        Text(
                            state.tmdbError,
                            style = MaterialTheme.typography.bodySmall,
                            color = ScoldColors.TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onRetry,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = TmdbGreen,
                                    contentColor = Color(0xFF031822)
                                )
                            ) {
                                Text("Retry", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onConfigureKey,
                                shape = CircleShape,
                                border = BorderStroke(1.dp, ScoldColors.Border)
                            ) {
                                Text("Update Key", color = ScoldColors.TextPrimary)
                            }
                        }
                    }
                }
            }
            return@LazyColumn
        }

        // Spotlight Banner
        if (spotlight != null && state.selectedTmdbGenreId == null) {
            item(key = "tmdb_spotlight") {
                TmdbSpotlightCard(
                    item = spotlight,
                    onClick = { onItemClick(spotlight) },
                    onSearchClick = { onSearchTitle(spotlight.title) }
                )
            }
        }

        // Genre filter chips
        if (state.tmdbGenres.isNotEmpty()) {
            item(key = "tmdb_genres") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "genre_all") {
                        val selected = state.selectedTmdbGenreId == null
                        LiquidGlassPill(
                            selected = selected,
                            accentColor = TmdbGreen,
                            onClick = { onSelectGenre(null) }
                        ) {
                            Text(
                                "All",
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
                    items(state.tmdbGenres, key = { it.id }) { genre ->
                        val selected = state.selectedTmdbGenreId == genre.id
                        LiquidGlassPill(
                            selected = selected,
                            accentColor = TmdbGreen,
                            onClick = { onSelectGenre(genre.id) }
                        ) {
                            Text(
                                genre.name,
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
        }

        // Genre Grid Mode vs Full Catalog Rails
        if (state.selectedTmdbGenreId != null) {
            val activeGenreName = state.tmdbGenres.firstOrNull { it.id == state.selectedTmdbGenreId }?.name ?: "Genre"
            item(key = "tmdb_genre_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        activeGenreName,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = ScoldColors.TextPrimary
                    )
                    if (state.isLoadingTmdb) {
                        CircularProgressIndicator(
                            color = TmdbGreen,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (state.tmdbError != null && state.tmdbGenreItems.isEmpty() && !state.isLoadingTmdb) {
                item(key = "tmdb_genre_err") {
                    Text(
                        state.tmdbError,
                        color = ScoldColors.Warning,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            } else {
                val cols = state.settings.posterGridColumns.coerceIn(2, 4)
                val rows = state.tmdbGenreItems.chunked(cols)
                items(rows, key = { r -> r.joinToString("|") { "${it.mediaType}_${it.id}" } }) { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { item ->
                            TmdbPosterCard(
                                item = item,
                                onClick = { onItemClick(item) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(cols - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        } else {
            items(state.tmdbSections, key = { it.title }) { section ->
                TmdbSectionRow(section = section, onItemClick = onItemClick)
            }
        }

        // Required subtle TMDB attribution footer
        item(key = "tmdb_attribution") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(TmdbGreen, TmdbAccent)))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text("TMDB", color = Color(0xFF031822), fontSize = 9.5.sp, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    "Metadata & artwork provided by The Movie Database",
                    fontSize = 11.sp,
                    color = ScoldColors.TextMuted
                )
            }
        }
    }
}

@Composable
private fun TmdbSpotlightCard(
    item: TmdbItem,
    onClick: () -> Unit,
    onSearchClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(236.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(0.9.dp, ScoldColors.Border, RoundedCornerShape(24.dp))
            .liquidClickable(pressedScale = 0.98f, haptic = true, onClick = onClick)
    ) {
        ScoldImage(
            url = item.backdropUrl ?: item.posterUrl,
            contentDescription = item.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            sizePx = 900
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x1805070C),
                            Color(0x9905070C),
                            Color(0xEC05070C)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(TmdbGreen.copy(alpha = 0.92f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        if (item.mediaType == "tv") "SERIES" else "MOVIE",
                        color = Color(0xFF031822),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                item.year?.let {
                    Text(it.toString(), color = Color.White.copy(alpha = 0.85f), fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                }
                item.rating?.let { r ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = ScoldColors.Gold, modifier = Modifier.size(12.dp))
                        Text(r, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Text(
                item.title,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (item.overview.isNotBlank()) {
                Text(
                    item.overview,
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White)
                        .liquidClickable(pressedScale = 0.94f, haptic = true, onClick = onSearchClick)
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = Color(0xFF05070C), modifier = Modifier.size(14.dp))
                        Text("Find Sources", color = Color(0xFF05070C), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f))
                        .border(0.8.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                        .liquidClickable(pressedScale = 0.94f, onClick = onClick)
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text("Details", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun TmdbSectionRow(
    section: TmdbSection,
    onItemClick: (TmdbItem) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .height(16.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(TmdbGreen, TmdbAccent)))
            )
            Text(
                section.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = ScoldColors.TextPrimary
            )
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            items(section.items, key = { "${section.title}_${it.mediaType}_${it.id}" }) { item ->
                TmdbPosterCard(
                    item = item,
                    onClick = { onItemClick(item) },
                    modifier = Modifier.width(122.dp)
                )
            }
        }
    }
}

@Composable
private fun TmdbPosterCard(
    item: TmdbItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.liquidClickable(pressedScale = 0.95f, haptic = true, onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(16.dp))
                .background(ScoldColors.SurfaceElevated)
                .border(0.75.dp, ScoldColors.Border, RoundedCornerShape(16.dp))
        ) {
            ScoldImage(
                url = item.posterUrl,
                contentDescription = item.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                sizePx = 420
            )
            if (item.posterUrl.isNullOrBlank()) {
                Icon(
                    Icons.Rounded.Movie,
                    contentDescription = null,
                    tint = ScoldColors.TextMuted,
                    modifier = Modifier
                        .size(28.dp)
                        .align(Alignment.Center)
                )
            }
            item.rating?.let { r ->
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(Color(0xC2090B10))
                        .padding(horizontal = 6.dp, vertical = 2.5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = ScoldColors.Gold, modifier = Modifier.size(10.dp))
                    Text(r, color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Text(
            item.title,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = ScoldColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        val meta = listOfNotNull(
            item.year?.toString(),
            if (item.mediaType == "tv") "TV" else "Movie"
        ).joinToString(" • ")
        if (meta.isNotEmpty()) {
            Text(
                meta,
                fontSize = 10.5.sp,
                color = ScoldColors.TextMuted,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TmdbDetailModal(
    item: TmdbItem,
    genres: List<TmdbGenre>,
    onDismiss: () -> Unit,
    onSearchInSources: () -> Unit
) {
    val genreNames = remember(item.genreIds, genres) {
        val map = genres.associateBy { it.id }
        item.genreIds.mapNotNull { map[it]?.name }.take(5)
    }

    LiquidModalBackdrop(onDismiss = onDismiss) {
        LiquidGlassPanel(
            elevated = true,
            shape = RoundedCornerShape(28.dp),
            cornerRadiusForSheen = 28.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .heightIn(max = 580.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {}
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                ) {
                    ScoldImage(
                        url = item.backdropUrl ?: item.posterUrl,
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        sizePx = 900
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(listOf(Color(0x22000000), Color(0xCC07090E)))
                            )
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                    ) {
                        GlassCircleButton(
                            icon = Icons.Rounded.Close,
                            contentDescription = "Close",
                            onClick = onDismiss,
                            size = 34.dp,
                            iconSize = 18.dp,
                            containerColor = Color(0xAA0C0E14)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(66.dp)
                                .aspectRatio(2f / 3f)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                        ) {
                            ScoldImage(
                                url = item.posterUrl,
                                contentDescription = item.title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                                sizePx = 300
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                item.title,
                                color = Color.White,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    if (item.mediaType == "tv") "TV Series" else "Movie",
                                    color = TmdbAccent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                item.year?.let {
                                    Text("• $it", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                                }
                                item.rating?.let { r ->
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Icon(Icons.Rounded.Star, contentDescription = null, tint = ScoldColors.Gold, modifier = Modifier.size(13.dp))
                                        Text(r, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (genreNames.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            genreNames.forEach { g ->
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(ScoldColors.CrimsonSoft)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(g, fontSize = 11.sp, color = ScoldColors.TextPrimary, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                    Text(
                        text = item.overview.ifBlank { "No overview provided by TMDB." },
                        style = MaterialTheme.typography.bodyMedium,
                        color = ScoldColors.TextSecondary,
                        lineHeight = 20.sp
                    )
                    Button(
                        onClick = onSearchInSources,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TmdbGreen,
                            contentColor = Color(0xFF031822)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Search in My Sources", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun TmdbApiKeyDialog(
    currentKey: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var draft by remember { mutableStateOf(currentKey) }
    val isSolid = ScoldColors.surfaceStyle == "Solid"
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isSolid) {
            if (ScoldColors.isLightMode) Color.White else Color(0xFF14171E)
        } else {
            if (ScoldColors.isLightMode) Color(0xF5F8FAFD) else Color(0xF0101624)
        },
        shape = RoundedCornerShape(26.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Key, contentDescription = null, tint = TmdbGreen, modifier = Modifier.size(20.dp))
                Text("TMDB API Key", color = ScoldColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Enter your personal TMDB v3 API key (used only in Discover). Stored locally on this device.",
                    color = ScoldColors.TextSecondary,
                    fontSize = 12.5.sp,
                    lineHeight = 17.sp
                )
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Paste v3 API key…", color = ScoldColors.TextMuted, fontSize = 13.sp) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TmdbGreen,
                        unfocusedBorderColor = ScoldColors.Border,
                        focusedTextColor = ScoldColors.TextPrimary,
                        unfocusedTextColor = ScoldColors.TextPrimary,
                        cursorColor = TmdbGreen
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(draft) },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = TmdbGreen, contentColor = Color(0xFF031822))
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (currentKey.isNotBlank()) {
                    TextButton(onClick = { onSave("") }) {
                        Text("Clear", color = ScoldColors.Danger, fontSize = 12.5.sp)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = ScoldColors.TextSecondary, fontSize = 12.5.sp)
                }
            }
        }
    )
}
