package com.epiclibrary.mobile.ui

import android.app.Activity
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.epiclibrary.mobile.BuildConfig
import com.epiclibrary.mobile.data.AppUpdateInfo
import com.epiclibrary.mobile.data.AppUpdateManager
import com.epiclibrary.mobile.data.AppUpdateStatus
import com.epiclibrary.mobile.data.EpicApi
import com.epiclibrary.mobile.data.EpicAuth
import com.epiclibrary.mobile.data.EpicAuthException
import com.epiclibrary.mobile.data.EpicToken
import com.epiclibrary.mobile.data.Game
import com.epiclibrary.mobile.data.GameCollection
import com.epiclibrary.mobile.data.LibraryItemKind
import com.epiclibrary.mobile.data.RealEpicApi
import com.epiclibrary.mobile.data.SecureTokenStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.net.URLDecoder
import java.text.Collator

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { EpicLibraryApp() }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private sealed class AppState {
    data object Login : AppState()
    data class Loading(val message: String) : AppState()
    data class Ready(
        val games: List<Game>,
        val collections: List<GameCollection>,
        val displayName: String,
        val isRefreshing: Boolean = false,
        val refreshError: String? = null
    ) : AppState()
    data class Error(val message: String, val retrySession: Boolean = false) : AppState()
}

private enum class AppPage { STORE, LIBRARY, SETTINGS }

private const val STORE_HOME_URL = "https://store.epicgames.com/"
private const val STORE_AGE_DIALOG_LAYOUT_FIX = """
(() => {
  if (window.__epicLibraryStoreLayoutFixV3) return true;

  const managedStyles = new WeakMap();
  const setImportant = (element, property, value) => {
    if (!element) return;
    let saved = managedStyles.get(element);
    if (!saved) {
      saved = new Map();
      managedStyles.set(element, saved);
    }
    if (!saved.has(property)) {
      saved.set(property, {
        value: element.style.getPropertyValue(property),
        priority: element.style.getPropertyPriority(property)
      });
    }
    const nextValue = String(value);
    if (element.style.getPropertyValue(property) !== nextValue ||
        element.style.getPropertyPriority(property) !== "important") {
      element.style.setProperty(property, nextValue, "important");
    }
  };
  const restoreManagedStyles = (element) => {
    const saved = element && managedStyles.get(element);
    if (!saved) return;
    saved.forEach(({ value, priority }, property) => {
      if (value) element.style.setProperty(property, value, priority);
      else element.style.removeProperty(property);
    });
    managedStyles.delete(element);
  };

  const ageMarkers = [
    "date of birth",
    "doğum tarih",
    "geburtsdatum",
    "fecha de nacimiento",
    "дата рождения"
  ];

  const fixAgeDialog = () => {
    const dialog = [...document.querySelectorAll('[role="dialog"]')].find((element) => {
      const text = (element.innerText || "").toLocaleLowerCase();
      return ageMarkers.some((marker) => text.includes(marker));
    });
    if (!dialog) return;

    const viewportHeight = Math.ceil(
      (window.visualViewport && window.visualViewport.height) ||
      window.innerHeight ||
      document.documentElement.clientHeight
    );
    if (viewportHeight <= 0) return;

    const dialogContainer = dialog.parentElement;
    const takeover = dialogContainer && dialogContainer.parentElement;
    const viewportSize = viewportHeight + "px";

    [takeover, dialogContainer, dialog].forEach((element) => {
      if (!element) return;
      const currentHeight = element.getBoundingClientRect().height;
      if (Math.abs(currentHeight - viewportHeight) > 2) {
        element.style.setProperty("height", viewportSize, "important");
        element.style.setProperty("min-height", viewportSize, "important");
        element.style.setProperty("max-height", viewportSize, "important");
      }
    });

    if (dialog.style.getPropertyValue("overflow-y") !== "auto" ||
        dialog.style.getPropertyPriority("overflow-y") !== "important") {
      dialog.style.setProperty("overflow-y", "auto", "important");
    }
  };

  let observedNavigationRoot = null;
  let currentDrawerElements = [];
  let currentFlyoutElements = [];
  let currentAccountMenuElements = [];
  let currentLocaleMenuElements = [];
  let currentPurchaseElements = [];
  const fixMobileDrawer = () => {
    const navigation = document.querySelector("egs-navigation");
    const root = navigation && navigation.shadowRoot;
    if (!root) return;

    if (observedNavigationRoot !== root) {
      observedNavigationRoot = root;
      new MutationObserver(scheduleFix).observe(root, {
        childList: true,
        subtree: true,
        attributes: true,
        attributeFilter: [
          "aria-expanded",
          "data-mobile-drawer-open",
          "data-mobile-drawer-has-opened",
          "data-mobile-drawer-has-closed",
          "data-flyout-open",
          "active",
          "class"
        ]
      });
    }

    const toggle = root.querySelector("#mobile-drawer-toggle");
    const drawer = root.querySelector("#mobile-drawer");
    const header = root.querySelector("#global-header");
    const flyout = root.querySelector("epic-wf-nav-flyout-menu");
    const flyoutMenu = flyout && flyout.shadowRoot && flyout.shadowRoot.querySelector("#nav-flyout-menu");
    const accountButton = root.querySelector(".dropdown--account .dropdown__button");
    const accountMenu = root.querySelector("#nav-account-menu");
    const localeButton = root.querySelector(".dropdown--locale .dropdown__button");
    const localeMenu = root.querySelector("#nav-locale-menu");
    const isOpen = !!(toggle && toggle.getAttribute("aria-expanded") === "true");
    const isFlyoutOpen = !!(
      flyout &&
      (flyout.getAttribute("active") === "true" ||
       (flyout.shadowRoot && flyout.shadowRoot.querySelector("#nav-flyout-toggle")?.getAttribute("aria-expanded") === "true"))
    );
    const isAccountMenuOpen = !!(
      accountButton && accountButton.getAttribute("aria-expanded") === "true" && accountMenu
    );
    const isLocaleMenuOpen = !!(
      localeButton && localeButton.getAttribute("aria-expanded") === "true" && localeMenu
    );

    const viewportHeight = Math.ceil(
      (window.visualViewport && window.visualViewport.height) ||
      document.documentElement.clientHeight ||
      window.innerHeight
    );
    if (viewportHeight <= 0) return;

    const headerHeight = Math.ceil((header && header.getBoundingClientRect().height) || 0);
    const drawerHeight = Math.max(0, viewportHeight - headerHeight);
    const viewportSize = viewportHeight + "px";
    const drawerSize = drawerHeight + "px";
    if (isOpen) {
      const elements = [document.documentElement, document.body, drawer].filter(Boolean);
      currentDrawerElements = [...new Set(elements)];
      [document.documentElement, document.body].forEach((element) => {
        setImportant(element, "height", viewportSize);
        setImportant(element, "min-height", viewportSize);
        setImportant(element, "max-height", viewportSize);
      });
      if (drawer) {
        setImportant(drawer, "height", drawerSize);
        setImportant(drawer, "min-height", drawerSize);
        setImportant(drawer, "max-height", drawerSize);
        setImportant(drawer, "overflow-y", "auto");
        setImportant(drawer, "overscroll-behavior", "contain");
        setImportant(drawer, "-webkit-overflow-scrolling", "touch");
      }
    } else {
      currentDrawerElements.forEach(restoreManagedStyles);
      currentDrawerElements = [];
    }

    if (isFlyoutOpen && flyoutMenu && !isOpen) {
      currentFlyoutElements = [flyoutMenu];
      setImportant(flyoutMenu, "height", drawerSize);
      setImportant(flyoutMenu, "min-height", drawerSize);
      setImportant(flyoutMenu, "max-height", drawerSize);
      setImportant(flyoutMenu, "overflow-y", "auto");
      setImportant(flyoutMenu, "overflow-x", "hidden");
      setImportant(flyoutMenu, "overscroll-behavior", "contain");
      setImportant(flyoutMenu, "-webkit-overflow-scrolling", "touch");
    } else {
      currentFlyoutElements.forEach(restoreManagedStyles);
      currentFlyoutElements = [];
    }

    if (isAccountMenuOpen) {
      const menuTop = Math.max(0, Math.ceil(accountMenu.getBoundingClientRect().top));
      const menuHeight = Math.max(0, viewportHeight - menuTop);
      const menuSize = menuHeight + "px";
      currentAccountMenuElements = [accountMenu];
      setImportant(accountMenu, "height", menuSize);
      setImportant(accountMenu, "min-height", menuSize);
      setImportant(accountMenu, "max-height", menuSize);
      setImportant(accountMenu, "overflow-y", "auto");
      setImportant(accountMenu, "overscroll-behavior", "contain");
      setImportant(accountMenu, "-webkit-overflow-scrolling", "touch");
    } else {
      currentAccountMenuElements.forEach(restoreManagedStyles);
      currentAccountMenuElements = [];
    }

    if (isLocaleMenuOpen) {
      const menuTop = Math.max(0, Math.ceil(localeMenu.getBoundingClientRect().top));
      const menuHeight = Math.max(0, viewportHeight - menuTop);
      const menuSize = menuHeight + "px";
      currentLocaleMenuElements = [localeMenu];
      setImportant(localeMenu, "height", menuSize);
      setImportant(localeMenu, "min-height", menuSize);
      setImportant(localeMenu, "max-height", menuSize);
      setImportant(localeMenu, "overflow-y", "auto");
      setImportant(localeMenu, "overscroll-behavior", "contain");
      setImportant(localeMenu, "-webkit-overflow-scrolling", "touch");
    } else {
      currentLocaleMenuElements.forEach(restoreManagedStyles);
      currentLocaleMenuElements = [];
    }
  };

  const fixPurchaseOverlay = () => {
    const container = document.querySelector("#webPurchaseContainer");
    const iframe = container && container.querySelector("iframe");
    if (!container || !iframe) {
      currentPurchaseElements.forEach(restoreManagedStyles);
      currentPurchaseElements = [];
      return;
    }

    const viewportHeight = Math.ceil(
      (window.visualViewport && window.visualViewport.height) ||
      window.innerHeight ||
      document.documentElement.clientHeight
    );
    if (viewportHeight <= 0) return;
    const viewportSize = viewportHeight + "px";
    currentPurchaseElements = [document.documentElement, document.body, container, iframe];

    [document.documentElement, document.body].forEach((element) => {
      setImportant(element, "height", viewportSize);
      setImportant(element, "min-height", viewportSize);
      setImportant(element, "max-height", viewportSize);
    });
    [container, iframe].forEach((element) => {
      setImportant(element, "height", viewportSize);
      setImportant(element, "min-height", viewportSize);
      setImportant(element, "max-height", viewportSize);
      setImportant(element, "width", "100vw");
    });
    setImportant(container, "position", "fixed");
    setImportant(container, "inset", "0");
    setImportant(container, "overflow", "auto");
    setImportant(iframe, "display", "block");
    setImportant(iframe, "border", "0");
  };

  let scheduled = false;
  const scheduleFix = () => {
    if (scheduled) return;
    scheduled = true;
    requestAnimationFrame(() => {
      scheduled = false;
      fixAgeDialog();
      fixMobileDrawer();
      fixPurchaseOverlay();
    });
  };

  window.__epicLibraryStoreLayoutFixV3 = true;
  new MutationObserver(scheduleFix).observe(document.documentElement, {
    childList: true,
    subtree: true,
    characterData: true,
    attributes: true,
    attributeFilter: ["class", "style", "aria-hidden"]
  });
  window.addEventListener("resize", scheduleFix, { passive: true });
  if (window.visualViewport) {
    window.visualViewport.addEventListener("resize", scheduleFix, { passive: true });
  }
  fixAgeDialog();
  fixMobileDrawer();
  fixPurchaseOverlay();
  return true;
})()
"""

