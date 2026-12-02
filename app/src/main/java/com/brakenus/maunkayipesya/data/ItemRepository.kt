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
 * İlanları okuma, ekleme, durum güncelleme ve silme işlemlerini tanımlar.
 */
interface ItemRepository {
    fun getAllItems(): List<LostItem>
    fun addItem(item: LostItem): List<LostItem>
    fun updateStatus(itemId: String, newStatus: ItemStatus): List<LostItem>
    fun deleteItem(itemId: String): List<LostItem>
}

/**
 * Önizlemeler ve testler için bellek içi (in-memory) veri deposu.
 */
class InMemoryItemRepository(
    initialItems: List<LostItem> = defaultSampleItems()
) : ItemRepository {
    private val items = initialItems.toMutableList()

    override fun getAllItems(): List<LostItem> = items.toList()

    override fun addItem(item: LostItem): List<LostItem> {
        items.add(0, item)
        return items.toList()
    }

    override fun updateStatus(itemId: String, newStatus: ItemStatus): List<LostItem> {
        val index = items.indexOfFirst { it.id == itemId }
        if (index != -1) {
            items[index] = items[index].copy(status = newStatus)
        }
        return items.toList()
    }

    override fun deleteItem(itemId: String): List<LostItem> {
        items.removeAll { it.id == itemId }
        return items.toList()
    }
}

/**
 * Cihaz içi kalıcı JSON depolama (offline-first).
 * Uygulama kapatılıp açılsa bile eklenen ilanlar korunur.
 */
class LocalJsonItemRepository(context: Context) : ItemRepository {
    private val storageFile = File(context.filesDir, "maun_lost_items.json")

    override fun getAllItems(): List<LostItem> {
        if (!storageFile.exists()) {
            val seed = defaultSampleItems()
            saveItems(seed)
            return seed
        }

        return runCatching {
            val raw = storageFile.readText()
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    add(array.getJSONObject(i).toLostItem())
                }
            }
        }.getOrElse {
            val seed = defaultSampleItems()
            saveItems(seed)
            seed
        }
    }

    override fun addItem(item: LostItem): List<LostItem> {
        val updated = listOf(item) + getAllItems()
        saveItems(updated)
        return updated
    }

    override fun updateStatus(itemId: String, newStatus: ItemStatus): List<LostItem> {
        val updated = getAllItems().map { current ->
            if (current.id == itemId) current.copy(status = newStatus) else current
        }
        saveItems(updated)
        return updated
    }

    override fun deleteItem(itemId: String): List<LostItem> {
        val updated = getAllItems().filterNot { it.id == itemId }
        saveItems(updated)
        return updated
    }

    private fun saveItems(items: List<LostItem>) {
        val array = JSONArray()
        items.forEach { array.put(it.toJson()) }
        storageFile.writeText(array.toString())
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
    }

    private fun JSONObject.toLostItem(): LostItem = LostItem(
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
        verificationAnswer = optString("verificationAnswer", ""),
        securityUnit = optString("securityUnit", ""),
        createdAt = optString("createdAt", "")
    )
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
        createdAt = "Bugün, 14:20"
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
        createdAt = "Bugün, 12:05"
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
        createdAt = "Dün, 18:40"
    )
)
