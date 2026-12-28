package com.scold.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.InstalledPlugin
import com.scold.app.ui.components.GlassCircleButton
import com.scold.app.ui.components.LiquidGlassPanel
import com.scold.app.ui.components.liquidClickable
import com.scold.app.ui.state.ScoldUiState
import com.scold.app.ui.theme.ScoldColors

private val SourceChipColors = listOf(
    Color(0xFF4DA3FF),
    Color(0xFF8B6CFF),
    Color(0xFF2DD4BF),
    Color(0xFFFBBF24),
    Color(0xFFFF6B81),
    Color(0xFF38BDF8),
    Color(0xFFF472B6)
)

/**
 * Dedicated Source Selection section reachable from the bordered Source icon
 * right next to Home in the bottom navigation dock.
 * Lets users switch active Home sources instantly, toggle/manage installed extensions,
 * and open Repositories or Profile & Sync.
 */
@Composable
fun SourcesHubScreen(
    state: ScoldUiState,
    onSelectHomeProvider: (String) -> Unit,
    onTogglePlugin: (InstalledPlugin) -> Unit,
    onUninstallPlugin: (InstalledPlugin) -> Unit,
    onOpenRepos: () -> Unit,
    onOpenProfile: () -> Unit,
    onRefreshAll: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header
        item(key = "sources_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Sources",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.6).sp
                        ),
                        color = ScoldColors.TextPrimary
                    )
                    if (state.activeProviders.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(ScoldColors.CrimsonSoft)
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "${state.activeProviders.size} active",
                                color = ScoldColors.CrimsonBright,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                GlassCircleButton(
                    icon = Icons.Rounded.Refresh,
                    contentDescription = "Refresh sources",
                    onClick = onRefreshAll,
                    size = 38.dp,
                    iconSize = 18.dp,
                    tint = ScoldColors.TextPrimary,
                    containerColor = ScoldColors.GlassFillElevated
                )
            }
        }

        // Quick Actions: Repositories & Profile Hub
        item(key = "sources_quick_actions") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiquidGlassPanel(
                    shape = RoundedCornerShape(20.dp),
                    cornerRadiusForSheen = 20.dp,
                    modifier = Modifier
                        .weight(1f)
                        .liquidClickable(pressedScale = 0.96f, haptic = true, onClick = onOpenRepos)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(ScoldColors.CrimsonSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Extension,
                                contentDescription = null,
                                tint = ScoldColors.CrimsonBright,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Repositories", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ScoldColors.TextPrimary)
                            Text("${state.repos.size} added", fontSize = 11.sp, color = ScoldColors.TextSecondary, maxLines = 1)
                        }
                    }
                }

                LiquidGlassPanel(
                    shape = RoundedCornerShape(20.dp),
                    cornerRadiusForSheen = 20.dp,
                    modifier = Modifier
                        .weight(1f)
                        .liquidClickable(pressedScale = 0.96f, haptic = true, onClick = onOpenProfile)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(ScoldColors.CrimsonSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.PersonOutline,
                                contentDescription = null,
                                tint = ScoldColors.CrimsonBright,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Profile", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ScoldColors.TextPrimary)
                            Text(
                                state.activeAccount?.displayName?.ifBlank { "Signed in" } ?: "Sync & list",
                                fontSize = 11.sp,
                                color = ScoldColors.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Home Source Switcher
        item(key = "sources_switcher_title") {
            Text(
                text = "HOME SOURCE SELECTION",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.9.sp,
                color = ScoldColors.TextMuted
            )
        }

        if (state.activeProviders.isEmpty()) {
            item(key = "sources_empty") {
                LiquidGlassPanel(
                    shape = RoundedCornerShape(24.dp),
                    cornerRadiusForSheen = 24.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(ScoldColors.CrimsonSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Extension,
                                contentDescription = null,
                                tint = ScoldColors.CrimsonBright,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Text(
                            "No sources installed yet",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = ScoldColors.TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            "Add a CloudStream repository and install extensions to select your sources here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ScoldColors.TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = onOpenRepos,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ScoldColors.Crimson,
                                contentColor = Color.White
                            ),
                            border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.2f))
                        ) {
                            Text("Add Repository", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            item(key = "sources_switcher_card") {
                val options = listOf("All") + state.activeProviders
                LiquidGlassPanel(
                    shape = RoundedCornerShape(24.dp),
                    cornerRadiusForSheen = 24.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        options.forEachIndexed { idx, provider ->
                            val isSelected = state.selectedHomeProvider == provider
                            val isAll = provider == "All"
                            val chipColor = if (isAll) ScoldColors.Crimson
                            else SourceChipColors[idx % SourceChipColors.size]
                            val initials = if (isAll) "ALL"
                            else provider.replace(Regex("[^A-Za-z0-9]"), "").take(2).uppercase().ifBlank { "S" }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (isSelected) ScoldColors.CrimsonSoft.copy(alpha = 0.55f) else Color.Transparent)
                                    .liquidClickable(pressedScale = 0.985f, haptic = true) {
                                        onSelectHomeProvider(provider)
                                    }
                                    .padding(horizontal = 15.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(chipColor.copy(alpha = 0.20f))
                                        .border(0.8.dp, chipColor.copy(alpha = 0.50f), RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isAll) {
                                        Icon(
                                            Icons.Rounded.GridView,
                                            contentDescription = null,
                                            tint = chipColor,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    } else {
                                        Text(
                                            initials,
                                            color = chipColor,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isAll) "All Sources" else provider,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ScoldColors.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isAll) "Combine all ${state.activeProviders.size} active extensions on Home"
                                        else "Show only $provider catalogs on Home",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ScoldColors.TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(ScoldColors.Crimson),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = "Active",
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                } else {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = ScoldColors.TextMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            if (idx < options.lastIndex) {
                                HorizontalDivider(
                                    color = ScoldColors.Border.copy(alpha = 0.55f),
                                    modifier = Modifier.padding(start = 67.dp, end = 15.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Installed Extensions Section
        if (state.installedPlugins.isNotEmpty()) {
            item(key = "installed_ext_title") {
                Text(
                    text = "INSTALLED EXTENSIONS (${state.installedPlugins.size})",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.9.sp,
                    color = ScoldColors.TextMuted
                )
            }
            item(key = "installed_ext_card") {
                LiquidGlassPanel(
                    shape = RoundedCornerShape(24.dp),
                    cornerRadiusForSheen = 24.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        state.installedPlugins.forEachIndexed { idx, plugin ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 15.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(11.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        plugin.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ScoldColors.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val meta = buildString {
                                        append("v${plugin.version}")
                                        if (plugin.repoName.isNotBlank()) append(" • ${plugin.repoName}")
                                        if (plugin.lastError != null) append(" • Error")
                                    }
                                    Text(
                                        meta,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (plugin.lastError != null) ScoldColors.Warning else ScoldColors.TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Switch(
                                    checked = plugin.enabled,
                                    onCheckedChange = { onTogglePlugin(plugin) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = ScoldColors.Crimson
                                    )
                                )
                                IconButton(
                                    onClick = { onUninstallPlugin(plugin) },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = "Uninstall ${plugin.name}",
                                        tint = ScoldColors.Danger,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                            if (idx < state.installedPlugins.lastIndex) {
                                HorizontalDivider(
                                    color = ScoldColors.Border.copy(alpha = 0.55f),
                                    modifier = Modifier.padding(horizontal = 15.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
