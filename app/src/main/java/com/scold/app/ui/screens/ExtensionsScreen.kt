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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.DirectoryRepo
import com.scold.app.data.model.InstalledPlugin
import com.scold.app.data.model.RemotePlugin
import com.scold.app.data.model.RepoEntry
import com.scold.app.data.model.StremioAddon
import com.scold.app.data.stremio.StremioAddonClient
import com.scold.app.ui.components.AddRepoDialog
import com.scold.app.ui.components.AddStremioAddonDialog
import com.scold.app.ui.components.GlassCircleButton
import com.scold.app.ui.components.ScoldImage
import com.scold.app.ui.components.StatusDot
import com.scold.app.ui.state.ScoldUiState
import com.scold.app.ui.theme.ScoldColors

private val ExtensionCategories = listOf(
    "All",
    "Installed",
    "Updates",
    "Movies",
    "Series",
    "Anime",
    "Asian",
    "Indian",
    "Live TV",
    "4K / Multi",
    "Docs",
    "Cartoon"
)

private val RepoDirectoryCategories = listOf(
    "All",
    "Verified",
    "Added",
    "Movies",
    "Anime",
    "Asian",
    "Regional",
    "Multi"
)

private val RepoBadgeColors = listOf(
    Color(0xFF38BDF8),
    Color(0xFF8B5CF6),
    Color(0xFF10B981),
    Color(0xFFF59E0B),
    Color(0xFFFB7185),
    Color(0xFF06B6D4),
    Color(0xFFEC4899)
)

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
    onUninstallPlugin: (InstalledPlugin) -> Unit,
    onAddStremioAddon: (String) -> Unit = {},
    onToggleStremioAddon: (StremioAddon) -> Unit = {},
    onRemoveStremioAddon: (StremioAddon) -> Unit = {},
    onRefreshStremioAddons: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showAddStremioDialog by remember { mutableStateOf(false) }
    var filterText by remember { mutableStateOf("") }
    var selectedRepoFilter by remember { mutableStateOf<String?>(null) }
    var selectedExtCategory by remember { mutableStateOf("All") }
    var selectedDirCategory by remember { mutableStateOf("All") }

    // Preload directory silently on entering Repositories so "All Repos" count isn't stuck at 0
    LaunchedEffect(Unit) {
        if (state.directoryRepos.isEmpty() && !state.isLoadingDirectory) {
            onLoadDirectory(false)
        }
    }

    if (showAddDialog) {
        AddRepoDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { url -> onAddRepo(url, false) }
        )
    }
    if (showAddStremioDialog) {
        AddStremioAddonDialog(
            onDismiss = { showAddStremioDialog = false },
            onAdd = { url -> onAddStremioAddon(url) }
        )
    }

    val activeCount = remember(state.installedPlugins) {
        state.installedPlugins.count { it.enabled }
    }
    val activeStremioCount = remember(state.stremioAddons) {
        state.stremioAddons.count { it.enabled }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        // Sleek Modern Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Extensions", style = MaterialTheme.typography.headlineMedium)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeaderStatBadge(text = "$activeCount CS3", color = ScoldColors.Success)
                    HeaderStatBadge(text = "$activeStremioCount Stremio", color = Color(0xFFA78BFA))
                    HeaderStatBadge(text = "${state.repos.size} repos", color = ScoldColors.Verified)
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassCircleButton(
                    icon = Icons.Rounded.Refresh,
                    contentDescription = "Sync",
                    onClick = {
                        when (selectedTab) {
                            0 -> onRefreshRepos()
                            1 -> onRefreshStremioAddons()
                            else -> onLoadDirectory(true)
                        }
                    },
                    size = 38.dp,
                    iconSize = 18.dp,
                    containerColor = ScoldColors.SurfaceElevated
                )
                Button(
                    onClick = {
                        if (selectedTab == 1) showAddStremioDialog = true
                        else showAddDialog = true
                    },
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ScoldColors.TextPrimary,
                        contentColor = ScoldColors.Background
                    ),
                    modifier = Modifier.height(38.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (selectedTab == 1) "Add-on" else "Add", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        // Frosted Glass Segmented Tab Switcher (CloudStream | Stremio | Discover)
        Surface(
            shape = CircleShape,
            color = ScoldColors.Surface,
            border = BorderStroke(0.75.dp, ScoldColors.GlassBorder),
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
                val repoTabLabel = if (state.directoryRepos.isNotEmpty()) {
                    "Discover (${state.directoryRepos.size})"
                } else {
                    "Discover"
                }
                listOf(
                    "CS3 (${state.installedPlugins.size})",
                    "Stremio (${state.stremioAddons.size})",
                    repoTabLabel
                ).forEachIndexed { idx, label ->
                    val selected = idx == selectedTab
                    Surface(
                        shape = CircleShape,
                        color = if (selected) ScoldColors.TextPrimary else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .clickable { selectedTab = idx }
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) ScoldColors.Background else ScoldColors.TextSecondary,
                            modifier = Modifier.padding(vertical = 9.dp, horizontal = 4.dp),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Glass Search Field
        OutlinedTextField(
            value = filterText,
            onValueChange = { filterText = it },
            placeholder = {
                Text(
                    when (selectedTab) {
                        0 -> "Search extensions, language, genre…"
                        1 -> "Search installed Stremio add-ons…"
                        else -> "Search community repositories…"
                    },
                    fontSize = 13.sp,
                    color = ScoldColors.TextMuted
                )
            },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ScoldColors.TextMuted, modifier = Modifier.size(19.dp)) },
            trailingIcon = {
                if (filterText.isNotEmpty()) {
                    IconButton(onClick = { filterText = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = ScoldColors.TextMuted, modifier = Modifier.size(18.dp))
                    }
                }
            },
            singleLine = true,
            shape = CircleShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = ScoldColors.SurfaceElevated,
                unfocusedContainerColor = ScoldColors.Surface,
                focusedBorderColor = ScoldColors.Crimson.copy(alpha = 0.7f),
                unfocusedBorderColor = ScoldColors.GlassBorder,
                focusedTextColor = ScoldColors.TextPrimary,
                unfocusedTextColor = ScoldColors.TextPrimary,
                cursorColor = ScoldColors.Crimson
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )

        com.scold.app.ui.components.ScoldPullToRefresh(
            isRefreshing = when (selectedTab) {
                0 -> state.isRefreshingRepos
                1 -> state.isRefreshingStremioAddons || state.isInstallingStremioAddon
                else -> state.isLoadingDirectory
            },
            onRefresh = {
                when (selectedTab) {
                    0 -> onRefreshRepos()
                    1 -> onRefreshStremioAddons()
                    else -> onLoadDirectory(true)
                }
            },
            iconStyle = state.settings.reloadIconStyle,
            topOffset = 10.dp,
            modifier = Modifier.weight(1f)
        ) {
        when (selectedTab) {
            0 -> InstalledAndAvailableTab(
                state = state,
                filter = filterText,
                selectedCategory = selectedExtCategory,
                onSelectCategory = { selectedExtCategory = it },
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
                onBrowseAllRepos = { selectedTab = 2 }
            )
            1 -> StremioAddonsTab(
                state = state,
                filter = filterText,
                onOpenInstallDialog = { showAddStremioDialog = true },
                onAddAddon = onAddStremioAddon,
                onToggleAddon = onToggleStremioAddon,
                onRemoveAddon = onRemoveStremioAddon,
                onRefreshAddons = onRefreshStremioAddons
            )
            else -> AllReposDirectoryTab(
                state = state,
                filter = filterText,
                selectedCategory = selectedDirCategory,
                onSelectCategory = { selectedDirCategory = it },
                onAddRepo = onAddRepo,
                onAddAllVerified = onAddAllVerified,
                onRetry = { onLoadDirectory(true) }
            )
        }
        }
    }
}

