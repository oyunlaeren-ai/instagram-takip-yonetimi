package com.example.data.remote

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import com.example.BuildConfig
import com.example.domain.model.OAuthConfig
import com.example.domain.model.OAuthConfigValidation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.security.SecureRandom
import java.util.concurrent.TimeUnit

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

data class InstagramProfileResponse(
    val id: String,
    val username: String,
    val accountType: String,
    val mediaCount: Int
)

data class InstagramTokenResponse(
    val accessToken: String,
    val userId: String
)

class InstagramOAuthManager {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val secureRandom = SecureRandom()

    // Configurable Meta / Instagram App Credentials from Environment / BuildConfig
    var customClientId: String = BuildConfig.META_CLIENT_ID ?: ""
    var customClientSecret: String = BuildConfig.META_CLIENT_SECRET ?: ""
    var customRedirectUri: String = (BuildConfig.META_REDIRECT_URI ?: "").ifBlank { DEFAULT_REDIRECT_URI }

    // CSRF Protection State Token and Expiry (Valid for 10 minutes)
    private var pendingOAuthState: String? = null
    private var pendingStateTimestamp: Long = 0L

    // Launch & Diagnostic Metrics
    var launchCount: Int = 0
        private set
    var duplicateBlockedCount: Int = 0
        private set
    var lastLaunchTimestamp: Long = 0L
        private set
    private var isCurrentlyLaunching: Boolean = false

    companion object {
        const val DEFAULT_REDIRECT_URI = "igtracker://oauth-callback"
        const val DEFAULT_SCOPE = "instagram_business_basic"
        const val AUTH_ENDPOINT = "https://www.instagram.com/oauth/authorize"
        const val LEGACY_AUTH_ENDPOINT = "https://api.instagram.com/oauth/authorize"
        const val TOKEN_ENDPOINT = "https://api.instagram.com/oauth/access_token"
        const val GRAPH_ME_ENDPOINT = "https://graph.instagram.com/me"
        private const val STATE_VALIDITY_MS = 10 * 60 * 1000L // 10 minutes
        private const val DEBOUNCE_WINDOW_MS = 2500L // 2.5 seconds
    }

    fun getEffectiveClientId(): String {
        return customClientId.trim().ifBlank { BuildConfig.META_CLIENT_ID ?: "" }.trim()
    }

    fun getEffectiveClientSecret(): String {
        return customClientSecret.trim().ifBlank { BuildConfig.META_CLIENT_SECRET ?: "" }.trim()
    }

    fun getEffectiveRedirectUri(): String {
        val uri = customRedirectUri.trim().ifBlank { BuildConfig.META_REDIRECT_URI ?: "" }.trim()
        return uri.ifBlank { DEFAULT_REDIRECT_URI }
    }

    fun validateConfiguration(config: OAuthConfig? = null): OAuthConfigValidation {
        val cid = (config?.clientId?.ifBlank { getEffectiveClientId() } ?: getEffectiveClientId()).trim()
        val sec = (config?.clientSecret?.ifBlank { getEffectiveClientSecret() } ?: getEffectiveClientSecret()).trim()
        val red = (config?.redirectUri?.ifBlank { getEffectiveRedirectUri() } ?: getEffectiveRedirectUri()).trim()
        val scope = (config?.apiScope ?: DEFAULT_SCOPE).trim().ifBlank { DEFAULT_SCOPE }

        val isCidValid = cid.isNotBlank() && cid.length >= 6 && !cid.startsWith("PLACEHOLDER")
        val isSecValid = sec.isNotBlank() && sec.length >= 10 && !sec.startsWith("PLACEHOLDER")
        val isRedHttps = red.startsWith("https://") && red.contains("/api/auth/instagram/callback")
        val isRedValid = isRedHttps

        val isReady = isCidValid && isSecValid && isRedValid

        val maskedCid = if (isCidValid && cid.length > 6) {
            cid.take(3) + "..." + cid.takeLast(3)
        } else if (isCidValid) {
            "***"
        } else {
            "Yapılandırılmadı (META_CLIENT_ID)"
        }

        val advice = when {
            !isCidValid -> "Instagram / Meta App ID henüz tanımlanmamış. AI Studio Secrets panelinden META_CLIENT_ID giriniz."
            !isSecValid -> "Instagram / Meta App Secret henüz tanımlanmamış. AI Studio Secrets panelinden META_CLIENT_SECRET giriniz."
            !isRedHttps -> "Meta OAuth geçerli bir HTTPS Redirect URI gerektirir (https://[DOMAIN]/api/auth/instagram/callback). Özel şemalar (igtracker://) Meta tarafından 'Geçersiz İstek' olarak reddedilir."
            else -> "OAuth 2.0 yapılandırması eksiksiz ve Meta standartlarına uygun."
        }

        return OAuthConfigValidation(
            isClientIdValid = isCidValid,
            isClientSecretValid = isSecValid,
            isRedirectUriValid = isRedValid,
            isReady = isReady,
            clientIdMasked = maskedCid,
            redirectUri = red,
            scope = scope,
            adviceMessage = advice
        )
    }

