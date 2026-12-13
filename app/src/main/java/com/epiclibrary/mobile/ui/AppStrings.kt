package com.epiclibrary.mobile.ui

import java.util.Locale

object AppStrings {
    private val en = mapOf(
        "app_title" to "Epic Library",
        "login_headline" to "Your Epic library, all in one place.",
        "login_privacy" to "Your password stays on Epic. Sign in on Epic's own page.",
        "login_open" to "SIGN IN TO EPIC",
        "login_instructions" to "After signing in, copy the authorization code and paste it here.",
        "auth_code" to "Authorization code / JSON",
        "paste" to "PASTE",
        "connect" to "CONNECT",
        "loading_start" to "Starting…",
        "loading_session" to "Opening your saved Epic session…",
        "loading_refresh" to "Refreshing your Epic session…",
        "loading_library" to "Loading your library and collections…",
        "loading_verify" to "Verifying your Epic session…",
        "error_title" to "Something went wrong",
        "error_missing_code" to "Authorization code not found. Paste the code or the JSON from Epic.",
        "error_login" to "Epic sign-in could not be completed. Check your connection or request a new code.",
        "error_session" to "Your saved session could not be reached. Check your connection and try again.",
        "error_refresh" to "Your Epic session could not be refreshed. Check your connection and try again.",
        "error_library_refresh" to "The library could not be refreshed. Check your connection and try again.",
        "retry_session" to "RETRY SESSION",
        "login_again" to "SIGN IN AGAIN",
        "back_login" to "BACK TO SIGN IN",
        "nav_store" to "Store",
        "nav_library" to "Library",
        "nav_settings" to "Settings",
        "store_subtitle" to "Epic Games Store · In app",
        "library_subtitle" to "%1\$d games · %2\$s",
        "search" to "Search games…",
        "collections" to "COLLECTIONS",
        "genres" to "GENRES",
        "library_categories" to "LIBRARY CONTENT",
        "category_games" to "Games",
        "category_tools" to "Tools",
        "sort" to "Sort",
        "sort_order_heading" to "ORDER",
        "sort_player_heading" to "PLAYER MODE",
        "sort_genres_heading" to "GENRE",
        "sort_az" to "A–Z",
        "sort_za" to "Z–A",
        "sort_most_played" to "Most played",
        "sort_least_played" to "Least played",
        "sort_most_used" to "Most used",
        "sort_least_used" to "Least used",
        "sort_last_played" to "Last played",
        "sort_single_player" to "Single-player",
        "sort_multiplayer" to "Multiplayer",
        "playtime_unknown" to "Playtime data unavailable from Epic",
        "playtime_minutes" to "Playtime: %d min",
        "playtime_hours" to "Playtime: %d hr",
        "playtime_hours_minutes" to "Playtime: %d hr %d min",
        "known_total_playtime" to "Known total",
        "filter_all" to "All",
        "empty_library" to "No games match these filters.",
        "empty_collection" to "No matching games in this collection.",
        "unnamed_game" to "Epic game",
        "store_loading" to "Loading the store…",
        "store_load_error" to "The store page could not be loaded. Check your connection and try again.",
        "store_retry" to "Retry",
        "store_checkout" to "Checkout",
        "store_home" to "Home",
        "store_reload" to "Reload",
        "settings_profile" to "ACCOUNT",
        "account_connected" to "Connected as %s",
        "language" to "Language",
        "language_help" to "Choose the language used throughout the app.",
        "theme" to "Appearance",
        "theme_system" to "System",
        "theme_light" to "Light",
        "theme_dark" to "Dark",
        "updates" to "App updates",
        "updates_help" to "Check for a new version and install it from here.",
        "update_not_checked" to "Tap the button to check for a new version.",
        "check_updates" to "CHECK FOR UPDATES",
        "update_not_configured" to "Update source is not connected yet.",
        "update_checking" to "Checking for updates…",
        "update_latest" to "You have the latest version.",
        "update_available" to "Version %s is ready.",
        "update_install" to "DOWNLOAD AND INSTALL",
        "update_permission" to "Android needs permission to install an update. Allow it, then continue.",
        "continue" to "CONTINUE",
        "update_downloading" to "Downloading version %s…",
        "update_installer" to "Android installer opened. Approve the update to finish.",
        "update_failed" to "Update information or file could not be downloaded. Try again later.",
        "update_prompt_title" to "Update available",
        "update_prompt_body" to "Epic Library version %s is ready to download.",
        "update_action" to "UPDATE",
        "later" to "LATER",
        "logout" to "Sign out",
        "logout_title" to "Sign out of Epic?",
        "logout_message" to "Your saved Epic session will be removed from this device.",
        "logout_confirm" to "SIGN OUT",
        "cancel" to "CANCEL",
        "version" to "Version %s",
        "refreshing" to "Refreshing…",
        "genre_action" to "Action",
        "genre_action_adventure" to "Action-adventure",
        "genre_adventure" to "Adventure",
        "genre_rpg" to "Role-playing",
        "genre_strategy" to "Strategy",
        "genre_simulation" to "Simulation",
        "genre_sports" to "Sports",
        "genre_racing" to "Racing",
        "genre_shooter" to "Shooter",
        "genre_fps" to "First-person shooter",
        "genre_tps" to "Third-person shooter",
        "genre_platformer" to "Platformer",
        "genre_puzzle" to "Puzzle",
        "genre_horror" to "Horror",
        "genre_survival" to "Survival",
        "genre_indie" to "Indie",
        "genre_open_world" to "Open world",
        "genre_fighting" to "Fighting",
        "genre_family" to "Family",
        "genre_casual" to "Casual",
        "genre_card" to "Card game",
        "genre_mmo" to "MMO",
        "genre_mmorpg" to "MMORPG",
        "genre_free_to_play" to "Free to play",
        "genre_metroidvania" to "Metroidvania",
        "genre_roguelike" to "Roguelike",
        "genre_roguelite" to "Roguelite",
        "genre_turn_based" to "Turn-based",
        "genre_tower_defense" to "Tower defense",
        "genre_city_builder" to "City builder",
        "genre_sandbox" to "Sandbox",
        "genre_stealth" to "Stealth",
        "genre_soulslike" to "Soulslike",
        "genre_other" to "Game"
    )

