package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.ArabicStrings
import com.example.core.i18n.EnglishStrings
import com.example.core.i18n.LocalAppStrings
import com.example.data.model.SeedCatalog
import com.example.data.model.UiState
import com.example.data.repository.AuthManager
import com.example.data.repository.BaselRepository
import com.example.data.repository.DownloadEngine
import com.example.data.repository.UserPreferencesRepository
import com.example.data.repository.UserSettings
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DeveloperAndBrandingScreen
import com.example.ui.screens.DeviceCompatibilityScreen
import com.example.ui.screens.DownloadManagerScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.InstallationGuideScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.ThemeDetailsScreen
import com.example.ui.screens.ThemeStoreScreen
import com.example.ui.theme.BaselArabicTheme
import com.example.ui.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object Routes {
    const val HOME = "home"
    const val STORE = "store"
    const val DEVICE = "device"
    const val DOWNLOADS = "downloads"
    const val SETTINGS = "settings"
    const val THEME_DETAILS = "theme_details/{themeId}"
    const val GUIDE = "guide"
    const val DEVELOPER = "developer"
    const val ADMIN = "admin"

    fun themeDetails(themeId: String): String = "theme_details/$themeId"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BaselArabicRoot()
        }
    }
}

@Composable
fun BaselArabicRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefsRepo = remember(context) { UserPreferencesRepository(context.applicationContext) }
    val settings by prefsRepo.settingsFlow.collectAsStateWithLifecycle(initialValue = UserSettings())
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var showSplash by remember { mutableStateOf(true) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        AuthManager.attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onUnauthenticated = {},
            scope = scope
        )
        delay(1100L)
        showSplash = false
    }

    val appStrings = if (settings.language == AppLanguage.AR) ArabicStrings else EnglishStrings

    CompositionLocalProvider(
        LocalLayoutDirection provides settings.language.layoutDirection,
        LocalAppStrings provides appStrings
    ) {
        BaselArabicTheme(appearance = settings.appearance) {
            when {
                showSplash -> SplashScreen()
                currentUser == null -> AuthScreen(
                    currentLanguage = settings.language,
                    onLanguageChange = { lang -> scope.launch { prefsRepo.setLanguage(lang) } },
                    onAuthSuccess = { currentUser = Firebase.auth.currentUser }
                )
                else -> {
                    val user = currentUser!!
                    key(user.uid) {
                        AuthenticatedMainApp(
                            currentUserId = user.uid,
                            userEmail = user.email ?: "",
                            userDisplayName = user.displayName ?: "",
                            onSignOut = {
                                AuthManager.signOut(credentialManager, scope) {
                                    currentUser = null
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

private data class TopNavDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun AuthenticatedMainApp(
    currentUserId: String,
    userEmail: String,
    userDisplayName: String,
    onSignOut: () -> Unit
) {
    val viewModel: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                val repo = BaselRepository(db)
                val downloadEngine = DownloadEngine(app, repo)
                val prefs = UserPreferencesRepository(app)
                MainViewModel(repo, downloadEngine, prefs, app, currentUserId)
            }
        }
    )

    val strings = LocalAppStrings.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val settings by viewModel.userSettings.collectAsStateWithLifecycle()
    val themesState by viewModel.themesState.collectAsStateWithLifecycle()
    val devicesState by viewModel.devicesState.collectAsStateWithLifecycle()
    val announcementsState by viewModel.announcementsState.collectAsStateWithLifecycle()
    val brandConfig by viewModel.brandConfig.collectAsStateWithLifecycle()
    val downloadsState by viewModel.downloadsState.collectAsStateWithLifecycle()
    val adminUsersState by viewModel.adminUsersState.collectAsStateWithLifecycle()
    val downloadProgress by viewModel.downloadProgress.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val ownProfile by viewModel.ownProfile.collectAsStateWithLifecycle()

    val isAdmin = viewModel.isBootstrappedOwner || ownProfile?.role == "ADMIN"

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    val navItems = listOf(
        TopNavDestination(Routes.HOME, strings.navHome, Icons.Rounded.Home),
        TopNavDestination(Routes.STORE, strings.navThemes, Icons.Rounded.Palette),
        TopNavDestination(Routes.DEVICE, strings.navDevice, Icons.Rounded.PhoneAndroid),
        TopNavDestination(Routes.DOWNLOADS, strings.navDownloads, Icons.Rounded.DownloadForOffline),
        TopNavDestination(Routes.SETTINGS, strings.navSettings, Icons.Rounded.Settings)
    )

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopLevelNav = currentRoute in navItems.map { it.route }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showTopLevelNav && !useNavRail) {
                    NavigationBar {
                        navItems.forEach { dest ->
                            NavigationBarItem(
                                selected = currentRoute == dest.route,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(dest.icon, contentDescription = dest.label) },
                                label = { Text(dest.label, maxLines = 1) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelNav && useNavRail) {
                    NavigationRail {
                        navItems.forEach { dest ->
                            NavigationRailItem(
                                selected = currentRoute == dest.route,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(dest.icon, contentDescription = dest.label) },
                                label = { Text(dest.label, maxLines = 1) }
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(Routes.HOME) {
                        HomeDashboardScreen(
                            themesState = themesState,
                            announcementsState = announcementsState,
                            brandConfig = brandConfig,
                            deviceInspection = viewModel.deviceInspection,
                            isAdmin = isAdmin,
                            onOpenStore = { navController.navigate(Routes.STORE) },
                            onOpenThemeDetails = { id -> navController.navigate(Routes.themeDetails(id)) },
                            onOpenCompatibility = { navController.navigate(Routes.DEVICE) },
                            onOpenDownloads = { navController.navigate(Routes.DOWNLOADS) },
                            onOpenGuide = { navController.navigate(Routes.GUIDE) },
                            onOpenDeveloper = { navController.navigate(Routes.DEVELOPER) },
                            onOpenAdmin = { navController.navigate(Routes.ADMIN) }
                        )
                    }

                    composable(Routes.STORE) {
                        ThemeStoreScreen(
                            themesState = themesState,
                            onThemeSelected = { id -> navController.navigate(Routes.themeDetails(id)) }
                        )
                    }

                    composable(Routes.THEME_DETAILS) { entry ->
                        val themeId = entry.arguments?.getString("themeId") ?: ""
                        val allThemes = (themesState as? UiState.Success)?.data
                            ?: SeedCatalog.baselineThemes
                        val theme = allThemes.firstOrNull { it.id == themeId }
                            ?: allThemes.first()
                        ThemeDetailsScreen(
                            theme = theme,
                            deviceInspection = viewModel.deviceInspection,
                            downloadProgress = downloadProgress[theme.id],
                            onBack = { navController.popBackStack() },
                            onDownloadOrBuild = { viewModel.downloadOrBuildTheme(it) },
                            onOpenGuide = { navController.navigate(Routes.GUIDE) }
                        )
                    }

                    composable(Routes.DEVICE) {
                        DeviceCompatibilityScreen(
                            inspection = viewModel.deviceInspection,
                            devicesState = devicesState
                        )
                    }

                    composable(Routes.DOWNLOADS) {
                        val allThemes = (themesState as? UiState.Success)?.data
                            ?: SeedCatalog.baselineThemes
                        DownloadManagerScreen(
                            downloadsState = downloadsState,
                            themes = allThemes,
                            activeProgress = downloadProgress,
                            onVerifyIntegrity = { viewModel.verifyDownloadIntegrity(it) },
                            onRetryThemeDownload = { viewModel.downloadOrBuildTheme(it) },
                            onShareBundle = { viewModel.shareDownloadedBundle(it) },
                            onDeleteRecord = { viewModel.deleteDownloadRecord(it) }
                        )
                    }

                    composable(Routes.GUIDE) {
                        InstallationGuideScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.DEVELOPER) {
                        DeveloperAndBrandingScreen(
                            brandConfig = brandConfig,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.SETTINGS) {
                        SettingsScreen(
                            settings = settings,
                            userEmail = userEmail,
                            userDisplayName = userDisplayName,
                            isAdmin = isAdmin,
                            brandConfig = brandConfig,
                            onLanguageChange = { viewModel.setLanguage(it) },
                            onAppearanceChange = { viewModel.setAppearance(it) },
                            onNotificationsChange = { viewModel.setNotificationsEnabled(it) },
                            onWifiOnlyChange = { viewModel.setWifiOnlyDownloads(it) },
                            onOpenDeveloper = { navController.navigate(Routes.DEVELOPER) },
                            onOpenAdminPanel = { navController.navigate(Routes.ADMIN) },
                            onSignOut = onSignOut
                        )
                    }

                    composable(Routes.ADMIN) {
                        AdminPanelScreen(
                            isAdmin = isAdmin,
                            themesState = themesState,
                            devicesState = devicesState,
                            announcementsState = announcementsState,
                            brandConfig = brandConfig,
                            usersState = adminUsersState,
                            onBack = { navController.popBackStack() },
                            onSeedCatalog = { viewModel.seedBaselineCatalog() },
                            onGeneratePortfolioPdf = { viewModel.generateAndSharePartnerPortfolioPdf() },
                            onSaveTheme = { theme, id -> viewModel.saveTheme(theme, id) },
                            onDeleteTheme = { viewModel.deleteTheme(it) },
                            onSaveDevice = { dev, id -> viewModel.saveDevice(dev, id) },
                            onDeleteDevice = { viewModel.deleteDevice(it) },
                            onSaveAnnouncement = { ann, id -> viewModel.saveAnnouncement(ann, id) },
                            onDeleteAnnouncement = { viewModel.deleteAnnouncement(it) },
                            onSaveBrandConfig = { viewModel.saveBrandConfig(it) },
                            onUpdateUserStatus = { uid, role, blocked -> viewModel.updateUserStatus(uid, role, blocked) }
                        )
                    }
                }
            }
        }
    }
}
