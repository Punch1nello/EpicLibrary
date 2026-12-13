# EpicLibrary iOS

EpicLibrary'nin SwiftUI uygulaması iOS 16 ve üzerini destekler. Mağaza gezinmesi, oyun kütüphanesi, dil seçimi ve Keychain tabanlı oturum içerir. Mağaza uygulama içindeki WKWebView'de açılır; oyun kapakları Epic kataloğundan yüklenir.

Kütüphane; oyun/araç ayrımı, arama, koleksiyonlar, oyunlarda oynanma ve son oynanma sıralaması, tek/çok oyunculu filtreleri ve araçlarda kullanım süresine göre sıralama içerir. Kartlarda oyun veya araç süresi gösterilir; Epic süre bildirmezse `0 dk` görünür. Kütüphane başlığındaki toplam, Epic'in süre bildirdiği oyunların toplamıdır.

## Xcode ile derleme

1. Mac'te Xcode'u kur ve `EpicLibraryIOS.xcodeproj` dosyasını aç.
2. `EpicLibraryIOS/Local.xcconfig` dosyasını oluştur ve dağıtılmış Worker'ın tam `/v1/token` adresini `EPIC_TOKEN_PROXY_URL` olarak ekle. İstemci kimliği yapılandırmada hazırdır. Bu dosya Git tarafından yok sayılır. Epic istemci sırrını bu dosyaya veya uygulamaya ekleme; sırrı Worker'ın gizli ayarında tut. Worker kurulum adımları için `docs/UPDATE_SERVER_SETUP.md` dosyasına bak.
3. Xcode'da EpicLibraryIOS hedefinin Signing & Capabilities bölümünde Apple geliştirme ekibini seç.
4. Bir iPhone veya iOS Simulator seçip Run düğmesine bas.
5. İlk açılışta Epic giriş sayfasını aç, tek kullanımlık yetkilendirme kodunu uygulamaya gir ve hesabı bağla.

GitHub Releases içindeki iOS `ios-v*` kayıtlarını Ayarlar bölümünden kontrol edebilirsin. Bu kontrol yeni sürüm sayfasını gösterir; iOS uygulamaları GitHub'dan uygulama içinden IPA kuramaz. iPhone'a yükleme ve güncelleme için Mac/Xcode ile imzalama ve Apple'ın dağıtım yöntemlerinden biri gerekir. Bu depoda imzalı IPA bulunmaz; kaynak kodu Windows/Linux üzerinde iOS uygulamasına derlenemez.

## Sınırlar

- Mağaza WebView çerezleri kütüphane API oturumundan ayrıdır.
- Bazı kütüphane ve koleksiyon sorguları Epic'in belgelenmemiş servislerine dayanır; Epic değişiklik yaparsa veri görünümü etkilenebilir.
- Her oyunda oynanma süresi bulunmayabilir.
- iOS uygulaması GitHub Releases içindeki `ios-v*` sürümlerini kontrol edip ilgili sayfaya bağlantı verir; kurulum Apple'ın dağıtım yöntemleriyle yapılır.
- Satın alma akışı Epic'in mağaza sayfası ve ödeme sağlayıcısında yürütülür.
