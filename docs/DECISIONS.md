# Teknik kararlar

- API 26 ve üzeri desteklenir. Compile ve target 37, AGP 9.4.0, Wrapper 9.6.0 ve JVM hedefi 17 seçildi. Dağıtım sağlama toplamı Wrapper yapılandırmasında sabittir.
- İlk sürümde tek uygulama modülü derleme ve bakım maliyetini azaltır. Bağımsız kullanım ortaya çıktığında paketleri modüllere ayır.
- Navigation Compose ile tek kök ekran ve üst düzey hedefler kullanılır. Geri hareketi özet ekranına döner.
- Oturumluk örnek veriler için veritabanı gerekmez. Kalıcı geçmiş M4 kapsamındadır.
- Doğrulanmamış güvenlik puanları gösterilmez. Protokol grafiği erişim noktası sayısını temsil eder.

- Android'in [tarama](https://developer.android.com/develop/connectivity/wifi/wifi-scan) ve [izin](https://developer.android.com/develop/connectivity/wifi/wifi-permissions) belgelerine göre startScan ve getScanResults için konum izni kullanılır. Bağlantı yönetimi yapılmadığından NEARBY_WIFI_DEVICES eklenmedi.
- startScan API 28'den beri kullanımdan kaldırılmak üzere işaretli. Kullanıcı isteğini desteklemek için çağrı yalnızca WifiScanner içinde tutulur. Sistem reddi tek başına kota ihlalinin kanıtı sayılmaz.
- Gerçek ve örnek veriler aynı arayüzü paylaşır. Mod değişimi eski veriyi ve devam eden isteği temizler. Sistem yanıt vermediğinde otomatik yenileme yapılmaz.
