package com.scold.app.data.sync

import com.google.gson.Gson
import com.scold.app.data.model.CloudSyncConfig
import com.scold.app.data.model.ContinueWatchingItem
import com.scold.app.data.model.LocalAccountRecord
import com.scold.app.data.model.MediaItem
import com.scold.app.data.model.ScoldSettings
import com.scold.app.data.model.SyncPayload
import com.scold.app.data.model.UserAccount
import com.scold.app.data.store.ScoldStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Handles Email Login and syncing of History (Continue Watching), My List,
 * Recent Searches, and Settings.
 *
 * Modes:
 * - **Cloud Sync (Firebase REST)**: When the user configures a Firebase Project ID +
 *   Web API Key, authenticates via Firebase Auth Email/Password REST API and syncs
 *   the JSON payload to Cloud Firestore (`users/{uid}/scold/sync`).
 * - **Local Profile Mode**: Works immediately offline/out-of-the-box with salted
 *   SHA-256 email accounts stored on device, keeping separate synced profiles per email
 *   plus JSON backup/restore.
 */
class AuthSyncManager(
    private val store: ScoldStore,
    private val clientProvider: () -> OkHttpClient
) {
    private val gson = Gson()
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    suspend fun signUp(
        emailRaw: String,
        password: String,
        displayNameRaw: String,
        cloudConfig: CloudSyncConfig
    ): Result<UserAccount> = withContext(Dispatchers.IO) {
        runCatching {
            val email = emailRaw.trim().lowercase()
            require(email.contains("@") && email.contains(".")) { "Enter a valid email address" }
            require(password.length >= 6) { "Password must be at least 6 characters" }
            val displayName = displayNameRaw.trim().ifBlank { email.substringBefore("@") }

            if (cloudConfig.isConfigured) {
                val url = "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=${cloudConfig.firebaseApiKey.trim()}"
                val payload = JSONObject()
                    .put("email", email)
                    .put("password", password)
                    .put("returnSecureToken", true)
                val body = postJson(url, payload.toString())
                val json = JSONObject(body)
                val account = UserAccount(
                    email = json.optString("email", email),
                    displayName = displayName,
                    uid = json.getString("localId"),
                    idToken = json.getString("idToken"),
                    refreshToken = json.optString("refreshToken", ""),
                    isCloudBacked = true,
                    lastSyncedAt = 0L
                )
                store.saveActiveAccount(account)
                account
            } else {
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
                    isCloudBacked = false,
                    lastSyncedAt = System.currentTimeMillis()
                )
                store.saveActiveAccount(account)
                account
            }
        }
    }

    suspend fun signIn(
        emailRaw: String,
        password: String,
        cloudConfig: CloudSyncConfig
    ): Result<UserAccount> = withContext(Dispatchers.IO) {
        runCatching {
            val email = emailRaw.trim().lowercase()
            require(email.contains("@")) { "Enter a valid email address" }
            require(password.isNotEmpty()) { "Enter your password" }

            if (cloudConfig.isConfigured) {
                val url = "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=${cloudConfig.firebaseApiKey.trim()}"
                val payload = JSONObject()
                    .put("email", email)
                    .put("password", password)
                    .put("returnSecureToken", true)
                val body = postJson(url, payload.toString())
                val json = JSONObject(body)
                val account = UserAccount(
                    email = json.optString("email", email),
                    displayName = json.optString("displayName").ifBlank { email.substringBefore("@") },
                    uid = json.getString("localId"),
                    idToken = json.getString("idToken"),
                    refreshToken = json.optString("refreshToken", ""),
                    isCloudBacked = true,
                    lastSyncedAt = 0L
                )
                store.saveActiveAccount(account)
                account
            } else {
                val record = store.loadLocalAccounts().firstOrNull { it.email.equals(email, ignoreCase = true) }
                    ?: error("No account found for $email. Tap Create Account to get started.")
                if (!verifyPassword(record.saltHex, password, record.passwordHashHex)) {
                    error("Incorrect password")
                }
                // Upgrade legacy single-pass SHA-256 hashes seamlessly on sign-in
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
                    isCloudBacked = false,
                    lastSyncedAt = System.currentTimeMillis()
                )
                store.saveActiveAccount(account)
                account
            }
        }
    }

    suspend fun sendPasswordReset(emailRaw: String, cloudConfig: CloudSyncConfig): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                require(cloudConfig.isConfigured) { "Password reset email requires Firebase Cloud Sync config" }
                val email = emailRaw.trim().lowercase()
                require(email.contains("@")) { "Enter your email first" }
                val url = "https://identitytoolkit.googleapis.com/v1/accounts:sendOobCode?key=${cloudConfig.firebaseApiKey.trim()}"
                val payload = JSONObject()
                    .put("requestType", "PASSWORD_RESET")
                    .put("email", email)
                postJson(url, payload.toString())
                Unit
            }
        }

    fun signOut() {
        store.saveActiveAccount(null)
    }

    /**
     * Two-way sync of ALL user data: History (Continue Watching), My List, Recent Searches,
     * Repositories, Saved Per-Title Sources & Preferences, Installed Plugin Metadata, and Settings.
     *
     * Always saves the merged snapshot locally for the signed-in email, and also pushes/pulls
     * from Firestore REST when `account.isCloudBacked && cloudConfig.isConfigured`.
     */
    suspend fun syncNow(
        account: UserAccount,
        localPayload: SyncPayload,
        cloudConfig: CloudSyncConfig,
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
            if (account.isCloudBacked && cloudConfig.isConfigured) {
                val refreshed = ensureFreshToken(account, cloudConfig)
                if (refreshed.idToken != account.idToken || refreshed.refreshToken != account.refreshToken) {
                    store.saveActiveAccount(refreshed)
                }
                updatedAccount = refreshed
                val remote = fetchCloudPayload(updatedAccount, cloudConfig)
                if (remote != null) {
                    merged = mergePayloads(merged, remote, preferSecondSettings = preferSavedSettings)
                }
                pushCloudPayload(updatedAccount, cloudConfig, merged)
            }

            val stamped = merged.copy(updatedAt = System.currentTimeMillis())
            store.saveProfileSnapshot(account.email, stamped)
            val finalAccount = updatedAccount.copy(lastSyncedAt = stamped.updatedAt)
            store.saveActiveAccount(finalAccount)
            finalAccount to stamped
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

        // Put current local (a) before saved/remote (b) so ties favor latest local state
        val mergedList = (a.myList + b.myList)
            .distinctBy { it.id }

        val mergedCw = (a.continueWatching + b.continueWatching)
            .groupBy { it.id }
            .map { (_, items) -> items.maxBy { it.updatedAt } }
            .sortedByDescending { it.updatedAt }
            .take(80)

        val mergedSearches = (a.recentSearches + b.recentSearches).distinct().take(20)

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
            settings = newestSettings.copy(cloudSyncConfig = a.settings.cloudSyncConfig),
            repos = mergedRepos,
            mediaSources = mergedMediaSources,
            sourceRecords = mergedSourceRecords,
            installedPlugins = mergedPlugins,
            settingsUpdatedAt = newestSettingsTs,
            updatedAt = maxOf(a.updatedAt, b.updatedAt)
        )
    }

    private fun ensureFreshToken(account: UserAccount, config: CloudSyncConfig): UserAccount {
        if (account.refreshToken.isBlank()) return account
        return runCatching {
            val url = "https://securetoken.googleapis.com/v1/token?key=${config.firebaseApiKey.trim()}"
            val body = JSONObject()
                .put("grant_type", "refresh_token")
                .put("refresh_token", account.refreshToken)
            val resp = JSONObject(postJson(url, body.toString()))
            account.copy(
                idToken = resp.getString("id_token"),
                refreshToken = resp.optString("refresh_token", account.refreshToken)
            )
        }.getOrDefault(account)
    }

    private fun firestoreDocUrl(account: UserAccount, config: CloudSyncConfig): String =
        "https://firestore.googleapis.com/v1/projects/${config.firebaseProjectId.trim()}/databases/(default)/documents/users/${account.uid}/scold/sync"

    private fun fetchCloudPayload(account: UserAccount, config: CloudSyncConfig): SyncPayload? {
        val req = Request.Builder()
            .url(firestoreDocUrl(account, config))
            .header("Authorization", "Bearer ${account.idToken}")
            .build()
        return clientProvider().newCall(req).execute().use { resp ->
            if (resp.code == 404) return@use null
            if (!resp.isSuccessful) error("Cloud sync pull failed (HTTP ${resp.code})")
            val root = JSONObject(resp.body.string())
            val fields = root.optJSONObject("fields") ?: return@use null
            val payloadJson = fields.optJSONObject("payload")?.optString("stringValue") ?: return@use null
            gson.fromJson(payloadJson, SyncPayload::class.java)?.let(::sanitizePayload)
        }
    }

    private fun pushCloudPayload(account: UserAccount, config: CloudSyncConfig, payload: SyncPayload) {
        val serialized = gson.toJson(payload.copy(settings = payload.settings.copy(cloudSyncConfig = CloudSyncConfig())))
        val docBody = JSONObject().put(
            "fields",
            JSONObject()
                .put("payload", JSONObject().put("stringValue", serialized))
                .put("updatedAt", JSONObject().put("integerValue", payload.updatedAt.toString()))
                .put("email", JSONObject().put("stringValue", account.email))
        )
        val req = Request.Builder()
            .url(firestoreDocUrl(account, config))
            .header("Authorization", "Bearer ${account.idToken}")
            .patch(docBody.toString().toRequestBody(jsonMedia))
            .build()
        clientProvider().newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) error("Cloud sync push failed (HTTP ${resp.code})")
        }
    }

    private fun postJson(url: String, jsonBody: String): String {
        val req = Request.Builder()
            .url(url)
            .post(jsonBody.toRequestBody(jsonMedia))
            .build()
        clientProvider().newCall(req).execute().use { resp ->
            val text = resp.body.string()
            if (!resp.isSuccessful) {
                val msg = runCatching {
                    JSONObject(text).optJSONObject("error")?.optString("message")
                }.getOrNull()?.replace("_", " ")
                error(msg?.ifBlank { null } ?: "HTTP ${resp.code}")
            }
            return text
        }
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
        private const val PBKDF2_ITERATIONS = 100_000
        private const val PBKDF2_KEY_BITS = 256
        private const val PBKDF2_PREFIX = "pbkdf2_100k$"
        private const val PBKDF2_SHA1_PREFIX = "pbkdf2_sha1_100k$"
    }
}
