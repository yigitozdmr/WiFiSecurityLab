# Durum · v0.4.0

M4 dashboard artık ilan edilen protokolleri, risk düzeylerini, sinyal dağılımını ve öncelikli önerileri gösteriyor. Üst çubuktaki saat simgesi ile Ayarlar ekranı aynı Tarama geçmişi görünümünü açıyor.

## Yerel geçmiş

- Room veritabanında tercih kapalı başlar. Açılınca son 30 başarılı cihaz taramasının yalnızca zamanı ve toplamları tutulur. SSID, BSSID, konum ve demo kayıtları saklanmaz.
- Tek kayıt ve toplu silme onay gerektirir. Kapatma onayı tüm özetleri de siler. Geçmiş sınırı, sıralama ve silme ayrıntıları [karar kaydında](DECISIONS.md).
- Şema app/schemas altında. APK çıktısı artifacts/WiFiSecurityLab-v0.4.0-debug.apk konumunda.

## Doğrulama

- 19 JVM testi geçti. Sinyal eşikleri, özet sayaçları, boş tarama ve başarısız sonuçların dışlanması kapsanıyor.
- Android 17 / API 37 Pixel 7 emülatöründe 1080 × 2400 px telefon ve 1280 × 800 dp geniş pencere düzenlerinde sekizer test geçti. NavigationTest, HistoryUiTest ve HistoryDatabaseTest çalıştırıldı. Room testi geçici veritabanında 31 sentetik özetle saklama sınırını, yeniden açmayı, silmeyi ve kayıt iznini sınadı.
- Gerçek Wi-Fi taraması çalıştırılmadı. Samsung SM-X400 üzerinde son fiziksel doğrulama M2 sürümünde yapıldı. M4 için Samsung ve API 26 kontrolleri bekliyor.

## Sırada

M5 yerel parola değerlendirmesi. Parola metnini Room, loglar, kaydedilmiş ekran durumu ve raporların dışında tut. Samsung hazır olduğunda izin reddini, uygulama ayarlarından dönüşü ve gerçek tarama özetinin kaydedilmesini doğrula.

GitHub main ve v0.3.0 M3 sonuna kadar güncel. M4 uzak gönderimi için ayrıca kullanıcı izni gerekiyor.
