package com.scold.app.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scold.app.BuildConfig
import com.scold.app.data.model.AppUpdateState
import com.scold.app.data.model.AppUpdateStatus
import com.scold.app.data.update.AppUpdateManager
import com.scold.app.ui.theme.ScoldColors

/**
 * In-app update alert dialog styled with Scold's Liquid Glass theme:
 * displays version jump, file size, publish date, simple "What's New" notes,
 * live APK download progress, Android unknown-sources permission prompt, and direct install action.
 */
@Composable
fun AppUpdateAlertDialog(
    updateState: AppUpdateState,
    onStartDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onInstallNow: () -> Unit,
    onGrantInstallPermission: () -> Unit,
    onDismiss: () -> Unit
) {
    val info = updateState.availableUpdate ?: return
    val context = LocalContext.current
    val sizeText = AppUpdateManager.formatFileSize(info.apkSizeBytes)
    val isDownloading = updateState.status == AppUpdateStatus.DOWNLOADING
    val isReady = updateState.status == AppUpdateStatus.READY_TO_INSTALL
    val needsPerm = updateState.status == AppUpdateStatus.NEEDS_INSTALL_PERMISSION

    LiquidModalBackdrop(
        onDismiss = {
            if (!isDownloading) onDismiss()
        }
    ) {
        LiquidGlassPanel(
            elevated = true,
            shape = RoundedCornerShape(28.dp),
            cornerRadiusForSheen = 28.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {}
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ScoldColors.AccentBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                needsPerm -> Icons.Rounded.Security
                                isReady -> Icons.Rounded.InstallMobile
                                else -> Icons.Rounded.SystemUpdate
                            },
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                needsPerm -> "Allow App Installs"
                                isReady -> "Update Ready to Install"
                                isDownloading -> "Downloading Update…"
                                else -> "New Update Available"
                            },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = ScoldColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "v${BuildConfig.VERSION_NAME}  →  v${info.versionName}",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ScoldColors.CrimsonBright
                        )
                    }
                    if (!isDownloading) {
                        GlassCircleButton(
                            icon = Icons.Rounded.Close,
                            contentDescription = "Close",
                            onClick = onDismiss,
                            size = 32.dp,
                            iconSize = 16.dp,
                            containerColor = ScoldColors.GlassFillElevated
                        )
                    }
                }

                // Meta Chips (Size + Release Date)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = ScoldColors.CrimsonSoft,
                        border = BorderStroke(0.7.dp, ScoldColors.CrimsonBright.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Rounded.NewReleases,
                                contentDescription = null,
                                tint = ScoldColors.CrimsonBright,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = info.tagName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = ScoldColors.CrimsonBright
                            )
                        }
                    }
                    if (sizeText.isNotBlank()) {
                        Surface(
                            shape = CircleShape,
                            color = ScoldColors.GlassFillElevated,
                            border = BorderStroke(0.7.dp, ScoldColors.Border)
                        ) {
                            Text(
                                text = sizeText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ScoldColors.TextSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (!info.publishedAt.isNullOrBlank()) {
                        Text(
                            text = info.publishedAt,
                            fontSize = 11.sp,
                            color = ScoldColors.TextMuted
                        )
                    }
                }

                // Simple "What's New" Release Note Box
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ScoldColors.GlassFill,
                    border = BorderStroke(0.8.dp, ScoldColors.Border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 170.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "What's New",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ScoldColors.TextPrimary
                        )
                        Text(
                            text = info.summaryNote.ifBlank { "Performance improvements and bug fixes." },
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                            color = ScoldColors.TextSecondary
                        )
                    }
                }

                // Permission Guidance Banner (Android 8+)
                if (needsPerm) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0x22FBBF24),
                        border = BorderStroke(0.8.dp, ScoldColors.Warning.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Allow \"Install unknown apps\" for Scold in Android Settings, then return and tap Install Now.",
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = ScoldColors.TextPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Download Progress Bar
                if (isDownloading) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val pct = (updateState.downloadProgress * 100f).toInt().coerceIn(0, 100)
                        LinearProgressIndicator(
                            progress = { updateState.downloadProgress.coerceIn(0f, 1f) },
                            color = ScoldColors.CrimsonBright,
                            trackColor = ScoldColors.Border,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = buildString {
                                    append(AppUpdateManager.formatFileSize(updateState.downloadedBytes).ifBlank { "0 KB" })
                                    if (updateState.totalBytes > 0L) {
                                        append(" / ${AppUpdateManager.formatFileSize(updateState.totalBytes)}")
                                    }
                                },
                                fontSize = 11.5.sp,
                                color = ScoldColors.TextSecondary
                            )
                            Text(
                                text = "$pct%",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = ScoldColors.CrimsonBright
                            )
                        }
                    }
                }

                // Error Banner
                if (!updateState.errorMessage.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ScoldColors.Danger.copy(alpha = 0.14f),
                        border = BorderStroke(0.7.dp, ScoldColors.Danger.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = updateState.errorMessage,
                            fontSize = 12.sp,
                            color = ScoldColors.Danger,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                // Action Buttons
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    when {
                        isDownloading -> {
                            OutlinedButton(
                                onClick = onCancelDownload,
                                shape = CircleShape,
                                border = BorderStroke(0.9.dp, ScoldColors.Border),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                            ) {
                                Text("Cancel Download", color = ScoldColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        needsPerm -> {
                            Button(
                                onClick = onGrantInstallPermission,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ScoldColors.Crimson,
                                    contentColor = ScoldColors.OnAccent
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(7.dp))
                                Text("Open Install Permission", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onInstallNow,
                                shape = CircleShape,
                                border = BorderStroke(0.9.dp, ScoldColors.Border),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                            ) {
                                Text("I Enabled It — Install Now", color = ScoldColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        isReady -> {
                            Button(
                                onClick = onInstallNow,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ScoldColors.TextPrimary,
                                    contentColor = ScoldColors.Background
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Rounded.InstallMobile, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(7.dp))
                                Text("Install Update Now", fontWeight = FontWeight.Bold)
                            }
                        }
                        else -> {
                            Button(
                                onClick = onStartDownload,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ScoldColors.TextPrimary,
                                    contentColor = ScoldColors.Background
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    text = if (sizeText.isNotBlank()) "Update Now ($sizeText)" else "Update Now",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (!isDownloading) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(info.releaseUrl)))
                                    }
                                }
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = null,
                                    tint = ScoldColors.TextSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text("GitHub Release", fontSize = 12.sp, color = ScoldColors.TextSecondary)
                            }
                            TextButton(onClick = onDismiss) {
                                Text("Later", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = ScoldColors.TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}