    private val tr = mapOf(
        "app_title" to "Epic Kütüphanesi",
        "login_headline" to "Epic kütüphanen tek yerde.",
        "login_privacy" to "Şifren Epic'te kalır. Girişi Epic'in kendi sayfasında yap.",
        "login_open" to "EPIC'TE GİRİŞ YAP",
        "login_instructions" to "Girişten sonra authorization code değerini kopyalayıp buraya yapıştır.",
        "auth_code" to "Authorization code / JSON",
        "paste" to "YAPIŞTIR",
        "connect" to "BAĞLAN",
        "loading_start" to "Başlatılıyor…",
        "loading_session" to "Kayıtlı Epic oturumun açılıyor…",
        "loading_refresh" to "Epic oturumun yenileniyor…",
        "loading_library" to "Kütüphanen ve koleksiyonların yükleniyor…",
        "loading_verify" to "Epic oturumun doğrulanıyor…",
        "error_title" to "Bir şey ters gitti",
        "error_missing_code" to "Authorization code bulunamadı. Epic'ten gelen kodu veya JSON metnini yapıştır.",
        "error_login" to "Epic girişi tamamlanamadı. Bağlantını kontrol et veya yeni kod al.",
        "error_session" to "Kayıtlı oturuma ulaşılamadı. Bağlantını kontrol edip yeniden dene.",
        "error_refresh" to "Epic oturumu yenilenemedi. Bağlantını kontrol edip yeniden dene.",
        "error_library_refresh" to "Kütüphane yenilenemedi. Bağlantını kontrol edip yeniden dene.",
        "retry_session" to "OTURUMU YENİDEN DENE",
        "login_again" to "YENİDEN GİRİŞ YAP",
        "back_login" to "GİRİŞE DÖN",
        "nav_store" to "Mağaza",
        "nav_library" to "Kütüphane",
        "nav_settings" to "Ayarlar",
        "store_subtitle" to "Epic Games Store · Uygulama içinde",
        "library_subtitle" to "%1\$d oyun · %2\$s",
        "search" to "Oyun ara…",
        "collections" to "KOLEKSİYONLAR",
        "genres" to "TÜRLER",
        "library_categories" to "KÜTÜPHANE İÇERİĞİ",
        "category_games" to "Oyunlar",
        "category_tools" to "Araçlar",
        "sort" to "Sırala",
        "sort_order_heading" to "DÜZEN",
        "sort_player_heading" to "OYUNCU MODU",
        "sort_genres_heading" to "TÜR",
        "sort_az" to "A–Z",
        "sort_za" to "Z–A",
        "sort_most_played" to "En Çok Oynanan",
        "sort_least_played" to "En Az Oynanan",
        "sort_most_used" to "En Çok Kullanılan",
        "sort_least_used" to "En Az Kullanılan",
        "sort_last_played" to "Son Oynanan",
        "sort_single_player" to "Tek Oyunculu",
        "sort_multiplayer" to "Çok Oyunculu",
        "playtime_unknown" to "Epic oynanma süresi bilgisi vermiyor",
        "playtime_minutes" to "Oynanma süresi: %d dk",
        "playtime_hours" to "Oynanma süresi: %d sa",
        "playtime_hours_minutes" to "Oynanma süresi: %d sa %d dk",
        "known_total_playtime" to "Bilinen toplam",
        "filter_all" to "Tümü",
        "empty_library" to "Bu filtrelerle eşleşen oyun yok.",
        "empty_collection" to "Bu koleksiyonda eşleşen oyun yok.",
        "unnamed_game" to "Epic oyunu",
        "store_loading" to "Mağaza yükleniyor…",
        "store_load_error" to "Mağaza açılamadı. Bağlantını kontrol edip yeniden dene.",
        "store_retry" to "Yeniden dene",
        "store_checkout" to "Ödeme",
        "store_home" to "Ana sayfa",
        "store_reload" to "Yenile",
        "settings_profile" to "HESAP",
        "account_connected" to "%s hesabıyla bağlı",
        "language" to "Dil",
        "language_help" to "Uygulamada kullanılacak dili seç.",
        "theme" to "Görünüm",
        "theme_system" to "Sistem",
        "theme_light" to "Açık",
        "theme_dark" to "Koyu",
        "updates" to "Uygulama güncellemeleri",
        "updates_help" to "Yeni sürümü buradan kontrol edip yükleyebilirsin.",
        "update_not_checked" to "Yeni sürüm olup olmadığını kontrol etmek için düğmeye dokun.",
        "check_updates" to "GÜNCELLEME KONTROL ET",
        "update_not_configured" to "Güncelleme kaynağı henüz bağlanmadı.",
        "update_checking" to "Güncellemeler kontrol ediliyor…",
        "update_latest" to "En güncel sürümü kullanıyorsun.",
        "update_available" to "%s sürümü hazır.",
        "update_install" to "İNDİR VE KUR",
        "update_permission" to "Android güncelleme kurmak için izin istiyor. İzin verip devam et.",
        "continue" to "DEVAM ET",
        "update_downloading" to "%s sürümü indiriliyor…",
        "update_installer" to "Android kurulum ekranı açıldı. Güncellemeyi onaylayarak tamamla.",
        "update_failed" to "Güncelleme bilgisi veya dosyası indirilemedi. Daha sonra tekrar dene.",
        "update_prompt_title" to "Yeni sürüm hazır",
        "update_prompt_body" to "Epic Kütüphanesi %s sürümü indirilebilir.",
        "update_action" to "GÜNCELLE",
        "later" to "SONRA",
        "logout" to "Çıkış yap",
        "logout_title" to "Epic hesabından çıkılsın mı?",
        "logout_message" to "Kayıtlı Epic oturumun bu cihazdan silinecek.",
        "logout_confirm" to "ÇIKIŞ YAP",
        "cancel" to "VAZGEÇ",
        "version" to "Sürüm %s",
        "refreshing" to "Yenileniyor…",
        "genre_action" to "Aksiyon",
        "genre_action_adventure" to "Aksiyon-Macera",
        "genre_adventure" to "Macera",
        "genre_rpg" to "Rol Yapma",
        "genre_strategy" to "Strateji",
        "genre_simulation" to "Simülasyon",
        "genre_sports" to "Spor",
        "genre_racing" to "Yarış",
        "genre_shooter" to "Nişancı",
        "genre_fps" to "Birinci Şahıs Nişancı",
        "genre_tps" to "Üçüncü Şahıs Nişancı",
        "genre_platformer" to "Platform",
        "genre_puzzle" to "Bulmaca",
        "genre_horror" to "Korku",
        "genre_survival" to "Hayatta Kalma",
        "genre_indie" to "Bağımsız",
        "genre_open_world" to "Açık Dünya",
        "genre_fighting" to "Dövüş",
        "genre_family" to "Aile",
        "genre_casual" to "Gündelik",
        "genre_card" to "Kart Oyunu",
        "genre_mmo" to "MMO",
        "genre_mmorpg" to "MMORPG",
        "genre_free_to_play" to "Oynaması Ücretsiz",
        "genre_metroidvania" to "Metroidvania",
        "genre_roguelike" to "Roguelike",
        "genre_roguelite" to "Roguelite",
        "genre_turn_based" to "Sıra Tabanlı",
        "genre_tower_defense" to "Kule Savunma",
        "genre_city_builder" to "Şehir Kurma",
        "genre_sandbox" to "Sandbox",
        "genre_stealth" to "Gizlilik",
        "genre_soulslike" to "Soulslike",
        "genre_other" to "Oyun"
    )

