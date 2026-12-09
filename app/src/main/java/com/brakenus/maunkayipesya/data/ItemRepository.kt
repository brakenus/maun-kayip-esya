package com.brakenus.maunkayipesya.data

import android.content.Context
import com.brakenus.maunkayipesya.model.ItemStatus
import com.brakenus.maunkayipesya.model.LocationScope
import com.brakenus.maunkayipesya.model.LostItem
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Veri kaynağı sözleşmesi.
 * İlanları okuma, ekleme, durum güncelleme ve yetki kontrollü silme işlemlerini tanımlar.
 */
interface ItemRepository {
    fun getAllItems(): List<LostItem>
    fun consumeLastError(): String?
    fun addItem(item: LostItem): Result<List<LostItem>>
    fun updateStatus(itemId: String, newStatus: ItemStatus): Result<List<LostItem>>
    fun deleteItem(itemId: String, requesterEmail: String): Result<List<LostItem>>
}

/**
 * Önizlemeler ve testler için bellek içi (in-memory) veri deposu.
 */
class InMemoryItemRepository(
    initialItems: List<LostItem> = defaultSampleItems()
) : ItemRepository {
    private val items = initialItems.toMutableList()

    override fun getAllItems(): List<LostItem> = items.toList()

    override fun consumeLastError(): String? = null

    override fun addItem(item: LostItem): Result<List<LostItem>> {
        items.add(0, item)
        return Result.success(items.toList())
    }

    override fun updateStatus(itemId: String, newStatus: ItemStatus): Result<List<LostItem>> {
        val index = items.indexOfFirst { it.id == itemId }
        if (index != -1) {
            items[index] = items[index].copy(status = newStatus)
        }
        return Result.success(items.toList())
    }

    override fun deleteItem(itemId: String, requesterEmail: String): Result<List<LostItem>> {
        val target = items.firstOrNull { it.id == itemId }
            ?: return Result.failure(IllegalArgumentException("Silinmek istenen ilan bulunamadı."))
        if (target.ownerEmail.isNotBlank() && !target.ownerEmail.equals(requesterEmail, ignoreCase = true)) {
            return Result.failure(SecurityException("Yalnızca kendi oluşturduğunuz ilanı silebilirsiniz."))
        }
        items.removeAll { it.id == itemId }
        return Result.success(items.toList())
    }
}

/**
 * Cihaz içi atomik yazmalı ve bellek önbellekli kalıcı JSON depolama (offline-first).
 * Veri dosyası bozulursa kullanıcı verisini sessizce silmek yerine .corrupt.bak yedeği alır
 * ve hata bilgisini üst katmana iletir.
 */
class LocalJsonItemRepository(context: Context) : ItemRepository {
    private val filesDir = context.applicationContext.filesDir
    private val storageFile = File(filesDir, "maun_lost_items.json")
    private val tempFile = File(filesDir, "maun_lost_items.json.tmp")
    private val corruptBackupFile = File(filesDir, "maun_lost_items.corrupt.bak")

    private var cachedItems: List<LostItem>? = null
    private var lastErrorMessage: String? = null

    override fun consumeLastError(): String? {
        val message = lastErrorMessage
        lastErrorMessage = null
        return message
    }

