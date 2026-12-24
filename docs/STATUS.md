# Durum · v0.5.0

M5 ile Parola sekmesi çevrimdışı çalışıyor. Kullanıcı örnek metinlerde uzunluk, farklı karakter sayısı ve tahmin edilebilir kalıpları inceleyebilir. Üretici 16, 20, 24 veya 32 karakter seçeneği sunar. Entropi ve süre modeli yalnızca üretilen değerlere uygulanır. Varsayımlar [karar kaydında](DECISIONS.md).

Parola, Wi-Fi taraması ve geçmişten bağımsızdır. Ekran duraklatıldığında girdi ve geri alma geçmişi temizlenir. [Gizlilik notları](PRIVACY.md) klavye ve cihaz kaynaklı sınırları açıklar. M4 geçmişi varsayılan olarak kapalı kalır ve açıldığında son 30 başarılı taramanın yalnızca zamanını ve sayaçlarını saklar.

## Doğrulama

- 27 JVM testi geçti. Sekiz parola testi Unicode, sınır değerleri, örüntüler ve üretim modelini kapsıyor.
- Android 17 / API 37 Pixel 7 emülatöründe telefon (1080 × 2400 px) ve geniş pencere (1280 × 800 dp) düzenlerinin her birinde 11 test geçti. PasswordLabTest maskeleme denetimini, pencere korumasını, sekme değişimini, duraklamayı ve ekranın yeniden oluşturulmasını sınadı. Geçmiş ve gezinme testleri de geçti.
- Derleme ve lint tamamlandı. Lint 0 hata ve 16 sürüm güncelleme uyarısı bildirdi.
- Debug APK dosyası `artifacts/WiFiSecurityLab-v0.5.0-debug.apk` konumunda. İmza doğrulandı. İnternet izni eklenmedi.
- Gerçek Wi-Fi taraması çalıştırılmadı. Samsung tablette son fiziksel doğrulama M2 sürümünde yapıldı. API 26 testi bekliyor.

## Sırada

Samsung hazır olduğunda ekran korumasını, klavyeyi ve arka plandan dönüşü örnek metinle kontrol et. İzin reddini, uygulama ayarlarından dönüşü ve gerçek tarama özetinin kaydedilmesini doğrula. M6 için gerçek ağlardan yalıtılmış savunma eğitimi ve sentetik senaryolar planlandı.

GitHub main ve v0.4.0 etiketi M4 sonuna kadar güncel. M5 yerelde.
