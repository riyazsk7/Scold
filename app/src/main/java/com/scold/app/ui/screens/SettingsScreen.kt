package com.scold.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.CloudSyncConfig
import com.scold.app.data.model.ScoldSettings
import com.scold.app.ui.components.ScoldBrandMark
import com.scold.app.ui.state.ScoldUiState
import com.scold.app.ui.theme.ScoldColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: ScoldUiState,
    onUpdateSettings: ((ScoldSettings) -> ScoldSettings) -> Unit,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String, String) -> Unit,
    onResetPassword: (String) -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
    onExportBackupJson: () -> String,
    onImportBackupJson: (String) -> Unit,
    onReloadAllPlugins: () -> Unit,
    onClearAllDownloads: () -> Unit,
    onClearSearchHistory: () -> Unit,
    onClearWatchHistory: () -> Unit,
    onClearCache: () -> Unit
) {
    val context = LocalContext.current
    var showAuthDialog by remember { mutableStateOf(false) }
    var showCloudConfigDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var showErrorLogDialog by remember { mutableStateOf(false) }

    var dirUrl by remember(state.settings.repoDirectoryUrl) {
        mutableStateOf(state.settings.repoDirectoryUrl)
    }
    var userAgent by remember(state.settings.customUserAgent) {
        mutableStateOf(state.settings.customUserAgent)
    }

    if (showAuthDialog) {
        EmailAuthDialog(
            isCloudConfigured = state.settings.cloudSyncConfig.isConfigured,
            isBusy = state.isAuthBusy,
            onDismiss = { showAuthDialog = false },
            onSignIn = { email, pw ->
                onSignIn(email, pw)
                showAuthDialog = false
            },
            onSignUp = { email, pw, name ->
                onSignUp(email, pw, name)
                showAuthDialog = false
            },
            onResetPassword = onResetPassword
        )
    }

    if (showCloudConfigDialog) {
        CloudSyncConfigDialog(
            current = state.settings.cloudSyncConfig,
            onDismiss = { showCloudConfigDialog = false },
            onSave = { cfg ->
                onUpdateSettings { it.copy(cloudSyncConfig = cfg) }
                showCloudConfigDialog = false
            }
        )
    }

    if (showImportDialog) {
        ImportBackupDialog(
            onDismiss = { showImportDialog = false },
            onImport = { json ->
                onImportBackupJson(json)
                showImportDialog = false
            }
        )
    }

    if (showErrorLogDialog) {
        val pluginErrors = state.installedPlugins.filter { it.lastError != null }
        val repoErrors = state.repos.filter { it.lastError != null }
        AlertDialog(
            onDismissRequest = { showErrorLogDialog = false },
            containerColor = ScoldColors.SurfaceElevated,
            title = { Text("Diagnostics & Errors", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (pluginErrors.isEmpty() && repoErrors.isEmpty()) {
                        Text("No repository or plugin errors recorded.", color = ScoldColors.Success)
                    } else {
                        repoErrors.forEach { r ->
                            Text("Repo • ${r.name}: ${r.lastError}", color = ScoldColors.Warning, fontSize = 12.sp)
                        }
                        pluginErrors.forEach { p ->
                            Text("Plugin • ${p.name}: ${p.lastError}", color = ScoldColors.Warning, fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showErrorLogDialog = false }) { Text("Close", color = Color.White) }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ScoldColors.Background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Settings", style = MaterialTheme.typography.headlineMedium)
        }

        // 1. Account & Sync
        item {
            SettingsCard(title = "Account & Sync") {
                val account = state.activeAccount
                if (account == null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Rounded.AccountCircle,
                            contentDescription = null,
                            tint = ScoldColors.TextMuted,
                            modifier = Modifier.size(44.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Sign in with Email", style = MaterialTheme.typography.titleMedium)
                            Text(
                                if (state.settings.cloudSyncConfig.isConfigured)
                                    "Cloud Sync ready (Firebase Auth + Firestore)"
                                else
                                    "Sync history, My List & settings per email profile",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { showAuthDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = ScoldColors.Crimson),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Email Login / Create Account", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            if (account.isCloudBacked) Icons.Rounded.CloudDone else Icons.Rounded.AccountCircle,
                            contentDescription = null,
                            tint = if (account.isCloudBacked) ScoldColors.Success else ScoldColors.CrimsonBright,
                            modifier = Modifier.size(42.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(account.displayName.ifBlank { account.email }, style = MaterialTheme.typography.titleMedium)
                            Text(account.email, style = MaterialTheme.typography.bodySmall)
                            Text(
                                buildString {
                                    append(if (account.isCloudBacked) "Cloud Sync" else "Local Profile")
                                    if (account.lastSyncedAt > 0L) {
                                        val fmt = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
                                        append(" • Synced ${fmt.format(Date(account.lastSyncedAt))}")
                                    }
                                },
                                fontSize = 11.sp,
                                color = if (account.isCloudBacked) ScoldColors.Success else ScoldColors.TextSecondary
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onSyncNow,
                            enabled = !state.isSyncing,
                            colors = ButtonDefaults.buttonColors(containerColor = ScoldColors.Crimson),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (state.isSyncing) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Text("Sync Now", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ScoldColors.Border),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                        ) {
                            Icon(androidx.compose.material.icons.Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Sign Out")
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                ToggleRow(
                    title = "Auto-sync changes",
                    subtitle = "Automatically sync history, My List & settings when updated",
                    checked = state.settings.autoSyncOnChange,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(autoSyncOnChange = v) } }
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showCloudConfigDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ScoldColors.Border),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(15.dp), tint = ScoldColors.TextPrimary)
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (state.settings.cloudSyncConfig.isConfigured) "Cloud Linked" else "Firebase Sync",
                            fontSize = 11.sp,
                            color = Color.White
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            val json = onExportBackupJson()
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "application/json"
                                putExtra(Intent.EXTRA_TEXT, json)
                                putExtra(Intent.EXTRA_SUBJECT, "Scold Backup JSON")
                            }
                            context.startActivity(Intent.createChooser(send, "Export Scold Backup"))
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ScoldColors.Border),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Export", fontSize = 11.sp, color = Color.White)
                    }
                    OutlinedButton(
                        onClick = { showImportDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ScoldColors.Border),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Import", fontSize = 11.sp, color = Color.White)
                    }
                }
            }
        }

        // 2. Playback
        item {
            SettingsCard(title = "Playback") {
                ChipSelector(
                    label = "Preferred Quality",
                    options = listOf("Auto", "4K", "1080p", "720p", "480p"),
                    selected = state.settings.preferredQuality,
                    onSelect = { q -> onUpdateSettings { it.copy(preferredQuality = q) } }
                )
                Spacer(Modifier.height(8.dp))
                ChipSelector(
                    label = "Seek Step",
                    options = listOf("5s", "10s", "15s", "30s"),
                    selected = "${state.settings.seekStepSeconds}s",
                    onSelect = { s ->
                        val v = s.removeSuffix("s").toIntOrNull() ?: 10
                        onUpdateSettings { it.copy(seekStepSeconds = v) }
                    }
                )
                Spacer(Modifier.height(8.dp))
                ChipSelector(
                    label = "Default Speed",
                    options = listOf("0.75x", "1.0x", "1.25x", "1.5x", "2.0x"),
                    selected = "${state.settings.defaultPlaybackSpeed}x",
                    onSelect = { sp ->
                        val v = sp.removeSuffix("x").toFloatOrNull() ?: 1.0f
                        onUpdateSettings { it.copy(defaultPlaybackSpeed = v) }
                    }
                )
                Spacer(Modifier.height(8.dp))
                ChipSelector(
                    label = "Default Aspect Ratio",
                    options = listOf("Fit", "Zoom", "Fill"),
                    selected = state.settings.defaultAspectMode,
                    onSelect = { m -> onUpdateSettings { it.copy(defaultAspectMode = m) } }
                )
                Spacer(Modifier.height(8.dp))
                ToggleRow(
                    title = "Auto-play next episode",
                    subtitle = "Automatically play next episode when current ends",
                    checked = state.settings.autoPlayNext,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(autoPlayNext = v) } }
                )
                ToggleRow(
                    title = "Auto-try next server on error",
                    subtitle = "Automatically fall back to backup servers when a stream fails",
                    checked = state.settings.autoTryNextServer,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(autoTryNextServer = v) } }
                )
                ToggleRow(
                    title = "Resume playback",
                    subtitle = "Start movies & episodes from your last saved timestamp",
                    checked = state.settings.resumePlayback,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(resumePlayback = v) } }
                )
                ToggleRow(
                    title = "Double-tap to seek",
                    subtitle = "Use double-tap gestures on left/right sides of player",
                    checked = state.settings.doubleTapToSeek,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(doubleTapToSeek = v) } }
                )
            }
        }

        // 3. Subtitles
        item {
            SettingsCard(title = "Subtitles") {
                Text("Font Size: ${state.settings.subtitleSizeSp.toInt()}sp", style = MaterialTheme.typography.titleMedium)
                Slider(
                    value = state.settings.subtitleSizeSp,
                    onValueChange = { v -> onUpdateSettings { it.copy(subtitleSizeSp = v) } },
                    valueRange = 12f..32f,
                    colors = SliderDefaults.colors(
                        thumbColor = ScoldColors.Crimson,
                        activeTrackColor = ScoldColors.Crimson,
                        inactiveTrackColor = ScoldColors.SurfaceBright
                    )
                )
                ChipSelector(
                    label = "Text Color",
                    options = listOf("White", "Yellow", "Cyan"),
                    selected = state.settings.subtitleTextColor,
                    onSelect = { c -> onUpdateSettings { it.copy(subtitleTextColor = c) } }
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Background Opacity: ${(state.settings.subtitleBgOpacity * 100).toInt()}%",
                    style = MaterialTheme.typography.titleMedium
                )
                Slider(
                    value = state.settings.subtitleBgOpacity,
                    onValueChange = { v -> onUpdateSettings { it.copy(subtitleBgOpacity = v) } },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = ScoldColors.Crimson,
                        activeTrackColor = ScoldColors.Crimson,
                        inactiveTrackColor = ScoldColors.SurfaceBright
                    )
                )
                ToggleRow(
                    title = "Edge outline",
                    subtitle = "Add dark border around subtitle text for legibility",
                    checked = state.settings.subtitleEdgeOutline,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(subtitleEdgeOutline = v) } }
                )
            }
        }

        // 4. Downloads
        item {
            SettingsCard(title = "Downloads") {
                ToggleRow(
                    title = "Download on Wi-Fi only",
                    subtitle = "Prevent mobile data usage for offline downloads",
                    checked = state.settings.wifiOnlyDownloads,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(wifiOnlyDownloads = v) } }
                )
                Spacer(Modifier.height(8.dp))
                ChipSelector(
                    label = "Default Download Quality",
                    options = listOf("4K", "1080p", "720p", "480p"),
                    selected = state.settings.defaultDownloadQuality,
                    onSelect = { q -> onUpdateSettings { it.copy(defaultDownloadQuality = q) } }
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Offline storage used: ${formatBytes(state.downloadStorageBytes)} (${state.downloads.size} items)",
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onClearAllDownloads,
                    border = BorderStroke(1.dp, ScoldColors.Danger.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Delete All Downloads", color = ScoldColors.Danger, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // 5. Extensions & Repositories
        item {
            SettingsCard(title = "Extensions & Repositories") {
                ToggleRow(
                    title = "Auto-load extensions on launch",
                    subtitle = "Load enabled .cs3 plugins automatically when Scold starts",
                    checked = state.settings.autoLoadPluginsOnStart,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(autoLoadPluginsOnStart = v) } }
                )
                ToggleRow(
                    title = "Auto-check repo updates",
                    subtitle = "Refresh extension repositories quietly on startup",
                    checked = state.settings.autoCheckRepoUpdates,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(autoCheckRepoUpdates = v) } }
                )
                ToggleRow(
                    title = "jsDelivr mirror fallback",
                    subtitle = "Fallback to cdn.jsdelivr.net when raw.githubusercontent.com fails",
                    checked = state.settings.useMirrorFallback,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(useMirrorFallback = v) } }
                )
                Spacer(Modifier.height(8.dp))
                Text("Repository Directory URL", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = dirUrl,
                    onValueChange = { dirUrl = it },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ScoldColors.Crimson,
                        unfocusedBorderColor = ScoldColors.Border,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onUpdateSettings { it.copy(repoDirectoryUrl = dirUrl.trim()) } },
                        colors = ButtonDefaults.buttonColors(containerColor = ScoldColors.Crimson),
                        shape = RoundedCornerShape(10.dp)
                    ) { Text("Save URL", fontWeight = FontWeight.Bold) }
                    Button(
                        onClick = {
                            dirUrl = ScoldSettings.DEFAULT_REPO_DIRECTORY_URL
                            onUpdateSettings { it.copy(repoDirectoryUrl = ScoldSettings.DEFAULT_REPO_DIRECTORY_URL) }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ScoldColors.SurfaceBright),
                        shape = RoundedCornerShape(10.dp)
                    ) { Text("Reset") }
                    Button(
                        onClick = onReloadAllPlugins,
                        colors = ButtonDefaults.buttonColors(containerColor = ScoldColors.SurfaceBright),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // 6. Appearance
        item {
            SettingsCard(title = "Appearance") {
                Text("Accent Color", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ScoldColors.accentOptions.forEach { (name, color) ->
                        val selected = state.settings.accentTheme == name
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.25f),
                                    shape = CircleShape
                                )
                                .clickable { onUpdateSettings { it.copy(accentTheme = name) } },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(Icons.Rounded.Check, contentDescription = name, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                ChipSelector(
                    label = "Poster Grid Columns",
                    options = listOf("2", "3", "4"),
                    selected = state.settings.posterGridColumns.toString(),
                    onSelect = { cols -> onUpdateSettings { it.copy(posterGridColumns = cols.toIntOrNull() ?: 3) } }
                )
                Spacer(Modifier.height(8.dp))
                ToggleRow(
                    title = "Show provider badges",
                    subtitle = "Display extension name tags on poster cards",
                    checked = state.settings.showProviderBadges,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(showProviderBadges = v) } }
                )
                ToggleRow(
                    title = "Show rating badges",
                    subtitle = "Display star ratings on poster cards",
                    checked = state.settings.showRatingBadges,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(showRatingBadges = v) } }
                )
            }
        }

        // 7. Network & Privacy
        item {
            SettingsCard(title = "Network & Privacy") {
                ChipSelector(
                    label = "DNS-over-HTTPS (DoH)",
                    options = listOf("Cloudflare", "Google", "System"),
                    selected = state.settings.dnsProvider,
                    onSelect = { d -> onUpdateSettings { it.copy(dnsProvider = d) } }
                )
                Spacer(Modifier.height(8.dp))
                ChipSelector(
                    label = "Request Timeout",
                    options = listOf("10s", "20s", "30s", "45s"),
                    selected = "${state.settings.requestTimeoutSeconds}s",
                    onSelect = { t ->
                        onUpdateSettings { it.copy(requestTimeoutSeconds = t.removeSuffix("s").toIntOrNull() ?: 20) }
                    }
                )
                Spacer(Modifier.height(8.dp))
                Text("Custom User-Agent", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = userAgent,
                    onValueChange = { userAgent = it },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ScoldColors.Crimson,
                        unfocusedBorderColor = ScoldColors.Border,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onUpdateSettings { it.copy(customUserAgent = userAgent.trim()) } },
                        colors = ButtonDefaults.buttonColors(containerColor = ScoldColors.SurfaceBright),
                        shape = RoundedCornerShape(10.dp)
                    ) { Text("Apply UA") }
                    OutlinedButton(onClick = onClearSearchHistory, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, ScoldColors.Border)) {
                        Text("Clear Searches", fontSize = 11.sp, color = Color.White)
                    }
                    OutlinedButton(onClick = onClearWatchHistory, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, ScoldColors.Border)) {
                        Text("Clear History", fontSize = 11.sp, color = Color.White)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onClearCache,
                    colors = ButtonDefaults.buttonColors(containerColor = ScoldColors.SurfaceBright),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Clear Image & Network Cache", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // 8. Diagnostics & About
        item {
            SettingsCard(title = "Diagnostics & About") {
                ScoldBrandMark()
                Spacer(Modifier.height(6.dp))
                Text("Scold v${com.scold.app.BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Loaded providers: ${state.activeProviders.size} • Installed extensions: ${state.installedPlugins.size}",
                    style = MaterialTheme.typography.bodySmall
                )
                if (state.activeProviders.isNotEmpty()) {
                    Text(state.activeProviders.joinToString(", "), style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showErrorLogDialog = true },
                        border = BorderStroke(1.dp, ScoldColors.Border),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Error Logs", color = Color.White)
                    }
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/riyazsk7/Scold/releases"))
                            context.startActivity(intent)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ScoldColors.Crimson),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Check Updates", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmailAuthDialog(
    isCloudConfigured: Boolean,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String, String) -> Unit,
    onResetPassword: (String) -> Unit
) {
    var isCreateMode by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ScoldColors.Crimson,
        unfocusedBorderColor = ScoldColors.Border,
        focusedContainerColor = ScoldColors.Surface,
        unfocusedContainerColor = ScoldColors.Surface,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = ScoldColors.CrimsonBright,
        unfocusedLabelColor = ScoldColors.TextSecondary,
        cursorColor = ScoldColors.Crimson
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ScoldColors.SurfaceElevated,
        shape = RoundedCornerShape(24.dp),
        title = { Text(if (isCreateMode) "Create Scold Account" else "Email Login", color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    if (isCloudConfigured)
                        "Connected to Firebase Cloud Sync. Your history, My List, and settings sync across devices."
                    else
                        "Creates a local password-protected email profile on this device. Connect Firebase in Settings for cross-device cloud sync.",
                    style = MaterialTheme.typography.bodySmall
                )
                if (isCreateMode) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = { isCreateMode = !isCreateMode }) {
                        Text(
                            if (isCreateMode) "Have an account? Sign In" else "New? Create Account",
                            color = ScoldColors.CrimsonBright,
                            fontSize = 12.sp
                        )
                    }
                    if (!isCreateMode && isCloudConfigured) {
                        TextButton(onClick = { onResetPassword(email) }) {
                            Text("Forgot?", color = ScoldColors.TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isBusy && email.isNotBlank() && password.length >= 6,
                onClick = {
                    if (isCreateMode) onSignUp(email, password, name)
                    else onSignIn(email, password)
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF07080B))
            ) {
                Text(if (isCreateMode) "Create Account" else "Sign In", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = ScoldColors.TextSecondary) }
        }
    )
}

