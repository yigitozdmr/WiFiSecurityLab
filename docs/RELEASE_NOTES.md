# WiFi Security Lab v1.0.0

WiFi Security Lab, Android cihazınızda Wi-Fi ağlarının ilan ettiği güvenlik özelliklerini incelemenizi ve kurgusal senaryolarla pratik yapmanızı sağlayan Türkçe bir uygulamadır.

**Android 8.0 (API 26) ve üzeri** · Sürüm kodu 8 · Paket `dev.wifisecuritylab.app`

## Kurulum

1. [İmzalı APK’yı indirin](https://github.com/yigitozdmr/WiFiSecurityLab/releases/download/v1.0.0/WiFiSecurityLab-v1.0.0-release.apk). Kurulum için kaynak kod arşivleri gerekmez.
2. Dosyanın SHA-256 değerini [sağlama dosyasıyla](https://github.com/yigitozdmr/WiFiSecurityLab/releases/download/v1.0.0/WiFiSecurityLab-v1.0.0-release.apk.sha256) karşılaştırın. Değerler farklıysa dosyayı kurmayın.
3. APK’yı Android cihazınızda açın. İlk denemede **Örnekleri göster** seçeneğiyle konum izni vermeden uygulamayı keşfedebilirsiniz.

**Önceki debug sürümlerini kullananlar için** — Yayın sürümünün imzası farklıdır. Android, debug kurulumunun üzerine doğrudan güncellemeye izin vermez. Uygulamayı kaldırmak yerel tarama geçmişini ve ayarları siler.

## Bu sürümde

- **Ağlar ve analiz** — Sinyal gücünü, kanalı, frekans bandını ve ilan edilen koruma türünü inceleyin. Risk düzeyine göre filtreleyin ve puanın gerekçesini okuyun.
- **Özet ve geçmiş** — Risk ve sinyal dağılımlarını görüntüleyin. Geçmiş varsayılan olarak kapalıdır. Açarsanız son 30 başarılı taramanın zamanı ve toplu sayaçları cihazda tutulur.
- **Parola laboratuvarı** — Kurgusal örneklerde yaygın kalıpları inceleyin veya rastgele parola üretin. Uygulama parolaları kaydetmez.
- **Güvenlik eğitimi** — Üç kurgusal senaryoda savunma kararlarını karşılaştırın. Eğitim gerçek ağlara bağlanmaz.
- **Raporlar** — Ağ adlarını, BSSID’leri ve parolaları içermeyen özeti önizleyin. Yalnızca isterseniz TXT olarak kaydedin.

## Gizlilik ve sınırlar

Gerçek taramayı kullanıcı başlatır. Android tarama için hassas konum izni ister. Uygulama GPS koordinatı okumaz ve internet izni istemez. Android veya cihaz üreticisi tarama sıklığını sınırlayabilir. Raporlar tarama zamanını içerebilir. Seçtiğiniz hedef klasör bulutla eşitlenebilir.

Puanlar erişim noktalarının ilan ettiği özelliklere dayanır. Bir ağın güvenli olduğunu garanti etmez.

## Doğrulama

İmzalı APK temiz Android 8.0 emülatöründe ve Android 16 yüklü Samsung tablette denendi. Fiziksel cihazda gerçek tarama, rapor önizleme ve TalkBack kontrolleri yapıldı. Ayrıntılar [test kaydında](https://github.com/yigitozdmr/WiFiSecurityLab/blob/v1.0.0/docs/STATUS.md) yer alıyor.

**APK SHA-256**

```text
e0549b76e6d0b304517373ab806e600239efc43f07b22078ebb633e79951606e
```

[Veri kullanımı](https://github.com/yigitozdmr/WiFiSecurityLab/blob/v1.0.0/docs/PRIVACY.md) · [İmza ve sertifika doğrulama](https://github.com/yigitozdmr/WiFiSecurityLab/blob/v1.0.0/docs/RELEASE.md)
