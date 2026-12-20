package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.Juz30SeedData
import com.example.data.model.QuizMode
import com.example.data.model.SurahDownloadState
import com.example.ui.components.computeRewardStickers
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.SurahListScreen
import com.example.ui.screens.SurahPlayerScreen
import com.example.ui.theme.HafezKoochoolooTheme
import com.example.ui.viewmodel.MainViewModel

const val ROUTE_HOME = "home"
const val ROUTE_SURAHS = "surahs"
const val ROUTE_QUIZ = "quiz"
const val ROUTE_REWARDS = "rewards"
const val ROUTE_PLAYER = "surah_player/{surahNumber}"

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomTabs = listOf(
    BottomNavTab(ROUTE_HOME, "خانه", Icons.Rounded.Home, Icons.Outlined.Home),
    BottomNavTab(ROUTE_SURAHS, "سوره‌ها", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
    BottomNavTab(ROUTE_QUIZ, "آزمون شاد", Icons.Rounded.Quiz, Icons.Outlined.Quiz),
    BottomNavTab(ROUTE_REWARDS, "جوایز من", Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val userStats by viewModel.userStats.collectAsStateWithLifecycle()
            HafezKoochoolooTheme(darkTheme = userStats.darkThemeEnabled) {
                HafezAppScaffold(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun HafezAppScaffold(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val surahs by viewModel.surahsWithProgress.collectAsStateWithLifecycle()
    val userStats by viewModel.userStats.collectAsStateWithLifecycle()
    val activeProfile by viewModel.activeProfile.collectAsStateWithLifecycle()
    val allProfiles by viewModel.allProfiles.collectAsStateWithLifecycle()
    val favoriteAyahs by viewModel.favoriteAyahs.collectAsStateWithLifecycle()
    val totalStars by viewModel.totalStars.collectAsStateWithLifecycle()
    val badges by viewModel.badges.collectAsStateWithLifecycle()
    val allRecordings by viewModel.allRecordings.collectAsStateWithLifecycle()
    val quizResults by viewModel.quizResults.collectAsStateWithLifecycle()
    val activeSurahState by viewModel.activeSurahState.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val recordingState by viewModel.recordingState.collectAsStateWithLifecycle()
    val downloadStates by viewModel.downloadStates.collectAsStateWithLifecycle()
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()

    val currentReciterFolder = Juz30SeedData.getReciter(userStats.selectedReciterId).everyAyahFolder
    val downloadedSurahNumbers = downloadStates.entries
        .filter { (key, st) -> key.startsWith("$currentReciterFolder:") && st.isFullyDownloaded }
        .mapNotNull { (key, _) -> key.substringAfter(":").toIntOrNull() }
        .toSet()

    val rewardStickers = computeRewardStickers(
        totalStars = totalStars,
        memorizedCount = surahs.count { it.isMemorized },
        recordingsCount = allRecordings.size,
        quizCount = quizResults.size,
        favoriteCount = favoriteAyahs.size,
        streakDays = activeProfile.streakDays
    )

    val isTopLevel = currentRoute in bottomTabs.map { it.route }

    val navigateToTab: (String) -> Unit = { route ->
        viewModel.stopAudio()
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openSurah: (Int) -> Unit = { surahNumber ->
        viewModel.openSurah(surahNumber)
        navController.navigate("surah_player/$surahNumber")
    }

    val openSurahAtAyah: (Int, Int) -> Unit = { surahNumber, ayahNumber ->
        viewModel.openSurah(surahNumber, startAyahNumber = ayahNumber)
        navController.navigate("surah_player/$surahNumber")
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (isTopLevel && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 6.dp
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.testTag("nav_tab_${tab.route}")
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
                if (isTopLevel && useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        bottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_HOME) {
                        HomeScreen(
                            userStats = userStats,
                            activeProfile = activeProfile,
                            allProfiles = allProfiles,
                            totalStars = totalStars,
                            surahs = surahs,
                            stickers = rewardStickers,
                            onOpenSurah = openSurah,
                            onOpenAllSurahs = { navigateToTab(ROUTE_SURAHS) },
                            onOpenQuiz = { navigateToTab(ROUTE_QUIZ) },
                            onOpenRewards = { navigateToTab(ROUTE_REWARDS) },
                            onSwitchProfile = { viewModel.switchKidProfile(it) }
                        )
                    }

                    composable(ROUTE_SURAHS) {
                        SurahListScreen(
                            surahs = surahs,
                            downloadedSurahNumbers = downloadedSurahNumbers,
                            onOpenSurah = openSurah
                        )
                    }

                    composable(
                        route = ROUTE_PLAYER,
                        arguments = listOf(navArgument("surahNumber") { type = NavType.IntType })
                    ) {
                        val meta = activeSurahState.surahMeta
                        val surahProg = surahs.firstOrNull { it.meta.number == meta.number }
                        val surahRecs = allRecordings.filter { it.surahNumber == meta.number }
                        val downloadState = downloadStates["$currentReciterFolder:${meta.number}"]
                            ?: SurahDownloadState(totalCount = meta.ayahCount)
                        val favNums = favoriteAyahs
                            .filter { it.surahNumber == meta.number }
                            .map { it.ayahNumber }
                            .toSet()

                        SurahPlayerScreen(
                            uiState = activeSurahState,
                            userStats = userStats,
                            isMemorized = surahProg?.isMemorized == true,
                            starsEarned = surahProg?.starsEarned ?: 0,
                            audioState = audioState,
                            recordingState = recordingState,
                            downloadState = downloadState,
                            favoriteAyahNumbers = favNums,
                            surahRecordings = surahRecs,
                            onBack = {
                                viewModel.stopAudio()
                                navController.popBackStack()
                            },
                            onRetryLoad = { viewModel.retryLoadActiveSurah() },
                            onSelectAyah = { idx, play -> viewModel.selectAyah(idx, play) },
                            onPlayPauseAyah = { viewModel.playOrPauseCurrentAyah() },
                            onPlaySpecificAyah = { ayah -> viewModel.playAyah(ayah) },
                            onSetRepeatTarget = { viewModel.setRepeatTarget(it) },
                            onSetPlaybackSpeed = { viewModel.setPlaybackSpeed(it) },
                            onToggleContinuousLoop = { viewModel.toggleContinuousSurahLoop() },
                            onToggleRepeatPause = { viewModel.toggleRepeatPause() },
                            onToggleAutoAdvance = { viewModel.toggleAutoAdvance() },
                            onSetAyahRange = { s, e -> viewModel.setAyahRange(s, e) },
                            onClearAyahRange = { viewModel.clearAyahRange() },
                            onToggleFavoriteAyah = { viewModel.toggleFavoriteAyah(it) },
                            onDownloadSurahAudio = { viewModel.downloadActiveSurahAudio() },
                            onDeleteSurahAudio = { viewModel.deleteActiveSurahAudio() },
                            onToggleViewMode = { viewModel.toggleViewMode() },
                            onToggleHideArabic = { viewModel.toggleHideArabicForTest() },
                            onToggleTranslation = { viewModel.toggleTranslation() },
                            onAdjustFontScale = { viewModel.adjustFontScale(it) },
                            onSelectReciter = { viewModel.selectReciter(it) },
                            onToggleMemorized = { viewModel.toggleSurahMemorized() },
                            onToggleRecording = { viewModel.toggleRecordingForActiveAyah() },
                            onPlayRecording = { viewModel.playRecording(it) },
                            onCompareSimultaneous = { viewModel.compareSimultaneous(it) },
                            onCompareSequential = { viewModel.compareSequential(it) },
                            onStopAudio = { viewModel.stopAudio() },
                            onSetQariVolume = { viewModel.setQariCompareVolume(it) },
                            onSetKidVolume = { viewModel.setKidCompareVolume(it) },
                            onDeleteRecording = { viewModel.deleteRecording(it) },
                            onClearError = { viewModel.clearAudioError() },
                            onClearBanner = { viewModel.clearStatusBanner() },
                            onDismissCelebration = { viewModel.dismissCelebration() },
                            onStartSurahQuiz = { surahNum ->
                                viewModel.stopAudio()
                                viewModel.startQuiz(QuizMode.COMPLETE_AYAH, surahNum)
                                navigateToTab(ROUTE_QUIZ)
                            }
                        )
                    }

                    composable(ROUTE_QUIZ) {
                        QuizScreen(
                            quizState = quizState,
                            audioState = audioState,
                            recentResults = quizResults,
                            onStartQuiz = { mode, focusSurah -> viewModel.startQuiz(mode, focusSurah) },
                            onSubmitAnswer = { viewModel.submitQuizAnswer(it) },
                            onToggleOrderOption = { viewModel.toggleOrderOption(it) },
                            onReplayQuizAudio = { viewModel.replayQuizAudio() },
                            onNextQuestion = { viewModel.nextQuizQuestion() },
                            onExitToMenu = { viewModel.exitQuizToMenu() }
                        )
                    }

                    composable(ROUTE_REWARDS) {
                        RewardsScreen(
                            userStats = userStats,
                            activeProfile = activeProfile,
                            allProfiles = allProfiles,
                            favoriteAyahs = favoriteAyahs,
                            totalStars = totalStars,
                            badges = badges,
                            stickers = rewardStickers,
                            recordings = allRecordings,
                            audioState = audioState,
                            onPlayRecording = { viewModel.playRecording(it) },
                            onCompareSimultaneous = { viewModel.compareSimultaneous(it) },
                            onCompareSequential = { viewModel.compareSequential(it) },
                            onStopAudio = { viewModel.stopAudio() },
                            onSetQariVolume = { viewModel.setQariCompareVolume(it) },
                            onSetKidVolume = { viewModel.setKidCompareVolume(it) },
                            onDeleteRecording = { viewModel.deleteRecording(it) },
                            onOpenFavoriteAyah = openSurahAtAyah,
                            onRemoveFavorite = { viewModel.removeFavorite(it) },
                            onSwitchProfile = { viewModel.switchKidProfile(it) },
                            onAddProfile = { name, color -> viewModel.addKidProfile(name, color) },
                            onDeleteProfile = { viewModel.deleteKidProfile(it) },
                            onSelectReciter = { viewModel.selectReciter(it) },
                            onToggleDarkTheme = { viewModel.toggleDarkTheme() },
                            onUpdateKidName = { viewModel.updateKidName(it) },
                            onUpdateDailyGoal = { viewModel.updateDailyGoal(it) }
                        )
                    }
                }
            }
        }
    }
}
