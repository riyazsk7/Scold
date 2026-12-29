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
import com.scold.app.ui.components.liquidStretchable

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
        // Header row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Profile",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp
                )
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (account != null) {
                    GlassCircleButton(
                        icon = Icons.Rounded.Sync,
                        contentDescription = "Sync now",
                        onClick = onSyncNow,
                        size = 38.dp,
                        iconSize = 18.dp,
                        tint = ScoldColors.TextPrimary,
                        containerColor = ScoldColors.GlassFillElevated
                    )
                }
                GlassCircleButton(
                    icon = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    onClick = onOpenSettings,
                    size = 38.dp,
                    iconSize = 19.dp,
                    tint = ScoldColors.TextPrimary,
                    containerColor = ScoldColors.GlassFillElevated
                )
            }
        }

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
                            modifier = Modifier.size(24.dp).liquidStretchable()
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
                    tint = ScoldColors.TextMuted,
                    modifier = Modifier.liquidStretchable()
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
                            modifier = Modifier.size(18.dp).liquidStretchable()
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
                            modifier = Modifier.size(18.dp).liquidStretchable()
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
            embeddedInProfile = true
        )
    }
}
