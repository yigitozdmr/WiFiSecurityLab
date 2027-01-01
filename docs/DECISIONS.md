# Teknik kararlar

- API 26 ve üzeri desteklenir. Compile ve target 37, AGP 9.4.0, Wrapper 9.6.0 ve JVM hedefi 17 seçildi. Dağıtım sağlama toplamı Wrapper yapılandırmasında sabittir.
- İlk sürümde tek uygulama modülü derleme ve bakım maliyetini azaltır. Bağımsız kullanım ortaya çıktığında paketleri modüllere ayır.
- Navigation Compose ile tek kök ekran ve üst düzey hedefler kullanılır. Geri hareketi özet ekranına döner.
- Oturumluk örnek veriler için veritabanı gerekmez. Kalıcı geçmiş M4 kapsamındadır.
- Doğrulanmamış güvenlik puanları gösterilmez. Protokol grafiği erişim noktası sayısını temsil eder.

- Android'in [tarama](https://developer.android.com/develop/connectivity/wifi/wifi-scan) ve [izin](https://developer.android.com/develop/connectivity/wifi/wifi-permissions) belgelerine göre startScan ve getScanResults için konum izni kullanılır. Bağlantı yönetimi yapılmadığından NEARBY_WIFI_DEVICES eklenmedi.
- startScan API 28'den beri kullanımdan kaldırılmak üzere işaretli. Kullanıcı isteğini desteklemek için çağrı yalnızca WifiScanner içinde tutulur. Sistem reddi tek başına kota ihlalinin kanıtı sayılmaz.
- Gerçek ve örnek veriler aynı arayüzü paylaşır. Mod değişimi eski veriyi ve devam eden isteği temizler. Sistem yanıt vermediğinde otomatik yenileme yapılmaz.

## Protokol puanı

M3 için seçilen puanlar ürün içi karşılaştırma ölçeğidir. İhlal olasılığı, sertifika veya bağlantının fiilen kullandığı protokol hakkında sonuç vermez. İlan edilen koruma açısından düşük riskli bir kayıt bile zayıf bir parolaya veya eski cihaz yazılımına sahip olabilir.

| İlan edilen profil | Başlangıç puanı | Yorum |
| --- | ---: | --- |
| Açık | 0 | Wi-Fi katmanında şifreleme yok |
| WEP | 10 | Güncel koruma için yetersiz |
| WPA | 30 | İlk nesil uyumluluk seçeneği |
| OWE | 60 | Şifreleme var, erişim noktası kimliği doğrulanmıyor |
| WPA2 Kişisel | 80 | Parola ve yapılandırma bilinmiyor |
| WPA2 / WPA3 | 85 | Eski cihazlar WPA2 ile bağlanabilir |
| WPA3 Kişisel | 100 | Ölçekteki en yüksek protokol seviyesi |
| Kurumsal, açık / OWE geçişi, belirsiz | — | Sertifika denetimi, kullanılan mod veya protokol belirsiz |

WPA ya da TKIP seçeneği de ilan edildiğinde puan en fazla 35 olur. İkisi birden varsa sınır yalnızca bir kez uygulanır. Böylece birden çok seçenek aynı eski koruma için çifte kesinti oluşturmaz. Puanı olmayan kayıtlar için sayısal sonuç üretilmez. RSSI, SSID ve kanal kararları etkilemez.

0–24 kritik, 25–49 yüksek, 50–74 orta, 75–89 iyileştirilebilir, 90–100 düşük risk olarak gösterilir. Komşu ağlardan tek bir genel güvenlik puanı hesaplanmaz.

