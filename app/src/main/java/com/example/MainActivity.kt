package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.ChallengeLevel
import com.example.model.ChallengeMode
import com.example.model.ThemePreference
import com.example.ui.GameViewModel
import com.example.ui.components.DailyPhraseAndSurpriseDialog
import com.example.ui.components.HowToPlayDialog
import com.example.ui.components.LuckyWheelDialog
import com.example.ui.components.TwoPlayerSetupDialog
import com.example.ui.screens.ChallengesScreen
import com.example.ui.screens.EncyclopediaScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.theme.GulfDialectsTheme

private const val ROUTE_HOME = "home"
private const val ROUTE_CHALLENGES = "challenges"
private const val ROUTE_ENCYCLOPEDIA = "encyclopedia"
private const val ROUTE_PROFILE = "profile"
private const val ROUTE_QUIZ = "quiz"

private data class BottomNavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val mainTabs = listOf(
    BottomNavTab(ROUTE_HOME, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "tab_home"),
    BottomNavTab(ROUTE_CHALLENGES, R.string.nav_challenges, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "tab_challenges"),
    BottomNavTab(ROUTE_ENCYCLOPEDIA, R.string.nav_encyclopedia, Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "tab_encyclopedia"),
    BottomNavTab(ROUTE_PROFILE, R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person, "tab_profile")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val viewModel = ViewModelProvider(this)[GameViewModel::class.java]
        viewModel.handleIncomingChallengeUri(intent?.data)

        setContent {
            val progress by viewModel.progress.collectAsStateWithLifecycle()
            val darkTheme = when (progress.themePreference) {
                ThemePreference.DARK -> true
                ThemePreference.LIGHT -> false
                ThemePreference.SYSTEM -> isSystemInDarkTheme()
            }
            GulfDialectsTheme(darkTheme = darkTheme) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    GulfDialectsApp(viewModel = viewModel)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val viewModel = ViewModelProvider(this)[GameViewModel::class.java]
        viewModel.handleIncomingChallengeUri(intent.data)
    }
}