    override fun getAllItems(): List<LostItem> {
        cachedItems?.let { return it }

        if (!storageFile.exists()) {
            val seed = defaultSampleItems()
            saveItemsAtomic(seed)
            cachedItems = seed
            return seed
        }

        val parsed = runCatching {
            val raw = storageFile.readText(Charsets.UTF_8)
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    add(array.getJSONObject(i).toLostItem())
                }
            }
        }

        return parsed.getOrElse {
            // Bozuk dosyanın üzerine sessizce yazmadan önce yedeğini koru
            runCatching {
                storageFile.copyTo(corruptBackupFile, overwrite = true)
            }
            lastErrorMessage = "Yerel veri dosyasında bozulma tespit edildi; yedek alınıp varsayılan liste yüklendi."
            val seed = defaultSampleItems()
            cachedItems = seed
            seed
        }.also { loaded ->
            cachedItems = loaded
        }
    }

    override fun addItem(item: LostItem): Result<List<LostItem>> {
        val updated = listOf(item) + getAllItems()
        return saveItemsAtomic(updated).map {
            cachedItems = updated
            updated
        }
    }

    override fun updateStatus(itemId: String, newStatus: ItemStatus): Result<List<LostItem>> {
        val currentList = getAllItems()
        if (currentList.none { it.id == itemId }) {
            return Result.failure(IllegalArgumentException("Güncellenecek ilan bulunamadı."))
        }
        val updated = currentList.map { current ->
            if (current.id == itemId) current.copy(status = newStatus) else current
        }
        return saveItemsAtomic(updated).map {
            cachedItems = updated
            updated
        }
    }

    override fun deleteItem(itemId: String, requesterEmail: String): Result<List<LostItem>> {
        val currentList = getAllItems()
        val target = currentList.firstOrNull { it.id == itemId }
            ?: return Result.failure(IllegalArgumentException("Silinmek istenen ilan bulunamadı."))

        if (target.ownerEmail.isNotBlank() && !target.ownerEmail.equals(requesterEmail, ignoreCase = true)) {
            return Result.failure(SecurityException("Yalnızca kendi oluşturduğunuz ilanı silebilirsiniz."))
        }

        val updated = currentList.filterNot { it.id == itemId }
        return saveItemsAtomic(updated).map {
            cachedItems = updated
            if (target.photoPath.isNotBlank()) {
                runCatching {
                    val photoFile = resolveRelativeOrAbsoluteFile(target.photoPath)
                    if (photoFile.exists()) photoFile.delete()
                }
            }
            updated
        }
    }

    private fun saveItemsAtomic(items: List<LostItem>): Result<Unit> = runCatching {
        val array = JSONArray()
        items.forEach { array.put(it.toJson()) }
        tempFile.writeText(array.toString(), Charsets.UTF_8)
        if (!tempFile.renameTo(storageFile)) {
            tempFile.copyTo(storageFile, overwrite = true)
            tempFile.delete()
        }
    }.recoverCatching { cause ->
        runCatching { if (tempFile.exists()) tempFile.delete() }
        throw IllegalStateException(
            "İlan verileri cihaza kaydedilemedi. Depolama alanınızı kontrol edip tekrar deneyin.",
            cause
        )
    }

    private fun resolveRelativeOrAbsoluteFile(path: String): File {
        val candidate = File(path)
        return if (candidate.isAbsolute) candidate else File(filesDir, path)
    }

    private fun LostItem.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("description", description)
        put("category", category)
        put("locationScope", locationScope.name)
        put("locationDetail", locationDetail)
        put("status", status.name)
        put("verificationQuestion", verificationQuestion)
        put("verificationAnswer", verificationAnswer)
        put("securityUnit", securityUnit)
        put("createdAt", createdAt)
        put("photoPath", photoPath)
        put("ownerEmail", ownerEmail)
        put("ownerName", ownerName)
    }

    private fun JSONObject.toLostItem(): LostItem {
        val id = optString("id")
        val legacyOwnerEmail = optString("ownerEmail", "").ifBlank {
            when (id) {
                "1" -> "danisma.kutuphane@alparslan.edu.tr"
                "2" -> "test.ogrenci@alparslan.edu.tr"
                "3" -> "arda.kaya@alparslan.edu.tr"
                else -> "kampus.kullanici@alparslan.edu.tr"
            }
        }
        val legacyOwnerName = optString("ownerName", "").ifBlank {
            when (id) {
                "1" -> "Merkezi Kütüphane Danışma"
                "2" -> "Test Öğrenci"
                "3" -> "Arda Kaya"
                else -> "Kampüs Kullanıcısı"
            }
        }
        return LostItem(
            id = id,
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
            verificationAnswer = optString("verificationAnswer", ""),
            securityUnit = optString("securityUnit", ""),
            createdAt = optString("createdAt", ""),
            photoPath = optString("photoPath", ""),
            ownerEmail = legacyOwnerEmail,
            ownerName = legacyOwnerName
        )
    }
}

fun defaultSampleItems(): List<LostItem> = listOf(
    LostItem(
        id = "1",
        title = "MAUN Öğrenci Kimlik Kartı",
        description = "2. kat çalışma masalarından birinde unutulmuş, kütüphane danışmasına teslim edildi.",
        category = "Kimlik / Kart",
        locationScope = LocationScope.ON_CAMPUS,
        locationDetail = "Merkezi Kütüphane 2. Kat",
        status = ItemStatus.AT_SECURITY,
        verificationQuestion = "Kart üzerindeki bölüm adı nedir?",
        verificationAnswer = "Yazılım Mühendisliği",
        securityUnit = "Merkezi Kütüphane Danışma",
        createdAt = "Bugün, 14:20",
        ownerEmail = "danisma.kutuphane@alparslan.edu.tr",
        ownerName = "Merkezi Kütüphane Danışma"
    ),
    LostItem(
        id = "2",
        title = "Beyaz Kablosuz Kulaklık",
        description = "Yemekhane çıkışındaki bankın üzerinde kutusuyla birlikte bulundu.",
        category = "Elektronik",
        locationScope = LocationScope.ON_CAMPUS,
        locationDetail = "Öğrenci Yemekhanesi",
        status = ItemStatus.FOUND,
        verificationQuestion = "Kulaklık kutusunun kapağındaki etiket nedir?",
        verificationAnswer = "Yıldız",
        securityUnit = "",
        createdAt = "Bugün, 12:05",
        ownerEmail = "test.ogrenci@alparslan.edu.tr",
        ownerName = "Test Öğrenci"
    ),
    LostItem(
        id = "3",
        title = "Siyah Deri Cüzdan",
        description = "Akşam saatlerinde dolmuş durağı civarında düşürüldü, içinde kimlik ve kartlar var.",
        category = "Cüzdan / Çanta",
        locationScope = LocationScope.OFF_CAMPUS,
        locationDetail = "Kampüs Yolu Dolmuş Durağı",
        status = ItemStatus.LOST,
        verificationQuestion = "Cüzdanın içindeki ulaşım kartının rengi nedir?",
        verificationAnswer = "Mavi",
        securityUnit = "",
        createdAt = "Dün, 18:40",
        ownerEmail = "arda.kaya@alparslan.edu.tr",
        ownerName = "Arda Kaya"
    )
)
