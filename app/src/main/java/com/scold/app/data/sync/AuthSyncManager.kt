package com.scold.app.data.sync

import android.accounts.Account
import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.GoogleAuthUtil
import com.google.android.gms.auth.UserRecoverableAuthException
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Scope
import com.google.gson.Gson
import com.scold.app.data.model.LocalAccountRecord
import com.scold.app.data.model.ScoldSettings
import com.scold.app.data.model.SyncPayload
import com.scold.app.data.model.UserAccount
import com.scold.app.data.store.ScoldStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom

class DrivePermissionRequiredException(
    val recoveryIntent: Intent,
    message: String = "Grant Google Drive access to sync all Scold data"
) : Exception(message)

/**
 * Handles Google Sign-In + Google Drive App Data (`appDataFolder`) cross-device sync
 * for ALL user data (History, My List, Recent Searches, Repositories, Saved Per-Title
 * Sources & Preferences, Installed Plugin metadata, and Settings).
 *
 * Also retains local PBKDF2-protected email profiles as an offline fallback when
 * Google Sign-In is not configured or unavailable on a device.
 */
class AuthSyncManager(
    private val context: Context,
    private val store: ScoldStore,
    private val clientProvider: () -> OkHttpClient
) {
    private val gson = Gson()
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()
    private val driveScope = Scope(DRIVE_APPDATA_SCOPE)

    private fun googleSignInClient() = GoogleSignIn.getClient(
        context,
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestProfile()
            .build()
    )

    fun buildGoogleSignInIntent(): Intent = googleSignInClient().signInIntent

    /**
     * Native Android Google account picker fallback that lets users link their real
     * Google email even when Play Services OAuth client + SHA-1 is not yet registered.
     */
    fun buildDeviceAccountPickerIntent(): Intent =
        android.accounts.AccountManager.newChooseAccountIntent(
            null,
            null,
            arrayOf("com.google"),
            null,
            null,
            null,
            null
        )

    fun parseDeviceAccountResult(data: Intent?): Result<UserAccount> = runCatching {
        val email = data?.getStringExtra(android.accounts.AccountManager.KEY_ACCOUNT_NAME)
            ?.trim()
            ?.lowercase()
            ?.takeIf { it.contains("@") }
            ?: error("No Google account selected")
        val account = UserAccount(
            email = email,
            displayName = email.substringBefore("@"),
            uid = "google_${email.hashCode()}",
            photoUrl = null,
            isGoogleAccount = true,
            isCloudBacked = false,
            lastSyncedAt = 0L
        )
        store.saveActiveAccount(account)
        account
    }

    /**
     * Computes the exact uppercase colon-separated SHA-1 signing certificate fingerprint
     * of the installed APK for registering the Android OAuth client in Google Cloud Console.
     */
    @Suppress("DEPRECATION")
    fun getAppSigningSha1(): String = runCatching {
        val pm = context.packageManager
        val pkgName = context.packageName
        val certBytes: ByteArray? = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            val info = pm.getPackageInfo(pkgName, android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES)
            val signingInfo = info.signingInfo
            val sig = if (signingInfo?.hasMultipleSigners() == true) {
                signingInfo.apkContentsSigners?.firstOrNull()
            } else {
                signingInfo?.signingCertificateHistory?.firstOrNull()
            }
            sig?.toByteArray()
        } else {
            val info = pm.getPackageInfo(pkgName, android.content.pm.PackageManager.GET_SIGNATURES)
            info.signatures?.firstOrNull()?.toByteArray()
        }
        val bytes = certBytes ?: return@runCatching "Unavailable"
        val digest = MessageDigest.getInstance("SHA-1").digest(bytes)
        digest.joinToString(":") { "%02X".format(it) }
    }.getOrDefault("Unavailable")

    fun parseGoogleSignInResult(data: Intent?): Result<UserAccount> = runCatching {
        val task = GoogleSignIn.getSignedInAccountFromIntent(data)
        val gAccount = task.getResult(ApiException::class.java)
            ?: error("Google Sign-In returned an empty account")
        val email = gAccount.email?.trim()?.lowercase()
            ?: error("Google account email unavailable")
        val account = UserAccount(
            email = email,
            displayName = gAccount.displayName?.trim().orEmpty().ifBlank { email.substringBefore("@") },
            uid = gAccount.id.orEmpty().ifBlank { "google_${email.hashCode()}" },
            photoUrl = gAccount.photoUrl?.toString(),
            isGoogleAccount = true,
            isCloudBacked = GoogleSignIn.hasPermissions(gAccount, driveScope),
            lastSyncedAt = 0L
        )
        store.saveActiveAccount(account)
        account
    }

    fun getLastSignedInGoogleAccount(): GoogleSignInAccount? =
        GoogleSignIn.getLastSignedInAccount(context)

    suspend fun signUpLocal(
        emailRaw: String,
        password: String,
        displayNameRaw: String
    ): Result<UserAccount> = withContext(Dispatchers.IO) {
        runCatching {
            val email = emailRaw.trim().lowercase()
            require(email.contains("@") && email.contains(".")) { "Enter a valid email address" }
            require(password.length >= 6) { "Password must be at least 6 characters" }
            val displayName = displayNameRaw.trim().ifBlank { email.substringBefore("@") }

            val existing = store.loadLocalAccounts()
            if (existing.any { it.email.equals(email, ignoreCase = true) }) {
                error("An account with this email already exists on this device. Try Sign In.")
            }
            val saltBytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
            val saltHex = saltBytes.toHex()
            val hashHex = hashPassword(saltHex, password)
            val record = LocalAccountRecord(
                email = email,
                displayName = displayName,
                saltHex = saltHex,
                passwordHashHex = hashHex
            )
            store.saveLocalAccounts(existing + record)
            val account = UserAccount(
                email = email,
                displayName = displayName,
                uid = "local_${email.hashCode()}",
                isGoogleAccount = false,
                isCloudBacked = false,
                lastSyncedAt = System.currentTimeMillis()
            )
            store.saveActiveAccount(account)
            account
        }
    }

    suspend fun signInLocal(
        emailRaw: String,
        password: String
    ): Result<UserAccount> = withContext(Dispatchers.IO) {
        runCatching {
            val email = emailRaw.trim().lowercase()
            require(email.contains("@")) { "Enter a valid email address" }
            require(password.isNotEmpty()) { "Enter your password" }

            val record = store.loadLocalAccounts().firstOrNull { it.email.equals(email, ignoreCase = true) }
                ?: error("No account found for $email. Tap Create Account to get started.")
            if (!verifyPassword(record.saltHex, password, record.passwordHashHex)) {
                error("Incorrect password")
            }
            if (!record.passwordHashHex.startsWith(PBKDF2_PREFIX)) {
                val upgraded = record.copy(passwordHashHex = hashPassword(record.saltHex, password))
                val all = store.loadLocalAccounts().map {
                    if (it.email.equals(record.email, ignoreCase = true)) upgraded else it
                }
                store.saveLocalAccounts(all)
            }
            val account = UserAccount(
                email = record.email,
                displayName = record.displayName,
                uid = "local_${record.email.hashCode()}",
                isGoogleAccount = false,
                isCloudBacked = false,
                lastSyncedAt = System.currentTimeMillis()
            )
            store.saveActiveAccount(account)
            account
        }
    }

    fun signOut() {
        runCatching { googleSignInClient().signOut() }
        store.saveActiveAccount(null)
    }

    /**
     * Two-way sync of ALL user data.
     * - Always saves a per-email snapshot locally on device.
     * - When signed in with Google, also pulls, merges, and pushes `scold_sync.json`
     *   inside the user's private Google Drive `appDataFolder`.
     */
    suspend fun syncNow(
        account: UserAccount,
        localPayload: SyncPayload,
        preferSavedSettings: Boolean = false
    ): Result<Pair<UserAccount, SyncPayload>> = withContext(Dispatchers.IO) {
        runCatching {
            val savedLocalProfile = store.loadProfileSnapshot(account.email)
            var merged = if (savedLocalProfile != null) {
                mergePayloads(localPayload, savedLocalProfile, preferSecondSettings = preferSavedSettings)
            } else {
                localPayload
            }

            var updatedAccount = account
            if (account.isGoogleAccount) {
                val gAccount = getLastSignedInGoogleAccount()
                val targetAccount = gAccount?.account ?: Account(account.email, "com.google")
                val accessToken = try {
                    GoogleAuthUtil.getToken(context, targetAccount, "oauth2:$DRIVE_APPDATA_SCOPE")
                } catch (e: UserRecoverableAuthException) {
                    val intent = e.intent
                    if (intent != null) {
                        throw DrivePermissionRequiredException(intent)
                    }
                    null
                } catch (_: Exception) {
                    // Android OAuth client + SHA-1 not registered yet in Google Cloud Console;
                    // preserve local snapshot sync cleanly without failing account usage.
                    null
                }
                if (accessToken != null) {
                    val (fileId, remotePayload) = fetchDrivePayload(accessToken)
                    if (remotePayload != null) {
                        merged = mergePayloads(merged, remotePayload, preferSecondSettings = preferSavedSettings)
                    }
                    val stampedRemote = merged.copy(updatedAt = System.currentTimeMillis())
                    pushDrivePayload(accessToken, fileId, stampedRemote)
                    merged = stampedRemote
                    updatedAccount = updatedAccount.copy(isCloudBacked = true)
                } else {
                    updatedAccount = updatedAccount.copy(isCloudBacked = false)
                }
            }

            val stamped = merged.copy(updatedAt = System.currentTimeMillis())
            store.saveProfileSnapshot(account.email, stamped)
            val finalAccount = updatedAccount.copy(lastSyncedAt = stamped.updatedAt)
            store.saveActiveAccount(finalAccount)
            finalAccount to stamped
        }
    }

    private fun fetchDrivePayload(accessToken: String): Pair<String?, SyncPayload?> {
        val listUrl = "https://www.googleapis.com/drive/v3/files?spaces=appDataFolder&q=name%3D%27$SYNC_FILE_NAME%27&fields=files(id,name,modifiedTime)&pageSize=1"
        val listReq = Request.Builder()
            .url(listUrl)
            .header("Authorization", "Bearer $accessToken")
            .build()
        val fileId = clientProvider().newCall(listReq).execute().use { resp ->
            if (!resp.isSuccessful) {
                if (resp.code == 401) {
                    GoogleAuthUtil.clearToken(context, accessToken)
                }
                error("Google Drive sync pull failed (HTTP ${resp.code})")
            }
            val root = JSONObject(resp.body.string())
            val files = root.optJSONArray("files")
            if (files != null && files.length() > 0) files.optJSONObject(0)?.optString("id")?.takeIf { it.isNotBlank() }
            else null
        } ?: return null to null

        val downloadUrl = "https://www.googleapis.com/drive/v3/files/$fileId?alt=media"
        val dlReq = Request.Builder()
            .url(downloadUrl)
            .header("Authorization", "Bearer $accessToken")
            .build()
        val payload = clientProvider().newCall(dlReq).execute().use { resp ->
            if (resp.code == 404) return@use null
            if (!resp.isSuccessful) error("Google Drive download failed (HTTP ${resp.code})")
            val text = resp.body.string()
            gson.fromJson(text, SyncPayload::class.java)?.let(::sanitizePayload)
        }
        return fileId to payload
    }

    private fun pushDrivePayload(accessToken: String, existingFileId: String?, payload: SyncPayload) {
        val serialized = gson.toJson(payload)
        if (existingFileId != null) {
            val updateUrl = "https://www.googleapis.com/upload/drive/v3/files/$existingFileId?uploadType=media"
            val req = Request.Builder()
                .url(updateUrl)
                .header("Authorization", "Bearer $accessToken")
                .patch(serialized.toRequestBody(jsonMedia))
                .build()
            clientProvider().newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    if (resp.code == 401) GoogleAuthUtil.clearToken(context, accessToken)
                    error("Google Drive sync upload failed (HTTP ${resp.code})")
                }
            }
        } else {
            val metaJson = JSONObject()
                .put("name", SYNC_FILE_NAME)
                .put("parents", org.json.JSONArray().put("appDataFolder"))
                .put("mimeType", "application/json")
                .toString()
            val body = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addPart(metaJson.toRequestBody(jsonMedia))
                .addPart(serialized.toRequestBody(jsonMedia))
                .build()
            val req = Request.Builder()
                .url("https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart")
                .header("Authorization", "Bearer $accessToken")
                .post(body)
                .build()
            clientProvider().newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    if (resp.code == 401) GoogleAuthUtil.clearToken(context, accessToken)
                    error("Google Drive sync create failed (HTTP ${resp.code})")
                }
            }
        }
    }

    @Suppress("USELESS_ELVIS")
    private fun sanitizePayload(raw: SyncPayload): SyncPayload = raw.copy(
        myList = raw.myList ?: emptyList(),
        continueWatching = raw.continueWatching ?: emptyList(),
        recentSearches = raw.recentSearches ?: emptyList(),
        settings = raw.settings ?: ScoldSettings(),
        repos = raw.repos ?: emptyList(),
        mediaSources = raw.mediaSources ?: emptyMap(),
        sourceRecords = raw.sourceRecords ?: emptyMap(),
        installedPlugins = raw.installedPlugins ?: emptyList()
    )

    private fun mergePayloads(
        aRaw: SyncPayload,
        bRaw: SyncPayload,
        preferSecondSettings: Boolean = false
    ): SyncPayload {
        val a = sanitizePayload(aRaw)
        val b = sanitizePayload(bRaw)

        val mergedList = (a.myList + b.myList)
            .distinctBy { it.id }

        val mergedCw = (a.continueWatching + b.continueWatching)
            .groupBy { it.id }
            .map { (_, items) -> items.maxBy { it.updatedAt } }
            .sortedByDescending { it.updatedAt }
            .take(80)

        val mergedSearches = when {
            a.recentSearchesUpdatedAt > b.recentSearchesUpdatedAt -> a.recentSearches.distinctBy { it.lowercase() }.take(20)
            b.recentSearchesUpdatedAt > a.recentSearchesUpdatedAt -> b.recentSearches.distinctBy { it.lowercase() }.take(20)
            else -> (a.recentSearches + b.recentSearches).distinctBy { it.lowercase() }.take(20)
        }

        val mergedRepos = (a.repos + b.repos)
            .groupBy { it.url.trimEnd('/').lowercase() }
            .map { (_, entries) -> entries.maxBy { it.lastSyncedAt } }

        val mergedMediaSources = buildMap {
            putAll(b.mediaSources)
            putAll(a.mediaSources)
        }

        val mergedSourceRecords = (a.sourceRecords.entries + b.sourceRecords.entries)
            .groupBy({ it.key }, { it.value })
            .mapValues { (_, list) -> list.maxBy { it.updatedAt } }

        val mergedPlugins = (a.installedPlugins + b.installedPlugins)
            .groupBy { it.uniqueId }
            .map { (_, entries) -> entries.maxBy { it.version } }

        val aSettingsTs = if (a.settingsUpdatedAt > 0L) a.settingsUpdatedAt else a.updatedAt
        val bSettingsTs = if (b.settingsUpdatedAt > 0L) b.settingsUpdatedAt else b.updatedAt
        val useBSettings = when {
            preferSecondSettings && b.settingsUpdatedAt > 0L -> true
            preferSecondSettings && b.updatedAt > 0L -> true
            else -> bSettingsTs > aSettingsTs
        }
        val newestSettings = if (useBSettings) b.settings else a.settings
        val newestSettingsTs = maxOf(aSettingsTs, bSettingsTs)

        return SyncPayload(
            myList = mergedList,
            continueWatching = mergedCw,
            recentSearches = mergedSearches,
            settings = newestSettings,
            repos = mergedRepos,
            mediaSources = mergedMediaSources,
            sourceRecords = mergedSourceRecords,
            installedPlugins = mergedPlugins,
            settingsUpdatedAt = newestSettingsTs,
            recentSearchesUpdatedAt = maxOf(a.recentSearchesUpdatedAt, b.recentSearchesUpdatedAt),
            updatedAt = maxOf(a.updatedAt, b.updatedAt)
        )
    }

    private fun hashPassword(saltHex: String, password: String): String {
        val saltBytes = saltHex.hexToBytes()
        val spec = javax.crypto.spec.PBEKeySpec(
            password.toCharArray(),
            saltBytes,
            PBKDF2_ITERATIONS,
            PBKDF2_KEY_BITS
        )
        return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val derived = javax.crypto.SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .encoded
            "$PBKDF2_PREFIX${derived.toHex()}"
        } else {
            val derived = javax.crypto.SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA1")
                .generateSecret(spec)
                .encoded
            "$PBKDF2_SHA1_PREFIX${derived.toHex()}"
        }
    }

    private fun verifyPassword(saltHex: String, password: String, storedHash: String): Boolean {
        val expectedHex = when {
            storedHash.startsWith(PBKDF2_PREFIX) -> {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    val spec = javax.crypto.spec.PBEKeySpec(
                        password.toCharArray(), saltHex.hexToBytes(), PBKDF2_ITERATIONS, PBKDF2_KEY_BITS
                    )
                    val derived = javax.crypto.SecretKeyFactory
                        .getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
                    "$PBKDF2_PREFIX${derived.toHex()}"
                } else return false
            }
            storedHash.startsWith(PBKDF2_SHA1_PREFIX) -> {
                val spec = javax.crypto.spec.PBEKeySpec(
                    password.toCharArray(), saltHex.hexToBytes(), PBKDF2_ITERATIONS, PBKDF2_KEY_BITS
                )
                val derived = javax.crypto.SecretKeyFactory
                    .getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded
                "$PBKDF2_SHA1_PREFIX${derived.toHex()}"
            }
            else -> {
                val md = MessageDigest.getInstance("SHA-256")
                md.update(saltHex.toByteArray())
                md.update(password.toByteArray())
                md.digest().toHex()
            }
        }
        return MessageDigest.isEqual(
            expectedHex.toByteArray(Charsets.UTF_8),
            storedHash.toByteArray(Charsets.UTF_8)
        )
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun String.hexToBytes(): ByteArray {
        val clean = trim()
        if (clean.length % 2 != 0) return clean.toByteArray(Charsets.UTF_8)
        return runCatching {
            ByteArray(clean.length / 2) { i ->
                clean.substring(i * 2, i * 2 + 2).toInt(16).toByte()
            }
        }.getOrElse { clean.toByteArray(Charsets.UTF_8) }
    }

    companion object {
        const val DRIVE_APPDATA_SCOPE = "https://www.googleapis.com/auth/drive.appdata"
        private const val SYNC_FILE_NAME = "scold_sync.json"
        private const val PBKDF2_ITERATIONS = 100_000
        private const val PBKDF2_KEY_BITS = 256
        private const val PBKDF2_PREFIX = "pbkdf2_100k$"
        private const val PBKDF2_SHA1_PREFIX = "pbkdf2_sha1_100k$"
    }
}
