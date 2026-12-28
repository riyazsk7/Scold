package com.scold.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.ScoldSettings
import com.scold.app.ui.screens.DetailsOverlay
import com.scold.app.ui.screens.ExtensionsScreen
import com.scold.app.ui.screens.HomeScreen
import com.scold.app.ui.screens.MyListScreen
import com.scold.app.ui.screens.PlayerOverlay
import com.scold.app.ui.screens.SearchScreen
import com.scold.app.ui.screens.SettingsScreen
import com.scold.app.ui.state.ScoldViewModel
import com.scold.app.ui.theme.ScoldColors
import com.scold.app.ui.theme.ScoldTheme

enum class ScoldTab(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
) {
    Home("Home", Icons.Outlined.Home, Icons.Rounded.Home),
    Search("Search", Icons.Outlined.Search, Icons.Rounded.Search),
    Library("Library", Icons.Outlined.BookmarkBorder, Icons.Rounded.Bookmark),
    Repos("Repos", Icons.Outlined.Extension, Icons.Rounded.Extension),
    Settings("Settings", Icons.Outlined.Settings, Icons.Rounded.Settings)
}

class MainActivity : ComponentActivity() {
    private val viewModel: ScoldViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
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
    val state by viewModel.uiState.collectAsState()
    var currentTab by remember { mutableStateOf(ScoldTab.Home) }
    val snackbarHostState = remember { SnackbarHostState() }

    val showDetails = state.selectedDetails != null || state.isLoadingDetails || state.detailsError != null
    val showPlayer = state.playerRequest != null

    // Hardware back on non-Home tabs returns smoothly to Home instead of exiting app
    BackHandler(enabled = currentTab != ScoldTab.Home && !showDetails && !showPlayer) {
        currentTab = ScoldTab.Home
    }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusMessage()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScoldColors.Background)
    ) {
        Crossfade(
            targetState = currentTab,
            animationSpec = androidx.compose.animation.core.tween(140),
            label = "tab_fade"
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
                    onNavigateToRepos = { currentTab = ScoldTab.Repos },
                    onAddRepoShortcut = { url, verified ->
                        viewModel.addRepository(url, verifiedHint = verified)
                        currentTab = ScoldTab.Repos
                    },
                    onAddOfficialRepo = {
                        viewModel.addRepository(ScoldSettings.OFFICIAL_CLOUDSTREAM_REPO_URL, verifiedHint = true)
                        currentTab = ScoldTab.Repos
                    },
                    onRemoveContinueWatching = viewModel::removeContinueWatching,
                    onResumeContinueWatching = { url, provider ->
                        viewModel.openDetailsByRef(url, provider)
                    }
                )

                ScoldTab.Search -> SearchScreen(
                    state = state,
                    onQueryChange = viewModel::updateSearchQuery,
                    onSubmitSearch = { viewModel.performSearch() },
                    onSelectProvider = viewModel::setSearchProviderFilter,
                    onClearRecent = viewModel::clearRecentSearches,
                    onItemClick = viewModel::openDetails
                )

                ScoldTab.Library -> MyListScreen(
                    state = state,
                    onItemClick = viewModel::openDetails,
                    onResume = { url, provider -> viewModel.openDetailsByRef(url, provider) },
                    onRemoveHistory = viewModel::removeContinueWatching,
                    onPauseDownload = viewModel::pauseDownload,
                    onResumeDownload = viewModel::resumeDownload,
                    onDeleteDownload = viewModel::deleteDownload,
                    onPlayOffline = viewModel::playOfflineDownload,
                    onClearAllDownloads = viewModel::clearAllDownloads
                )

                ScoldTab.Repos -> ExtensionsScreen(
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

                ScoldTab.Settings -> SettingsScreen(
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

        // Sleek Nuvio Floating Capsule Glass Dock
        AnimatedVisibility(
            visible = !showDetails && !showPlayer,
            enter = fadeIn(androidx.compose.animation.core.tween(160)) + slideInVertically { it / 2 },
            exit = fadeOut(androidx.compose.animation.core.tween(120)) + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            NuvioFloatingDock(
                currentTab = currentTab,
                onSelectTab = { currentTab = it }
            )
        }

        AnimatedVisibility(
            visible = showDetails && !showPlayer,
            enter = fadeIn(androidx.compose.animation.core.tween(160)) + slideInVertically { it / 12 },
            exit = fadeOut(androidx.compose.animation.core.tween(130)) + slideOutVertically { it / 12 }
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

        val activeRequest = state.playerRequest
        if (activeRequest != null) {
            PlayerOverlay(
                request = activeRequest,
                settings = state.settings,
                onSaveProgress = viewModel::savePlaybackProgress,
                onPlayNextEpisode = viewModel::playNextEpisode,
                onSelectEpisode = viewModel::playEpisodeFromPlayer,
                onClose = viewModel::closePlayer
            )
        }

        // Sleek dark obsidian glass toast capsule
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = if (!showDetails && !showPlayer) 86.dp else 18.dp)
        ) { data ->
            Surface(
                shape = CircleShape,
                color = Color(0xF012151F),
                border = BorderStroke(0.9.dp, ScoldColors.GlassEdgeBrush),
                shadowElevation = 10.dp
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
                            .background(ScoldColors.CrimsonBright)
                    )
                    Text(
                        text = data.visuals.message,
                        color = Color(0xFFF5F7FA),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2
                    )
                }
            }
        }
    }
}

/**
 * Floating Nuvio-style pill dock: translucent obsidian glass capsule with
 * luminous hairline top border and snappy low-overhead active tab highlight.
 */
@Composable
private fun NuvioFloatingDock(
    currentTab: ScoldTab,
    onSelectTab: (ScoldTab) -> Unit
) {
    Surface(
        shape = CircleShape,
        color = Color(0xE80D1017),
        border = BorderStroke(0.8.dp, ScoldColors.GlassEdgeBrush),
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ScoldTab.entries.forEach { tab ->
                val selected = tab == currentTab
                val pillBg by animateColorAsState(
                    targetValue = if (selected) Color.White.copy(alpha = 0.14f) else Color.Transparent,
                    animationSpec = androidx.compose.animation.core.tween(140),
                    label = "dock_bg"
                )
                val iconTint by animateColorAsState(
                    targetValue = if (selected) Color.White else ScoldColors.TextSecondary.copy(alpha = 0.78f),
                    animationSpec = androidx.compose.animation.core.tween(140),
                    label = "dock_tint"
                )
                val interactionSource = remember { MutableInteractionSource() }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(pillBg)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) { onSelectTab(tab) }
                        .padding(
                            horizontal = if (selected) 14.dp else 13.dp,
                            vertical = 10.dp
                        )
                ) {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.icon,
                        contentDescription = tab.label,
                        tint = iconTint,
                        modifier = Modifier.size(21.dp)
                    )
                    if (selected) {
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = tab.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
