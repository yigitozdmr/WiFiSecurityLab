# Mimari

Tek `:app` modülü içinde Compose, Navigation Compose, Hilt ve ViewModel kullanılır. MainActivity uygulama düzeyindeki Hilt bileşenine bağlanır. LabApp etkinlik kapsamındaki OverviewViewModel akışını yaşam döngüsüne duyarlı biçimde okur. Ekranlar değişmez Overview değerini ve kullanıcı eylemleri için fonksiyonları alır.

DemoCatalog yalnızca kurgusal AccessPoint nesneleri üretir. Overview protokol sayılarını ve en yüksek dBm değerini türetir. Kullanıcı örnekleri kapatınca tüm ekranlar aynı boş duruma geçer.

600 dp altında alt navigasyon, 600 dp ve üzerinde yan navigasyon, 840 dp ve üzerinde çift sütunlu özet kullanılır. Eşikler kullanılabilir pencere genişliğine uygulanır.

M2'de uygulama cihaz modunda açılır. OverviewViewModel, Scanner üzerinden tek bir istek çalıştırır. Hilt ile sağlanan WifiScanner dinleyiciyi isteğin öncesinde kaydeder ve işlem bittiğinde, 20 saniye dolduğunda veya uygulama durduğunda kaldırır. Android 9+ için uygulama içi kota kayan 120 saniyede dört istektir. Sistem ayrıca kısıtlayabilir.

ScanResult.timestamp açılıştan geçen mikrosaniyedir. Yalnızca istekten itibaren gözlenen kayıtlar gösterilir. Başarısız yenilemeler önceki zaman damgasını korur. Veri izni kaybolduğunda sonuçlar temizlenir. Sistem taraması başka bir uygulama tarafından da başlatılmış olabilir.

Kanal gruplaması bant ve birincil kanal numarasını kullanır. Android 13+ güvenlik türleri ve eski cihazlar için capabilities bilgisi değerlendirilir. Detaylı risk kuralları M3 kapsamındadır.