    private val de = mapOf(
        "app_title" to "Epic Bibliothek", "login_headline" to "Deine Epic-Bibliothek an einem Ort.",
        "login_privacy" to "Dein Passwort bleibt bei Epic. Melde dich auf der offiziellen Epic-Seite an.",
        "login_open" to "BEI EPIC ANMELDEN", "login_instructions" to "Kopiere nach der Anmeldung den authorizationCode und füge ihn hier ein.",
        "auth_code" to "Autorisierungscode / JSON", "paste" to "EINFÜGEN", "connect" to "VERBINDEN",
        "loading_start" to "Wird gestartet…", "loading_session" to "Gespeicherte Epic-Sitzung wird geöffnet…",
        "loading_refresh" to "Epic-Sitzung wird erneuert…", "loading_library" to "Bibliothek und Sammlungen werden geladen…",
        "loading_verify" to "Epic-Sitzung wird überprüft…", "error_title" to "Etwas ist schiefgelaufen",
        "error_missing_code" to "Kein authorizationCode gefunden. Füge den Code oder das JSON von Epic ein.",
        "error_login" to "Epic-Anmeldung fehlgeschlagen. Prüfe die Verbindung oder fordere einen neuen Code an.",
        "error_session" to "Gespeicherte Sitzung nicht erreichbar. Prüfe die Verbindung und versuche es erneut.",
        "error_refresh" to "Epic-Sitzung konnte nicht erneuert werden. Prüfe die Verbindung und versuche es erneut.",
        "error_library_refresh" to "Bibliothek konnte nicht aktualisiert werden. Prüfe die Verbindung und versuche es erneut.",
        "retry_session" to "SITZUNG ERNEUT VERSUCHEN", "login_again" to "ERNEUT ANMELDEN", "back_login" to "ZUR ANMELDUNG",
        "nav_store" to "Shop", "nav_library" to "Bibliothek", "nav_settings" to "Einstellungen",
        "store_subtitle" to "Epic Games Store · In der App", "library_subtitle" to "%1\$d Spiele · %2\$s",
        "search" to "Spiele suchen…", "collections" to "SAMMLUNGEN", "genres" to "GENRES", "filter_all" to "Alle",
        "library_categories" to "BIBLIOTHEKSINHALT", "category_games" to "Spiele", "category_tools" to "Werkzeuge",
        "sort" to "Sortieren", "sort_order_heading" to "REIHENFOLGE", "sort_player_heading" to "SPIELMODUS", "sort_genres_heading" to "GENRE",
        "sort_az" to "A–Z", "sort_za" to "Z–A", "sort_most_played" to "Am meisten gespielt", "sort_least_played" to "Am wenigsten gespielt",
        "sort_most_used" to "Am häufigsten verwendet", "sort_least_used" to "Am seltensten verwendet",
        "sort_last_played" to "Zuletzt gespielt",
        "sort_single_player" to "Einzelspieler", "sort_multiplayer" to "Mehrspieler", "playtime_unknown" to "Spielzeitdaten von Epic nicht verfügbar",
        "playtime_minutes" to "Spielzeit: %d Min.", "playtime_hours" to "Spielzeit: %d Std.", "playtime_hours_minutes" to "Spielzeit: %d Std. %d Min.",
        "known_total_playtime" to "Bekannte Gesamtzeit",
        "empty_library" to "Keine Spiele für diese Filter.", "empty_collection" to "Keine passenden Spiele in dieser Sammlung.",
        "unnamed_game" to "Epic-Spiel", "store_loading" to "Shop wird geladen…", "store_load_error" to "Shop nicht erreichbar. Prüfe die Verbindung und versuche es erneut.",
        "store_retry" to "Erneut versuchen", "store_checkout" to "Kasse", "store_home" to "Startseite", "store_reload" to "Neu laden",
        "settings_profile" to "KONTO", "account_connected" to "Verbunden als %s", "language" to "Sprache",
        "language_help" to "Sprache für die gesamte App auswählen.", "theme" to "Darstellung", "theme_system" to "System",
        "theme_light" to "Hell", "theme_dark" to "Dunkel", "updates" to "App-Updates",
        "updates_help" to "Neue Version hier suchen und installieren.", "check_updates" to "NACH UPDATES SUCHEN",
        "update_not_checked" to "Tippe auf die Schaltfläche, um nach einer neuen Version zu suchen.",
        "update_not_configured" to "Update-Quelle ist noch nicht verbunden.", "update_checking" to "Suche nach Updates…",
        "update_latest" to "Du verwendest die neueste Version.", "update_available" to "Version %s ist verfügbar.",
        "update_install" to "HERUNTERLADEN UND INSTALLIEREN", "update_permission" to "Android benötigt die Erlaubnis, Updates zu installieren. Erlaube es und fahre fort.",
        "continue" to "FORTFAHREN", "update_downloading" to "Version %s wird heruntergeladen…",
        "update_installer" to "Android-Installationsprogramm geöffnet. Bestätige das Update.",
        "update_failed" to "Update-Informationen oder Datei konnten nicht geladen werden. Versuche es später erneut.",
        "update_prompt_title" to "Update verfügbar", "update_prompt_body" to "Epic Bibliothek Version %s kann heruntergeladen werden.",
        "update_action" to "AKTUALISIEREN", "later" to "SPÄTER", "logout" to "Abmelden",
        "logout_title" to "Von Epic abmelden?", "logout_message" to "Deine gespeicherte Epic-Sitzung wird von diesem Gerät entfernt.",
        "logout_confirm" to "ABMELDEN", "cancel" to "ABBRECHEN", "version" to "Version %s", "refreshing" to "Wird aktualisiert…",
        "genre_action" to "Action", "genre_action_adventure" to "Action-Adventure", "genre_adventure" to "Abenteuer",
        "genre_rpg" to "Rollenspiel", "genre_strategy" to "Strategie", "genre_simulation" to "Simulation", "genre_sports" to "Sport",
        "genre_racing" to "Rennen", "genre_shooter" to "Shooter", "genre_fps" to "Ego-Shooter", "genre_tps" to "Third-Person-Shooter",
        "genre_platformer" to "Plattformer", "genre_puzzle" to "Rätsel", "genre_horror" to "Horror", "genre_survival" to "Survival",
        "genre_indie" to "Indie", "genre_open_world" to "Offene Welt", "genre_fighting" to "Kampfspiel", "genre_family" to "Familie",
        "genre_casual" to "Gelegenheitsspiel", "genre_card" to "Kartenspiel", "genre_mmo" to "MMO", "genre_mmorpg" to "MMORPG",
        "genre_free_to_play" to "Free-to-play", "genre_metroidvania" to "Metroidvania", "genre_roguelike" to "Roguelike",
        "genre_roguelite" to "Roguelite", "genre_turn_based" to "Rundenbasiert", "genre_tower_defense" to "Tower Defense",
        "genre_city_builder" to "Aufbauspiel", "genre_sandbox" to "Sandbox", "genre_stealth" to "Stealth", "genre_soulslike" to "Soulslike", "genre_other" to "Spiel"
    )

