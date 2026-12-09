package com.brakenus.maunkayipesya.data

import android.content.Context
import com.brakenus.maunkayipesya.model.ItemStatus
import com.brakenus.maunkayipesya.model.LocationScope
import com.brakenus.maunkayipesya.model.LostItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class AddItemOutcome(
    val items: List<LostItem>,
    val queuedOffline: Boolean,
    val message: String
)

data class SyncOutcome(
    val items: List<LostItem>,
    val syncedPendingCount: Int,
    val errorMessage: String? = null
)

/**
 * Önizlemeler için hafif bellek içi veri deposu.
 */
class InMemoryItemRepository(
    initialItems: List<LostItem> = defaultSampleItems()
) {
    private val items = initialItems.toMutableList()
    fun getAllItems(): List<LostItem> = items.toList()
}

/**
 * Supabase (PostgreSQL + Storage) ile tam senkronize çalışan, çevrimdışı önbellek
 * ve bekleyen gönderim kuyruğu (Offline-First Sync Queue) destekli ilan deposu.
 */
class CloudSyncItemRepository(
    context: Context,
    private val sessionRepository: UserSessionRepository
) {
    private val appContext = context.applicationContext
    private val filesDir = appContext.filesDir
    private val cacheFile = File(filesDir, "maun_cloud_items_cache.json")
    private val cacheTempFile = File(filesDir, "maun_cloud_items_cache.json.tmp")
    private val cacheBackupFile = File(filesDir, "maun_cloud_items_cache.corrupt.bak")

    private val pendingFile = File(filesDir, "maun_pending_sync_items.json")
    private val pendingTempFile = File(filesDir, "maun_pending_sync_items.json.tmp")

    private var cloudCache: List<LostItem>? = null
    private var pendingCache: List<LostItem>? = null
    private var lastErrorMessage: String? = null

    fun consumeLastError(): String? {
        val msg = lastErrorMessage
        lastErrorMessage = null
        return msg
    }

    fun getCachedItems(): List<LostItem> {
        val pending = loadPendingItems()
        val cloud = loadCloudCache()
        val pendingIds = pending.map { it.id }.toSet()
        return pending + cloud.filterNot { it.id in pendingIds }
    }

    fun getPendingCount(): Int = loadPendingItems().size

    /**
     * Önce çevrimdışı kuyrukta bekleyen fotoğraflı ilanları Supabase Storage + PostgreSQL'e aktarır,
     * ardından en güncel tüm kampüs ilanlarını buluttan çekip yerel önbelleğe yazar.
     */
    suspend fun syncPendingAndRefresh(): SyncOutcome = withContext(Dispatchers.IO) {
        var syncedCount = 0
        val currentPending = loadPendingItems()
        val stillPending = mutableListOf<LostItem>()
        var lastSyncError: String? = null

        for (pendingItem in currentPending) {
            val uploadRes = uploadSingleItemToCloud(pendingItem)
            if (uploadRes.isSuccess) {
                syncedCount += 1
                val uploaded = uploadRes.getOrThrow()
                if (pendingItem.photoPath.isNotBlank()) {
                    if (uploaded.photoUrl.isNotBlank()) {
                        PhotoStorageManager.seedRemoteCacheFromLocal(
                            appContext,
                            pendingItem.photoPath,
                            uploaded.photoUrl
                        )
                    }
                    PhotoStorageManager.deletePhotoFile(appContext, pendingItem.photoPath)
                }
                // Yeni kampüs ilanı bildirimi tetikle (arka planda, hata verirse akışı bozmaz)
                sessionRepository.getAccessToken()?.let { token ->
                    SupabaseClient.triggerPushNotification(
                        accessToken = token,
                        event = "new_item",
                        itemId = uploaded.id
                    )
                }
            } else {
                stillPending.add(pendingItem)
                lastSyncError = uploadRes.exceptionOrNull()?.message
            }
        }

        if (syncedCount > 0 || stillPending.size != currentPending.size) {
            saveListAtomic(stillPending, pendingFile, pendingTempFile)
            pendingCache = stillPending
        }

        val fetched = sessionRepository.withValidToken { token ->
            SupabaseClient.fetchItems(token)
        }

        fetched.fold(
            onSuccess = { remoteItems ->
                saveListAtomic(remoteItems, cacheFile, cacheTempFile)
                cloudCache = remoteItems
                SyncOutcome(
                    items = getCachedItems(),
                    syncedPendingCount = syncedCount,
                    errorMessage = lastSyncError
                )
            },
            onFailure = { err ->
                SyncOutcome(
                    items = getCachedItems(),
                    syncedPendingCount = syncedCount,
                    errorMessage = err.message ?: lastSyncError
                )
            }
        )
    }

    /**
     * Çevrimiçiyse fotoğrafı Supabase Storage'a, ilanı PostgreSQL'e anında yükler.
     * İnternet yoksa veya ağ hatası oluşursa ilanı yerel kuyruğa alıp çökmeden devam eder.
     */
    suspend fun addItem(item: LostItem, isOnline: Boolean): Result<AddItemOutcome> =
        withContext(Dispatchers.IO) {
            if (!isOnline) {
                return@withContext queueItemOffline(item)
            }

            val uploadResult = uploadSingleItemToCloud(item)
            uploadResult.fold(
                onSuccess = { savedRemoteItem ->
                    val merged = listOf(savedRemoteItem) + loadCloudCache().filterNot { it.id == savedRemoteItem.id }
                    saveListAtomic(merged, cacheFile, cacheTempFile)
                    cloudCache = merged

                    if (item.photoPath.isNotBlank()) {
                        if (savedRemoteItem.photoUrl.isNotBlank()) {
                            PhotoStorageManager.seedRemoteCacheFromLocal(
                                appContext,
                                item.photoPath,
                                savedRemoteItem.photoUrl
                            )
                        }
                        PhotoStorageManager.deletePhotoFile(appContext, item.photoPath)
                    }

                    sessionRepository.getAccessToken()?.let { token ->
                        SupabaseClient.triggerPushNotification(
                            accessToken = token,
                            event = "new_item",
                            itemId = savedRemoteItem.id
                        )
                    }

                    Result.success(
                        AddItemOutcome(
                            items = getCachedItems(),
                            queuedOffline = false,
                            message = "İlanınız buluta kaydedildi ve tüm kullanıcılarla paylaşıldı."
                        )
                    )
                },
                onFailure = {
                    // Ağ kopması veya sunucu zaman aşımında veri kaybı olmadan yerel kuyruğa al
                    queueItemOffline(item)
                }
            )
        }

    suspend fun updateItemPhoto(itemId: String, localPhotoPath: String): Result<List<LostItem>> =
        withContext(Dispatchers.IO) {
            val currentUser = sessionRepository.getCurrentUser()
                ?: return@withContext Result.failure(UnauthorizedException("Oturum bulunamadı."))
            val localFile = PhotoStorageManager.resolvePhotoFile(appContext, localPhotoPath)
                ?: return@withContext Result.failure(IllegalStateException("Seçilen fotoğraf dosyası okunamadı."))

            val uploadRes = sessionRepository.withValidToken { token ->
                SupabaseClient.uploadItemPhoto(
                    accessToken = token,
                    userId = currentUser.uid,
                    itemId = itemId,
                    photoFile = localFile
                )
            }
            if (uploadRes.isFailure) {
                return@withContext Result.failure(uploadRes.exceptionOrNull()!!)
            }

            val (storagePath, rawPublicUrl) = uploadRes.getOrThrow()
            val publicUrl = "$rawPublicUrl?v=${System.currentTimeMillis()}"
            val patchRes = sessionRepository.withValidToken { token ->
                SupabaseClient.updateItemPhoto(
                    accessToken = token,
                    itemId = itemId,
                    photoUrl = publicUrl,
                    photoStoragePath = storagePath
                )
            }
            patchRes.map {
                PhotoStorageManager.seedRemoteCacheFromLocal(appContext, localPhotoPath, publicUrl)
                PhotoStorageManager.deletePhotoFile(appContext, localPhotoPath)
                val updatedCloud = loadCloudCache().map { current ->
                    if (current.id == itemId) {
                        current.copy(photoUrl = publicUrl, photoStoragePath = storagePath, photoPath = "")
                    } else {
                        current
                    }
                }
                saveListAtomic(updatedCloud, cacheFile, cacheTempFile)
                cloudCache = updatedCloud
                getCachedItems()
            }
        }

    suspend fun updateStatus(itemId: String, newStatus: ItemStatus): Result<List<LostItem>> =
        withContext(Dispatchers.IO) {
            val pending = loadPendingItems()
            if (pending.any { it.id == itemId }) {
                val updatedPending = pending.map { if (it.id == itemId) it.copy(status = newStatus) else it }
                return@withContext saveListAtomic(updatedPending, pendingFile, pendingTempFile).map {
                    pendingCache = updatedPending
                    getCachedItems()
                }
            }

            val remoteRes = sessionRepository.withValidToken { token ->
                SupabaseClient.updateItemStatus(token, itemId, newStatus)
            }
            remoteRes.map {
                val updatedCloud = loadCloudCache().map {
                    if (it.id == itemId) it.copy(status = newStatus) else it
                }
                saveListAtomic(updatedCloud, cacheFile, cacheTempFile)
                cloudCache = updatedCloud
                getCachedItems()
            }
        }

    suspend fun deleteItem(itemId: String, requesterUid: String, requesterEmail: String): Result<List<LostItem>> =
        withContext(Dispatchers.IO) {
            val target = getCachedItems().firstOrNull { it.id == itemId }
                ?: return@withContext Result.failure(IllegalArgumentException("Silinmek istenen ilan bulunamadı."))

            val isOwner = (target.ownerId.isNotBlank() && target.ownerId == requesterUid) ||
                (target.ownerEmail.isNotBlank() && target.ownerEmail.equals(requesterEmail, ignoreCase = true))
            if (!isOwner) {
                return@withContext Result.failure(
                    SecurityException("Yalnızca kendi oluşturduğunuz ilanı silebilirsiniz.")
                )
            }

            // Henüz buluta gitmemiş yerel kuyruk ilanıysa doğrudan cihazdan sil
            if (target.pendingSync) {
                val updatedPending = loadPendingItems().filterNot { it.id == itemId }
                saveListAtomic(updatedPending, pendingFile, pendingTempFile)
                pendingCache = updatedPending
                if (target.photoPath.isNotBlank()) {
                    PhotoStorageManager.deletePhotoFile(appContext, target.photoPath)
                }
                return@withContext Result.success(getCachedItems())
            }

            val remoteRes = sessionRepository.withValidToken { token ->
                SupabaseClient.deleteItem(token, itemId)
            }
            remoteRes.map {
                if (target.photoStoragePath.isNotBlank()) {
                    sessionRepository.getAccessToken()?.let { token ->
                        SupabaseClient.deleteItemPhoto(token, target.photoStoragePath)
                    }
                }
                val updatedCloud = loadCloudCache().filterNot { it.id == itemId }
                saveListAtomic(updatedCloud, cacheFile, cacheTempFile)
                cloudCache = updatedCloud
                getCachedItems()
            }
        }

    private suspend fun uploadSingleItemToCloud(item: LostItem): Result<LostItem> {
        val currentUser = sessionRepository.getCurrentUser()
            ?: return Result.failure(UnauthorizedException("Oturum bulunamadı."))

        var photoUrl = item.photoUrl
        var storagePath = item.photoStoragePath

        if (item.photoPath.isNotBlank() && photoUrl.isBlank()) {
            val localFile = PhotoStorageManager.resolvePhotoFile(appContext, item.photoPath)
                ?: return Result.failure(
                    IllegalStateException("Eklenen fotoğraf dosyasına erişilemedi. Lütfen fotoğrafı tekrar seçin.")
                )
            val uploadRes = sessionRepository.withValidToken { token ->
                SupabaseClient.uploadItemPhoto(
                    accessToken = token,
                    userId = currentUser.uid,
                    itemId = item.id,
                    photoFile = localFile
                )
            }
            if (uploadRes.isFailure) {
                return Result.failure(uploadRes.exceptionOrNull()!!)
            }
            val (uploadedPath, publicUrl) = uploadRes.getOrThrow()
            storagePath = uploadedPath
            photoUrl = publicUrl
        }

        val itemToInsert = item.copy(
            ownerId = currentUser.uid,
            ownerEmail = currentUser.email,
            ownerName = currentUser.fullName,
            photoUrl = photoUrl,
            photoStoragePath = storagePath,
            pendingSync = false
        )

        return sessionRepository.withValidToken { token ->
            SupabaseClient.insertItem(token, itemToInsert)
        }
    }

    private fun queueItemOffline(item: LostItem): Result<AddItemOutcome> {
        val offlineItem = item.copy(pendingSync = true)
        val updatedPending = listOf(offlineItem) + loadPendingItems().filterNot { it.id == offlineItem.id }
        return saveListAtomic(updatedPending, pendingFile, pendingTempFile).map {
            pendingCache = updatedPending
            AddItemOutcome(
                items = getCachedItems(),
                queuedOffline = true,
                message = "Çevrimdışı kaydedildi. İnternet bağlantısı sağlandığında fotoğrafıyla birlikte otomatik yüklenecek."
            )
        }
    }

    private fun loadCloudCache(): List<LostItem> {
        cloudCache?.let { return it }
        if (!cacheFile.exists()) {
            cloudCache = emptyList()
            return emptyList()
        }
        val parsed = runCatching {
            val array = JSONArray(cacheFile.readText(Charsets.UTF_8))
            buildList {
                for (i in 0 until array.length()) {
                    add(array.getJSONObject(i).toCachedItem())
                }
            }
        }
        return parsed.getOrElse {
            runCatching { cacheFile.copyTo(cacheBackupFile, overwrite = true) }
            lastErrorMessage = "Yerel önbellek dosyası yenilendi; internet bağlandığında güncel veriler çekilecek."
            emptyList()
        }.also { cloudCache = it }
    }

    private fun loadPendingItems(): List<LostItem> {
        pendingCache?.let { return it }
        if (!pendingFile.exists()) {
            pendingCache = emptyList()
            return emptyList()
        }
        return runCatching {
            val array = JSONArray(pendingFile.readText(Charsets.UTF_8))
            buildList {
                for (i in 0 until array.length()) {
                    add(array.getJSONObject(i).toCachedItem().copy(pendingSync = true))
                }
            }
        }.getOrDefault(emptyList()).also { pendingCache = it }
    }

    private fun saveListAtomic(items: List<LostItem>, target: File, temp: File): Result<Unit> =
        runCatching {
            val array = JSONArray()
            items.forEach { array.put(it.toCacheJson()) }
            temp.writeText(array.toString(), Charsets.UTF_8)
            if (!temp.renameTo(target)) {
                temp.copyTo(target, overwrite = true)
                temp.delete()
            }
        }.recoverCatching { cause ->
            runCatching { if (temp.exists()) temp.delete() }
            throw IllegalStateException("Yerel önbellek kaydedilemedi.", cause)
        }

    private fun LostItem.toCacheJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("description", description)
        put("category", category)
        put("locationScope", locationScope.name)
        put("locationDetail", locationDetail)
        put("status", status.name)
        put("verificationQuestion", verificationQuestion)
        put("securityUnit", securityUnit)
        put("createdAt", createdAt)
        put("photoPath", photoPath)
        put("photoUrl", photoUrl)
        put("photoStoragePath", photoStoragePath)
        put("ownerId", ownerId)
        put("ownerEmail", ownerEmail)
        put("ownerName", ownerName)
        put("pendingSync", pendingSync)
    }

    private fun JSONObject.toCachedItem(): LostItem = LostItem(
        id = optString("id"),
        title = optString("title"),
        description = optString("description", ""),
        category = optString("category", "Diğer"),
        locationScope = runCatching {
            LocationScope.valueOf(optString("locationScope", LocationScope.ON_CAMPUS.name))
        }.getOrDefault(LocationScope.ON_CAMPUS),
        locationDetail = optString("locationDetail", ""),
        status = runCatching {
            ItemStatus.valueOf(optString("status", ItemStatus.LOST.name))
        }.getOrDefault(ItemStatus.LOST),
        verificationQuestion = optString("verificationQuestion", ""),
        securityUnit = optString("securityUnit", ""),
        createdAt = optString("createdAt", ""),
        photoPath = optString("photoPath", ""),
        photoUrl = optString("photoUrl", ""),
        photoStoragePath = optString("photoStoragePath", ""),
        ownerId = optString("ownerId", ""),
        ownerEmail = optString("ownerEmail", ""),
        ownerName = optString("ownerName", ""),
        pendingSync = optBoolean("pendingSync", false)
    )
}

fun defaultSampleItems(): List<LostItem> = listOf(
    LostItem(
        id = "11111111-1111-4111-8111-111111111101",
        title = "MAUN Öğrenci Kimlik Kartı",
        description = "2. kat çalışma masalarından birinde unutulmuş, kütüphane danışmasına teslim edildi.",
        category = "Kimlik / Kart",
        locationScope = LocationScope.ON_CAMPUS,
        locationDetail = "Merkezi Kütüphane 2. Kat",
        status = ItemStatus.AT_SECURITY,
        verificationQuestion = "Kart üzerindeki bölüm adı ve öğrenci numarasının son 2 hanesi nedir?",
        securityUnit = "Merkezi Kütüphane Danışma",
        createdAt = "Bugün, 14:20",
        ownerEmail = "danisma.kutuphane@alparslan.edu.tr",
        ownerName = "Merkezi Kütüphane Danışma"
    )
)
