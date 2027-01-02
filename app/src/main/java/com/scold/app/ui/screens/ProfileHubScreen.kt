package com.scold.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.data.model.ContinueWatchingItem
import com.scold.app.data.model.DownloadItem
import com.scold.app.data.model.MediaItem
import com.scold.app.ui.components.GlassCircleButton
import com.scold.app.ui.components.LiquidGlassPanel
import com.scold.app.ui.components.liquidClickable
import com.scold.app.ui.state.ScoldUiState
import com.scold.app.ui.theme.ScoldColors

/**
 * iOS 26 Liquid Glass Profile Hub combining:
 * - Account & Sync summary card
 * - 1-tap access to CloudStream Repositories / Extensions and Settings
 * - Full embedded Library (Saved / History / Downloads)
 */
@Composable
fun ProfileHubScreen(
    state: ScoldUiState,
    onItemClick: (MediaItem) -> Unit,
    onResume: (ContinueWatchingItem) -> Unit,
    onRemoveHistory: (String) -> Unit,
    onPauseDownload: (String) -> Unit,
    onResumeDownload: (String) -> Unit,
    onDeleteDownload: (String) -> Unit,
    onPlayOffline: (DownloadItem) -> Unit,
    onClearAllDownloads: () -> Unit,
    onOpenRepos: () -> Unit,
    onOpenSettings: () -> Unit,
    onSyncNow: () -> Unit
) {
    val account = state.activeAccount

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        // Handset-store Large Header
        com.scold.app.ui.components.ScoldLargeHeader(
            title = "Profile",
            subtitle = account?.email ?: "Local profile · Sync optional",
            includeStatusBarPadding = false,
            actions = {
                if (account != null) {
                    com.scold.app.ui.components.ScoldCircleButton(onClick = onSyncNow, sizeDp = 40.dp) {
                        com.scold.app.ui.theme.ScoldIcon(
                            kind = com.scold.app.ui.theme.ScoldIconKind.SYNC,
                            tint = ScoldColors.TextPrimary,
                            size = 18.dp
                        )
                    }
                }
                com.scold.app.ui.components.ScoldCircleButton(onClick = onOpenSettings, sizeDp = 40.dp) {
                    com.scold.app.ui.theme.ScoldIcon(
                        kind = com.scold.app.ui.theme.ScoldIconKind.SETTINGS,
                        tint = ScoldColors.TextPrimary,
                        size = 19.dp
                    )
                }
            }
        )

        com.scold.app.ui.components.ScoldFactStrip(
            facts = listOf(
                com.scold.app.ui.components.ScoldFact("Saved", "${state.myList.size}"),
                com.scold.app.ui.components.ScoldFact("History", "${state.continueWatching.size}"),
                com.scold.app.ui.components.ScoldFact("Offline", "${state.downloads.size}"),
                com.scold.app.ui.components.ScoldFact("Sources", "${state.activeProviders.size}")
            ),
            modifier = Modifier.padding(horizontal = com.scold.app.ui.theme.ScoldDimens.ScreenPad)
        )
        Spacer(Modifier.height(10.dp))

        // Glass Profile Identity Card
        LiquidGlassPanel(
            shape = RoundedCornerShape(24.dp),
            cornerRadiusForSheen = 24.dp,
            elevated = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .liquidClickable(pressedScale = 0.98f, haptic = true, onClick = onOpenSettings)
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
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ScoldColors.AccentBrush)
                        .border(
                            1.dp,
                            Brush.linearGradient(
                                listOf(Color.White.copy(alpha = 0.65f), Color.White.copy(alpha = 0.14f))
                            ),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (account != null) {
                        val initials = (account.displayName.ifBlank { account.email })
                            .trim()
                            .take(2)
                            .uppercase()
                        Text(
                            text = initials,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                    } else {
                        Icon(
                            Icons.Rounded.Person,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = account?.displayName?.ifBlank { account.email.substringBefore("@") }
                            ?: "Scold Guest",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (account != null) {
                            "${account.email} • ${if (account.isCloudBacked) "Cloud Sync" else "Local Profile"}"
                        } else {
                            "Tap to sign in, sync & customize"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = ScoldColors.TextMuted
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Quick-access Liquid Glass hub tiles: Repositories & Settings
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 13.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(ScoldColors.CrimsonSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Extension,
                            contentDescription = null,
                            tint = ScoldColors.CrimsonBright,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Sources",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                        Text(
                            "${state.activeProviders.size} active",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
                            maxLines = 1
                        )
                    }
                }
            }

            LiquidGlassPanel(
                shape = RoundedCornerShape(20.dp),
                cornerRadiusForSheen = 20.dp,
                modifier = Modifier
                    .weight(1f)
                    .liquidClickable(pressedScale = 0.96f, haptic = true, onClick = onOpenSettings)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 13.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(ScoldColors.AccentEnd.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Settings,
                            contentDescription = null,
                            tint = ScoldColors.AccentEnd,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Settings",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                        Text(
                            "10 sections",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Embedded Library (Saved / History / Downloads)
        MyListScreen(
            state = state,
            onItemClick = onItemClick,
            onResume = onResume,
            onRemoveHistory = onRemoveHistory,
            onPauseDownload = onPauseDownload,
            onResumeDownload = onResumeDownload,
            onDeleteDownload = onDeleteDownload,
            onPlayOffline = onPlayOffline,
            onClearAllDownloads = onClearAllDownloads,
            embeddedInProfile = true,
            onRefresh = onSyncNow
        )
    }
}
