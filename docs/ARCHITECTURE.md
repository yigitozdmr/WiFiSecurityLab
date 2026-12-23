# Mimari

Tek `:app` modülü içinde Compose, Navigation Compose, Hilt ve ViewModel kullanılır. MainActivity uygulama düzeyindeki Hilt bileşenine bağlanır. LabApp etkinlik kapsamındaki OverviewViewModel akışını yaşam döngüsüne duyarlı biçimde okur. Ekranlar değişmez Overview değerini ve kullanıcı eylemleri için fonksiyonları alır.

DemoCatalog yalnızca kurgusal SampleNetwork nesneleri üretir. Overview protokol sayılarını ve en yüksek dBm değerini türetir. Kullanıcı örnekleri kapatınca tüm ekranlar aynı boş duruma geçer.

600 dp altında alt navigasyon, 600 dp ve üzerinde yan navigasyon, 840 dp ve üzerinde çift sütunlu özet kullanılır. Eşikler kullanılabilir pencere genişliğine uygulanır.

M2'de Android Wi-Fi adaptörü, sonuç zamanını taşıyan bir repository arayüzünün arkasında çalışacak. Gerçek taramanın başarısız olması örnek veriye otomatik geçiş yapmayacak. M3 analiz kuralları Android SDK olmadan birim testine uygun tutulacak.
