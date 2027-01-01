# Mimari

Tek `:app` modülü içinde Compose, Navigation Compose, Hilt ve ViewModel kullanılır. MainActivity uygulama düzeyindeki Hilt bileşenine bağlanır. LabApp etkinlik kapsamındaki OverviewViewModel akışını yaşam döngüsüne duyarlı biçimde okur. Ekranlar değişmez Overview değerini ve kullanıcı eylemleri için fonksiyonları alır.

DemoCatalog yalnızca kurgusal AccessPoint nesneleri üretir. Overview protokol sayılarını ve en yüksek dBm değerini türetir. Kullanıcı örnekleri kapatınca tüm ekranlar aynı boş duruma geçer.

600 dp altında alt navigasyon, 600 dp ve üzerinde yan navigasyon, 840 dp ve üzerinde çift sütunlu analiz kullanılır. Eşikler kullanılabilir pencere genişliğine uygulanır.

M2'de uygulama cihaz modunda açılır. OverviewViewModel, Scanner üzerinden tek bir istek çalıştırır. Hilt ile sağlanan WifiScanner dinleyiciyi isteğin öncesinde kaydeder ve işlem bittiğinde, 20 saniye dolduğunda veya uygulama durduğunda kaldırır. Android 9+ için uygulama içi kota kayan 120 saniyede dört istektir. Sistem ayrıca kısıtlayabilir.

ScanResult.timestamp açılıştan geçen mikrosaniyedir. Yalnızca istekten itibaren gözlenen kayıtlar gösterilir. Başarısız yenilemeler önceki zaman damgasını korur. Veri izni kaybolduğunda sonuçlar temizlenir. Sistem taraması başka bir uygulama tarafından da başlatılmış olabilir.

Kanal gruplaması bant ve birincil kanal numarasını kullanır. Android 13+ güvenlik türleri ve eski cihazlar için capabilities bilgisi değerlendirilir.

## M3 analiz akışı

WifiScanner, Android verilerini Protocol ve LegacyOption değerlerine dönüştürür. Aynı SSID ile görünen kayıtlar ayrı kalır. domain/analysis içindeki assess fonksiyonu Android bağımlılığı olmadan bu iki alanı değerlendirir. AnalysisReport mevcut Overview içindeki her kaydı sonucuyla eşleştirir ve puanlanabilen kayıtları sayar. Puanlanamayanlar ayrı filtrede görünür.

Overview, AnalysisReport nesnesini ilk kullanımda oluşturur ve aynı veri kümesi için bellekte tutar. Yeni sonuçlar geldiğinde filtre ve açık ayrıntılar sıfırlanır. Sonuçlar yenilenemezse tarama ekranının önceki veri uyarısı ve zaman damgası geçerlidir. Analiz yeni bir tarama başlatmaz ve kayıt oluşturmaz.

## Benim ağım

WifiScanner güncel tarama sonuçlarını aldıktan sonra bağlı erişim noktasının BSSID değerini okur. connectionOf bu değeri yalnızca güncel kayıtlarla eşleştirir ve None, Unverified veya Known döndürür. Eski kayıtlardan sonuç üretilmez.

domain/home içindeki checkHome, Android bağımlılığı olmadan bağlı ağı ve aynı adı taşıyan erişim noktalarını değerlendirir. HomeIssue sırası düzeltme önceliğini belirtir. feature/home bu sonucu Türkçe kaynaklarla gösterir. Rapor ve geçmiş bağlantı bilgisini okumaz.

HomeSession aynı ağın art arda yapılan kontrollerini ve "Bu ağ senin mi?" cevabını bellekte tutar. Bağlantı geçici olarak koparsa oturum korunur. Başka bir ağa geçildiğinde cevap ve karşılaştırma sıfırlanır. Önceki kontrolde görülen bir bant yeni taramada yoksa hiçbir sorun düzelmiş sayılmaz. HomeScreen cevaba göre kontrol listesini veya ortak ağ önerilerini gösterir.

