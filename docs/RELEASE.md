# Android APK sürüm kılavuzu

## Derleme

PowerShell 7 ve Windows kullanılır. Android SDK Build Tools 36.0.0 ve JDK 25 kurulu olmalıdır. Gradle uygulama sürümünü ve APK dosyasını üretir. İmzalama ayrı bir yerel adımdır.

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug assembleRelease lintRelease assembleDebugAndroidTest
```

Derleme başarısızsa imzalamaya geçmeyin. Sürüm numarası ve artan sürüm kodunu `app/build.gradle.kts` içinde kontrol edin. Cihaz testlerinde yalnızca test için ayrılan emülatörü hedefleyin. Gerçek taramayı ayrıca onay olmadan çalıştırmayın.

## İmzalama

Yalnızca güvendiğiniz bir kaynak ağacından imzalayın. İmzalama dizini depo dışında tutulur. `release.p12` özel anahtarı, `password.dpapi` Windows hesabıyla korunan parolayı içerir. Anahtar takma adı `release`. Parola komut satırına yazılmaz. Betik parolayı geçici süreç ortamında Android aracına aktarır. Paylaşılan bilgisayarda çalışan diğer süreçlerin erişimini dikkate alın.

```powershell
$directory = Read-Host 'Yerel imzalama dizini'
.\scripts\Sign-Release.ps1 -SigningDirectory $directory
```

Betik paket adı, sürüm, debug bayrağı ve ZIP hizalamasını kontrol eder. İmzayı doğrular ve sertifikanın beklenen SHA-256 parmak izini denetler. Aynı isimdeki çıktının üzerine yazmaz. APK ve SHA-256 kontrol dosyası yerel `artifacts` klasörüne çıkar. Bu işlem GitHub veya mağazaya dosya yüklemez.

Beklenen yayın sertifikasının SHA-256 parmak izi

```text
D148A00AD557B12EF4F88CA7190C86D6D0AB8694560EA0660DEC4F7890684239
```

## Kurtarma ve güncelleme

Windows hesabı veya bilgisayar kaybedilirse DPAPI dosyasını başka bir makineye kopyalamak tek başına yeterli olmayabilir. Dağıtımdan önce aynı özel anahtarın bağımsız bir parolayla korunmuş çevrimdışı yedeğini hazırlayın. Parolayı ayrı bir güvenli yerde saklayın. Kurtarma denemesinde sertifika parmak izini karşılaştırın. Özel anahtarı veya parolayı kaynak kontrolüne, hata raporlarına veya sürüm eklerine koymayın.

Aynı uygulamayı güncellemek için uyumlu imza gerekir. Yayın APK’sı debug kurulumunun üzerine kurulamaz. Debug uygulamasını kaldırmak yerel geçmişi de silebilir. Önce ayrı bir test cihazı kullanın. Yeni bir anahtar oluşturmak mevcut imzalama kimliğini geri getirmez.

## Dağıtım öncesi kontrol

- İmzalı APK'yı temiz kurulumda açın. Örnek veri, rapor, parola ve eğitim ekranlarını deneyin.
- Telefon ve geniş pencere testlerini, TalkBack ile okuma sırasını ve fiziksel cihaz kontrollerini kaydedin.
- Dağıtılacak APK'nın imzasını ve SHA-256 değerini tekrar doğrulayın. Sürüm notlarında bilinen sınırlamaları belirtin.
- Yayın hedefi ve dosyaları için proje sahibinden onay alın. İmzalama, yayın onayı anlamına gelmez.

[Android uygulama imzalama](https://developer.android.com/studio/publish/app-signing) · [apksigner](https://developer.android.com/tools/apksigner) · [Windows parola koruması](https://learn.microsoft.com/powershell/module/microsoft.powershell.security/convertfrom-securestring)