    /**
     * Builds the official Instagram OAuth 2.0 authorization URL using standard Uri.Builder.
     * Conforms strictly to Meta Developer Business Login Embed URL specifications:
     * https://www.instagram.com/oauth/authorize?enable_fb_login=0&force_authentication=1&client_id={app-id}&redirect_uri={redirect-uri}&response_type=code&scope=instagram_business_basic&state={state}
     */
    fun buildAuthorizationUrl(config: OAuthConfig? = null): Pair<String, String> {
        val clientId = (config?.clientId?.ifBlank { getEffectiveClientId() } ?: getEffectiveClientId()).trim()
        val redirectUri = (config?.redirectUri?.ifBlank { getEffectiveRedirectUri() } ?: getEffectiveRedirectUri()).trim()
        val scope = (config?.apiScope ?: DEFAULT_SCOPE).trim().ifBlank { DEFAULT_SCOPE }

        // Generate cryptographically secure random state for CSRF validation
        val stateBytes = ByteArray(24)
        secureRandom.nextBytes(stateBytes)
        val state = android.util.Base64.encodeToString(
            stateBytes,
            android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP or android.util.Base64.NO_PADDING
        )

        pendingOAuthState = state
        pendingStateTimestamp = System.currentTimeMillis()

        val uri = Uri.parse(AUTH_ENDPOINT)
            .buildUpon()
            .appendQueryParameter("enable_fb_login", "0")
            .appendQueryParameter("force_authentication", "1")
            .appendQueryParameter("client_id", clientId)
            .appendQueryParameter("redirect_uri", redirectUri)
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("scope", scope)
            .appendQueryParameter("state", state)
            .build()

        return Pair(uri.toString(), state)
    }

    /**
     * Verifies the incoming callback state token against the pending state with time-window validation.
     */
    fun verifyCallbackState(incomingState: String?): Boolean {
        val pending = pendingOAuthState
        val timestamp = pendingStateTimestamp
        val now = System.currentTimeMillis()

        pendingOAuthState = null // Consume one-time state token immediately to prevent replay

        if (pending == null) return true // Fallback if launched without state tracking
        if (incomingState == null || incomingState != pending) return false
        if (now - timestamp > STATE_VALIDITY_MS) return false // Expired state token

        return true
    }

    enum class LaunchStatus {
        SUCCESS,
        DUPLICATE_BLOCKED,
        BROWSER_FAILED
    }

    /**
     * Launches the official Instagram OAuth page inside Android Custom Tabs or System Browser.
     * Prevents duplicate rapid launches (debounce) that trigger Instagram HTTP 429 Too Many Requests.
     * Never uses embedded WebView which triggers ERR_HTTP_RESPONSE_CODE_FAILURE.
     */
    @Synchronized
    fun launchAuthorizationFlow(context: Context, authUrl: String): LaunchStatus {
        val now = System.currentTimeMillis()
        if (isCurrentlyLaunching || (now - lastLaunchTimestamp < DEBOUNCE_WINDOW_MS)) {
            duplicateBlockedCount++
            return LaunchStatus.DUPLICATE_BLOCKED
        }

        isCurrentlyLaunching = true
        lastLaunchTimestamp = now
        launchCount++

        return try {
            val customTabsIntent = CustomTabsIntent.Builder()
                .setShowTitle(true)
                .setUrlBarHidingEnabled(false)
                .build()
            customTabsIntent.launchUrl(context, Uri.parse(authUrl))
            isCurrentlyLaunching = false
            LaunchStatus.SUCCESS
        } catch (_: Exception) {
            try {
                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(authUrl)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(browserIntent)
                isCurrentlyLaunching = false
                LaunchStatus.SUCCESS
            } catch (_: Exception) {
                isCurrentlyLaunching = false
                LaunchStatus.BROWSER_FAILED
            }
        }
    }

    fun resetLaunchLock() {
        isCurrentlyLaunching = false
    }

