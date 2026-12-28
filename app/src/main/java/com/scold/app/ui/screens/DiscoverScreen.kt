package com.scold.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.MediaItem
import com.scold.app.ui.components.LiquidGlassPanel
import com.scold.app.ui.components.liquidClickable
import com.scold.app.ui.state.ScoldUiState
import com.scold.app.ui.theme.ScoldColors

/**
 * Explore / Discover hub reachable from the Compass icon in the floating glass dock.
 * Cleanly segments Movies, TV Series, Anime, and Live TV using CategoryBrowseScreen.
 */
@Composable
fun DiscoverScreen(
    state: ScoldUiState,
    initialTab: Int = 0,
    onItemClick: (MediaItem) -> Unit,
    onToggleMyList: (MediaItem) -> Unit,
    onRefresh: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToRepos: () -> Unit
) {
    val categories = remember { listOf("Movies", "Series", "Anime", "Live") }
    val labels = remember { listOf("Movies", "Series", "Anime", "Live TV") }
    var selectedIdx by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, categories.lastIndex)) }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = selectedIdx,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
            label = "discover_cat_fade"
        ) { idx ->
            CategoryBrowseScreen(
                category = categories[idx],
                state = state,
                onItemClick = onItemClick,
                onToggleMyList = onToggleMyList,
                onRefresh = onRefresh,
                onNavigateToSearch = onNavigateToSearch,
                onNavigateToRepos = onNavigateToRepos
            )
        }

        // Subtle floating glass category switcher docked neatly under header area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 60.dp, start = 16.dp, end = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            LiquidGlassPanel(
                shape = CircleShape,
                cornerRadiusForSheen = 28.dp,
                elevated = true
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    labels.forEachIndexed { idx, label ->
                        val selected = idx == selectedIdx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(
                                    if (selected) Color.White.copy(alpha = if (ScoldColors.isLightMode) 0.9f else 0.20f)
                                    else Color.Transparent,
                                    CircleShape
                                )
                                .liquidClickable(pressedScale = 0.94f, haptic = true) { selectedIdx = idx },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) {
                                    if (ScoldColors.isLightMode) Color(0xFF0A0E17) else Color.White
                                } else Color.White.copy(alpha = 0.72f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
