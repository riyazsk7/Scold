package com.scold.app.data.download

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.scold.app.MainActivity
import com.scold.app.R
import com.scold.app.ScoldApp
import com.scold.app.data.model.DownloadItem
import com.scold.app.data.model.DownloadStatus
import java.util.Locale

/**
 * Background dataSync foreground service keeping offline downloads alive when
 * Scold is backgrounded or swiped away, with live progress notifications.
 */
class DownloadForegroundService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureNotificationChannels(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        val downloadId = intent?.getStringExtra(EXTRA_DOWNLOAD_ID)
        val app = ScoldApp.instance

        when (action) {
            ACTION_PAUSE -> {
                if (!downloadId.isNullOrBlank()) {
                    app.downloadManager.pause(downloadId)
                }
            }
            ACTION_STOP_IF_IDLE -> {
                val active = app.downloadManager.downloads.value.filter {
                    it.status == DownloadStatus.DOWNLOADING || it.status == DownloadStatus.QUEUED
                }
                if (active.isEmpty()) {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                    return START_NOT_STICKY
                }
            }
        }

        val active = app.downloadManager.downloads.value.filter {
            it.status == DownloadStatus.DOWNLOADING || it.status == DownloadStatus.QUEUED
        }
        if (active.isEmpty()) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        val notification = buildProgressNotification(this, active)
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    SUMMARY_NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                )
            } else {
                startForeground(SUMMARY_NOTIFICATION_ID, notification)
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_DOWNLOADS = "scold_downloads"
        const val CHANNEL_ALERTS = "scold_alerts"
        const val SUMMARY_NOTIFICATION_ID = 4100
        private const val ACTION_SYNC = "com.scold.app.action.DOWNLOAD_SYNC"
        private const val ACTION_PAUSE = "com.scold.app.action.DOWNLOAD_PAUSE"
        private const val ACTION_STOP_IF_IDLE = "com.scold.app.action.DOWNLOAD_STOP_IDLE"
        private const val EXTRA_DOWNLOAD_ID = "extra_download_id"

        fun ensureNotificationChannels(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val downloadsChannel = NotificationChannel(
                CHANNEL_DOWNLOADS,
                "Downloads",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows background video download progress"
                setShowBadge(false)
            }
            val alertsChannel = NotificationChannel(
                CHANNEL_ALERTS,
                "Alerts & Updates",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Completed downloads and important app alerts"
            }
            nm.createNotificationChannel(downloadsChannel)
            nm.createNotificationChannel(alertsChannel)
        }

        fun canPostNotifications(context: Context): Boolean {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) return false
            }
            return runCatching { NotificationManagerCompat.from(context).areNotificationsEnabled() }
                .getOrDefault(true)
        }

        fun isDownloadNotificationsEnabled(context: Context): Boolean {
            val s = runCatching { ScoldApp.instance.store.loadSettings() }.getOrNull() ?: return true
            return s.notificationsEnabled && (s.notifyDownloads || s.downloadNotifications) && canPostNotifications(context)
        }

        fun syncServiceState(context: Context, items: List<DownloadItem>) {
            val active = items.filter {
                it.status == DownloadStatus.DOWNLOADING || it.status == DownloadStatus.QUEUED
            }
            val nm = NotificationManagerCompat.from(context)
            if (active.isEmpty()) {
                runCatching { nm.cancel(SUMMARY_NOTIFICATION_ID) }
                runCatching {
                    context.stopService(Intent(context, DownloadForegroundService::class.java))
                }
                return
            }

            if (canPostNotifications(context) && isDownloadNotificationsEnabled(context)) {
                runCatching {
                    nm.notify(SUMMARY_NOTIFICATION_ID, buildProgressNotification(context, active))
                }
            }

            runCatching {
                val intent = Intent(context, DownloadForegroundService::class.java).apply {
                    action = ACTION_SYNC
                }
                ContextCompat.startForegroundService(context, intent)
            }
        }

        fun notifyDownloadFinished(context: Context, item: DownloadItem, success: Boolean) {
            if (!isDownloadNotificationsEnabled(context)) return
            ensureNotificationChannels(context)
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(
                context,
                item.id.hashCode(),
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notifId = 4200 + (item.id.hashCode() and 0x7FFF)
            val title = if (success) "Download complete" else "Download failed"
            val label = listOfNotNull(item.title, item.subtitle.takeIf { it.isNotBlank() }).joinToString(" • ")
            val body = if (success) "$label is ready to watch offline." else (item.errorMessage ?: "Could not download $label")
            val notif = NotificationCompat.Builder(context, CHANNEL_ALERTS)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setContentIntent(pi)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build()
            runCatching { NotificationManagerCompat.from(context).notify(notifId, notif) }
        }

        private fun buildProgressNotification(
            context: Context,
            active: List<DownloadItem>
        ): Notification {
            val primary = active.first()
            val progressPct = (primary.progress * 100f).toInt().coerceIn(0, 100)
            val indeterminate = primary.totalBytes <= 0L && primary.segmentsTotal <= 0

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPi = PendingIntent.getActivity(
                context,
                SUMMARY_NOTIFICATION_ID,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val pauseIntent = Intent(context, DownloadForegroundService::class.java).apply {
                action = ACTION_PAUSE
                putExtra(EXTRA_DOWNLOAD_ID, primary.id)
            }
            val pausePi = PendingIntent.getService(
                context,
                primary.id.hashCode(),
                pauseIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val title = if (active.size == 1) {
                "Downloading ${primary.title}"
            } else {
                "Downloading ${active.size} items (${primary.title})"
            }
            val statusText = buildString {
                if (primary.isM3u8 && primary.segmentsTotal > 0) {
                    append("${primary.segmentsDone}/${primary.segmentsTotal} segments")
                } else if (primary.totalBytes > 0L) {
                    append("${formatMb(primary.bytesDownloaded)} / ${formatMb(primary.totalBytes)}")
                } else if (primary.bytesDownloaded > 0L) {
                    append(formatMb(primary.bytesDownloaded))
                } else {
                    append("Starting…")
                }
                if (primary.speedBytesPerSec > 0L) {
                    append(" • ${formatMb(primary.speedBytesPerSec)}/s")
                }
                if (!indeterminate) append(" • $progressPct%")
            }

            return NotificationCompat.Builder(context, CHANNEL_DOWNLOADS)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(statusText)
                .setOnlyAlertOnce(true)
                .setOngoing(true)
                .setProgress(100, progressPct, indeterminate)
                .setContentIntent(openPi)
                .addAction(0, "Pause", pausePi)
                .setCategory(NotificationCompat.CATEGORY_PROGRESS)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build()
        }

        private fun formatMb(bytes: Long): String {
            val mb = bytes / (1024.0 * 1024.0)
            return if (mb >= 1024.0) String.format(Locale.US, "%.2f GB", mb / 1024.0)
            else if (mb >= 1.0) String.format(Locale.US, "%.1f MB", mb)
            else "${(bytes / 1024L).coerceAtLeast(1L)} KB"
        }
    }
}
