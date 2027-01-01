# WiFi Security Lab

Android için çevrimdışı Wi-Fi güvenliği eğitim ve değerlendirme uygulaması. Wi-Fi taramasını kullanıcı başlatır. Uygulama erişim noktalarını, sinyal gücünü, bant ve kanal dağılımını ve ilan edilen protokolleri gösterir. Parola laboratuvarı taramadan bağımsız çalışır.

[**v1.0.0 sürümünü indir**](https://github.com/yigitozdmr/WiFiSecurityLab/releases/tag/v1.0.0) · [Türkçe sürüm notları](docs/RELEASE_NOTES.md)

## Çalıştırma

Android Studio ile proje kökünü açın. SDK Platform 37, Build Tools 36.0.0 ve JDK 25 kullanın. SDK yolunu ANDROID_HOME veya yerel local.properties içinde belirtin. İlk çalıştırma bağımlılıkları indirir.

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug
adb devices
.\gradlew.bat connectedDebugAndroidTest
```

Son komut bağlı ve yetkilendirilmiş bir Android cihaz veya emülatör gerektirir. APK çıktısı `app/build/outputs/apk/debug/app-debug.apk` konumundadır. Minimum Android sürümü 8.0 (API 26).

## Yayın APK’sı

İmzalı APK hazırlama, sertifika doğrulama, yedekleme ve dağıtım adımları [sürüm kılavuzunda](docs/RELEASE.md). Debug ve yayın paketleri farklı anahtarlarla imzalanır. Mevcut debug kurulumunu ve geçmişini korumak için yayın paketini ayrı bir cihazda doğrulayın.

## Uygulama turu

Evinizin Wi-Fi’ına bağlanın. Özet ekranında **Ağımı kontrol et** düğmesine basıp hassas konum izni verin. Wi-Fi ve konum hizmetleri açık olmalıdır. **Benim ağım** bölümü bağlı olduğunuz ağı tanır ve bulduğu sorunları nedeni ve çözüm önerisiyle listeler. Aynı adı kullanan erişim noktaları birlikte kontrol edilir. Sonuç yalnızca ilan edilen ayarları kapsar. Wi-Fi parolasının gücünü, modemin yönetim parolasını ve güncellemelerini ölçmez.

**Bu ağ sizin mi?** sorusuna **Evet** derseniz modem sayfasını açma düğmesi ve modeminize göre menü adımları görünür. Ayarı değiştirdikten sonra **Düzelttim, tekrar kontrol et** düğmesine basın. Uygulama önceki kontrole göre artık görünmeyen sorunları yazar. Yurt, okul, iş yeri ve kafe ağlarında **Hayır** derseniz modem adımları yerine o ağda kendinizi koruma önerileri görünür.

Ağlar ekranında bant ya da sıralama seçin. Ayrıntılar için bir satıra dokunun. Kanal dağılımı birincil kanaldaki erişim noktalarını sayar. Temizle düğmesi sonuçları bellekten kaldırır.

İzin vermeden denemek için Örnekleri göster düğmesini kullanın. Bu modda yalnızca kurgusal veriler görüntülenir. Cihaz moduna dönüş tarama başlatmaz.

Analiz sekmesinde risk düzeyine göre filtreleyin ve **Bulguyu incele** ile gözlem, puan gerekçesi ve öneriyi açın. Örneklerde Lab • Mira eski bir şifreleme seçeneğinin etkisini gösterir. Lab • Ay için protokol belirsizdir. [Puanlama kuralları](docs/DECISIONS.md#protokol-puanı) yalnızca ilan edilen kablosuz korumayı kapsar.

Özet sayfasında risk, protokol ve sinyal dağılımlarını inceleyin. Sağ üstteki saat simgesinden veya Ayarlar → Tarama geçmişi üzerinden kayıt tercihini yönetin. Geçmiş ilk açılışta kapalıdır. Açıldığında son 30 başarılı cihaz taramasının zamanı ve toplu sayıları saklanır. Örnek modundaki veriler kaydedilmez.

Tarama ekranında **Temizle** sonucun bellekteki ayrıntılarını kaldırır. Geçmiş ekranından tek kayıt veya tüm kayıtlar ayrıca silinebilir. Tümünü silmek kayıt tercihini değiştirmez. Geçmişi kapatmayı onaylamak tüm özetleri de siler.

## Maskelenmiş rapor

**Özet → Örnekleri göster → Raporu önizle** ile örnek raporu inceleyin. Cihaz modunda bu düğme yalnızca sonuç içeren başarılı taramadan sonra görünür. Yenileme sürerken veya başarısız olduğunda önceki verilerden rapor alınamaz.

**TXT kaydet** ile Android dosya seçicisini açın. Hedefi seçip kaydı onaylayın. Önizlenen metin UTF-8 olarak yazılır. İptal ederseniz önizlemeye dönersiniz. Kaydedilen dosyayı geçmiş ekranından silemezsiniz. [Gizlilik notlarını](docs/PRIVACY.md) inceleyin.

## Parola laboratuvarı

**Parola** sekmesinde kurgusal bir örnek girin. Uzunluk ve farklı karakter sayısını, bulunan kalıpları ve önerileri inceleyin. Wi-Fi veya konum izni gerekmez. Gerçek hesap bilgilerinizi kullanmayın.

16, 20, 24 veya 32 karakter seçip **Parola üret** düğmesine dokunun. Bu işlem mevcut girdiyi değiştirir. Sonucu **Göster** ile inceleyin. Üretim yöntemine dayanan teorik entropi ve varsayımsal süre yalnızca uygulamanın ürettiği değer için gösterilir. **Temizle** ile yeniden metin girebilirsiniz. Başka sekmeye geçmek veya uygulamadan ayrılmak parolayı temizler.

## Android Studio ile deneme

1. **File → Open** ile `settings.gradle.kts` dosyasını içeren proje klasörünü açın. Gradle eşitlemesini bekleyin.
2. **Tools → Device Manager** içinden bir sanal cihaz başlatın. Üst araç çubuğunda **app** yapılandırmasını ve cihazı seçip **Run ▶** düğmesine basın.
3. **Örnekleri göster** ile tarama izni vermeden Özet, Ağlar ve Analiz ekranlarını deneyin. **Eğitim** ekranına örnek modunu açmadan da girebilirsiniz.
4. Otomatik test için proje görünümünde `app/src/androidTest/java/dev/wifisecuritylab/app/EducationLabTest.kt` dosyasını açın. Sınıf yanındaki yeşil üçgenden **Run** seçin. İki testin de geçtiğini kontrol edin. `app/src/test` altındaki birim testleri için emülatör gerekmez.

[Emülatörü çalıştırma](https://developer.android.com/studio/run/emulator) · [Android Studio test kılavuzu](https://developer.android.com/studio/test/test-in-android-studio)

## Güvenlik eğitimi

**Eğitim** sekmesinde kurgusal bir olay seçin. Kaba kuvvet senaryosunda önce **Yalnızca bildirim gönder** seçeneğine, ardından **Deneme sıklığını sınırla** seçeneğine dokunun. İki sonucun nasıl değiştiğini karşılaştırın. **Sonraki senaryo** henüz çözülmeyen bir olaya geçer. Sözlük saldırısı ve WPA2/WPA3 senaryolarını da çözün. **Baştan başla** bütün seçimleri temizler.

Senaryolar parola girişi, tarama veya ağ bağlantısı gerektirmez. İlerleme eğitim ekranına aittir ve sekmeden çıkıldığında sıfırlanır.

## Test sınırları

Standart cihaz testleri gerçek taramayı atlar. Fiziksel tarama testi yalnızca yetkilendirilmiş, test sonrası kaldırılabilir bir kurulumda `-Pandroid.testInstrumentationRunnerArguments.liveScan=true` ile etkinleştirilir. Bu test konum izni verir. Testin ardından izinlerin kaldırıldığını doğrulayın. Gerçek ağ kayıtlarını paylaşmayın.

[Durum](docs/STATUS.md) · [Yol haritası](docs/ROADMAP.md) · [Mimari](docs/ARCHITECTURE.md) · [Gizlilik](docs/PRIVACY.md) · [Güvenlik](SECURITY.md)
