package com.scold.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import com.scold.app.data.model.ScoldSettings
import com.scold.app.ui.components.GlassCircleButton
import com.scold.app.ui.components.LiquidAtmosphereBackdrop
import com.scold.app.ui.components.LiquidGlassPanel
import com.scold.app.ui.components.LiquidMotion
import com.scold.app.ui.components.liquidInnerSheen
import com.scold.app.ui.components.rememberReducedMotion
import com.scold.app.ui.screens.CategoryBrowseScreen
import com.scold.app.ui.screens.DetailsOverlay
import com.scold.app.ui.screens.ExtensionsScreen
import com.scold.app.ui.screens.HomeScreen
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
    Home("Home", Icons.Outlined.Home, Icons.Rounded.Home),
    Movies("Movies", Icons.Outlined.Movie, Icons.Rounded.Movie),
    Series("Series", Icons.Outlined.Tv, Icons.Rounded.Tv),
    Search("Search", Icons.Outlined.Search, Icons.Rounded.Search),
    Profile("Profile", Icons.Outlined.Person, Icons.Rounded.Person)
}

private enum class SubOverlay { None, Repos, Settings }

class MainActivity : ComponentActivity() {
    private val viewModel: ScoldViewModel by viewModels()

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
                        s.dynamicColors != value.dynamicColors ||
                        s.backgroundStyle != value.backgroundStyle ||
                        s.fontScale != value.fontScale ||
                        s.uiDensity != value.uiDensity ||
                        s.highRefreshRate120Hz != value.highRefreshRate120Hz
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
                dynamicColors = themeConfig.dynamicColors,
                backgroundStyle = themeConfig.backgroundStyle,
                fontScaleMultiplier = themeConfig.fontScale,
                uiDensity = themeConfig.uiDensity
            ) {
                val isLight = ScoldColors.isLightMode
                LaunchedEffect(isLight) {
                    val controller = WindowCompat.getInsetsController(window, window.decorView)
                    controller.isAppearanceLightStatusBars = isLight
                    controller.isAppearanceLightNavigationBars = isLight
                }
                ScoldRootApp(viewModel = viewModel)
            }
        }
    }

    private fun applyHighRefreshRate(enabled: Boolean) {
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
    }

    override fun onDestroy() {
        if (com.lagradost.cloudstream3.CommonActivity.activity === this) {
            com.lagradost.cloudstream3.CommonActivity.setActivityInstance(null)
        }
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleRepoDeepLink(intent)
    }

    private fun handleRepoDeepLink(intent: Intent?) {
        val data = intent?.dataString ?: return
        if (data.startsWith("cloudstreamrepo://", ignoreCase = true) ||
            data.startsWith("scoldrepo://", ignoreCase = true)
        ) {
            viewModel.addRepository(data)
        }
    }
}