@Composable
fun EpicLibraryApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val auth = remember { EpicAuth() }
    val api: EpicApi = remember { RealEpicApi() }
    val sessionStore = remember { SecureTokenStore(context) }
    val preferences = remember { AppPreferences(context) }
    val updateManager = remember { AppUpdateManager(context) }
    val refreshMutex = remember { Mutex() }

    var language by remember { mutableStateOf(preferences.language()) }
    var themeMode by remember { mutableStateOf(preferences.theme()) }
    var state by remember { mutableStateOf<AppState>(AppState.Loading(AppStrings.text(language, "loading_start"))) }
    var code by remember { mutableStateOf("") }
    var updateStatus by remember { mutableStateOf<AppUpdateStatus>(AppUpdateStatus.NotChecked) }
    var showUpdatePrompt by remember { mutableStateOf(false) }
    fun text(key: String, vararg args: Any): String = AppStrings.text(language, key, *args)

    suspend fun checkForUpdates() {
        updateStatus = AppUpdateStatus.Checking
        val result = updateManager.checkForUpdate()
        updateStatus = result
        showUpdatePrompt = result is AppUpdateStatus.Available
    }

    fun installUpdate(update: AppUpdateInfo) {
        scope.launch {
            showUpdatePrompt = false
            if (!updateManager.canRequestInstallPackages()) {
                updateStatus = AppUpdateStatus.PermissionRequired(update)
                runCatching { context.startActivity(updateManager.installPermissionSettingsIntent()) }
                    .onFailure { updateStatus = AppUpdateStatus.Failed("install permission") }
                return@launch
            }

            updateStatus = AppUpdateStatus.Downloading(update)
            val apk = runCatching { updateManager.downloadUpdate(update) }.getOrElse {
                updateStatus = AppUpdateStatus.Failed("download")
                return@launch
            }
            runCatching { context.startActivity(updateManager.installerIntent(apk)) }
                .onSuccess { updateStatus = AppUpdateStatus.InstallerOpened }
                .onFailure { updateStatus = AppUpdateStatus.Failed("installer") }
        }
    }

    suspend fun loadWithToken(token: EpicToken, showLoading: Boolean = true) {
        if (showLoading) state = AppState.Loading(text("loading_library"))
        // Store the rotated refresh token before any follow-up request can fail.
        sessionStore.saveSession(token)
        val (account, games, collections) = withContext(Dispatchers.IO) {
            val account = auth.verify(token.accessToken)
            val games = api.loadLibrary(token.accessToken, account.accountId, language.localeTag)
            val collections = api.loadCollections(token.accessToken, account.accountId)
            Triple(account, games, collections)
        }
        sessionStore.saveDisplayName(account.displayName)
        state = AppState.Ready(games, collections, account.displayName)
        code = ""
    }

    suspend fun refreshAndLoadSavedSession(showLoading: Boolean = true) = refreshMutex.withLock {
        val refreshToken = sessionStore.loadRefreshToken()
        if (refreshToken.isNullOrBlank()) {
            val accessToken = sessionStore.loadAccessToken()
            val expiresAt = sessionStore.loadAccessExpiresAt()
            if (!accessToken.isNullOrBlank() && expiresAt > System.currentTimeMillis() + 60_000L) {
                loadWithToken(
                    EpicToken(
                        accessToken = accessToken,
                        refreshToken = null,
                        expiresInSeconds = ((expiresAt - System.currentTimeMillis()) / 1000L).coerceAtLeast(60L)
                    ),
                    showLoading
                )
                return@withLock
            }
            throw IllegalStateException("No saved Epic session")
        }

        // Epic rotates refresh tokens. Read and refresh under one lock so two
        // tab taps cannot reuse the same one-time refresh token concurrently.
        val refreshed = withContext(Dispatchers.IO) { auth.refresh(refreshToken) }
        sessionStore.saveSession(refreshed)
        loadWithToken(refreshed, showLoading)
    }

    suspend fun restoreSession() {
        val savedAccessToken = sessionStore.loadAccessToken()
        val accessExpiresAt = sessionStore.loadAccessExpiresAt()
        val refreshToken = sessionStore.loadRefreshToken()
        val hasValidAccessToken = !savedAccessToken.isNullOrBlank() &&
            accessExpiresAt > System.currentTimeMillis() + 60_000L

        if (hasValidAccessToken) {
            state = AppState.Loading(text("loading_session"))
            val savedAttempt = runCatching {
                loadWithToken(
                    EpicToken(
                        accessToken = savedAccessToken!!,
                        refreshToken = refreshToken,
                        expiresInSeconds = ((accessExpiresAt - System.currentTimeMillis()) / 1000L).coerceAtLeast(60L)
                    ),
                    showLoading = false
                )
            }
            if (savedAttempt.isSuccess) return
        }

        if (refreshToken.isNullOrBlank()) {
            state = if (hasValidAccessToken) {
                AppState.Error(text("error_session"), retrySession = true)
            } else {
                AppState.Login
            }
            return
        }

        state = AppState.Loading(text("loading_refresh"))
        val refreshAttempt = runCatching { refreshAndLoadSavedSession(showLoading = false) }
        if (refreshAttempt.isFailure) {
            val failure = refreshAttempt.exceptionOrNull()
            if (failure is EpicAuthException && failure.refreshRejected) {
                sessionStore.clear()
                state = AppState.Login
            } else {
                state = AppState.Error(text("error_refresh"), retrySession = true)
            }
        }
    }

    fun refreshLibrary() {
        val current = state as? AppState.Ready ?: return
        if (current.isRefreshing) return
        state = current.copy(isRefreshing = true, refreshError = null)
        scope.launch {
            runCatching { refreshAndLoadSavedSession(showLoading = false) }
                .onFailure { failure ->
                    if (failure is EpicAuthException && failure.refreshRejected) {
                        sessionStore.clear()
                        state = AppState.Login
                    } else {
                        val latest = state as? AppState.Ready
                        if (latest != null) {
                            state = latest.copy(isRefreshing = false, refreshError = text("error_library_refresh"))
                        }
                    }
                }
        }
    }

    LaunchedEffect(Unit) {
        restoreSession()
        checkForUpdates()
    }

    fun openEpicLogin() {
        context.startActivity(Intent(Intent.ACTION_VIEW, auth.buildLoginUrl()))
    }

    fun pasteClipboard() {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        code = clipboard.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
    }

    fun submitCode() {
        val authCode = extractAuthorizationCode(code)
        if (authCode.isBlank()) {
            state = AppState.Error(text("error_missing_code"))
            return
        }
        scope.launch {
            state = AppState.Loading(text("loading_verify"))
            runCatching {
                val token = withContext(Dispatchers.IO) { auth.exchangeAuthorizationCode(authCode) }
                loadWithToken(token)
            }.onFailure {
                state = AppState.Error(text("error_login"))
            }
        }
    }

    val systemDark = androidx.compose.foundation.isSystemInDarkTheme()
    val useDarkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> systemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }
    val colors = if (useDarkTheme) {
        darkColorScheme(
            primary = Color(0xFFB6A6FF),
            secondary = Color(0xFF80D8CF),
            background = Color(0xFF0E1016),
            surface = Color(0xFF171A22),
            surfaceVariant = Color(0xFF232733),
            onBackground = Color(0xFFF3F1F8),
            onSurface = Color(0xFFF3F1F8),
            onSurfaceVariant = Color(0xFFB8BBC7)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF5746A8),
            secondary = Color(0xFF176B66),
            background = Color(0xFFF4F5FA),
            surface = Color.White,
            surfaceVariant = Color(0xFFE9EAF2),
            onBackground = Color(0xFF171821),
            onSurface = Color(0xFF171821),
            onSurfaceVariant = Color(0xFF5F6270)
        )
    }

    MaterialTheme(colorScheme = colors) {
        Surface(Modifier.fillMaxSize(), color = colors.background) {
            when (val current = state) {
                AppState.Login -> LoginScreen(
                    language = language,
                    code = code,
                    onCodeChange = { code = it },
                    onOpenEpic = ::openEpicLogin,
                    onPaste = ::pasteClipboard,
                    onSubmit = ::submitCode
                )
                is AppState.Loading -> LoadingScreen(current.message)
                is AppState.Error -> ErrorScreen(
                    language = language,
                    message = current.message,
                    code = code,
                    retrySession = current.retrySession,
                    onCodeChange = { code = it },
                    onRetrySession = { scope.launch { restoreSession() } },
                    onLogin = { state = AppState.Login }
                )
                is AppState.Ready -> HomeScreen(
                    language = language,
                    themeMode = themeMode,
                    games = current.games,
                    collections = current.collections,
                    displayName = current.displayName,
                    isRefreshing = current.isRefreshing,
                    refreshError = current.refreshError,
                    updateStatus = updateStatus,
                    onSelectLanguage = { selected ->
                        preferences.setLanguage(selected)
                        language = selected
                        refreshLibrary()
                    },
                    onSelectTheme = { selected ->
                        preferences.setTheme(selected)
                        themeMode = selected
                    },
                    onCheckUpdates = { scope.launch { checkForUpdates() } },
                    onInstallUpdate = ::installUpdate,
                    onRefreshLibrary = ::refreshLibrary,
                    onLogout = {
                        sessionStore.clear()
                        state = AppState.Login
                        code = ""
                    }
                )
            }

            val availableUpdate = (updateStatus as? AppUpdateStatus.Available)?.update
            if (state is AppState.Ready && showUpdatePrompt && availableUpdate != null) {
                AlertDialog(
                    onDismissRequest = { showUpdatePrompt = false },
                    title = { Text(text("update_prompt_title")) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(text("update_prompt_body", availableUpdate.versionName))
                            if (availableUpdate.releaseNotes.isNotBlank()) Text(availableUpdate.releaseNotes)
                        }
                    },
                    confirmButton = {
                        Button(onClick = { installUpdate(availableUpdate) }) { Text(text("update_action")) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showUpdatePrompt = false }) { Text(text("later")) }
                    }
                )
            }
        }
    }
}

