package com.scold.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.DirectoryRepo
import com.scold.app.data.model.InstalledPlugin
import com.scold.app.data.model.RemotePlugin
import com.scold.app.data.model.RepoEntry
import com.scold.app.ui.components.AddRepoDialog
import com.scold.app.ui.components.ScoldImage
import com.scold.app.ui.components.StatusDot
import com.scold.app.ui.state.ScoldUiState
import com.scold.app.ui.theme.ScoldColors

@Composable
fun ExtensionsScreen(
    state: ScoldUiState,
    onAddRepo: (String, Boolean) -> Unit,
    onRemoveRepo: (RepoEntry) -> Unit,
    onRefreshRepos: () -> Unit,
    onLoadDirectory: (Boolean) -> Unit,
    onAddAllVerified: () -> Unit,
    onInstallPlugin: (RemotePlugin) -> Unit,
    onTogglePlugin: (InstalledPlugin) -> Unit,
    onUninstallPlugin: (InstalledPlugin) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }
    var filterText by remember { mutableStateOf("") }
    var selectedRepoFilter by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(selectedTab) {
        if (selectedTab == 1) onLoadDirectory(false)
    }

    if (showAddDialog) {
        AddRepoDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { url -> onAddRepo(url, false) }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScoldColors.Background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Repositories", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "${state.installedPlugins.count { it.enabled }} active • ${state.repos.size} repos • ${state.remotePlugins.size} available",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = {
                    if (selectedTab == 0) onRefreshRepos() else onLoadDirectory(true)
                }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Sync", tint = Color.White)
                }
                Button(
                    onClick = { showAddDialog = true },
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 15.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF07080B)
                    )
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        Surface(
            shape = CircleShape,
            color = ScoldColors.Surface,
            border = BorderStroke(0.7.dp, ScoldColors.GlassBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    "Extensions (${state.installedPlugins.size})",
                    "All Repos (${state.directoryRepos.size})"
                ).forEachIndexed { idx, label ->
                    val selected = idx == selectedTab
                    Surface(
                        shape = CircleShape,
                        color = if (selected) Color.White else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .clickable { selectedTab = idx }
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Color(0xFF07080B) else ScoldColors.TextSecondary,
                            modifier = Modifier.padding(vertical = 9.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = filterText,
            onValueChange = { filterText = it },
            placeholder = {
                Text(
                    if (selectedTab == 0) "Filter extensions, language, type…" else "Search all CloudStream repos…",
                    fontSize = 13.sp,
                    color = ScoldColors.TextMuted
                )
            },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ScoldColors.TextMuted) },
            trailingIcon = {
                if (filterText.isNotEmpty()) {
                    IconButton(onClick = { filterText = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = ScoldColors.TextMuted)
                    }
                }
            },
            singleLine = true,
            shape = CircleShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = ScoldColors.SurfaceElevated,
                unfocusedContainerColor = ScoldColors.Surface,
                focusedBorderColor = ScoldColors.GlassBorderStrong,
                unfocusedBorderColor = ScoldColors.GlassBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = ScoldColors.Crimson
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )

        if (selectedTab == 0) {
            InstalledAndAvailableTab(
                state = state,
                filter = filterText,
                selectedRepoUrl = selectedRepoFilter,
                onSelectRepoFilter = { url ->
                    selectedRepoFilter = if (selectedRepoFilter == url) null else url
                },
                onRemoveRepo = { repo ->
                    if (selectedRepoFilter == repo.url) selectedRepoFilter = null
                    onRemoveRepo(repo)
                },
                onInstallPlugin = onInstallPlugin,
                onTogglePlugin = onTogglePlugin,
                onUninstallPlugin = onUninstallPlugin,
                onBrowseAllRepos = { selectedTab = 1 }
            )
        } else {
            AllReposDirectoryTab(
                state = state,
                filter = filterText,
                onAddRepo = { url, verified ->
                    onAddRepo(url, verified)
                },
                onAddAllVerified = onAddAllVerified,
                onRetry = { onLoadDirectory(true) }
            )
        }
    }
}

