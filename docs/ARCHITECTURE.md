# Mimari notlar

## Uygulama katmanları

### Android

- **MainActivity.kt:** Compose ekranları, mağaza WebView'ı, kütüphane filtreleri ve ayarlar.
- **EpicAuth.kt:** yetkilendirme kodu alışverişi, token yenileme ve hesap doğrulama.
- **EpicApi.kt:** mağaza kataloğu, kütüphane ve koleksiyon istekleri.
- **SecureTokenStore.kt:** Android Keystore anahtarıyla AES/GCM şifreli oturum saklama.
- **AppUpdateManager.kt:** HTTPS manifestini okur, SHA-256 doğrulaması yapar ve Android paket kurulum ekranını açar.

### iOS

- **EpicAppModel.swift:** oturum ve ekran durumu.
- **EpicService.swift:** Epic kimlik doğrulama ve kütüphane servis istekleri.
- **KeychainSessionStore.swift:** oturum verisini Keychain'de saklar.
- **ContentView.swift:** SwiftUI mağaza, kütüphane ve ayar ekranları.

## Oturum ve yerel yapılandırma

İki uygulama da kullanıcının Epic parolasını istemez. Kullanıcı Epic'in giriş sayfasında kimlik doğrular ve tek kullanımlık kodu uygulamaya girer. Android oturumu Android Keystore, iOS oturumu Keychain ile cihazda korunur. Mağazanın web çerezleri ayrı bir web oturumudur.

OAuth istemci değeri derleme sırasında Android Gradle özelliği/ortam değişkeni veya iOS Secrets.xcconfig üzerinden verilir. Gerçek yapılandırma dosyaları Git tarafından yok sayılır. Bu yöntem değerin kaynak deposuna eklenmesini önler; mobil uygulamaya gömülen değer derlenmiş paketten çıkarılabilir.

## Epic servis sınırları

Oyun kataloğu ve bazı koleksiyon sorguları Epic'in belgelenmemiş servis uçlarına dayanır. Yanıt biçimi veya servis davranışı değişebilir. Süre ve oyuncu modu verileri Epic'in ilgili hesaba verdiği yanıta bağlıdır. Ödeme sayfaları Epic'in WebView davranışı ve ödeme sağlayıcısı tarafından yönetilir.
