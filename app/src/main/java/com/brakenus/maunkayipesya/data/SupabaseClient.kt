package com.brakenus.maunkayipesya.data

import com.brakenus.maunkayipesya.model.ClaimStatus
import com.brakenus.maunkayipesya.model.ItemClaim
import com.brakenus.maunkayipesya.model.ItemStatus
import com.brakenus.maunkayipesya.model.LocationScope
import com.brakenus.maunkayipesya.model.LostItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.URLEncoder
import java.net.UnknownHostException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class SupabaseAuthSession(
    val userId: String,
    val email: String,
    val fullName: String,
    val role: String,
    val notificationsEnabled: Boolean,
    val accessToken: String,
    val refreshToken: String
)

class UnauthorizedException(message: String) : Exception(message)

/**
 * Supabase Auth, PostgreSQL (PostgREST), Storage (item-photos) ve Edge Function (push-notify)
 * uç noktalarıyla haberleşen hafif HTTPS istemcisi.
 * Yalnızca istemciye özel publishable anahtarı kullanır; tüm veri güvenliği Supabase RLS ile sağlanır.
 */
object SupabaseClient {
    const val BASE_URL = "https://igfgityamatqpyhpfocl.supabase.co"
    const val PUBLISHABLE_KEY = "sb_publishable_f1uO2z8I1MeDzkfb148xjQ_nDPBD-qI"
    private const val STORAGE_BUCKET = "item-photos"
    private const val TIMEOUT_MS = 15_000
    private const val UPLOAD_TIMEOUT_MS = 45_000

    private val trLocale = Locale.forLanguageTag("tr-TR")

