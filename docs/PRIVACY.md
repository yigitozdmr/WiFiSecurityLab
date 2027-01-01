# Gizlilik

Cihaz modu açılışta tarama yapmaz. Android'in Wi-Fi taraması hassas konum izni gerektirir. Uygulama konum koordinatı okumaz. İnternet ve arka plan konumu izni yoktur.

SSID ve BSSID konum hakkında ipucu verebilir. BSSID satır açıldığında görünür. Ağ ayrıntıları yalnızca oturum belleğinde bulunur. Çevrem ekranındaki Temizle düğmesi, mod değişimi, izin kaybı veya süreç sonu bu ayrıntıları kaldırır. Ağ verileri uygulama günlüklerine yazılmaz.

Ağım sonucu için tarama sırasında bağlı erişim noktasının BSSID değeri okunur ve güncel sonuçlarla eşleştirilir. Modem adresini gösterebilmek için bağlantının yerel ağ geçidi de okunur. Bu bilgiler, "Bu ağ senin mi?" cevabı ve önceki kontrolle karşılaştırma yalnızca oturum belleğinde kalır. Rapora ve geçmişe eklenmez. Modem sayfası yalnızca düğmeye bastığınızda tarayıcınızda açılır.

Geçmiş varsayılan olarak kapalıdır. Açıldıktan sonra en son 30 başarılı cihaz taramasının zamanı, toplam erişim noktası, açık ağ, yüksek veya kritik riskli ağ ve puanlanamayan ağ sayıları cihazda saklanır. Bu zamanlar kullanım alışkanlıkları hakkında ipucu verebilir. Kayıtlar uygulamanın özel Room veritabanındadır. Ayrı bir veritabanı şifrelemesi uygulanmaz. Yedekleme ve cihaz aktarımı devre dışıdır.

SSID, BSSID, konum, frekans, sinyal, tekil puan ve ham tarama çıktısı kaydedilmez. Kayıtlar sayı sınırına kadar süre sınırı olmadan kalır. Kullanıcı tek özeti veya tümünü onayla silebilir. Geçmişi kapatmayı onaylamak tüm özetleri siler. Konum iznini kaldırmak daha önce kaydedilen özetleri silmez.

İzin reddi örnek verileri etkinleştirmez. Örnek modunda gerçek tarama yapılmaz. Cihaz testlerinden sonra test uygulamasının izinlerini doğrulayın.

## Maskelenmiş TXT raporu

Önizleme, tarama geçmişinden bağımsız çalışır. Uygulama yalnızca **TXT kaydet** seçildikten ve kullanıcı Android dosya seçicisinde bir hedefi onayladıktan sonra dosya yazar. Ek depolama izni istemez. Hedef bir bulut sağlayıcısıysa dosya cihaz dışına eşitlenebilir. Yerel kayıt için cihaz depolamasını seçin.

Rapor kurgusal veri etiketini veya cihaz taramasının UTC zamanını, erişim noktası sayısını, toplu protokol ve risk sayılarını, puanlanan kayıt sayısını ve genel önerileri içerir. SSID, BSSID, konum, parola, tekil cihaz bilgisi, sinyal gücü ve kanal yer almaz. Zaman ve toplu sayılar yine de bağlam hakkında ipucu verebilir. Dosya düz metindir. Tarama sonuçlarını veya geçmişi temizlemek kaydedilen dosyayı silmez. Dosyayı seçtiğiniz konumdan ayrıca yönetin.

## Parola ekranı

Parola ve üretilen değerler tarama verileriyle eşleştirilmez. Uygulama bu metinleri Room, kayıtlı ekran durumu, panoya kopyalama, rapor, ağ isteği veya uygulama günlüklerinde kullanmaz. Aynı anda tek metin alanı bulunur. Metin varsayılan olarak maskelenir. Göster seçeneği metni çevrenizdeki kişilere görünür kılar.

Ekran duraklatıldığında veya kapandığında metin, görünürlük ve geri alma geçmişi temizlenir. Ekran açıkken Android ekran yakalama koruması istenir ve otomatik doldurma sınırlandırılır. Bu önlemler cihazın klavyesi, erişilebilirlik servisleri veya işletim sistemi üzerinde tam denetim sağlamaz. Yönetilen bellekte tüm geçici kopyaların fiziksel olarak silindiği garanti edilemez. Eğitim için örnek metin kullanın.
