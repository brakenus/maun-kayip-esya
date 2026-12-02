# MAUN Kayıp Eşya

Muş Alparslan Üniversitesi (MAUN) kampüsü için geliştirilen merkezi kayıp ve bulunan eşya takip mobil uygulaması.

## Problem Tanımı

Muş Alparslan Üniversitesi (MAUN) kampüsünde öğrenciler ve personel; öğrenci kartı, kulaklık, cüzdan veya ders notu gibi eşyalarını kaybettiğinde, mevcut WhatsApp grupları ve sosyal medya sayfalarında paylaşılan ilanlar saatler içinde akışta kaybolmakta ve farklı fakültelerdeki güvenlik birimlerine tek tek ulaşmak gerekmektedir. Bu dağınık süreç yüzünden bulunan eşyalar sahipleriyle zamanında eşleşememekte, sahiplik doğrulaması rastgele yürütüldüğü için gizlilik ve güvenlik sorunları ortaya çıkmaktadır. **MAUN Kayıp Eşya**, kampüs içi kayıp ve bulunan eşyaları fakülte/bina ve kategori bazında düzenleyip gizli doğrulama sorusuyla sahiplerine hızlı ve güvenli şekilde ulaştıran merkezi bir mobil uygulamadır.

## Hedef Kullanıcı Grubu

- Muş Alparslan Üniversitesi öğrencileri (özellikle kampüste günlük yoğun hareketliliği olan lisans/önlisans öğrencileri)
- Kampüs içi fakülte, kütüphane ve yemekhane güvenlik/danışma personeli
- Akademik ve idari personel

## Planlanan Temel Özellikler

- **Kayıp / Bulunan İlanı Oluşturma:** Eşya kategorisi, kampüs binası/fakülte, tarih ve kısa açıklama ile hızlı ilan girişi.
- **Akıllı Filtreleme ve Arama:** Bina, kategori, tarih ve durum (*Kayıp / Bulundu / Teslim Edildi*) bazlı arama.
- **Güvenli Sahiplik Doğrulaması:** Bulunan eşyayı talep eden kişi, ilanı açanın belirlediği doğrulama sorusunu (örn. *"Cüzdanın içindeki kartın rengi nedir?"*) yanıtlayarak eşleşir; kişisel telefon numarası herkese açık paylaşılmaz.
- **Güvenlik Birimine Teslim Takibi:** Eşya bir fakülte danışmasına veya güvenliğe bırakıldıysa hangi birimde olduğu net şekilde görünür.

## Kurulum

1. Projeyi klonlayın ve Android Studio ile açın.
2. Debug sürümü derlemek için proje kökünde `.\gradlew.bat assembleDebug` komutunu çalıştırın.
3. Uygulama gizlilik politikasına [buradan](https://brakenus.github.io/maun-kayip-esya/privacy-policy.html) ulaşabilirsiniz.