    private val es = mapOf(
        "app_title" to "Biblioteca de Epic", "login_headline" to "Tu biblioteca de Epic, en un solo lugar.",
        "login_privacy" to "Tu contraseña se queda en Epic. Inicia sesión en la página oficial de Epic.",
        "login_open" to "INICIAR SESIÓN EN EPIC", "login_instructions" to "Después de iniciar sesión, copia el authorizationCode y pégalo aquí.",
        "auth_code" to "Código de autorización / JSON", "paste" to "PEGAR", "connect" to "CONECTAR",
        "loading_start" to "Iniciando…", "loading_session" to "Abriendo tu sesión guardada de Epic…",
        "loading_refresh" to "Actualizando tu sesión de Epic…", "loading_library" to "Cargando tu biblioteca y colecciones…",
        "loading_verify" to "Verificando tu sesión de Epic…", "error_title" to "Algo salió mal",
        "error_missing_code" to "No se encontró authorizationCode. Pega el código o el JSON de Epic.",
        "error_login" to "No se pudo iniciar sesión en Epic. Comprueba la conexión o solicita un código nuevo.",
        "error_session" to "No se pudo acceder a la sesión guardada. Comprueba la conexión e inténtalo de nuevo.",
        "error_refresh" to "No se pudo actualizar la sesión de Epic. Comprueba la conexión e inténtalo de nuevo.",
        "error_library_refresh" to "No se pudo actualizar la biblioteca. Comprueba la conexión e inténtalo de nuevo.",
        "retry_session" to "REINTENTAR SESIÓN", "login_again" to "INICIAR SESIÓN DE NUEVO", "back_login" to "VOLVER AL INICIO",
        "nav_store" to "Tienda", "nav_library" to "Biblioteca", "nav_settings" to "Ajustes",
        "store_subtitle" to "Epic Games Store · En la aplicación", "library_subtitle" to "%1\$d juegos · %2\$s",
        "search" to "Buscar juegos…", "collections" to "COLECCIONES", "genres" to "GÉNEROS", "filter_all" to "Todos",
        "library_categories" to "CONTENIDO DE LA BIBLIOTECA", "category_games" to "Juegos", "category_tools" to "Herramientas",
        "sort" to "Ordenar", "sort_order_heading" to "ORDEN", "sort_player_heading" to "MODO DE JUEGO", "sort_genres_heading" to "GÉNERO",
        "sort_az" to "A–Z", "sort_za" to "Z–A", "sort_most_played" to "Más jugados", "sort_least_played" to "Menos jugados",
        "sort_most_used" to "Más usados", "sort_least_used" to "Menos usados",
        "sort_last_played" to "Jugado recientemente",
        "sort_single_player" to "Un jugador", "sort_multiplayer" to "Multijugador", "playtime_unknown" to "Epic no proporciona datos de tiempo de juego",
        "playtime_minutes" to "Tiempo de juego: %d min", "playtime_hours" to "Tiempo de juego: %d h", "playtime_hours_minutes" to "Tiempo de juego: %d h %d min",
        "known_total_playtime" to "Total conocido",
        "empty_library" to "Ningún juego coincide con estos filtros.", "empty_collection" to "No hay juegos coincidentes en esta colección.",
        "unnamed_game" to "Juego de Epic", "store_loading" to "Cargando la tienda…", "store_load_error" to "No se pudo abrir la tienda. Comprueba la conexión e inténtalo de nuevo.",
        "store_retry" to "Reintentar", "store_checkout" to "Pago", "store_home" to "Inicio", "store_reload" to "Recargar",
        "settings_profile" to "CUENTA", "account_connected" to "Conectado como %s", "language" to "Idioma",
        "language_help" to "Elige el idioma que se usará en toda la aplicación.", "theme" to "Apariencia", "theme_system" to "Sistema",
        "theme_light" to "Claro", "theme_dark" to "Oscuro", "updates" to "Actualizaciones de la app",
        "updates_help" to "Busca e instala una nueva versión desde aquí.", "check_updates" to "BUSCAR ACTUALIZACIONES",
        "update_not_checked" to "Pulsa el botón para buscar una nueva versión.",
        "update_not_configured" to "La fuente de actualizaciones aún no está conectada.", "update_checking" to "Buscando actualizaciones…",
        "update_latest" to "Tienes la versión más reciente.", "update_available" to "La versión %s está lista.",
        "update_install" to "DESCARGAR E INSTALAR", "update_permission" to "Android necesita permiso para instalar la actualización. Concédelo y continúa.",
        "continue" to "CONTINUAR", "update_downloading" to "Descargando la versión %s…",
        "update_installer" to "Se abrió el instalador de Android. Aprueba la actualización para terminar.",
        "update_failed" to "No se pudo descargar la información o el archivo de actualización. Inténtalo más tarde.",
        "update_prompt_title" to "Actualización disponible", "update_prompt_body" to "La versión %s de Epic Library está lista para descargar.",
        "update_action" to "ACTUALIZAR", "later" to "MÁS TARDE", "logout" to "Cerrar sesión",
        "logout_title" to "¿Cerrar sesión de Epic?", "logout_message" to "Se eliminará de este dispositivo tu sesión guardada de Epic.",
        "logout_confirm" to "CERRAR SESIÓN", "cancel" to "CANCELAR", "version" to "Versión %s", "refreshing" to "Actualizando…",
        "genre_action" to "Acción", "genre_action_adventure" to "Acción y aventura", "genre_adventure" to "Aventura",
        "genre_rpg" to "Rol", "genre_strategy" to "Estrategia", "genre_simulation" to "Simulación", "genre_sports" to "Deportes",
        "genre_racing" to "Carreras", "genre_shooter" to "Disparos", "genre_fps" to "Disparos en primera persona", "genre_tps" to "Disparos en tercera persona",
        "genre_platformer" to "Plataformas", "genre_puzzle" to "Rompecabezas", "genre_horror" to "Terror", "genre_survival" to "Supervivencia",
        "genre_indie" to "Independiente", "genre_open_world" to "Mundo abierto", "genre_fighting" to "Lucha", "genre_family" to "Familiar",
        "genre_casual" to "Casual", "genre_card" to "Cartas", "genre_mmo" to "MMO", "genre_mmorpg" to "MMORPG",
        "genre_free_to_play" to "Gratis", "genre_metroidvania" to "Metroidvania", "genre_roguelike" to "Roguelike",
        "genre_roguelite" to "Roguelite", "genre_turn_based" to "Por turnos", "genre_tower_defense" to "Defensa de torres",
        "genre_city_builder" to "Construcción de ciudades", "genre_sandbox" to "Sandbox", "genre_stealth" to "Sigilo", "genre_soulslike" to "Soulslike", "genre_other" to "Juego"
    )