@Composable
fun GulfDialectsApp(
    viewModel: GameViewModel = viewModel()
) {
    val navController = rememberNavController()
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val selectedCountry by viewModel.selectedCountryFilter.collectAsStateWithLifecycle()
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()
    val incomingChallenge by viewModel.incomingChallenge.collectAsStateWithLifecycle()
    val showBreakSuggestion by viewModel.showBreakSuggestion.collectAsStateWithLifecycle()
    val toastEvent by viewModel.toastEvent.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastEvent) {
        toastEvent?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearToastEvent()
        }
    }

    var showLuckyWheel by remember { mutableStateOf(false) }
    var showDailyPhraseBox by remember { mutableStateOf(false) }
    var showHowToPlay by remember { mutableStateOf(false) }
    var showTwoPlayerSetup by remember { mutableStateOf(false) }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isInQuiz = currentDestination?.route == ROUTE_QUIZ

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!isInQuiz && !useNavRail) {
                    NavigationBar {
                        mainTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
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
                if (!isInQuiz && useNavRail) {
                    NavigationRail {
                        mainTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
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
                            progress = progress,
                            selectedCountry = selectedCountry,
                            incomingChallenge = incomingChallenge,
                            showBreakSuggestion = showBreakSuggestion,
                            onDismissBreakSuggestion = viewModel::dismissBreakSuggestion,
                            onAcceptIncomingChallenge = { banner ->
                                viewModel.dismissIncomingChallenge()
                                viewModel.startRound(
                                    mode = banner.mode,
                                    countryOverride = banner.country,
                                    targetScoreToBeat = banner.targetScorePercent
                                )
                                navController.navigate(ROUTE_QUIZ)
                            },
                            onDismissIncomingChallenge = viewModel::dismissIncomingChallenge,
                            onSelectCountry = viewModel::selectCountryFilter,
                            onToggleSound = viewModel::toggleSound,
                            onCycleTheme = viewModel::cycleThemePreference,
                            onStartLevel = { level ->
                                viewModel.startRound(level = level, mode = ChallengeMode.LEVEL_STANDARD)
                                navController.navigate(ROUTE_QUIZ)
                            },
                            onStartMode = { mode, country ->
                                viewModel.startRound(mode = mode, countryOverride = country)
                                navController.navigate(ROUTE_QUIZ)
                            },
                            onStartQuickRandom = {
                                val unlocked = ChallengeLevel.entries.filter { progress.isLevelUnlocked(it) }
                                val chosen = unlocked.randomOrNull() ?: ChallengeLevel.BEGINNER
                                viewModel.startRound(level = chosen, mode = ChallengeMode.RANDOM)
                                navController.navigate(ROUTE_QUIZ)
                            },
                            onOpenTwoPlayerSetup = { showTwoPlayerSetup = true },
                            onOpenDailyPhraseAndBox = { showDailyPhraseBox = true },
                            onOpenLuckyWheel = { showLuckyWheel = true },
                            onOpenHowToPlay = { showHowToPlay = true },
                            onNavigateToChallenges = { navigateToTab(ROUTE_CHALLENGES) },
                            onNavigateToAchievements = { navigateToTab(ROUTE_PROFILE) },
                            onNavigateToBestScores = { navigateToTab(ROUTE_CHALLENGES) }
                        )
                    }

                    composable(ROUTE_CHALLENGES) {
                        ChallengesScreen(
                            progress = progress,
                            onClaimChallenge = { challenge ->
                                viewModel.claimDailyChallenge(challenge.id, challenge.rewardPoints)
                            }
                        )
                    }

                    composable(ROUTE_ENCYCLOPEDIA) {
                        EncyclopediaScreen(discoveredPhraseIds = progress.discoveredPhraseIds)
                    }

                    composable(ROUTE_PROFILE) {
                        ProfileScreen(
                            progress = progress,
                            onToggleReminder = viewModel::setReminderEnabled
                        )
                    }

                    composable(ROUTE_QUIZ) {
                        val summary = quizState.summary
                        if (summary != null) {
                            ResultScreen(
                                summary = summary,
                                progress = progress,
                                onPlayAgain = {
                                    viewModel.startRound(
                                        level = summary.level,
                                        mode = summary.mode,
                                        countryOverride = summary.countryFilter,
                                        player1Name = summary.player1Name,
                                        player2Name = summary.player2Name
                                    )
                                },
                                onBackHome = {
                                    viewModel.stopTimer()
                                    navController.popBackStack(ROUTE_HOME, inclusive = false)
                                }
                            )
                        } else {
                            QuizScreen(
                                quizState = quizState,
                                soundEnabled = progress.soundEnabled,
                                onToggleSound = viewModel::toggleSound,
                                onSelectOption = viewModel::submitAnswer,
                                onUseHint = viewModel::useFiftyFiftyHint,
                                onConfirmPassDevice = viewModel::confirmPassDeviceReady,
                                onNext = viewModel::nextQuestionOrFinish,
                                onExit = {
                                    viewModel.stopTimer()
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLuckyWheel) {
        LuckyWheelDialog(
            canSpinToday = progress.canSpinWheelToday,
            onDismiss = { showLuckyWheel = false },
            onRewardWon = viewModel::claimWheelSpinReward
        )
    }

    if (showDailyPhraseBox) {
        DailyPhraseAndSurpriseDialog(
            dailyPhrase = remember { viewModel.dailyPhraseOfTheDay() },
            canOpenSurpriseBox = progress.canOpenSurpriseBoxToday,
            onOpenSurpriseBox = viewModel::openDailySurpriseBox,
            onDismiss = { showDailyPhraseBox = false }
        )
    }

    if (showHowToPlay) {
        HowToPlayDialog(onDismiss = { showHowToPlay = false })
    }

    if (showTwoPlayerSetup) {
        TwoPlayerSetupDialog(
            onDismiss = { showTwoPlayerSetup = false },
            onStartTwoPlayer = { p1, p2 ->
                showTwoPlayerSetup = false
                viewModel.startRound(
                    mode = ChallengeMode.TWO_PLAYER,
                    countryOverride = selectedCountry,
                    player1Name = p1,
                    player2Name = p2
                )
                navController.navigate(ROUTE_QUIZ)
            }
        )
    }
}
