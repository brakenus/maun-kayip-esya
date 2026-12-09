# MAUN Kayıp Eşya

Muş Alparslan Üniversitesi (MAUN) kampüsü için geliştirilen merkezi kayıp ve bulunan eşya takip mobil uygulaması.

## Problem Tanımı

Muş Alparslan Üniversitesi (MAUN) kampüsünde öğrenciler ve personel; öğrenci kartı, kulaklık, cüzdan veya ders notu gibi eşyalarını kaybettiğinde, mevcut WhatsApp grupları ve sosyal medya sayfalarında paylaşılan ilanlar saatler içinde akışta kaybolmakta ve farklı fakültelerdeki güvenlik birimlerine tek tek ulaşmak gerekmektedir. Bu dağınık süreç yüzünden bulunan eşyalar sahipleriyle zamanında eşleşememekte, sahiplik doğrulaması rastgele yürütüldüğü için gizlilik ve güvenlik sorunları ortaya çıkmaktadır. **MAUN Kayıp Eşya**, kampüs içi kayıp ve bulunan eşyaları fakülte/bina ve kategori bazında düzenleyip gizli doğrulama sorusuyla sahiplerine hızlı ve güvenli şekilde ulaştıran merkezi bir mobil uygulamadır.

## Hedef Kullanıcı Grubu

- Muş Alparslan Üniversitesi öğrencileri (özellikle kampüste günlük yoğun hareketliliği olan lisans/önlisans öğrencileri)
- Kampüs içi fakülte, kütüphane ve yemekhane güvenlik/danışma personeli
- Akademik ve idari personel

## Temel Özellikler

- **Fotoğraflı Kayıp / Bulunan İlanı Oluşturma:** Eşya kategorisi, kampüs binası/fakülte, fotoğraf, tarih ve kısa açıklama ile 3 adımlı hızlı ilan girişi.
- **Akıllı Filtreleme, Arama ve Kampüs Haritası:** Bina, kategori, durum (*Kayıp / Bulundu / Danışmada / Teslim Edildi*) bazlı anlık arama ve MAUN Külliyesi uydu/sokak haritası.
- **Güvenli Sahiplik Talebi (Claim) ve Onay Akışı:** Eşyayı talep eden kişi gizli doğrulama sorusunu yanıtlayarak talep gönderir; ilan sahibi **İlanlarım & Talepler** ekranından gelen talepleri inceleyip **Onayla / Reddet** işlemi yapar. Kişisel telefon numarası herkese açık paylaşılmaz.
- **Güvenlik Birimine Teslim Takibi:** Eşya bir fakülte danışmasına veya güvenliğe bırakıldıysa hangi birimde olduğu net şekilde görünür.
- **Çevrimdışı Dayanıklılık ve Hata Yönetimi:** İnternet erişimi kesildiğinde **"Tekrar Dene"** bağlantılı çevrimdışı uyarı penceresi gösterilir; ilanlar, fotoğraflar ve talepler atomik yerel JSON depolamadan çökmeden çalışmaya devam eder, harita ekranı çevrimdışı kampüs bina rehberine geçer.

## Kişisel Teknik Kısıt

- **Kamera ile Fotoğraf Çekme ve İzin Reddi Galeri Yedeği:** Kayıp veya bulunan eşya ilanı oluşturulurken cihaz kamerasıyla (`FileProvider` + `ActivityResultContracts.TakePicture`) doğrudan fotoğraf çekilir, EXIF yön düzeltmesi ve boyut optimizasyonu yapılarak yerel depolamaya kaydedilir ve hem ilan kartında hem detay ekranında (tam ekran büyütme destekli) görüntülenir. Kullanıcı kamera iznini reddederse veya cihazda kamera yoksa uygulama çökmeden kullanıcıyı bilgilendirir ve galeriden fotoğraf seçme akışını sunar.

## Kurulum

1. Projeyi klonlayın ve Android Studio ile açın.
2. Debug sürümü derlemek için proje kökünde `.\gradlew.bat assembleDebug` komutunu çalıştırın.
3. İmzalı Play Store paketi (`.aab`) için proje kökünde `.\gradlew.bat bundleRelease` komutunu çalıştırın (`key.properties` yerel yapılandırması gerekir).
4. Uygulama gizlilik politikasına [buradan](https://brakenus.github.io/maun-kayip-esya/privacy-policy.html) ulaşabilirsiniz.
