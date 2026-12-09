package com.brakenus.maunkayipesya.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.util.Locale
import java.util.UUID

data class UserProfile(
    val fullName: String,
    val email: String,
    val role: String
)

private data class StoredAccount(
    val fullName: String,
    val email: String,
    val role: String,
    val salt: String,
    val passwordHash: String
)

/**
 * Cihaz içi çoklu hesap destekli kalıcı kullanıcı oturumu yönetimi.
 * Parolalar düz metin yerine kullanıcıya özel tuz (salt) ile SHA-256 özeti olarak saklanır.
 */
class UserSessionRepository(context: Context) {
    private val prefs = context.getSharedPreferences("maun_user_session", Context.MODE_PRIVATE)
    private val trLocale = Locale.forLanguageTag("tr-TR")

    init {
        ensureSeedAndMigrateLegacyAccount()
    }

    fun getCurrentUser(): UserProfile? {
        val isLoggedIn = prefs.getBoolean(KEY_LOGGED_IN, false)
        if (!isLoggedIn) return null
        val name = prefs.getString(KEY_NAME, null) ?: return null
        val email = prefs.getString(KEY_EMAIL, null) ?: return null
        val role = prefs.getString(KEY_ROLE, "MAUN Öğrencisi") ?: "MAUN Öğrencisi"
        return UserProfile(fullName = name, email = email, role = role)
    }

    fun registerAndLogin(
        fullName: String,
        email: String,
        password: String,
        role: String
    ): Result<UserProfile> {
        val cleanEmail = email.trim().lowercase(trLocale)
        val cleanName = fullName.trim()
        if (cleanName.length < 3) {
            return Result.failure(IllegalArgumentException("Lütfen adınızı ve soyadınızı eksiksiz girin."))
        }
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Lütfen geçerli bir e-posta adresi girin."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Şifre en az 6 karakter olmalıdır."))
        }

        val accounts = loadAccounts().toMutableList()
        if (accounts.any { it.email.equals(cleanEmail, ignoreCase = true) }) {
            return Result.failure(
                IllegalArgumentException("Bu e-posta adresiyle kayıtlı bir hesap zaten var. Giriş yapabilirsiniz.")
            )
        }

        val salt = UUID.randomUUID().toString()
        val hash = hashPassword(password = password, salt = salt)
        accounts.add(
            StoredAccount(
                fullName = cleanName,
                email = cleanEmail,
                role = role,
                salt = salt,
                passwordHash = hash
            )
        )
        saveAccounts(accounts)

        val profile = UserProfile(fullName = cleanName, email = cleanEmail, role = role)
        saveActiveSession(profile)
        return Result.success(profile)
    }

    fun login(email: String, password: String): Result<UserProfile> {
        val cleanEmail = email.trim().lowercase(trLocale)
        val accounts = loadAccounts()
        val matchedAccount = accounts.firstOrNull { it.email.equals(cleanEmail, ignoreCase = true) }
            ?: return Result.failure(
                IllegalArgumentException("Bu e-posta ile kayıtlı hesap bulunamadı. Lütfen önce kayıt olun.")
            )

        val computedHash = hashPassword(password = password, salt = matchedAccount.salt)
        if (computedHash != matchedAccount.passwordHash) {
            return Result.failure(IllegalArgumentException("Şifre hatalı. Lütfen tekrar deneyin."))
        }

        val profile = UserProfile(
            fullName = matchedAccount.fullName,
            email = matchedAccount.email,
            role = matchedAccount.role
        )
        saveActiveSession(profile)
        return Result.success(profile)
    }

    fun logout() {
        prefs.edit().putBoolean(KEY_LOGGED_IN, false).apply()
    }

    private fun saveActiveSession(profile: UserProfile) {
        prefs.edit()
            .putBoolean(KEY_LOGGED_IN, true)
            .putString(KEY_NAME, profile.fullName)
            .putString(KEY_EMAIL, profile.email)
            .putString(KEY_ROLE, profile.role)
            .apply()
    }

    private fun ensureSeedAndMigrateLegacyAccount() {
        val accounts = loadAccounts().toMutableList()
        var changed = false

        // Eski sürümden kalan düz metin şifre varsa tuzlanmış SHA-256'ya taşı ve düz metni sil
        val legacyEmail = prefs.getString(KEY_EMAIL, null)?.trim()?.lowercase(trLocale)
        val legacyPassword = prefs.getString(KEY_LEGACY_PASSWORD, null)
        if (!legacyEmail.isNullOrBlank() && !legacyPassword.isNullOrBlank()) {
            if (accounts.none { it.email.equals(legacyEmail, ignoreCase = true) }) {
                val salt = UUID.randomUUID().toString()
                accounts.add(
                    StoredAccount(
                        fullName = prefs.getString(KEY_NAME, null) ?: deriveNameFromEmail(legacyEmail),
                        email = legacyEmail,
                        role = prefs.getString(KEY_ROLE, "MAUN Öğrencisi") ?: "MAUN Öğrencisi",
                        salt = salt,
                        passwordHash = hashPassword(legacyPassword, salt)
                    )
                )
                changed = true
            }
            prefs.edit().remove(KEY_LEGACY_PASSWORD).apply()
        }

        // Play Console inceleme hesabı ve örnek kampüs danışma hesabı
        val seededDefaults = listOf(
            Triple("Test Öğrenci", "test.ogrenci@alparslan.edu.tr", "MAUN Öğrencisi"),
            Triple("Merkezi Kütüphane Danışma", "danisma.kutuphane@alparslan.edu.tr", "Danışma / Güvenlik")
        )
        seededDefaults.forEach { (name, email, role) ->
            if (accounts.none { it.email.equals(email, ignoreCase = true) }) {
                val salt = UUID.randomUUID().toString()
                accounts.add(
                    StoredAccount(
                        fullName = name,
                        email = email,
                        role = role,
                        salt = salt,
                        passwordHash = hashPassword("Maun1234", salt)
                    )
                )
                changed = true
            }
        }

        if (changed) {
            saveAccounts(accounts)
        }
    }

    private fun loadAccounts(): List<StoredAccount> {
        val raw = prefs.getString(KEY_ACCOUNTS_JSON, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val email = obj.optString("email")
                    val salt = obj.optString("salt")
                    val hash = obj.optString("passwordHash")
                    if (email.isNotBlank() && salt.isNotBlank() && hash.isNotBlank()) {
                        add(
                            StoredAccount(
                                fullName = obj.optString("fullName", deriveNameFromEmail(email)),
                                email = email,
                                role = obj.optString("role", "MAUN Öğrencisi"),
                                salt = salt,
                                passwordHash = hash
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveAccounts(accounts: List<StoredAccount>) {
        val array = JSONArray()
        accounts.forEach { acc ->
            array.put(
                JSONObject().apply {
                    put("fullName", acc.fullName)
                    put("email", acc.email)
                    put("role", acc.role)
                    put("salt", acc.salt)
                    put("passwordHash", acc.passwordHash)
                }
            )
        }
        prefs.edit().putString(KEY_ACCOUNTS_JSON, array.toString()).apply()
    }

    private fun hashPassword(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("$salt:$password".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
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
                part.replaceFirstChar { it.titlecase(trLocale) }
            }
    }

    private companion object {
        const val KEY_LOGGED_IN = "is_logged_in"
        const val KEY_NAME = "user_name"
        const val KEY_EMAIL = "user_email"
        const val KEY_LEGACY_PASSWORD = "user_password"
        const val KEY_ROLE = "user_role"
        const val KEY_ACCOUNTS_JSON = "registered_accounts_v2"
    }
}
