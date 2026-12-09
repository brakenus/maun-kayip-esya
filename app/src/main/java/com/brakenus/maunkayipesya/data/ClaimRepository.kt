package com.brakenus.maunkayipesya.data

import android.content.Context
import com.brakenus.maunkayipesya.model.ClaimStatus
import com.brakenus.maunkayipesya.model.ItemClaim
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Supabase `public.claims` tablosu ile senkronize çalışan, çevrimdışı okuma önbellekli
 * sahiplik talepleri deposu.
 */
class CloudSyncClaimRepository(
    context: Context,
    private val sessionRepository: UserSessionRepository
) {
    private val filesDir = context.applicationContext.filesDir
    private val cacheFile = File(filesDir, "maun_cloud_claims_cache.json")
    private val tempFile = File(filesDir, "maun_cloud_claims_cache.json.tmp")

    private var cachedClaims: List<ItemClaim>? = null

    fun getCachedClaims(): List<ItemClaim> {
        cachedClaims?.let { return it }
        if (!cacheFile.exists()) {
            cachedClaims = emptyList()
            return emptyList()
        }
        return runCatching {
            val arr = JSONArray(cacheFile.readText(Charsets.UTF_8))
            buildList {
                for (i in 0 until arr.length()) {
                    add(arr.getJSONObject(i).toCachedClaim())
                }
            }
        }.getOrDefault(emptyList()).also { cachedClaims = it }
    }

    suspend fun refreshClaims(): Result<List<ItemClaim>> = withContext(Dispatchers.IO) {
        val fetched = sessionRepository.withValidToken { token ->
            SupabaseClient.fetchClaims(token)
        }
        fetched.onSuccess { list ->
            saveAtomic(list)
            cachedClaims = list
        }
    }

    suspend fun submitClaim(claim: ItemClaim): Result<List<ItemClaim>> = withContext(Dispatchers.IO) {
        val inserted = sessionRepository.withValidToken { token ->
            SupabaseClient.insertClaim(token, claim)
        }
        inserted.map { saved ->
            val updated = listOf(saved) + getCachedClaims().filterNot { it.id == saved.id }
            saveAtomic(updated)
            cachedClaims = updated

            // İlan sahibine anlık FCM bildirimi tetikle
            sessionRepository.getAccessToken()?.let { token ->
                SupabaseClient.triggerPushNotification(
                    accessToken = token,
                    event = "new_claim",
                    claimId = saved.id
                )
            }
            updated
        }
    }

    suspend fun updateClaimStatus(
        claim: ItemClaim,
        newStatus: ClaimStatus
    ): Result<List<ItemClaim>> = withContext(Dispatchers.IO) {
        val updatedRemote = sessionRepository.withValidToken { token ->
            SupabaseClient.updateClaimStatus(
                accessToken = token,
                claimId = claim.id,
                itemId = claim.itemId,
                newStatus = newStatus
            )
        }
        updatedRemote.map {
            val updatedList = getCachedClaims().map { entry ->
                when {
                    entry.id == claim.id -> entry.copy(status = newStatus)
                    newStatus == ClaimStatus.APPROVED &&
                        entry.itemId == claim.itemId &&
                        entry.status == ClaimStatus.PENDING -> entry.copy(status = ClaimStatus.REJECTED)
                    else -> entry
                }
            }
            saveAtomic(updatedList)
            cachedClaims = updatedList

            // Talep sahibine Onaylandı / Reddedildi FCM bildirimi tetikle
            sessionRepository.getAccessToken()?.let { token ->
                SupabaseClient.triggerPushNotification(
                    accessToken = token,
                    event = "claim_status_changed",
                    claimId = claim.id
                )
            }
            updatedList
        }
    }

    fun removeLocalClaimsForItem(itemId: String): List<ItemClaim> {
        val updated = getCachedClaims().filterNot { it.itemId == itemId }
        saveAtomic(updated)
        cachedClaims = updated
        return updated
    }

    private fun saveAtomic(list: List<ItemClaim>) {
        runCatching {
            val arr = JSONArray()
            list.forEach { arr.put(it.toCacheJson()) }
            tempFile.writeText(arr.toString(), Charsets.UTF_8)
            if (!tempFile.renameTo(cacheFile)) {
                tempFile.copyTo(cacheFile, overwrite = true)
                tempFile.delete()
            }
        }.onFailure {
            runCatching { if (tempFile.exists()) tempFile.delete() }
        }
    }

    private fun ItemClaim.toCacheJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("itemId", itemId)
        put("itemTitle", itemTitle)
        put("itemOwnerId", itemOwnerId)
        put("claimantId", claimantId)
        put("claimantEmail", claimantEmail)
        put("claimantName", claimantName)
        put("claimantRole", claimantRole)
        put("answerText", answerText)
        put("contactNote", contactNote)
        put("status", status.name)
        put("createdAt", createdAt)
    }

    private fun JSONObject.toCachedClaim(): ItemClaim = ItemClaim(
        id = optString("id"),
        itemId = optString("itemId"),
        itemTitle = optString("itemTitle", ""),
        itemOwnerId = optString("itemOwnerId", ""),
        claimantId = optString("claimantId", ""),
        claimantEmail = optString("claimantEmail", ""),
        claimantName = optString("claimantName", "MAUN Kullanıcısı"),
        claimantRole = optString("claimantRole", "MAUN Öğrencisi"),
        answerText = optString("answerText", ""),
        contactNote = optString("contactNote", ""),
        status = runCatching {
            ClaimStatus.valueOf(optString("status", ClaimStatus.PENDING.name))
        }.getOrDefault(ClaimStatus.PENDING),
        createdAt = optString("createdAt", "")
    )
}
