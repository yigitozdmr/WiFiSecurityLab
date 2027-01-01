# Durum · v1.0.0

[GitHub sürümü](https://github.com/yigitozdmr/WiFiSecurityLab/releases/tag/v1.0.0) · [Türkçe sürüm notları](RELEASE_NOTES.md) · [İmzalama kılavuzu](RELEASE.md)

## M11 · Sade arayüz (yayımlanmadı)

- Debug derlemesi ve 53 JVM testi geçti. Lint 0 hata ve 22 uyarı verdi. 15 uyarı kütüphane sürümleriyle ilgili. Kalanı çoğul biçim ve yazım önerileri ile bir Kotlin yazım önerisidir.
- Samsung SM-X400 tablette (Android 16, yatay) 28 cihaz testinin 26'sı geçti, 1'i kaldı, DeviceScanTest gerçek tarama kapalı olduğu için atlandı. Kalan risk filtresi testi, ekran dışında kalan filtre satırına dokunuyordu. Test satırı önce görünür alana getirecek şekilde düzeltildi ve tek başına yeniden koşulduğunda geçti. Tüm takım yeniden koşulmadı.
- Bu koşudan önceki bir deneme, tabletin ekranı kapalı olduğu için geçersiz sayıldı.
- Telefon görünümü tablette 360 × 740 dp'lik alanda, normal ve %200 yazı boyutuyla, açık ve koyu temada incelendi. Ayrı bir telefon veya emülatörde çalıştırılmadı.
- Yeni arayüzle gerçek tarama ve gerçek modemde düzeltme henüz denenmedi.

### Görsel düzeltmeler

- Ana düğmeler ve örnek etiketi sabitlendi, menüler ekran kenarına uzatıldı, modem menüsü numaralı listeye dönüştü, analiz renkleri ayrıldı.
- Debug derlemesi ve 53 JVM testi geçti. Lint 0 hata ve 22 uyarı verdi.
- Android 8.0 / API 26 emülatöründe telefon (480 × 853 dp) ve geniş pencere (1408 × 880 dp) düzenlerinde 31'er test çalıştırıldı. Her düzende 30 test geçti, DeviceScanTest gerçek tarama kapalı olduğu için atlandı.
- Samsung SM-X400 tablette (Android 16, yatay) etkilenen üç sınıftaki 22 test başlatıldı. 14 test geçti. Ekran zaman aşımıyla kapandığı için 8 test arayüze erişemeden kaldı ve sonuçları geçersiz sayıldı. Bu 8 test emülatörde geçti, tablette yeniden koşulmadı.
- API 37 emülatörü bellek yetersizliğinden açılmadı.

## M10 · Düzeltme rehberi (yayımlanmadı)

- Debug derlemesi ve 48 JVM testi geçti. Lint 0 hata ve 20 uyarı verdi. Önceki adıma göre 3 yeni uyarı var: Türkçe metinlerde iki hatalı yazım uyarısı ve bir Kotlin yazım önerisi.
- Samsung SM-X400 tablette (Android 16, yatay) 21 cihaz testinin ilk koşusunda 19'u geçti, 1'i kaldı, DeviceScanTest gerçek tarama kapalı olduğu için atlandı. Kalan layoutFitsWindow testi, aşağı kayan iki sütunlu bölümü kaydırmadan arıyordu. Test kaydırma adımıyla güncellendi ve tek başına yeniden koşulduğunda geçti. Tüm takım yeniden koşulmadı.
- Modem menüleri gerçek bir modemde denenmedi. Sorunlu bir gerçek ağda düzeltme ve tekrar kontrol akışı henüz doğrulanmadı.

## M9 · Benim ağım (yayımlanmadı)

- Debug derlemesi ve 41 JVM testi geçti. Lint 0 hata ve 17 uyarı verdi. 15 uyarı kütüphane sürümleriyle ilgili. Bu değişiklikten gelen 2 uyarı, sayı içeren metinlerde çoğul biçim önerisidir. Türkçede sayıdan sonra tekil biçim kullanıldığı için metinler korundu.
- Samsung SM-X400 tablette (Android 16, API 36) 19 cihaz testinden 18'i geçti. DeviceScanTest, gerçek tarama izni verilmediği için atlandı.
- Debug derlemesi imzalı 1.0.0 sürümünün yanına kuruldu. İmzalı sürümün APK özeti ve konum izinleri değişmedi.
- Proje sahibi aynı tablette bir telefonun erişim noktasına bağlıyken gerçek kontrolü çalıştırdı. Uygulama ağı tanıdı ve sorun bildirmedi. Tabletin bağlantısı ayrıca WPA3 olarak görüldü.
- Sorunlu bir gerçek ağ, çok bantlı bir ev modemi ve ayrı bir telefon ekranı henüz denenmedi.

## M8 doğrulaması

- Debug ve release derlemeleri geçti. 34 debug JVM testi başarılı. Bu projede ayrı testReleaseUnitTest görevi yok. Debug lint 0 hata ve 5 sürüm uyarısı verdi. Release lint sorun bildirmedi.
- API 26 emülatöründe telefon ve geniş pencere düzenlerinde 16’şar debug testi geçti. Koşu sonrasında emülatörün sistem arayüzü yanıt vermeme uyarısı gösterdi.
- Yerel APK sürüm kodu 8, minimum API 26, hedef API 37. ZIP hizalaması ve v2/v3 imzaları doğrulandı. Yayın sertifikası beklenen parmak iziyle eşleşti. Debug bayrağı yok.
- İmzalı APK ayrı ve temiz API 26 emülatörüne kuruldu. Örnek veriler, rapor önizlemesi, ağ listesi, 7/8 analiz kapsamı, parola ekranı ve eğitim seçimi doğrulandı. Aynı APK tekrar kuruldu ve açıldı. Bu test eski debug sürümünden geçişi kapsamaz.
- Çıktı `artifacts/WiFiSecurityLab-v1.0.0-release.apk`. SHA-256 değeri `e0549b76e6d0b304517373ab806e600239efc43f07b22078ebb633e79951606e`.

## M8 fiziksel cihaz ve erişilebilirlik doğrulaması

- Samsung tablet (Android 16, API 36) üzerinde önceki debug kurulumu ve uygulama içi verileri onayla kaldırıldı. İmzalı 1.0.0 temiz kuruldu. İlk açılışta 653 ms ölçüldü. Bu tek ölçüm performans kıyaslaması değildir. Kurulu APK ile yerel yayın çıktısının SHA-256 değerleri eşleşti.
- Doğrudan yayın uygulamasında örnek ağlar, 7/8 analiz kapsamı, rapor önizlemesi, parola üretimi, sekme değişiminde temizleme, eğitim seçimi ve geçmişin kapalı olduğu kontrol edildi. Örnek rapor metninin özeti referans dosyayla eşleşti. FLAG_SECURE parola ekranında etkin, özette devre dışıydı.
- Geçici konum izinleriyle gerçek Wi-Fi taraması ve cihaz raporu önizlemesi doğrulandı. Raporda örnek etiketi ve MAC adresi biçiminde değer görülmedi. Gerçek rapor kaydedilmedi. Konum izinleri kaldırıldı ve geçmiş kapalı bırakıldı.
- Yatay düzende 1408 × 880 dp ve sistem yazı ölçeği 1,15 ile Özet, rapor penceresi, Ağlar, Analiz, Parola ve Eğitim görünümlerinde 68 etkin tıklanabilir öğe gözlendi. Tekrarlanan gezinti öğeleri sayıya dahildir. Her öğe odaklanabilir durumdaydı, kendi üzerinde veya alt öğelerinde metin ya da açıklama vardı ve sınırları en az 48 × 48 dp idi.
- Samsung TalkBack ilk açılışta eğitim ekranını gösterdi. Uygulamaya dönülerek TalkBack servisi ve dokunarak keşif etkinliği doğrulandı. Sekme tuşuyla odak hareketi denendi. Kullanıcı uygulama etiketlerini anlaşılır duyduğunu bildirdi. Önceki erişilebilirlik ayarları geri yüklendi. Bu kontrol tüm ekranlarda sesli okuma sırasını veya tüm erişilebilirlik gereksinimlerini kapsamaz.

## İmzalama ve dağıtım

Yayın anahtarının bağımsız parolalı PKCS12 yedeği depo dışında oluşturuldu. Yedekten açılan özel anahtarla imzalanan rastgele test verisi asıl yayın sertifikasıyla doğrulandı. Yedek aynı bilgisayarda olduğundan ayrıca çevrimdışı kopya önerilir. Proje sahibi v1.0.0 için imzalı APK, SHA-256 dosyası ve Türkçe sürüm notlarının GitHub Releases üzerinden yayımlanmasını onayladı.

## Önceki sürüm · v0.9.0

M7 ile **Özet → Raporu önizle → TXT kaydet** akışı eklendi. Örnek rapor ve başarılı cihaz taraması farklı etiketlenir. Rapor ağ veya cihaz kimliği içermez. [Gizlilik notları](PRIVACY.md) kayıt hedefini ve [karar kaydı](DECISIONS.md) performans ile erişilebilirlik değişikliklerini açıklar.

## M7 doğrulaması

- 34 JVM testi geçti. 5.000 kurgusal kayıtla analiz nesnesinin yeniden kullanımı, rapor sayıları, maskeleme ve güncellik koşulları sınandı. Bu bir süre veya bellek ölçümü değildir.
- Android 8.0 / API 26 telefon (1080 × 1920 px) ve geniş pencere (1280 × 800 dp) düzenlerinde 16’şar test geçti.
- Android 17 / API 37 ilk telefon koşusunda uygulama başlatma zaman aşımı nedeniyle Android tarafından kapatıldı. Aynı sırada sistem uygulamalarında da yanıt vermeme olayları görüldü. Geniş pencerede (1280 × 800 dp) ve telefon tekrarında (1080 × 2400 px) 16’şar test geçti. İlk açılış sorununun kesin nedeni doğrulanmadı.
- API 26 belge seçicisinde örnek TXT kaydedildi. Önizlemeyle dosyanın 709 baytlık UTF-8 içeriği birebir eşleşti. Bu deneme, son kaynak erişimi düzeltmesinden önce yapıldı. Son derlemede önizleme ve iptal testleri tekrarlandı.
- Debug derlemesi başarılı. Lint 0 hata ve 5 sürüm uyarısı bildirdi. İmza doğrulandı. APK ve kurgusal TXT örneği yerelde artifacts klasöründe.

## M7 Samsung tablet doğrulaması

Android 16 / API 36 üzerinde uygulama verileri temizlenmeden v0.6.0 sürümünden v0.9.0 debug sürümüne geçildi. ReportTest, EducationLabTest, PasswordLabTest, HistoryDatabaseTest, HistoryUiTest ve NavigationTest sınıflarındaki 16 test 29,7 saniyede geçti.

- Android dosya seçicisinde iptal edildiğinde önizleme korundu. Yerel İndirilenler klasörüne kaydedilen 709 baytlık kurgusal UTF-8 raporun SHA-256 özeti önizlemeyle eşleşti. Test dosyası kaldırıldı.
- Başarılı gerçek tarama sonrasında cihaz raporu açıldı. Kaynak, puanlama ve öneri alanları doğrulandı. Önizlemede örnek etiketi veya MAC adresi biçiminde bir değer bulunmadı. Gerçek rapor dışa aktarılmadı.
- Tarama ve önizleme oturumunda gfxinfo 275 kareden 9 tanesini gecikmeli bildirdi (%3,27). 95. yüzdelik 11 ms idi. Bu tek debug oturumu karşılaştırmalı performans ölçümü değildir.
- Test paketi kaldırıldı. Başlangıçta açık olan konum izinleri ve kapalı olan geçmiş tercihi korundu. Uygulama boş özet ekranında bırakıldı.
- Bu sürümde ertelenen TalkBack kontrolü M8 fiziksel cihaz doğrulamasında gerçekleştirildi.

## Önceki sürüm · v0.6.0 Samsung tablet doğrulaması

Android 16 / API 36 üzerinde v0.2.0, uygulama verileri temizlenmeden v0.6.0 debug sürümüne güncellendi. Dikey pencere 880 × 1408 dp idi. İlk koşuda sistemin Wi-Fi ayarları öne gelince parola testi uygulama ekranına erişemedi. Baştan tekrarlanan koşuda 13 testin tamamı geçti. Ayrı çalıştırılan gerçek tarama testi de geçti.

- M3 için örnek verilerle risk filtreleri, puan gerekçeleri ve belirsiz protokol gösterimi sınandı.
- M4 için dağılımlar, örnek verilerin dışlanması, 30 özet sınırı ve onaylı silme sınandı. Geçici olarak açılan geçmişte tek gerçek tarama özeti uygulama yeniden açıldığında görüldü. Kapatma onayından sonra geçmişin boş olduğu doğrulandı ve kayıt kapalı bırakıldı.
- M5 için kurgusal girdilerle maskeleme denetimi, pencere koruma bayrağı, üretim ve oturum temizliği sınandı.
- M6 için iki seçenek karşılaştırıldı, üç senaryo tamamlandı, sıfırlama ve ekran yeniden oluşturulduğunda seçimin korunması sınandı.
- Konum izni reddi ve uygulama ayarlarından geri dönüş doğrulandı. Hassas ve yaklaşık konum izinleri kaldırıldı. Test paketi kaldırıldı, v0.6.0 tablette bırakıldı.
