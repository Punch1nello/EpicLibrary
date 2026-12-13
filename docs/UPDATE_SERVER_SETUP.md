# Android güncelleme ve güvenli giriş

Android sürümü herkese açık HTTPS manifestini okur, daha yeni versionCode varsa APK'yı indirir, SHA-256 değerini kontrol eder ve Android kurulum onay ekranını açar.

## Güncelleme akışı

1. app/build.gradle.kts içindeki versionCode değerini artır ve versionName değerini güncelle.
2. Yeni APK'yı aynı applicationId ve aynı imzalama anahtarıyla derle.
3. GitHub Release'i `android-vX.Y.Z` etiketiyle yayımla ve içine tek APK ekle.
4. .github/workflows/update-manifest.yml sürüm numaralarını ve APK'nın SHA-256 özetini okuyup updates.json dosyasını günceller.

Workflow Android etiketli sürümleri işler. Sürümde APK yoksa manifest değişmeden kalır; birden fazla APK varsa işlem hata verir. Android, indirme sonrasında SHA-256 özetini doğrular ve son kurulum onayını kullanıcıdan ister.

## İmza anahtarı

APK'nın imza anahtarı değişirse Android mevcut uygulamanın üzerine güncellemeye izin vermez. Yeni sürüm aynı `applicationId` ve aynı imza anahtarıyla hazırlanmalıdır. Kalıcı dağıtım için özel release anahtarını güvenli yerde sakla; depoya veya paylaşılabilir dosyalara koyma.

## Manifest adresi

Android'in kullandığı manifest URL'si gradle.properties içindeki epicUpdateManifestUrl ile ayarlanır. Bu proje `https://raw.githubusercontent.com/Punch1nello/EpicLibrary/main/updates.json` adresini kullanır. Depo adresi veya varsayılan dal değişirse adresi güncelleyip APK'yı yeniden derle.

## Epic giriş vekil sunucusu

Android ve iOS uygulamaları Epic'in istemci sırrını içermez. `worker/` içindeki Cloudflare Worker sırrı sunucu tarafında saklar ve Epic'in token uç noktasına yalnızca `authorization_code` ile `refresh_token` isteklerini iletir. Uygulamaya yalnızca token yanıtı döner; istek gövdeleri ve tokenlar kaydedilmez.

> Eski herkese açık depoda kullanılan Epic OAuth sırrını yeniden kullanma. Epic Developer Portal'da aynı OAuth istemcisi için sırrı yenile ve eski sırrı iptal et. Eski depoyu silmek, daha önce kopyalanmış Git geçmişini geri alamaz. Uygulamadaki istemci kimliği herkese açık olup kodda varsayılan olarak tanımlıdır.

1. Epic Developer Portal'da uygulamanın OAuth istemci ayarını açıp istemci sırrını yenile. Yeni sırrı panoya kopyala; bunu sohbete, GitHub'a veya kaynak koda gönderme.
2. Cloudflare'da **Workers & Pages → Create application → Connect to Git** yoluyla `Punch1nello/EpicLibrary` deposunu bağla. Worker projesi için kök dizini `worker`, dağıtım komutunu `npx wrangler deploy` olarak ayarla.
3. Worker dağıtıldıktan sonra **Settings → Variables and Secrets** bölümünde `EPIC_CLIENT_SECRET` adında **Secret** ekle. Değeri yalnızca bu Cloudflare alanına yapıştırıp **Deploy** düğmesine bas. `EPIC_CLIENT_ID` Worker yapılandırmasında herkese açık olarak tanımlıdır.
4. Worker adresinin sonuna `/health` ekleyip `{"status":"ok"}` yanıtını doğrula. Uygulama token adresi aynı Worker adresinin sonuna `/v1/token` eklenerek oluşur.
5. Worker'ın herkese açık `/v1/token` adresini `gradle.properties` dosyasındaki `epicTokenProxyUrl=` satırının sağına ekle. iOS derlemesi için aynı adresi yok sayılan `ios/EpicLibraryIOS/Local.xcconfig` dosyasında `EPIC_TOKEN_PROXY_URL` olarak kullan. Bu URL sır değildir; Epic istemci sırrını GitHub'a ekleme.
6. **Actions → Build Android APK → Run workflow** yolundan `main` dalında çalıştır. Başarılı işlem, APK'yı ve güncel kaynak arşivini Android v1.0 sürümüne ekler.

Cloudflare, secret değerini Worker ortamında saklar; bu değer uygulama paketine veya kaynak koda girmez. `.dev.vars` yalnızca yerel Worker geliştirmesi içindir ve Git tarafından yok sayılır.

## Android imza anahtarı

İlk deneme APK'sı GitHub Actions'ın debug imzasıyla oluşturulur. Debug anahtarını Actions her çalıştırmada yeniden üretir; bu nedenle sonraki APK'lar mevcut kurulumun üzerine güncellenmeyebilir. Kalıcı güncelleme dağıtımı için tek bir release imza anahtarı gerekir. Anahtarı güvenli bir yerde yedekle ve GitHub Actions secret'larında sakla; kaynak depoya ekleme.

## iOS derleme ayarları

iOS da aynı Worker uç noktasını kullanır. Mac'te `ios/EpicLibraryIOS/Local.xcconfig` dosyasını oluşturup dağıtılmış Worker'ın `/v1/token` adresini `EPIC_TOKEN_PROXY_URL` olarak ekle. İstemci kimliği yapılandırmada hazırdır. Bu dosya `.gitignore` içindedir. Xcode projesinin içine istemci sırrı ekleme.
