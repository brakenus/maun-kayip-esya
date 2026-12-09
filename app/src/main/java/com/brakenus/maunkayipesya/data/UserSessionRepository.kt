package com.brakenus.maunkayipesya.data

import android.content.Context

data class UserProfile(
    val uid: String = "",
    val fullName: String,
    val email: String,
    val role: String,
    val notificationsEnabled: Boolean = true
)

/**
 * Supabase Auth ile entegre, çevrimdışı açılış destekli kullanıcı oturumu yönetimi.
 * Parola cihazda tutulmaz; yalnızca Supabase JWT erişim ve yenileme anahtarları saklanır.
 */
class UserSessionRepository(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("maun_user_session", Context.MODE_PRIVATE)

    init {
        // Eski sürümlerden kalma düz metin şifre veya yerel hesap verilerini güvenlik gereği temizle
        if (prefs.contains(KEY_LEGACY_PASSWORD)) {
            prefs.edit().remove(KEY_LEGACY_PASSWORD).apply()
        }
    }

    fun getCurrentUser(): UserProfile? {
        val isLoggedIn = prefs.getBoolean(KEY_LOGGED_IN, false)
        if (!isLoggedIn) return null
        val uid = prefs.getString(KEY_UID, null) ?: return null
        val accessToken = prefs.getString(KEY_ACCESS_TOKEN, null) ?: return null
        if (uid.isBlank() || accessToken.isBlank()) return null

        val name = prefs.getString(KEY_NAME, null) ?: return null
        val email = prefs.getString(KEY_EMAIL, null) ?: return null
        val role = prefs.getString(KEY_ROLE, "MAUN Öğrencisi") ?: "MAUN Öğrencisi"
        val notifEnabled = prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, true)
        return UserProfile(
            uid = uid,
            fullName = name,
            email = email,
            role = role,
            notificationsEnabled = notifEnabled
        )
    }

    fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)?.takeIf { it.isNotBlank() }

    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)?.takeIf { it.isNotBlank() }

    fun getSavedFcmToken(): String? = prefs.getString(KEY_FCM_TOKEN, null)?.takeIf { it.isNotBlank() }

    fun isNotificationsEnabled(): Boolean = prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, true)

    suspend fun registerAndLogin(
        fullName: String,
        email: String,
        password: String,
        role: String
    ): Result<UserProfile> {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim()
        if (cleanName.length < 3) {
            return Result.failure(IllegalArgumentException("Lütfen adınızı ve soyadınızı eksiksiz girin."))
        }
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Lütfen geçerli bir e-posta adresi girin."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Şifre en az 6 karakter olmalıdır."))
        }

        return SupabaseClient.signUp(
            fullName = cleanName,
            email = cleanEmail,
            password = password,
            role = role
        ).map { session ->
            saveSession(session)
            syncCachedFcmTokenIfPresent(session.accessToken, session.userId)
            session.toUserProfile()
        }
    }

    suspend fun login(email: String, password: String): Result<UserProfile> {
        return SupabaseClient.signIn(email = email, password = password).map { session ->
            saveSession(session)
            syncCachedFcmTokenIfPresent(session.accessToken, session.userId)
            session.toUserProfile()
        }
    }

    /**
     * Bir Supabase isteğini mevcut JWT ile çalıştırır; 401 (süre dolumu) alırsa refresh_token
     * ile oturumu sessizce yenileyip isteği bir kez daha dener.
     */
    suspend fun <T> withValidToken(block: suspend (accessToken: String) -> Result<T>): Result<T> {
        val currentToken = getAccessToken()
            ?: return Result.failure(UnauthorizedException("Oturum bulunamadı. Lütfen giriş yapın."))

        val firstAttempt = block(currentToken)
        if (firstAttempt.isSuccess) return firstAttempt

        val failure = firstAttempt.exceptionOrNull()
        if (failure is UnauthorizedException) {
            val refresh = getRefreshToken() ?: return firstAttempt
            val refreshed = SupabaseClient.refreshSession(refresh)
            if (refreshed.isSuccess) {
                val (newAccess, newRefresh) = refreshed.getOrThrow()
                prefs.edit()
                    .putString(KEY_ACCESS_TOKEN, newAccess)
                    .putString(KEY_REFRESH_TOKEN, newRefresh)
                    .apply()
                return block(newAccess)
            }
        }
        return firstAttempt
    }

    suspend fun updateNotificationsEnabled(enabled: Boolean): Result<UserProfile> {
        val user = getCurrentUser()
            ?: return Result.failure(UnauthorizedException("Oturum açık değil."))
        prefs.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled).apply()
        val updatedProfile = user.copy(notificationsEnabled = enabled)

        val fields = org.json.JSONObject().apply {
            put("notifications_enabled", enabled)
        }
        withValidToken { token ->
            SupabaseClient.updateProfileField(token, user.uid, fields)
        }
        return Result.success(updatedProfile)
    }

    suspend fun saveAndSyncFcmToken(fcmToken: String) {
        if (fcmToken.isBlank()) return
        prefs.edit().putString(KEY_FCM_TOKEN, fcmToken).apply()
        val user = getCurrentUser() ?: return
        val fields = org.json.JSONObject().apply { put("fcm_token", fcmToken) }
        withValidToken { token ->
            SupabaseClient.updateProfileField(token, user.uid, fields)
        }
    }

    suspend fun logout() {
        val token = getAccessToken()
        val uid = getCurrentUser()?.uid
        if (!token.isNullOrBlank() && !uid.isNullOrBlank()) {
            // Çıkış yaparken bu cihazın bildirim token'ını profil kaydından temizle
            val fields = org.json.JSONObject().apply { put("fcm_token", org.json.JSONObject.NULL) }
            runCatching { SupabaseClient.updateProfileField(token, uid, fields) }
            SupabaseClient.signOut(token)
        }
        prefs.edit()
            .putBoolean(KEY_LOGGED_IN, false)
            .remove(KEY_UID)
            .remove(KEY_ACCESS_TOKEN)
            .remove(KEY_REFRESH_TOKEN)
            .apply()
    }

    private suspend fun syncCachedFcmTokenIfPresent(accessToken: String, uid: String) {
        val token = getSavedFcmToken() ?: return
        val fields = org.json.JSONObject().apply { put("fcm_token", token) }
        runCatching { SupabaseClient.updateProfileField(accessToken, uid, fields) }
    }

    private fun saveSession(session: SupabaseAuthSession) {
        prefs.edit()
            .putBoolean(KEY_LOGGED_IN, true)
            .putString(KEY_UID, session.userId)
            .putString(KEY_NAME, session.fullName)
            .putString(KEY_EMAIL, session.email)
            .putString(KEY_ROLE, session.role)
            .putBoolean(KEY_NOTIFICATIONS_ENABLED, session.notificationsEnabled)
            .putString(KEY_ACCESS_TOKEN, session.accessToken)
            .putString(KEY_REFRESH_TOKEN, session.refreshToken)
            .apply()
    }

    private fun SupabaseAuthSession.toUserProfile(): UserProfile = UserProfile(
        uid = userId,
        fullName = fullName,
        email = email,
        role = role,
        notificationsEnabled = notificationsEnabled
    )

    private companion object {
        const val KEY_LOGGED_IN = "is_logged_in"
        const val KEY_UID = "user_uid"
        const val KEY_NAME = "user_name"
        const val KEY_EMAIL = "user_email"
        const val KEY_ROLE = "user_role"
        const val KEY_NOTIFICATIONS_ENABLED = "notifications_enabled"
        const val KEY_ACCESS_TOKEN = "supabase_access_token"
        const val KEY_REFRESH_TOKEN = "supabase_refresh_token"
        const val KEY_FCM_TOKEN = "fcm_device_token"
        const val KEY_LEGACY_PASSWORD = "user_password"
    }
}
