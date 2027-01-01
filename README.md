# WiFi Security Lab

Android için çevrimdışı Wi-Fi güvenliği eğitim ve değerlendirme uygulaması. Wi-Fi taramasını kullanıcı başlatır. Uygulama erişim noktalarını, sinyal gücünü, bant ve kanal dağılımını ve ilan edilen protokolleri gösterir. Parola aracı taramadan bağımsız çalışır.

[**v1.0.0 sürümünü indir**](https://github.com/yigitozdmr/WiFiSecurityLab/releases/tag/v1.0.0) · [Türkçe sürüm notları](docs/RELEASE_NOTES.md)

## Çalıştırma

Android Studio ile proje kökünü açın. SDK Platform 37, Build Tools 36.0.0 ve JDK 25 kullanın. SDK yolunu ANDROID_HOME veya yerel local.properties içinde belirtin. İlk çalıştırma bağımlılıkları indirir.

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug
adb devices
.\gradlew.bat connectedDebugAndroidTest
```

Son komut bağlı ve yetkilendirilmiş bir Android cihaz veya emülatör gerektirir. APK çıktısı `app/build/outputs/apk/debug/app-debug.apk` konumundadır. Minimum Android sürümü 8.0 (API 26). Debug derlemesi cihazda **WiFi Lab (deneme)** adıyla görünür.

## Yayın APK’sı

İmzalı APK hazırlama, sertifika doğrulama, yedekleme ve dağıtım adımları [sürüm kılavuzunda](docs/RELEASE.md). Debug ve yayın paketleri farklı anahtarlarla imzalanır. Mevcut debug kurulumunu ve geçmişini korumak için yayın paketini ayrı bir cihazda doğrulayın.

## Uygulama turu

Uygulamanın üç sekmesi vardır: **Ağım**, **Çevrem** ve **Araçlar**. Renkler telefonun açık veya koyu temasını izler.

**Ağım.** Evinizin Wi-Fi’ına bağlanın, **Kontrol et** düğmesine basın ve hassas konum izni verin. Wi-Fi ve konum açık olmalıdır. Uygulama bağlı olduğunuz ağı tanır ve bulduğu sorunları listeler. Nedenini görmek için bir satıra dokunun. Aynı adı kullanan erişim noktaları birlikte kontrol edilir. Sonuç yalnızca ilan edilen ayarları kapsar. Wi-Fi parolasının gücünü, modemin yönetim parolasını ve güncellemelerini ölçmez.

**Bu ağ senin mi?** sorusuna **Evet** derseniz **Düzeltmeye başla** düğmesi modeminize göre adımları tek tek gösterir. Son adımdaki **Tekrar kontrol et** yeni bir tarama başlatır ve düzelen sorunları yazar. Yurt, okul, iş yeri ve kafe ağlarında **Hayır** derseniz modem adımları yerine korunma önerileri görünür.

**Çevrem → Ağlar.** Bant seçin veya adları A-Z sıralayın. Sinyal değeri, kanal ve frekans için bir satıra dokunun. **Temizle** sonuçları bellekten kaldırır.

**Çevrem → Analiz.** Risk, protokol, sinyal ve kanal dağılımlarını inceleyin. Risk düzeyine göre filtreleyin. **Ayrıntı** ile gözlemi, puan gerekçesini ve öneriyi açın. Kanal dağılımı birincil kanaldaki erişim noktalarını sayar. [Puanlama kuralları](docs/DECISIONS.md#protokol-puanı) yalnızca ilan edilen kablosuz korumayı kapsar.

**Örnek veri.** İzin vermeden denemek için **Örnek sonucu gör** seçeneğini kullanın. Bu modda yalnızca kurgusal veriler görünür ve **Örnek veri** etiketi gösterilir. Lab • Mira eski bir şifreleme seçeneğinin etkisini gösterir. Lab • Ay için protokol belirsizdir. **Örnekten çık** tarama başlatmaz.

**Araçlar → Geçmiş.** Geçmiş ilk açılışta kapalıdır. Açıldığında son 30 başarılı cihaz taramasının zamanı ve toplu sayıları saklanır. Örnek veriler kaydedilmez. Tek kayıt veya tüm kayıtlar silinebilir. Tümünü silmek kayıt tercihini değiştirmez. Geçmişi kapatmayı onaylamak tüm özetleri de siler.

## Maskelenmiş rapor

**Örnek sonucu gör → Çevrem → Analiz → Raporu önizle** ile örnek raporu inceleyin. Cihaz modunda bu düğme yalnızca sonuç içeren başarılı taramadan sonra görünür. Yenileme sürerken veya başarısız olduğunda önceki verilerden rapor alınamaz.

**TXT kaydet** ile Android dosya seçicisini açın. Hedefi seçip kaydı onaylayın. Önizlenen metin UTF-8 olarak yazılır. İptal ederseniz önizlemeye dönersiniz. Kaydedilen dosyayı geçmiş ekranından silemezsiniz. [Gizlilik notlarını](docs/PRIVACY.md) inceleyin.

## Parola aracı

**Araçlar → Güçlü parola oluştur** ekranında 16, 20, 24 veya 32 karakter seçip **Parola üret** düğmesine dokunun. Bu işlem mevcut girdiyi değiştirir. Sonucu **Göster** ile inceleyin. Üretim yöntemine dayanan teorik entropi ve varsayımsal süre yalnızca uygulamanın ürettiği değer için gösterilir.

Kendi örneğinizi yazmak için **Temizle** düğmesine basın ve kurgusal bir metin girin. Uzunluk, farklı karakter sayısı, bulunan kalıplar ve öneriler görünür. Wi-Fi veya konum izni gerekmez. Gerçek hesap bilgilerinizi kullanmayın. Ekrandan çıkmak veya uygulamadan ayrılmak parolayı temizler.

## Android Studio ile deneme

1. **File → Open** ile `settings.gradle.kts` dosyasını içeren proje klasörünü açın. Gradle eşitlemesini bekleyin.
2. **Tools → Device Manager** içinden bir sanal cihaz başlatın. Üst araç çubuğunda **app** yapılandırmasını ve cihazı seçip **Run ▶** düğmesine basın.
3. **Örnek sonucu gör** ile tarama izni vermeden Ağım ve Çevrem ekranlarını deneyin. **Araçlar → Kendini dene** ekranına örnek modunu açmadan da girebilirsiniz.
4. Otomatik test için proje görünümünde `app/src/androidTest/java/dev/wifisecuritylab/app/EducationLabTest.kt` dosyasını açın. Sınıf yanındaki yeşil üçgenden **Run** seçin. İki testin de geçtiğini kontrol edin. `app/src/test` altındaki birim testleri için emülatör gerekmez.

[Emülatörü çalıştırma](https://developer.android.com/studio/run/emulator) · [Android Studio test kılavuzu](https://developer.android.com/studio/test/test-in-android-studio)

## Güvenlik eğitimi

**Araçlar → Kendini dene** ekranında kurgusal bir olay seçin. Kaba kuvvet senaryosunda önce **Yalnızca bildirim gönder** seçeneğine, ardından **Deneme sıklığını sınırla** seçeneğine dokunun. İki sonucun nasıl değiştiğini karşılaştırın. **Sonraki senaryo** henüz çözülmeyen bir olaya geçer. Sözlük saldırısı ve WPA2/WPA3 senaryolarını da çözün. **Baştan başla** bütün seçimleri temizler.

Senaryolar parola girişi, tarama veya ağ bağlantısı gerektirmez. İlerleme bu ekrana aittir ve ekrandan çıkıldığında sıfırlanır.

## Test sınırları

Standart cihaz testleri gerçek taramayı atlar. Fiziksel tarama testi yalnızca yetkilendirilmiş, test sonrası kaldırılabilir bir kurulumda `-Pandroid.testInstrumentationRunnerArguments.liveScan=true` ile etkinleştirilir. Bu test konum izni verir. Testin ardından izinlerin kaldırıldığını doğrulayın. Gerçek ağ kayıtlarını paylaşmayın.

[Durum](docs/STATUS.md) · [Yol haritası](docs/ROADMAP.md) · [Mimari](docs/ARCHITECTURE.md) · [Gizlilik](docs/PRIVACY.md) · [Güvenlik](SECURITY.md)
