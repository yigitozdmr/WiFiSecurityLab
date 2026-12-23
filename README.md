# WiFi Security Lab

Android için çevrimdışı Wi-Fi güvenliği eğitim ve değerlendirme uygulaması. İlk sürüm altı kurgusal erişim noktası üzerinden protokol dağılımı, kanal ve sinyal bilgilerini gösterir. Gerçek tarama ve parola girişi henüz yoktur.

## Çalıştırma

Android Studio ile proje kökünü açın. SDK Platform 37, Build Tools 36.0.0 ve JDK 25 kullanın. SDK yolunu ANDROID_HOME veya yerel local.properties içinde belirtin. İlk çalıştırma bağımlılıkları indirir.

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug
adb devices
.\gradlew.bat connectedDebugAndroidTest
```

Son komut bağlı ve yetkilendirilmiş bir Android cihaz veya emülatör gerektirir. APK çıktısı `app/build/outputs/apk/debug/app-debug.apk` konumundadır. Minimum Android sürümü 8.0 (API 26).

## Uygulama turu

Özet ekranında protokol grafiğini ve en güçlü sinyali inceleyin. Ağlar sekmesinde tüm örnekleri görün. Analiz ekranı açık ağla ilgili gözlemi ve öneriyi ayırır. Dişli simgesinden örnekleri kapatıp boş durumu deneyin. Parola ve Eğitim sayfaları geliştirme durumunu gösterir.

[Durum](docs/STATUS.md) · [Yol haritası](docs/ROADMAP.md) · [Mimari](docs/ARCHITECTURE.md) · [Gizlilik](docs/PRIVACY.md) · [Güvenlik](SECURITY.md)
