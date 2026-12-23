# Durum · v0.2.0

M2'de cihaz üzerinde kullanıcı tarafından başlatılan Wi-Fi taraması eklendi. Gerçek veriler varsayılan mod, demo ayrı ve isteğe bağlıdır. Tek seferlik tarama, yenileme, temizleme, bant filtreleri, sinyal veya ad sıralaması, ağ ayrıntıları ve kanal dağılımı kullanılabilir. Analiz henüz yalnızca protokol özetini ve açık ağ uyarısını içerir.

## Doğrulama

- Gradle 9.6.0, JDK 25 ve API 37 ile debug APK üretildi. On JVM testi geçti. Lint sıfır hata ve 14 bağımlılık sürümü uyarısı bildirdi.
- Android 16 (API 36) Samsung SM-X400 fiziksel tablette beş test geçti. İzinli tarama en az bir yeni gözlem getirdi ve temizleme denendi. Örnek veriler, navigasyon ve filtreler doğrulandı. 360 × 740 dp pencere aynı tablette test edildi.
- İlk koşuda ekran kilidi Compose testlerinin arayüze erişimini engelledi. Test sırasında ekranın açık ve kilitsiz kalması gerekir.
- Gerçek tarama testi için izin test altyapısı tarafından verildi. Manuel izin penceresi, konum veya Wi-Fi kapalıyken davranış, üretici kaynaklı kota reddi, eski Android sürümleri ve ayrı bir fiziksel telefon bu sürümde doğrulanmadı. Kota ve eski sonuç durumları için JVM testleri var.
- Debug APK çıktı dizini artifacts/. Ağ adları ve donanım adresleri sürüm belgelerine eklenmez.

## Sırada

M3 kapsamında protokol sınıflandırmasını genişlet, gözlemlerle çıkarımları ayır, puan ağırlıklarını ve belirsizlikleri test et. Gerçek ağ kimliklerini kaydetme. Samsung üzerinde izin reddi ve ayarlardan dönüş senaryolarını ayrıca doğrula.

Git yerel olarak yönetiliyor. GitHub'a gönderim ve yayın imzalama için kullanıcı kararı gerekiyor.
