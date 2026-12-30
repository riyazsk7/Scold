package com.scold.app.data.update

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.google.gson.JsonParser
import com.scold.app.BuildConfig
import com.scold.app.MainActivity
import com.scold.app.R
import com.scold.app.data.download.DownloadForegroundService
import com.scold.app.data.model.AppUpdateInfo
import com.scold.app.data.model.AppUpdateState
import com.scold.app.data.model.AppUpdateStatus
import com.scold.app.data.model.StoredUpdateMeta
import com.scold.app.data.store.ScoldStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/**
 * Direct in-app GitHub Releases updater:
 * - Automatically checks latest release from github.com/riyazsk7/Scold
 * - Parses concise "What's New" simple notes for both notifications and in-app alert
 * - Downloads Scold.apk directly with live progress & SHA-256 verification
 * - Handles Android 8+ "Install unknown apps" permission & launches native installer via FileProvider
 * - Posts a rich BigText update notification alert without spamming duplicate versions
 */
class AppUpdateManager(
    private val context: Context,
    private val store: ScoldStore,
    private val clientProvider: () -> OkHttpClient
) {
    private val _state = MutableStateFlow(AppUpdateState())
    val state: StateFlow<AppUpdateState> = _state.asStateFlow()

    @Volatile
    private var meta: StoredUpdateMeta = StoredUpdateMeta()
    private var downloadJob: Job? = null

    init {
        DownloadForegroundService.ensureNotificationChannels(context)
        val loaded = runCatching { store.loadAppUpdateMeta() }.getOrDefault(StoredUpdateMeta())
        meta = loaded
        val cached = loaded.cachedUpdate
        if (cached != null && isNewerVersion(cached.versionName, BuildConfig.VERSION_NAME)) {
            val existingApk = apkFileFor(cached.versionName).takeIf { it.exists() && it.length() > 100_000L }
            _state.value = AppUpdateState(
                status = if (existingApk != null) AppUpdateStatus.READY_TO_INSTALL else AppUpdateStatus.AVAILABLE,
                availableUpdate = cached,
                downloadedApkPath = existingApk?.absolutePath,
                totalBytes = existingApk?.length() ?: cached.apkSizeBytes,
                downloadedBytes = existingApk?.length() ?: 0L,
                downloadProgress = if (existingApk != null) 1f else 0f,
                lastCheckedMs = loaded.lastCheckedMs
            )
        } else {
            // Clear stale cached update after upgrading!
            if (cached != null) {
                meta = loaded.copy(cachedUpdate = null)
                runCatching { store.saveAppUpdateMeta(meta) }
            }
            cleanupOldApks(keepVersion = null)
            _state.value = AppUpdateState(lastCheckedMs = loaded.lastCheckedMs)
        }
    }

    private fun updatesDir(): File = File(context.cacheDir, "updates").apply { mkdirs() }

    private fun apkFileFor(versionName: String): File {
        val safe = versionName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        return File(updatesDir(), "Scold-$safe.apk")
    }

    private fun cleanupOldApks(keepVersion: String?) {
        runCatching {
            val keepName = keepVersion?.let { apkFileFor(it).name }
            updatesDir().listFiles()?.forEach { f ->
                if (keepName == null || f.name != keepName) {
                    f.delete()
                }
            }
        }
    }

    suspend fun checkForUpdates(
        silent: Boolean,
        notificationsEnabled: Boolean,
        notifyUpdates: Boolean
    ): AppUpdateInfo? = withContext(Dispatchers.IO) {
        val curStatus = _state.value.status
        if (curStatus == AppUpdateStatus.DOWNLOADING || curStatus == AppUpdateStatus.CHECKING) {
            return@withContext _state.value.availableUpdate
        }

        _state.update {
            it.copy(
                status = AppUpdateStatus.CHECKING,
                errorMessage = null
            )
        }

        val result = runCatching { fetchLatestRelease() }
        val now = System.currentTimeMillis()
        result.fold(
            onSuccess = { latest ->
                if (latest != null && isNewerVersion(latest.versionName, BuildConfig.VERSION_NAME)) {
                    val existingApk = apkFileFor(latest.versionName)
                        .takeIf { it.exists() && it.length() > 100_000L && matchesExpectedSize(it, latest.apkSizeBytes) }
                    val isNewDiscovery = meta.lastNotifiedVersion != latest.versionName
                    val shouldShowPopup = (!silent) || (meta.dismissedVersion != latest.versionName)
                    meta = meta.copy(
                        lastCheckedMs = now,
                        cachedUpdate = latest,
                        lastNotifiedVersion = if (notificationsEnabled && notifyUpdates && isNewDiscovery) {
                            latest.versionName
                        } else {
                            meta.lastNotifiedVersion
                        }
                    )
                    store.saveAppUpdateMeta(meta)
                    cleanupOldApks(keepVersion = latest.versionName)

                    _state.update {
                        it.copy(
                            status = if (existingApk != null) AppUpdateStatus.READY_TO_INSTALL else AppUpdateStatus.AVAILABLE,
                            availableUpdate = latest,
                            downloadedApkPath = existingApk?.absolutePath,
                            downloadProgress = if (existingApk != null) 1f else 0f,
                            downloadedBytes = existingApk?.length() ?: 0L,
                            totalBytes = existingApk?.length() ?: latest.apkSizeBytes,
                            lastCheckedMs = now,
                            errorMessage = null,
                            showAlertDialog = shouldShowPopup
                        )
                    }

                    if (notificationsEnabled && notifyUpdates && isNewDiscovery) {
                        postUpdateNotification(latest)
                    }
                    latest
                } else {
                    meta = meta.copy(lastCheckedMs = now, cachedUpdate = null)
                    store.saveAppUpdateMeta(meta)
                    cleanupOldApks(keepVersion = null)
                    _state.update {
                        it.copy(
                            status = AppUpdateStatus.UP_TO_DATE,
                            availableUpdate = null,
                            downloadedApkPath = null,
                            downloadProgress = 0f,
                            downloadedBytes = 0L,
                            totalBytes = 0L,
                            lastCheckedMs = now,
                            errorMessage = null,
                            showAlertDialog = false
                        )
                    }
                    null
                }
            },
            onFailure = { err ->
                val msg = err.message?.takeIf { it.isNotBlank() } ?: "Could not check for updates"
                _state.update {
                    val fallbackStatus = if (it.availableUpdate != null) {
                        if (!it.downloadedApkPath.isNullOrBlank()) AppUpdateStatus.READY_TO_INSTALL
                        else AppUpdateStatus.AVAILABLE
                    } else {
                        if (silent) AppUpdateStatus.IDLE else AppUpdateStatus.ERROR
                    }
                    it.copy(
                        status = fallbackStatus,
                        lastCheckedMs = now,
                        errorMessage = if (silent) null else msg
                    )
                }
                null
            }
        )
    }

    private fun matchesExpectedSize(file: File, expected: Long): Boolean {
        if (expected <= 0L) return true
        return file.length() == expected
    }

    private fun fetchLatestRelease(): AppUpdateInfo? {
        val req = Request.Builder()
            .url(LATEST_RELEASE_API)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "Scold/${BuildConfig.VERSION_NAME} (Android)")
            .build()
        clientProvider().newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                error("GitHub returned HTTP ${resp.code}")
            }
            val body = resp.body?.string()?.takeIf { it.isNotBlank() } ?: error("Empty response from GitHub")
            val obj = JsonParser.parseString(body).asJsonObject
            val tag = obj.get("tag_name")?.takeIf { !it.isJsonNull }?.asString?.trim().orEmpty()
            if (tag.isBlank()) return null
            val version = normalizeVersion(tag)
            val title = obj.get("name")?.takeIf { !it.isJsonNull }?.asString?.trim()
                ?.takeIf { it.isNotBlank() } ?: "Scold v$version"
            val htmlUrl = obj.get("html_url")?.takeIf { !it.isJsonNull }?.asString?.trim()
                ?.takeIf { it.isNotBlank() } ?: "https://github.com/riyazsk7/Scold/releases/tag/$tag"
            val notes = obj.get("body")?.takeIf { !it.isJsonNull }?.asString.orEmpty()
            val publishedRaw = obj.get("published_at")?.takeIf { !it.isJsonNull }?.asString

            var downloadUrl: String? = null
            var apkSize = 0L
            var sha256: String? = null

            val assets = obj.getAsJsonArray("assets")
            if (assets != null) {
                for (el in assets) {
                    if (!el.isJsonObject) continue
                    val asset = el.asJsonObject
                    val name = asset.get("name")?.takeIf { !it.isJsonNull }?.asString.orEmpty()
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        downloadUrl = asset.get("browser_download_url")?.takeIf { !it.isJsonNull }?.asString
                        apkSize = asset.get("size")?.takeIf { !it.isJsonNull }?.asLong ?: 0L
                        val digest = asset.get("digest")?.takeIf { !it.isJsonNull }?.asString
                        if (!digest.isNullOrBlank() && digest.startsWith("sha256:", ignoreCase = true)) {
                            sha256 = digest.substringAfter(":").trim().lowercase(Locale.US)
                        }
                        break
                    }
                }
            }

            if (downloadUrl.isNullOrBlank()) {
                downloadUrl = "https://github.com/riyazsk7/Scold/raw/$tag/releases/Scold.apk"
            }
            if (sha256.isNullOrBlank()) {
                sha256 = Regex("""SHA-?256\*?\*?:?\s*`?([a-fA-F0-9]{64})`?""")
                    .find(notes)?.groupValues?.get(1)?.lowercase(Locale.US)
            }
            if (apkSize <= 0L) {
                apkSize = Regex("""Size\*?\*?:?\s*`?([0-9,]+)`?\s*bytes""", RegexOption.IGNORE_CASE)
                    .find(notes)?.groupValues?.get(1)?.replace(",", "")?.toLongOrNull() ?: 0L
            }

            val summaryNote = extractSimpleNote(notes)
            return AppUpdateInfo(
                versionName = version,
                tagName = tag,
                title = title,
                downloadUrl = downloadUrl,
                releaseUrl = htmlUrl,
                apkSizeBytes = apkSize,
                sha256 = sha256,
                publishedAt = formatPublishedDate(publishedRaw),
                summaryNote = summaryNote,
                fullNotes = notes.trim()
            )
        }
    }

    fun attachDownloadJob(job: Job) {
        downloadJob?.cancel()
        downloadJob = job
    }

    suspend fun downloadUpdate(info: AppUpdateInfo): Result<File> = withContext(Dispatchers.IO) {
        val target = apkFileFor(info.versionName)
        if (target.exists() && target.length() > 100_000L && matchesExpectedSize(target, info.apkSizeBytes)) {
            if (verifySha256(target, info.sha256)) {
                _state.update {
                    it.copy(
                        status = AppUpdateStatus.READY_TO_INSTALL,
                        downloadedApkPath = target.absolutePath,
                        downloadProgress = 1f,
                        downloadedBytes = target.length(),
                        totalBytes = target.length(),
                        errorMessage = null
                    )
                }
                return@withContext Result.success(target)
            } else {
                target.delete()
            }
        }

        val partFile = File(updatesDir(), "${target.name}.part")
        if (partFile.exists()) partFile.delete()

        _state.update {
            it.copy(
                status = AppUpdateStatus.DOWNLOADING,
                availableUpdate = info,
                downloadProgress = 0f,
                downloadedBytes = 0L,
                totalBytes = info.apkSizeBytes,
                errorMessage = null
            )
        }

        try {
            val req = Request.Builder()
                .url(info.downloadUrl)
                .header("User-Agent", "Scold/${BuildConfig.VERSION_NAME} (Android)")
                .header("Accept", "application/vnd.android.package-archive,application/octet-stream,*/*")
                .build()
            clientProvider().newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    error("Download failed (HTTP ${resp.code})")
                }
                val body = resp.body ?: error("Empty APK download")
                val total = body.contentLength().takeIf { it > 0L } ?: info.apkSizeBytes
                var downloaded = 0L
                var lastEmit = 0L
                val buf = ByteArray(16 * 1024)
                body.byteStream().use { input ->
                    FileOutputStream(partFile).use { out ->
                        while (true) {
                            val read = input.read(buf)
                            if (read == -1) break
                            out.write(buf, 0, read)
                            downloaded += read
                            val now = System.currentTimeMillis()
                            if (now - lastEmit >= 120L || (total > 0L && downloaded >= total)) {
                                lastEmit = now
                                val progress = if (total > 0L) (downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
                                _state.update {
                                    it.copy(
                                        status = AppUpdateStatus.DOWNLOADING,
                                        downloadedBytes = downloaded,
                                        totalBytes = total,
                                        downloadProgress = progress
                                    )
                                }
                            }
                        }
                    }
                }

                if (downloaded < 100_000L) {
                    partFile.delete()
                    error("Downloaded file looks incomplete")
                }
                if (!verifySha256(partFile, info.sha256)) {
                    partFile.delete()
                    error("APK checksum verification failed. Please retry.")
                }
                if (target.exists()) target.delete()
                if (!partFile.renameTo(target)) {
                    partFile.copyTo(target, overwrite = true)
                    partFile.delete()
                }
                _state.update {
                    it.copy(
                        status = AppUpdateStatus.READY_TO_INSTALL,
                        downloadedApkPath = target.absolutePath,
                        downloadProgress = 1f,
                        downloadedBytes = target.length(),
                        totalBytes = target.length(),
                        errorMessage = null
                    )
                }
                Result.success(target)
            }
        } catch (ce: CancellationException) {
            partFile.delete()
            _state.update {
                it.copy(
                    status = AppUpdateStatus.AVAILABLE,
                    downloadProgress = 0f,
                    downloadedBytes = 0L,
                    errorMessage = null
                )
            }
            throw ce
        } catch (t: Throwable) {
            partFile.delete()
            _state.update {
                it.copy(
                    status = AppUpdateStatus.ERROR,
                    downloadProgress = 0f,
                    downloadedBytes = 0L,
                    errorMessage = t.message?.takeIf { it.isNotBlank() } ?: "APK download failed"
                )
            }
            Result.failure(t)
        }
    }

    fun cancelDownload() {
        downloadJob?.cancel()
        downloadJob = null
        _state.update {
            if (it.status == AppUpdateStatus.DOWNLOADING) {
                it.copy(
                    status = AppUpdateStatus.AVAILABLE,
                    downloadProgress = 0f,
                    downloadedBytes = 0L,
                    errorMessage = null
                )
            } else it
        }
    }

    fun canInstallPackages(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching { context.packageManager.canRequestPackageInstalls() }.getOrDefault(false)
        } else true
    }

    fun openInstallPermissionSettings(activityContext: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { activityContext.startActivity(intent) }
        }
    }

    fun launchInstaller(activityContext: Context): Boolean {
        val path = _state.value.downloadedApkPath ?: return false
        val apkFile = File(path)
        if (!apkFile.exists()) {
            _state.update {
                it.copy(
                    status = AppUpdateStatus.AVAILABLE,
                    downloadedApkPath = null,
                    downloadProgress = 0f,
                    errorMessage = "Downloaded APK not found. Please tap Update again."
                )
            }
            return false
        }
        if (!canInstallPackages()) {
            _state.update {
                it.copy(
                    status = AppUpdateStatus.NEEDS_INSTALL_PERMISSION,
                    showAlertDialog = true,
                    errorMessage = null
                )
            }
            return false
        }
        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${BuildConfig.APPLICATION_ID}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            activityContext.startActivity(intent)
            _state.update { it.copy(status = AppUpdateStatus.READY_TO_INSTALL, errorMessage = null) }
            true
        }.getOrElse { err ->
            _state.update {
                it.copy(
                    status = AppUpdateStatus.ERROR,
                    errorMessage = err.message ?: "Unable to launch package installer"
                )
            }
            false
        }
    }

    fun openAlertDialog() {
        if (_state.value.availableUpdate != null) {
            _state.update { it.copy(showAlertDialog = true) }
        }
    }

    fun dismissAlertDialog(rememberDismissal: Boolean = true) {
        val current = _state.value.availableUpdate
        if (rememberDismissal && current != null) {
            meta = meta.copy(dismissedVersion = current.versionName)
            runCatching { store.saveAppUpdateMeta(meta) }
        }
        _state.update { it.copy(showAlertDialog = false) }
    }

    fun onPermissionReturned() {
        val cur = _state.value
        if (cur.status == AppUpdateStatus.NEEDS_INSTALL_PERMISSION && canInstallPackages()) {
            _state.update { it.copy(status = AppUpdateStatus.READY_TO_INSTALL) }
        }
    }

    private fun postUpdateNotification(info: AppUpdateInfo) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        DownloadForegroundService.ensureNotificationChannels(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_APP_UPDATE, true)
        }
        val pi = PendingIntent.getActivity(
            context,
            UPDATE_NOTIFICATION_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val sizeLabel = if (info.apkSizeBytes > 0L) formatFileSize(info.apkSizeBytes) else null
        val shortLine = buildString {
            append("New update ready")
            if (sizeLabel != null) append(" · $sizeLabel")
            if (info.summaryNote.isNotBlank()) {
                val firstBullet = info.summaryNote.lineSequence().firstOrNull()?.trim().orEmpty()
                if (firstBullet.isNotBlank()) append(" — $firstBullet")
            }
        }
        val bigText = buildString {
            append("Scold v${info.versionName} is available")
            if (sizeLabel != null) append(" ($sizeLabel)")
            if (!info.publishedAt.isNullOrBlank()) append(" · ${info.publishedAt}")
            if (info.summaryNote.isNotBlank()) {
                append("\n\nWhat's new:\n")
                append(info.summaryNote)
            }
            append("\n\nTap to view details and update directly inside the app.")
        }

        val notif = NotificationCompat.Builder(context, DownloadForegroundService.CHANNEL_ALERTS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Scold v${info.versionName} Update Available")
            .setContentText(shortLine)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(UPDATE_NOTIFICATION_ID, notif)
        }
    }

    private fun verifySha256(file: File, expectedHex: String?): Boolean {
        val expected = expectedHex?.trim()?.lowercase(Locale.US)
        if (expected.isNullOrBlank() || expected.length != 64) return true
        return runCatching {
            val md = MessageDigest.getInstance("SHA-256")
            file.inputStream().use { input ->
                val buf = ByteArray(16 * 1024)
                while (true) {
                    val r = input.read(buf)
                    if (r == -1) break
                    md.update(buf, 0, r)
                }
            }
            val actual = md.digest().joinToString("") { "%02x".format(it) }
            actual == expected
        }.getOrDefault(false)
    }

    companion object {
        const val LATEST_RELEASE_API = "https://api.github.com/repos/riyazsk7/Scold/releases/latest"
        const val EXTRA_OPEN_APP_UPDATE = "extra_open_app_update"
        const val UPDATE_NOTIFICATION_ID = 4200

        fun normalizeVersion(raw: String): String =
            raw.trim().removePrefix("v").removePrefix("V").substringBefore("-").trim()

        fun isNewerVersion(remote: String, current: String): Boolean {
            val rParts = normalizeVersion(remote).split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
            val cParts = normalizeVersion(current).split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
            val maxLen = maxOf(rParts.size, cParts.size)
            for (i in 0 until maxLen) {
                val r = rParts.getOrElse(i) { 0 }
                val c = cParts.getOrElse(i) { 0 }
                if (r != c) return r > c
            }
            return false
        }

        fun formatFileSize(bytes: Long): String = when {
            bytes <= 0L -> ""
            bytes < 1024L * 1024L -> String.format(Locale.US, "%.0f KB", bytes / 1024f)
            else -> String.format(Locale.US, "%.1f MB", bytes / (1024f * 1024f))
        }

        private fun formatPublishedDate(rawIso: String?): String? {
            if (rawIso.isNullOrBlank()) return null
            return runCatching {
                val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val date = parser.parse(rawIso.trim()) ?: return@runCatching null
                SimpleDateFormat("MMM d, yyyy", Locale.US).format(date)
            }.getOrNull()
        }

        /**
         * Extracts a short, readable "What's New" simple note from GitHub Release markdown notes,
         * stripping download links, checksums, and certificate boilerplate.
         */
        fun extractSimpleNote(rawMarkdown: String): String {
            if (rawMarkdown.isBlank()) return "Performance improvements and bug fixes."
            val lines = rawMarkdown.lines()
            val extracted = mutableListOf<String>()
            var inWhatsNew = false
            var skipSection = false

            for (rawLine in lines) {
                val trimmed = rawLine.trim()
                if (trimmed.startsWith("#")) {
                    val heading = trimmed.trimStart('#').trim().lowercase(Locale.US)
                    skipSection = heading.startsWith("download")
                    inWhatsNew = heading.contains("what's new") ||
                        heading.contains("what's fixed") ||
                        heading.contains("features") ||
                        heading.contains("changes") ||
                        heading.contains("highlights") ||
                        heading.contains("notes")
                    continue
                }
                if (skipSection || trimmed.isBlank()) continue
                val low = trimmed.lowercase(Locale.US)
                if (low.startsWith("all future releases") ||
                    low.contains("sha-256") ||
                    low.contains("signing cert") ||
                    low.startsWith("> ") ||
                    low.startsWith("- **version") ||
                    low.startsWith("- **size") ||
                    low.startsWith("- **direct apk") ||
                    low.startsWith("- attached below")
                ) {
                    continue
                }
                val cleaned = trimmed
                    .replace(Regex("""^[-*•]\s+"""), "")
                    .replace(Regex("""\[([^\]]+)]\([^)]+\)"""), "$1")
                    .replace("**", "")
                    .replace("`", "")
                    .trim()
                if (cleaned.length >= 4 && (inWhatsNew || extracted.size < 5)) {
                    extracted.add("• $cleaned")
                }
                if (extracted.size >= 5) break
            }
            return if (extracted.isNotEmpty()) extracted.joinToString("\n")
            else "Performance improvements and bug fixes."
        }
    }
}