Protokol ayrımları için [Android WPA3 ve Enhanced Open](https://source.android.com/docs/core/connect/wifi-wpa3-owe), [RFC 8110](https://www.rfc-editor.org/info/rfc8110/) ve [Apple yönlendirici önerileri](https://support.apple.com/en-us/102766) kullanıldı. Bu kaynaklar sayısal eşikleri tanımlamaz.

## M4 geçmiş ve dashboard

- Kullanıcı tercihine göre geçmiş varsayılan olarak kapalıdır. Etkinleştirildikten sonra son 30 başarılı cihaz taraması tutulur. Boş ama başarılı tarama sıfır olarak kaydedilir. Eski sonuç, başarısız istek ve demo kayıt oluşturmaz.
- Zaman ve toplu sayaçlar yeterlidir. Ham ağ kimlikleri ve maskelenmiş kopyaları dahil hiçbir ağ tanımlayıcısı saklanmaz. Açık ağ sayısı kritik veya yüksek risk toplamıyla kesişebilir. Bu değerler toplanmamalıdır.
- Room 2.8.4 ve KSP kullanılır. Tercih ve özetler aynı veritabanında tutulur. Böylece geçmişin kapatılması ve mevcut kayıtların silinmesi tek işlemde yapılır. Cihaz saati değişse bile saklama sırası otomatik artan kayıt kimliğiyle korunur.
- Tekil silme ve tüm kayıtları silme onay gerektirir. Tümünü silme kayıt tercihini açık bırakır. Geçmişi kapatma onayı tüm özetleri de kaldırır.
- Sinyal sınıflandırması mevcut satır simgeleriyle aynı eşikleri kullanır. Güçlü değerler en az −50 dBm, iyi değerler −65 ile −51 dBm, orta değerler −75 ile −66 dBm arasındadır. Daha düşük değerler zayıf gösterilir. Bu sunum eşikleri güvenlik puanına etki etmez.

## M5 parola değerlendirmesi

- Uzunluk Unicode kod noktalarıyla ölçülür. Boşluklar kesilmez. Giriş maliyetini sınırlamak için en fazla 256 UTF-16 birimi alınır. 15 karakter hedefi, [NIST SP 800-63B-4](https://pages.nist.gov/800-63-4/sp800-63b.html) tek faktörlü parola rehberinden alınmıştır. Laboratuvar bir kimlik doğrulama servisi değildir ve yönlendirici uyumluluğunu denetlemez.
- Boş alan değerlendirilmez. Sekizden kısa, yalnızca boşluk içeren, yaygın örneklerle eşleşen veya tekrarlı girdiler zayıf olarak işaretlenir. Diğer kısa girdiler, yıl benzeri sayılar ve sıralı diziler için iyileştirme önerilir. Bu kurallar yerel sezgiseldir. Karakter sınıfı zorunluluğu, uzaktan sızıntı sorgusu veya güvenlik garantisi yoktur.
- [SecureRandom](https://developer.android.com/reference/java/security/SecureRandom) 64 benzersiz ASCII sembolünden seçim yapar. Rastgele seçilen her konum 6 bit verir. Varsayımsal süre saniyede bir farklı tahmin kabul eder. Tahmin modeli gerçek bir ağ, hedef, ekipman veya parola doğrulayıcısı kullanmaz. Manuel girdiler için entropi ya da süre çıkarılmaz.
- [FLAG_SECURE](https://developer.android.com/security/fraud-prevention/activities) yalnızca laboratuvar açıkken uygulanır. Eski Android sürümlerinde koruma cihaza göre değişebilir.

## M6 savunma eğitimi

- Üç kurgusal olayda kullanıcı iki önlemin etkisini karşılaştırır. Sonuçlar önceden yazılmıştır. Uygulama parola adayı üretmez veya sınamaz, ağlara bağlanmaz, tarama bulgularını ve parola ekranını girdi olarak kullanmaz.
- Bir senaryonun son seçimi önerilen önlemse ilerlemeye bir eklenir. Seçimi değiştirmek sonucu günceller. Sayaç gerçek ağ riskini ölçmez. WPA3 tercihi, tüm cihazların desteklediği örneğe özgüdür.
- Yalnızca senaryo ve seçenek kimlikleri ekranın kayıtlı durumunda korunur. Sekmeden ayrılınca eğitim oturumu sona erer. Room şeması ve uygulama izinleri değişmedi.
- Kaynaklar [NIST SP 800-63B-4](https://pages.nist.gov/800-63-4/sp800-63b.html) ve [Android WPA3 belgeleri](https://source.android.com/docs/core/connect/wifi-wpa3-owe).

## M7 rapor ve performans kararları

- Rapor yalnızca toplu sayılardan üretilir. Ağ adlarının bir bölümünü göstermek bile kimlik çıkarımına izin verebileceği için tekil ağ satırları çıkarıldı. Örnek veriye gerçek bir zaman atanmaz. Cihaz zamanı UTC olarak gösterilir.
- Otomatik kayıt yapılmaz. Önizlemedeki metin, kullanıcı dosya seçicisini onayladığında UTF-8 TXT olarak yazılır. Android belge sağlayıcısını kullanıcı seçer. Uygulama yeni bir depolama izni veya kalıcı URI yetkisi almaz.
- Overview analiz sonucunu ilk kullanımda hesaplar. Aynı taramanın geçmiş özeti, risk grafiği, analiz ekranı ve raporu bu sonucu paylaşır. Ağ listesinin sıralaması yalnızca veri, bant veya sıralama değiştiğinde tekrarlanır.
- Sayfa başlıkları erişilebilirlik başlığı olarak işaretlenir. Ağ satırları açma ve kapatma eylemini bildirir. Sayaç çubuklarında ad ile sayı birlikte okunur.

## M8 imzalama ve dağıtım

- Yayın sürümü 1.0.0 ve sürüm kodu 8 olarak belirlendi. Uygulama kimliği sabit kaldı. Yerel imzalama Android Build Tools ile Gradle derlemesinden ayrı yapılır. Debug anahtarı yayın için kullanılmaz.
- Proje sahibinin onayıyla depo dışında ayrı bir PKCS12 anahtarı oluşturuldu. Windows DPAPI ile korunan parola ve özel anahtar Git dışında tutulur. Sertifika parmak izi imzalama betiğinde doğrulanır.
- Dağıtım ve GitHub sürümü ayrıca onay gerektirir. Sürüm doğrulamasında debug uygulamasını kaldırmadan ayrı bir sanal cihaz kullanılır.

## v1.1 · Benim ağım

- Proje sahibi uygulamanın yönünü ev Wi-Fi güvenliği yardımcısı olarak belirledi. İlk sürümde özet ekranı önce bağlı olunan ağı, sonra çevredeki ağları gösteriyordu. Bu düzen sade arayüz kararıyla değişti.
- Bağlı ağ için WifiManager.connectionInfo kullanılır. Bu çağrı API 31'den beri kullanımdan kaldırılmak üzere işaretlidir. Mevcut izinlerle çalıştığı için seçildi. ConnectivityManager yolu ACCESS_NETWORK_STATE iznini gerektirir.
- Ağ adı ve BSSID kaydedilmez. Ev ağını hatırlamak ayrı bir gizlilik kararı gerektirir.
- Modemler aynı adı birden çok bantta yayınlayabilir. Bir banttaki zayıf ayar tüm ağın sorunu sayılır. Gizli adlar gruplanmaz. Aynı adı taşıyan ilgisiz bir ağ da gruba girebilir.
- WPS bilgisi yalnızca ilan edilen özelliği gösterir. PIN yönteminin etkin olduğu taramadan anlaşılamaz. Protokol puanı değişmedi.
- Aynı adla hem parolalı hem parolasız yayın görülürse uyarı verilir. Bu gözlem sahte ağ kanıtı değildir.
- Kurumsal, OWE ve belirsiz ağlarda olumlu sonuç gösterilmez.
- API 33 altında WPS ilan eden açık ağlar belirsiz görünüyordu. Sınıflandırma bu ağları açık olarak gösterecek şekilde düzeltildi.
- Debug derlemesi `dev.wifisecuritylab.app.debug` kimliğini kullanır. Böylece testler, cihazdaki imzalı sürümü ve verilerini kaldırmadan çalışır.

## v1.1 · Düzeltme rehberi

- Yurt, okul ve kafe ağlarında modem önerileri uygulanamaz. Uygulama bu nedenle ağın sahibini sorar. Cevap yalnızca bellekte tutulur ve cevap verilmeden çözüm önerisi gösterilmez.
- Modem adresi bağlantının ağ geçidinden okunur. Yalnızca özel IPv4 adresleri kullanılır. Sayfayı kullanıcının tarayıcısı açar. Uygulama modeme bağlanmaz ve internet izni istemez.
- Menü adları üretici veya internet sağlayıcısı kılavuzlarından alındı: [TP-Link Archer AX73](https://www.tp-link.com/us/user-guides/archer-ax73_v1/chapter-6-wireless-settings), [TP-Link EX520v](https://turktelekom.com.tr/tt-destek/Documents/TP-Link-EX520v-fiber-modem-kullanim-kilavuzu.pdf), [Vestel EGW9350](https://www.turktelekom.com.tr/tt-destek/Documents/Vestel-EGW9350-fiber-modem-kullanim-kilavuzu.pdf), [Huawei LG8245X6](https://www.turktelekom.com.tr/tt-destek/Documents/Huawei-LG8245X6-50-fiber-modem-kullanim-kilavuzu.pdf), [Keenetic](https://docs.keenetic.com/eu/hero/kn-1011/tr/14705-latest-wi-fi-security--wpa3-and-owe-setup.html). Menüler gerçek modemlerde denenmedi.
- WPS menüsü yalnızca TP-Link kılavuzunda bulundu. Huawei kılavuzu şifreleme türünün yerini göstermiyor. Diğer modellerde metin bu belirsizliği belirtir.
- Ortak ağ önerileri [FTC](https://consumer.ftc.gov/articles/are-public-wi-fi-networks-safe-what-you-need-know) ve [EFF](https://www.eff.org/deeplinks/2020/01/why-public-wi-fi-lot-safer-you-think) açıklamalarına dayanır. Çoğu trafik şifreli olduğu için ortak ağlar genel olarak tehlikeli diye sunulmaz.

## v1.1 · Sade arayüz

- Proje sahibi metinlerin uzun ve fazla olduğunu belirtti. Her ekranda tek başlık, tek kısa satır ve en fazla bir dolgulu ana düğme kullanılır. Ayrıntı dokununca açılır. Uygulama metinleri "sen" diliyle yazılır.
- Ana ekran yalnızca bağlı ağı gösterir. Çevredeki ağlar ve analiz Çevrem sekmesine, diğer araçlar Araçlar sekmesine taşındı. Hiçbir özellik kaldırılmadı.
- Sonuç, renk yanında simge ve sözle gösterilir. "Ağın güvende" denmez. Tarama yalnızca ilan edilen ayarları gördüğü için "Sorun görünmüyor" kullanılır.
- Renkler sistem temasını izler. Dinamik renk kullanılmaz. Böylece uyarı ve sonuç renklerinin kontrastı testle doğrulanabilir.
- Düzeltme adımları tek tek gösterilir. Kaynağı bulunmayan modem menüsü için yol uydurulmaz, kısa bir arama önerisi yazılır.
- Yalnızca WPA3 önerisi olan kendi ağında ana düğme "Tekrar kontrol et" olarak kalır. WPA3 adımları metin düğmesiyle açılır.
- Ana düğmeler telefonda kaydırmadan görünür. Büyük yazıda içeriği kapatmamaları için sabitlenmez. "Örnek veri" etiketi kaydırınca da ekranda kalır.
- Modem menüsü numaralı bir liste olarak gösterilir. Menü adları kaynaktaki gibi bırakılır.
- Analizde "İyileştirilebilir" mavi, "Düşük risk" yeşildir. Her çubukta ad ve sayı da bulunur.
- Debug derlemesi cihazda "WiFi Lab (deneme)" adıyla görünür. Yayın adı değişmedi.
- Parola ekranında üretici ilk sırada yer alır. Araçlar menüsündeki başlık parola oluşturmayı vaat eder.
