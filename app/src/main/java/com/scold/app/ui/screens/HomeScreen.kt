package com.scold.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import com.scold.app.ui.components.unifiedGlassSurface
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import coil.compose.SubcomposeAsyncImage
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.ContinueWatchingItem
import com.scold.app.data.model.HomeSection
import com.scold.app.data.model.MediaItem
import com.scold.app.data.model.ProviderError
import com.scold.app.data.model.ScoldSettings
import com.scold.app.data.model.matchesHomeCategory
import com.scold.app.data.model.sortMediaItems
import com.scold.app.ui.components.GlassCircleButton
import com.scold.app.ui.components.HomeShimmerPlaceholder
import com.scold.app.ui.components.LiquidGlassPanel
import com.scold.app.ui.components.LiquidModalBackdrop
import com.scold.app.ui.components.LiquidMotion
import com.scold.app.ui.components.ReloadIconGraphic
import com.scold.app.ui.components.ScoldImage
import com.scold.app.ui.components.ScoldPullToRefresh
import com.scold.app.ui.components.adaptiveGlassSheen
import com.scold.app.ui.components.adaptiveShadow
import com.scold.app.ui.components.glassBackdropSource
import com.scold.app.ui.components.liquidBlur
import com.scold.app.ui.components.liquidClickable
import com.scold.app.ui.components.liquidCombinedClickable
import com.scold.app.ui.components.liquidInnerSheen
import com.scold.app.ui.components.rememberReducedMotion
import com.scold.app.ui.state.ScoldUiState
import com.scold.app.ui.theme.ScoldColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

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
    onNavigateToHistory: () -> Unit = onNavigateToLibrary,
    onNavigateToProfile: () -> Unit = {},
    onNavigateToDiscover: () -> Unit = {},
    onSectionViewMore: (HomeSection) -> Unit = {},
    onAddRepoShortcut: (String, Boolean) -> Unit,
    onAddOfficialRepo: () -> Unit,
    onRemoveContinueWatching: (String) -> Unit,
    onResumeContinueWatching: (ContinueWatchingItem) -> Unit,
    onChooseStream: (MediaItem) -> Unit = onItemClick,
    onResolveHeroLogos: (List<MediaItem>) -> Unit = {},
    onPrefetchLogos: (List<MediaItem>) -> Unit = {},
    onLoadMoreCategory: () -> Unit = {},
    scrollToTopToken: Int = 0,
    listState: LazyListState = rememberLazyListState()
) {
    var providerMenuExpanded by remember { mutableStateOf(false) }
    var pendingRemoveCw by remember { mutableStateOf<ContinueWatchingItem?>(null) }
    var quickActionItem by remember { mutableStateOf<MediaItem?>(null) }

    BackHandler(enabled = providerMenuExpanded || pendingRemoveCw != null || quickActionItem != null) {
        when {
            quickActionItem != null -> quickActionItem = null
            pendingRemoveCw != null -> pendingRemoveCw = null
            else -> providerMenuExpanded = false
        }
    }

    LaunchedEffect(scrollToTopToken) {
        if (scrollToTopToken > 0) {
            listState.animateScrollToItem(0)
        }
    }

    val isCategoryMode = !state.selectedHomeCategory.equals("All", ignoreCase = true) && state.selectedHomeCategory.isNotBlank()
    val density = LocalDensity.current
    val defaultHeaderHeightPx = remember(density) { with(density) { 104.dp.toPx() } }
    var headerHeightPx by remember { mutableFloatStateOf(defaultHeaderHeightPx) }
    var headerVisible by remember { mutableStateOf(true) }
    var accumulatedScrollUp by remember { mutableFloatStateOf(0f) }
    var accumulatedScrollDown by remember { mutableFloatStateOf(0f) }
    val reducedMotion = rememberReducedMotion()
    val isHeaderScrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 36
        }
    }

    LaunchedEffect(scrollToTopToken, isCategoryMode, state.selectedHomeCategory, state.selectedHomeProvider) {
        headerVisible = true
        accumulatedScrollUp = 0f
        accumulatedScrollDown = 0f
    }

    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < 24 }
            .distinctUntilChanged()
            .collect { atTop ->
                if (atTop) {
                    headerVisible = true
                    accumulatedScrollUp = 0f
                    accumulatedScrollDown = 0f
                }
            }
    }

    val headerNestedScrollConnection = remember(listState) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                val dy = consumed.y
                if (dy < -1f) {
                    // Scrolling down (content moving up) -> hide header
                    accumulatedScrollUp = 0f
                    accumulatedScrollDown += -dy
                    val pastTop = listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 28
                    if (pastTop && accumulatedScrollDown > 14f) {
                        headerVisible = false
                    }
                } else if (dy > 1f) {
                    // Scrolling up (content moving down) -> reveal header
                    accumulatedScrollDown = 0f
                    accumulatedScrollUp += dy
                    if (accumulatedScrollUp > 10f ||
                        (listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < 36)
                    ) {
                        headerVisible = true
                    }
                }
                return Offset.Zero
            }
        }
    }

    val headerProgress by animateFloatAsState(
        targetValue = if (!state.settings.homeHeaderAutoHide || headerVisible || reducedMotion) 1f else 0f,
        animationSpec = if (reducedMotion) {
            tween(durationMillis = 0)
        } else {
            tween(durationMillis = 260, easing = FastOutSlowInEasing)
        },
        label = "home_header_scroll_anim"
    )
    val headerScrimAlpha by animateFloatAsState(
        targetValue = if ((!state.settings.homeHeaderAutoHide || headerVisible) && isHeaderScrolled) 1f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "home_header_scrim_alpha"
    )

    LaunchedEffect(listState, isCategoryMode, state.hasMoreCategory, state.isLoadingMoreCategory, state.isLoadingCategory) {
        snapshotFlow {
            val info = listState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible to info.totalItemsCount
        }
            .distinctUntilChanged()
            .filter { (last, total) ->
                isCategoryMode && total > 0 && last >= (total - 5).coerceAtLeast(0)
            }
            .collect {
                if (state.hasMoreCategory && !state.isLoadingMoreCategory && !state.isLoadingCategory) {
                    onLoadMoreCategory()
                }
            }
    }

    val scrollParallax by remember {
        derivedStateOf {
            val heroInfo = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == "ref_hero" }
            if (heroInfo != null) {
                (-heroInfo.offset).toFloat().coerceAtLeast(0f)
            } else {
                if (listState.firstVisibleItemIndex == 0) listState.firstVisibleItemScrollOffset.toFloat() else 0f
            }
        }
    }

    val heroSlides = remember(
        state.heroItems,
        state.heroItem,
        state.homeSections,
        state.selectedHomeProvider,
        state.settings.homeHeroAllSourcesBanner
    ) {
        val selectedProvider = state.selectedHomeProvider
        val filterBySource = !state.settings.homeHeroAllSourcesBanner &&
            selectedProvider.isNotBlank() &&
            !selectedProvider.equals("All", ignoreCase = true)
        val rawBase = state.heroItems.ifEmpty { listOfNotNull(state.heroItem) }
        val filteredBase = if (filterBySource) {
            rawBase.filter { it.providerName.equals(selectedProvider, ignoreCase = true) }
        } else rawBase
        if (filteredBase.isNotEmpty()) {
            filteredBase.take(7)
        } else {
            val sectionPool = state.homeSections
                .flatMap { it.items }
                .filter { !it.backgroundUrl.isNullOrBlank() || !it.posterUrl.isNullOrBlank() }
            val filteredSections = if (filterBySource) {
                sectionPool.filter { it.providerName.equals(selectedProvider, ignoreCase = true) }
            } else sectionPool
            filteredSections.distinctBy { it.id }.take(7)
        }
    }

    LaunchedEffect(heroSlides) {
        if (heroSlides.isNotEmpty()) {
            onResolveHeroLogos(heroSlides)
        }
    }

    LaunchedEffect(state.homeSections) {
        val visiblePool = state.homeSections.flatMap { it.items.take(8) }.distinctBy { it.id }.take(24)
        if (visiblePool.isNotEmpty()) {
            onPrefetchLogos(visiblePool)
        }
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

    val bgColor = ScoldColors.Background
    val primaryTextColor = ScoldColors.TextPrimary
    val secondaryTextColor = ScoldColors.TextSecondary

    val s = state.settings
    val sectionGap = when (s.homeSectionSpacing) {
        "Compact" -> 18.dp
        "Spacious" -> 34.dp
        else -> 26.dp
    }
    val myListIds = remember(state.myList) { state.myList.map { it.id }.toSet() }
    val rootBg = if (ScoldColors.surfaceStyle == "Liquid Glass" && ScoldColors.gradientsEnabled) {
        Color.Transparent
    } else bgColor
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(rootBg)
            .nestedScroll(headerNestedScrollConnection)
    ) {
        val showTopChrome = s.homeShowTopSourcePill || s.homeShowSearchShortcut
        val showCatBarTop = s.homeShowCategoryBar && s.homeCategoryBarPosition == "Top"
        val showHeroNow = s.homeShowHero && !isCategoryMode
        val isShowcaseHero = showHeroNow && s.homeHeroStyle == "Showcase Card"
        val glassCfg = com.scold.app.ui.components.LocalLiquidGlassConfig.current
        val homeBgHaze = com.scold.app.ui.components.LocalHazeState.current
        val homeContentHaze = remember { dev.chrisbanes.haze.HazeState() }
        ScoldPullToRefresh(
            isRefreshing = state.isLoadingHome || (isCategoryMode && state.isLoadingCategory),
            onRefresh = onRefresh,
            iconStyle = s.reloadIconStyle,
            topOffset = 72.dp,
            modifier = Modifier
                .fillMaxSize()
                .glassBackdropSource(
                    hazeState = homeContentHaze,
                    layerBackdrop = null,
                    config = glassCfg,
                    zIndex = 1f
                )
        ) {
        com.scold.app.ui.components.ProvideLiquidGlassEnvironment(
            config = glassCfg,
            hazeState = homeBgHaze,
            layerBackdrop = null
        ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = when {
                    showCatBarTop -> 0.dp
                    !showHeroNow || heroSlides.isEmpty() -> statusBarTop + if (showTopChrome) 68.dp else 12.dp
                    isShowcaseHero -> 0.dp
                    else -> 0.dp
                },
                bottom = 132.dp
            ),
            verticalArrangement = Arrangement.spacedBy(sectionGap)
        ) {
            // 0. Top Categories Bar (exact OTT row matching 1st image — toggleable & positioned above hero)
            if (showCatBarTop) {
                item(key = "home_category_bar_top", contentType = "cat_pills_top") {
                    val catModifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(
                            top = if (showTopChrome) 58.dp else 10.dp,
                            start = 14.dp,
                            end = 14.dp
                        )
                    if (s.homeCategoryBarStyle == "Sliding Capsule") {
                        HomeCategorySlidingPill(
                            categories = s.visibleCategories,
                            selectedCategory = state.selectedHomeCategory,
                            onSelectCategory = { cat ->
                                onSelectCategory(if (state.selectedHomeCategory.equals(cat, ignoreCase = true)) "All" else cat)
                            },
                            modifier = catModifier
                        )
                    } else {
                        OttCategoryPillsBar(
                            categories = s.visibleCategories,
                            selectedCategory = state.selectedHomeCategory,
                            settings = s,
                            onSelectCategory = { cat ->
                                onSelectCategory(if (state.selectedHomeCategory.equals(cat, ignoreCase = true)) "All" else cat)
                            },
                            modifier = catModifier
                        )
                    }
                }
            }

            // 1. Immersive Full-Bleed / Showcase Card / Editorial / Minimal Hero Carousel
            if (showHeroNow) {
                item(key = "ref_hero", contentType = "hero") {
                    if (heroSlides.isNotEmpty()) {
                        if (s.homeHeroStyle == "Showcase Card") {
                            ShowcaseHeroCarousel(
                                items = heroSlides,
                                heroLogoUrls = state.heroLogoUrls,
                                myListIds = myListIds,
                                settings = s,
                                scrollParallaxProvider = { if (s.homeHeroParallax) scrollParallax else 0f },
                                hasTopCategoryBar = showCatBarTop,
                                hasTopChrome = showTopChrome,
                                onItemClick = onItemClick,
                                onItemLongClick = { quickActionItem = it },
                                onHeroPlay = onHeroPlay,
                                onToggleMyList = onToggleMyList
                            )
                        } else {
                            ReferenceHeroCarousel(
                                items = heroSlides,
                                heroLogoUrls = state.heroLogoUrls,
                                myListIds = myListIds,
                                settings = s,
                                scrollParallaxProvider = { if (s.homeHeroParallax) scrollParallax else 0f },
                                canvasBg = bgColor,
                                onItemClick = onItemClick,
                                onItemLongClick = { quickActionItem = it },
                                onHeroPlay = onHeroPlay,
                                onToggleMyList = onToggleMyList
                            )
                        }
                    } else if (!state.settingsLoaded || state.isLoadingHome) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(top = 72.dp, bottom = 16.dp)
                        ) {
                            HomeShimmerPlaceholder()
                        }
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
            }

            // 2. "Keep watching" — Wide Backdrop (Apple TV style) or Portrait 2:3
            if (!isCategoryMode && s.showContinueWatching && state.continueWatching.isNotEmpty()) {
                item(key = "keep_watching", contentType = "kw_row") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        ReferenceSectionHeader(
                            title = "Keep watching",
                            itemCount = state.continueWatching.size,
                            headerStyle = s.homeHeaderStyle,
                            showViewMore = s.homeShowViewMore,
                            textColor = primaryTextColor,
                            secondaryColor = secondaryTextColor,
                            onViewMore = onNavigateToHistory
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
                                    keepWatchingStyle = s.homeKeepWatchingStyle,
                                    cornerRadius = s.homeCardCornerRadius.dp,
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

            // 2b. Optional Favorites / Watchlist rail on Home
            if (s.showFavoritesOnHome && state.myList.isNotEmpty()) {
                item(key = "favorites_home", contentType = "fav_row") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        ReferenceSectionHeader(
                            title = "Your Watchlist",
                            itemCount = state.myList.size,
                            headerStyle = s.homeHeaderStyle,
                            showViewMore = s.homeShowViewMore,
                            textColor = primaryTextColor,
                            secondaryColor = secondaryTextColor,
                            onViewMore = onNavigateToLibrary
                        )
                        Spacer(Modifier.height(12.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(11.dp)
                        ) {
                            itemsIndexed(
                                items = state.myList.take(20),
                                key = { _, it -> "fav_${it.id}" },
                                contentType = { _, _ -> "ref_poster" }
                            ) { _, item ->
                                ReferencePosterCard(
                                    item = item,
                                    settings = s,
                                    rankNumber = null,
                                    onClick = { onItemClick(item) },
                                    onLongClick = { quickActionItem = item }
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

            // 2c. Optional Below-Hero Categories Bar (when Position == "Below Hero" and enabled)
            if (state.homeSections.isNotEmpty() && s.homeShowCategoryBar && s.homeCategoryBarPosition == "Below Hero") {
                item(key = "home_category_pills", contentType = "cat_pills") {
                    if (s.homeCategoryBarStyle == "Sliding Capsule") {
                        HomeCategorySlidingPill(
                            categories = s.visibleCategories,
                            selectedCategory = state.selectedHomeCategory,
                            onSelectCategory = { cat ->
                                onSelectCategory(if (state.selectedHomeCategory.equals(cat, ignoreCase = true)) "All" else cat)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        )
                    } else {
                        OttCategoryPillsBar(
                            categories = s.visibleCategories,
                            selectedCategory = state.selectedHomeCategory,
                            settings = s,
                            onSelectCategory = { cat ->
                                onSelectCategory(if (state.selectedHomeCategory.equals(cat, ignoreCase = true)) "All" else cat)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp)
                        )
                    }
                }
            }

            // 3. Either Unlimited Paginated Category Grid (loads like Search unlimited) OR Curated & Provider Rails
            val activeCat = state.selectedHomeCategory
            if (isCategoryMode) {
                val rawCatPool = state.categoryItems.ifEmpty {
                    state.homeSections
                        .flatMap { it.items }
                        .distinctBy { it.id }
                        .filter { matchesHomeCategory(it, activeCat) }
                }
                val sortedCatItems = sortMediaItems(rawCatPool.distinctBy { it.id }, s.homeContentSort)
                val gridCols = s.posterGridColumns.coerceIn(2, 4)

                item(key = "cat_grid_header", contentType = "cat_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = activeCat,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = primaryTextColor
                            )
                            Text(
                                text = "${sortedCatItems.size} title${if (sortedCatItems.size == 1) "" else "s"}" +
                                    if (s.homeContentSort != "Default") " · Sorted by ${s.homeContentSort}" else "",
                                fontSize = 11.5.sp,
                                color = secondaryTextColor
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = ScoldColors.SurfaceElevated,
                            border = BorderStroke(0.8.dp, ScoldColors.Border),
                            modifier = Modifier
                                .clip(CircleShape)
                                .liquidClickable(pressedScale = 0.94f, haptic = true) { onSelectCategory("All") }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Clear filter",
                                    tint = primaryTextColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "All",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = primaryTextColor
                                )
                            }
                        }
                    }
                }

                if (state.isLoadingCategory && sortedCatItems.isEmpty()) {
                    item(key = "cat_grid_loading", contentType = "shimmer") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ReloadIconGraphic(
                                style = s.reloadIconStyle,
                                size = 34.dp,
                                color = ScoldColors.CrimsonBright,
                                secondaryColor = Color.White,
                                isSpinning = true
                            )
                        }
                    }
                } else if (sortedCatItems.isEmpty()) {
                    item(key = "cat_grid_empty", contentType = "empty") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 32.dp, vertical = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "No $activeCat titles found yet",
                                color = primaryTextColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            OutlinedButton(
                                onClick = { onSelectCategory("All") },
                                shape = CircleShape,
                                border = BorderStroke(1.dp, ScoldColors.Border)
                            ) {
                                Text("Back to Home", color = primaryTextColor)
                            }
                        }
                    }
                } else {
                    val rows = sortedCatItems.chunked(gridCols)
                    itemsIndexed(
                        items = rows,
                        key = { rIdx, row -> "cat_row_${activeCat}_${rIdx}_${row.firstOrNull()?.id.orEmpty()}" },
                        contentType = { _, _ -> "cat_grid_row" }
                    ) { _, rowItems ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(11.dp)
                        ) {
                            rowItems.forEach { item ->
                                ReferencePosterCard(
                                    item = item,
                                    settings = s,
                                    rankNumber = null,
                                    onClick = { onItemClick(item) },
                                    onLongClick = { quickActionItem = item },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(gridCols - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                    if (state.isLoadingMoreCategory) {
                        item(key = "cat_grid_more", contentType = "footer") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                ReloadIconGraphic(
                                    style = s.reloadIconStyle,
                                    size = 26.dp,
                                    color = ScoldColors.CrimsonBright,
                                    secondaryColor = Color.White,
                                    isSpinning = true
                                )
                            }
                        }
                    }
                }
            } else {
                itemsIndexed(
                    items = state.homeSections,
                    key = { idx, sec -> "ref_sec_${idx}_${sec.providerName}_${sec.title}" },
                    contentType = { _, _ -> "ref_poster_row" }
                ) { _, section ->
                    val displayTitle = section.title.ifBlank { "Home" }
                    val isRankedSection = s.homeShowRankNumbers && (
                        displayTitle.contains("Trending", ignoreCase = true) ||
                            displayTitle.contains("Top Rated", ignoreCase = true) ||
                            displayTitle.contains("Popular", ignoreCase = true)
                        )
                    val sortedItems = sortMediaItems(section.items.distinctBy { it.id }, s.homeContentSort)
                    Column(modifier = Modifier.fillMaxWidth()) {
                        ReferenceSectionHeader(
                            title = displayTitle,
                            itemCount = sortedItems.size,
                            headerStyle = s.homeHeaderStyle,
                            showViewMore = s.homeShowViewMore,
                            textColor = primaryTextColor,
                            secondaryColor = secondaryTextColor,
                            onViewMore = { onSectionViewMore(section) }
                        )
                        Spacer(Modifier.height(12.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(if (isRankedSection) 14.dp else 11.dp)
                        ) {
                            itemsIndexed(
                                items = sortedItems,
                                key = { _, it -> "${section.title}_${it.id}" },
                                contentType = { _, _ -> "ref_poster" }
                            ) { itemIdx, item ->
                                ReferencePosterCard(
                                    item = item,
                                    settings = s,
                                    rankNumber = if (isRankedSection && itemIdx < 10) itemIdx + 1 else null,
                                    onClick = { onItemClick(item) },
                                    onLongClick = { quickActionItem = item }
                                )
                            }
                        }
                    }
                }
            }
        }
        }
        }

        // Floating Translucent Blurred Top Header with unique bold SCOLD wordmark
        if (s.homeShowTopSourcePill || s.homeShowSearchShortcut) {
            val pillOnRight = s.homeTopSourcePillPosition == "Right"
            val pScale = s.homeSourcePillScale.coerceIn(0.75f, 1.35f)
            val heroBackdropForBlur = heroSlides.firstOrNull()?.let { it.backgroundUrl ?: it.posterUrl }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { size ->
                        if (size.height > 0) headerHeightPx = size.height.toFloat()
                    }
                    .graphicsLayer {
                        val hiddenFraction = (1f - headerProgress).coerceIn(0f, 1f)
                        translationY = -hiddenFraction * headerHeightPx
                        alpha = headerProgress.coerceIn(0f, 1f)
                        val sc = 0.96f + 0.04f * headerProgress
                        scaleX = sc
                        scaleY = sc
                    }
            ) {
                if (headerScrimAlpha > 0.01f) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to ScoldColors.Background.copy(alpha = 0.88f * headerScrimAlpha),
                                    0.72f to ScoldColors.Background.copy(alpha = 0.56f * headerScrimAlpha),
                                    1f to Color.Transparent
                                )
                            )
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                val surfaceStyle = ScoldColors.surfaceStyle
                val gradOn = ScoldColors.gradientsEnabled
                val glowOn = ScoldColors.glowEnabled
                val glowAmt = ScoldColors.glowIntensity.coerceIn(0f, 2.0f)
                val isLight = ScoldColors.isLightMode
                val isAmoled = ScoldColors.isAmoledMode
                val isLightTone = ScoldColors.glassColorTone == "Light Translucent"
                val pearl = ScoldColors.GlassPearlHighlight
                val rim = ScoldColors.GlassAmberRim
                val toneTint = ScoldColors.GlassWarmTint
                val sheenOn = ScoldColors.opticalSheenEnabled
                val str = ScoldColors.glassRefractionStrength.coerceIn(0.3f, 1.5f)
                val useBlurBackdrop = surfaceStyle != "Solid" && heroBackdropForBlur != null
                val topContentColor = ScoldColors.TextPrimary
                val accentStart = ScoldColors.Crimson
                val accentEnd = ScoldColors.AccentEnd

                val pillFillBrush = when (surfaceStyle) {
                    "Solid" -> Brush.verticalGradient(listOf(ScoldColors.SurfaceElevated, ScoldColors.SurfaceElevated))
                    "Soft Glass" -> if (isLight) {
                        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.90f), Color(0xFFEDF1F7).copy(alpha = 0.84f)))
                    } else {
                        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.16f), Color(0xFFE2E8F0).copy(alpha = 0.08f)))
                    }
                    "Smoky Glass" -> if (isLight) {
                        Brush.verticalGradient(listOf(Color(0xE8F3F5F8), Color(0xDCE6E9EF)))
                    } else {
                        Brush.verticalGradient(listOf(Color(0xD8202227), Color(0xE014161A)))
                    }
                    "Frosted Glass" -> Brush.verticalGradient(
                        listOf(ScoldColors.SurfaceElevated.copy(0.86f), ScoldColors.Surface.copy(0.80f))
                    )
                    else -> when {
                        isLightTone && !isLight -> Brush.verticalGradient(listOf(Color(0x38FFFFFF), Color(0x20E2E8F0)))
                        isAmoled -> Brush.verticalGradient(
                            listOf(
                                Color(0xDF0A0B0F),
                                if (gradOn && glowOn && glowAmt > 0.04f) accentStart.copy(alpha = (0.14f * glowAmt).coerceAtMost(0.24f))
                                else Color(0xEB000000)
                            )
                        )
                        isLight -> Brush.verticalGradient(
                            listOf(
                                ScoldColors.GlassFillElevated.copy(alpha = 0.90f),
                                ScoldColors.Surface.copy(alpha = 0.80f),
                                if (gradOn) accentStart.copy(alpha = 0.08f) else rim.copy(alpha = 0.06f)
                            )
                        )
                        else -> Brush.verticalGradient(
                            listOf(
                                ScoldColors.GlassFillElevated.copy(alpha = 0.82f),
                                if (gradOn && glowOn && glowAmt > 0.04f) accentStart.copy(alpha = (0.14f * glowAmt).coerceAtMost(0.24f))
                                else ScoldColors.Background.copy(alpha = 0.72f),
                                toneTint.copy(alpha = if (gradOn) 0.48f else 0.64f)
                            )
                        )
                    }
                }

                val pillBorderBrush = when (surfaceStyle) {
                    "Solid" -> Brush.verticalGradient(listOf(ScoldColors.Border, ScoldColors.Border))
                    "Soft Glass" -> if (isLight) {
                        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.92f), Color(0xFF94A3B8).copy(alpha = 0.24f)))
                    } else {
                        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.34f), Color.White.copy(alpha = 0.08f)))
                    }
                    "Smoky Glass" -> if (isLight) {
                        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.94f), Color.Black.copy(alpha = 0.14f)))
                    } else {
                        Brush.linearGradient(listOf(Color.White.copy(0.40f), Color.White.copy(0.14f), Color.White.copy(0.28f)))
                    }
                    "Frosted Glass" -> Brush.verticalGradient(
                        listOf(pearl.copy(alpha = if (isLight) 0.86f else 0.28f), ScoldColors.Border)
                    )
                    else -> if (gradOn || sheenOn || glowOn) {
                        Brush.linearGradient(
                            listOf(
                                pearl.copy(alpha = ((if (isLight) 0.94f else 0.50f) * str).coerceAtMost(0.95f)),
                                rim.copy(alpha = (0.28f * str).coerceAtMost(0.48f)),
                                if (glowOn && glowAmt > 0.04f) accentStart.copy(alpha = (0.42f * glowAmt).coerceAtMost(0.80f))
                                else accentEnd.copy(alpha = 0.22f),
                                pearl.copy(alpha = ((if (isLight) 0.72f else 0.34f) * str).coerceAtMost(0.76f))
                            )
                        )
                    } else {
                        Brush.verticalGradient(listOf(ScoldColors.Border, ScoldColors.Border))
                    }
                }

                val pillElev = when (surfaceStyle) {
                    "Solid" -> 4.dp
                    "Soft Glass" -> 12.dp
                    "Frosted Glass" -> 10.dp
                    else -> 14.dp
                }
                val pillBorderWidth = 0.95.dp

                val activeSourceIconUrl = remember(state.selectedHomeProvider, state.installedPlugins, state.remotePlugins) {
                    com.scold.app.ui.components.resolveProviderIconUrl(
                        providerName = state.selectedHomeProvider,
                        installedPlugins = state.installedPlugins,
                        remotePlugins = state.remotePlugins,
                        stremioAddons = state.stremioAddons
                    )
                }

                val pillHeight = (44f * pScale).dp
                val pillPadStart = (12f * pScale).dp
                val pillPadEnd = (13f * pScale).dp
                val pillIconBox = (25f * pScale).dp
                val pillGap = (9f * pScale).dp
                val pillFontSp = (13.5f * pScale).sp
                val pillChevron = (18f * pScale).dp

                val brandAccent = ScoldColors.CrimsonBright.takeIf { s.accentTheme != "Arctic" }
                    ?: Color(0xFFF5B942)
                val brandWordmarkComposable: @Composable () -> Unit = {
                    if (s.homeShowBrandLogo) {
                        Box(
                            modifier = Modifier.padding(horizontal = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!isLight && s.homeBrandStyle in setOf("Cinema Slash", "Gold Crest")) {
                                com.scold.app.ui.components.ScoldWordmark(
                                    height = 27.dp,
                                    primaryColor = Color.Black.copy(alpha = 0.42f),
                                    accentColor = Color.Black.copy(alpha = 0.42f),
                                    modifier = Modifier.graphicsLayer {
                                        translationY = 2.5f
                                        alpha = 0.85f
                                    }
                                )
                            }
                            com.scold.app.ui.components.ScoldHeaderBrand(
                                style = s.homeBrandStyle,
                                primaryColor = if (isLight) ScoldColors.TextPrimary else Color.White,
                                accentColor = brandAccent,
                                height = 27.dp
                            )
                        }
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }
                }

                val sourcePillComposable: @Composable () -> Unit = {
                    if (s.homeShowTopSourcePill) {
                        Box(
                            modifier = Modifier
                                .height(pillHeight)
                                .widthIn(max = (228f * pScale.coerceAtMost(1.22f)).dp)
                                .adaptiveShadow(
                                    elevation = pillElev,
                                    shape = CircleShape,
                                    ambientAlpha = if (surfaceStyle == "Soft Glass") 0.36f else 0.50f
                                )
                                .clip(CircleShape)
                                .background(pillFillBrush, CircleShape)
                                .let { m ->
                                    if (sheenOn && surfaceStyle != "Solid") {
                                        m.adaptiveGlassSheen(
                                            cornerRadius = 24.dp,
                                            topAlpha = if (surfaceStyle == "Soft Glass") 0.26f else 0.20f,
                                            isLight = isLight
                                        )
                                    } else m
                                }
                                .border(pillBorderWidth, pillBorderBrush, CircleShape)
                                .liquidClickable(pressedScale = 0.95f, haptic = true) { providerMenuExpanded = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier.padding(start = pillPadStart, end = pillPadEnd),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(pillGap)
                            ) {
                                if (state.selectedHomeProvider == "All") {
                                    Box(
                                        modifier = Modifier
                                            .size(pillIconBox)
                                            .clip(CircleShape)
                                            .background(topContentColor.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.GridView,
                                            contentDescription = "All Sources",
                                            tint = topContentColor,
                                            modifier = Modifier.size((14.5f * pScale).dp)
                                        )
                                    }
                                } else if (state.selectedHomeProvider.equals(com.scold.app.data.model.ScoldSettings.TMDB_SOURCE, ignoreCase = true)) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = (32f * pScale).dp, height = pillIconBox)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFF0D253F)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        androidx.compose.foundation.Image(
                                            painter = androidx.compose.ui.res.painterResource(com.scold.app.R.drawable.ic_tmdb_logo),
                                            contentDescription = "TMDB",
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 3.dp, vertical = 2.dp),
                                            contentScale = androidx.compose.ui.layout.ContentScale.Fit
                                        )
                                    }
                                } else {
                                    com.scold.app.ui.components.ProviderPngIcon(
                                        iconUrl = activeSourceIconUrl,
                                        contentDescription = state.selectedHomeProvider,
                                        modifier = Modifier
                                            .size(width = (32f * pScale).dp, height = pillIconBox)
                                            .clip(RoundedCornerShape(6.dp))
                                    ) {
                                        Text(
                                            text = sourceMonogram,
                                            color = topContentColor,
                                            fontWeight = FontWeight.Black,
                                            fontStyle = FontStyle.Italic,
                                            fontSize = (11.5f * pScale).sp,
                                            letterSpacing = (-0.5).sp
                                        )
                                    }
                                }
                                Text(
                                    text = sourceLabel,
                                    color = topContentColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = pillFontSp,
                                    letterSpacing = 0.4.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Switch source",
                                    tint = topContentColor.copy(alpha = 0.88f),
                                    modifier = Modifier.size(pillChevron)
                                )
                            }
                        }
                    }
                }

                val searchButtonComposable: @Composable () -> Unit = {
                    if (s.homeShowSearchShortcut) {
                        val searchSize = (44f * pScale.coerceIn(0.88f, 1.12f)).dp
                        Box(
                            modifier = Modifier
                                .size(searchSize)
                                .adaptiveShadow(
                                    elevation = pillElev,
                                    shape = CircleShape,
                                    ambientAlpha = if (surfaceStyle == "Soft Glass") 0.36f else 0.50f
                                )
                                .clip(CircleShape)
                                .background(pillFillBrush, CircleShape)
                                .let { m ->
                                    if (sheenOn && surfaceStyle != "Solid") {
                                        m.adaptiveGlassSheen(
                                            cornerRadius = 24.dp,
                                            topAlpha = if (surfaceStyle == "Soft Glass") 0.26f else 0.20f,
                                            isLight = isLight
                                        )
                                    } else m
                                }
                                .border(pillBorderWidth, pillBorderBrush, CircleShape)
                                .liquidClickable(pressedScale = 0.92f, haptic = true, onClick = onNavigateToSearch),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search",
                                tint = topContentColor,
                                modifier = Modifier.size((19f * pScale.coerceIn(0.88f, 1.12f)).dp)
                            )
                        }
                    }
                }

                if (pillOnRight) {
                    brandWordmarkComposable()
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        searchButtonComposable()
                        sourcePillComposable()
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        sourcePillComposable()
                        searchButtonComposable()
                    }
                    brandWordmarkComposable()
                }
                }
            }
        }

        // Liquid Glass Source Switcher Modal (blurs live Home hero & posters via homeContentHaze)
        AnimatedVisibility(
            visible = providerMenuExpanded,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(120))
        ) {
            com.scold.app.ui.components.ProvideLiquidGlassEnvironment(
                config = glassCfg,
                hazeState = homeContentHaze,
                layerBackdrop = null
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
                                    containerColor = ScoldColors.GlassFillElevated
                                )
                                GlassCircleButton(
                                    icon = Icons.Rounded.Close,
                                    contentDescription = "Close",
                                    onClick = { providerMenuExpanded = false },
                                    size = 32.dp,
                                    iconSize = 16.dp,
                                    containerColor = ScoldColors.GlassFillElevated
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
                                label = "TMDB",
                                subtitle = "The Movie Database · Trending & top catalogs",
                                isSelected = state.selectedHomeProvider.equals(com.scold.app.data.model.ScoldSettings.TMDB_SOURCE, ignoreCase = true),
                                accentColor = Color(0xFF01B4E4),
                                isAllIcon = false,
                                iconUrl = null,
                                localIconRes = com.scold.app.R.drawable.ic_tmdb_logo,
                                onClick = {
                                    providerMenuExpanded = false
                                    onSelectProvider(com.scold.app.data.model.ScoldSettings.TMDB_SOURCE)
                                }
                            )
                            GlassSourceOptionRow(
                                label = "All Providers",
                                subtitle = "Combined feed from all active sources",
                                isSelected = state.selectedHomeProvider == "All",
                                accentColor = ScoldColors.Crimson,
                                isAllIcon = true,
                                iconUrl = null,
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
                                val providerIconUrl = remember(name, state.installedPlugins, state.remotePlugins, state.stremioAddons) {
                                    com.scold.app.ui.components.resolveProviderIconUrl(
                                        providerName = name,
                                        installedPlugins = state.installedPlugins,
                                        remotePlugins = state.remotePlugins,
                                        stremioAddons = state.stremioAddons
                                    )
                                }
                                GlassSourceOptionRow(
                                    label = name,
                                    subtitle = if (sectionCount > 0) "$sectionCount rail${if (sectionCount == 1) "" else "s"} loaded" else "Tap to load catalog",
                                    isSelected = state.selectedHomeProvider.equals(name, ignoreCase = true),
                                    accentColor = avatarColor,
                                    isAllIcon = false,
                                    iconUrl = providerIconUrl,
                                    onClick = {
                                        providerMenuExpanded = false
                                        onSelectProvider(name)
                                    }
                                )
                            }
                        }

                        HorizontalDivider(color = ScoldColors.Border)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(ScoldColors.CrimsonSoft)
                                .liquidClickable(pressedScale = 0.97f, haptic = true) {
                                    providerMenuExpanded = false
                                    onNavigateToRepos()
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Extension,
                                contentDescription = null,
                                tint = ScoldColors.CrimsonBright,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Manage Sources & Repositories",
                                color = ScoldColors.TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = ScoldColors.CrimsonBright,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
        }

        // Clean Modern Image 4 Keep Watching Options Modal with smooth fade + scale transition
        pendingRemoveCw?.let { target ->
            com.scold.app.ui.components.KeepWatchingOptionsModal(
                item = target,
                onDismiss = { pendingRemoveCw = null },
                onResume = { onResumeContinueWatching(target) },
                onOpenDetails = {
                    onItemClick(
                        MediaItem(
                            title = target.title,
                            url = target.url,
                            providerName = target.providerName,
                            posterUrl = target.posterUrl,
                            backgroundUrl = target.backgroundUrl,
                            type = target.type
                        )
                    )
                },
                onRemove = { onRemoveContinueWatching(target.id) }
            )
        }

        // Poster Hold Quick-Actions Popup with smooth fade + scale transition
        quickActionItem?.let { item ->
            val cwMatch = state.continueWatching.firstOrNull {
                it.id == item.id || (it.url == item.url && it.providerName.equals(item.providerName, ignoreCase = true))
            }
            com.scold.app.ui.components.PosterQuickActionsModal(
                item = item,
                inMyList = item.id in myListIds,
                keepWatchingItem = cwMatch,
                onDismiss = { quickActionItem = null },
                onResume = cwMatch?.let { cw -> { onResumeContinueWatching(cw) } },
                onChooseStream = { onChooseStream(item) },
                onToggleMyList = { onToggleMyList(item) },
                onOpenDetails = { onItemClick(item) }
            )
        }
    }
}

