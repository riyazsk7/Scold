package com.scold.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.ScoldSettings
import com.scold.app.ui.components.ScoldBrandMark
import com.scold.app.ui.state.ScoldUiState
import com.scold.app.ui.theme.ScoldColors

@Composable
fun SettingsScreen(
    state: ScoldUiState,
    onUpdateSettings: ((ScoldSettings) -> ScoldSettings) -> Unit,
    onClearCache: () -> Unit
) {
    var dirUrl by remember(state.settings.repoDirectoryUrl) {
        mutableStateOf(state.settings.repoDirectoryUrl)
    }
    val qualities = listOf("Auto", "4K", "1080p", "720p", "480p")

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

        item {
            SettingsCard(title = "Playback") {
                Text("Preferred Quality", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    qualities.forEach { q ->
                        val selected = state.settings.preferredQuality == q
                        FilterChip(
                            selected = selected,
                            onClick = { onUpdateSettings { it.copy(preferredQuality = q) } },
                            label = { Text(q, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ScoldColors.Crimson,
                                selectedLabelColor = Color.White,
                                containerColor = ScoldColors.SurfaceElevated,
                                labelColor = ScoldColors.TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = ScoldColors.Border,
                                selectedBorderColor = ScoldColors.Crimson
                            )
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                ToggleRow(
                    title = "Auto-play next episode",
                    subtitle = "Automatically queue the next episode when playback ends",
                    checked = state.settings.autoPlayNext,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(autoPlayNext = v) } }
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Subtitle Size: ${state.settings.subtitleSizeSp.toInt()}sp",
                    style = MaterialTheme.typography.titleMedium
                )
                Slider(
                    value = state.settings.subtitleSizeSp,
                    onValueChange = { v -> onUpdateSettings { it.copy(subtitleSizeSp = v) } },
                    valueRange = 13f..28f,
                    colors = SliderDefaults.colors(
                        thumbColor = ScoldColors.Crimson,
                        activeTrackColor = ScoldColors.Crimson,
                        inactiveTrackColor = ScoldColors.SurfaceBright
                    )
                )
            }
        }

        item {
            SettingsCard(title = "CloudStream Extensions") {
                ToggleRow(
                    title = "Auto-load extensions on launch",
                    subtitle = "Load enabled .cs3 plugins automatically when Scold starts",
                    checked = state.settings.autoLoadPluginsOnStart,
                    onCheckedChange = { v -> onUpdateSettings { it.copy(autoLoadPluginsOnStart = v) } }
                )
                Spacer(Modifier.height(10.dp))
                Text("Repository Directory URL", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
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
                }
            }
        }

        item {
            SettingsCard(title = "Diagnostics & Storage") {
                Text(
                    "Loaded providers: ${state.activeProviders.size}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
                if (state.activeProviders.isNotEmpty()) {
                    Text(
                        state.activeProviders.joinToString(", "),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(Modifier.height(10.dp))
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

        item {
            SettingsCard(title = "About") {
                ScoldBrandMark()
                Spacer(Modifier.height(6.dp))
                Text("Scold v1.0.0", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Modern Netflix-inspired streaming client compatible with CloudStream 3 repositories and .cs3 extensions (library API v4.8.0).",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ScoldColors.Surface,
        border = BorderStroke(0.7.dp, ScoldColors.Border),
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
                checkedThumbColor = Color.White,
                checkedTrackColor = ScoldColors.Crimson,
                uncheckedThumbColor = ScoldColors.TextSecondary,
                uncheckedTrackColor = ScoldColors.SurfaceElevated
            )
        )
    }
}
