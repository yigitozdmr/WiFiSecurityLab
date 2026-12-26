# Durum · v0.6.0

M6 ile Eğitim sekmesi üç kurgusal savunma senaryosu içeriyor. Kaba kuvvet, sözlük saldırısı ve WPA2/WPA3 konularında iki önlemin etkileri karşılaştırılabilir. Kullanım adımları [README](../README.md) içinde. Senaryolar tarama, parola ve geçmiş verilerinden bağımsız. [Karar kaydı](DECISIONS.md) kapsamı ve ilerleme kurallarını açıklar.

## Doğrulama

- Debug derlemesi ve 30 JVM testi başarılı. Lint 0 hata ve 16 sürüm güncelleme uyarısı bildirdi. İmzası doğrulanan APK yerelde `artifacts/WiFiSecurityLab-v0.6.0-debug.apk` altında.
- Android 8.0 / API 26 telefon emülatöründe (1080 × 1920 px) 13 test geçti. Ardından dört Kotlin kaynak açıklamasının hedefi açıkça belirtildi. Son derleme Android 17 / API 37 üzerinde sınandı.
- API 37 telefon (1080 × 2400 px) ve geniş pencere (1280 × 800 dp) düzenlerinde 13’er test geçti. EducationLabTest, PasswordLabTest, HistoryDatabaseTest, HistoryUiTest ve NavigationTest çalıştırıldı. Emülatörün System UI süreci yanıt vermeme uyarısı verdi. Testler tamamlandı.
- M6 için API 26 geniş pencere kontrolü yapılmadı.

## Samsung tablette fiziksel doğrulama

Android 16 / API 36 üzerinde v0.2.0, uygulama verileri temizlenmeden v0.6.0 debug sürümüne güncellendi. Dikey pencere 880 × 1408 dp idi. İlk koşuda sistemin Wi-Fi ayarları öne gelince parola testi uygulama ekranına erişemedi. Baştan tekrarlanan koşuda 13 testin tamamı geçti. Ayrı çalıştırılan gerçek tarama testi de geçti.

- M3 için örnek verilerle risk filtreleri, puan gerekçeleri ve belirsiz protokol gösterimi sınandı.
- M4 için dağılımlar, örnek verilerin dışlanması, 30 özet sınırı ve onaylı silme sınandı. Geçici olarak açılan geçmişte tek gerçek tarama özeti uygulama yeniden açıldığında görüldü. Kapatma onayından sonra geçmişin boş olduğu doğrulandı ve kayıt kapalı bırakıldı.
- M5 için kurgusal girdilerle maskeleme denetimi, pencere koruma bayrağı, üretim ve oturum temizliği sınandı.
- M6 için iki seçenek karşılaştırıldı, üç senaryo tamamlandı, sıfırlama ve ekran yeniden oluşturulduğunda seçimin korunması sınandı.
- Konum izni reddi ve uygulama ayarlarından geri dönüş doğrulandı. Hassas ve yaklaşık konum izinleri kaldırıldı. Test paketi kaldırıldı, v0.6.0 tablette bırakıldı.

## Sırada

M7 kapsamı maskelenmiş raporlar, performans, erişilebilirlik ve uyumluluk.

GitHub main, API 26 doğrulama kaydı dahil M5 sonuna kadar güncel. v0.5.0 etiketi sürüm commit’inde. M6 yerelde.