@Composable
private fun ScoldRootApp(viewModel: ScoldViewModel) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    var currentTab by remember { mutableStateOf(ScoldTab.Home) }
    var subOverlay by remember { mutableStateOf(SubOverlay.None) }
    val snackbarHostState = remember { SnackbarHostState() }
    val reducedMotion = rememberReducedMotion()

    var showLaunchSplash by remember { mutableStateOf(!reducedMotion) }
    LaunchedEffect(Unit) {
        if (showLaunchSplash) {
            delay(650L)
            showLaunchSplash = false
        }
    }

    val showDetails = state.selectedDetails != null || state.isLoadingDetails || state.detailsError != null
    val showPlayer = state.playerRequest != null

    // Hardware back handling: close sub-overlay first, then return to Home
    BackHandler(enabled = subOverlay != SubOverlay.None && !showDetails && !showPlayer) {
        subOverlay = SubOverlay.None
    }
    BackHandler(enabled = subOverlay == SubOverlay.None && currentTab != ScoldTab.Home && !showDetails && !showPlayer) {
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

    Box(modifier = Modifier.fillMaxSize()) {
        // Dynamic ambient electric blue & violet atmospheric canvas beneath all glass layers
        LiquidAtmosphereBackdrop()

        // Main tab screens with iOS-style horizontal spring + fade + subtle scale transitions
        AnimatedContent(
            targetState = currentTab,
            transitionSpec = {
                val forward = targetState.ordinal >= initialState.ordinal
                if (reducedMotion) {
                    fadeIn(tween(100)) togetherWith fadeOut(tween(100))
                } else {
                    (slideInHorizontally(
                        animationSpec = spring(dampingRatio = 0.86f, stiffness = 360f)
                    ) { w -> if (forward) w / 10 else -w / 10 } +
                        fadeIn(tween(200)) +
                        scaleIn(initialScale = 0.985f, animationSpec = tween(220))) togetherWith
                        (slideOutHorizontally(
                            animationSpec = spring(dampingRatio = 0.9f, stiffness = 400f)
                        ) { w -> if (forward) -w / 14 else w / 14 } +
                            fadeOut(tween(150)))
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
                    onSelectCategory = { cat ->
                        when (cat) {
                            "Movies" -> currentTab = ScoldTab.Movies
                            "Series" -> currentTab = ScoldTab.Series
                            else -> viewModel.selectHomeCategory(cat)
                        }
                    },
                    onSelectProvider = viewModel::selectHomeProvider,
                    onRefresh = { viewModel.refreshHome() },
                    onNavigateToSearch = { currentTab = ScoldTab.Search },
                    onNavigateToRepos = { subOverlay = SubOverlay.Repos },
                    onAddRepoShortcut = { url, verified ->
                        viewModel.addRepository(url, verifiedHint = verified)
                        subOverlay = SubOverlay.Repos
                    },
                    onAddOfficialRepo = {
                        viewModel.addRepository(ScoldSettings.OFFICIAL_CLOUDSTREAM_REPO_URL, verifiedHint = true)
                        subOverlay = SubOverlay.Repos
                    },
                    onRemoveContinueWatching = viewModel::removeContinueWatching,
                    onResumeContinueWatching = viewModel::resumeContinueWatchingDirect
                )

                ScoldTab.Movies -> CategoryBrowseScreen(
                    category = "Movies",
                    state = state,
                    onItemClick = viewModel::openDetails,
                    onToggleMyList = viewModel::toggleMyList,
                    onRefresh = { viewModel.refreshHome() },
                    onNavigateToSearch = { currentTab = ScoldTab.Search },
                    onNavigateToRepos = { subOverlay = SubOverlay.Repos }
                )

                ScoldTab.Series -> CategoryBrowseScreen(
                    category = "Series",
                    state = state,
                    onItemClick = viewModel::openDetails,
                    onToggleMyList = viewModel::toggleMyList,
                    onRefresh = { viewModel.refreshHome() },
                    onNavigateToSearch = { currentTab = ScoldTab.Search },
                    onNavigateToRepos = { subOverlay = SubOverlay.Repos }
                )

                ScoldTab.Search -> SearchScreen(
                    state = state,
                    onQueryChange = viewModel::updateSearchQuery,
                    onSubmitSearch = { viewModel.performSearch() },
                    onSelectProvider = viewModel::setSearchProviderFilter,
                    onClearRecent = viewModel::clearRecentSearches,
                    onItemClick = viewModel::openDetails
                )

                ScoldTab.Profile -> ProfileHubScreen(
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

        // Slide-in full-screen Liquid Glass overlays for Repositories & Settings
        AnimatedVisibility(
            visible = subOverlay == SubOverlay.Repos && !showDetails && !showPlayer,
            enter = slideInHorizontally(spring(dampingRatio = 0.85f, stiffness = 340f)) { it } + fadeIn(tween(180)),
            exit = slideOutHorizontally(tween(200)) { it } + fadeOut(tween(150))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                LiquidAtmosphereBackdrop()
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(start = 14.dp, top = 8.dp)
                    ) {
                        GlassCircleButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            onClick = { subOverlay = SubOverlay.None },
                            size = 38.dp,
                            iconSize = 19.dp,
                            tint = ScoldColors.TextPrimary,
                            containerColor = ScoldColors.GlassFillElevated
                        )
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
                            onUninstallPlugin = viewModel::uninstallPlugin
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = subOverlay == SubOverlay.Settings && !showDetails && !showPlayer,
            enter = slideInHorizontally(spring(dampingRatio = 0.85f, stiffness = 340f)) { it } + fadeIn(tween(180)),
            exit = slideOutHorizontally(tween(200)) { it } + fadeOut(tween(150))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                LiquidAtmosphereBackdrop()
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(start = 14.dp, top = 8.dp)
                    ) {
                        GlassCircleButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            onClick = { subOverlay = SubOverlay.None },
                            size = 38.dp,
                            iconSize = 19.dp,
                            tint = ScoldColors.TextPrimary,
                            containerColor = ScoldColors.GlassFillElevated
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        SettingsScreen(
                            state = state,
                            onUpdateSettings = viewModel::updateSettings,
                            onSignIn = viewModel::signInWithEmail,
                            onSignUp = viewModel::signUpWithEmail,
                            onResetPassword = viewModel::sendPasswordReset,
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
                            onRefreshStorageStats = viewModel::refreshStorageStats
                        )
                    }
                }
            }
        }

        // iOS 26 Floating Liquid Glass Capsule Navigation Dock
        AnimatedVisibility(
            visible = !showDetails && !showPlayer && subOverlay == SubOverlay.None,
            enter = fadeIn(tween(180)) + slideInVertically(spring(dampingRatio = 0.78f, stiffness = 340f)) { it / 2 },
            exit = fadeOut(tween(120)) + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            LiquidGlassDock(
                currentTab = currentTab,
                onSelectTab = { currentTab = it }
            )
        }

        // Cinematic Details Overlay
        AnimatedVisibility(
            visible = showDetails && !showPlayer,
            enter = fadeIn(tween(180)) + slideInVertically(spring(dampingRatio = 0.85f, stiffness = 320f)) { it / 14 } + scaleIn(initialScale = 0.97f, animationSpec = tween(220)),
            exit = fadeOut(tween(150)) + slideOutVertically { it / 14 } + scaleOut(targetScale = 0.97f, animationSpec = tween(160))
        ) {
            DetailsOverlay(
                state = state,
                onDismiss = viewModel::dismissDetails,
                onToggleMyList = viewModel::toggleMyList,
                onPlayClicked = viewModel::loadStreamsAndShowPicker,
                onStreamSelected = viewModel::startPlayback,
                onStreamDownload = viewModel::startDownload,
                onDismissStreamPicker = viewModel::dismissStreamPicker,
                onRecommendationClick = viewModel::openDetails
            )
        }

        // Fullscreen Liquid Glass Video Player
        val activeRequest = state.playerRequest
        if (activeRequest != null) {
            PlayerOverlay(
                request = activeRequest,
                settings = state.settings,
                onSaveProgress = viewModel::savePlaybackProgress,
                onPlayNextEpisode = viewModel::playNextEpisode,
                onSelectEpisode = viewModel::playEpisodeFromPlayer,
                onSourceSelected = viewModel::onPlayerSourceSelected,
                onClose = viewModel::closePlayer
            )
        }

        // Direct Play fast-loading Liquid Glass pill overlay
        val directStatus = state.directPlayStatus
        if (directStatus != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x99030509))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {},
                contentAlignment = Alignment.Center
            ) {
                LiquidGlassPanel(
                    elevated = true,
                    shape = RoundedCornerShape(28.dp),
                    cornerRadiusForSheen = 28.dp,
                    modifier = Modifier.padding(horizontal = 28.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(
                            color = ScoldColors.CrimsonBright,
                            strokeWidth = 2.6.dp,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = directStatus,
                            color = ScoldColors.TextPrimary,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f, fill = false),
                            maxLines = 2
                        )
                        Text(
                            text = "Cancel",
                            color = ScoldColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { viewModel.cancelDirectPlay() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Liquid Glass Source Unavailable AlertDialog
        state.sourceUnavailablePrompt?.let { prompt ->
            AlertDialog(
                onDismissRequest = viewModel::dismissSourceUnavailable,
                containerColor = Color(0xF0101624),
                shape = RoundedCornerShape(28.dp),
                title = {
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
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    }
                },
                confirmButton = {
                    if (prompt.availableStreams.isNotEmpty()) {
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
                },
                dismissButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (prompt.availableStreams.isNotEmpty() && !prompt.isEpisodeChange) {
                            TextButton(onClick = viewModel::openSourcePickerFromPrompt) {
                                Text("Switch Source", color = ScoldColors.CrimsonBright, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                        }
                        TextButton(onClick = viewModel::dismissSourceUnavailable) {
                            Text("Cancel", color = ScoldColors.TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            )
        }

        // Translucent Liquid Glass Toast Capsule
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = if (!showDetails && !showPlayer && subOverlay == SubOverlay.None) 92.dp else 18.dp)
        ) { data ->
            LiquidGlassPanel(
                elevated = true,
                shape = CircleShape,
                cornerRadiusForSheen = 28.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(ScoldColors.AccentBrush)
                    )
                    Text(
                        text = data.visuals.message,
                        color = ScoldColors.TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2
                    )
                }
            }
        }

        // Brief cold-launch iOS 26 Liquid Glass Splash reveal
        AnimatedVisibility(
            visible = showLaunchSplash,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(340)) + scaleOut(targetScale = 1.06f, animationSpec = tween(340))
        ) {
            LiquidSplashOverlay()
        }
    }
}

/**
 * Floating iOS 26 Liquid Glass capsule navigation dock with:
 * - Multi-layer translucent glass material + glossy specular top sheen
 * - Sliding spring-animated active pill indicator
 * - Subtle electric-blue/violet glow under active item
 * - Crisp outline → filled icon transitions & tactile haptic feedback
 */
@Composable
private fun LiquidGlassDock(
    currentTab: ScoldTab,
    onSelectTab: (ScoldTab) -> Unit
) {
    val isLight = ScoldColors.isLightMode
    val haptics = LocalHapticFeedback.current
    val tabs = ScoldTab.entries
    val selectedIndex = tabs.indexOf(currentTab).coerceAtLeast(0)

    val dockFill = if (isLight) {
        Brush.verticalGradient(listOf(Color(0xE6FFFFFF), Color(0xD4F1F5FC)))
    } else {
        Brush.verticalGradient(listOf(Color(0xD6151C2B), Color(0xCC0A0E17)))
    }
    val dockBorder = if (isLight) {
        Brush.verticalGradient(listOf(Color.White, Color(0x240E121B)))
    } else {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.34f),
                Color.White.copy(alpha = 0.08f),
                ScoldColors.AccentEnd.copy(alpha = 0.24f)
            )
        )
    }

    Surface(
        shape = CircleShape,
        color = Color.Transparent,
        shadowElevation = 18.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(dockFill, CircleShape)
            .border(0.95.dp, dockBorder, CircleShape)
            .liquidInnerSheen(cornerRadius = 36.dp, topAlpha = 0.14f, isLight = isLight)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            val slotWidth = maxWidth / tabs.size
            val indicatorX by animateDpAsState(
                targetValue = slotWidth * selectedIndex,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f),
                label = "dock_indicator_x"
            )

            // Sliding translucent Liquid Glass selection pill
            Box(
                modifier = Modifier
                    .offset(x = indicatorX)
                    .width(slotWidth)
                    .height(54.dp)
                    .padding(horizontal = 2.dp)
                    .clip(CircleShape)
                    .background(
                        if (isLight) {
                            Brush.verticalGradient(
                                listOf(
                                    ScoldColors.Crimson.copy(alpha = 0.18f),
                                    ScoldColors.AccentEnd.copy(alpha = 0.12f)
                                )
                            )
                        } else {
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.18f),
                                    ScoldColors.Crimson.copy(alpha = 0.14f)
                                )
                            )
                        },
                        CircleShape
                    )
                    .border(
                        0.8.dp,
                        Brush.linearGradient(
                            listOf(
                                Color.White.copy(alpha = if (isLight) 0.9f else 0.36f),
                                ScoldColors.Crimson.copy(alpha = 0.35f)
                            )
                        ),
                        CircleShape
                    )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = tab == currentTab
                    val tint by animateColorAsState(
                        targetValue = when {
                            selected && isLight -> ScoldColors.TextPrimary
                            selected -> Color.White
                            isLight -> ScoldColors.TextSecondary
                            else -> Color(0xFFB5C0D4).copy(alpha = 0.78f)
                        },
                        animationSpec = tween(160),
                        label = "dock_tint"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.12f else 1f,
                        animationSpec = LiquidMotion.SpringBouncy,
                        label = "dock_icon_scale"
                    )
                    val interaction = remember { MutableInteractionSource() }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = interaction,
                                indication = null
                            ) {
                                if (!selected) {
                                    runCatching { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
                                }
                                onSelectTab(tab)
                            }
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.icon,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier
                                .size(21.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = tint,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiquidSplashOverlay() {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val scale by animateFloatAsState(
        targetValue = if (started) 1f else 0.78f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 260f),
        label = "splash_logo_scale"
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScoldColors.Background),
        contentAlignment = Alignment.Center
    ) {
        LiquidAtmosphereBackdrop()
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(ScoldColors.AccentBrush)
                    .border(
                        1.4.dp,
                        Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.8f), Color.White.copy(alpha = 0.16f))
                        ),
                        RoundedCornerShape(26.dp)
                    )
                    .liquidInnerSheen(cornerRadius = 26.dp, topAlpha = 0.34f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "S",
                    color = Color.White,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Black
                )
            }
            Text(
                text = "scold",
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp,
                color = ScoldColors.TextPrimary
            )
        }
    }
}
