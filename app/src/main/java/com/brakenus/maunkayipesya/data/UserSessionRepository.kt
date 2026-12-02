package com.brakenus.maunkayipesya.data

import android.content.Context

data class UserProfile(
    val fullName: String,
    val email: String,
    val role: String
)

/**
 * Cihaz içi kalıcı kullanıcı oturumu yönetimi.
 * Giriş yapan kullanıcıyı hatırlar; çıkış yapıldığında oturumu temizler.
 */
class UserSessionRepository(context: Context) {
    private val prefs = context.getSharedPreferences("maun_user_session", Context.MODE_PRIVATE)

    fun getCurrentUser(): UserProfile? {
        val isLoggedIn = prefs.getBoolean(KEY_LOGGED_IN, false)
        if (!isLoggedIn) return null
        val name = prefs.getString(KEY_NAME, null) ?: return null
        val email = prefs.getString(KEY_EMAIL, null) ?: return null
        val role = prefs.getString(KEY_ROLE, "MAUN Öğrencisi") ?: "MAUN Öğrencisi"
        return UserProfile(fullName = name, email = email, role = role)
    }

    fun registerAndLogin(fullName: String, email: String, password: String, role: String): UserProfile {
        val cleanEmail = email.trim().lowercase()
        val cleanName = fullName.trim()
        prefs.edit()
            .putBoolean(KEY_LOGGED_IN, true)
            .putString(KEY_NAME, cleanName)
            .putString(KEY_EMAIL, cleanEmail)
            .putString(KEY_PASSWORD, password)
            .putString(KEY_ROLE, role)
            .apply()
        return UserProfile(fullName = cleanName, email = cleanEmail, role = role)
    }

    fun login(email: String, password: String): Result<UserProfile> {
        val cleanEmail = email.trim().lowercase()
        val savedEmail = prefs.getString(KEY_EMAIL, null)
        val savedPassword = prefs.getString(KEY_PASSWORD, null)
        val savedName = prefs.getString(KEY_NAME, null)
        val savedRole = prefs.getString(KEY_ROLE, "MAUN Öğrencisi") ?: "MAUN Öğrencisi"

        if (savedEmail != null && savedEmail == cleanEmail) {
            return if (savedPassword == password) {
                prefs.edit().putBoolean(KEY_LOGGED_IN, true).apply()
                Result.success(
                    UserProfile(
                        fullName = savedName ?: deriveNameFromEmail(cleanEmail),
                        email = cleanEmail,
                        role = savedRole
                    )
                )
            } else {
                Result.failure(IllegalArgumentException("Şifre hatalı. Lütfen tekrar deneyin."))
            }
        }

        // İlk kez giriş yapan kullanıcı için yerel oturum açılır
        val derivedName = deriveNameFromEmail(cleanEmail)
        val profile = registerAndLogin(
            fullName = derivedName,
            email = cleanEmail,
            password = password,
            role = "MAUN Öğrencisi"
        )
        return Result.success(profile)
    }

    fun logout() {
        prefs.edit().putBoolean(KEY_LOGGED_IN, false).apply()
    }

    private fun deriveNameFromEmail(email: String): String {
        val prefix = email.substringBefore("@")
            .replace(".", " ")
            .replace("_", " ")
            .trim()
        if (prefix.isEmpty()) return "MAUN Kullanıcısı"
        return prefix.split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { part ->
                part.replaceFirstChar { it.uppercase() }
            }
    }

    private companion object {
        const val KEY_LOGGED_IN = "is_logged_in"
        const val KEY_NAME = "user_name"
        const val KEY_EMAIL = "user_email"
        const val KEY_PASSWORD = "user_password"
        const val KEY_ROLE = "user_role"
    }
}
