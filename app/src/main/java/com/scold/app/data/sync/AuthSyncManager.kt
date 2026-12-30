package com.scold.app.data.sync

import com.google.gson.Gson
import com.scold.app.data.model.CloudSyncConfig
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

/**
 * Handles Email/Password authentication and cloud-only sync via Firebase Auth + Cloud Firestore REST API.
 *
 * Google Sign-In and local offline account storage have been removed so email accounts
 * always store user data in the cloud once Firebase Project ID + Web API Key are configured
 * in Settings → Account & Sync.
 */
class AuthSyncManager(
    @Suppress("UNUSED_PARAMETER") private val context: android.content.Context,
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
            require(cloudConfig.isConfigured) {
                "Configure your Firebase Project ID & Web API Key in Cloud Sync Setup to create a cloud email account."
            }
            val displayName = displayNameRaw.trim().ifBlank { email.substringBefore("@") }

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
                isGoogleAccount = false,
                isCloudBacked = true,
                lastSyncedAt = 0L
            )
            store.saveActiveAccount(account)
            account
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
            require(cloudConfig.isConfigured) {
                "Configure your Firebase Project ID & Web API Key in Cloud Sync Setup to sign in with cloud sync."
            }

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
                isGoogleAccount = false,
                isCloudBacked = true,
                lastSyncedAt = 0L
            )
            store.saveActiveAccount(account)
            account
        }
    }

    fun signOut() {
        store.saveActiveAccount(null)
    }

    /**
     * Two-way cloud sync via Cloud Firestore (`users/{uid}/scold/sync`).
     */
    suspend fun syncNow(
        account: UserAccount,
        localPayload: SyncPayload,
        cloudConfig: CloudSyncConfig,
        preferSavedSettings: Boolean = false
    ): Result<Pair<UserAccount, SyncPayload>> = withContext(Dispatchers.IO) {
        runCatching {
            require(cloudConfig.isConfigured) {
                "Firebase Cloud Sync is not configured yet. Add your Project ID & Web API Key in Settings."
            }
            require(account.uid.isNotBlank()) { "Please sign in again with your cloud email account." }

            val activeAccount = ensureFreshToken(account, cloudConfig)
            val remotePayload = fetchFirestorePayload(activeAccount, cloudConfig)
            val merged = if (remotePayload != null) {
                mergePayloads(localPayload, remotePayload, preferSecondSettings = preferSavedSettings)
            } else {
                sanitizePayload(localPayload)
            }

            val stamped = merged.copy(updatedAt = System.currentTimeMillis())
            pushFirestorePayload(activeAccount, cloudConfig, stamped)
            val finalAccount = activeAccount.copy(
                isCloudBacked = true,
                isGoogleAccount = false,
                lastSyncedAt = stamped.updatedAt
            )
            store.saveActiveAccount(finalAccount)
            finalAccount to stamped
        }
    }

    private fun ensureFreshToken(account: UserAccount, config: CloudSyncConfig): UserAccount {
        if (account.refreshToken.isBlank() || config.firebaseApiKey.isBlank()) return account
        return runCatching {
            val url = "https://securetoken.googleapis.com/v1/token?key=${config.firebaseApiKey.trim()}"
            val reqBody = "grant_type=refresh_token&refresh_token=${account.refreshToken}"
                .toRequestBody("application/x-www-form-urlencoded".toMediaType())
            val req = Request.Builder().url(url).post(reqBody).build()
            clientProvider().newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use account
                val json = JSONObject(resp.body.string())
                val newIdToken = json.optString("id_token").ifBlank { account.idToken }
                val newRefresh = json.optString("refresh_token").ifBlank { account.refreshToken }
                account.copy(idToken = newIdToken, refreshToken = newRefresh)
            }
        }.getOrDefault(account)
    }

    private fun firestoreDocUrl(account: UserAccount, config: CloudSyncConfig): String =
        "https://firestore.googleapis.com/v1/projects/${config.firebaseProjectId.trim()}" +
            "/databases/(default)/documents/users/${account.uid}/scold/sync"

    private fun fetchFirestorePayload(account: UserAccount, config: CloudSyncConfig): SyncPayload? {
        val req = Request.Builder()
            .url(firestoreDocUrl(account, config))
            .header("Authorization", "Bearer ${account.idToken}")
            .build()
        return clientProvider().newCall(req).execute().use { resp ->
            if (resp.code == 404) return@use null
            if (!resp.isSuccessful) error("Cloud sync pull failed (HTTP ${resp.code})")
            val root = JSONObject(resp.body.string())
            val rawJson = root.optJSONObject("fields")
                ?.optJSONObject("payload")
                ?.optString("stringValue")
                ?.takeIf { it.isNotBlank() }
                ?: return@use null
            gson.fromJson(rawJson, SyncPayload::class.java)?.let(::sanitizePayload)
        }
    }

    private fun pushFirestorePayload(account: UserAccount, config: CloudSyncConfig, payload: SyncPayload) {
        val serialized = gson.toJson(payload)
        val body = JSONObject().put(
            "fields",
            JSONObject()
                .put("payload", JSONObject().put("stringValue", serialized))
                .put("updatedAt", JSONObject().put("integerValue", payload.updatedAt.toString()))
                .put("email", JSONObject().put("stringValue", account.email))
        ).toString()
        val req = Request.Builder()
            .url(firestoreDocUrl(account, config))
            .header("Authorization", "Bearer ${account.idToken}")
            .patch(body.toRequestBody(jsonMedia))
            .build()
        clientProvider().newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                error("Cloud sync upload failed (HTTP ${resp.code})")
            }
        }
    }

    private fun postJson(url: String, jsonBody: String): String {
        val req = Request.Builder()
            .url(url)
            .post(jsonBody.toRequestBody(jsonMedia))
            .build()
        clientProvider().newCall(req).execute().use { resp ->
            val body = resp.body.string()
            if (!resp.isSuccessful) {
                val msg = runCatching {
                    JSONObject(body).optJSONObject("error")?.optString("message")
                }.getOrNull()
                error(humanizeFirebaseError(msg) ?: "Authentication failed (HTTP ${resp.code})")
            }
            return body
        }
    }

    private fun humanizeFirebaseError(code: String?): String? = when {
        code.isNullOrBlank() -> null
        code.contains("EMAIL_EXISTS") -> "An account with this email already exists. Try Sign In."
        code.contains("EMAIL_NOT_FOUND") || code.contains("INVALID_LOGIN_CREDENTIALS") -> "Invalid email or password."
        code.contains("INVALID_PASSWORD") -> "Incorrect password."
        code.contains("INVALID_EMAIL") -> "Please enter a valid email address."
        code.contains("WEAK_PASSWORD") -> "Password should be at least 6 characters."
        code.contains("API_KEY_INVALID") -> "Firebase Web API Key is invalid. Check Cloud Sync Setup."
        else -> code.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }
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

        val mergedList = (a.myList + b.myList).distinctBy { it.id }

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
}
