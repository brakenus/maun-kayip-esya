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
 * Uygulamadaki temel kayıp/bulunan eşya veri modeli.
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
    val verificationAnswer: String = "",
    val securityUnit: String = "",
    val createdAt: String
)