    suspend fun signUp(
        fullName: String,
        email: String,
        password: String,
        role: String
    ): Result<SupabaseAuthSession> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().apply {
                put("email", email.trim().lowercase(trLocale))
                put("password", password)
                put(
                    "data",
                    JSONObject().apply {
                        put("full_name", fullName.trim())
                        put("role", role)
                    }
                )
            }
            val (code, body) = executeJsonRequest(
                method = "POST",
                url = "$BASE_URL/auth/v1/signup",
                accessToken = null,
                jsonBody = payload.toString()
            )
            if (code !in 200..299) {
                throw IllegalArgumentException(parseTurkishError(body, "Kayıt işlemi tamamlanamadı."))
            }
            val json = JSONObject(body)
            val accessToken = json.optString("access_token")
            val refreshToken = json.optString("refresh_token")
            val userObj = json.optJSONObject("user")
            val uid = userObj?.optString("id").orEmpty()
            if (accessToken.isBlank() || uid.isBlank()) {
                throw IllegalStateException(
                    "Hesap oluşturuldu ancak anlık oturum alınamadı. Lütfen e-posta ve şifrenizle giriş yapmayı deneyin."
                )
            }
            val cleanEmail = userObj?.optString("email")?.ifBlank { email.trim().lowercase(trLocale) }
                ?: email.trim().lowercase(trLocale)
            val profile = fetchOrUpsertProfile(
                accessToken = accessToken,
                uid = uid,
                email = cleanEmail,
                fallbackName = fullName.trim(),
                fallbackRole = role
            )
            SupabaseAuthSession(
                userId = uid,
                email = profile.email,
                fullName = profile.fullName,
                role = profile.role,
                notificationsEnabled = profile.notificationsEnabled,
                accessToken = accessToken,
                refreshToken = refreshToken
            )
        }.recoverCatching { throw mapNetworkException(it) }
    }

    suspend fun signIn(email: String, password: String): Result<SupabaseAuthSession> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = JSONObject().apply {
                    put("email", email.trim().lowercase(trLocale))
                    put("password", password)
                }
                val (code, body) = executeJsonRequest(
                    method = "POST",
                    url = "$BASE_URL/auth/v1/token?grant_type=password",
                    accessToken = null,
                    jsonBody = payload.toString()
                )
                if (code !in 200..299) {
                    throw IllegalArgumentException(parseTurkishError(body, "E-posta veya şifre hatalı."))
                }
                val json = JSONObject(body)
                val accessToken = json.optString("access_token")
                val refreshToken = json.optString("refresh_token")
                val userObj = json.optJSONObject("user")
                val uid = userObj?.optString("id").orEmpty()
                if (accessToken.isBlank() || uid.isBlank()) {
                    throw IllegalStateException("Giriş oturumu doğrulanamadı.")
                }
                val meta = userObj?.optJSONObject("user_metadata")
                val cleanEmail = userObj?.optString("email")?.ifBlank { email.trim().lowercase(trLocale) }
                    ?: email.trim().lowercase(trLocale)
                val metaName = meta?.optString("full_name").orEmpty().ifBlank { deriveNameFromEmail(cleanEmail) }
                val metaRole = meta?.optString("role").orEmpty().ifBlank { "MAUN Öğrencisi" }

                val profile = fetchOrUpsertProfile(
                    accessToken = accessToken,
                    uid = uid,
                    email = cleanEmail,
                    fallbackName = metaName,
                    fallbackRole = metaRole
                )
                SupabaseAuthSession(
                    userId = uid,
                    email = profile.email,
                    fullName = profile.fullName,
                    role = profile.role,
                    notificationsEnabled = profile.notificationsEnabled,
                    accessToken = accessToken,
                    refreshToken = refreshToken
                )
            }.recoverCatching { throw mapNetworkException(it) }
        }

    suspend fun refreshSession(refreshToken: String): Result<Pair<String, String>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = JSONObject().apply { put("refresh_token", refreshToken) }
                val (code, body) = executeJsonRequest(
                    method = "POST",
                    url = "$BASE_URL/auth/v1/token?grant_type=refresh_token",
                    accessToken = null,
                    jsonBody = payload.toString()
                )
                if (code !in 200..299) {
                    throw UnauthorizedException("Oturum süreniz doldu. Lütfen yeniden giriş yapın.")
                }
                val json = JSONObject(body)
                val newAccess = json.optString("access_token")
                val newRefresh = json.optString("refresh_token").ifBlank { refreshToken }
                if (newAccess.isBlank()) {
                    throw UnauthorizedException("Oturum yenilenemedi.")
                }
                newAccess to newRefresh
            }
        }

    suspend fun signOut(accessToken: String) = withContext(Dispatchers.IO) {
        runCatching {
            executeJsonRequest(
                method = "POST",
                url = "$BASE_URL/auth/v1/logout",
                accessToken = accessToken,
                jsonBody = "{}"
            )
        }
    }

    suspend fun updateProfileField(
        accessToken: String,
        userId: String,
        fields: JSONObject
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            fields.put("updated_at", nowIsoUtc())
            val (code, body) = executeJsonRequest(
                method = "PATCH",
                url = "$BASE_URL/rest/v1/profiles?id=eq.${encode(userId)}",
                accessToken = accessToken,
                jsonBody = fields.toString()
            )
            checkHttpCode(code, body, "Profil ayarı güncellenemedi.")
        }.recoverCatching { throw mapNetworkException(it) }
    }

    suspend fun fetchItems(accessToken: String): Result<List<LostItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val (code, body) = executeJsonRequest(
                method = "GET",
                url = "$BASE_URL/rest/v1/items?select=*&order=created_at.desc&limit=150",
                accessToken = accessToken
            )
            checkHttpCode(code, body, "İlanlar sunucudan çekilemedi.")
            val arr = JSONArray(body)
            buildList {
                for (i in 0 until arr.length()) {
                    add(arr.getJSONObject(i).toCloudLostItem())
                }
            }
        }.recoverCatching { throw mapNetworkException(it) }
    }

    suspend fun uploadItemPhoto(
        accessToken: String,
        userId: String,
        itemId: String,
        photoFile: File
    ): Result<Pair<String, String>> = withContext(Dispatchers.IO) {
        runCatching {
            val storagePath = "$userId/$itemId.jpg"
            val uploadUrl = "$BASE_URL/storage/v1/object/$STORAGE_BUCKET/$storagePath"
            val fileLength = photoFile.length()
            val conn = (URL(uploadUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = UPLOAD_TIMEOUT_MS
                readTimeout = UPLOAD_TIMEOUT_MS
                doOutput = true
                if (fileLength > 0L) {
                    setFixedLengthStreamingMode(fileLength)
                }
                setRequestProperty("apikey", PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Content-Type", "image/jpeg")
                setRequestProperty("x-upsert", "true")
            }
            try {
                photoFile.inputStream().use { input ->
                    conn.outputStream.use { output -> input.copyTo(output) }
                }
                val code = conn.responseCode
                val body = readResponseBody(conn)
                checkHttpCode(code, body, "Fotoğraf bulut depolamaya yüklenemedi.")
                val publicUrl = "$BASE_URL/storage/v1/object/public/$STORAGE_BUCKET/$storagePath"
                storagePath to publicUrl
            } finally {
                conn.disconnect()
            }
        }.recoverCatching { throw mapNetworkException(it) }
    }

    suspend fun deleteItemPhoto(accessToken: String, storagePath: String) = withContext(Dispatchers.IO) {
        if (storagePath.isBlank()) return@withContext
        runCatching {
            executeJsonRequest(
                method = "DELETE",
                url = "$BASE_URL/storage/v1/object/$STORAGE_BUCKET/$storagePath",
                accessToken = accessToken
            )
        }
    }

    suspend fun insertItem(accessToken: String, item: LostItem): Result<LostItem> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = JSONObject().apply {
                    put("id", item.id)
                    put("owner_id", item.ownerId)
                    put("owner_email", item.ownerEmail)
                    put("owner_name", item.ownerName)
                    put("title", item.title)
                    put("description", item.description)
                    put("category", item.category)
                    put("location_scope", item.locationScope.name)
                    put("location_detail", item.locationDetail)
                    put("status", item.status.name)
                    put("verification_question", item.verificationQuestion)
                    put("security_unit", item.securityUnit)
                    put("photo_url", item.photoUrl)
                    put("photo_storage_path", item.photoStoragePath)
                }
                val (code, body) = executeJsonRequest(
                    method = "POST",
                    url = "$BASE_URL/rest/v1/items",
                    accessToken = accessToken,
                    jsonBody = payload.toString(),
                    extraHeaders = mapOf("Prefer" to "return=representation")
                )
                checkHttpCode(code, body, "İlan veritabanına kaydedilemedi.")
                val arr = JSONArray(body)
                if (arr.length() > 0) arr.getJSONObject(0).toCloudLostItem() else item.copy(pendingSync = false)
            }.recoverCatching { throw mapNetworkException(it) }
        }

    suspend fun updateItemStatus(
        accessToken: String,
        itemId: String,
        newStatus: ItemStatus
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().apply { put("status", newStatus.name) }
            val (code, body) = executeJsonRequest(
                method = "PATCH",
                url = "$BASE_URL/rest/v1/items?id=eq.${encode(itemId)}",
                accessToken = accessToken,
                jsonBody = payload.toString()
            )
            checkHttpCode(code, body, "İlan durumu güncellenemedi.")
        }.recoverCatching { throw mapNetworkException(it) }
    }

    suspend fun updateItemPhoto(
        accessToken: String,
        itemId: String,
        photoUrl: String,
        photoStoragePath: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().apply {
                put("photo_url", photoUrl)
                put("photo_storage_path", photoStoragePath)
            }
            val (code, body) = executeJsonRequest(
                method = "PATCH",
                url = "$BASE_URL/rest/v1/items?id=eq.${encode(itemId)}",
                accessToken = accessToken,
                jsonBody = payload.toString()
            )
            checkHttpCode(code, body, "İlan fotoğrafı güncellenemedi.")
        }.recoverCatching { throw mapNetworkException(it) }
    }

    suspend fun deleteItem(accessToken: String, itemId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val (code, body) = executeJsonRequest(
                    method = "DELETE",
                    url = "$BASE_URL/rest/v1/items?id=eq.${encode(itemId)}",
                    accessToken = accessToken
                )
                checkHttpCode(code, body, "İlan silinemedi.")
            }.recoverCatching { throw mapNetworkException(it) }
        }

    suspend fun fetchClaims(accessToken: String): Result<List<ItemClaim>> = withContext(Dispatchers.IO) {
        runCatching {
            val (code, body) = executeJsonRequest(
                method = "GET",
                url = "$BASE_URL/rest/v1/claims?select=*&order=created_at.desc&limit=150",
                accessToken = accessToken
            )
            checkHttpCode(code, body, "Sahiplik talepleri çekilemedi.")
            val arr = JSONArray(body)
            buildList {
                for (i in 0 until arr.length()) {
                    add(arr.getJSONObject(i).toCloudClaim())
                }
            }
        }.recoverCatching { throw mapNetworkException(it) }
    }

    suspend fun insertClaim(accessToken: String, claim: ItemClaim): Result<ItemClaim> =
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = JSONObject().apply {
                    put("id", claim.id)
                    put("item_id", claim.itemId)
                    put("item_title", claim.itemTitle)
                    put("item_owner_id", claim.itemOwnerId)
                    put("claimant_id", claim.claimantId)
                    put("claimant_email", claim.claimantEmail)
                    put("claimant_name", claim.claimantName)
                    put("claimant_role", claim.claimantRole)
                    put("answer_text", claim.answerText)
                    put("contact_note", claim.contactNote)
                    put("status", claim.status.name)
                }
                val (code, body) = executeJsonRequest(
                    method = "POST",
                    url = "$BASE_URL/rest/v1/claims",
                    accessToken = accessToken,
                    jsonBody = payload.toString(),
                    extraHeaders = mapOf("Prefer" to "return=representation")
                )
                checkHttpCode(code, body, "Sahiplik talebi gönderilemedi.")
                val arr = JSONArray(body)
                if (arr.length() > 0) arr.getJSONObject(0).toCloudClaim() else claim
            }.recoverCatching { throw mapNetworkException(it) }
        }

    suspend fun updateClaimStatus(
        accessToken: String,
        claimId: String,
        itemId: String,
        newStatus: ClaimStatus
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().apply { put("status", newStatus.name) }
            val (code, body) = executeJsonRequest(
                method = "PATCH",
                url = "$BASE_URL/rest/v1/claims?id=eq.${encode(claimId)}",
                accessToken = accessToken,
                jsonBody = payload.toString()
            )
            checkHttpCode(code, body, "Talep durumu güncellenemedi.")

            // Bir talep onaylandıysa aynı ilandaki diğer bekleyen talepleri reddet
            if (newStatus == ClaimStatus.APPROVED) {
                val rejectPayload = JSONObject().apply { put("status", ClaimStatus.REJECTED.name) }
                executeJsonRequest(
                    method = "PATCH",
                    url = "$BASE_URL/rest/v1/claims?item_id=eq.${encode(itemId)}&id=neq.${encode(claimId)}&status=eq.PENDING",
                    accessToken = accessToken,
                    jsonBody = rejectPayload.toString()
                )
            }
        }.recoverCatching { throw mapNetworkException(it) }
    }

    suspend fun triggerPushNotification(
        accessToken: String,
        event: String,
        itemId: String? = null,
        claimId: String? = null
    ) = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().apply {
                put("event", event)
                if (!itemId.isNullOrBlank()) put("item_id", itemId)
                if (!claimId.isNullOrBlank()) put("claim_id", claimId)
            }
            executeJsonRequest(
                method = "POST",
                url = "$BASE_URL/functions/v1/push-notify",
                accessToken = accessToken,
                jsonBody = payload.toString()
            )
        }
    }

    private fun fetchOrUpsertProfile(
        accessToken: String,
        uid: String,
        email: String,
        fallbackName: String,
        fallbackRole: String
    ): UserProfile {
        val (code, body) = executeJsonRequest(
            method = "GET",
            url = "$BASE_URL/rest/v1/profiles?id=eq.${encode(uid)}&select=*",
            accessToken = accessToken
        )
        if (code in 200..299) {
            val arr = runCatching { JSONArray(body) }.getOrNull()
            if (arr != null && arr.length() > 0) {
                val row = arr.getJSONObject(0)
                return UserProfile(
                    uid = uid,
                    fullName = row.optString("full_name", fallbackName).ifBlank { fallbackName },
                    email = row.optString("email", email).ifBlank { email },
                    role = row.optString("role", fallbackRole).ifBlank { fallbackRole },
                    notificationsEnabled = row.optBoolean("notifications_enabled", true)
                )
            }
        }

        val upsertBody = JSONObject().apply {
            put("id", uid)
            put("email", email)
            put("full_name", fallbackName)
            put("role", fallbackRole)
            put("notifications_enabled", true)
        }
        executeJsonRequest(
            method = "POST",
            url = "$BASE_URL/rest/v1/profiles",
            accessToken = accessToken,
            jsonBody = upsertBody.toString(),
            extraHeaders = mapOf("Prefer" to "resolution=merge-duplicates")
        )
        return UserProfile(
            uid = uid,
            fullName = fallbackName,
            email = email,
            role = fallbackRole,
            notificationsEnabled = true
        )
    }

    private fun executeJsonRequest(
        method: String,
        url: String,
        accessToken: String?,
        jsonBody: String? = null,
        extraHeaders: Map<String, String> = emptyMap()
    ): Pair<Int, String> {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("apikey", PUBLISHABLE_KEY)
            setRequestProperty("Accept", "application/json")
            if (!accessToken.isNullOrBlank()) {
                setRequestProperty("Authorization", "Bearer $accessToken")
            }
            extraHeaders.forEach { (k, v) -> setRequestProperty(k, v) }
            if (jsonBody != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
        }
        return try {
            if (jsonBody != null) {
                conn.outputStream.use { out ->
                    out.write(jsonBody.toByteArray(Charsets.UTF_8))
                }
            }
            conn.responseCode to readResponseBody(conn)
        } finally {
            conn.disconnect()
        }
    }

    private fun readResponseBody(conn: HttpURLConnection): String {
        val stream = runCatching {
            if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
        }.getOrNull() ?: return ""
        return stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    private fun checkHttpCode(code: Int, body: String, fallbackMessage: String) {
        if (code == 401) {
            throw UnauthorizedException("Oturum süresi doldu.")
        }
        if (code !in 200..299) {
            throw IllegalStateException(parseTurkishError(body, fallbackMessage))
        }
    }

    private fun parseTurkishError(rawBody: String, fallback: String): String {
        val msg = runCatching {
            val obj = JSONObject(rawBody)
            obj.optString("msg")
                .ifBlank { obj.optString("error_description") }
                .ifBlank { obj.optString("message") }
                .ifBlank { obj.optString("error") }
        }.getOrDefault("")
        val lower = msg.lowercase(Locale.ROOT)
        return when {
            lower.contains("invalid login credentials") -> "E-posta adresi veya şifre hatalı."
            lower.contains("user already registered") || lower.contains("already been registered") ->
                "Bu e-posta adresiyle kayıtlı bir hesap zaten var. Giriş yapabilirsiniz."
            lower.contains("email not confirmed") -> "E-posta doğrulaması bekleniyor."
            lower.contains("password should be at least") -> "Şifre en az 6 karakter olmalıdır."
            lower.contains("claims_active_unique_idx") || lower.contains("duplicate key") ->
                "Bu ilan için zaten aktif bir sahiplik talebiniz bulunuyor."
            lower.contains("row-level security") -> "Bu işlem için yetkiniz bulunmuyor."
            msg.isNotBlank() -> msg
            else -> fallback
        }
    }

    private fun mapNetworkException(t: Throwable): Throwable = when (t) {
        is UnauthorizedException -> t
        is UnknownHostException, is SocketTimeoutException, is IOException ->
            IOException("Sunucuya ulaşılamıyor. İnternet bağlantınızı kontrol edip tekrar deneyin.", t)
        else -> t
    }

    private fun JSONObject.toCloudLostItem(): LostItem = LostItem(
        id = optString("id"),
        title = optString("title"),
        description = optString("description", ""),
        category = optString("category", "Diğer"),
        locationScope = runCatching {
            LocationScope.valueOf(optString("location_scope", LocationScope.ON_CAMPUS.name))
        }.getOrDefault(LocationScope.ON_CAMPUS),
        locationDetail = optString("location_detail", ""),
        status = runCatching {
            ItemStatus.valueOf(optString("status", ItemStatus.LOST.name))
        }.getOrDefault(ItemStatus.LOST),
        verificationQuestion = optString("verification_question", ""),
        securityUnit = optString("security_unit", ""),
        createdAt = formatIsoToTurkish(optString("created_at", "")),
        photoPath = "",
        photoUrl = optString("photo_url", ""),
        photoStoragePath = optString("photo_storage_path", ""),
        ownerId = optString("owner_id", ""),
        ownerEmail = optString("owner_email", ""),
        ownerName = optString("owner_name", ""),
        pendingSync = false
    )

    private fun JSONObject.toCloudClaim(): ItemClaim = ItemClaim(
        id = optString("id"),
        itemId = optString("item_id"),
        itemTitle = optString("item_title", ""),
        itemOwnerId = optString("item_owner_id", ""),
        claimantId = optString("claimant_id", ""),
        claimantEmail = optString("claimant_email", ""),
        claimantName = optString("claimant_name", "MAUN Kullanıcısı"),
        claimantRole = optString("claimant_role", "MAUN Öğrencisi"),
        answerText = optString("answer_text", ""),
        contactNote = optString("contact_note", ""),
        status = runCatching {
            ClaimStatus.valueOf(optString("status", ClaimStatus.PENDING.name))
        }.getOrDefault(ClaimStatus.PENDING),
        createdAt = formatIsoToTurkish(optString("created_at", ""))
    )

    private fun formatIsoToTurkish(raw: String): String {
        if (raw.isBlank()) return ""
        val trimmed = raw.trim()
        // Zaten dd.MM.yyyy formatındaysa olduğu gibi döndür
        if (!trimmed.contains("T")) return trimmed

        val cleaned = trimmed
            .replace(Regex("\\.\\d+"), "")
            .replace("Z", "+0000")
            .replace(Regex("([+-]\\d\\d):(\\d\\d)$"), "$1$2")

        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.US)
        val parsedDate = runCatching { parser.parse(cleaned) }.getOrNull() ?: return trimmed
        val formatter = SimpleDateFormat("dd.MM.yyyy, HH:mm", trLocale).apply {
            timeZone = TimeZone.getDefault()
        }
        return formatter.format(parsedDate)
    }

    private fun nowIsoUtc(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return fmt.format(Date())
    }

    private fun deriveNameFromEmail(email: String): String {
        val prefix = email.substringBefore("@").replace(".", " ").replace("_", " ").trim()
        if (prefix.isEmpty()) return "MAUN Kullanıcısı"
        return prefix.split(" ").filter { it.isNotBlank() }.joinToString(" ") { part ->
            part.replaceFirstChar { it.titlecase(trLocale) }
        }
    }

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")
}