@Composable
private fun CloudSyncConfigDialog(
    current: CloudSyncConfig,
    onDismiss: () -> Unit,
    onSave: (CloudSyncConfig) -> Unit
) {
    var projectId by remember { mutableStateOf(current.firebaseProjectId) }
    var apiKey by remember { mutableStateOf(current.firebaseApiKey) }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ScoldColors.Crimson,
        unfocusedBorderColor = ScoldColors.Border,
        focusedContainerColor = ScoldColors.Surface,
        unfocusedContainerColor = ScoldColors.Surface,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = ScoldColors.CrimsonBright,
        unfocusedLabelColor = ScoldColors.TextSecondary,
        cursorColor = ScoldColors.Crimson
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ScoldColors.SurfaceElevated,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Firebase Cloud Sync", color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Optional: connect your own Firebase project (Email/Password Auth + Firestore enabled) to sync across devices.",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = projectId,
                    onValueChange = { projectId = it },
                    label = { Text("Firebase Project ID") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text("Firebase Web API Key") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(CloudSyncConfig(projectId.trim(), apiKey.trim())) },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF07080B))
            ) { Text("Save", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = ScoldColors.TextSecondary) }
        }
    )
}

@Composable
private fun ImportBackupDialog(
    onDismiss: () -> Unit,
    onImport: (String) -> Unit
) {
    var jsonText by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ScoldColors.SurfaceElevated,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Import Scold Backup JSON", color = Color.White) },
        text = {
            OutlinedTextField(
                value = jsonText,
                onValueChange = { jsonText = it },
                placeholder = { Text("Paste exported Scold JSON backup here…", fontSize = 12.sp, color = ScoldColors.TextMuted) },
                minLines = 4,
                maxLines = 8,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ScoldColors.Crimson,
                    unfocusedBorderColor = ScoldColors.Border,
                    focusedContainerColor = ScoldColors.Surface,
                    unfocusedContainerColor = ScoldColors.Surface,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = ScoldColors.Crimson
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onImport(jsonText.trim()) },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF07080B))
            ) { Text("Import", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = ScoldColors.TextSecondary) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipSelector(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Text(label, style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(4.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEach { opt ->
            val isSelected = opt == selected
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(opt) },
                label = { Text(opt, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                shape = CircleShape,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color.White,
                    selectedLabelColor = Color(0xFF07080B),
                    containerColor = ScoldColors.SurfaceElevated,
                    labelColor = ScoldColors.TextSecondary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = ScoldColors.GlassBorder,
                    selectedBorderColor = Color.White
                )
            )
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = ScoldColors.Surface,
        border = BorderStroke(0.7.dp, ScoldColors.GlassBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                title.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = ScoldColors.CrimsonBright,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF07080B),
                checkedTrackColor = Color.White,
                uncheckedThumbColor = ScoldColors.TextSecondary,
                uncheckedTrackColor = ScoldColors.SurfaceElevated
            )
        )
    }
}
