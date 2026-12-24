# Durum · v0.6.0

M6 ile Eğitim sekmesi üç kurgusal savunma senaryosu içeriyor. Kaba kuvvet, sözlük saldırısı ve WPA2/WPA3 konularında iki önlemin etkileri karşılaştırılabilir. Kullanım adımları [README](../README.md) içinde. Senaryolar tarama, parola ve geçmiş verilerinden bağımsız. [Karar kaydı](DECISIONS.md) kapsamı ve ilerleme kurallarını açıklar.

## Doğrulama

- Debug derlemesi ve 30 JVM testi başarılı. Lint 0 hata ve 16 sürüm güncelleme uyarısı bildirdi. İmzası doğrulanan APK yerelde `artifacts/WiFiSecurityLab-v0.6.0-debug.apk` altında.
- Android 8.0 / API 26 telefon emülatöründe (1080 × 1920 px) 13 test geçti. Ardından dört Kotlin kaynak açıklamasının hedefi açıkça belirtildi. Son derleme Android 17 / API 37 üzerinde sınandı.
- API 37 telefon (1080 × 2400 px) ve geniş pencere (1280 × 800 dp) düzenlerinde 13’er test geçti. EducationLabTest, PasswordLabTest, HistoryDatabaseTest, HistoryUiTest ve NavigationTest çalıştırıldı. Emülatörün System UI süreci yanıt vermeme uyarısı verdi. Testler tamamlandı.
- M6 için API 26 geniş pencere ve Samsung tablet kontrolü yapılmadı. Gerçek Wi-Fi taraması çalıştırılmadı. Son fiziksel doğrulama M2 sürümünde yapıldı.

## Sırada

Samsung hazır olduğunda izin reddini, ayarlardan dönüşü, gerçek tarama geçmişini, parola ekranı korumasını ve geniş düzeni doğrula. M7 kapsamı maskelenmiş raporlar, performans, erişilebilirlik ve uyumluluk.

GitHub main, API 26 doğrulama kaydı dahil M5 sonuna kadar güncel. v0.5.0 etiketi sürüm commit’inde. M6 yerelde.