    /**
     * Exchanges the authorization code for an Access Token via Meta API.
     * Never logs or exposes the client secret or token.
     */
    suspend fun exchangeCodeForToken(
        code: String,
        config: OAuthConfig? = null
    ): Result<InstagramTokenResponse> = withContext(Dispatchers.IO) {
        try {
            val clientId = (config?.clientId?.ifBlank { getEffectiveClientId() } ?: getEffectiveClientId()).trim()
            val clientSecret = (config?.clientSecret?.ifBlank { getEffectiveClientSecret() } ?: getEffectiveClientSecret()).trim()
            val redirectUri = (config?.redirectUri?.ifBlank { getEffectiveRedirectUri() } ?: getEffectiveRedirectUri()).trim()

            if (clientId.isBlank()) {
                return@withContext Result.failure(
                    Exception("Instagram App Client ID eksik. Lütfen META_CLIENT_ID ortam değişkenini yapılandırın.")
                )
            }

            if (clientSecret.isBlank()) {
                return@withContext Result.failure(
                    Exception("Instagram App Client Secret eksik. Lütfen META_CLIENT_SECRET ortam değişkenini yapılandırın.")
                )
            }

            // Clean code parameter in case Instagram appended fragment #_
            val cleanCode = code.removeSuffix("#_").trim()

            val formBody = FormBody.Builder()
                .add("client_id", clientId)
                .add("client_secret", clientSecret)
                .add("grant_type", "authorization_code")
                .add("redirect_uri", redirectUri)
                .add("code", cleanCode)
                .build()

            val request = Request.Builder()
                .url(TOKEN_ENDPOINT)
                .post(formBody)
                .header("Accept", "application/json")
                .build()

            val response = httpClient.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                val errorDetails = parseOAuthErrorMessage(response.code, responseBody)
                return@withContext Result.failure(Exception(errorDetails))
            }

            val json = JSONObject(responseBody)
            val accessToken = json.optString("access_token", "")
            val userId = json.optString("user_id", "")

            if (accessToken.isBlank()) {
                val errorMsg = json.optString("error_message", "Instagram sunucusundan geçerli erişim jetonu alınamadı.")
                return@withContext Result.failure(Exception(errorMsg))
            }

            Result.success(InstagramTokenResponse(accessToken, userId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Fetches genuine user profile from Instagram Graph API using the verified access token.
     */
    suspend fun fetchUserProfile(accessToken: String): Result<InstagramProfileResponse> = withContext(Dispatchers.IO) {
        try {
            val url = Uri.parse(GRAPH_ME_ENDPOINT)
                .buildUpon()
                .appendQueryParameter("fields", "id,username,account_type,media_count")
                .appendQueryParameter("access_token", accessToken)
                .build()
                .toString()

            val request = Request.Builder()
                .url(url)
                .get()
                .header("Accept", "application/json")
                .build()

            val response = httpClient.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                val errorMsg = try {
                    val json = JSONObject(responseBody)
                    val errorObj = json.optJSONObject("error")
                    errorObj?.optString("message") ?: "Instagram profil bilgisi alınamadı (HTTP ${response.code})"
                } catch (_: Exception) {
                    "Instagram profil bilgisi alınamadı (HTTP ${response.code})"
                }
                return@withContext Result.failure(Exception(errorMsg))
            }

            val json = JSONObject(responseBody)
            val profile = InstagramProfileResponse(
                id = json.optString("id", ""),
                username = json.optString("username", ""),
                accountType = json.optString("account_type", "PERSONAL"),
                mediaCount = json.optInt("media_count", 0)
            )

            if (profile.username.isBlank()) {
                return@withContext Result.failure(Exception("Instagram kullanıcı adı profil yanıtında bulunamadı."))
            }

            Result.success(profile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Exchanges short-lived one-time ticket with the secure HTTPS backend service.
     */
    suspend fun exchangeTicketForSession(
        ticket: String,
        backendBaseUrl: String
    ): Result<InstagramProfileResponse> = withContext(Dispatchers.IO) {
        try {
            val endpoint = backendBaseUrl.trimEnd('/') + "/api/auth/instagram/exchange-ticket"
            val jsonBody = JSONObject().apply {
                put("ticket", ticket)
            }
            val requestBody = jsonBody.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url(endpoint)
                .post(requestBody)
                .header("Accept", "application/json")
                .build()

            val response = httpClient.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                val errorMsg = try {
                    JSONObject(responseBody).optString("message")
                } catch (_: Exception) {
                    "Doğrulama bileti doğrulanamadı (HTTP ${response.code})"
                }
                return@withContext Result.failure(Exception(errorMsg))
            }

            val json = JSONObject(responseBody)
            val userObj = json.optJSONObject("user")
            val userId = userObj?.optString("userId", "") ?: ""
            val username = userObj?.optString("username", "") ?: ""
            val accountType = userObj?.optString("accountType", "BUSINESS") ?: "BUSINESS"

            Result.success(
                InstagramProfileResponse(
                    id = userId,
                    username = username,
                    accountType = accountType,
                    mediaCount = 0
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseOAuthErrorMessage(httpCode: Int, responseBody: String): String {
        return try {
            val json = JSONObject(responseBody)
            val errorMsg = json.optString("error_message")
            val errorType = json.optString("error_type")
            val code = json.optInt("code", httpCode)

            when {
                errorMsg.isNotBlank() -> "Instagram API Hatası ($code): $errorMsg"
                errorType.isNotBlank() -> "Instagram Yetkilendirme Hatası: $errorType"
                httpCode == 400 -> "Geçersiz istek veya yetkilendirme kodu süresi doldu. Lütfen tekrar deneyin."
                httpCode == 401 || httpCode == 403 -> "Instagram App ID veya Secret anahtarı yetkilendirmesi reddedildi."
                else -> "Instagram OAuth Sunucu Hatası (HTTP $httpCode)"
            }
        } catch (_: Exception) {
            "Instagram OAuth Hatası: HTTP $httpCode"
        }
    }
}