    private val ru = mapOf(
        "app_title" to "Библиотека Epic", "login_headline" to "Вся библиотека Epic в одном месте.",
        "login_privacy" to "Пароль остаётся у Epic. Войдите на официальной странице Epic.",
        "login_open" to "ВОЙТИ В EPIC", "login_instructions" to "После входа скопируйте authorizationCode и вставьте его сюда.",
        "auth_code" to "Код авторизации / JSON", "paste" to "ВСТАВИТЬ", "connect" to "ПОДКЛЮЧИТЬ",
        "loading_start" to "Запуск…", "loading_session" to "Открываем сохранённый сеанс Epic…",
        "loading_refresh" to "Обновляем сеанс Epic…", "loading_library" to "Загружаем библиотеку и коллекции…",
        "loading_verify" to "Проверяем сеанс Epic…", "error_title" to "Что-то пошло не так",
        "error_missing_code" to "Код authorizationCode не найден. Вставьте код или JSON от Epic.",
        "error_login" to "Не удалось войти в Epic. Проверьте подключение или запросите новый код.",
        "error_session" to "Не удалось получить сохранённый сеанс. Проверьте подключение и попробуйте снова.",
        "error_refresh" to "Не удалось обновить сеанс Epic. Проверьте подключение и попробуйте снова.",
        "error_library_refresh" to "Не удалось обновить библиотеку. Проверьте подключение и попробуйте снова.",
        "retry_session" to "ПОВТОРИТЬ ПОПЫТКУ", "login_again" to "ВОЙТИ СНОВА", "back_login" to "К ЭКРАНУ ВХОДА",
        "nav_store" to "Магазин", "nav_library" to "Библиотека", "nav_settings" to "Настройки",
        "store_subtitle" to "Epic Games Store · В приложении", "library_subtitle" to "%1\$d игр · %2\$s",
        "search" to "Поиск игр…", "collections" to "КОЛЛЕКЦИИ", "genres" to "ЖАНРЫ", "filter_all" to "Все",
        "library_categories" to "СОДЕРЖИМОЕ БИБЛИОТЕКИ", "category_games" to "Игры", "category_tools" to "Инструменты",
        "sort" to "Сортировка", "sort_order_heading" to "ПОРЯДОК", "sort_player_heading" to "РЕЖИМ ИГРЫ", "sort_genres_heading" to "ЖАНР",
        "sort_az" to "А–Я", "sort_za" to "Я–А", "sort_most_played" to "Сначала часто играемые", "sort_least_played" to "Сначала редко играемые",
        "sort_most_used" to "Чаще использовались", "sort_least_used" to "Реже использовались",
        "sort_last_played" to "Недавно сыгранные",
        "sort_single_player" to "Одиночная игра", "sort_multiplayer" to "Сетевая игра", "playtime_unknown" to "Epic не предоставляет данные о времени игры",
        "playtime_minutes" to "Время игры: %d мин", "playtime_hours" to "Время игры: %d ч", "playtime_hours_minutes" to "Время игры: %d ч %d мин",
        "known_total_playtime" to "Известное общее время",
        "empty_library" to "Нет игр, соответствующих фильтрам.", "empty_collection" to "В этой коллекции нет подходящих игр.",
        "unnamed_game" to "Игра Epic", "store_loading" to "Загружаем магазин…", "store_load_error" to "Не удалось открыть магазин. Проверьте подключение и попробуйте снова.",
        "store_retry" to "Повторить", "store_checkout" to "Оформление заказа", "store_home" to "Главная", "store_reload" to "Обновить",
        "settings_profile" to "АККАУНТ", "account_connected" to "Подключено: %s", "language" to "Язык",
        "language_help" to "Выберите язык приложения.", "theme" to "Оформление", "theme_system" to "Системная",
        "theme_light" to "Светлая", "theme_dark" to "Тёмная", "updates" to "Обновления приложения",
        "updates_help" to "Проверить и установить новую версию здесь.", "check_updates" to "ПРОВЕРИТЬ ОБНОВЛЕНИЯ",
        "update_not_checked" to "Нажмите кнопку, чтобы проверить наличие новой версии.",
        "update_not_configured" to "Источник обновлений ещё не подключён.", "update_checking" to "Проверяем обновления…",
        "update_latest" to "Установлена последняя версия.", "update_available" to "Версия %s готова.",
        "update_install" to "СКАЧАТЬ И УСТАНОВИТЬ", "update_permission" to "Android требуется разрешение на установку обновления. Разрешите и продолжите.",
        "continue" to "ПРОДОЛЖИТЬ", "update_downloading" to "Скачиваем версию %s…",
        "update_installer" to "Открылся установщик Android. Подтвердите обновление.",
        "update_failed" to "Не удалось загрузить сведения или файл обновления. Попробуйте позже.",
        "update_prompt_title" to "Доступно обновление", "update_prompt_body" to "Версию %s приложения Epic Library можно скачать.",
        "update_action" to "ОБНОВИТЬ", "later" to "ПОЗЖЕ", "logout" to "Выйти",
        "logout_title" to "Выйти из Epic?", "logout_message" to "Сохранённый сеанс Epic будет удалён с этого устройства.",
        "logout_confirm" to "ВЫЙТИ", "cancel" to "ОТМЕНА", "version" to "Версия %s", "refreshing" to "Обновляем…",
        "genre_action" to "Экшен", "genre_action_adventure" to "Приключенческий экшен", "genre_adventure" to "Приключения",
        "genre_rpg" to "Ролевая игра", "genre_strategy" to "Стратегия", "genre_simulation" to "Симулятор", "genre_sports" to "Спорт",
        "genre_racing" to "Гонки", "genre_shooter" to "Шутер", "genre_fps" to "Шутер от первого лица", "genre_tps" to "Шутер от третьего лица",
        "genre_platformer" to "Платформер", "genre_puzzle" to "Головоломка", "genre_horror" to "Ужасы", "genre_survival" to "Выживание",
        "genre_indie" to "Инди", "genre_open_world" to "Открытый мир", "genre_fighting" to "Файтинг", "genre_family" to "Семейная",
        "genre_casual" to "Казуальная", "genre_card" to "Карточная", "genre_mmo" to "MMO", "genre_mmorpg" to "MMORPG",
        "genre_free_to_play" to "Бесплатная", "genre_metroidvania" to "Метроидвания", "genre_roguelike" to "Рогалик",
        "genre_roguelite" to "Рогалайт", "genre_turn_based" to "Пошаговая", "genre_tower_defense" to "Защита башен",
        "genre_city_builder" to "Градостроительная", "genre_sandbox" to "Песочница", "genre_stealth" to "Стелс", "genre_soulslike" to "Soulslike", "genre_other" to "Игра"
    )

