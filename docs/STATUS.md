# Durum · v0.3.0

M3 analiz motoru her erişim noktasının ilan ettiği korumayı değerlendirir. Analiz ekranı puan kapsamını, risk filtrelerini ve bulgu bazında gözlem, değerlendirme ve önerileri gösterir. Kurumsal ağlar, açık / OWE geçişi ve belirsiz profiller sayısal puana dahil edilmez. Ayrıntılar [karar kaydında](DECISIONS.md#protokol-puanı).

## Doğrulama

- Gradle 9.6.0 ve JDK 25 ile API 37 debug APK üretildi. APK v2 imzası doğrulandı. Çıktı artifacts/WiFiSecurityLab-v0.3.0-debug.apk yolundadır.
- On altı JVM testi geçti. Çevrimdışı Lint kontrolünde sıfır hata ve beş sürüm uyarısı vardı.
- Android 17 emülatöründe telefon ve 1280 × 800 dp geniş pencere düzenlerinde NavigationTest sınıfındaki beş senaryo geçti. Örnek verilerle TKIP sınırı ve puanlanmayan ağ ayrıntıları kontrol edildi.
- Standart connectedDebugAndroidTest çalıştırmasında fiziksel tarama için gereken liveScan seçeneği kapalıydı. İlk XML raporu bu testi AssumptionViolatedException olarak kaydetti. Cihaz taraması M3 için doğrulanmadı. Sadece arayüz testleri için Gradle görevine -Pandroid.testInstrumentationRunnerArguments.class=dev.wifisecuritylab.app.NavigationTest eklenebilir.
- Samsung SM-X400 üzerinde gerçek tarama en son M2 sürümünde doğrulandı. M3 fiziksel tablet, izin reddi, kota ve API 26 kontrolleri bekliyor.

## Sırada

M4 için gerçek dashboard ve isteğe bağlı geçmiş tasarlanacak. Geçmiş varsayılan olarak kapalı tutulmalı. Saklama, maskeleme ve silme davranışlarını kalıcı depolama öncesinde netleştir. Parola ve eğitim ekranları henüz veri almıyor.

GitHub origin bağlantısı kurulu. Uzak gönderim için kullanıcı izni gerekiyor.
