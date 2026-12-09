# MAUN Kayıp Eşya

Muş Alparslan Üniversitesi (MAUN) kampüsü için geliştirilen merkezi kayıp ve bulunan eşya takip mobil uygulaması.

## Problem Tanımı

Muş Alparslan Üniversitesi (MAUN) kampüsünde öğrenciler ve personel; öğrenci kartı, kulaklık, cüzdan veya ders notu gibi eşyalarını kaybettiğinde, mevcut WhatsApp grupları ve sosyal medya sayfalarında paylaşılan ilanlar saatler içinde akışta kaybolmakta ve farklı fakültelerdeki güvenlik birimlerine tek tek ulaşmak gerekmektedir. Bu dağınık süreç yüzünden bulunan eşyalar sahipleriyle zamanında eşleşememekte, sahiplik doğrulaması rastgele yürütüldüğü için gizlilik ve güvenlik sorunları ortaya çıkmaktadır. **MAUN Kayıp Eşya**, kampüs içi kayıp ve bulunan eşyaları fakülte/bina ve kategori bazında düzenleyip doğrulama sorusuyla sahiplerine hızlı ve güvenli şekilde ulaştıran merkezi bir mobil uygulamadır.

## Hedef Kullanıcı Grubu

- Muş Alparslan Üniversitesi öğrencileri (özellikle kampüste günlük yoğun hareketliliği olan lisans/önlisans öğrencileri)
- Kampüs içi fakülte, kütüphane ve yemekhane güvenlik/danışma personeli
- Akademik ve idari personel

## Teknik Mimari (Hibrit Bulut + Offline-First)

- **Supabase (Auth + PostgreSQL + Storage + Edge Functions):** E-posta/şifre kimlik doğrulaması, satır düzeyi güvenlik (RLS) korumalı `profiles`, `items`, `claims` tabloları, ilan fotoğrafları için `item-photos` Storage bucket'ı ve bildirim tetikleyici `push-notify` Edge Function.
- **Firebase Cloud Messaging (FCM):** Yeni kampüs ilanı, yeni sahiplik talebi ve talep onay/red olaylarında derin bağlantılı (deep-link) anlık bildirim gönderimi.
- **Offline-First Yerel Önbellek ve Senkronizasyon Kuyruğu:** Buluttan çekilen ilanlar, talepler ve fotoğraflar cihazda önbelleklenir; internet yokken eklenen fotoğraflı ilanlar `"Senkronizasyon Bekliyor"` olarak kaydedilip bağlantı geldiğinde / **"Tekrar Dene"** denildiğinde otomatik buluta aktarılır.

## Temel Özellikler

- **Fotoğraflı Kayıp / Bulunan İlanı Oluşturma:** Eşya kategorisi, kampüs binası/fakülte, fotoğraf ve kısa açıklama ile 3 adımlı hızlı ilan girişi ve tüm cihazlara eş zamanlı bulut aktarımı.
- **Akıllı Filtreleme, Arama ve Kampüs Haritası:** Bina, kategori, durum (*Kayıp / Bulundu / Danışmada / Teslim Edildi*) bazlı anlık arama ve MAUN Külliyesi uydu/sokak haritası (çevrimdışı bina rehberi destekli).
- **Güvenli Sahiplik Talebi (Claim) ve Onay Akışı:** Gizli cevap veritabanında tutulmaz; yalnızca doğrulama sorusu kaydedilir. Talep eden kişinin yanıtı yalnızca ilan sahibine iletilir ve ilan sahibi **İlanlarım & Talepler** ekranından **Onayla & Teslim Et / Reddet** kararı verir.
- **Anlık Bildirimler (FCM):** Profildeki **Bildirim Ayarları** anahtarı bulutta senkronize edilir; gelen bildirimlere tıklandığında doğrudan ilgili ilan veya sahiplik talepleri ekranı açılır.
- **Çevrimdışı Dayanıklılık:** İnternet erişimi kesildiğinde **"Tekrar Dene"** bağlantılı çevrimdışı uyarı penceresi gösterilir; uygulama çökmeden yerel önbellekten çalışmaya devam eder.

## Kişisel Teknik Kısıt

- **Kamera ile Fotoğraf Çekme ve İzin Reddi Galeri Yedeği:** Kayıp veya bulunan eşya ilanı oluşturulurken cihaz kamerasıyla (`FileProvider` + `ActivityResultContracts.TakePicture`) doğrudan fotoğraf çekilir, EXIF yön düzeltmesi ve boyut optimizasyonu yapılarak Supabase Storage'a yüklenir ve hem ilan kartında hem detay ekranında (tam ekran büyütme destekli) görüntülenir. Kullanıcı kamera iznini reddederse veya cihazda kamera yoksa uygulama çökmeden kullanıcıyı bilgilendirir ve galeriden fotoğraf seçme akışını sunar.

## Kurulum

1. Projeyi klonlayın ve Android Studio ile açın.
2. *(İsteğe bağlı FCM derlemesi için)* Firebase Console'dan indirilen `google-services.json` dosyasını `app/google-services.json` konumuna yerleştirin (bu dosya yoksa da proje derlenir, yalnızca FCM pasif kalır).
3. Debug sürümü derlemek için proje kökünde `.\gradlew.bat assembleDebug` komutunu çalıştırın.
4. İmzalı Play Store paketi (`.aab`) için proje kökünde `.\gradlew.bat bundleRelease` komutunu çalıştırın (`key.properties` yerel yapılandırması gerekir).
5. Uygulama gizlilik politikasına [buradan](https://brakenus.github.io/maun-kayip-esya/privacy-policy.html) ulaşabilirsiniz.