    private val dictionaries = mapOf(
        AppLanguage.TURKISH to tr,
        AppLanguage.ENGLISH to en,
        AppLanguage.GERMAN to de,
        AppLanguage.SPANISH to es,
        AppLanguage.RUSSIAN to ru
    )

    fun text(language: AppLanguage, key: String, vararg args: Any): String {
        val template = dictionaries[language]?.get(key) ?: en[key] ?: key
        return if (args.isEmpty()) template else String.format(Locale.forLanguageTag(language.localeTag), template, *args)
    }

    fun librarySubtitle(language: AppLanguage, count: Int, displayName: String): String {
        val word = when (language) {
            AppLanguage.TURKISH -> "oyun"
            AppLanguage.ENGLISH -> if (count == 1) "game" else "games"
            AppLanguage.GERMAN -> if (count == 1) "Spiel" else "Spiele"
            AppLanguage.SPANISH -> if (count == 1) "juego" else "juegos"
            AppLanguage.RUSSIAN -> {
                val mod100 = count % 100
                val mod10 = count % 10
                when {
                    mod100 in 11..14 -> "игр"
                    mod10 == 1 -> "игра"
                    mod10 in 2..4 -> "игры"
                    else -> "игр"
                }
            }
        }
        return "$count $word · $displayName"
    }

