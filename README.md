# WiFi Security Lab

Android için çevrimdışı Wi-Fi güvenliği eğitim ve değerlendirme uygulaması. Wi-Fi taramasını kullanıcı başlatır. Uygulama erişim noktalarını, sinyal gücünü, bant ve kanal dağılımını ve ilan edilen protokolleri gösterir. Parola laboratuvarı taramadan bağımsız çalışır.

## Çalıştırma

Android Studio ile proje kökünü açın. SDK Platform 37, Build Tools 36.0.0 ve JDK 25 kullanın. SDK yolunu ANDROID_HOME veya yerel local.properties içinde belirtin. İlk çalıştırma bağımlılıkları indirir.

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug
adb devices
.\gradlew.bat connectedDebugAndroidTest
```

Son komut bağlı ve yetkilendirilmiş bir Android cihaz veya emülatör gerektirir. APK çıktısı `app/build/outputs/apk/debug/app-debug.apk` konumundadır. Minimum Android sürümü 8.0 (API 26).

## Uygulama turu

Özet ekranında Wi-Fi tara düğmesine basıp hassas konum izni verin. Wi-Fi ve konum hizmetleri açık olmalıdır. Ağlar ekranında bant ya da sıralama seçin. Ayrıntılar için bir satıra dokunun. Kanal dağılımı birincil kanaldaki erişim noktalarını sayar. Temizle düğmesi sonuçları bellekten kaldırır.

İzin vermeden denemek için Örnekleri göster düğmesini kullanın. Bu modda yalnızca kurgusal veriler görüntülenir. Cihaz moduna dönüş tarama başlatmaz.

Analiz sekmesinde risk düzeyine göre filtreleyin ve **Bulguyu incele** ile gözlem, puan gerekçesi ve öneriyi açın. Örneklerde Lab • Mira eski bir şifreleme seçeneğinin etkisini gösterir. Lab • Ay için protokol belirsizdir. [Puanlama kuralları](docs/DECISIONS.md#protokol-puanı) yalnızca ilan edilen kablosuz korumayı kapsar.

Özet sayfasında risk, protokol ve sinyal dağılımlarını inceleyin. Sağ üstteki saat simgesinden veya Ayarlar → Tarama geçmişi üzerinden kayıt tercihini yönetin. Geçmiş ilk açılışta kapalıdır. Açıldığında son 30 başarılı cihaz taramasının zamanı ve toplu sayıları saklanır. Örnek modundaki veriler kaydedilmez.

Tarama ekranında **Temizle** sonucun bellekteki ayrıntılarını kaldırır. Geçmiş ekranından tek kayıt veya tüm kayıtlar ayrıca silinebilir. Tümünü silmek kayıt tercihini değiştirmez. Geçmişi kapatmayı onaylamak tüm özetleri de siler.

## Parola laboratuvarı

**Parola** sekmesinde kurgusal bir örnek girin. Uzunluk ve farklı karakter sayısını, bulunan kalıpları ve önerileri inceleyin. Wi-Fi veya konum izni gerekmez. Gerçek hesap bilgilerinizi kullanmayın.

16, 20, 24 veya 32 karakter seçip **Parola üret** düğmesine dokunun. Bu işlem mevcut girdiyi değiştirir. Sonucu **Göster** ile inceleyin. Üretim yöntemine dayanan teorik entropi ve varsayımsal süre yalnızca uygulamanın ürettiği değer için gösterilir. **Temizle** ile yeniden metin girebilirsiniz. Başka sekmeye geçmek veya uygulamadan ayrılmak parolayı temizler.

## Test sınırları

Standart cihaz testleri gerçek taramayı atlar. Fiziksel tarama testi yalnızca yetkilendirilmiş, test sonrası kaldırılabilir bir kurulumda `-Pandroid.testInstrumentationRunnerArguments.liveScan=true` ile etkinleştirilir. Bu test konum izni verir. Testin ardından izinlerin kaldırıldığını doğrulayın. Gerçek ağ kayıtlarını paylaşmayın.

[Durum](docs/STATUS.md) · [Yol haritası](docs/ROADMAP.md) · [Mimari](docs/ARCHITECTURE.md) · [Gizlilik](docs/PRIVACY.md) · [Güvenlik](SECURITY.md)
