package com.scold.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import com.scold.app.data.model.ScoldSettings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import com.scold.app.ui.components.DockItemSpec
import com.scold.app.ui.components.GlassCircleButton
import com.scold.app.ui.components.LiquidAtmosphereBackdrop
import com.scold.app.ui.components.LiquidGlassDock
import com.scold.app.ui.components.LiquidGlassPanel
import com.scold.app.ui.components.glassBackdropSource
import com.scold.app.ui.components.liquidInnerSheen
import com.scold.app.ui.components.rememberReducedMotion
import com.scold.app.ui.screens.DetailsOverlay
import com.scold.app.ui.screens.ExtensionsScreen
import com.scold.app.ui.screens.HomeScreen
import com.scold.app.ui.screens.HomeSectionPageScreen
import com.scold.app.ui.screens.MyListScreen
import com.scold.app.ui.screens.PlayerOverlay
import com.scold.app.ui.screens.ProfileHubScreen
import com.scold.app.ui.screens.SearchScreen
import com.scold.app.ui.screens.SettingsScreen
import com.scold.app.ui.screens.openExternalPlayer
import com.scold.app.ui.state.ScoldViewModel
import com.scold.app.ui.theme.ScoldColors
import com.scold.app.ui.theme.ScoldTheme
import kotlinx.coroutines.delay

enum class ScoldTab(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
) {
    Home("Home", Icons.Outlined.Movie, Icons.Outlined.Movie),
    Search("Search", Icons.Outlined.Search, Icons.Outlined.Search),
    Library("Library", Icons.Outlined.BookmarkBorder, Icons.Outlined.BookmarkBorder)
}

private enum class SubOverlay { None, Repos, Settings, Profile }

class MainActivity : AppCompatActivity() {
    private val viewModel: ScoldViewModel by viewModels()
    private val isInPipModeState = androidx.compose.runtime.mutableStateOf(false)

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: android.content.res.Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPipModeState.value = isInPictureInPictureMode
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        com.lagradost.cloudstream3.CommonActivity.setActivityInstance(this)
        enableEdgeToEdge()
        handleRepoDeepLink(intent)

        setContent {
            val themeConfig by androidx.compose.runtime.produceState(initialValue = viewModel.uiState.value.settings) {
                viewModel.uiState.collect { st ->
                    val s = st.settings
                    if (s.accentTheme != value.accentTheme ||
                        s.themeMode != value.themeMode ||
                        s.uiSurfaceStyle != value.uiSurfaceStyle ||
                        s.gradientsEnabled != value.gradientsEnabled ||
                        s.glowEnabled != value.glowEnabled ||
                        s.opticalSheenEnabled != value.opticalSheenEnabled ||
                        s.glowIntensity != value.glowIntensity ||
                        s.glowSpread != value.glowSpread ||
                        s.shadowsEnabled != value.shadowsEnabled ||
                        s.gradientPreset != value.gradientPreset ||
                        s.gradientStyle != value.gradientStyle ||
                        s.glassColorTone != value.glassColorTone ||
                        s.glassRefractionStrength != value.glassRefractionStrength ||
                        s.liquidGlassConfig != value.liquidGlassConfig ||
                        s.dynamicColors != value.dynamicColors ||
                        s.backgroundStyle != value.backgroundStyle ||
                        s.fontScale != value.fontScale ||
                        s.uiDensity != value.uiDensity ||
                        s.highRefreshRate120Hz != value.highRefreshRate120Hz ||
                        s.dockStyle != value.dockStyle ||
                        s.dockSize != value.dockSize ||
                        s.dockShowLabels != value.dockShowLabels ||
                        s.dockIndicatorStyle != value.dockIndicatorStyle ||
                        s.dockTabAnimation != value.dockTabAnimation ||
                        s.dockLiquidStretch != value.dockLiquidStretch ||
                        s.dockJellyAnimation != value.dockJellyAnimation ||
                        s.dockShowSettingsGear != value.dockShowSettingsGear ||
                        s.dockHaptics != value.dockHaptics ||
                        s.dockOpacity != value.dockOpacity ||
                        s.dockCornerRadius != value.dockCornerRadius ||
                        s.dockBottomOffset != value.dockBottomOffset ||
                        s.dockHorizontalMargin != value.dockHorizontalMargin ||
                        s.dockBorderWidth != value.dockBorderWidth ||
                        s.toastPillStyle != value.toastPillStyle ||
                        s.streamingPrefs != value.streamingPrefs
                    ) {
                        value = s
                    }
                }
            }
            LaunchedEffect(themeConfig.highRefreshRate120Hz) {
                applyHighRefreshRate(themeConfig.highRefreshRate120Hz)
            }
            ScoldTheme(
                accentName = themeConfig.accentTheme,
                themeMode = themeConfig.themeMode,
                uiSurfaceStyle = themeConfig.uiSurfaceStyle,
                gradientsEnabled = themeConfig.gradientsEnabled,
                glowEnabled = themeConfig.glowEnabled,
                opticalSheenEnabled = themeConfig.opticalSheenEnabled,
                glowIntensity = themeConfig.glowIntensity,
                glowSpread = themeConfig.glowSpread,
                shadowsEnabled = themeConfig.shadowsEnabled,
                gradientPreset = themeConfig.gradientPreset,
                gradientStyle = themeConfig.gradientStyle,
                glassColorTone = themeConfig.glassColorTone,
                dynamicColors = themeConfig.dynamicColors,
                backgroundStyle = themeConfig.backgroundStyle,
                fontScaleMultiplier = themeConfig.fontScale,
                uiDensity = themeConfig.uiDensity,
                glassRefractionStrength = themeConfig.glassRefractionStrength,
                reducedMotionOverride = themeConfig.streamingPrefs.reducedMotion,
                listStaggerEnabled = themeConfig.streamingPrefs.listStaggerAnimations,
                hapticsEnabled = themeConfig.streamingPrefs.hapticFeedbackEnabled,
                statusBarBlurEnabled = themeConfig.streamingPrefs.showStatusBarProgressiveBlur
            ) {
                val isLight = ScoldColors.isLightMode
                LaunchedEffect(isLight) {
                    val controller = WindowCompat.getInsetsController(window, window.decorView)
                    controller.isAppearanceLightStatusBars = isLight
                    controller.isAppearanceLightNavigationBars = isLight
                }
                ScoldRootApp(viewModel = viewModel, isInPipMode = isInPipModeState.value)
            }
        }
    }

    internal fun applyHighRefreshRate(enabled: Boolean) {
        runCatching {
            val params = window.attributes
            if (!enabled) {
                params.preferredDisplayModeId = 0
                window.attributes = params
                return
            }
            val currentDisplay = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                display
            } else {
                @Suppress("DEPRECATION")
                windowManager.defaultDisplay
            } ?: return
            val activeMode = currentDisplay.mode
            val bestMode = currentDisplay.supportedModes
                .filter { it.physicalWidth == activeMode.physicalWidth && it.physicalHeight == activeMode.physicalHeight }
                .maxByOrNull { it.refreshRate }
            if (bestMode != null && bestMode.refreshRate > 61f) {
                params.preferredDisplayModeId = bestMode.modeId
                window.attributes = params
            }
        }
    }

    override fun onResume() {
        super.onResume()
        com.lagradost.cloudstream3.CommonActivity.setActivityInstance(this)
        runCatching { viewModel.onAppUpdatePermissionReturned() }
    }

    override fun onDestroy() {
        if (com.lagradost.cloudstream3.CommonActivity.activity === this) {
            com.lagradost.cloudstream3.CommonActivity.setActivityInstance(null)
        }
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleRepoDeepLink(intent)
    }

    private fun handleRepoDeepLink(intent: Intent?) {
        if (intent?.getBooleanExtra(com.scold.app.data.update.AppUpdateManager.EXTRA_OPEN_APP_UPDATE, false) == true) {
            intent.removeExtra(com.scold.app.data.update.AppUpdateManager.EXTRA_OPEN_APP_UPDATE)
            viewModel.openAppUpdateDialog()
            return
        }
        val data = intent?.dataString ?: return
        if (data.startsWith("cloudstreamrepo://", ignoreCase = true) ||
            data.startsWith("scoldrepo://", ignoreCase = true)
        ) {
            viewModel.addRepository(data)
        } else if (data.startsWith("stremio://", ignoreCase = true)) {
            viewModel.addStremioAddon(data)
        } else if (data.startsWith("scold://tmdb-auth", ignoreCase = true)) {
            val uri = intent.data
            val approved = uri?.getQueryParameter("approved")?.equals("true", ignoreCase = true) == true
            val denied = uri?.getQueryParameter("denied")?.equals("true", ignoreCase = true) == true
            val token = uri?.getQueryParameter("request_token").orEmpty()
            viewModel.completeTmdbBrowserAuth(token = token, approved = approved, denied = denied)
        }
    }
}