@Composable
private fun HeaderStatBadge(text: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = text,
            fontSize = 11.sp,
            color = ScoldColors.TextSecondary,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun matchesPluginCategory(
    name: String,
    description: String,
    repoName: String,
    language: String?,
    tvTypes: List<String>,
    category: String
): Boolean {
    if (category == "All") return true
    val typesLower = tvTypes.map { it.lowercase() }
    val blob = "$name $description $repoName ${language.orEmpty()} ${typesLower.joinToString(" ")}".lowercase()
    return when (category) {
        "Movies" -> typesLower.any { "movie" in it || "film" in it } || "movie" in blob || "cinema" in blob || "hdhub" in blob
        "Series" -> typesLower.any { "tvseries" in it || "series" in it || "show" in it } || "series" in blob || "webshow" in blob
        "Anime" -> typesLower.any { "anime" in it || "ova" in it } || "anime" in blob || "donghua" in blob || "manga" in blob
        "Asian" -> typesLower.any { "asian" in it || "drama" in it } || listOf("korean", "kdrama", "cdrama", "asian", "jdrama", "dramacool", "kissasian", "myasiantv", "ko", "zh", "ja").any { it in blob }
        "Indian" -> listOf("hi", "hindi", "ta", "tamil", "te", "telugu", "ml", "malayalam", "bollywood", "desi", "south", "indian", "jio", "mx", "hotstar", "vega", "hdhub", "moviesmod", "filmy", "cinevez").any { it in blob }
        "Live TV" -> typesLower.any { "live" in it || "iptv" in it } || listOf("live", "iptv", "sport", "tv", "channel", "news", "stream").any { it in blob }
        "4K / Multi" -> listOf("4k", "uhd", "2160", "multi", "hdr", "remux", "strem", "torrent").any { it in blob } || tvTypes.size >= 3
        "Docs" -> typesLower.any { "doc" in it } || "documentary" in blob
        "Cartoon" -> typesLower.any { "cartoon" in it } || listOf("cartoon", "kids", "nick", "toon", "animation").any { it in blob }
        else -> true
    }
}

private fun matchesDirCategory(repo: DirectoryRepo, category: String): Boolean {
    if (category == "All") return true
    val blob = "${repo.name} ${repo.description} ${repo.url}".lowercase()
    return when (category) {
        "Verified" -> repo.isVerified
        "Added" -> repo.isAdded
        "Movies" -> listOf("movie", "film", "cine", "stream", "hd", "mega", "phisher", "csx", "cnc").any { it in blob }
        "Anime" -> listOf("anime", "ani", "otaku", "hentai", "donghua", "manga", "koto").any { it in blob }
        "Asian" -> listOf("asian", "drama", "korea", "china", "japan", "thai", "viet", "indo").any { it in blob }
        "Regional" -> listOf("indian", "hindi", "desi", "tamil", "french", "german", "italian", "spanish", "arabic", "turk", "russian", "polish", "uk", "brasil", "latino", "persian", "ind").any { it in blob }
        "Multi" -> listOf("multi", "official", "all", "mega", "phisher", "ext").any { it in blob }
        else -> true
    }
}

@Composable
private fun CategoryChipRow(
    categories: List<String>,
    selected: String,
    counts: Map<String, Int>,
    onSelect: (String) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories, key = { it }, contentType = { "repo_cat_chip" }) { cat ->
            val isSelected = cat == selected
            val count = counts[cat]
            Surface(
                shape = CircleShape,
                color = if (isSelected) ScoldColors.TextPrimary else ScoldColors.SurfaceElevated,
                border = BorderStroke(
                    0.8.dp,
                    if (isSelected) ScoldColors.TextPrimary else ScoldColors.GlassBorder
                ),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onSelect(cat) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = cat,
                        fontSize = 11.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) ScoldColors.Background else ScoldColors.TextSecondary,
                        maxLines = 1
                    )
                    if (count != null && count > 0 && cat != "All") {
                        Text(
                            text = count.toString(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) ScoldColors.Background.copy(alpha = 0.72f) else ScoldColors.TextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InstalledAndAvailableTab(
    state: ScoldUiState,
    filter: String,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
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
    val installedIds = remember(state.installedPlugins) {
        state.installedPlugins.map { it.uniqueId }.toSet()
    }
    val updatesCount = remember(state.installedPlugins, remoteById) {
        state.installedPlugins.count { inst ->
            val remote = remoteById[inst.uniqueId]
            remote != null && remote.version > inst.version
        }
    }
    val categoryCounts = remember(state.installedPlugins, state.remotePlugins, updatesCount) {
        buildMap {
            put("Installed", state.installedPlugins.size)
            put("Updates", updatesCount)
            ExtensionCategories.forEach { cat ->
                if (cat != "All" && cat != "Installed" && cat != "Updates") {
                    val count = state.installedPlugins.count {
                        matchesPluginCategory(it.name, it.description, it.repoName, it.language, it.tvTypes, cat)
                    } + state.remotePlugins.count {
                        it.uniqueId !in installedIds &&
                            matchesPluginCategory(it.name, it.description, it.repoName, it.language, it.tvTypes, cat)
                    }
                    put(cat, count)
                }
            }
        }
    }

    val filteredInstalled = remember(state.installedPlugins, remoteById, selectedRepoUrl, selectedCategory, q) {
        state.installedPlugins.filter { plugin ->
            val repoOk = selectedRepoUrl == null || plugin.repoUrl == selectedRepoUrl
            val catOk = when (selectedCategory) {
                "All", "Installed" -> true
                "Updates" -> {
                    val r = remoteById[plugin.uniqueId]
                    r != null && r.version > plugin.version
                }
                else -> matchesPluginCategory(
                    plugin.name, plugin.description, plugin.repoName, plugin.language, plugin.tvTypes, selectedCategory
                )
            }
            val queryOk = q.isEmpty() ||
                plugin.name.lowercase().contains(q) ||
                plugin.repoName.lowercase().contains(q) ||
                plugin.language?.lowercase()?.contains(q) == true ||
                plugin.tvTypes.any { it.lowercase().contains(q) }
            repoOk && catOk && queryOk
        }
    }

    val filteredAvailable = remember(state.remotePlugins, installedIds, selectedRepoUrl, selectedCategory, q) {
        if (selectedCategory == "Installed" || selectedCategory == "Updates") {
            emptyList()
        } else {
            state.remotePlugins.filter { plugin ->
                plugin.uniqueId !in installedIds &&
                    (selectedRepoUrl == null || plugin.repoUrl == selectedRepoUrl) &&
                    matchesPluginCategory(
                        plugin.name, plugin.description, plugin.repoName, plugin.language, plugin.tvTypes, selectedCategory
                    ) &&
                    (q.isEmpty() ||
                        plugin.name.lowercase().contains(q) ||
                        plugin.repoName.lowercase().contains(q) ||
                        plugin.description.lowercase().contains(q) ||
                        plugin.language?.lowercase()?.contains(q) == true ||
                        plugin.tvTypes.any { t -> t.lowercase().contains(q) })
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 122.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Category filter chips
        item(key = "ext_categories", contentType = "cat_row") {
            CategoryChipRow(
                categories = ExtensionCategories,
                selected = selectedCategory,
                counts = categoryCounts,
                onSelect = onSelectCategory
            )
        }

        if (state.isRefreshingRepos) {
            item(key = "sync_banner", contentType = "sync") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        color = ScoldColors.Crimson,
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Syncing repositories…", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        if (state.repos.isEmpty() && state.installedPlugins.isEmpty()) {
            item(key = "empty_repos", contentType = "empty") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = ScoldColors.Surface,
                    border = BorderStroke(0.8.dp, ScoldColors.GlassBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(ScoldColors.CrimsonSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Extension,
                                contentDescription = null,
                                tint = ScoldColors.CrimsonBright,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Text("No repositories added yet", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Browse the Discover tab or paste any repo.json URL / shortcode (phisher, csx, cnc, official, mega).",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onBrowseAllRepos,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ScoldColors.TextPrimary,
                                contentColor = ScoldColors.Background
                            ),
                            shape = CircleShape,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Discover Repositories", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Sleek Horizontal Added Repositories Carousel (compact & filterable!)
        if (state.repos.isNotEmpty()) {
            item(key = "added_repos_section", contentType = "repos_carousel") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Added Repositories",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                            color = ScoldColors.TextSecondary
                        )
                        if (selectedRepoUrl != null) {
                            Text(
                                text = "Clear filter",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = ScoldColors.CrimsonBright,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onSelectRepoFilter(selectedRepoUrl) }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.repos, key = { it.url }, contentType = { "added_repo" }) { repo ->
                            val color = RepoBadgeColors[kotlin.math.abs(repo.name.hashCode()) % RepoBadgeColors.size]
                            AddedRepoGlassCard(
                                repo = repo,
                                accentColor = color,
                                selected = repo.url == selectedRepoUrl,
                                onClick = { onSelectRepoFilter(repo.url) },
                                onRemove = { onRemoveRepo(repo) }
                            )
                        }
                    }
                }
            }
        }

        if (filteredInstalled.isNotEmpty()) {
            item(key = "installed_header", contentType = "section_header") {
                SectionLabelRow(
                    title = "Installed",
                    count = filteredInstalled.size,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                )
            }
            items(
                items = filteredInstalled.distinctBy { it.uniqueId },
                key = { "inst_${it.uniqueId}" },
                contentType = { "installed_card" }
            ) { plugin ->
                val remoteMatch = remoteById[plugin.uniqueId]
                val hasUpdate = remoteMatch != null && remoteMatch.version > plugin.version
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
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
        }

        if (filteredAvailable.isNotEmpty()) {
            item(key = "available_header", contentType = "section_header") {
                SectionLabelRow(
                    title = if (selectedCategory == "All") "Available Extensions" else "$selectedCategory Extensions",
                    count = filteredAvailable.size,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp)
                )
            }
            items(
                items = filteredAvailable.distinctBy { it.uniqueId }.take(250),
                key = { "rem_${it.uniqueId}" },
                contentType = { "remote_card" }
            ) { plugin ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    RemotePluginCard(
                        plugin = plugin,
                        isBusy = plugin.uniqueId in state.busyPluginIds,
                        onInstall = { onInstallPlugin(plugin) }
                    )
                }
            }
        }

        if (state.repos.isNotEmpty() && filteredInstalled.isEmpty() && filteredAvailable.isEmpty()) {
            item(key = "no_matches", contentType = "empty") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 42.dp, horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("No extensions match this filter", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Try another category or clear your search query.",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun AllReposDirectoryTab(
    state: ScoldUiState,
    filter: String,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    onAddRepo: (String, Boolean) -> Unit,
    onAddAllVerified: () -> Unit,
    onRetry: () -> Unit
) {
    val q = filter.trim().lowercase()
    val counts = remember(state.directoryRepos) {
        buildMap {
            RepoDirectoryCategories.forEach { cat ->
                if (cat != "All") {
                    put(cat, state.directoryRepos.count { matchesDirCategory(it, cat) })
                }
            }
        }
    }
    val filtered = remember(state.directoryRepos, selectedCategory, q) {
        state.directoryRepos.filter { repo ->
            matchesDirCategory(repo, selectedCategory) &&
                (q.isEmpty() ||
                    repo.name.lowercase().contains(q) ||
                    repo.description.lowercase().contains(q) ||
                    repo.url.lowercase().contains(q))
        }
    }
    val stillLoadingCount = remember(state.directoryRepos) {
        state.directoryRepos.count { !it.isLoaded }
    }
    val unaddedVerifiedCount = remember(filtered) {
        filtered.count { it.isVerified && !it.isAdded }
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 122.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (state.directoryRepos.isNotEmpty()) {
            item(key = "dir_categories", contentType = "cat_row") {
                CategoryChipRow(
                    categories = RepoDirectoryCategories,
                    selected = selectedCategory,
                    counts = counts,
                    onSelect = onSelectCategory
                )
            }
        }

        if (state.isLoadingDirectory && state.directoryRepos.isEmpty()) {
            item(key = "dir_loading", contentType = "loading") {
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
                        CircularProgressIndicator(color = ScoldColors.Crimson, strokeWidth = 2.5.dp)
                        Text("Fetching CloudStream repository index…", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else if (state.directoryError != null && state.directoryRepos.isEmpty()) {
            item(key = "dir_error", contentType = "error") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ScoldColors.Surface,
                    border = BorderStroke(0.8.dp, ScoldColors.Danger.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Could not load repository directory", style = MaterialTheme.typography.titleMedium)
                        Text(state.directoryError, style = MaterialTheme.typography.bodySmall)
                        Text(
                            "Tip: Toggle DNS-over-HTTPS in Settings → Streaming & Network if GitHub raw links are blocked.",
                            fontSize = 11.sp,
                            color = ScoldColors.TextSecondary
                        )
                        Button(
                            onClick = onRetry,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ScoldColors.TextPrimary,
                                contentColor = ScoldColors.Background
                            )
                        ) { Text("Retry", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        } else {
            if (stillLoadingCount > 0) {
                item(key = "dir_enriching", contentType = "status") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                    ) {
                        CircularProgressIndicator(
                            color = ScoldColors.Crimson,
                            modifier = Modifier.size(13.dp),
                            strokeWidth = 2.dp
                        )
                        Text(
                            "Loading repo details ($stillLoadingCount left)…",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            if (unaddedVerifiedCount > 0) {
                item(key = "add_all_verified", contentType = "banner") {
                    OutlinedButton(
                        onClick = onAddAllVerified,
                        shape = CircleShape,
                        border = BorderStroke(0.9.dp, ScoldColors.Verified.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = ScoldColors.Verified.copy(alpha = 0.08f),
                            contentColor = ScoldColors.Verified
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Icon(Icons.Rounded.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("Add All Verified ($unaddedVerifiedCount)", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                }
            }
            items(
                items = filtered,
                key = { it.url },
                contentType = { "dir_repo_card" }
            ) { dir ->
                val accent = RepoBadgeColors[kotlin.math.abs(dir.name.hashCode()) % RepoBadgeColors.size]
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    DirectoryRepoCard(
                        repo = dir,
                        accentColor = accent,
                        onAdd = { onAddRepo(dir.url, dir.isVerified) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionLabelRow(title: String, count: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(14.dp)
                .clip(CircleShape)
                .background(ScoldColors.AccentBrush)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
        )
        Surface(
            shape = CircleShape,
            color = ScoldColors.SurfaceElevated,
            border = BorderStroke(0.6.dp, ScoldColors.GlassBorder)
        ) {
            Text(
                text = count.toString(),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = ScoldColors.TextSecondary,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun AddedRepoGlassCard(
    repo: RepoEntry,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected) accentColor.copy(alpha = 0.16f) else ScoldColors.Surface,
        border = BorderStroke(
            if (selected) 1.2.dp else 0.75.dp,
            when {
                selected -> accentColor.copy(alpha = 0.85f)
                repo.lastError != null -> ScoldColors.Warning.copy(alpha = 0.55f)
                else -> ScoldColors.GlassBorder
            }
        ),
        modifier = Modifier
            .width(214.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(accentColor.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = repo.name.take(2).uppercase(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = repo.name,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = ScoldColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (repo.isVerified) {
                        Icon(
                            Icons.Rounded.Verified,
                            contentDescription = "Verified",
                            tint = ScoldColors.Verified,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
                Text(
                    text = if (repo.lastError != null) "⚠ Sync issue" else "${repo.pluginCount} extensions",
                    fontSize = 10.5.sp,
                    color = if (repo.lastError != null) ScoldColors.Warning else ScoldColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(26.dp)
            ) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = "Remove Repo",
                    tint = ScoldColors.TextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun ExtensionIconBox(
    iconUrl: String?,
    name: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = Color(0xFF261E19),
        border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.1f)),
        modifier = modifier.size(44.dp)
    ) {
        if (iconUrl.isNullOrBlank()) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = name.take(2).uppercase(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ScoldColors.CrimsonBright
                )
            }
        } else {
            ScoldImage(
                url = iconUrl,
                contentDescription = name,
                contentScale = ContentScale.Fit,
                sizePx = 132,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
                    .clip(RoundedCornerShape(9.dp))
            )
        }
    }
}

@Composable
private fun SmallMetaChip(text: String, tint: Color = ScoldColors.TextSecondary) {
    Surface(
        shape = CircleShape,
        color = tint.copy(alpha = 0.12f)
    ) {
        Text(
            text = text,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = tint,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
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
        shape = RoundedCornerShape(18.dp),
        color = ScoldColors.SurfaceElevated,
        border = BorderStroke(
            0.75.dp,
            when {
                plugin.lastError != null -> ScoldColors.Warning.copy(alpha = 0.55f)
                plugin.enabled -> ScoldColors.GlassBorderStrong.copy(alpha = 0.45f)
                else -> ScoldColors.GlassBorder
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ExtensionIconBox(iconUrl = plugin.iconUrl, name = plugin.name)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = plugin.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = ScoldColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    SmallMetaChip(text = "v${plugin.version}")
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (plugin.lastError != null) {
                        Text(
                            text = "⚠ ${plugin.lastError}",
                            fontSize = 10.5.sp,
                            color = ScoldColors.Warning,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else if (plugin.registeredProviders.isNotEmpty() && plugin.enabled) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(ScoldColors.Success)
                        )
                        Text(
                            text = plugin.registeredProviders.joinToString(", "),
                            fontSize = 10.5.sp,
                            color = ScoldColors.Success,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Text(
                            text = "${plugin.repoName}${if (!plugin.language.isNullOrBlank()) " • ${plugin.language}" else ""}",
                            fontSize = 10.5.sp,
                            color = ScoldColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (hasUpdate) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = ScoldColors.Verified)
                } else {
                    IconButton(
                        onClick = onUpdate,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(ScoldColors.Verified.copy(alpha = 0.16f))
                    ) {
                        Icon(
                            Icons.Rounded.Update,
                            contentDescription = "Update",
                            tint = ScoldColors.Verified,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            IconButton(
                onClick = onUninstall,
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.05f))
            ) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = "Remove",
                    tint = ScoldColors.TextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }

            Switch(
                checked = plugin.enabled,
                onCheckedChange = { onToggle() },
                modifier = Modifier.scale(0.82f),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = ScoldColors.Background,
                    checkedTrackColor = ScoldColors.TextPrimary,
                    uncheckedThumbColor = ScoldColors.TextSecondary,
                    uncheckedTrackColor = ScoldColors.Surface
                )
            )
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
        shape = RoundedCornerShape(17.dp),
        color = ScoldColors.Surface,
        border = BorderStroke(0.65.dp, ScoldColors.GlassBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            ExtensionIconBox(iconUrl = plugin.iconUrl, name = plugin.name)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        plugin.name,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ScoldColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    StatusDot(plugin.status)
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SmallMetaChip(text = "v${plugin.version}")
                    if (!plugin.language.isNullOrBlank()) {
                        SmallMetaChip(text = plugin.language.uppercase(), tint = ScoldColors.Verified)
                    }
                    plugin.tvTypes.take(2).forEach { type ->
                        SmallMetaChip(text = type.replace("TvSeries", "Series"), tint = ScoldColors.TextSecondary)
                    }
                }
                if (plugin.description.isNotBlank()) {
                    Text(
                        plugin.description,
                        fontSize = 10.5.sp,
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
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(ScoldColors.CrimsonSoft)
                ) {
                    Icon(
                        Icons.Rounded.Download,
                        contentDescription = "Install",
                        tint = ScoldColors.CrimsonBright,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DirectoryRepoCard(
    repo: DirectoryRepo,
    accentColor: Color,
    onAdd: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ScoldColors.Surface,
        border = BorderStroke(
            0.75.dp,
            if (repo.isVerified) ScoldColors.Verified.copy(alpha = 0.35f) else ScoldColors.GlassBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = repo.name.take(2).uppercase(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        repo.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = ScoldColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (repo.isVerified) {
                        Icon(
                            Icons.Rounded.Verified,
                            contentDescription = "Verified",
                            tint = ScoldColors.Verified,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                if (repo.description.isNotBlank()) {
                    Text(
                        repo.description,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    repo.url.substringAfter("://"),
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
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ScoldColors.TextPrimary,
                        contentColor = ScoldColors.Background
                    ),
                    modifier = Modifier.height(34.dp)
                ) {
                    Text("Add", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun StremioAddonsTab(
    state: ScoldUiState,
    filter: String,
    onOpenInstallDialog: () -> Unit,
    onAddAddon: (String) -> Unit,
    onToggleAddon: (StremioAddon) -> Unit,
    onRemoveAddon: (StremioAddon) -> Unit,
    onRefreshAddons: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val q = filter.trim().lowercase()
    val filteredAddons = remember(state.stremioAddons, q) {
        if (q.isEmpty()) state.stremioAddons
        else state.stremioAddons.filter { addon ->
            addon.name.lowercase().contains(q) ||
                addon.description.lowercase().contains(q) ||
                addon.id.lowercase().contains(q) ||
                addon.resources.any { it.lowercase().contains(q) } ||
                addon.types.any { it.lowercase().contains(q) }
        }
    }
    val installedUrls = remember(state.stremioAddons) {
        state.stremioAddons.map { it.manifestUrl.lowercase() }.toSet()
    }
    var inlineUrl by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Direct Install by URL Card
        item(key = "stremio_install_card") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ScoldColors.SurfaceElevated,
                border = BorderStroke(0.85.dp, ScoldColors.GlassBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(Color(0xFF7B5BF5).copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Extension,
                                contentDescription = null,
                                tint = Color(0xFFA78BFA),
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Install Stremio Add-on",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = ScoldColors.TextPrimary
                            )
                            Text(
                                "Paste manifest.json or stremio:// install URL",
                                fontSize = 11.sp,
                                color = ScoldColors.TextSecondary
                            )
                        }
                        if (state.isInstallingStremioAddon) {
                            CircularProgressIndicator(
                                color = Color(0xFFA78BFA),
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = inlineUrl,
                            onValueChange = { inlineUrl = it },
                            placeholder = {
                                Text(
                                    "https://.../manifest.json or stremio://...",
                                    fontSize = 12.sp,
                                    color = ScoldColors.TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFA78BFA),
                                unfocusedBorderColor = ScoldColors.GlassBorder,
                                focusedContainerColor = ScoldColors.Surface,
                                unfocusedContainerColor = ScoldColors.Surface,
                                focusedTextColor = ScoldColors.TextPrimary,
                                unfocusedTextColor = ScoldColors.TextPrimary,
                                cursorColor = Color(0xFFA78BFA)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                val u = inlineUrl.trim()
                                if (u.isNotEmpty()) {
                                    onAddAddon(u)
                                    inlineUrl = ""
                                } else {
                                    onOpenInstallDialog()
                                }
                            },
                            enabled = !state.isInstallingStremioAddon,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF7B5BF5),
                                contentColor = Color.White
                            ),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Text("Install", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Quick-Add Official Stremio Add-ons
        val missingPresets = StremioAddonClient.PRESET_ADDONS.filter {
            it.manifestUrl.lowercase() !in installedUrls
        }
        if (missingPresets.isNotEmpty() && q.isEmpty()) {
            item(key = "stremio_presets_header") {
                Text(
                    "OFFICIAL QUICK INSTALL",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                    color = ScoldColors.TextMuted,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            items(missingPresets, key = { "preset_${it.manifestUrl}" }) { preset ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ScoldColors.Surface,
                    border = BorderStroke(0.75.dp, ScoldColors.GlassBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF7B5BF5).copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = Color(0xFFA78BFA),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    preset.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = ScoldColors.TextPrimary
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFF7B5BF5).copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        preset.badge,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFC4B5FD),
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                preset.description,
                                fontSize = 11.5.sp,
                                color = ScoldColors.TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = { onAddAddon(preset.manifestUrl) },
                            enabled = !state.isInstallingStremioAddon,
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 13.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ScoldColors.TextPrimary,
                                contentColor = ScoldColors.Background
                            ),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text("Add", fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                        }
                    }
                }
            }
        }

        // Installed Add-ons Header
        item(key = "stremio_installed_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "INSTALLED ADD-ONS (${filteredAddons.size})",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                    color = ScoldColors.TextMuted
                )
                if (state.stremioAddons.isNotEmpty()) {
                    Text(
                        "Sync All",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFA78BFA),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onRefreshAddons() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        if (filteredAddons.isEmpty()) {
            item(key = "stremio_empty") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ScoldColors.Surface,
                    border = BorderStroke(0.75.dp, ScoldColors.GlassBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Extension,
                            contentDescription = null,
                            tint = ScoldColors.TextMuted,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            if (q.isEmpty()) "No Stremio add-ons installed yet" else "No matching add-ons",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = ScoldColors.TextPrimary
                        )
                        Text(
                            "Add any Stremio manifest URL above or quick-install Cinemeta & OpenSubtitles v3 to browse alongside your CloudStream plugins.",
                            fontSize = 12.sp,
                            color = ScoldColors.TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(filteredAddons, key = { "stremio_${it.manifestUrl}" }) { addon ->
                StremioAddonCard(
                    addon = addon,
                    onToggle = { onToggleAddon(addon) },
                    onRefresh = { onAddAddon(addon.manifestUrl) },
                    onConfigure = addon.configureUrl?.let { cfgUrl ->
                        {
                            runCatching {
                                val intent = android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    android.net.Uri.parse(cfgUrl)
                                )
                                context.startActivity(intent)
                            }
                        }
                    },
                    onRemove = { onRemoveAddon(addon) }
                )
            }
        }
    }
}

@Composable
private fun StremioAddonCard(
    addon: StremioAddon,
    onToggle: () -> Unit,
    onRefresh: () -> Unit,
    onConfigure: (() -> Unit)?,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ScoldColors.Surface,
        border = BorderStroke(
            0.8.dp,
            if (addon.lastError != null) ScoldColors.Crimson.copy(alpha = 0.55f)
            else if (addon.enabled) Color(0xFF7B5BF5).copy(alpha = 0.35f)
            else ScoldColors.GlassBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(Color(0xFF7B5BF5).copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (!addon.logoUrl.isNullOrBlank()) {
                        ScoldImage(
                            url = addon.logoUrl,
                            contentDescription = addon.name,
                            contentScale = ContentScale.Fit,
                            sizePx = 128,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(5.dp)
                        )
                    } else {
                        Text(
                            addon.name.take(2).uppercase(),
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = Color(0xFFC4B5FD)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            addon.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = ScoldColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            shape = CircleShape,
                            color = ScoldColors.SurfaceElevated
                        ) {
                            Text(
                                "v${addon.version}",
                                fontSize = 10.sp,
                                color = ScoldColors.TextSecondary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (addon.description.isNotBlank()) {
                        Text(
                            addon.description,
                            fontSize = 11.5.sp,
                            color = ScoldColors.TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        addon.manifestUrl,
                        fontSize = 10.sp,
                        color = ScoldColors.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Switch(
                    checked = addon.enabled,
                    onCheckedChange = { onToggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color(0xFF7B5BF5),
                        uncheckedThumbColor = ScoldColors.TextMuted,
                        uncheckedTrackColor = ScoldColors.SurfaceElevated
                    ),
                    modifier = Modifier.scale(0.84f)
                )
            }

            // Resource & type chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(addon.resources) { res ->
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF7B5BF5).copy(alpha = 0.18f),
                        border = BorderStroke(0.6.dp, Color(0xFFA78BFA).copy(alpha = 0.35f))
                    ) {
                        Text(
                            res.replace('_', ' ').replaceFirstChar { it.uppercase() },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFC4B5FD),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                if (addon.catalogs.isNotEmpty()) {
                    item {
                        Surface(
                            shape = CircleShape,
                            color = ScoldColors.SurfaceElevated
                        ) {
                            Text(
                                "${addon.catalogs.size} catalog${if (addon.catalogs.size == 1) "" else "s"}",
                                fontSize = 10.sp,
                                color = ScoldColors.TextSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                items(addon.types.take(4)) { type ->
                    Surface(
                        shape = CircleShape,
                        color = ScoldColors.SurfaceElevated
                    ) {
                        Text(
                            type.replaceFirstChar { it.uppercase() },
                            fontSize = 10.sp,
                            color = ScoldColors.TextMuted,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            addon.lastError?.let { err ->
                Text(
                    "Sync error: $err",
                    fontSize = 11.sp,
                    color = ScoldColors.CrimsonBright,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onConfigure != null) {
                    OutlinedButton(
                        onClick = onConfigure,
                        shape = CircleShape,
                        border = BorderStroke(0.8.dp, ScoldColors.GlassBorder),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text("Configure", fontSize = 11.sp, color = ScoldColors.TextPrimary)
                    }
                    Spacer(Modifier.width(8.dp))
                }
                IconButton(onClick = onRefresh, modifier = Modifier.size(34.dp)) {
                    Icon(
                        Icons.Rounded.Update,
                        contentDescription = "Update Add-on",
                        tint = ScoldColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onRemove, modifier = Modifier.size(34.dp)) {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = "Remove Add-on",
                        tint = ScoldColors.CrimsonBright,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