    fun genre(language: AppLanguage, id: String): String {
        val key = when (id) {
            "action", "action_adventure", "adventure", "rpg", "strategy", "simulation", "sports", "racing",
            "shooter", "fps", "tps", "platformer", "puzzle", "horror", "survival", "indie", "open_world",
            "fighting", "family", "casual", "card", "mmo", "mmorpg", "free_to_play", "metroidvania",
            "roguelike", "roguelite", "turn_based", "tower_defense", "city_builder", "sandbox", "stealth", "soulslike" -> "genre_$id"
            else -> "genre_other"
        }
        return text(language, key)
    }

    fun playtime(language: AppLanguage, minutes: Long?): String {
        if (minutes == null) return text(language, "playtime_unknown")
        val hours = minutes / 60L
        val remainingMinutes = minutes % 60L
        return when {
            hours > 0L && remainingMinutes > 0L -> text(language, "playtime_hours_minutes", hours, remainingMinutes)
            hours > 0L -> text(language, "playtime_hours", hours)
            else -> text(language, "playtime_minutes", minutes)
        }
    }

    fun compactDuration(language: AppLanguage, minutes: Long): String {
        val hours = minutes / 60L
        val remainingMinutes = minutes % 60L
        return when (language) {
            AppLanguage.TURKISH -> when {
                hours > 0L && remainingMinutes > 0L -> "$hours sa $remainingMinutes dk"
                hours > 0L -> "$hours sa"
                else -> "$minutes dk"
            }
            AppLanguage.ENGLISH -> when {
                hours > 0L && remainingMinutes > 0L -> "$hours hr $remainingMinutes min"
                hours > 0L -> "$hours hr"
                else -> "$minutes min"
            }
            AppLanguage.GERMAN -> when {
                hours > 0L && remainingMinutes > 0L -> "$hours Std. $remainingMinutes Min."
                hours > 0L -> "$hours Std."
                else -> "$minutes Min."
            }
            AppLanguage.SPANISH -> when {
                hours > 0L && remainingMinutes > 0L -> "$hours h $remainingMinutes min"
                hours > 0L -> "$hours h"
                else -> "$minutes min"
            }
            AppLanguage.RUSSIAN -> when {
                hours > 0L && remainingMinutes > 0L -> "$hours ч $remainingMinutes мин"
                hours > 0L -> "$hours ч"
                else -> "$minutes мин"
            }
        }
    }
}