@Composable
private fun ScoldRootApp(viewModel: ScoldViewModel, isInPipMode: Boolean = false) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    var currentTab by remember { mutableStateOf(ScoldTab.Home) }
    var subOverlay by remember { mutableStateOf(SubOverlay.None) }
    val snackbarHostState = remember { SnackbarHostState() }
    val reducedMotion = rememberReducedMotion()

    var showLaunchSplash by remember { mutableStateOf(false) }
    var splashChecked by remember { mutableStateOf(false) }
    var previewingStartupAnim by remember { mutableStateOf(false) }

    var libraryInitialTab by remember { mutableStateOf(0) }
    var librarySavedTab by remember { mutableStateOf(0) }
    var libraryTabToken by remember { mutableStateOf(0) }
    var pendingSearchGenre by remember { mutableStateOf<String?>(null) }
    var searchGenreToken by remember { mutableStateOf(0) }
    var homeScrollToTopToken by remember { mutableStateOf(0) }
    val homeListState = rememberLazyListState()
    val searchGridState = rememberLazyGridState()

    val notificationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                runCatching { notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
            }
        }
    }

    LaunchedEffect(state.settingsLoaded, reducedMotion) {
        if (state.settingsLoaded && !splashChecked) {
            splashChecked = true
            showLaunchSplash = !reducedMotion && state.settings.startupAnimationEnabled
        }
    }
    LaunchedEffect(state.settings.startupAnimationEnabled) {
        if (!state.settings.startupAnimationEnabled && showLaunchSplash) {
            showLaunchSplash = false
        }
    }

    val showDetails = state.selectedDetails != null || state.isLoadingDetails || state.detailsError != null
    val showPlayer = state.playerRequest != null
    val showSectionPage = state.activeHomeSectionPage != null
    var isSearchSortSheetOpen by remember { mutableStateOf(false) }

    val hostActivity = context as? android.app.Activity
    LaunchedEffect(showPlayer, state.settings.fullscreenOrientation, state.settings.highRefreshRate120Hz) {
        if (showPlayer) {
            hostActivity?.window?.let { win ->
                val lp = win.attributes
                if (lp.preferredDisplayModeId != 0) {
                    lp.preferredDisplayModeId = 0
                    win.attributes = lp
                }
            }
            hostActivity?.requestedOrientation = when (state.settings.fullscreenOrientation) {
                "Landscape" -> android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                "Reverse" -> android.content.pm.ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE
                else -> android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            }
            hostActivity?.window?.let { win ->
                val controller = WindowCompat.getInsetsController(win, win.decorView)
                controller.systemBarsBehavior = androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            }
        } else {
            hostActivity?.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            if (hostActivity is MainActivity) {
                hostActivity.applyHighRefreshRate(state.settings.highRefreshRate120Hz)
            }
            hostActivity?.window?.let { win ->
                WindowCompat.getInsetsController(win, win.decorView)
                    .show(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    BackHandler(enabled = subOverlay != SubOverlay.None && !showDetails && !showPlayer && !showSectionPage) {
        subOverlay = SubOverlay.None
    }
    BackHandler(enabled = subOverlay == SubOverlay.None && currentTab != ScoldTab.Home && !showDetails && !showPlayer && !showSectionPage) {
        currentTab = ScoldTab.Home
    }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusMessage()
    }

    LaunchedEffect(state.pendingExternalStream) {
        val pending = state.pendingExternalStream ?: return@LaunchedEffect
        val (stream, title) = pending
        viewModel.clearPendingExternalStream()
        openExternalPlayer(context, stream, title)
    }

    val isLowEnd = remember { ScoldApp.instance.isLowEndDevice }
    val glassConfig = remember(
        state.settings.liquidGlassConfig,
        state.settings.glassRefractionStrength,
        state.settings.uiSurfaceStyle,
        ScoldColors.isLightMode,
        isLowEnd
    ) {
        com.scold.app.ui.components.LiquidGlassConfig.fromSettings(
            settings = state.settings,
            appIsLight = ScoldColors.isLightMode,
            isLowEndDevice = isLowEnd
        )
    }
    // Tier 0: Pure ambient background only (ZERO glass children inside -> strictly acyclic).
    val bgHazeState = remember { dev.chrisbanes.haze.HazeState() }
    // Tier 1: Composite background + active tab content (read ONLY by siblings outside AnimatedContent).
    val rootHazeState = remember { dev.chrisbanes.haze.HazeState() }
    val dockLayerBackdrop = com.kyant.backdrop.backdrops.rememberLayerBackdrop()

    com.scold.app.ui.components.ProvideLiquidGlassEnvironment(
        config = glassConfig,
        hazeState = rootHazeState,
        layerBackdrop = dockLayerBackdrop
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Tier 1 source wraps Tier 0 + AnimatedContent; dock/toasts/dialogs sit strictly OUTSIDE this Box.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .glassBackdropSource(
                        hazeState = rootHazeState,
                        layerBackdrop = dockLayerBackdrop,
                        config = glassConfig,
                        zIndex = 1f
                    )
            ) {
                // Tier 0 source: pure ambient backdrop with zero glass consumers inside.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .glassBackdropSource(
                            hazeState = bgHazeState,
                            layerBackdrop = null,
                            config = glassConfig,
                            zIndex = 0f
                        )
                ) {
                    LiquidAtmosphereBackdrop(subtleOrbs = true)
                }

                // Inside AnimatedContent, descendants consume Tier 0 (bgHazeState) — never Tier 1!
                com.scold.app.ui.components.ProvideLiquidGlassEnvironment(
                    config = glassConfig,
                    hazeState = bgHazeState,
                    layerBackdrop = null
                ) {
        AnimatedContent(
            targetState = currentTab,
            transitionSpec = {
                val forward = targetState.ordinal >= initialState.ordinal
                val s = state.settings
                val isUnified = s.dockStyle == "Unified Bar" || s.dockStyle == "Full Width"
                val hasGear = s.dockShowSettingsGear
                val totalCount = ScoldTab.entries.size
                val pivotX = when {
                    !hasGear -> (targetState.ordinal + 0.5f) / totalCount.toFloat()
                    isUnified -> (targetState.ordinal + 0.5f) / (totalCount + 1).toFloat()
                    else -> {
                        val pillFraction = 0.80f
                        val marginFraction = if (s.dockStyle == "Full Width") 0f else 0.04f
                        marginFraction + pillFraction * ((targetState.ordinal + 0.5f) / totalCount.toFloat())
                    }
                }.coerceIn(0.10f, 0.90f)
                val pivotOrigin = TransformOrigin(pivotX, 0.94f)
                if (reducedMotion) {
                    fadeIn(tween(100)) togetherWith fadeOut(tween(100))
                } else when (s.dockTabAnimation) {
                    "Fade" -> fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                    "iOS 27 Slide" -> (slideInHorizontally(
                        animationSpec = spring(dampingRatio = 0.78f, stiffness = 340f)
                    ) { w -> if (forward) w / 6 else -w / 6 } +
                        fadeIn(tween(210)) +
                        scaleIn(initialScale = 0.96f, animationSpec = spring(dampingRatio = 0.82f, stiffness = 320f))) togetherWith
                        (slideOutHorizontally(
                            animationSpec = spring(dampingRatio = 0.86f, stiffness = 380f)
                        ) { w -> if (forward) -w / 8 else w / 8 } +
                            fadeOut(tween(150)) +
                            scaleOut(targetScale = 0.97f, animationSpec = tween(150)))
                    else -> { // "Icon Expand" (default)
                        (scaleIn(
                            initialScale = 0.18f,
                            transformOrigin = pivotOrigin,
                            animationSpec = spring(dampingRatio = 0.80f, stiffness = 290f)
                        ) + fadeIn(tween(220))) togetherWith
                            (scaleOut(
                                targetScale = 0.94f,
                                transformOrigin = TransformOrigin(0.5f, 0.5f),
                                animationSpec = tween(160)
                            ) + fadeOut(tween(150)))
                    }
                }
            },
            label = "liquid_tab_transition"
        ) { tab ->
            when (tab) {
                ScoldTab.Home -> HomeScreen(
                    state = state,
                    onItemClick = viewModel::openDetails,
                    onHeroPlay = viewModel::openDetails,
                    onToggleMyList = viewModel::toggleMyList,
                    onSelectCategory = viewModel::selectHomeCategory,
                    onSelectProvider = viewModel::selectHomeProvider,
                    onRefresh = { viewModel.refreshHome() },
                    onNavigateToSearch = { currentTab = ScoldTab.Search },
                    onNavigateToRepos = { subOverlay = SubOverlay.Repos },
                    onNavigateToLibrary = {
                        libraryInitialTab = 0
                        libraryTabToken++
                        currentTab = ScoldTab.Library
                    },
                    onNavigateToHistory = {
                        libraryInitialTab = 1
                        libraryTabToken++
                        currentTab = ScoldTab.Library
                    },
                    onNavigateToProfile = { subOverlay = SubOverlay.Profile },
                    onNavigateToDiscover = { currentTab = ScoldTab.Search },
                    onSectionViewMore = viewModel::openHomeSectionPage,
                    onAddRepoShortcut = { url, verified ->
                        viewModel.addRepository(url, verifiedHint = verified)
                        subOverlay = SubOverlay.Repos
                    },
                    onAddOfficialRepo = {
                        viewModel.addRepository(ScoldSettings.OFFICIAL_CLOUDSTREAM_REPO_URL, verifiedHint = true)
                        subOverlay = SubOverlay.Repos
                    },
                    onRemoveContinueWatching = viewModel::removeContinueWatching,
                    onResumeContinueWatching = viewModel::resumeContinueWatchingDirect,
                    onChooseStream = viewModel::chooseStreamDirectly,
                    onResolveHeroLogos = viewModel::resolveHeroLogos,
                    onPrefetchLogos = viewModel::prefetchLogos,
                    onLoadMoreCategory = viewModel::loadNextCategoryPage,
                    scrollToTopToken = homeScrollToTopToken,
                    listState = homeListState
                )

                ScoldTab.Search -> SearchScreen(
                    state = state,
                    onQueryChange = viewModel::updateSearchQuery,
                    onSubmitSearch = { viewModel.performSearch() },
                    onSelectProvider = viewModel::setSearchProviderFilter,
                    onSelectCatalogFeed = viewModel::setCatalogFeedFilter,
                    onEnsureCatalogLoaded = viewModel::ensureSearchCatalogLoaded,
                    onLoadMoreCatalog = viewModel::loadNextSearchCatalogPage,
                    onReloadCatalog = { viewModel.reloadSearchCatalog() },
                    onRemoveRecent = viewModel::removeRecentSearch,
                    onClearRecent = viewModel::clearRecentSearches,
                    onItemClick = viewModel::openDetails,
                    onToggleMyList = viewModel::toggleMyList,
                    onResumeContinueWatching = viewModel::resumeContinueWatchingDirect,
                    onChooseStream = viewModel::chooseStreamDirectly,
                    onPrefetchLogos = viewModel::prefetchLogos,
                    onNavigateToRepos = { subOverlay = SubOverlay.Repos },
                    initialGenre = pendingSearchGenre,
                    genreRequestToken = searchGenreToken,
                    onSortPanelVisibilityChanged = { isSearchSortSheetOpen = it },
                    gridState = searchGridState
                )

                ScoldTab.Library -> MyListScreen(
                    state = state,
                    onItemClick = viewModel::openDetails,
                    onResume = viewModel::resumeContinueWatchingDirect,
                    onRemoveHistory = viewModel::removeContinueWatching,
                    onPauseDownload = viewModel::pauseDownload,
                    onResumeDownload = viewModel::resumeDownload,
                    onDeleteDownload = viewModel::deleteDownload,
                    onPlayOffline = viewModel::playOfflineDownload,
                    onClearAllDownloads = viewModel::clearAllDownloads,
                    initialTab = if (libraryTabToken > 0) libraryInitialTab else librarySavedTab,
                    tabRequestToken = libraryTabToken,
                    onRemoveSavedItems = viewModel::removeSavedItems,
                    onUpdateSortOrder = { order ->
                        viewModel.updateSettings { it.copy(savedSortOrder = order) }
                    },
                    onRefresh = { viewModel.syncNow(silent = false) },
                    onTabChanged = { tabIdx -> librarySavedTab = tabIdx }
                )
            }
        }
                }
            }

        // Slide-in In-Home "View more" Unlimited Section Page
        AnimatedVisibility(
            visible = showSectionPage && !showDetails && !showPlayer && subOverlay == SubOverlay.None,
            enter = slideInHorizontally(spring(dampingRatio = 0.85f, stiffness = 340f)) { it } + fadeIn(tween(180)),
            exit = slideOutHorizontally(tween(200)) { it } + fadeOut(tween(150))
        ) {
            state.activeHomeSectionPage?.let { pageState ->
                HomeSectionPageScreen(
                    pageState = pageState,
                    gridColumns = state.settings.posterGridColumns,
                    showProviderBadges = state.settings.showProviderBadges,
                    showRatingBadges = state.settings.showRatingBadges,
                    onBack = viewModel::closeHomeSectionPage,
                    onRefresh = viewModel::refreshHomeSectionPage,
                    onLoadMore = viewModel::loadNextHomeSectionPage,
                    onItemClick = viewModel::openDetails,
                    reloadIconStyle = state.settings.reloadIconStyle,
                    myListIds = state.myList.map { it.id }.toSet(),
                    continueWatching = state.continueWatching,
                    onToggleMyList = viewModel::toggleMyList,
                    onChooseStream = viewModel::chooseStreamDirectly,
                    onResumeContinueWatching = viewModel::resumeContinueWatchingDirect
                )
            }
        }

        val expandFromGear = !reducedMotion && state.settings.dockTabAnimation == "Icon Expand"
        val gearOrigin = TransformOrigin(0.88f, 0.95f)
        val overlayEnter = if (expandFromGear) {
            scaleIn(initialScale = 0.14f, transformOrigin = gearOrigin, animationSpec = spring(dampingRatio = 0.80f, stiffness = 285f)) +
                fadeIn(tween(210))
        } else if (reducedMotion) {
            fadeIn(tween(120))
        } else {
            slideInHorizontally(spring(dampingRatio = 0.82f, stiffness = 340f)) { it } + fadeIn(tween(190))
        }
        val overlayExit = if (expandFromGear) {
            scaleOut(targetScale = 0.14f, transformOrigin = gearOrigin, animationSpec = tween(200)) +
                fadeOut(tween(160))
        } else if (reducedMotion) {
            fadeOut(tween(100))
        } else {
            slideOutHorizontally(tween(200)) { it } + fadeOut(tween(150))
        }

        // Slide-in / Icon-Expand Liquid Glass Overlay: Repositories & Extensions
        AnimatedVisibility(
            visible = subOverlay == SubOverlay.Repos && !showDetails && !showPlayer,
            enter = overlayEnter,
            exit = overlayExit
        ) {
            val reposBgHaze = remember { dev.chrisbanes.haze.HazeState() }
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .glassBackdropSource(
                            hazeState = reposBgHaze,
                            layerBackdrop = null,
                            config = glassConfig,
                            zIndex = 0f
                        )
                ) {
                    LiquidAtmosphereBackdrop(subtleOrbs = true)
                }
                com.scold.app.ui.components.ProvideLiquidGlassEnvironment(
                    config = glassConfig,
                    hazeState = reposBgHaze,
                    layerBackdrop = null
                ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(start = 14.dp, top = 8.dp)
                    ) {
                        com.scold.app.ui.components.ScoldCircleButton(
                            onClick = { subOverlay = SubOverlay.None },
                            sizeDp = 40.dp
                        ) {
                            com.scold.app.ui.theme.ScoldIcon(
                                kind = com.scold.app.ui.theme.ScoldIconKind.BACK,
                                tint = ScoldColors.TextPrimary,
                                size = 19.dp
                            )
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        ExtensionsScreen(
                            state = state,
                            onAddRepo = viewModel::addRepository,
                            onRemoveRepo = viewModel::removeRepository,
                            onRefreshRepos = { viewModel.refreshAllRepositories(silent = false) },
                            onLoadDirectory = viewModel::loadRepositoryDirectory,
                            onAddAllVerified = viewModel::addAllVerifiedDirectoryRepos,
                            onInstallPlugin = viewModel::installPlugin,
                            onTogglePlugin = viewModel::togglePlugin,
                            onUninstallPlugin = viewModel::uninstallPlugin,
                            onAddStremioAddon = viewModel::addStremioAddon,
                            onToggleStremioAddon = viewModel::toggleStremioAddon,
                            onRemoveStremioAddon = viewModel::removeStremioAddon,
                            onRefreshStremioAddons = { viewModel.refreshStremioAddons(silent = false) }
                        )
                    }
                }
                }
            }
        }

        // Slide-in / Icon-Expand Liquid Glass Overlay: Profile Hub
        AnimatedVisibility(
            visible = subOverlay == SubOverlay.Profile && !showDetails && !showPlayer,
            enter = overlayEnter,
            exit = overlayExit
        ) {
            val profileBgHaze = remember { dev.chrisbanes.haze.HazeState() }
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .glassBackdropSource(
                            hazeState = profileBgHaze,
                            layerBackdrop = null,
                            config = glassConfig,
                            zIndex = 0f
                        )
                ) {
                    LiquidAtmosphereBackdrop(subtleOrbs = true)
                }
                com.scold.app.ui.components.ProvideLiquidGlassEnvironment(
                    config = glassConfig,
                    hazeState = profileBgHaze,
                    layerBackdrop = null
                ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(start = 16.dp, top = 10.dp)
                    ) {
                        com.scold.app.ui.components.ScoldCircleButton(
                            onClick = { subOverlay = SubOverlay.None },
                            sizeDp = 40.dp
                        ) {
                            com.scold.app.ui.theme.ScoldIcon(
                                kind = com.scold.app.ui.theme.ScoldIconKind.BACK,
                                tint = ScoldColors.TextPrimary,
                                size = 19.dp
                            )
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        ProfileHubScreen(
                            state = state,
                            onItemClick = viewModel::openDetails,
                            onResume = viewModel::resumeContinueWatchingDirect,
                            onRemoveHistory = viewModel::removeContinueWatching,
                            onPauseDownload = viewModel::pauseDownload,
                            onResumeDownload = viewModel::resumeDownload,
                            onDeleteDownload = viewModel::deleteDownload,
                            onPlayOffline = viewModel::playOfflineDownload,
                            onClearAllDownloads = viewModel::clearAllDownloads,
                            onOpenRepos = { subOverlay = SubOverlay.Repos },
                            onOpenSettings = { subOverlay = SubOverlay.Settings },
                            onSyncNow = { viewModel.syncNow(silent = false) }
                        )
                    }
                }
                }
            }
        }

        // Fade Liquid Glass Overlay: Settings
        val settingsEnter = fadeIn(tween(if (reducedMotion) 100 else 220))
        val settingsExit = fadeOut(tween(if (reducedMotion) 100 else 180))
        AnimatedVisibility(
            visible = subOverlay == SubOverlay.Settings && !showDetails && !showPlayer,
            enter = settingsEnter,
            exit = settingsExit
        ) {
            val settingsBgHaze = remember { dev.chrisbanes.haze.HazeState() }
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .glassBackdropSource(
                            hazeState = settingsBgHaze,
                            layerBackdrop = null,
                            config = glassConfig,
                            zIndex = 0f
                        )
                ) {
                    LiquidAtmosphereBackdrop(subtleOrbs = true)
                }
                com.scold.app.ui.components.ProvideLiquidGlassEnvironment(
                    config = glassConfig,
                    hazeState = settingsBgHaze,
                    layerBackdrop = null
                ) {
                SettingsScreen(
                    state = state,
                    onClose = { subOverlay = SubOverlay.None },
                    onUpdateSettings = viewModel::updateSettings,
                    onSignIn = viewModel::signInWithEmail,
                    onSignUp = viewModel::signUpWithEmail,
                    onSaveCloudSyncConfig = viewModel::updateCloudSyncConfig,
                    onClearAuthError = viewModel::clearAuthError,
                    onSignOut = viewModel::signOut,
                    onSyncNow = { viewModel.syncNow(silent = false) },
                    onExportBackupJson = viewModel::exportBackupJson,
                    onImportBackupJson = viewModel::importBackupJson,
                    onShowMessage = viewModel::showMessage,
                    onResetPreferredSource = viewModel::resetPreferredSource,
                    onReloadAllPlugins = { viewModel.reloadAllPlugins(silent = false) },
                    onClearAllDownloads = viewModel::clearAllDownloads,
                    onClearSearchHistory = viewModel::clearRecentSearches,
                    onClearWatchHistory = viewModel::clearWatchHistory,
                    onClearCache = viewModel::clearCache,
                    onClearTempFiles = viewModel::clearTempFiles,
                    onResetSettings = viewModel::resetSettingsToDefault,
                    onRefreshStorageStats = viewModel::refreshStorageStats,
                    onPreviewStartupAnimation = { previewingStartupAnim = true },
                    onOpenRepos = { subOverlay = SubOverlay.Repos },
                    onCheckAppUpdates = { viewModel.checkForAppUpdates(silent = false) },
                    onStartAppUpdateDownload = { viewModel.startAppUpdateDownload(context) },
                    onCancelAppUpdateDownload = viewModel::cancelAppUpdateDownload,
                    onInstallAppUpdate = { viewModel.installAppUpdate(context) },
                    onOpenAppUpdateDialog = viewModel::openAppUpdateDialog
                )
                }
            }
        }

        // Optional Bottom Black Vignette behind the floating dock
        val showDockChrome = !showDetails && !showPlayer && !showSectionPage && !isSearchSortSheetOpen && state.castProfile == null && subOverlay == SubOverlay.None
        AnimatedVisibility(
            visible = showDockChrome && state.settings.homeShowBottomVignette,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(150)),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.38f to Color.Black.copy(alpha = 0.36f),
                            0.74f to Color.Black.copy(alpha = 0.74f),
                            1.0f to Color.Black.copy(alpha = 0.94f)
                        )
                    )
            )
        }

        // Progressive frosted top status-bar blur (handset-store style, reads Tier 1 rootHazeState acyclically)
        if (showDockChrome) {
            com.scold.app.ui.components.ProgressiveStatusBarBlur(
                hazeState = rootHazeState,
                modifier = Modifier.align(Alignment.TopCenter),
                extraHeight = 4.dp
            )
        }

        // Ultra-Realistic handset-store + Liquid Glass Sliding Dock (Home, Search, Library + optional Settings gear)
        val dockItems = remember {
            ScoldTab.entries.map { tab ->
                val (ic, selIc) = when (tab) {
                    ScoldTab.Home -> com.scold.app.ui.theme.ScoldIconKind.HOME to com.scold.app.ui.theme.ScoldIconKind.HOME_FILLED
                    ScoldTab.Search -> com.scold.app.ui.theme.ScoldIconKind.SEARCH to com.scold.app.ui.theme.ScoldIconKind.SEARCH
                    ScoldTab.Library -> com.scold.app.ui.theme.ScoldIconKind.LIBRARY to com.scold.app.ui.theme.ScoldIconKind.LIBRARY_FILLED
                }
                DockItemSpec(tab.name, tab.label, tab.icon, tab.selectedIcon, iconKind = ic, selectedIconKind = selIc)
            }
        }
        AnimatedVisibility(
            visible = showDockChrome,
            enter = fadeIn(tween(180)) + slideInVertically(spring(dampingRatio = 0.76f, stiffness = 340f)) { it / 2 },
            exit = fadeOut(tween(120)) + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        ) {
            LiquidGlassDock(
                items = dockItems,
                selectedIndex = ScoldTab.entries.indexOf(currentTab).coerceAtLeast(0),
                settings = state.settings,
                onSelectIndex = { idx ->
                    val targetTab = ScoldTab.entries[idx]
                    if (targetTab == ScoldTab.Home && currentTab == ScoldTab.Home) {
                        if (!state.selectedHomeCategory.equals("All", ignoreCase = true)) {
                            viewModel.selectHomeCategory("All")
                        }
                        if (state.activeHomeSectionPage != null) {
                            viewModel.closeHomeSectionPage()
                        }
                        homeScrollToTopToken++
                    }
                    currentTab = targetTab
                },
                onSettingsClick = { subOverlay = SubOverlay.Settings }
            )
        }

        // Cinematic Details Overlay
        AnimatedVisibility(
            visible = showDetails && !showPlayer && state.castProfile == null,
            enter = fadeIn(tween(180)) + slideInVertically(spring(dampingRatio = 0.85f, stiffness = 320f)) { it / 14 } + scaleIn(initialScale = 0.97f, animationSpec = tween(220)),
            exit = fadeOut(tween(150)) + slideOutVertically { it / 14 } + scaleOut(targetScale = 0.97f, animationSpec = tween(160))
        ) {
            DetailsOverlay(
                state = state,
                onDismiss = viewModel::dismissDetails,
                onToggleMyList = viewModel::toggleMyList,
                onPlayClicked = { details, data, ep, dl, picker ->
                    viewModel.loadStreamsAndShowPicker(details, data, ep, dl, picker)
                },
                onPlayLongClicked = { details, data, ep ->
                    viewModel.loadStreamsAndShowPicker(
                        details = details,
                        data = data,
                        episode = ep,
                        downloadMode = false,
                        forcePicker = false,
                        forceLoadingOverlay = true
                    )
                },
                onTriggerPrimaryAction = { item, dl, picker ->
                    viewModel.triggerPrimaryAction(item, dl, picker)
                },
                onTriggerPrimaryLongAction = { item ->
                    viewModel.triggerPrimaryAction(
                        previewItem = item,
                        downloadMode = false,
                        forcePicker = false,
                        forceLoadingOverlay = true
                    )
                },
                onStreamSelected = viewModel::startPlayback,
                onStreamDownload = viewModel::startDownload,
                onDismissStreamPicker = viewModel::dismissStreamPicker,
                onRecommendationClick = viewModel::openRelatedItem,
                onCastClick = viewModel::openCastProfile,
                onScanEpisodeStreams = viewModel::scanEpisodeStreamsForBatch,
                onBatchDownload = viewModel::startBatchDownload,
                onGenreClick = { genre ->
                    viewModel.dismissDetails()
                    pendingSearchGenre = genre
                    searchGenreToken++
                    currentTab = ScoldTab.Search
                },
                onSwitchProviderSearch = { title, provider ->
                    viewModel.dismissDetails()
                    viewModel.setSearchProviderFilter(provider)
                    viewModel.updateSearchQuery(title)
                    viewModel.performSearch()
                    currentTab = ScoldTab.Search
                },
                onSwitchSourceDirect = viewModel::switchDetailsToProvider,
                onLoadMoreRelated = viewModel::loadMoreRelated,
                onRefresh = viewModel::refreshCurrentDetails,
                onChooseStreamDirect = viewModel::chooseStreamDirectly
            )
        }

        // Cast Profile & Complete Filmography Overlay
        AnimatedVisibility(
            visible = state.castProfile != null && !showPlayer,
            enter = fadeIn(tween(180)) + slideInVertically(spring(dampingRatio = 0.86f, stiffness = 330f)) { it / 12 } + scaleIn(initialScale = 0.97f, animationSpec = tween(220)),
            exit = fadeOut(tween(140)) + slideOutVertically { it / 12 } + scaleOut(targetScale = 0.97f, animationSpec = tween(160))
        ) {
            state.castProfile?.let { profile ->
                com.scold.app.ui.screens.CastProfileOverlay(
                    profile = profile,
                    showRatingBadges = state.settings.showRatingBadges,
                    onDismiss = viewModel::dismissCastProfile,
                    onPlayableItemClick = { item ->
                        viewModel.dismissCastProfile()
                        viewModel.openDetails(item)
                    },
                    onCreditClick = viewModel::openCastCredit,
                    reloadIconStyle = state.settings.reloadIconStyle,
                    onRefresh = viewModel::refreshCurrentCastProfile
                )
            }
        }

        // Fullscreen Video Player — isolated from parent Home/Details HazeState so PlayerSidebar never bleeds background pages
        val activeRequest = state.playerRequest
        if (activeRequest != null) {
            com.scold.app.ui.components.ProvideLiquidGlassEnvironment(
                config = glassConfig,
                hazeState = null,
                layerBackdrop = null
            ) {
                PlayerOverlay(
                    request = activeRequest,
                    settings = state.settings,
                    isInPipMode = isInPipMode,
                    onSaveProgress = viewModel::savePlaybackProgress,
                    onPlayNextEpisode = viewModel::playNextEpisode,
                    onSelectEpisode = viewModel::playEpisodeFromPlayer,
                    onSourceSelected = viewModel::onPlayerSourceSelected,
                    onClose = viewModel::closePlayer,
                    onRememberSubtitleLanguage = viewModel::rememberSubtitleLanguage,
                    onRememberAudioLanguage = viewModel::rememberAudioLanguage,
                    onReloadSources = viewModel::reloadPlayerSources
                )
            }
        }

        // Root-scoped Stream Selector & Download Bottom Sheet (works directly from Home, Search, Section Pages, or Details)
        val pickerDetails = state.streamPickerStandaloneDetails ?: state.selectedDetails
        if (state.streamPickerVisible && !showPlayer && pickerDetails != null) {
            com.scold.app.ui.screens.StreamPickerBottomSheet(
                title = if (state.streamPickerDownloadMode) "Choose Stream to Download" else "Select Source",
                subtitle = state.pendingStreamTitle.ifBlank { pickerDetails.title },
                providerName = pickerDetails.providerName,
                downloadMode = state.streamPickerDownloadMode,
                isLoading = state.isLoadingStreams,
                error = state.streamError,
                streams = state.foundStreams,
                subtitles = state.foundSubtitles,
                onDismiss = viewModel::dismissStreamPicker,
                onPrimaryClick = { stream ->
                    if (state.streamPickerDownloadMode) {
                        viewModel.startDownload(pickerDetails, stream, state.pendingEpisodeItem)
                    } else {
                        viewModel.startPlayback(pickerDetails, stream, state.pendingEpisodeItem)
                    }
                },
                onDownloadClick = { stream ->
                    viewModel.startDownload(pickerDetails, stream, state.pendingEpisodeItem)
                }
            )
        }

        // Source Unavailable Liquid Glass Modal (real Haze blur + Backdrop refraction)
        state.sourceUnavailablePrompt?.let { prompt ->
            com.scold.app.ui.components.LiquidModalBackdrop(
                onDismiss = viewModel::dismissSourceUnavailable
            ) {
                LiquidGlassPanel(
                    shape = RoundedCornerShape(28.dp),
                    cornerRadiusForSheen = 28.dp,
                    elevated = true,
                    preferRefraction = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .clickable(enabled = false) {}
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(ScoldColors.Warning.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("!", color = ScoldColors.Warning, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                            }
                            Text(
                                text = "Source not available",
                                color = ScoldColors.TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                        Text(
                            text = prompt.message,
                            color = ScoldColors.TextSecondary,
                            fontSize = 13.5.sp,
                            lineHeight = 19.sp
                        )
                        if (prompt.availableStreams.isNotEmpty()) {
                            Text(
                                text = "${prompt.availableStreams.size} other source${if (prompt.availableStreams.size == 1) "" else "s"} available.",
                                color = ScoldColors.CrimsonBright,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (prompt.availableStreams.isNotEmpty() && !prompt.isEpisodeChange) {
                                TextButton(onClick = viewModel::openSourcePickerFromPrompt) {
                                    Text("Switch Source", color = ScoldColors.CrimsonBright, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                }
                            }
                            TextButton(onClick = viewModel::dismissSourceUnavailable) {
                                Text("Cancel", color = ScoldColors.TextSecondary, fontSize = 12.sp)
                            }
                            Spacer(Modifier.width(6.dp))
                            if (prompt.availableStreams.isNotEmpty() && prompt.isEpisodeChange) {
                                Button(
                                    onClick = viewModel::openSourcePickerFromPrompt,
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = Color(0xFF07080B)
                                    )
                                ) {
                                    Text("Choose Source", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                }
                            } else if (prompt.availableStreams.isNotEmpty()) {
                                Button(
                                    onClick = viewModel::acceptBestAvailableFromPrompt,
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = Color(0xFF07080B)
                                    )
                                ) {
                                    Text("Play Best", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                }
                            } else {
                                Button(
                                    onClick = viewModel::dismissSourceUnavailable,
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = Color(0xFF07080B)
                                    )
                                ) {
                                    Text("OK", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Translucent Liquid Glass Toast Capsule
        val dockVisible = !showDetails && !showPlayer && !showSectionPage && !isSearchSortSheetOpen && state.castProfile == null && subOverlay == SubOverlay.None
        val dockHeightDp = when (state.settings.dockSize) {
            "Compact" -> if (state.settings.dockShowLabels) 56 else 50
            "Large" -> if (state.settings.dockShowLabels) 72 else 66
            else -> if (state.settings.dockShowLabels) 64 else 60
        }
        val dockBottomDp = if (state.settings.dockStyle == "Full Width") 0 else state.settings.dockBottomOffset.coerceIn(6, 28)
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = if (dockVisible) (dockHeightDp + dockBottomDp + 14).dp else 20.dp)
        ) { data ->
            com.scold.app.ui.components.ScoldToastPill(
                message = data.visuals.message,
                style = state.settings.toastPillStyle
            )
        }

        // In-App Update Alert Modal (triggered automatically on new release, notification tap, or Settings)
        AnimatedVisibility(
            visible = state.appUpdate.showAlertDialog && state.appUpdate.availableUpdate != null && !showLaunchSplash && !previewingStartupAnim,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(140))
        ) {
            com.scold.app.ui.components.AppUpdateAlertDialog(
                updateState = state.appUpdate,
                onStartDownload = { viewModel.startAppUpdateDownload(context) },
                onCancelDownload = viewModel::cancelAppUpdateDownload,
                onInstallNow = { viewModel.installAppUpdate(context) },
                onGrantInstallPermission = { viewModel.openAppUpdateInstallPermission(context) },
                onDismiss = viewModel::dismissAppUpdateDialog
            )
        }

        // Cinematic APK Opening Animation (with synthesized sound & live Settings preview)
        AnimatedVisibility(
            visible = showLaunchSplash || previewingStartupAnim,
            enter = fadeIn(tween(100)),
            exit = fadeOut(tween(340)) + scaleOut(targetScale = 1.05f, animationSpec = tween(340))
        ) {
            com.scold.app.ui.components.CinematicSplashOverlay(
                style = state.settings.startupAnimationStyle,
                soundEnabled = state.settings.startupAnimationSoundEnabled,
                accentColor = ScoldColors.CrimsonBright,
                onFinished = {
                    showLaunchSplash = false
                    previewingStartupAnim = false
                }
            )
        }
    }
    }
}
