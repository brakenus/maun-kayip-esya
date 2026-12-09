package com.brakenus.maunkayipesya.model

/**
 * Bir kayıp veya bulunan eşyanın durumunu temsil eder.
 */
enum class ItemStatus(val label: String) {
    LOST("Kayıp"),
    FOUND("Bulundu"),
    AT_SECURITY("Danışmada"),
    DELIVERED("Teslim Edildi")
}

/**
 * Eşyanın kampüs içi veya kampüs dışı bilgisini tutar.
 */
enum class LocationScope(val label: String) {
    ON_CAMPUS("Kampüs İçi"),
    OFF_CAMPUS("Kampüs Dışı")
}

/**
 * MAUN kampüsü için yaygın eşya kategorileri ve bina önerileri.
 */
object MaunPresets {
    val categories = listOf(
        "Kimlik / Kart",
        "Elektronik",
        "Cüzdan / Çanta",
        "Ders Notu / Kitap",
        "Anahtar",
        "Giyim / Aksesuar",
        "Diğer"
    )

    val campusLocations = listOf(
        "Merkezi Kütüphane",
        "Öğrenci Yemekhanesi",
        "Mühendislik-Mimarlık Fak.",
        "Eğitim Fakültesi",
        "Fen-Edebiyat Fakültesi",
        "İİBF",
        "Spor Salonu",
        "Rektörlük / Ana Giriş"
    )
}

/**
 * Bir sahiplik talebinin değerlendirme durumunu temsil eder.
 */
enum class ClaimStatus(val label: String) {
    PENDING("Beklemede"),
    APPROVED("Onaylandı"),
    REJECTED("Reddedildi")
}

/**
 * Uygulamadaki temel kayıp/bulunan eşya veri modeli.
 * Güvenlik gereği gizli cevap veritabanında tutulmaz; yalnızca doğrulama sorusu saklanır.
 */
data class LostItem(
    val id: String,
    val title: String,
    val description: String = "",
    val category: String,
    val locationScope: LocationScope,
    val locationDetail: String,
    val status: ItemStatus,
    val verificationQuestion: String,
    val securityUnit: String = "",
    val createdAt: String,
    val photoPath: String = "",
    val photoUrl: String = "",
    val photoStoragePath: String = "",
    val ownerId: String = "",
    val ownerEmail: String = "",
    val ownerName: String = "",
    val pendingSync: Boolean = false
)

/**
 * Bir kullanıcının ilandaki eşya için gönderdiği sahiplik doğrulama talebi.
 * İlan sahibi gelen yanıtı okuyup gözle Onayla / Reddet kararı verir.
 */
data class ItemClaim(
    val id: String,
    val itemId: String,
    val itemTitle: String,
    val itemOwnerId: String = "",
    val claimantId: String = "",
    val claimantEmail: String,
    val claimantName: String,
    val claimantRole: String,
    val answerText: String,
    val contactNote: String = "",
    val status: ClaimStatus = ClaimStatus.PENDING,
    val createdAt: String
)
