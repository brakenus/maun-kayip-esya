package com.brakenus.maunkayipesya.data

import android.content.Context
import com.brakenus.maunkayipesya.model.ClaimStatus
import com.brakenus.maunkayipesya.model.ItemClaim
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Sahiplik doğrulama talepleri (claims) için veri erişim sözleşmesi.
 */
interface ClaimRepository {
    fun getAllClaims(): List<ItemClaim>
    fun consumeLastError(): String?
    fun submitClaim(claim: ItemClaim): Result<List<ItemClaim>>
    fun updateClaimStatus(
        claimId: String,
        newStatus: ClaimStatus,
        reviewerEmail: String,
        itemOwnerEmail: String
    ): Result<List<ItemClaim>>

    fun removeClaimsForItem(itemId: String): Result<List<ItemClaim>>
}

/**
 * Cihaz içi atomik yazmalı ve bellek önbellekli yerel JSON sahiplik talepleri deposu.
 */
class LocalJsonClaimRepository(context: Context) : ClaimRepository {
    private val filesDir = context.applicationContext.filesDir
    private val storageFile = File(filesDir, "maun_item_claims.json")
    private val tempFile = File(filesDir, "maun_item_claims.json.tmp")
    private val corruptBackupFile = File(filesDir, "maun_item_claims.corrupt.bak")

    private var cachedClaims: List<ItemClaim>? = null
    private var lastErrorMessage: String? = null

    override fun consumeLastError(): String? {
        val msg = lastErrorMessage
        lastErrorMessage = null
        return msg
    }

    override fun getAllClaims(): List<ItemClaim> {
        cachedClaims?.let { return it }

        if (!storageFile.exists()) {
            val seed = defaultSampleClaims()
            saveClaimsAtomic(seed)
            cachedClaims = seed
            return seed
        }

        val parsed = runCatching {
            val raw = storageFile.readText(Charsets.UTF_8)
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    add(array.getJSONObject(i).toItemClaim())
                }
            }
        }

        return parsed.getOrElse {
            runCatching { storageFile.copyTo(corruptBackupFile, overwrite = true) }
            lastErrorMessage = "Sahiplik talepleri dosyasında bozulma tespit edildi; yedek alınıp varsayılan kayıtlar yüklendi."
            val seed = defaultSampleClaims()
            cachedClaims = seed
            seed
        }.also { loaded ->
            cachedClaims = loaded
        }
    }

    override fun submitClaim(claim: ItemClaim): Result<List<ItemClaim>> {
        val current = getAllClaims()
        val hasActiveClaim = current.any { existing ->
            existing.itemId == claim.itemId &&
                existing.claimantEmail.equals(claim.claimantEmail, ignoreCase = true) &&
                (existing.status == ClaimStatus.PENDING || existing.status == ClaimStatus.APPROVED)
        }
        if (hasActiveClaim) {
            return Result.failure(
                IllegalStateException("Bu ilan için zaten aktif bir sahiplik talebiniz bulunuyor.")
            )
        }

        val updated = listOf(claim) + current
        return saveClaimsAtomic(updated).map {
            cachedClaims = updated
            updated
        }
    }

    override fun updateClaimStatus(
        claimId: String,
        newStatus: ClaimStatus,
        reviewerEmail: String,
        itemOwnerEmail: String
    ): Result<List<ItemClaim>> {
        if (itemOwnerEmail.isNotBlank() && !itemOwnerEmail.equals(reviewerEmail, ignoreCase = true)) {
            return Result.failure(
                SecurityException("Sahiplik talebini yalnızca ilanın sahibi onaylayabilir veya reddedebilir.")
            )
        }
        val current = getAllClaims()
        val target = current.firstOrNull { it.id == claimId }
            ?: return Result.failure(IllegalArgumentException("Güncellenecek talep bulunamadı."))

        val updated = current.map { entry ->
            when {
                entry.id == claimId -> entry.copy(status = newStatus)
                // Aynı ilanda bir talep onaylandığında diğer bekleyen talepler otomatik reddedilir
                newStatus == ClaimStatus.APPROVED &&
                    entry.itemId == target.itemId &&
                    entry.status == ClaimStatus.PENDING -> entry.copy(status = ClaimStatus.REJECTED)
                else -> entry
            }
        }

        return saveClaimsAtomic(updated).map {
            cachedClaims = updated
            updated
        }
    }

    override fun removeClaimsForItem(itemId: String): Result<List<ItemClaim>> {
        val current = getAllClaims()
        val updated = current.filterNot { it.itemId == itemId }
        if (updated.size == current.size) {
            return Result.success(current)
        }
        return saveClaimsAtomic(updated).map {
            cachedClaims = updated
            updated
        }
    }

    private fun saveClaimsAtomic(claims: List<ItemClaim>): Result<Unit> = runCatching {
        val array = JSONArray()
        claims.forEach { array.put(it.toJson()) }
        tempFile.writeText(array.toString(), Charsets.UTF_8)
        if (!tempFile.renameTo(storageFile)) {
            tempFile.copyTo(storageFile, overwrite = true)
            tempFile.delete()
        }
    }.recoverCatching { cause ->
        runCatching { if (tempFile.exists()) tempFile.delete() }
        throw IllegalStateException("Sahiplik talebi cihaza kaydedilemedi.", cause)
    }

    private fun ItemClaim.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("itemId", itemId)
        put("itemTitle", itemTitle)
        put("claimantEmail", claimantEmail)
        put("claimantName", claimantName)
        put("claimantRole", claimantRole)
        put("answerText", answerText)
        put("contactNote", contactNote)
        put("isAnswerMatch", isAnswerMatch)
        put("status", status.name)
        put("createdAt", createdAt)
    }

    private fun JSONObject.toItemClaim(): ItemClaim = ItemClaim(
        id = optString("id"),
        itemId = optString("itemId"),
        itemTitle = optString("itemTitle"),
        claimantEmail = optString("claimantEmail"),
        claimantName = optString("claimantName", "MAUN Kullanıcısı"),
        claimantRole = optString("claimantRole", "MAUN Öğrencisi"),
        answerText = optString("answerText"),
        contactNote = optString("contactNote", ""),
        isAnswerMatch = optBoolean("isAnswerMatch", false),
        status = runCatching {
            ClaimStatus.valueOf(optString("status", ClaimStatus.PENDING.name))
        }.getOrDefault(ClaimStatus.PENDING),
        createdAt = optString("createdAt", "")
    )
}

fun defaultSampleClaims(): List<ItemClaim> = listOf(
    ItemClaim(
        id = "claim-sample-1",
        itemId = "2",
        itemTitle = "Beyaz Kablosuz Kulaklık",
        claimantEmail = "elif.yilmaz@alparslan.edu.tr",
        claimantName = "Elif Yılmaz",
        claimantRole = "MAUN Öğrencisi",
        answerText = "Yıldız",
        contactNote = "Öğrenci yemekhanesi giriş danışmasından 15:00 gibi teslim alabilirim.",
        isAnswerMatch = true,
        status = ClaimStatus.PENDING,
        createdAt = "Bugün, 13:15"
    )
)
