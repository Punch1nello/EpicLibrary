<div align="center">

# EpicLibrary

**Epic Games kütüphaneni ve mağazanı Android ve iOS'ta tek uygulamada görüntüle.**

[Android sürümleri](https://github.com/Punch1nello/EpicLibrary/releases?q=android-v) · [iOS sürümleri](https://github.com/Punch1nello/EpicLibrary/releases?q=ios-v) · [Kaynak kodu](https://github.com/Punch1nello/EpicLibrary)

</div>

EpicLibrary, Epic Games hesabındaki oyunları ve araçları düzenli bir kütüphanede gösterir. Epic Games Store uygulama içi tarayıcıda açılır. Uygulamanın dili Türkçe, İngilizce, Almanca, İspanyolca veya Rusça olabilir.

> Bu sayfadaki ekran çizimleri temsili tasarımlardır. Örnek hesap ve örnek oyun içerirler; herhangi bir kullanıcının Epic hesabından alınmamışlardır.

## Epic hesabını bağlama

İlk kullanımda Epic parolanı **Epic'in kendi giriş sayfasında** girersin. EpicLibrary parola istemez.

1. Uygulamada **Epic hesabını bağla** düğmesine dokun.
2. Açılan Epic sayfasında hesabına giriş yap ve izin ekranını tamamla.
3. Epic'in gösterdiği tek kullanımlık yetkilendirme kodunu kopyala.
4. Uygulamaya dön, kodu yapıştır ve **Hesabı bağla** düğmesine dokun.

Oturum bilgisi Android'de Android Keystore'da, iOS'ta Apple Keychain'de saklanır. Mağaza içindeki web oturumu bu kütüphane oturumundan ayrıdır.

![EpicLibrary'de hesap bağlama adımları: uygulamadan Epic girişine geçiş, Epic'te oturum açma ve kodu uygulamaya geri girme](docs/assets/login-flow.svg)

## Mağaza

Epic Games Store uygulama içindeki web görünümünde açılır. Ana sayfada gezinebilir, ürün sayfalarına gidebilir, oturum açabilir ve mağaza gezinme kontrollerini kullanabilirsin.

![Örnek mağaza ekranı: uygulama içi Epic mağazası, arama ve örnek ürün kartları](docs/assets/store-screen.svg)

## Kütüphane

- Tümü, Oyunlar ve Araçlar görünümleri, arama ve koleksiyonlar.
- Oyunlarda A–Z, Z–A, oynanma süresine ve son oynanmaya göre sıralama; tek oyunculu ve çok oyunculu filtreleri.
- Araçlarda en çok veya en az kullanılanlara göre sıralama.
- Kartlarda oynanma/kullanım süresi; Epic süre bilgisi vermediğinde `0 dk`.
- Epic'in bildirdiği oyun sürelerinin toplamı.

![Örnek kütüphane ekranı: arama, oyun ve araç filtreleri, örnek oyun kartları ve oynanma süreleri](docs/assets/library-screen.svg)

## Ayarlar ve sürüm denetimi

Beş arayüz dili ve Sistem/Açık/Koyu tema seçilebilir. Ayarlar sayfası uygulama sürümünü kontrol etmeye yardımcı olur.

- **Android:** Uygulama, bu depodaki `updates.json` dosyasından Android sürüm bilgisini ve SHA-256 doğrulamalı APK bağlantısını kontrol eder. Bir Android GitHub Release'e tek APK eklendiğinde Actions manifesti günceller.
- **iOS:** Ayarlar, GitHub Releases içindeki en yeni `ios-v*` sürümünü kontrol eder ve sürüm sayfasına bağlantı verir. iOS, uygulama içinden yeni IPA kurulumuna izin vermez; yükleme ve güncelleme Apple'ın dağıtım yöntemleriyle yapılır.

![Örnek ayarlar ekranı: dil ve tema seçimi ile GitHub sürüm denetimi](docs/assets/settings-screen.svg)

## Sürümler

| Platform | Kaynak | Dağıtım ve güncelleme |
|---|---|---|
| Android | Kotlin, Jetpack Compose | Android APK GitHub Release varlığı olarak yayımlanır. Sürüm manifesti yeni APK'yı işaret eder. APK'yı yüklemek için Android'in kurulum izni gerekir. |
| iOS | SwiftUI, Xcode projesi | Xcode projesini derlemek için Mac ve Xcode gerekir. İmzalı IPA için Apple imzalama ve dağıtım kurulumu gerekir. |

## Android'i derleme ve giriş servisi

Android APK'sı Epic istemci sırrını içermez. Android ve iOS'ta token değişimi ve yenileme, `worker/` dizinindeki Cloudflare Worker üzerinden yapılır. Worker kurulumu ve gerekli uygulama ayarları [güncelleme ve güvenli giriş yönergelerinde](docs/UPDATE_SERVER_SETUP.md) bulunur. Worker'ın herkese açık `/v1/token` adresi Android `gradle.properties` ve iOS `Local.xcconfig` ayarlarına yazılır.

## iOS'u derleme

Mac'te Xcode ile `ios/EpicLibraryIOS.xcodeproj` projesini aç. `ios/EpicLibraryIOS/Local.xcconfig` dosyasında Worker'ın `/v1/token` adresini `EPIC_TOKEN_PROXY_URL` olarak tanımla. İstemci sırrını uygulamaya koyma. Daha fazla bilgi için [iOS yönergelerine](ios/README.md) bak.

## Kaynak yapısı

- `app/`: Android uygulaması, Epic API bağlantısı, oturum ve güncelleme denetimi.
- `ios/`: SwiftUI uygulaması ve Xcode projesi.
- `docs/assets/`: hesaba bağlı olmayan temsili uygulama çizimleri.
- `worker/`: Epic token işlemlerini sunucu tarafında yapan Worker.
- `.github/workflows/`: Android APK'sını Release'e yükleyen ve sürüm manifestini güncelleyen otomasyon.

## Bilinen sınırlar

Epic bazı kütüphane ve koleksiyon servislerini değiştirebilir; Epic her oyun için oynanma süresi sağlamaz. Mağazadaki ödeme akışını Epic ve ödeme sağlayıcısı yönetir. iOS'ta uygulama güncellemeleri GitHub'dan sessizce yüklenemez; Apple'ın dağıtım akışı gerekir.
