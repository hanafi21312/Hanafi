package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.FullQuranPlayerSheet
import com.example.ui.components.GlobalQuranMiniPlayer
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.LocalSahlimThemePalette
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.SahlimViewModel
import com.example.ui.navigation.SahlimRoutes
import com.example.ui.screens.ArticlesScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DuasScreen
import com.example.ui.screens.EducationScreen
import com.example.ui.screens.GlobalSearchScreen
import com.example.ui.screens.HadithScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IbadahHubScreen
import com.example.ui.screens.IslamicCalendarScreen
import com.example.ui.screens.PrayerGuideScreen
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QiblaCompassScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.SahlimAiScreen
import com.example.ui.screens.StoriesScreen
import com.example.ui.screens.StreakDetailScreen
import com.example.ui.screens.SunnahWorshipScreen
import com.example.ui.screens.SurahDetailScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.screens.ThemeStoreScreen
import com.example.ui.screens.WorshipTrackerScreen
import com.example.ui.screens.ZakatCalculatorScreen
import com.example.ui.theme.SahlimTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: SahlimViewModel = viewModel()
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()

            SahlimTheme(
                themeMode = prefs.themeMode,
                themeId = prefs.activeThemeId,
                customThemeConfig = prefs.parsedCustomTheme
            ) {
                SahlimAppShell(viewModel = viewModel)
            }
        }
    }
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
private fun SahlimAppShell(viewModel: SahlimViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val authLoading by viewModel.authLoading.collectAsStateWithLifecycle()
    val authMessage by viewModel.authMessage.collectAsStateWithLifecycle()

    if (currentUser == null) {
        AuthScreen(
            isLoading = authLoading,
            errorMessage = authMessage,
            onLogin = viewModel::login,
            onRegister = viewModel::register,
            onGuestContinue = viewModel::continueAsGuest,
            onClearError = viewModel::clearAuthMessage
        )
        return
    }

    val user = currentUser!!
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val hijriToday by viewModel.hijriToday.collectAsStateWithLifecycle()
    val todaySchedule by viewModel.todaySchedule.collectAsStateWithLifecycle()
    val countdown by viewModel.nextPrayerCountdown.collectAsStateWithLifecycle()
    val streakStats by viewModel.streakStats.collectAsStateWithLifecycle()
    val celebratedPrayer by viewModel.celebratedPrayer.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val worshipLogs by viewModel.worshipLogs.collectAsStateWithLifecycle()
    val worshipTargets by viewModel.worshipTargets.collectAsStateWithLifecycle()
    val tasbihHistory by viewModel.tasbihHistory.collectAsStateWithLifecycle()
    val lastReadQuran by viewModel.lastReadQuran.collectAsStateWithLifecycle()
    val allBookmarks by viewModel.allBookmarks.collectAsStateWithLifecycle()
    val surahLoadState by viewModel.surahLoadState.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val hadithList by viewModel.hadithList.collectAsStateWithLifecycle()
    val hadithLoading by viewModel.hadithLoading.collectAsStateWithLifecycle()
    val aiMessages by viewModel.aiMessages.collectAsStateWithLifecycle()
    val aiLoading by viewModel.aiLoading.collectAsStateWithLifecycle()

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    val tabs = listOf(
        BottomNavTab(SahlimRoutes.HOME, "Beranda", Icons.Filled.Home, Icons.Outlined.Home, "nav_beranda"),
        BottomNavTab(SahlimRoutes.QURAN, "Al-Qur'an", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_quran"),
        BottomNavTab(SahlimRoutes.IBADAH, "Ibadah", Icons.Filled.Mosque, Icons.Outlined.Mosque, "nav_ibadah"),
        BottomNavTab(SahlimRoutes.AI, "SAHLIM AI", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_ai"),
        BottomNavTab(SahlimRoutes.PROFILE, "Profil", Icons.Filled.Person, Icons.Outlined.Person, "nav_profil")
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isTopLevelTab = tabs.any { t ->
        currentDestination?.hierarchy?.any { it.route == t.route } == true
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val reducedMotion = LocalReducedMotion.current
    val palette = LocalSahlimThemePalette.current
    var showFullPlayerSheet by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.inverseSurface,
                        border = BorderStroke(1.dp, palette.accentColor.copy(alpha = 0.6f)),
                        shadowElevation = 8.dp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = palette.accentColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = data.visuals.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.inverseOnSurface
                            )
                        }
                    }
                }
            },
            bottomBar = {
                val showBottomNav = !useNavigationRail && isTopLevelTab
                Column(modifier = Modifier.fillMaxWidth()) {
                    GlobalQuranMiniPlayer(
                        audioState = audioState,
                        prefs = prefs,
                        onTogglePlayPause = viewModel.audioPlayer::togglePlayPause,
                        onPrevious = viewModel::playPreviousInQueue,
                        onNext = viewModel::playNextInQueue,
                        onStop = viewModel::stopAudio,
                        onRetry = viewModel::retryAudio,
                        onOpenFullPlayer = { showFullPlayerSheet = true },
                        modifier = if (showBottomNav) {
                            Modifier
                        } else {
                            Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        }
                    )
                    if (showBottomNav) {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            tonalElevation = 6.dp
                        ) {
                            tabs.forEach { tab ->
                                val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                val iconScale by animateFloatAsState(
                                    targetValue = if (selected && !reducedMotion) 1.14f else 1f,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                    label = "nav_icon_scale"
                                )
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                            modifier = Modifier.scale(iconScale)
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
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
                if (useNavigationRail && isTopLevelTab) {
                    NavigationRail {
                        tabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            val iconScale by animateFloatAsState(
                                targetValue = if (selected && !reducedMotion) 1.14f else 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "rail_icon_scale"
                            )
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                        modifier = Modifier.scale(iconScale)
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = SahlimRoutes.HOME,
                        modifier = Modifier
                            .widthIn(max = 920.dp)
                            .fillMaxSize(),
                        enterTransition = {
                            if (reducedMotion) fadeIn(tween(120))
                            else fadeIn(tween(240, easing = FastOutSlowInEasing)) + slideIntoContainer(
                                AnimatedContentTransitionScope.SlideDirection.Start,
                                tween(260, easing = FastOutSlowInEasing)
                            )
                        },
                        exitTransition = { fadeOut(tween(if (reducedMotion) 90 else 180)) },
                        popEnterTransition = { fadeIn(tween(if (reducedMotion) 90 else 200)) },
                        popExitTransition = {
                            if (reducedMotion) fadeOut(tween(90))
                            else fadeOut(tween(180)) + slideOutOfContainer(
                                AnimatedContentTransitionScope.SlideDirection.End,
                                tween(220, easing = FastOutSlowInEasing)
                            )
                        }
                    ) {
                        composable(SahlimRoutes.HOME) {
                            val dailyAyah = remember { viewModel.getDailyAyah() }
                            val dailyHadith = remember { viewModel.getDailyHadith() }
                            val dailyDua = remember { viewModel.getDailyDua() }
                            HomeScreen(
                                user = user,
                                prefs = prefs,
                                hijriToday = hijriToday,
                                schedule = todaySchedule,
                                countdown = countdown,
                                streakStats = streakStats,
                                celebratedPrayer = celebratedPrayer,
                                worshipLogs = worshipLogs,
                                dailyAyah = dailyAyah,
                                dailyHadithTitle = "${dailyHadith.bookName} No. ${dailyHadith.number}",
                                dailyHadithArabic = dailyHadith.arabic,
                                dailyHadithTranslation = dailyHadith.translationId,
                                dailyDuaTitle = dailyDua.title,
                                dailyDuaArabic = dailyDua.arabic,
                                dailyDuaTranslation = dailyDua.translation,
                                dailyDuaSource = dailyDua.source,
                                articles = viewModel.getFeaturedArticles(),
                                onMarkPrayer = viewModel::markPrayerCompleted,
                                onDismissCelebration = viewModel::dismissCelebration,
                                onNavigate = { route -> navController.navigate(route) }
                            )
                        }

                        composable(SahlimRoutes.QURAN) {
                            QuranScreen(
                                lastRead = lastReadQuran,
                                prefs = prefs,
                                quranBookmarks = allBookmarks.filter { it.type == "QURAN" },
                                onOpenSurah = { surahNum, ayahNum ->
                                    navController.navigate(SahlimRoutes.surahDetail(surahNum, ayahNum))
                                },
                                onPlaySurah = viewModel::playFullSurah,
                                onPlayJuz = viewModel::playFullJuz,
                                onResumeLastAudio = viewModel::resumeLastAudio
                            )
                        }

                        composable(SahlimRoutes.IBADAH) {
                            IbadahHubScreen(
                                todayStreakCount = streakStats.todayCount,
                                onNavigate = { route -> navController.navigate(route) }
                            )
                        }

                        composable(SahlimRoutes.AI) {
                            SahlimAiScreen(
                                messages = aiMessages,
                                isLoading = aiLoading,
                                isLiveGeminiEnabled = viewModel.isLiveGeminiEnabled,
                                onSendQuestion = viewModel::askAi
                            )
                        }

                        composable(SahlimRoutes.PROFILE) {
                            ProfileScreen(
                                user = user,
                                prefs = prefs,
                                streakStats = streakStats,
                                bookmarks = allBookmarks,
                                onUpdateDisplayName = viewModel::updateDisplayName,
                                onUpdateAvatarUri = viewModel::updateAvatarUri,
                                onSetThemeMode = viewModel::setThemeMode,
                                onToggleNotif = viewModel::updateNotificationToggle,
                                onTestNotif = viewModel::sendTestNotification,
                                onExportBackupJson = viewModel::exportUserBackupJson,
                                onImportBackupJson = viewModel::importUserBackupJson,
                                onNavigate = { route -> navController.navigate(route) },
                                onLogout = viewModel::logout
                            )
                        }

                        composable(SahlimRoutes.THEME_STORE) {
                            ThemeStoreScreen(
                                prefs = prefs,
                                onSelectTheme = viewModel::selectThemePreset,
                                onSaveCustomTheme = viewModel::saveCustomTheme,
                                onResetDefaultTheme = viewModel::resetDefaultTheme,
                                onSetThemeMode = viewModel::setThemeMode,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = SahlimRoutes.SURAH_DETAIL,
                            arguments = listOf(
                                navArgument("surahNumber") { type = NavType.IntType },
                                navArgument("initialAyah") { type = NavType.IntType }
                            )
                        ) { entry ->
                            val surahNum = entry.arguments?.getInt("surahNumber") ?: 1
                            val initAyah = entry.arguments?.getInt("initialAyah") ?: 1
                            LaunchedEffect(surahNum) {
                                viewModel.loadSurah(surahNum)
                            }
                            SurahDetailScreen(
                                surahNumber = surahNum,
                                initialAyah = initAyah,
                                loadState = surahLoadState,
                                prefs = prefs,
                                audioState = audioState,
                                bookmarks = allBookmarks,
                                onRetry = { viewModel.loadSurah(surahNum) },
                                onPlaySingleAyah = { surahMeta, ayah ->
                                    viewModel.playSingleAyah(surahMeta, ayah.number)
                                },
                                onPlayFromAyahToEnd = { surahMeta, ayah ->
                                    viewModel.playFromAyahToEnd(surahMeta, ayah.number)
                                },
                                onPlayFullSurah = viewModel::playFullSurah,
                                onPlayFullJuz = viewModel::playFullJuz,
                                onEnqueueAyah = viewModel::enqueueAyah,
                                onTogglePlayPause = viewModel.audioPlayer::togglePlayPause,
                                onSelectQariAndSpeed = viewModel::setAudioSettings,
                                onUpdateReaderDisplay = viewModel::setQuranDisplay,
                                onToggleBookmark = { surahMeta, ayah, isBm ->
                                    viewModel.toggleQuranBookmark(
                                        surahMeta,
                                        ayah.number,
                                        ayah.arabic,
                                        ayah.translationId,
                                        isBm
                                    )
                                },
                                onSaveLastRead = viewModel::saveLastRead,
                                onBack = { navController.popBackStack() },
                                onSwitchSurah = { nextSurah ->
                                    navController.navigate(SahlimRoutes.surahDetail(nextSurah, 1)) {
                                        popUpTo(SahlimRoutes.SURAH_DETAIL) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(SahlimRoutes.PRAYER_TIMES) {
                            PrayerTimesScreen(
                                prefs = prefs,
                                schedule = todaySchedule,
                                countdown = countdown,
                                onUpdateGpsLocation = { lat, lon ->
                                    viewModel.updateLocationFromCoordinates(context, lat, lon)
                                },
                                onSetManualLocation = viewModel::setLocation,
                                onSetMethodAndMadhhab = viewModel::setPrayerCalculation,
                                onToggleNotif = viewModel::updateNotificationToggle,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(SahlimRoutes.STREAK_DETAIL) {
                            StreakDetailScreen(
                                stats = streakStats,
                                onMarkPrayer = viewModel::markPrayerCompleted,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(SahlimRoutes.QIBLA) {
                            QiblaCompassScreen(
                                prefs = prefs,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(SahlimRoutes.PRAYER_GUIDE) {
                            PrayerGuideScreen(
                                onSpeakStep = { step ->
                                    viewModel.audioPlayer.speakArabicOrIndo(step.arabic, step.translation)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(SahlimRoutes.DUAS) {
                            DuasScreen(
                                bookmarks = allBookmarks,
                                onSpeakDua = { dua ->
                                    viewModel.audioPlayer.speakArabicOrIndo(dua.arabic, dua.translation)
                                },
                                onToggleFavorite = { dua, isFav ->
                                    viewModel.toggleGenericBookmark(
                                        type = "DOA",
                                        refId = dua.id,
                                        title = dua.title,
                                        subtitle = dua.source,
                                        arabic = dua.arabic,
                                        translation = dua.translation,
                                        isBookmarked = isFav
                                    )
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(SahlimRoutes.TASBIH) {
                            TasbihScreen(
                                history = tasbihHistory,
                                onSaveSession = viewModel::saveTasbihSession,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(SahlimRoutes.HADITH) {
                            HadithScreen(
                                hadithList = hadithList,
                                isLoading = hadithLoading,
                                bookmarks = allBookmarks,
                                onSelectBookLoadRemote = { bookId -> viewModel.loadHadithsByBook(bookId) },
                                onToggleBookmark = viewModel::toggleHadithBookmark,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(SahlimRoutes.STORIES) {
                            StoriesScreen(onBack = { navController.popBackStack() })
                        }

                        composable(SahlimRoutes.CALENDAR) {
                            IslamicCalendarScreen(onBack = { navController.popBackStack() })
                        }

                        composable(SahlimRoutes.EDUCATION) {
                            EducationScreen(onBack = { navController.popBackStack() })
                        }

                        composable(SahlimRoutes.SUNNAH) {
                            SunnahWorshipScreen(onBack = { navController.popBackStack() })
                        }

                        composable(SahlimRoutes.ZAKAT) {
                            ZakatCalculatorScreen(onBack = { navController.popBackStack() })
                        }

                        composable(SahlimRoutes.TRACKER) {
                            WorshipTrackerScreen(
                                logs = worshipLogs,
                                targets = worshipTargets,
                                onLogWorship = viewModel::logWorship,
                                onAddTarget = viewModel::addWorshipTarget,
                                onIncrementTarget = viewModel::incrementWorshipTarget,
                                onDeleteLog = viewModel::deleteWorshipLog,
                                onDeleteTarget = viewModel::deleteWorshipTarget,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(SahlimRoutes.ARTICLES) {
                            ArticlesScreen(onBack = { navController.popBackStack() })
                        }

                        composable(SahlimRoutes.GLOBAL_SEARCH) {
                            GlobalSearchScreen(
                                onSearch = viewModel::globalSearch,
                                onNavigate = { route -> navController.navigate(route) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFullPlayerSheet) {
        FullQuranPlayerSheet(
            audioState = audioState,
            prefs = prefs,
            onDismiss = { showFullPlayerSheet = false },
            onTogglePlayPause = viewModel.audioPlayer::togglePlayPause,
            onPrevious = viewModel::playPreviousInQueue,
            onNext = viewModel::playNextInQueue,
            onStop = viewModel::stopAudio,
            onSeekTo = viewModel.audioPlayer::seekTo,
            onCycleRepeat = viewModel.audioPlayer::toggleRepeat,
            onToggleAutoNextSurah = viewModel::setAutoContinueNextSurah,
            onSetVolume = viewModel::setAudioVolume,
            onSelectQariAndSpeed = viewModel::setAudioSettings,
            onJumpToQueueIndex = viewModel::jumpToQueueIndex,
            onMoveQueueItem = viewModel::moveQueueItem,
            onRemoveQueueItem = viewModel::removeFromQueue,
            onOpenCurrentSurah = { sNum, aNum ->
                navController.navigate(SahlimRoutes.surahDetail(sNum, aNum))
            }
        )
    }
}
