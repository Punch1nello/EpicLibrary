# Android uygulama içi güncelleme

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

## OAuth derleme ayarı

Android için epicOAuthClientSecret değerini kullanıcının Gradle yapılandırmasına veya EPIC_CLIENT_SECRET ortam değişkenine; iOS için yerel ios/EpicLibraryIOS/Secrets.xcconfig dosyasına koy. Bu değerleri Git'e ekleme. Derlenmiş mobil paketlerde uygulama istemci değerleri çıkarılabilir; kullanıcı parolası değildir ve gizli sunucu anahtarı gibi korunamaz.