@Composable
private fun LoginScreen(
    language: AppLanguage,
    code: String,
    onCodeChange: (String) -> Unit,
    onOpenEpic: () -> Unit,
    onPaste: () -> Unit,
    onSubmit: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(76.dp).clip(RoundedCornerShape(24.dp)).background(colors.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text("E", color = colors.onPrimaryContainer, fontSize = 36.sp, fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.height(22.dp))
        Text(AppStrings.text(language, "app_title"), fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            AppStrings.text(language, "login_headline"),
            color = colors.onSurfaceVariant,
            fontSize = 16.sp
        )
        Spacer(Modifier.height(28.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = colors.surface)
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(AppStrings.text(language, "login_privacy"), color = colors.onSurfaceVariant)
                Button(onClick = onOpenEpic, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    Text(AppStrings.text(language, "login_open"), fontWeight = FontWeight.Bold)
                }
                Text(
                    AppStrings.text(language, "login_instructions"),
                    color = colors.onSurfaceVariant,
                    fontSize = 13.sp
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = onCodeChange,
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    label = { Text(AppStrings.text(language, "auth_code")) },
                    shape = RoundedCornerShape(16.dp)
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onPaste, modifier = Modifier.weight(1f)) {
                        Text(AppStrings.text(language, "paste"), maxLines = 1)
                    }
                    Button(onClick = onSubmit, modifier = Modifier.weight(1f)) {
                        Text(AppStrings.text(language, "connect"), maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingScreen(message: String) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.fillMaxSize().background(colors.background), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(Modifier.height(18.dp))
            Text(message, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
private fun ErrorScreen(
    language: AppLanguage,
    message: String,
    code: String,
    retrySession: Boolean,
    onCodeChange: (String) -> Unit,
    onRetrySession: () -> Unit,
    onLogin: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = colors.surface)) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(AppStrings.text(language, "error_title"), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(message, color = colors.onSurfaceVariant)
                if (retrySession) {
                    Button(onClick = onRetrySession, modifier = Modifier.fillMaxWidth()) {
                        Text(AppStrings.text(language, "retry_session"))
                    }
                    TextButton(onClick = onLogin, modifier = Modifier.fillMaxWidth()) {
                        Text(AppStrings.text(language, "login_again"))
                    }
                } else {
                    OutlinedTextField(
                        value = code,
                        onValueChange = onCodeChange,
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        label = { Text(AppStrings.text(language, "auth_code")) }
                    )
                    Button(onClick = onLogin, modifier = Modifier.fillMaxWidth()) {
                        Text(AppStrings.text(language, "back_login"))
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    language: AppLanguage,
    themeMode: AppThemeMode,
    games: List<Game>,
    collections: List<GameCollection>,
    displayName: String,
    isRefreshing: Boolean,
    refreshError: String?,
    updateStatus: AppUpdateStatus,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onCheckUpdates: () -> Unit,
    onInstallUpdate: (AppUpdateInfo) -> Unit,
    onRefreshLibrary: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val hostActivity = remember(context) { context.findActivity() }
    val scope = rememberCoroutineScope()
    var storePageLoading by remember { mutableStateOf(true) }
    var storePageError by remember { mutableStateOf(false) }
    var storeCanGoBack by remember { mutableStateOf(false) }
    var storeFullscreenView by remember { mutableStateOf<View?>(null) }
    var storeFullscreenContainer by remember { mutableStateOf<FrameLayout?>(null) }
    var storeFullscreenCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }
    var previousScreenOrientation by remember { mutableIntStateOf(android.content.res.Configuration.ORIENTATION_PORTRAIT) }

    fun showSystemBars(show: Boolean) {
        val window = hostActivity?.window ?: return
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        if (show) {
            controller.show(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    fun exitStoreFullscreen() {
        val container = storeFullscreenContainer
        storeFullscreenContainer = null
        (container?.parent as? ViewGroup)?.removeView(container)
        val callback = storeFullscreenCallback
        storeFullscreenCallback = null
        storeFullscreenView = null
        showSystemBars(true)
        callback?.onCustomViewHidden()
        hostActivity?.let { activity ->
            val targetOrientation = previousScreenOrientation
            activity.requestedOrientation = if (targetOrientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE) {
                ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            } else {
                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
            activity.window.decorView.postDelayed({
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }, 700)
        }
    }

    val storeWebView = remember(context) {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.javaScriptCanOpenWindowsAutomatically = true
            settings.setSupportMultipleWindows(false)
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            settings.cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
            settings.userAgentString = settings.userAgentString
                .replace("; wv", "")
                .replace("Version/4.0 ", "")
            overScrollMode = WebView.OVER_SCROLL_IF_CONTENT_SCROLLS
            setOnTouchListener { view, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE ->
                        view.parent?.requestDisallowInterceptTouchEvent(true)
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                        view.parent?.requestDisallowInterceptTouchEvent(false)
                }
                false
            }
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView, newProgress: Int) {
                    storePageLoading = newProgress < 100
                    storeCanGoBack = view.canGoBack()
                }

                override fun onShowCustomView(view: View, callback: CustomViewCallback) {
                    if (storeFullscreenView != null) {
                        callback.onCustomViewHidden()
                        return
                    }
                    val activity = hostActivity
                    val decor = activity?.window?.decorView as? ViewGroup
                    if (activity == null || decor == null) {
                        callback.onCustomViewHidden()
                        return
                    }
                    previousScreenOrientation = activity.resources.configuration.orientation
                    (view.parent as? ViewGroup)?.removeView(view)
                    val fullscreenContainer = FrameLayout(activity).apply {
                        setBackgroundColor(android.graphics.Color.BLACK)
                        addView(
                            view,
                            FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        )
                    }
                    decor.addView(
                        fullscreenContainer,
                        ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    )
                    storeFullscreenView = view
                    storeFullscreenContainer = fullscreenContainer
                    storeFullscreenCallback = callback
                    activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    showSystemBars(false)
                }

                override fun onHideCustomView() {
                    exitStoreFullscreen()
                }
            }
            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView, url: String?, favicon: android.graphics.Bitmap?) {
                    storePageLoading = true
                    storePageError = false
                    storeCanGoBack = view.canGoBack()
                }

                override fun onPageFinished(view: WebView, url: String?) {
                    storePageLoading = false
                    storeCanGoBack = view.canGoBack()
                    val host = runCatching { Uri.parse(url).host.orEmpty() }.getOrDefault("")
                    if (host == "store.epicgames.com" || host.endsWith(".store.epicgames.com")) {
                        view.evaluateJavascript(STORE_AGE_DIALOG_LAYOUT_FIX, null)
                    }
                }

                override fun onReceivedError(
                    view: WebView,
                    request: WebResourceRequest,
                    error: android.webkit.WebResourceError
                ) {
                    if (request.isForMainFrame) {
                        storePageLoading = false
                        storePageError = true
                    }
                }

                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    // Keep store navigation and sign-in redirects inside the app.
                    return request.url.scheme !in setOf("http", "https")
                }
            }
        }
    }
    DisposableEffect(storeWebView) {
        onDispose {
            storeWebView.stopLoading()
            storeWebView.destroy()
        }
    }
    val storeRotation by rememberInfiniteTransition(label = "store-refresh").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(850, easing = LinearEasing)),
        label = "store-refresh"
    )

    fun refreshStore() {
        storePageError = false
        storePageLoading = true
        if (storeWebView.url.isNullOrBlank()) storeWebView.loadUrl(STORE_HOME_URL)
        else storeWebView.reload()
    }

    var selectedPage by remember { mutableStateOf(AppPage.STORE) }
    var libraryCategory by remember { mutableStateOf(LibraryCategory.ALL) }

    LaunchedEffect(storeWebView) {
        if (storeWebView.url.isNullOrBlank()) storeWebView.loadUrl(STORE_HOME_URL)
    }

    BackHandler(enabled = storeFullscreenView != null || selectedPage != AppPage.STORE || storeCanGoBack) {
        if (storeFullscreenView != null) exitStoreFullscreen()
        else if (selectedPage == AppPage.STORE && storeCanGoBack) storeWebView.goBack()
        else selectedPage = AppPage.STORE
    }

    fun selectPage(page: AppPage) {
        val reselected = page == selectedPage
        selectedPage = page
        when (page) {
            AppPage.STORE -> if (reselected) {
                storePageError = false
                storePageLoading = true
                storeWebView.loadUrl(STORE_HOME_URL)
            }
            AppPage.LIBRARY -> if (reselected) onRefreshLibrary()
            AppPage.SETTINGS -> Unit
        }
    }

    val knownLibraryPlaytimeMinutes = remember(games) {
        val uniqueGames = games.distinctBy { game ->
            game.id.ifBlank { "${game.namespace}:${game.catalogItemId}:${game.appName}:${game.title}" }
        }
        uniqueGames
            .asSequence()
            .filter { it.kind == LibraryItemKind.GAME }
            .mapNotNull { it.playtimeMinutes }
            .takeIf { it.any() }
            ?.sum()
    }

    val title = when (selectedPage) {
        AppPage.STORE -> AppStrings.text(language, "nav_store")
        AppPage.LIBRARY -> AppStrings.text(language, "nav_library")
        AppPage.SETTINGS -> AppStrings.text(language, "nav_settings")
    }
    val libraryCount = when (libraryCategory) {
        LibraryCategory.ALL -> games.size
        LibraryCategory.GAMES -> games.count { it.kind == LibraryItemKind.GAME }
        LibraryCategory.TOOLS -> games.count { it.kind == LibraryItemKind.TOOL }
    }
    val subtitle = when (selectedPage) {
        AppPage.STORE -> AppStrings.text(language, "store_subtitle")
        AppPage.LIBRARY -> AppStrings.librarySubtitle(language, libraryCount, displayName)
        AppPage.SETTINGS -> AppStrings.text(language, "account_connected", displayName)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            val compactLibraryHeader = selectedPage == AppPage.LIBRARY
            Surface(
                modifier = Modifier.statusBarsPadding(),
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 1.dp
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = if (compactLibraryHeader) 7.dp else 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(title, fontSize = if (compactLibraryHeader) 20.sp else 22.sp, fontWeight = FontWeight.Bold)
                        Text(
                            subtitle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = if (compactLibraryHeader) 11.sp else 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (selectedPage == AppPage.STORE) {
                        IconButton(
                            onClick = ::refreshStore,
                            modifier = Modifier.semantics {
                                contentDescription = AppStrings.text(language, "store_reload")
                            }
                        ) {
                            val refreshColor = MaterialTheme.colorScheme.primary
                            Canvas(
                                Modifier
                                    .size(22.dp)
                                    .graphicsLayer {
                                        rotationZ = if (storePageLoading) storeRotation else 0f
                                    }
                            ) {
                                val strokeWidth = 2.dp.toPx()
                                drawArc(
                                    color = refreshColor,
                                    startAngle = 42f,
                                    sweepAngle = 290f,
                                    useCenter = false,
                                    topLeft = androidx.compose.ui.geometry.Offset(strokeWidth, strokeWidth),
                                    size = androidx.compose.ui.geometry.Size(
                                        size.width - strokeWidth * 2,
                                        size.height - strokeWidth * 2
                                    ),
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                )
                                val arrowHead = Path().apply {
                                    moveTo(size.width * 0.70f, size.height * 0.08f)
                                    lineTo(size.width * 0.96f, size.height * 0.13f)
                                    lineTo(size.width * 0.81f, size.height * 0.36f)
                                    close()
                                }
                                drawPath(arrowHead, refreshColor)
                            }
                        }
                    }
                    if (selectedPage == AppPage.LIBRARY && knownLibraryPlaytimeMinutes != null) {
                        Column(
                            modifier = Modifier.padding(start = 8.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                AppStrings.text(language, "known_total_playtime"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 9.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                AppStrings.compactDuration(language, knownLibraryPlaytimeMinutes),
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (isRefreshing && selectedPage != AppPage.STORE) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 4.dp) {
                listOf(AppPage.STORE, AppPage.LIBRARY, AppPage.SETTINGS).forEach { page ->
                    val selected = selectedPage == page
                    val label = when (page) {
                        AppPage.STORE -> AppStrings.text(language, "nav_store")
                        AppPage.LIBRARY -> AppStrings.text(language, "nav_library")
                        AppPage.SETTINGS -> AppStrings.text(language, "nav_settings")
                    }
                    NavigationBarItem(
                        selected = selected,
                        onClick = { selectPage(page) },
                        icon = { NavigationGlyph(page, selected) },
                        label = { Text(label) },
                        alwaysShowLabel = true
                    )
                }
            }
        }
    ) { contentPadding ->
        Box(Modifier.fillMaxSize().padding(contentPadding)) {
            when (selectedPage) {
                AppPage.STORE -> StorePage(
                    language = language,
                    webView = storeWebView,
                    hasError = storePageError,
                    onRetry = ::refreshStore
                )
                AppPage.LIBRARY -> LibraryPage(
                    language = language,
                    games = games,
                    collections = collections,
                    isRefreshing = isRefreshing,
                    refreshError = refreshError,
                    selectedCategory = libraryCategory,
                    onCategoryChange = { libraryCategory = it }
                )
                AppPage.SETTINGS -> SettingsPage(
                    language = language,
                    themeMode = themeMode,
                    displayName = displayName,
                    updateStatus = updateStatus,
                    onLanguage = onSelectLanguage,
                    onTheme = onSelectTheme,
                    onCheckUpdates = onCheckUpdates,
                    onInstallUpdate = onInstallUpdate,
                    onLogout = onLogout
                )
            }
        }
    }

}

@Composable
private fun NavigationGlyph(page: AppPage, selected: Boolean) {
    val color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(Modifier.size(22.dp)) {
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        when (page) {
            AppPage.STORE -> {
                val path = Path().apply {
                    moveTo(size.width * .12f, size.height * .38f)
                    lineTo(size.width * .22f, size.height * .12f)
                    lineTo(size.width * .78f, size.height * .12f)
                    lineTo(size.width * .88f, size.height * .38f)
                    lineTo(size.width * .88f, size.height * .86f)
                    lineTo(size.width * .12f, size.height * .86f)
                    close()
                }
                drawPath(path, color, style = stroke)
                drawLine(color, androidx.compose.ui.geometry.Offset(size.width * .12f, size.height * .4f), androidx.compose.ui.geometry.Offset(size.width * .88f, size.height * .4f), stroke.width, cap = StrokeCap.Round)
                drawLine(color, androidx.compose.ui.geometry.Offset(size.width * .39f, size.height * .4f), androidx.compose.ui.geometry.Offset(size.width * .39f, size.height * .86f), stroke.width, cap = StrokeCap.Round)
                drawLine(color, androidx.compose.ui.geometry.Offset(size.width * .64f, size.height * .4f), androidx.compose.ui.geometry.Offset(size.width * .64f, size.height * .86f), stroke.width, cap = StrokeCap.Round)
            }
            AppPage.LIBRARY -> {
                drawRoundRect(color, topLeft = androidx.compose.ui.geometry.Offset(size.width * .12f, size.height * .12f), size = androidx.compose.ui.geometry.Size(size.width * .76f, size.height * .76f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()), style = stroke)
                drawLine(color, androidx.compose.ui.geometry.Offset(size.width * .38f, size.height * .18f), androidx.compose.ui.geometry.Offset(size.width * .38f, size.height * .82f), stroke.width, cap = StrokeCap.Round)
                drawLine(color, androidx.compose.ui.geometry.Offset(size.width * .59f, size.height * .18f), androidx.compose.ui.geometry.Offset(size.width * .59f, size.height * .82f), stroke.width, cap = StrokeCap.Round)
            }
            AppPage.SETTINGS -> {
                drawCircle(color, radius = size.minDimension * .28f, style = stroke)
                drawCircle(color, radius = size.minDimension * .075f)
                listOf(0f, 90f, 180f, 270f).forEach { degrees ->
                    val radians = Math.toRadians(degrees.toDouble())
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val inner = size.minDimension * .34f
                    val outer = size.minDimension * .46f
                    drawLine(
                        color,
                        androidx.compose.ui.geometry.Offset(cx + kotlin.math.cos(radians).toFloat() * inner, cy + kotlin.math.sin(radians).toFloat() * inner),
                        androidx.compose.ui.geometry.Offset(cx + kotlin.math.cos(radians).toFloat() * outer, cy + kotlin.math.sin(radians).toFloat() * outer),
                        stroke.width,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

private enum class LibraryCategory { ALL, GAMES, TOOLS }
private enum class LibrarySort { AZ, ZA, MOST_PLAYED, LEAST_PLAYED, LAST_PLAYED }

@Composable
private fun LibraryPage(
    language: AppLanguage,
    games: List<Game>,
    collections: List<GameCollection>,
    isRefreshing: Boolean,
    refreshError: String?,
    selectedCategory: LibraryCategory,
    onCategoryChange: (LibraryCategory) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selectedPlayerMode by remember { mutableStateOf<String?>(null) }
    var sortMode by remember { mutableStateOf(LibrarySort.AZ) }
    var sortExpanded by remember { mutableStateOf(false) }
    var selectedCollectionId by remember { mutableStateOf<String?>(null) }
    val gridState = rememberLazyGridState()
    val scrollScope = rememberCoroutineScope()
    val selectedCollection = collections.firstOrNull { it.id == selectedCollectionId }
    val uniqueGames = remember(games) {
        games.distinctBy { game ->
            game.id.ifBlank { "${game.namespace}:${game.catalogItemId}:${game.appName}:${game.title}" }
        }
    }
    val uniqueCollections = remember(collections) { collections.distinctBy { it.id } }
    val hasPlaytimeData = games.any { it.kind == LibraryItemKind.GAME && it.playtimeMinutes != null }
    val hasPlayerModeData = games.any { it.kind == LibraryItemKind.GAME && it.playerModes.isNotEmpty() }
    val hasLastPlayedData = games.any { it.kind == LibraryItemKind.GAME && it.lastPlayedAt != null }
    val collator = remember(language) { Collator.getInstance(java.util.Locale.forLanguageTag(language.localeTag)) }
    val filtered = uniqueGames.filter { game ->
        val categoryMatches = when (selectedCategory) {
            LibraryCategory.ALL -> true
            LibraryCategory.GAMES -> game.kind == LibraryItemKind.GAME
            LibraryCategory.TOOLS -> game.kind == LibraryItemKind.TOOL
        }
        val playerModeMatches = selectedPlayerMode == null || game.playerModes.contains(selectedPlayerMode)
        val collectionMatches = selectedCollection == null ||
            selectedCollection.gameIds.contains(game.id) ||
            selectedCollection.gameIds.contains(game.appName) ||
            selectedCollection.gameIds.contains(game.catalogItemId) ||
            selectedCollection.gameIds.contains("${game.namespace}:${game.catalogItemId}")
        categoryMatches && playerModeMatches && collectionMatches && game.title.contains(search, ignoreCase = true)
    }
    val sorted = when (sortMode) {
        LibrarySort.AZ -> filtered.sortedWith { left, right -> collator.compare(left.title, right.title) }
        LibrarySort.ZA -> filtered.sortedWith { left, right -> collator.compare(right.title, left.title) }
        LibrarySort.MOST_PLAYED -> filtered.sortedWith { left, right ->
            val playtimeOrder = (right.playtimeMinutes ?: 0L).compareTo(left.playtimeMinutes ?: 0L)
            if (playtimeOrder != 0) playtimeOrder else collator.compare(left.title, right.title)
        }
        LibrarySort.LEAST_PLAYED -> filtered.sortedWith { left, right ->
            val playtimeOrder = (left.playtimeMinutes ?: 0L).compareTo(right.playtimeMinutes ?: 0L)
            if (playtimeOrder != 0) playtimeOrder else collator.compare(left.title, right.title)
        }
        LibrarySort.LAST_PLAYED -> filtered.sortedWith { left, right ->
            val leftPlayed = left.lastPlayedAt
            val rightPlayed = right.lastPlayedAt
            when {
                leftPlayed == null && rightPlayed == null -> collator.compare(left.title, right.title)
                leftPlayed == null -> 1
                rightPlayed == null -> -1
                leftPlayed != rightPlayed -> rightPlayed.compareTo(leftPlayed)
                else -> collator.compare(left.title, right.title)
            }
        }
    }

    fun filterByPlayerMode(mode: String) {
        onCategoryChange(LibraryCategory.GAMES)
        selectedPlayerMode = if (selectedPlayerMode == mode) null else mode
        scrollScope.launch { if (sorted.isNotEmpty()) gridState.animateScrollToItem(0) }
    }

    fun selectSort(sort: LibrarySort) {
        sortMode = sort
        sortExpanded = false
        scrollScope.launch { if (sorted.isNotEmpty()) gridState.animateScrollToItem(0) }
    }

    fun selectCategory(category: LibraryCategory) {
        onCategoryChange(category)
        selectedPlayerMode = null
        if (category == LibraryCategory.TOOLS &&
            (sortMode == LibrarySort.MOST_PLAYED || sortMode == LibrarySort.LEAST_PLAYED ||
                sortMode == LibrarySort.LAST_PLAYED)
        ) sortMode = LibrarySort.AZ
        scrollScope.launch { if (sorted.isNotEmpty()) gridState.animateScrollToItem(0) }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 6.dp)) {
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text(AppStrings.text(language, "search")) },
            shape = RoundedCornerShape(18.dp)
        )

        if (isRefreshing) {
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(Modifier.fillMaxWidth().clip(CircleShape))
        }
        if (refreshError != null) {
            Spacer(Modifier.height(6.dp))
            Text(refreshError, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        }

        if (collections.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            SectionHeading(AppStrings.text(language, "collections"))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCollectionId == null,
                        onClick = { selectedCollectionId = null },
                        label = { Text(AppStrings.text(language, "filter_all")) }
                    )
                }
                items(uniqueCollections, key = { it.id }) { collection ->
                    FilterChip(
                        selected = selectedCollectionId == collection.id,
                        onClick = { selectedCollectionId = collection.id },
                        label = { Text(collection.name, maxLines = 1) }
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        SectionHeading(AppStrings.text(language, "library_categories"))
        Row(verticalAlignment = Alignment.CenterVertically) {
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == LibraryCategory.ALL,
                        onClick = { selectCategory(LibraryCategory.ALL) },
                        label = { Text(AppStrings.text(language, "filter_all")) }
                    )
                }
                item {
                    FilterChip(
                        selected = selectedCategory == LibraryCategory.GAMES,
                        onClick = { selectCategory(LibraryCategory.GAMES) },
                        label = { Text(AppStrings.text(language, "category_games")) }
                    )
                }
                item {
                    FilterChip(
                        selected = selectedCategory == LibraryCategory.TOOLS,
                        onClick = { selectCategory(LibraryCategory.TOOLS) },
                        label = { Text(AppStrings.text(language, "category_tools")) }
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Box {
                OutlinedButton(
                    onClick = { sortExpanded = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp)
                ) { Text(AppStrings.text(language, "sort"), fontSize = 12.sp) }
                DropdownMenu(expanded = sortExpanded, onDismissRequest = { sortExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text(AppStrings.text(language, "sort_order_heading"), fontWeight = FontWeight.Bold) },
                        onClick = {},
                        enabled = false
                    )
                    DropdownMenuItem(
                        text = { Text(AppStrings.text(language, "sort_az")) },
                        onClick = { selectSort(LibrarySort.AZ) }
                    )
                    DropdownMenuItem(
                        text = { Text(AppStrings.text(language, "sort_za")) },
                        onClick = { selectSort(LibrarySort.ZA) }
                    )
                    if (selectedCategory == LibraryCategory.TOOLS) {
                        DropdownMenuItem(
                            text = { Text(AppStrings.text(language, "sort_most_used")) },
                            onClick = { selectSort(LibrarySort.MOST_PLAYED) }
                        )
                        DropdownMenuItem(
                            text = { Text(AppStrings.text(language, "sort_least_used")) },
                            onClick = { selectSort(LibrarySort.LEAST_PLAYED) }
                        )
                    } else {
                        DropdownMenuItem(
                            text = { Text(AppStrings.text(language, "sort_most_played")) },
                            onClick = { selectSort(LibrarySort.MOST_PLAYED) },
                            enabled = hasPlaytimeData
                        )
                        DropdownMenuItem(
                            text = { Text(AppStrings.text(language, "sort_least_played")) },
                            onClick = { selectSort(LibrarySort.LEAST_PLAYED) },
                            enabled = hasPlaytimeData
                        )
                    DropdownMenuItem(
                        text = { Text(AppStrings.text(language, "sort_last_played")) },
                        onClick = { selectSort(LibrarySort.LAST_PLAYED) },
                        enabled = hasLastPlayedData
                    )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text(AppStrings.text(language, "sort_player_heading"), fontWeight = FontWeight.Bold) },
                            onClick = {},
                            enabled = false
                        )
                        DropdownMenuItem(
                            text = { Text(AppStrings.text(language, "sort_single_player")) },
                            onClick = { filterByPlayerMode("single"); sortExpanded = false },
                            enabled = hasPlayerModeData
                        )
                        DropdownMenuItem(
                            text = { Text(AppStrings.text(language, "sort_multiplayer")) },
                            onClick = { filterByPlayerMode("multi"); sortExpanded = false },
                            enabled = hasPlayerModeData
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        if (sorted.isEmpty()) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text(
                    if (selectedCollection != null) AppStrings.text(language, "empty_collection")
                    else AppStrings.text(language, "empty_library"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                state = gridState,
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 18.dp)
            ) {
                items(sorted, key = { game ->
                    game.id.ifBlank { "${game.namespace}:${game.catalogItemId}:${game.appName}:${game.title}" }
                }) { game -> GameCard(game, language) }
            }
        }
    }
}

@Composable
private fun SectionHeading(label: String) {
    Text(
        label,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.1.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun StorePage(
    language: AppLanguage,
    webView: WebView,
    hasError: Boolean,
    onRetry: () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        AndroidView(
            factory = { parent ->
                (webView.parent as? ViewGroup)?.removeView(webView)
                webView
            },
            modifier = Modifier.fillMaxSize().clipToBounds()
        )
        if (hasError) {
            Card(
                modifier = Modifier.align(Alignment.Center).padding(24.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Epic Games Store", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(AppStrings.text(language, "store_load_error"))
                    Button(onClick = onRetry) { Text(AppStrings.text(language, "store_retry")) }
                }
            }
        }
    }
}

@Composable
private fun GameCard(game: Game, language: AppLanguage) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            if (game.imageUrl.isBlank()) {
                Box(
                    modifier = Modifier.fillMaxWidth().aspectRatio(0.72f).background(colors.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) { Text("EPIC", color = colors.onSurfaceVariant, fontWeight = FontWeight.Bold) }
            } else {
                AsyncImage(
                    model = game.imageUrl,
                    contentDescription = game.title.ifBlank { AppStrings.text(language, "unnamed_game") },
                    modifier = Modifier.fillMaxWidth().aspectRatio(0.72f),
                    contentScale = ContentScale.Crop
                )
            }
            Column(Modifier.padding(horizontal = 11.dp, vertical = 10.dp)) {
                Text(
                    game.title.ifBlank { AppStrings.text(language, "unnamed_game") },
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    minLines = 2
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (game.kind == LibraryItemKind.TOOL) AppStrings.text(language, "category_tools")
                        else AppStrings.genre(language, game.genre),
                        modifier = Modifier.weight(1f),
                        color = colors.onSurfaceVariant,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        AppStrings.compactDuration(language, game.playtimeMinutes ?: 0L),
                        color = colors.onSurfaceVariant,
                        fontSize = 10.sp,
                        maxLines = 1,
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsPage(
    language: AppLanguage,
    themeMode: AppThemeMode,
    displayName: String,
    updateStatus: AppUpdateStatus,
    onLanguage: (AppLanguage) -> Unit,
    onTheme: (AppThemeMode) -> Unit,
    onCheckUpdates: () -> Unit,
    onInstallUpdate: (AppUpdateInfo) -> Unit,
    onLogout: () -> Unit
) {
    var languageExpanded by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SettingsCard(title = AppStrings.text(language, "settings_profile")) {
                Text(AppStrings.text(language, "account_connected", displayName), color = colors.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                Text(AppStrings.text(language, "version", BuildConfig.VERSION_NAME), fontSize = 12.sp, color = colors.onSurfaceVariant)
            }
        }
        item {
            SettingsCard(title = AppStrings.text(language, "language")) {
                Text(AppStrings.text(language, "language_help"), color = colors.onSurfaceVariant, fontSize = 13.sp)
                Spacer(Modifier.height(10.dp))
                Box {
                    OutlinedButton(onClick = { languageExpanded = true }, shape = RoundedCornerShape(14.dp)) {
                        Text(language.nativeName)
                    }
                    DropdownMenu(expanded = languageExpanded, onDismissRequest = { languageExpanded = false }) {
                        AppLanguage.values().forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.nativeName) },
                                onClick = {
                                    languageExpanded = false
                                    onLanguage(option)
                                }
                            )
                        }
                    }
                }
            }
        }
        item {
            SettingsCard(title = AppStrings.text(language, "theme")) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(AppThemeMode.SYSTEM, AppThemeMode.LIGHT, AppThemeMode.DARK).forEach { option ->
                        val label = when (option) {
                            AppThemeMode.SYSTEM -> AppStrings.text(language, "theme_system")
                            AppThemeMode.LIGHT -> AppStrings.text(language, "theme_light")
                            AppThemeMode.DARK -> AppStrings.text(language, "theme_dark")
                        }
                        FilterChip(
                            selected = themeMode == option,
                            onClick = { onTheme(option) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }
        item {
            SettingsCard(title = AppStrings.text(language, "updates")) {
                Text(AppStrings.text(language, "updates_help"), color = colors.onSurfaceVariant, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
                UpdateStatusContent(
                    language = language,
                    status = updateStatus,
                    onCheck = onCheckUpdates,
                    onInstall = onInstallUpdate
                )
            }
        }
        item {
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { showLogoutDialog = true },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.error)
            ) {
                Text(AppStrings.text(language, "logout"), fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(AppStrings.text(language, "logout_title")) },
            text = { Text(AppStrings.text(language, "logout_message")) },
            confirmButton = {
                Button(onClick = {
                    showLogoutDialog = false
                    onLogout()
                }) { Text(AppStrings.text(language, "logout_confirm")) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text(AppStrings.text(language, "cancel")) }
            },
            properties = DialogProperties(usePlatformDefaultWidth = true)
        )
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            content()
        }
    }
}

@Composable
private fun UpdateStatusContent(
    language: AppLanguage,
    status: AppUpdateStatus,
    onCheck: () -> Unit,
    onInstall: (AppUpdateInfo) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    when (status) {
        AppUpdateStatus.NotChecked -> Text(AppStrings.text(language, "update_not_checked"), color = colors.onSurfaceVariant)
        AppUpdateStatus.NotConfigured -> Text(AppStrings.text(language, "update_not_configured"), color = colors.onSurfaceVariant)
        AppUpdateStatus.Checking -> {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            Text(AppStrings.text(language, "update_checking"), color = colors.onSurfaceVariant)
        }
        AppUpdateStatus.UpToDate -> Text(AppStrings.text(language, "update_latest"), color = colors.secondary)
        is AppUpdateStatus.Available -> {
            Text(AppStrings.text(language, "update_available", status.update.versionName), fontWeight = FontWeight.SemiBold)
            if (status.update.releaseNotes.isNotBlank()) Text(status.update.releaseNotes, color = colors.onSurfaceVariant)
            Button(onClick = { onInstall(status.update) }, modifier = Modifier.fillMaxWidth()) {
                Text(AppStrings.text(language, "update_install"))
            }
        }
        is AppUpdateStatus.PermissionRequired -> {
            Text(AppStrings.text(language, "update_permission"), color = colors.onSurfaceVariant)
            Button(onClick = { onInstall(status.update) }, modifier = Modifier.fillMaxWidth()) {
                Text(AppStrings.text(language, "continue"))
            }
        }
        is AppUpdateStatus.Downloading -> {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            Text(AppStrings.text(language, "update_downloading", status.update.versionName), color = colors.onSurfaceVariant)
        }
        AppUpdateStatus.InstallerOpened -> Text(AppStrings.text(language, "update_installer"), color = colors.onSurfaceVariant)
        is AppUpdateStatus.Failed -> Text(AppStrings.text(language, "update_failed"), color = colors.error)
    }
    if (status !is AppUpdateStatus.Checking && status !is AppUpdateStatus.Downloading) {
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onCheck, modifier = Modifier.fillMaxWidth()) {
            Text(AppStrings.text(language, "check_updates"))
        }
    }
}

private fun extractAuthorizationCode(input: String): String {
    val trimmed = input.trim().removeSurrounding("\"", "\"")
    if (trimmed.startsWith("{")) {
        return runCatching { org.json.JSONObject(trimmed).optString("authorizationCode") }.getOrDefault("")
    }
    runCatching {
        val uri = Uri.parse(trimmed)
        uri.getQueryParameter("code") ?: uri.getQueryParameter("authorizationCode")
    }.getOrNull()?.takeIf { it.isNotBlank() }?.let { return URLDecoder.decode(it, "UTF-8") }
    return Regex("authorizationCode\\s*[=:]\\s*[\\\"]([^\\\"]+)")
        .find(trimmed)?.groupValues?.get(1) ?: trimmed
}
