package com.scold.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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

enum class ScoldTab(val label: String, val icon: ImageVector) {
    Home("Home", Icons.Rounded.Home),
    Search("Search", Icons.Rounded.Search),
    Repos("Repos", Icons.Rounded.Extension),
    Library("Library", Icons.Rounded.Bookmark),
    Settings("Settings", Icons.Rounded.Settings)
}

class MainActivity : ComponentActivity() {
    private val viewModel: ScoldViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleRepoDeepLink(intent)

        setContent {
            val state by viewModel.uiState.collectAsState()
            ScoldTheme(accentName = state.settings.accentTheme) {
                ScoldRootApp(viewModel = viewModel)
            }
        }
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
        when (currentTab) {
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
                onReloadAllPlugins = { viewModel.reloadAllPlugins(silent = false) },
                onClearAllDownloads = viewModel::clearAllDownloads,
                onClearSearchHistory = viewModel::clearRecentSearches,
                onClearWatchHistory = viewModel::clearWatchHistory,
                onClearCache = viewModel::clearCache
            )
        }

        val showDetails = state.selectedDetails != null || state.isLoadingDetails || state.detailsError != null
        val showPlayer = state.playerRequest != null

        if (!showDetails && !showPlayer) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xE614141A),
                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.12f)),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ScoldTab.entries.forEach { tab ->
                        val selected = tab == currentTab
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) ScoldColors.CrimsonSoft else Color.Transparent)
                                .clickable { currentTab = tab }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = if (selected) ScoldColors.CrimsonBright else ScoldColors.TextSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = tab.label,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) Color.White else ScoldColors.TextSecondary
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showDetails && !showPlayer,
            enter = fadeIn(),
            exit = fadeOut()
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
                onClose = viewModel::closePlayer
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (!showDetails && !showPlayer) 86.dp else 18.dp)
        )
    }
}
