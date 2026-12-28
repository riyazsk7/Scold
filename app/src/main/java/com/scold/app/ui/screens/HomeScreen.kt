package com.scold.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.ContinueWatchingItem
import com.scold.app.data.model.MediaItem
import com.scold.app.data.model.ProviderError
import com.scold.app.ui.components.GlassCircleButton
import com.scold.app.ui.components.HomeShimmerPlaceholder
import com.scold.app.ui.components.LiquidGlassPanel
import com.scold.app.ui.components.LiquidModalBackdrop
import com.scold.app.ui.components.ScoldImage
import com.scold.app.ui.components.liquidClickable
import com.scold.app.ui.components.liquidInnerSheen
import com.scold.app.ui.components.rememberReducedMotion
import com.scold.app.ui.state.ScoldUiState
import com.scold.app.ui.theme.ScoldColors
import kotlinx.coroutines.delay

private val SourceAvatarColors = listOf(
    Color(0xFF4DA3FF),
    Color(0xFF8B6CFF),
    Color(0xFF2DD4BF),
    Color(0xFFFBBF24),
    Color(0xFFFF6B81),
    Color(0xFF38BDF8),
    Color(0xFFF472B6)
)

private val CinemaBlack = Color(0xFF050507)

@OptIn(ExperimentalFoundationApi::class)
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
    onNavigateToLibrary: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToDiscover: () -> Unit = {},
    onAddRepoShortcut: (String, Boolean) -> Unit,
    onAddOfficialRepo: () -> Unit,
    onRemoveContinueWatching: (String) -> Unit,
    onResumeContinueWatching: (ContinueWatchingItem) -> Unit
) {
    var providerMenuExpanded by remember { mutableStateOf(false) }
    var pendingRemoveCw by remember { mutableStateOf<ContinueWatchingItem?>(null) }

    BackHandler(enabled = providerMenuExpanded) {
        providerMenuExpanded = false
    }

    pendingRemoveCw?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingRemoveCw = null },
            containerColor = Color(0xF2121318),
            shape = RoundedCornerShape(26.dp),
            title = {
                Text("Remove from Keep watching?", color = Color.White, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "Remove \"${target.title}\" from your Keep watching row?",
                    color = Color(0xFFA1A6B0),
                    fontSize = 13.5.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRemoveContinueWatching(target.id)
                        pendingRemoveCw = null
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = ScoldColors.Danger, contentColor = Color.White)
                ) { Text("Remove", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { pendingRemoveCw = null }) {
                    Text("Cancel", color = Color(0xFFA1A6B0))
                }
            }
        )
    }

    val listState = rememberLazyListState()
    val scrollParallax by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex == 0) listState.firstVisibleItemScrollOffset.toFloat() else 0f
        }
    }

    val heroSlides = remember(state.heroItems, state.heroItem, state.homeSections) {
        val base = state.heroItems.ifEmpty { listOfNotNull(state.heroItem) }
        if (base.isNotEmpty()) base.take(7)
        else state.homeSections
            .flatMap { it.items }
            .filter { !it.backgroundUrl.isNullOrBlank() || !it.posterUrl.isNullOrBlank() }
            .distinctBy { it.id }
            .take(7)
    }

    // Avatar thumbnail in top-right pill: use first continue watching poster, else first hero poster
    val avatarThumbUrl = remember(state.continueWatching, heroSlides) {
        state.continueWatching.firstOrNull()?.posterUrl
            ?: state.continueWatching.firstOrNull()?.backgroundUrl
            ?: heroSlides.firstOrNull()?.posterUrl
    }

    val sourceLabel = remember(state.selectedHomeProvider) {
        if (state.selectedHomeProvider == "All") "ALL SOURCES"
        else state.selectedHomeProvider.uppercase()
    }
    val sourceMonogram = remember(state.selectedHomeProvider) {
        if (state.selectedHomeProvider == "All") "ALL"
        else state.selectedHomeProvider
            .replace(Regex("[^A-Za-z0-9]"), "")
            .take(3)
            .uppercase()
            .ifBlank { "SRC" }
    }

    val bgColor = if (ScoldColors.isLightMode) ScoldColors.Background else CinemaBlack
    val primaryTextColor = if (ScoldColors.isLightMode) ScoldColors.TextPrimary else Color.White
    val secondaryTextColor = if (ScoldColors.isLightMode) ScoldColors.TextSecondary else Color(0xFF9EA4AE)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(26.dp)
        ) {
            // 1. Full-Bleed Edge-to-Edge Cinematic Hero (exact reference layout)
            item(key = "ref_hero", contentType = "hero") {
                if (heroSlides.isNotEmpty()) {
                    ReferenceHeroCarousel(
                        items = heroSlides,
                        scrollParallaxPx = scrollParallax,
                        canvasBg = bgColor,
                        onItemClick = onItemClick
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

            // 2. "Keep watching" — Portrait 2:3 Cards with Inset Progress Bar & 3-line Metadata
            if ((state.settings.showContinueWatching || state.settings.showRecentlyWatched) &&
                state.continueWatching.isNotEmpty()
            ) {
                item(key = "keep_watching", contentType = "kw_row") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        ReferenceSectionHeader(
                            title = "Keep watching",
                            textColor = primaryTextColor,
                            secondaryColor = secondaryTextColor,
                            onViewMore = onNavigateToLibrary
                        )
                        Spacer(Modifier.height(12.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = state.continueWatching,
                                key = { it.id },
                                contentType = { "kw_poster" }
                            ) { item ->
                                ReferenceKeepWatchingCard(
                                    item = item,
                                    primaryText = primaryTextColor,
                                    secondaryText = secondaryTextColor,
                                    onClick = { onResumeContinueWatching(item) },
                                    onLongClick = { pendingRemoveCw = item }
                                )
                            }
                        }
                    }
                }
            }

            // Loading shimmer state
            if (state.isLoadingHome && state.homeSections.isEmpty()) {
                item(key = "loading_shimmer", contentType = "shimmer") {
                    HomeShimmerPlaceholder()
                }
            }

            // Partial provider error banner (only if some loaded and others failed)
            if (state.homeErrors.isNotEmpty() && state.homeSections.isNotEmpty()) {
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
                                color = primaryTextColor,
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

            // 3. "Home" & Provider Portrait Poster Rails with Top-Left Quality Pills (4K / HD)
            items(
                items = state.homeSections,
                key = { "ref_sec_${it.providerName}_${it.title}_${it.items.size}" },
                contentType = { "ref_poster_row" }
            ) { section ->
                val displayTitle = section.title.ifBlank { "Home" }
                Column(modifier = Modifier.fillMaxWidth()) {
                    ReferenceSectionHeader(
                        title = displayTitle,
                        textColor = primaryTextColor,
                        secondaryColor = secondaryTextColor,
                        onViewMore = onNavigateToDiscover
                    )
                    Spacer(Modifier.height(12.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        items(
                            items = section.items,
                            key = { it.id },
                            contentType = { "ref_poster" }
                        ) { item ->
                            ReferencePosterCard(
                                item = item,
                                onClick = { onItemClick(item) }
                            )
                        }
                    }
                }
            }
        }

        // Floating Translucent Top Header (Left Source Pill + Right Profile/Thumb Double-Pill)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val surfaceStyle = ScoldColors.surfaceStyle
            val showTopSheen = surfaceStyle == "Liquid Glass"
            val leftPillFill = when (surfaceStyle) {
                "Solid" -> Brush.verticalGradient(listOf(Color(0xFF1A1816), Color(0xFF1A1816)))
                "Frosted Glass" -> Brush.verticalGradient(listOf(Color(0xDC24201B), Color(0xD41B1815)))
                else -> Brush.verticalGradient(listOf(Color(0x6E2A2218), Color(0x5A16120D)))
            }
            val rightPillFill = when (surfaceStyle) {
                "Solid" -> Brush.verticalGradient(listOf(Color(0xFF1A1816), Color(0xFF1A1816)))
                "Frosted Glass" -> Brush.verticalGradient(listOf(Color(0xDC221F1C), Color(0xD4191715)))
                else -> Brush.verticalGradient(listOf(Color(0x6E24201C), Color(0x58141210)))
            }
            val topPillBorder = when (surfaceStyle) {
                "Solid" -> Brush.verticalGradient(listOf(Color(0xFF2D2B28), Color(0xFF2D2B28)))
                "Frosted Glass" -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.18f), Color.White.copy(alpha = 0.10f)))
                else -> Brush.linearGradient(listOf(Color.White.copy(alpha = 0.36f), Color.White.copy(alpha = 0.12f)))
            }

            // Left floating Source Switcher Pill (exact match to "HD 4K HDHUB v")
            Box(
                modifier = Modifier
                    .height(42.dp)
                    .clip(CircleShape)
                    .background(leftPillFill, CircleShape)
                    .border(0.85.dp, topPillBorder, CircleShape)
                    .let { if (showTopSheen) it.liquidInnerSheen(cornerRadius = 21.dp, topAlpha = 0.16f) else it }
                    .liquidClickable(pressedScale = 0.94f, haptic = true) { providerMenuExpanded = true }
                    .padding(start = 10.dp, end = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = sourceMonogram,
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 11.5.sp,
                        letterSpacing = (-0.6).sp
                    )
                    Text(
                        text = sourceLabel,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                        letterSpacing = 0.3.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Switch source",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Right floating Double-Pill: Profile icon | Rounded Thumbnail (opens Repos)
            Box(
                modifier = Modifier
                    .height(42.dp)
                    .clip(CircleShape)
                    .background(rightPillFill, CircleShape)
                    .border(0.85.dp, topPillBorder, CircleShape)
                    .let { if (showTopSheen) it.liquidInnerSheen(cornerRadius = 21.dp, topAlpha = 0.15f) else it }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 10.dp, end = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .liquidClickable(pressedScale = 0.90f, haptic = true, onClick = onNavigateToProfile),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PersonOutline,
                            contentDescription = "Profile",
                            tint = Color.White.copy(alpha = 0.72f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(18.dp)
                            .background(Color.White.copy(alpha = 0.22f))
                    )
                    Spacer(Modifier.width(7.dp))
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(0.7.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(8.dp))
                            .liquidClickable(pressedScale = 0.90f, haptic = true, onClick = onNavigateToRepos),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!avatarThumbUrl.isNullOrBlank()) {
                            ScoldImage(
                                url = avatarThumbUrl,
                                contentDescription = "Sources",
                                sizePx = 120,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(ScoldColors.AccentBrush),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Extension,
                                    contentDescription = "Sources",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Liquid Glass Source Switcher Modal
        AnimatedVisibility(
            visible = providerMenuExpanded,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(120))
        ) {
            LiquidModalBackdrop(onDismiss = { providerMenuExpanded = false }) {
                LiquidGlassPanel(
                    elevated = true,
                    shape = RoundedCornerShape(30.dp),
                    cornerRadiusForSheen = 30.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp)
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
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Switch Source",
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ScoldColors.TextPrimary
                                )
                                Text(
                                    text = "${state.activeProviders.size} active extension${if (state.activeProviders.size == 1) "" else "s"}",
                                    fontSize = 12.sp,
                                    color = ScoldColors.TextSecondary
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                GlassCircleButton(
                                    icon = Icons.Rounded.Refresh,
                                    contentDescription = "Refresh",
                                    onClick = {
                                        providerMenuExpanded = false
                                        onRefresh()
                                    },
                                    size = 32.dp,
                                    iconSize = 16.dp,
                                    containerColor = Color(0x441B2334)
                                )
                                GlassCircleButton(
                                    icon = Icons.Rounded.Close,
                                    contentDescription = "Close",
                                    onClick = { providerMenuExpanded = false },
                                    size = 32.dp,
                                    iconSize = 16.dp,
                                    containerColor = Color(0x441B2334)
                                )
                            }
                        }

                        HorizontalDivider(color = ScoldColors.Border)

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
    }
}

/**
 * Full-bleed edge-to-edge cinematic Hero matching the reference screenshot:
 * centered bold title, clean single-line middot genres, horizontal dash indicators,
 * and seamless bottom fade directly into deep obsidian black.
 */
@Composable
private fun ReferenceHeroCarousel(
    items: List<MediaItem>,
    scrollParallaxPx: Float,
    canvasBg: Color,
    onItemClick: (MediaItem) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { items.size })
    val reducedMotion = rememberReducedMotion()

    LaunchedEffect(items.size, pagerState.isScrollInProgress, reducedMotion) {
        if (items.size > 1 && !pagerState.isScrollInProgress && !reducedMotion) {
            delay(7500L)
            pagerState.animateScrollToPage((pagerState.currentPage + 1) % items.size)
        }
    }

    val topScrim = remember {
        Brush.verticalGradient(
            listOf(Color(0x88000000), Color.Transparent)
        )
    }
    val bottomScrim = remember(canvasBg) {
        Brush.verticalGradient(
            0.0f to Color.Transparent,
            0.35f to Color(0x44050507),
            0.72f to Color(0xCC050507),
            1.0f to canvasBg
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(455.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            key = { items[it].id },
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val item = items[page]
            val subtitleText = remember(item.tags, item.type, item.year) {
                if (item.tags.isNotEmpty()) {
                    item.tags.take(3).joinToString("  ·  ")
                } else {
                    listOfNotNull(
                        item.type.takeIf { it.isNotBlank() },
                        item.year?.toString(),
                        item.quality?.takeIf { it.isNotBlank() }
                    ).joinToString("  ·  ")
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onItemClick(item) }
            ) {
                ScoldImage(
                    url = item.backgroundUrl ?: item.posterUrl,
                    headers = item.posterHeaders,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    sizePx = 1080,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationY = scrollParallaxPx * 0.35f
                        }
                )
                // Soft top vignette for floating pills
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .background(topScrim)
                )
                // Deep cinematic bottom fade directly into pure black
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(275.dp)
                        .align(Alignment.BottomCenter)
                        .background(bottomScrim)
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = if (items.size > 1) 42.dp else 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = item.title.uppercase(),
                        style = MaterialTheme.typography.displaySmall.copy(
                            color = Color.White,
                            fontSize = 33.sp,
                            lineHeight = 36.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.1.sp,
                            shadow = Shadow(
                                color = Color(0xBB000000),
                                offset = Offset(0f, 4f),
                                blurRadius = 18f
                            )
                        ),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitleText.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = subtitleText,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.72f),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Exact minimal horizontal dash indicators
        if (items.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(items.size) { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .height(3.5.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) Color.White.copy(alpha = 0.85f)
                                else Color.White.copy(alpha = 0.24f)
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun ReferenceSectionHeader(
    title: String,
    textColor: Color,
    secondaryColor: Color,
    onViewMore: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onViewMore)
                .padding(start = 8.dp, top = 2.dp, bottom = 2.dp)
        ) {
            Text(
                text = "View more",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = secondaryColor
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "View more",
                tint = secondaryColor,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Exact vertical portrait Keep watching card:
 * 2:3 rounded poster, inset bottom thin progress bar, and 3 clean lines underneath.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ReferenceKeepWatchingCard(
    item: ContinueWatchingItem,
    primaryText: Color,
    secondaryText: Color,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val episodeLine = remember(item.season, item.episode, item.episodeLabel, item.type) {
        when {
            item.season != null && item.episode != null -> "S${item.season} E${item.episode}"
            !item.episodeLabel.isNullOrBlank() -> item.episodeLabel
            else -> item.type
        }
    }
    val remainingLine = remember(item.positionMs, item.durationMs) {
        if (item.durationMs <= 0L) null
        else {
            val leftMin = ((item.durationMs - item.positionMs).coerceAtLeast(0L) / 60_000L).toInt()
            when {
                leftMin <= 0 -> "Almost done"
                leftMin == 1 -> "1 min left"
                else -> "$leftMin min left"
            }
        }
    }

    Column(
        modifier = Modifier
            .width(146.dp)
            .clip(RoundedCornerShape(15.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(15.dp))
                .border(0.6.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(15.dp))
        ) {
            ScoldImage(
                url = item.posterUrl ?: item.backgroundUrl,
                contentDescription = item.title,
                sizePx = 460,
                modifier = Modifier.fillMaxSize()
            )
            // Soft bottom darkening for progress bar legibility
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(listOf(Color.Transparent, Color(0xA6000000)))
                    )
            )
            // Inset thin progress bar
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.28f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(item.progress.coerceIn(0.04f, 1f))
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = item.title,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = primaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = episodeLine,
            fontSize = 12.sp,
            color = secondaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (remainingLine != null) {
            Text(
                text = remainingLine,
                fontSize = 12.sp,
                color = secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Pure portrait 2:3 Home rail card with compact top-left dark frosted quality badge (4K / HD).
 */
@Composable
private fun ReferencePosterCard(
    item: MediaItem,
    onClick: () -> Unit
) {
    val badge = remember(item.quality) { normalizeQualityBadge(item.quality) }
    Box(
        modifier = Modifier
            .width(122.dp)
            .aspectRatio(2f / 3f)
            .clip(RoundedCornerShape(15.dp))
            .border(0.6.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(15.dp))
            .liquidClickable(pressedScale = 0.94f, haptic = false, onClick = onClick)
    ) {
        ScoldImage(
            url = item.posterUrl ?: item.backgroundUrl,
            headers = item.posterHeaders,
            contentDescription = item.title,
            sizePx = 420,
            modifier = Modifier.fillMaxSize()
        )
        if (badge != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(7.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xB80E1015))
                    .border(0.5.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = badge,
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun normalizeQualityBadge(raw: String?): String? {
    if (raw.isNullOrBlank()) return null
    val q = raw.lowercase()
    return when {
        "4k" in q || "2160" in q || "uhd" in q || "fourk" in q -> "4K"
        "1080" in q || "fhd" in q || "full" in q || "hd" in q || "blue" in q || "web" in q -> "HD"
        "720" in q -> "HD"
        "cam" in q -> "CAM"
        raw.length <= 4 -> raw.uppercase()
        else -> "HD"
    }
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
        color = if (isSelected) accentColor.copy(alpha = 0.18f) else ScoldColors.GlassFill,
        border = BorderStroke(
            0.9.dp,
            if (isSelected) accentColor.copy(alpha = 0.68f) else ScoldColors.GlassBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .liquidClickable(pressedScale = 0.97f, haptic = true, onClick = onClick)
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
                    .background(accentColor.copy(alpha = 0.20f)),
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
                    color = ScoldColors.TextPrimary,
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
                    listOf(Color(0xFF121620), CinemaBlack)
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(top = 92.dp, bottom = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = if (homeErrors.isNotEmpty()) Color(0x22FBBF24) else Color(0x24FFFFFF),
                border = BorderStroke(
                    1.dp,
                    if (homeErrors.isNotEmpty()) ScoldColors.Warning.copy(alpha = 0.45f)
                    else Color.White.copy(alpha = 0.22f)
                )
            ) {
                Icon(
                    imageVector = when {
                        homeErrors.isNotEmpty() -> Icons.Rounded.CloudOff
                        hasInstalledPlugins -> Icons.Rounded.AutoAwesome
                        else -> Icons.Rounded.Extension
                    },
                    contentDescription = null,
                    tint = if (homeErrors.isNotEmpty()) ScoldColors.Warning else Color.White,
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
                style = MaterialTheme.typography.displaySmall.copy(color = Color.White),
                textAlign = TextAlign.Center
            )

            Text(
                text = when {
                    isLoading -> "Pulling movies, series, and trending rails from your active extensions."
                    homeErrors.isNotEmpty() -> "Your extensions returned an error. Try retrying, switching DNS in Settings, or installing another source."
                    hasInstalledPlugins -> "Tap below to fetch the latest trending movies and shows from your active extensions."
                    else -> "Connect any CloudStream repository to populate your cinematic home screen."
                },
                style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF9EA4AE)),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 6.dp)
            )

            if (homeErrors.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF111318),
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
                                    color = Color(0xFFB6BCC8),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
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
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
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
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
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
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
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
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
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
                    color = Color(0xFF7D8492)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("phisher", "csx", "cnc", "mega").forEach { code ->
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF14161D),
                            border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.16f)),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onAddRepoShortcut(code, false) }
                        ) {
                            Text(
                                text = "+ $code",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
