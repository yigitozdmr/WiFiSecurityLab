# Durum · v0.1.0

M1 uygulama temeli tamamlandı. Uygulama kimliği `dev.wifisecuritylab.app`. Özet, Ağlar ve Analiz yalnızca örnek veri kullanıyor. Ayarlar örnekleri oturum boyunca gizleyebiliyor. Parola ve Eğitim ekranları henüz veri almıyor.

## Doğrulama

- Windows üzerinde Gradle 9.6.0 ve JDK 25 ile debug APK üretildi. Dört JVM testi geçti.
- Android 17 / API 37 Pixel 7 emülatöründe 1080 × 2400 px, 420 dpi telefon düzeninde üç Compose testi geçti.
- Aynı emülatörde 1280 × 800 px, 160 dpi geniş düzende üç Compose testi geçti. Testler navigasyon, örnek görünürlüğü, boş durum ve pencere düzenini kapsıyor. Ekran ayarları geri yüklendi.
- Compose geçişli olarak Espresso 3.5.0 getiriyordu. Android 17'de InputManager.getInstance çağrısı başarısız oldu. Android testleri için Espresso 3.7.0 sabitlendi.
- Fiziksel Samsung tablet ADB listesinde görünmedi. One UI, gerçek Wi-Fi ölçümü ve API 26 cihaz davranışı doğrulanmadı.

## Sırada

M2 için Samsung USB veri bağlantısını ve yetkilendirmeyi doğrula. Kullanıcı talebiyle çalışan tarama, izin ve eski sonuç durumlarını ekle. Örnek veriler ile gerçek tarama sonuçlarını ayrı tut. Gerçek ağ kayıtlarını Git'e alma.

Git yerel olarak yönetiliyor. GitHub'a gönderim ve sürüm imzalama için kullanıcı kararı gerekiyor.


## Son kontrol

Lint sıfır hata ve 14 sürüm uyarısı bildirdi. APK v2 debug imzası doğrulandı. Manifest internet, konum veya Wi-Fi izni içermiyor.