/**
 * Ultra-immersive Hero Carousel supporting 3 styles (Cinematic, Editorial Card, Minimal),
 * 4 heights (Compact, Standard, Immersive, Full), 4 indicator styles (Pill, Dash, Dots, Hidden),
 * auto-slide timing, vignette intensity, parallax, metadata glass chips, synopsis, and
 * luminous Watch Now + My List + Info Liquid Glass CTA buttons.
 */
@Composable
private fun ReferenceHeroCarousel(
    items: List<MediaItem>,
    heroLogoUrls: Map<String, String> = emptyMap(),
    myListIds: Set<String>,
    settings: ScoldSettings,
    scrollParallaxProvider: () -> Float,
    canvasBg: Color,
    onItemClick: (MediaItem) -> Unit,
    onItemLongClick: (MediaItem) -> Unit = {},
    onHeroPlay: (MediaItem) -> Unit,
    onToggleMyList: (MediaItem) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { items.size })
    val reducedMotion = rememberReducedMotion()

    LaunchedEffect(items.size, pagerState.isScrollInProgress, reducedMotion, settings.homeHeroAutoSlide, settings.homeHeroSlideSeconds) {
        if (items.size > 1 && settings.homeHeroAutoSlide && !pagerState.isScrollInProgress && !reducedMotion) {
            delay(settings.homeHeroSlideSeconds.coerceIn(4, 12) * 1000L)
            pagerState.animateScrollToPage((pagerState.currentPage + 1) % items.size)
        }
    }

    val heroHeight = when (settings.homeHeroHeight) {
        "Compact" -> 380.dp
        "Standard" -> 455.dp
        "Full" -> 600.dp
        else -> 530.dp // Immersive
    }
    val heroStyle = settings.homeHeroStyle
    val isEditorial = heroStyle in setOf("Editorial Card", "Glass Card", "Magazine Banner", "Neon Frame")
    val isMinimal = heroStyle == "Minimal"
    val isSpotlight = heroStyle == "Spotlight Fade"
    val isPosterSplit = heroStyle == "Poster Split"
    val isEdgeBlur = heroStyle == "Edge Blur"
    val isNeonFrame = heroStyle == "Neon Frame"
    val isGlassCard = heroStyle == "Glass Card"
    val effectiveHeroHeight = if (heroStyle == "Immersive Full") (heroHeight + 48.dp) else heroHeight
    val vig = settings.homeHeroVignette.coerceIn(0.40f, 1.0f)

    val topScrim = remember(vig) {
        Brush.verticalGradient(listOf(Color.Black.copy(alpha = (0.62f * vig).coerceAtMost(0.85f)), Color.Transparent))
    }
    val bottomScrim = remember(canvasBg, vig, isEditorial, isSpotlight) {
        val edgeColor = if (isEditorial) Color(0xFF0A0B0E) else canvasBg
        Brush.verticalGradient(
            0.0f to Color.Transparent,
            0.28f to edgeColor.copy(alpha = ((if (isSpotlight) 0.40f else 0.28f) * vig).coerceAtMost(0.55f)),
            0.66f to edgeColor.copy(alpha = (0.84f * vig).coerceAtMost(0.95f)),
            1.0f to edgeColor
        )
    }

    val outerMod = when {
        isNeonFrame -> Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 56.dp, start = 16.dp, end = 16.dp)
            .height(effectiveHeroHeight - 44.dp)
            .clip(RoundedCornerShape(28.dp))
            .border(
                1.6.dp,
                ScoldColors.buildGradientBrush(listOf(ScoldColors.CrimsonBright, ScoldColors.AccentEnd, Color.White.copy(alpha = 0.7f), ScoldColors.Crimson)),
                RoundedCornerShape(28.dp)
            )
        isGlassCard -> Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 56.dp, start = 16.dp, end = 16.dp)
            .height(effectiveHeroHeight - 44.dp)
            .adaptiveShadow(elevation = 18.dp, shape = RoundedCornerShape(30.dp))
            .clip(RoundedCornerShape(30.dp))
            .border(1.1.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.50f), Color.White.copy(alpha = 0.14f))), RoundedCornerShape(30.dp))
        heroStyle == "Magazine Banner" -> Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 56.dp, start = 14.dp, end = 14.dp)
            .height(effectiveHeroHeight - 52.dp)
            .clip(RoundedCornerShape(20.dp))
            .border(0.9.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(20.dp))
        heroStyle == "Editorial Card" -> Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 56.dp, start = 16.dp, end = 16.dp)
            .height(effectiveHeroHeight - 48.dp)
            .clip(RoundedCornerShape(28.dp))
            .border(
                1.dp,
                Brush.linearGradient(listOf(Color.White.copy(alpha = 0.42f), Color.White.copy(alpha = 0.12f), ScoldColors.AccentEnd.copy(alpha = 0.30f))),
                RoundedCornerShape(28.dp)
            )
            .adaptiveGlassSheen(cornerRadius = 28.dp, topAlpha = 0.16f)
        else -> Modifier
            .fillMaxWidth()
            .height(effectiveHeroHeight)
            .clipToBounds()
    }

    Box(modifier = outerMod) {
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            key = { "${it}_${items[it].id}" },
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val item = items[page]
            val inMyList = item.id in myListIds
            val subtitleText = remember(item.tags, item.type, item.year) {
                if (item.tags.isNotEmpty()) {
                    item.tags.take(3).joinToString("  ·  ")
                } else {
                    listOfNotNull(
                        item.type.takeIf { it.isNotBlank() },
                        item.year?.toString()
                    ).joinToString("  ·  ")
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .liquidCombinedClickable(
                        pressedScale = 0.985f,
                        haptic = true,
                        onLongClick = { onItemLongClick(item) },
                        onClick = { onItemClick(item) }
                    )
            ) {
                ScoldImage(
                    url = item.backgroundUrl ?: item.posterUrl,
                    headers = item.posterHeaders,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    alignment = if (item.backgroundUrl.isNullOrBlank()) Alignment.TopCenter else Alignment.Center,
                    sizePx = if (isEdgeBlur) 96 else 800,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val p = scrollParallaxProvider()
                            val ty = p * 0.34f
                            val overscan = if (size.height > 0f && p > 0.5f) {
                                1f + (p * 0.68f / size.height) + 0.02f
                            } else 1f
                            val depthZoom = (p / 1600f).coerceIn(0f, 0.08f)
                            translationY = ty
                            scaleX = overscan + depthZoom
                            scaleY = overscan + depthZoom
                        }
                )
                if (isEdgeBlur || isPosterSplit) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(top = 48.dp, bottom = 140.dp)
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ScoldImage(
                            url = item.posterUrl ?: item.backgroundUrl,
                            headers = item.posterHeaders,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            sizePx = 720,
                            modifier = Modifier
                                .width(if (isPosterSplit) 142.dp else 156.dp)
                                .aspectRatio(2f / 3f)
                                .adaptiveShadow(elevation = 20.dp, shape = RoundedCornerShape(18.dp))
                                .clip(RoundedCornerShape(18.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.34f), RoundedCornerShape(18.dp))
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .background(topScrim)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(heroHeight * 0.68f)
                        .align(Alignment.BottomCenter)
                        .background(bottomScrim)
                )
                if (ScoldColors.gradientsEnabled && !isMinimal) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color.Transparent,
                                    0.62f to Color.Transparent,
                                    1.0f to ScoldColors.Crimson.copy(alpha = 0.12f)
                                )
                            )
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .graphicsLayer {
                            val p = scrollParallaxProvider()
                            translationY = -p * 0.08f
                            alpha = (1f - (p / 950f)).coerceIn(0.65f, 1f)
                        }
                        .padding(horizontal = if (isEditorial) 18.dp else 22.dp)
                        .padding(bottom = if (items.size > 1 && settings.homeHeroIndicator != "Hidden") 38.dp else 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (settings.homeHeroShowMeta && !isMinimal && (item.year != null || item.rating != null)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            item.year?.let { HeroMetaChip(text = it.toString()) }
                            item.rating?.let { r -> HeroMetaChip(text = "★ $r", gold = true) }
                        }
                        Spacer(Modifier.height(10.dp))
                    }

                    val heroLogoUrl = heroLogoUrls[item.id]
                    val fallbackTitleComposable: @Composable () -> Unit = {
                        Text(
                            text = item.title.uppercase(),
                            style = MaterialTheme.typography.displaySmall.copy(
                                color = Color.White,
                                fontSize = if (isEditorial) 26.sp else 32.sp,
                                lineHeight = if (isEditorial) 29.sp else 36.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.9.sp,
                                shadow = Shadow(
                                    color = Color(0xCC000000),
                                    offset = Offset(0f, 4f),
                                    blurRadius = 20f
                                )
                            ),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    when (settings.homeHeroTitleMode) {
                        "Text Only" -> fallbackTitleComposable()
                        else -> {
                            // PNG logo when available; bold text ONLY when PNG is missing or fails to load
                            com.scold.app.ui.components.ScoldLogoImage(
                                url = heroLogoUrl,
                                title = item.title,
                                alignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth(0.76f)
                                    .heightIn(min = 42.dp, max = if (isEditorial) 74.dp else 94.dp)
                                    .padding(horizontal = 4.dp),
                                fallback = fallbackTitleComposable
                            )
                        }
                    }

                    if (settings.homeHeroShowBadge && !isMinimal) {
                        val refBadgeText = when (settings.homeHeroBadgeText) {
                            "Auto" -> when {
                                item.type.contains("tv", true) || item.type.contains("series", true) -> "LATEST EPISODE"
                                else -> "LATEST RELEASE"
                            }
                            else -> settings.homeHeroBadgeText.uppercase()
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = refBadgeText,
                            color = ScoldColors.Gold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp,
                            maxLines = 1
                        )
                    }

                    if (subtitleText.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = subtitleText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.78f),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (settings.homeHeroShowSynopsis && !isMinimal && !item.plot.isNullOrBlank()) {
                        Spacer(Modifier.height(7.dp))
                        Text(
                            text = item.plot,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = Color.White.copy(alpha = 0.68f),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                    }

                    if (settings.homeHeroShowButtons) {
                        Spacer(Modifier.height(16.dp))
                        val isSolidHero = ScoldColors.surfaceStyle == "Solid"
                        val isLightHero = ScoldColors.isLightMode
                        val primaryBg = if (ScoldColors.gradientsEnabled) ScoldColors.AccentBrush
                        else Brush.verticalGradient(listOf(ScoldColors.Crimson, ScoldColors.Crimson))
                        val secHeroFill = if (isSolidHero) ScoldColors.SurfaceElevated.copy(alpha = 0.90f)
                        else ScoldColors.GlassFillElevated.copy(alpha = if (isLightHero) 0.78f else 0.56f)
                        val secHeroInk = if (isLightHero) ScoldColors.TextPrimary else Color.White
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .height(44.dp)
                                    .clip(CircleShape)
                                    .background(primaryBg, CircleShape)
                                    .border(0.9.dp, Color.White.copy(alpha = if (isSolidHero) 0.18f else 0.34f), CircleShape)
                                    .liquidClickable(pressedScale = 0.94f, haptic = true) { onHeroPlay(item) }
                                    .padding(horizontal = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = ScoldColors.OnAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        "Watch Now",
                                        color = ScoldColors.OnAccent,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            if (!isMinimal) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (inMyList) ScoldColors.Crimson.copy(alpha = if (isSolidHero) 0.92f else 0.34f) else secHeroFill,
                                            CircleShape
                                        )
                                        .border(
                                            0.9.dp,
                                            if (inMyList) ScoldColors.CrimsonBright.copy(alpha = 0.78f) else ScoldColors.Border.copy(alpha = 0.75f),
                                            CircleShape
                                        )
                                        .adaptiveGlassSheen(cornerRadius = 22.dp, topAlpha = 0.18f, isLight = isLightHero)
                                        .liquidClickable(pressedScale = 0.90f, haptic = true) { onToggleMyList(item) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        if (inMyList) Icons.Rounded.Check else Icons.Rounded.Add,
                                        contentDescription = if (inMyList) "Saved" else "Add to Watchlist",
                                        tint = if (inMyList) (if (isSolidHero) ScoldColors.OnAccent else ScoldColors.CrimsonBright) else secHeroInk,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(secHeroFill, CircleShape)
                                        .border(0.9.dp, ScoldColors.Border.copy(alpha = 0.75f), CircleShape)
                                        .adaptiveGlassSheen(cornerRadius = 22.dp, topAlpha = 0.18f, isLight = isLightHero)
                                        .liquidClickable(pressedScale = 0.90f, haptic = true) { onItemClick(item) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Info,
                                        contentDescription = "Details",
                                        tint = secHeroInk,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Customizable Hero Slide Indicators (Pill / Dash / Dots / Hidden)
        if (items.size > 1 && settings.homeHeroIndicator != "Hidden") {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(items.size) { index ->
                    val selected = pagerState.currentPage == index
                    when (settings.homeHeroIndicator) {
                        "Dots" -> Box(
                            modifier = Modifier
                                .size(if (selected) 8.dp else 5.5.dp)
                                .clip(CircleShape)
                                .background(if (selected) Color.White else Color.White.copy(alpha = 0.32f))
                        )
                        "Dash" -> Box(
                            modifier = Modifier
                                .width(18.dp)
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(if (selected) Color.White.copy(alpha = 0.92f) else Color.White.copy(alpha = 0.26f))
                        )
                        else -> Box( // "Pill"
                            modifier = Modifier
                                .width(if (selected) 24.dp else 7.dp)
                                .height(4.5.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) ScoldColors.AccentBrush
                                    else Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.28f)))
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroMetaChip(
    text: String,
    accent: Boolean = false,
    gold: Boolean = false
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(
                when {
                    accent -> ScoldColors.Crimson.copy(alpha = 0.32f)
                    else -> Color(0x8A0D111A)
                }
            )
            .border(
                0.7.dp,
                when {
                    accent -> ScoldColors.CrimsonBright.copy(alpha = 0.65f)
                    gold -> ScoldColors.Gold.copy(alpha = 0.50f)
                    else -> Color.White.copy(alpha = 0.24f)
                },
                CircleShape
            )
            .padding(horizontal = 9.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = when {
                gold -> ScoldColors.Gold
                accent -> Color.White
                else -> Color.White.copy(alpha = 0.90f)
            }
        )
    }
}

@Composable
private fun ReferenceSectionHeader(
    title: String,
    itemCount: Int = 0,
    headerStyle: String = "Accent Bar",
    showViewMore: Boolean = true,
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
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (headerStyle == "Accent Bar") {
                Box(
                    modifier = Modifier
                        .width(3.5.dp)
                        .height(18.dp)
                        .clip(CircleShape)
                        .background(ScoldColors.AccentBrush)
                )
            }
            Text(
                text = if (headerStyle == "Minimal") title.uppercase() else title,
                fontSize = if (headerStyle == "Minimal") 13.sp else 18.sp,
                fontWeight = if (headerStyle == "Minimal") FontWeight.ExtraBold else FontWeight.Bold,
                letterSpacing = if (headerStyle == "Minimal") 1.1.sp else (-0.2).sp,
                color = if (headerStyle == "Minimal") secondaryColor else textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (itemCount > 0 && headerStyle == "Accent Bar") {
                Text(
                    text = "$itemCount",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ScoldColors.TextMuted
                )
            }
        }

        if (showViewMore) {
            if (headerStyle == "Pill" || headerStyle == "Accent Bar") {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(ScoldColors.GlassFillElevated.copy(alpha = if (ScoldColors.isLightMode) 0.85f else 0.65f))
                        .border(0.7.dp, ScoldColors.Border, CircleShape)
                        .adaptiveGlassSheen(cornerRadius = 14.dp, topAlpha = 0.14f)
                        .clickable(onClick = onViewMore)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (headerStyle == "Pill") "See All" else "View more",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textColor.copy(alpha = 0.88f)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "View more",
                            tint = textColor.copy(alpha = 0.78f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            } else {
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
    }
}

/**
 * Immersive Keep Watching card supporting BOTH Wide Backdrop (16:9 Apple TV+ style)
 * and Portrait (2:3 classic) styles with glowing Liquid Glass progress overlay.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ReferenceKeepWatchingCard(
    item: ContinueWatchingItem,
    keepWatchingStyle: String,
    cornerRadius: androidx.compose.ui.unit.Dp,
    primaryText: Color,
    secondaryText: Color,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val wideBackdrop = keepWatchingStyle != "Portrait"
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

    val shape = RoundedCornerShape(cornerRadius)
    val cardWidth = if (wideBackdrop) 224.dp else 146.dp
    val ratio = if (wideBackdrop) 16f / 9f else 2f / 3f
    val imageUrl = when (keepWatchingStyle) {
        "Portrait" -> item.posterUrl ?: item.backgroundUrl
        else -> item.backgroundUrl ?: item.posterUrl
    }
    Column(
        modifier = Modifier
            .width(cardWidth)
            .clip(shape)
            .liquidCombinedClickable(
                pressedScale = 0.95f,
                haptic = true,
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(ratio)
                .adaptiveShadow(elevation = 14.dp, shape = shape, ambientAlpha = 0.68f, spotAlpha = 0.85f)
                .clip(shape)
                .border(0.8.dp, Color.White.copy(alpha = 0.20f), shape)
                .adaptiveGlassSheen(cornerRadius = cornerRadius, topAlpha = 0.14f)
        ) {
            ScoldImage(
                url = imageUrl,
                contentDescription = item.title,
                sizePx = if (wideBackdrop) 640 else 460,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (wideBackdrop) 62.dp else 44.dp)
                    .align(Alignment.BottomCenter)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC000000))))
            )

            if (remainingLine != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xAA0C1018))
                        .border(0.5.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                        .padding(horizontal = 7.dp, vertical = 2.5.dp)
                ) {
                    Text(
                        text = remainingLine,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 9.dp)
                    .height(3.5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.26f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(item.progress.coerceIn(0.04f, 1f))
                        .height(3.5.dp)
                        .clip(CircleShape)
                        .background(ScoldColors.AccentBrush)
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
            fontSize = 11.5.sp,
            color = secondaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Fully customizable Home rail card supporting Poster 2:3 / Backdrop 16:9 / Square,
 * 3 sizes, custom corner radius, 3 title positions (Below / Overlay / Hidden),
 * toggleable Quality / Rating / Provider / Year badges, and Top-10 glass rank numbers.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ReferencePosterCard(
    item: MediaItem,
    settings: ScoldSettings,
    rankNumber: Int? = null,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val badge = if (settings.homeCardShowQuality) remember(item.quality) { normalizeQualityBadge(item.quality) } else null
    val aspect = when (settings.homeCardStyle) {
        "Backdrop 16:9" -> 16f / 9f
        "Square" -> 1f
        else -> 2f / 3f
    }
    val cardWidth = when (settings.homeCardStyle) {
        "Backdrop 16:9" -> when (settings.homeCardSize) {
            "Compact" -> 176.dp
            "Large" -> 236.dp
            else -> 206.dp
        }
        "Square" -> when (settings.homeCardSize) {
            "Compact" -> 118.dp
            "Large" -> 160.dp
            else -> 138.dp
        }
        else -> when (settings.homeCardSize) {
            "Compact" -> 108.dp
            "Large" -> 146.dp
            else -> 126.dp
        }
    }
    val radius = settings.homeCardCornerRadius.dp
    val shape = RoundedCornerShape(radius)
    val imageUrl = if (settings.homeCardStyle == "Backdrop 16:9") {
        item.backgroundUrl ?: item.posterUrl
    } else {
        item.posterUrl ?: item.backgroundUrl
    }
    val sizeMod = if (modifier === Modifier) Modifier.width(cardWidth) else modifier
    Column(
        modifier = sizeMod
            .clip(shape)
            .liquidCombinedClickable(
                pressedScale = 0.95f,
                haptic = true,
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(aspect)
                .adaptiveShadow(elevation = 14.dp, shape = shape, ambientAlpha = 0.68f, spotAlpha = 0.85f)
                .clip(shape)
                .border(0.75.dp, Color.White.copy(alpha = 0.16f), shape)
        ) {
            ScoldImage(
                url = imageUrl,
                headers = item.posterHeaders,
                contentDescription = item.title,
                sizePx = if (settings.homeCardStyle == "Backdrop 16:9") 600 else 440,
                modifier = Modifier.fillMaxSize()
            )

            // Top-left Quality / Rank Badge
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(7.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (rankNumber != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(ScoldColors.AccentBrush)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "#$rankNumber",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
                if (badge != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xC20C1018))
                            .border(0.5.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = badge,
                            color = Color.White,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Top-right Rating Badge
            if (settings.homeCardShowRating && !item.rating.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(7.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xC20C1018))
                        .border(0.5.dp, ScoldColors.Gold.copy(alpha = 0.42f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 5.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        Icons.Rounded.Star,
                        contentDescription = null,
                        tint = ScoldColors.Gold,
                        modifier = Modifier.size(10.dp)
                    )
                    Text(
                        text = item.rating,
                        color = Color.White,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Optional Overlay Title
            if (settings.homeCardTitlePosition == "Overlay") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xD9000000))))
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Column {
                        Text(
                            text = item.title,
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val meta = buildList {
                            if (settings.homeCardShowYear && item.year != null) add(item.year.toString())
                            if (settings.homeCardShowProvider && item.providerName.isNotBlank()) add(item.providerName)
                        }.joinToString(" · ")
                        if (meta.isNotBlank()) {
                            Text(
                                text = meta,
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 9.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        if (settings.homeCardTitlePosition == "Below") {
            Spacer(Modifier.height(6.dp))
            Text(
                text = item.title,
                color = ScoldColors.TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val meta = buildList {
                if (settings.homeCardShowYear && item.year != null) add(item.year.toString())
                if (settings.homeCardShowProvider && item.providerName.isNotBlank()) add(item.providerName)
            }.joinToString(" · ")
            if (meta.isNotBlank()) {
                Text(
                    text = meta,
                    color = ScoldColors.TextSecondary,
                    fontSize = 10.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
    iconUrl: String? = null,
    localIconRes: Int? = null,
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
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        when {
                            localIconRes != null -> Color.Transparent
                            !isAllIcon && !iconUrl.isNullOrBlank() -> Color.White.copy(alpha = 0.08f)
                            else -> accentColor.copy(alpha = 0.20f)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (localIconRes != null) {
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(id = localIconRes),
                        contentDescription = label,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp))
                    )
                } else if (isAllIcon) {
                    Icon(
                        Icons.Rounded.GridView,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(19.dp)
                    )
                } else {
                    com.scold.app.ui.components.ProviderPngIcon(
                        iconUrl = iconUrl,
                        contentDescription = label,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(5.dp)
                    ) {
                        Text(
                            text = label.take(2).uppercase(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = accentColor
                        )
                    }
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
                if (ScoldColors.gradientsEnabled) {
                    Brush.verticalGradient(listOf(ScoldColors.SurfaceElevated, ScoldColors.Background))
                } else {
                    Brush.verticalGradient(listOf(ScoldColors.Background, ScoldColors.Background))
                }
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
                    color = Color(0xFF1D1713),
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
                            color = Color(0xFF211A15),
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

/**
 * Sleek 3-section sliding capsule pill matching Image 8 (`Movies | Series | Anime`),
 * supporting both tap and iOS-style horizontal finger-drag scrubbing, dynamically themed
 * from ALL Settings Appearance options.
 */
@Composable
private fun HomeCategorySlidingPill(
    categories: List<String> = emptyList(),
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val options = remember(categories) {
        categories.filter { it.isNotBlank() }.distinct().ifEmpty { listOf("Movies", "Series", "Anime") }
    }
    val selectedIndex = options.indexOfFirst { it.equals(selectedCategory, ignoreCase = true) }
    val hasSelection = selectedIndex >= 0
    val safeTarget = if (hasSelection) selectedIndex.toFloat() else 0f

    var isDragging by remember { mutableStateOf(false) }
    var slideAnimated by remember { mutableStateOf(false) }
    var dragPos by remember { mutableFloatStateOf(safeTarget) }
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current

    val animatedPos by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isDragging) dragPos else safeTarget,
        animationSpec = when {
            isDragging -> androidx.compose.animation.core.spring(dampingRatio = 0.95f, stiffness = 1200f)
            slideAnimated -> LiquidMotion.SpringDockStretch
            else -> androidx.compose.animation.core.snap()
        },
        finishedListener = {
            if (!isDragging) slideAnimated = false
        },
        label = "home_cat_pos"
    )

    val isLight = ScoldColors.isLightMode
    val surfaceStyle = ScoldColors.surfaceStyle
    val gradOn = ScoldColors.gradientsEnabled
    val glowOn = ScoldColors.glowEnabled
    val glowAmt = ScoldColors.glowIntensity.coerceIn(0f, 2f)
    val sheenOn = ScoldColors.opticalSheenEnabled
    val isAmoled = ScoldColors.isAmoledMode
    val pearl = ScoldColors.GlassPearlHighlight
    val amber = ScoldColors.GlassAmberRim
    val isSolid = surfaceStyle == "Solid"
    val capsuleShape = CircleShape

    val thumbBg = when {
        isSolid -> Brush.verticalGradient(listOf(ScoldColors.Crimson, ScoldColors.Crimson))
        surfaceStyle == "Soft Glass" -> if (isLight) {
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.96f), Color(0xFFEEF2F8).copy(alpha = 0.90f)))
        } else {
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.24f), Color(0xFFE2E8F0).copy(alpha = 0.14f)))
        }
        surfaceStyle == "Smoky Glass" -> if (isLight) {
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.94f), Color(0xFFE7EBF2).copy(alpha = 0.88f)))
        } else {
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.12f)))
        }
        isLight -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.96f), Color(0xFFF3F6FA).copy(alpha = 0.90f)))
        gradOn && glowOn && glowAmt > 0.04f -> Brush.verticalGradient(
            listOf(
                pearl.copy(alpha = 0.24f),
                ScoldColors.Crimson.copy(alpha = (0.14f * glowAmt).coerceAtMost(0.26f))
            )
        )
        isAmoled -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.20f), Color.White.copy(alpha = 0.11f)))
        else -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.12f)))
    }
    val activePillRim = when {
        isSolid -> Brush.verticalGradient(listOf(ScoldColors.CrimsonBright.copy(alpha = 0.55f), ScoldColors.Crimson.copy(alpha = 0.45f)))
        isLight -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.95f), Color(0xFF94A3B8).copy(alpha = 0.26f)))
        glowOn && glowAmt > 0.04f -> Brush.verticalGradient(
            listOf(
                pearl.copy(alpha = 0.44f),
                ScoldColors.CrimsonBright.copy(alpha = (0.28f * glowAmt).coerceAtMost(0.55f))
            )
        )
        else -> Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.36f),
                amber.copy(alpha = 0.14f),
                Color.White.copy(alpha = 0.08f)
            )
        )
    }
    val activeTextInk = if (isSolid) ScoldColors.OnAccent else ScoldColors.TextPrimary
    val inactiveTextInk = ScoldColors.TextSecondary

    val stretch = (kotlin.math.abs(animatedPos - (if (isDragging) dragPos else safeTarget)).coerceIn(0f, 1.3f) * 0.42f) +
        (if (isDragging) 0.16f else 0f)
    val thumbScaleX = 1f + stretch * 0.22f
    val thumbScaleY = (1f - stretch * 0.08f).coerceAtLeast(0.88f)

    Box(
        modifier = modifier
            .height(44.dp)
            .unifiedGlassSurface(
                shape = capsuleShape,
                cornerRadiusForSheen = 22.dp,
                elevated = false,
                preferRefraction = false,
                borderWidth = 0.85.dp
            )
            .padding(4.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(options) {
                    val slotW = (size.width / options.size.toFloat()).coerceAtLeast(1f)
                    detectHorizontalDragGestures(
                        onDragStart = { off ->
                            isDragging = true
                            slideAnimated = true
                            dragPos = ((off.x / slotW) - 0.5f).coerceIn(0f, (options.size - 1).toFloat())
                        },
                        onDragEnd = {
                            val idx = kotlin.math.round(dragPos).toInt().coerceIn(0, options.lastIndex)
                            isDragging = false
                            slideAnimated = true
                            val picked = options[idx]
                            if (!selectedCategory.equals(picked, ignoreCase = true)) {
                                onSelectCategory(picked)
                            }
                        },
                        onDragCancel = {
                            isDragging = false
                            slideAnimated = false
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val nextPos = ((change.position.x / slotW) - 0.5f).coerceIn(0f, (options.size - 1).toFloat())
                            if (kotlin.math.round(nextPos).toInt() != kotlin.math.round(dragPos).toInt()) {
                                runCatching { haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove) }
                            }
                            dragPos = nextPos
                        }
                    )
                }
        ) {
            val slotW = maxWidth / options.size.coerceAtLeast(1)
            if (hasSelection || isDragging) {
                Box(
                    modifier = Modifier
                        .offset(x = slotW * animatedPos)
                        .width(slotW)
                        .fillMaxHeight()
                        .graphicsLayer {
                            scaleX = thumbScaleX
                            scaleY = thumbScaleY
                        }
                        .clip(capsuleShape)
                        .background(thumbBg, capsuleShape)
                        .let { m ->
                            if (sheenOn && !isSolid) {
                                m.adaptiveGlassSheen(cornerRadius = 20.dp, topAlpha = if (isLight) 0.28f else 0.16f, isLight = isLight)
                            } else m
                        }
                        .border(0.75.dp, activePillRim, capsuleShape)
                )
            }
            Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                options.forEachIndexed { idx, label ->
                    val isSelected = if (isDragging) kotlin.math.round(dragPos).toInt() == idx else idx == selectedIndex
                    val ink by androidx.compose.animation.animateColorAsState(
                        targetValue = if (isSelected) activeTextInk else inactiveTextInk,
                        animationSpec = tween(150),
                        label = "home_cat_ink_$idx"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(capsuleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                slideAnimated = true
                                runCatching { haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove) }
                                onSelectCategory(label)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = ink,
                            style = com.scold.app.ui.theme.ScoldType.TileLabel.copy(
                                fontSize = if (options.size >= 5) 11.sp else 12.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Exact OTT Categories row matching the attached reference screenshot:
 * Separate rounded pills + optional circular chevron dropdown button
 * that reveals all additional categories. Fully customizable in Settings -> Home Screen.
 */
@Composable
private fun OttCategoryPillsBar(
    categories: List<String>,
    selectedCategory: String,
    settings: ScoldSettings,
    onSelectCategory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val allExtraCategories = remember {
        listOf("All", "Originals", "TV Shows", "Sports", "Movies", "Series", "Anime", "Live")
    }
    val visibleList = remember(categories) {
        categories.filter { it.isNotBlank() }.distinct().ifEmpty { listOf("Originals", "TV Shows", "Sports", "Movies") }
    }

    val pillRadiusDp = settings.homeCategoryPillRadius.coerceIn(6, 28).dp
    val pillShape = RoundedCornerShape(pillRadiusDp)
    val pillHeight = settings.homeCategoryPillHeight.coerceIn(30, 46).dp
    val alpha = settings.homeCategoryPillAlpha.coerceIn(0f, 0.85f)
    val isLight = ScoldColors.isLightMode
    val surfaceStyle = ScoldColors.surfaceStyle
    val gradOn = ScoldColors.gradientsEnabled
    val glowOn = ScoldColors.glowEnabled
    val sheenOn = ScoldColors.opticalSheenEnabled
    val isAmoled = ScoldColors.isAmoledMode
    val pearl = ScoldColors.GlassPearlHighlight
    val amber = ScoldColors.GlassAmberRim
    val style = settings.homeCategoryBarStyle

    val baseFillBrush = when {
        style == "Outline Only" -> Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
        style == "Solid Pills" -> {
            val c = if (isLight) Color(0xFFE6E9F0) else Color(0xFF23252C)
            Brush.verticalGradient(listOf(c, c))
        }
        surfaceStyle == "Solid" -> Brush.verticalGradient(listOf(ScoldColors.SurfaceElevated, ScoldColors.SurfaceElevated))
        surfaceStyle == "Soft Glass" -> if (isLight) {
            Brush.verticalGradient(listOf(Color(0xE0FFFFFF), Color(0xCCEDF1F7)))
        } else {
            Brush.verticalGradient(listOf(Color.White.copy(alpha = (alpha * 0.72f).coerceIn(0.10f, 0.22f)), Color(0xFFE2E8F0).copy(alpha = (alpha * 0.40f).coerceIn(0.06f, 0.14f))))
        }
        surfaceStyle == "Smoky Glass" -> if (isLight) {
            Brush.verticalGradient(listOf(Color(0xE4F3F5F8), Color(0xD8E6E9EF)))
        } else {
            Brush.verticalGradient(listOf(Color(0xCC2A2D33), Color(0xD41B1D21)))
        }
        surfaceStyle == "Frosted Glass" -> Brush.verticalGradient(
            listOf(ScoldColors.SurfaceElevated.copy(alpha = (alpha + 0.56f).coerceIn(0.65f, 0.92f)), ScoldColors.Surface.copy(alpha = (alpha + 0.50f).coerceIn(0.60f, 0.88f)))
        )
        isAmoled -> Brush.verticalGradient(listOf(Color(0xDA060609), Color(0xE6000000)))
        isLight -> Brush.verticalGradient(listOf(ScoldColors.GlassFillElevated.copy(alpha = 0.84f), ScoldColors.Surface.copy(alpha = 0.72f)))
        else -> Brush.verticalGradient(
            listOf(
                ScoldColors.GlassFillElevated.copy(alpha = (alpha + 0.42f).coerceIn(0.36f, 0.78f)),
                ScoldColors.GlassWarmTint.copy(alpha = (alpha + 0.34f).coerceIn(0.28f, 0.72f))
            )
        )
    }
    val selectedFillBrush = when {
        style == "Outline Only" -> Brush.verticalGradient(listOf(ScoldColors.Crimson.copy(alpha = 0.18f), ScoldColors.Crimson.copy(alpha = 0.14f)))
        style == "Solid Pills" -> {
            val c = if (isLight) Color(0xFF111318) else Color.White
            Brush.verticalGradient(listOf(c, c))
        }
        surfaceStyle == "Solid" -> Brush.verticalGradient(listOf(ScoldColors.Crimson, ScoldColors.Crimson))
        isLight -> Brush.verticalGradient(listOf(Color(0xFF14161C), Color(0xFF0A0C10)))
        gradOn && glowOn -> ScoldColors.buildGradientBrush(listOf(pearl.copy(alpha = 0.96f), Color(0xFFE6EAF2).copy(alpha = 0.88f)))
        else -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.94f), Color(0xFFECEFF4).copy(alpha = 0.88f)))
    }
    val unselectedBorderBrush = if (settings.homeCategoryShowBorder) {
        when (surfaceStyle) {
            "Soft Glass" -> Brush.verticalGradient(listOf(Color.White.copy(alpha = if (isLight) 0.92f else 0.34f), Color.White.copy(alpha = 0.08f)))
            "Solid" -> Brush.verticalGradient(listOf(ScoldColors.Border, ScoldColors.Border))
            else -> if (gradOn && sheenOn) {
                Brush.linearGradient(listOf(pearl.copy(alpha = if (isLight) 0.90f else 0.44f), amber.copy(alpha = 0.22f), pearl.copy(alpha = 0.20f)))
            } else {
                Brush.verticalGradient(listOf(if (isLight) Color(0x330E1117) else Color.White.copy(alpha = 0.24f), if (isLight) Color(0x180E1117) else Color.White.copy(alpha = 0.10f)))
            }
        }
    } else null
    val selectedBorderBrush = if (settings.homeCategoryShowBorder) {
        Brush.verticalGradient(
            listOf(
                if (style == "Outline Only") ScoldColors.CrimsonBright else Color.White.copy(alpha = 0.88f),
                if (style == "Outline Only") ScoldColors.Crimson else Color.White.copy(alpha = 0.45f)
            )
        )
    } else null

    val unselectedTextColor = if (isLight) ScoldColors.TextPrimary else Color.White.copy(alpha = 0.94f)
    val selectedTextColor = when {
        style == "Outline Only" -> if (isLight) ScoldColors.Crimson else Color.White
        surfaceStyle == "Solid" -> Color.White
        isLight -> Color.White
        else -> Color(0xFF0F1116)
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (visibleList.size > 4) {
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(visibleList, key = { it }) { label ->
                    val isSelected = selectedCategory.equals(label, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .height(pillHeight)
                            .clip(pillShape)
                            .background(if (isSelected) selectedFillBrush else baseFillBrush, pillShape)
                            .let { m ->
                                if (sheenOn && style != "Outline Only" && surfaceStyle != "Solid") {
                                    m.adaptiveGlassSheen(cornerRadius = pillRadiusDp, topAlpha = 0.18f, isLight = isLight && !isSelected)
                                } else m
                            }
                            .let { m ->
                                val b = if (isSelected) selectedBorderBrush else unselectedBorderBrush
                                if (b != null) m.border(if (style == "Outline Only" && !isSelected) 1.1.dp else 0.85.dp, b, pillShape) else m
                            }
                            .liquidClickable(pressedScale = 0.94f, haptic = true) { onSelectCategory(label) }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) selectedTextColor else unselectedTextColor,
                            fontSize = 12.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                visibleList.forEach { label ->
                    val isSelected = selectedCategory.equals(label, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(pillHeight)
                            .clip(pillShape)
                            .background(if (isSelected) selectedFillBrush else baseFillBrush, pillShape)
                            .let { m ->
                                if (sheenOn && style != "Outline Only" && surfaceStyle != "Solid") {
                                    m.adaptiveGlassSheen(cornerRadius = pillRadiusDp, topAlpha = 0.18f, isLight = isLight && !isSelected)
                                } else m
                            }
                            .let { m ->
                                val b = if (isSelected) selectedBorderBrush else unselectedBorderBrush
                                if (b != null) m.border(if (style == "Outline Only" && !isSelected) 1.1.dp else 0.85.dp, b, pillShape) else m
                            }
                            .liquidClickable(pressedScale = 0.94f, haptic = true) { onSelectCategory(label) }
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) selectedTextColor else unselectedTextColor,
                            fontSize = 12.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        if (settings.homeCategoryShowChevron) {
            Box {
                Box(
                    modifier = Modifier
                        .size(pillHeight)
                        .clip(CircleShape)
                        .background(baseFillBrush, CircleShape)
                        .let { m ->
                            if (sheenOn && style != "Outline Only" && surfaceStyle != "Solid") {
                                m.adaptiveGlassSheen(cornerRadius = pillHeight / 2f, topAlpha = 0.20f, isLight = isLight)
                            } else m
                        }
                        .let { m ->
                            if (unselectedBorderBrush != null) {
                                m.border(if (style == "Outline Only") 1.1.dp else 0.85.dp, unselectedBorderBrush, CircleShape)
                            } else m
                        }
                        .liquidClickable(pressedScale = 0.92f, haptic = true) { menuExpanded = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "All categories",
                        tint = unselectedTextColor,
                        modifier = Modifier.size(19.dp)
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = ScoldColors.SurfaceElevated
                ) {
                    allExtraCategories.forEach { cat ->
                        val active = selectedCategory.equals(cat, ignoreCase = true) ||
                            (cat == "All" && (selectedCategory.isBlank() || selectedCategory.equals("All", true)))
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = cat,
                                    color = if (active) ScoldColors.CrimsonBright else ScoldColors.TextPrimary,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 13.5.sp
                                )
                            },
                            trailingIcon = if (active) {
                                {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = ScoldColors.CrimsonBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            onClick = {
                                menuExpanded = false
                                onSelectCategory(cat)
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Exact OTT "Showcase Card" Peek Hero Carousel matching the attached reference screenshot:
 * - Adjacent cards peek on the left & right edges (toggleable & width-configurable)
 * - Rounded rectangle card with crisp border, smooth dark fade into deep lower area
 * - Centered accent eyebrow badge (e.g. LATEST RELEASE / LATEST EPISODE) + thin horizontal divider
 * - Title PNG logo / bold 2-line headline / both (configurable)
 * - Clean metadata line (no quality tags)
 * - Centered solid white rounded-rectangle "Watch Now" button + square outlined "+" watchlist button
 */
@Composable
private fun ShowcaseHeroCarousel(
    items: List<MediaItem>,
    heroLogoUrls: Map<String, String> = emptyMap(),
    myListIds: Set<String>,
    settings: ScoldSettings,
    scrollParallaxProvider: () -> Float,
    hasTopCategoryBar: Boolean,
    hasTopChrome: Boolean,
    onItemClick: (MediaItem) -> Unit,
    onItemLongClick: (MediaItem) -> Unit = {},
    onHeroPlay: (MediaItem) -> Unit,
    onToggleMyList: (MediaItem) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { items.size })
    val reducedMotion = rememberReducedMotion()

    LaunchedEffect(items.size, pagerState.isScrollInProgress, reducedMotion, settings.homeHeroAutoSlide, settings.homeHeroSlideSeconds) {
        if (items.size > 1 && settings.homeHeroAutoSlide && !pagerState.isScrollInProgress && !reducedMotion) {
            delay(settings.homeHeroSlideSeconds.coerceIn(4, 12) * 1000L)
            pagerState.animateScrollToPage((pagerState.currentPage + 1) % items.size)
        }
    }

    val cardHeight = when (settings.homeHeroHeight) {
        "Compact" -> 380.dp
        "Standard" -> 440.dp
        "Full" -> 560.dp
        else -> 500.dp // Immersive
    }
    val peekDp = if (settings.homeHeroPeekEnabled && items.size > 1) settings.homeHeroPeekPaddingDp.coerceIn(0, 40).dp else 14.dp
    val spacingDp = settings.homeHeroCardSpacingDp.coerceIn(4, 24).dp
    val cornerDp = settings.homeHeroCardCornerRadius.coerceIn(0, 32).dp
    val cardShape = RoundedCornerShape(cornerDp)
    val vig = settings.homeHeroVignette.coerceIn(0.40f, 1.0f)

    val badgeAccent = when (settings.homeHeroBadgeColor) {
        "Theme Accent" -> ScoldColors.CrimsonBright
        "White" -> Color.White
        "Cyan" -> Color(0xFF38BDF8)
        "Crimson" -> Color(0xFFFB7185)
        else -> Color(0xFFF5B942) // Gold (exact match to screenshot)
    }

    val bottomPanelBase = if (settings.homeHeroBottomAreaSolid) Color(0xFF0A0B0F) else Color(0xE608090D)
    val topPaddingModifier = if (hasTopCategoryBar) {
        Modifier.padding(top = 0.dp)
    } else {
        Modifier.statusBarsPadding().padding(top = if (hasTopChrome) 58.dp else 10.dp)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(topPaddingModifier),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = peekDp),
            pageSpacing = spacingDp,
            beyondViewportPageCount = 1,
            key = { "${it}_${items[it].id}" },
            modifier = Modifier
                .fillMaxWidth()
                .height(cardHeight)
        ) { page ->
            val item = items[page]
            val inMyList = item.id in myListIds
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).let {
                kotlin.math.abs(it).coerceIn(0f, 1f)
            }
            val cardScale = 1f - (pageOffset * 0.035f)
            val cardAlpha = 1f - (pageOffset * 0.35f)

            val badgeText = when (settings.homeHeroBadgeText) {
                "Auto" -> when {
                    item.type.contains("tv", true) || item.type.contains("series", true) -> "LATEST EPISODE"
                    item.year != null && item.year >= 2025 -> "LATEST RELEASE"
                    else -> "FEATURED"
                }
                else -> settings.homeHeroBadgeText.uppercase()
            }

            val metaText = remember(item.tags, item.year, item.rating) {
                val parts = mutableListOf<String>()
                if (item.year != null) parts.add(item.year.toString())
                if (item.tags.isNotEmpty()) {
                    parts.add(item.tags.first())
                }
                item.rating?.takeIf { it.isNotBlank() }?.let { parts.add("★ $it") }
                parts.joinToString("  •  ")
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = cardScale
                        scaleY = cardScale
                        alpha = cardAlpha
                    }
                    .adaptiveShadow(elevation = 16.dp, shape = cardShape, ambientAlpha = 0.60f, spotAlpha = 0.72f)
                    .clip(cardShape)
                    .background(bottomPanelBase)
                    .then(
                        if (settings.homeHeroShowCardBorder) {
                            Modifier.border(
                                0.9.dp,
                                Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.08f))
                                ),
                                cardShape
                            )
                        } else Modifier
                    )
                    .liquidCombinedClickable(
                        pressedScale = 0.985f,
                        haptic = true,
                        onLongClick = { onItemLongClick(item) },
                        onClick = { onItemClick(item) }
                    )
            ) {
                // Full-bleed portrait artwork filling entire card with top alignment (prevents head cropping & bottom seam!)
                val usePortraitShowcase = settings.homeHeroPosterStyle == "Portrait"
                ScoldImage(
                    url = if (usePortraitShowcase) (item.posterUrl ?: item.backgroundUrl) else (item.backgroundUrl ?: item.posterUrl),
                    headers = item.posterHeaders,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    alignment = if (usePortraitShowcase || item.backgroundUrl.isNullOrBlank()) Alignment.TopCenter else Alignment.Center,
                    sizePx = 800,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val p = scrollParallaxProvider()
                            val ty = p * 0.30f
                            val overscan = if (size.height > 0f && p > 0.5f) {
                                1f + (p * 0.60f / size.height) + 0.02f
                            } else 1f
                            val depthZoom = (p / 1600f).coerceIn(0f, 0.08f)
                            translationY = ty
                            scaleX = overscan + depthZoom
                            scaleY = overscan + depthZoom
                        }
                )

                // Smooth full-height dark gradient melting artwork into lower card region (zero seam or line glitch)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.00f to Color.Transparent,
                                0.48f to Color.Transparent,
                                0.68f to bottomPanelBase.copy(alpha = (0.58f * vig).coerceAtMost(0.84f)),
                                0.84f to bottomPanelBase.copy(alpha = (0.88f * vig).coerceAtMost(0.96f)),
                                1.00f to bottomPanelBase.copy(alpha = if (settings.homeHeroBottomAreaSolid) 1f else 0.94f)
                            )
                        )
                )

                // Centered Bottom Content Stack — Title PNG first (bold text ONLY if unavailable), LATEST RELEASE below!
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .graphicsLayer {
                            val p = scrollParallaxProvider()
                            translationY = -p * 0.08f
                            alpha = (1f - (p / 950f)).coerceIn(0.65f, 1f)
                        }
                        .padding(horizontal = 22.dp)
                        .padding(bottom = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Title PNG (bold text fallback ONLY if PNG is missing or fails to load)
                    val heroLogoUrl = heroLogoUrls[item.id]
                    val titleHeadline: @Composable () -> Unit = {
                        Text(
                            text = item.title,
                            color = Color.White,
                            fontSize = 22.sp,
                            lineHeight = 26.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                    when (settings.homeHeroTitleMode) {
                        "Text Only" -> titleHeadline()
                        else -> {
                            com.scold.app.ui.components.ScoldLogoImage(
                                url = heroLogoUrl,
                                title = item.title,
                                alignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth(0.74f)
                                    .heightIn(min = 38.dp, max = 72.dp),
                                fallback = titleHeadline
                            )
                        }
                    }

                    // Eyebrow Highlight Badge (e.g. LATEST RELEASE) + thin divider BELOW movie name PNG
                    if (settings.homeHeroShowBadge) {
                        Spacer(Modifier.height(8.dp))
                        if (settings.homeHeroShowBadgeDivider) {
                            Box(
                                modifier = Modifier
                                    .width(126.dp)
                                    .height(1.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color.Transparent,
                                                badgeAccent.copy(alpha = 0.65f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                            Spacer(Modifier.height(6.dp))
                        }
                        Text(
                            text = badgeText,
                            color = badgeAccent,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp,
                            maxLines = 1
                        )
                    }

                    // Optional Plot Synopsis
                    if (settings.homeHeroShowSynopsis && !item.plot.isNullOrBlank()) {
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = item.plot,
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                    }

                    // Clean Metadata Line (NO "Movie" type / NO quality tags)
                    if (settings.homeHeroShowMeta && metaText.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = metaText,
                            color = Color.White.copy(alpha = 0.80f),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Action Buttons Row (Watch Now + "+" Watchlist + Info) — theme-adaptive across ALL Appearance themes
                    if (settings.homeHeroShowButtons) {
                        Spacer(Modifier.height(16.dp))
                        val btnStyle = settings.homeHeroWatchButtonStyle
                        val surfaceStyle = ScoldColors.surfaceStyle
                        val isSolid = surfaceStyle == "Solid"
                        val isLight = ScoldColors.isLightMode
                        val gradOn = ScoldColors.gradientsEnabled
                        val btnShape = if (btnStyle == "Pill White") CircleShape else RoundedCornerShape(14.dp)
                        val btnBg = when (btnStyle) {
                            "Theme Accent" -> if (gradOn) ScoldColors.AccentBrush else Brush.verticalGradient(listOf(ScoldColors.Crimson, ScoldColors.Crimson))
                            "Glass Outline" -> if (isSolid) {
                                Brush.verticalGradient(listOf(ScoldColors.SurfaceElevated, ScoldColors.SurfaceElevated))
                            } else {
                                Brush.verticalGradient(
                                    listOf(
                                        ScoldColors.GlassFillElevated.copy(alpha = if (isLight) 0.78f else 0.62f),
                                        ScoldColors.GlassFill.copy(alpha = if (isLight) 0.62f else 0.44f)
                                    )
                                )
                            }
                            else -> if (isSolid) {
                                Brush.verticalGradient(listOf(ScoldColors.Crimson, ScoldColors.Crimson))
                            } else if (gradOn) {
                                ScoldColors.AccentBrush
                            } else {
                                Brush.verticalGradient(listOf(ScoldColors.Crimson, ScoldColors.Crimson))
                            }
                        }
                        val btnInk = when (btnStyle) {
                            "Glass Outline" -> if (isLight) ScoldColors.TextPrimary else Color.White
                            else -> ScoldColors.OnAccent
                        }
                        val btnBorder = when (btnStyle) {
                            "Glass Outline" -> BorderStroke(1.dp, ScoldColors.Border.copy(alpha = 0.85f))
                            else -> BorderStroke(0.85.dp, Color.White.copy(alpha = if (isSolid) 0.18f else 0.34f))
                        }
                        val secFill = if (isSolid) ScoldColors.SurfaceElevated.copy(alpha = 0.90f)
                        else ScoldColors.GlassFillElevated.copy(alpha = if (isLight) 0.78f else 0.56f)
                        val secInk = if (isLight) ScoldColors.TextPrimary else Color.White

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .height(48.dp)
                                    .widthIn(min = 168.dp)
                                    .clip(btnShape)
                                    .background(btnBg, btnShape)
                                    .border(btnBorder, btnShape)
                                    .liquidClickable(pressedScale = 0.95f, haptic = true) { onHeroPlay(item) }
                                    .padding(horizontal = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = btnInk,
                                        modifier = Modifier.size(21.dp)
                                    )
                                    Text(
                                        text = "Watch Now",
                                        color = btnInk,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            if (settings.homeHeroShowWatchlistBtn) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (inMyList) ScoldColors.Crimson.copy(alpha = if (isSolid) 0.92f else 0.30f) else secFill,
                                            RoundedCornerShape(14.dp)
                                        )
                                        .border(
                                            1.dp,
                                            if (inMyList) ScoldColors.CrimsonBright.copy(alpha = 0.78f) else ScoldColors.Border.copy(alpha = 0.75f),
                                            RoundedCornerShape(14.dp)
                                        )
                                        .liquidClickable(pressedScale = 0.90f, haptic = true) { onToggleMyList(item) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (inMyList) Icons.Rounded.Check else Icons.Rounded.Add,
                                        contentDescription = if (inMyList) "Saved" else "Add to Watchlist",
                                        tint = if (inMyList) (if (isSolid) ScoldColors.OnAccent else ScoldColors.CrimsonBright) else secInk,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            if (settings.homeHeroShowInfoBtn) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(secFill, RoundedCornerShape(14.dp))
                                        .border(1.dp, ScoldColors.Border.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
                                        .liquidClickable(pressedScale = 0.90f, haptic = true) { onItemClick(item) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = "Details",
                                        tint = secInk,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Optional Slide Indicator below Showcase Card
        if (items.size > 1 && settings.homeHeroIndicator != "Hidden") {
            Spacer(Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(items.size) { idx ->
                    val active = pagerState.currentPage == idx
                    val widthDp = when (settings.homeHeroIndicator) {
                        "Dash" -> if (active) 20.dp else 12.dp
                        "Dots" -> if (active) 7.dp else 6.dp
                        else -> if (active) 22.dp else 6.dp // Pill
                    }
                    Box(
                        modifier = Modifier
                            .height(if (settings.homeHeroIndicator == "Dash") 3.dp else 6.dp)
                            .width(widthDp)
                            .clip(CircleShape)
                            .background(if (active) badgeAccent else Color.White.copy(alpha = 0.28f))
                    )
                }
            }
        }
    }
}