@Composable
private fun InstalledAndAvailableTab(
    state: ScoldUiState,
    filter: String,
    selectedRepoUrl: String?,
    onSelectRepoFilter: (String) -> Unit,
    onRemoveRepo: (RepoEntry) -> Unit,
    onInstallPlugin: (RemotePlugin) -> Unit,
    onTogglePlugin: (InstalledPlugin) -> Unit,
    onUninstallPlugin: (InstalledPlugin) -> Unit,
    onBrowseAllRepos: () -> Unit
) {
    val q = filter.trim().lowercase()
    val remoteById = remember(state.remotePlugins) {
        state.remotePlugins.associateBy { it.uniqueId }
    }
    val filteredInstalled = state.installedPlugins.filter {
        (selectedRepoUrl == null || it.repoUrl == selectedRepoUrl) &&
            (q.isEmpty() || it.name.lowercase().contains(q) || it.repoName.lowercase().contains(q))
    }
    val installedIds = state.installedPlugins.map { it.uniqueId }.toSet()
    val filteredAvailable = state.remotePlugins.filter {
        it.uniqueId !in installedIds &&
            (selectedRepoUrl == null || it.repoUrl == selectedRepoUrl) &&
            (q.isEmpty() ||
                it.name.lowercase().contains(q) ||
                it.repoName.lowercase().contains(q) ||
                it.language?.lowercase()?.contains(q) == true ||
                it.tvTypes.any { t -> t.lowercase().contains(q) })
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (state.isRefreshingRepos) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        color = ScoldColors.Crimson,
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Syncing repositories (mirror fallback active)…", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        if (state.repos.isEmpty() && state.installedPlugins.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ScoldColors.Surface,
                    border = BorderStroke(1.dp, ScoldColors.Border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Extension,
                            contentDescription = null,
                            tint = ScoldColors.Crimson,
                            modifier = Modifier.size(38.dp)
                        )
                        Text("No repositories added yet", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Browse the All Repos directory or paste any repo.json URL / shortcode (e.g. phisher, csx, cnc, official, mega).",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = onBrowseAllRepos,
                            colors = ButtonDefaults.buttonColors(containerColor = ScoldColors.Crimson),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Open All Repos Directory", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (state.repos.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Added Repositories (tap to filter)", style = MaterialTheme.typography.titleMedium)
                    if (selectedRepoUrl != null) {
                        FilterChip(
                            selected = true,
                            onClick = { onSelectRepoFilter(selectedRepoUrl) },
                            label = { Text("Show All", fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ScoldColors.CrimsonSoft,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
            items(state.repos, key = { it.url }) { repo ->
                AddedRepoCard(
                    repo = repo,
                    selected = repo.url == selectedRepoUrl,
                    onClick = { onSelectRepoFilter(repo.url) },
                    onRemove = { onRemoveRepo(repo) }
                )
            }
        }

        if (filteredInstalled.isNotEmpty()) {
            item {
                Text("Installed Extensions", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 10.dp))
            }
            items(filteredInstalled, key = { "inst_${it.uniqueId}" }) { plugin ->
                val remoteMatch = remoteById[plugin.uniqueId]
                val hasUpdate = remoteMatch != null && remoteMatch.version > plugin.version
                InstalledPluginCard(
                    plugin = plugin,
                    hasUpdate = hasUpdate,
                    isBusy = plugin.uniqueId in state.busyPluginIds,
                    onUpdate = { if (remoteMatch != null) onInstallPlugin(remoteMatch) },
                    onToggle = { onTogglePlugin(plugin) },
                    onUninstall = { onUninstallPlugin(plugin) }
                )
            }
        }

        if (filteredAvailable.isNotEmpty()) {
            item {
                Text(
                    "Available to Install (${filteredAvailable.size})",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
            items(filteredAvailable.take(250), key = { "rem_${it.uniqueId}" }) { plugin ->
                RemotePluginCard(
                    plugin = plugin,
                    isBusy = plugin.uniqueId in state.busyPluginIds,
                    onInstall = { onInstallPlugin(plugin) }
                )
            }
        }
    }
}

@Composable
private fun AllReposDirectoryTab(
    state: ScoldUiState,
    filter: String,
    onAddRepo: (String, Boolean) -> Unit,
    onAddAllVerified: () -> Unit,
    onRetry: () -> Unit
) {
    val q = filter.trim().lowercase()
    val filtered = state.directoryRepos.filter {
        q.isEmpty() ||
            it.name.lowercase().contains(q) ||
            it.description.lowercase().contains(q) ||
            it.url.lowercase().contains(q)
    }
    val stillLoadingCount = state.directoryRepos.count { !it.isLoaded }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (state.isLoadingDirectory && state.directoryRepos.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(color = ScoldColors.Crimson)
                        Text("Fetching CloudStream repository index…", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else if (state.directoryError != null && state.directoryRepos.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ScoldColors.Surface,
                    border = BorderStroke(1.dp, ScoldColors.Danger.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Could not load repository directory", style = MaterialTheme.typography.titleMedium)
                        Text(state.directoryError, style = MaterialTheme.typography.bodySmall)
                        Text(
                            "Tip: Check DNS-over-HTTPS (Cloudflare) in Settings → Network if raw.githubusercontent.com is blocked by your ISP.",
                            fontSize = 11.sp,
                            color = ScoldColors.TextSecondary
                        )
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(containerColor = ScoldColors.Crimson)
                        ) { Text("Retry") }
                    }
                }
            }
        } else {
            if (stillLoadingCount > 0) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 2.dp)
                    ) {
                        CircularProgressIndicator(
                            color = ScoldColors.Crimson,
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp
                        )
                        Text(
                            "Enriching details ($stillLoadingCount remaining)…",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            if (filtered.any { it.isVerified && !it.isAdded }) {
                item {
                    OutlinedButton(
                        onClick = onAddAllVerified,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ScoldColors.Verified.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ScoldColors.Verified),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Add All Verified Repositories", fontWeight = FontWeight.Bold)
                    }
                }
            }
            items(filtered, key = { it.url }) { dir ->
                DirectoryRepoCard(
                    repo = dir,
                    onAdd = { onAddRepo(dir.url, dir.isVerified) }
                )
            }
        }
    }
}

@Composable
private fun AddedRepoCard(
    repo: RepoEntry,
    selected: Boolean,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) ScoldColors.CrimsonSoft else ScoldColors.Surface,
        border = BorderStroke(
            if (selected) 1.2.dp else 0.7.dp,
            when {
                selected -> ScoldColors.Crimson
                repo.lastError != null -> ScoldColors.Warning.copy(alpha = 0.6f)
                else -> ScoldColors.Border
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(repo.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (repo.isVerified) {
                        Icon(Icons.Rounded.Verified, contentDescription = "Verified", tint = ScoldColors.Verified, modifier = Modifier.size(14.dp))
                    }
                }
                Text(
                    "${repo.pluginCount} extensions • ${repo.description.ifBlank { repo.url }}",
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (repo.lastError != null) {
                    Text(
                        "⚠ ${repo.lastError}",
                        fontSize = 10.sp,
                        color = ScoldColors.Warning,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Rounded.Delete, contentDescription = "Remove Repo", tint = ScoldColors.TextMuted, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun InstalledPluginCard(
    plugin: InstalledPlugin,
    hasUpdate: Boolean,
    isBusy: Boolean,
    onUpdate: () -> Unit,
    onToggle: () -> Unit,
    onUninstall: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ScoldColors.SurfaceElevated,
        border = BorderStroke(
            0.8.dp,
            if (plugin.lastError != null) ScoldColors.Warning.copy(alpha = 0.6f) else ScoldColors.Border
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ScoldImage(
                    url = plugin.iconUrl,
                    contentDescription = plugin.name,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(11.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(plugin.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "v${plugin.version} • ${plugin.repoName}",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (plugin.lastError != null) {
                        Text(
                            "⚠ ${plugin.lastError}",
                            fontSize = 11.sp,
                            color = ScoldColors.Warning,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else if (plugin.registeredProviders.isNotEmpty()) {
                        Text(
                            "Active: ${plugin.registeredProviders.joinToString(", ")}",
                            fontSize = 10.sp,
                            color = ScoldColors.Success,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Switch(
                    checked = plugin.enabled,
                    onCheckedChange = { onToggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF07080B),
                        checkedTrackColor = Color.White,
                        uncheckedThumbColor = ScoldColors.TextSecondary,
                        uncheckedTrackColor = ScoldColors.Surface
                    )
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (hasUpdate) {
                    if (isBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = ScoldColors.Crimson)
                    } else {
                        OutlinedButton(
                            onClick = onUpdate,
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            border = BorderStroke(0.8.dp, ScoldColors.Verified.copy(alpha = 0.6f))
                        ) {
                            Icon(Icons.Rounded.Update, contentDescription = "Update", tint = ScoldColors.Verified, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Update", fontSize = 11.sp, color = ScoldColors.Verified, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                }
                Surface(
                    shape = CircleShape,
                    color = ScoldColors.Surface,
                    border = BorderStroke(0.6.dp, ScoldColors.GlassBorder),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onUninstall)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Uninstall", tint = ScoldColors.TextMuted, modifier = Modifier.size(14.dp))
                        Text("Remove", fontSize = 10.5.sp, color = ScoldColors.TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun RemotePluginCard(
    plugin: RemotePlugin,
    isBusy: Boolean,
    onInstall: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ScoldColors.Surface,
        border = BorderStroke(0.6.dp, ScoldColors.Border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ScoldImage(
                url = plugin.iconUrl,
                contentDescription = plugin.name,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        plugin.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    StatusDot(plugin.status)
                }
                Text(
                    buildString {
                        append("v${plugin.version} • ${plugin.repoName}")
                        if (!plugin.language.isNullOrBlank()) append(" • ${plugin.language}")
                        if (plugin.tvTypes.isNotEmpty()) append(" • ${plugin.tvTypes.take(2).joinToString("/")}")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (plugin.description.isNotBlank()) {
                    Text(
                        plugin.description,
                        fontSize = 11.sp,
                        color = ScoldColors.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (isBusy) {
                CircularProgressIndicator(
                    color = ScoldColors.Crimson,
                    modifier = Modifier.size(26.dp),
                    strokeWidth = 2.5.dp
                )
            } else {
                IconButton(
                    onClick = onInstall,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(ScoldColors.CrimsonSoft)
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = "Install", tint = ScoldColors.CrimsonBright, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun DirectoryRepoCard(
    repo: DirectoryRepo,
    onAdd: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ScoldColors.Surface,
        border = BorderStroke(0.7.dp, if (repo.isVerified) ScoldColors.Verified.copy(alpha = 0.35f) else ScoldColors.Border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(repo.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (repo.isVerified) {
                        Icon(Icons.Rounded.Verified, contentDescription = "Verified", tint = ScoldColors.Verified, modifier = Modifier.size(15.dp))
                    }
                }
                if (repo.description.isNotBlank()) {
                    Text(
                        repo.description,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    repo.url,
                    fontSize = 10.sp,
                    color = ScoldColors.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (repo.isAdded) {
                Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = "Added",
                    tint = ScoldColors.Success,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Button(
                    onClick = onAdd,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ScoldColors.Crimson)
                ) {
                    Text("Add", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}