Kontrolden önceki bütün durumlar ScanPage içinde tek simge, başlık ve düğmeyle gösterilir. Ağım ve boş Çevrem ekranı bu bileşeni ortak kullanır. Yenileme başarısız olursa eski sonuç güncel gibi gösterilmez, zamanıyla birlikte "Önceki sonuç" satırında kalır.

domain/home içindeki fixSteps, sorunlardan düzeltme adımlarını üretir. FixFlow her adımı ayrı ekranda gösterir. Adım numarası ve modem seçimi ekran döndürmede korunur. Son adım yeni taramayı başlatır. Örnek veride tarama yapılmaz.

## Gezinme ve tema

LabApp üç ana hedef içerir: Home, Networks ve Tools. Parola, eğitim, geçmiş ve ayarlar Tools altındaki alt sayfalardır. Düzeltme akışında alt menü gizlenir, yan menü kalır. Menüler sistem çubuğu alanını kendi renkleriyle doldurur, içerik bu alanın dışında tutulur.

FocusPage ana düğmeleri kayan içeriğin altında sabit tutar. Yazı ölçeği 1,3'ü aşarsa veya alan 360 dp'den alçaksa düğmeler içerikle birlikte kayar. DemoBar kayan alanın dışında durur. Çevrem, ağ listesini ve analizi iki bölümde gösterir.

LabTheme sistemin açık veya koyu ayarını izler. Material rollerinde karşılığı olmayan sonuç renkleri LocalStatusColors ile taşınır. ThemeTest iki temada metin kontrastını doğrular.

## M4 dashboard ve geçmiş

Risk dağılımı M3 AnalysisReport sonuçlarını, sinyal grafiği ve satır simgeleri aynı Signal eşiklerini kullanır. Analiz bölümü yalnızca mevcut taramayı gösterir. Geçmiş, Araçlar altındaki ayrı bir sayfadır.

OverviewViewModel bir tarama tamamlandığında summaryOrNull ile kalıcı şemaya uygun toplu sayaçları üretir. ScanHistory arabirimi ham ağ nesnesi kabul etmez. LocalHistory, Room sorgularını Flow üzerinden arayüze iletir. HistoryDao yazma işleminde kayıt iznini yeniden okur ve kayıt sayısını aynı işlemde sınırlar. Kapatma ve silme de tek işlemde tamamlanır.

Şema app/schemas altında sürümlenir. Sonraki şema değişikliğinde mevcut kayıtları koruyan geçiş ve yükseltme testi eklenmelidir.

## M5 parola laboratuvarı

domain/password modül bağımlılığı olmadan CharSequence girdisini inceler. PasswordAssessment yalnızca uzunluk, farklı karakter sayısı ve bulgu türlerini taşır. PasswordGenerator tekdüze seçim yapar. GenerationEstimate yalnızca desteklenen üretici uzunluklarını kabul eder.

feature/password içindeki PasswordSession, Compose remember ile ekrana bağlı yaşar. TextFieldState kalıcı durum yardımcısı olmadan kurulur. BasicSecureTextField manuel giriş veya salt okunur üretilmiş değer gösterir. LifecycleResumeEffect duraklama ve ayrılma sırasında oturumu temizler. DisposableEffect pencerenin önceki koruma ayarlarını geri yükler. Bu akışta ViewModel, tarama geçmişi ve veri deposu kullanılmaz.

## M7 rapor akışı

ScanState.maskedReportOrNull, boş veya güncelliği doğrulanamayan cihaz verilerini eler. MaskedReport yalnızca zaman ve enum anahtarlı sayaçlar taşır. ReportText bu bilgileri Türkçe kaynaklarla biçimlendirir. ReportModel, önizleme metnini ekran döndürme sırasında bellekte tutar. CreateDocument ile seçilen hedefe yazma işlemi Dispatchers.IO üzerinde yapılır. Dosya seçimi iptal edildiğinde önizleme açık kalır.
