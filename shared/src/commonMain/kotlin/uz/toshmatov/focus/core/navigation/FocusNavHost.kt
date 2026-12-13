package uz.toshmatov.focus.core.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import uz.toshmatov.focus.core.design.theme.AccentPalette
import uz.toshmatov.focus.core.design.theme.FocusTheme
import uz.toshmatov.focus.core.localization.AppLanguage
import uz.toshmatov.focus.core.localization.LanguageSelection
import uz.toshmatov.focus.core.localization.LocalLanguageSelection
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.core.localization.getStrings
import uz.toshmatov.focus.domain.model.FocusPreset
import uz.toshmatov.focus.domain.model.UserPreferences
import uz.toshmatov.focus.domain.reminder.LaunchRequests
import uz.toshmatov.focus.domain.reminder.ReminderCoordinator
import uz.toshmatov.focus.domain.widget.HomeWidgetPublisher
import uz.toshmatov.focus.domain.reminder.ReminderOnboarding
import uz.toshmatov.focus.domain.repository.PreferencesRepository
import uz.toshmatov.focus.domain.repository.SessionRepository
import uz.toshmatov.focus.domain.usecase.TimerEngine
import uz.toshmatov.focus.feature.focus.ActiveTimerRoute
import uz.toshmatov.focus.feature.achievements.AchievementBanner
import uz.toshmatov.focus.feature.achievements.AchievementsRoute
import uz.toshmatov.focus.feature.mahalla.MahallaRoute
import uz.toshmatov.focus.domain.achievement.AchievementTracker
import uz.toshmatov.focus.feature.notifications.NotificationCenterRoute
import uz.toshmatov.focus.feature.onboarding.WelcomeScreen
import uz.toshmatov.focus.feature.recovery.FocusRecoveryRoute
import uz.toshmatov.focus.feature.recovery.SessionCompleteScreen
import uz.toshmatov.focus.platform.SystemBarsEffect

/**
 * Root of the app UI. Navigation structure:
 *
 * ```
 * root NavHost
 * └── main_graph
 *     ├── home            HomeScreen: bottom bar + its own NavHost
 *     │   └── home_graph  dashboard · task_list · app_blocking · analytics · settings
 *     ├── welcome
 *     ├── active_timer
 *     ├── focus_recovery
 *     ├── session_complete
 *     ├── mahalla
 *     └── notifications
 * ```
 * The bottom bar exists only inside `home`, so it is never shown on (or hidden from) any other screen.
 */
@Composable
fun FocusMainApp(
    timerEngine: TimerEngine = koinInject(),
    preferencesRepository: PreferencesRepository = koinInject(),
    sessionRepository: SessionRepository = koinInject(),
    reminderCoordinator: ReminderCoordinator = koinInject(),
    reminderOnboarding: ReminderOnboarding = koinInject(),
    homeWidgetPublisher: HomeWidgetPublisher = koinInject(),
    achievementTracker: AchievementTracker = koinInject()
) {
    val scope = rememberCoroutineScope()
    val preferences by preferencesRepository.observePreferences().collectAsState(initial = UserPreferences())
    val activeSession by sessionRepository.observeActiveSession().collectAsState(initial = null)
    val sessionHistory by sessionRepository.observeSessionHistory().collectAsState(initial = emptyList())
    // Active session is cleared once finished, so the completion screen reads the latest finished one.
    val finishedSession = sessionHistory.maxByOrNull { it.startedAtUtc }

    // The stored flag decides the start screen once; null while it is being read.
    val onboardingSeen by produceState<Boolean?>(initialValue = null) {
        value = preferencesRepository.getPreferences().isOnboardingCompleted
    }
    val rootNav = rememberNavController()
    // A tab asked for from outside Home; Home selects it and clears it.
    var pendingTab by rememberSaveable { mutableStateOf<String?>(null) }

    /** Back to Home (whatever is on top of it goes) with [tab] selected. */
    fun showTab(tab: String) {
        pendingTab = tab
        val homeInStack = rootNav.currentBackStack.value.any { it.destination.route == Screen.Home.route }
        if (homeInStack) {
            rootNav.popBackStack(Screen.Home.route, inclusive = false)
        } else {
            rootNav.navigate(Screen.Home.route) { popUpTo(Screen.MainGraph.route) }
        }
    }

    /**
     * Single entry point for every navigation request. Tabs go to Home; Welcome replaces the whole main graph
     * content; any other screen sits directly on Home, so Back from it returns to the tabs and one flow screen
     * replaces another (timer -> session complete) instead of stacking up.
     */
    fun open(route: String) {
        when {
            NavigationItem.isTab(route) -> showTab(route)
            route == Screen.Welcome.route -> rootNav.navigate(route) {
                popUpTo(Screen.MainGraph.route)
                launchSingleTop = true
            }
            else -> rootNav.navigate(route) {
                popUpTo(Screen.Home.route)
                launchSingleTop = true
            }
        }
    }

    /** Remember that the introduction was seen, then land on the dashboard. */
    fun finishOnboarding() {
        scope.launch {
            preferencesRepository.setOnboardingCompleted(true)
            showTab(Screen.Dashboard.route)
        }
    }

    // Reconcile session on launch to maintain accurate state without disruptive screen jumps
    LaunchedEffect(Unit) {
        timerEngine.reconcileActiveSession()
    }

    // Keep platform alarms equal to tasks/habits for as long as the app UI lives.
    LaunchedEffect(Unit) {
        reminderCoordinator.start(this)
    }
    // Keep the home-screen widget (today's habits + streak) equal to the app data.
    LaunchedEffect(Unit) {
        homeWidgetPublisher.start(this)
    }
    // Unlock achievements as the data changes, whichever screen is open.
    LaunchedEffect(Unit) {
        achievementTracker.start(this)
    }
    val achievementState by achievementTracker.state.collectAsState()
    // Notifications may have been switched on in system Settings meanwhile: re-arm on every return to foreground.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { reminderCoordinator.refresh() }

    // A tapped task reminder asks for the dashboard (the focus start screen); the dashboard picks the task up.
    // (Each tap once: the handled count survives recreation, so a rotation does not jump back to Dashboard.)
    val openRequests by LaunchRequests.openRequests.collectAsState()
    var handledOpenRequests by rememberSaveable { mutableLongStateOf(0L) }
    // Habits ticked from the iOS widget while the app was in the background are applied when it comes back.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        scope.launch { homeWidgetPublisher.applyPending() }
    }

    LaunchedEffect(openRequests) {
        if (openRequests > handledOpenRequests) showTab(Screen.Dashboard.route)
        handledOpenRequests = openRequests
    }
    val hintVisible by reminderOnboarding.hintVisible.collectAsState()

    val isDarkTheme = preferences.darkTheme ?: isSystemInDarkTheme()
    val currentLanguage = AppLanguage.entries.find { it.code == preferences.languageCode } ?: AppLanguage.UZ
    val currentStrings = getStrings(currentLanguage, preferences.uzbekNewAlphabet)

    // Synchronize status bar and navigation bars appearance across Android & iOS
    SystemBarsEffect(
        isDark = isDarkTheme,
        followSystem = preferences.darkTheme == null
    )

    CompositionLocalProvider(
        LocalStrings provides currentStrings,
        LocalLanguageSelection provides LanguageSelection(currentLanguage, preferences.uzbekNewAlphabet)
    ) {
        FocusTheme(darkTheme = isDarkTheme, palette = AccentPalette.fromId(preferences.accentPalette)) {
            if (hintVisible) {
                AlertDialog(
                    onDismissRequest = reminderOnboarding::dismissHint,
                    title = { Text(currentStrings.reliabilityTitle) },
                    text = { Text(currentStrings.reliabilityHintBody) },
                    confirmButton = {
                        TextButton(onClick = {
                            reminderOnboarding.dismissHint()
                            showTab(Screen.Settings.route)
                        }) { Text(currentStrings.reliabilityHintOpen) }
                    },
                    dismissButton = {
                        TextButton(onClick = reminderOnboarding::dismissHint) { Text(currentStrings.reliabilityHintLater) }
                    }
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Main graph: Home (tabs + bottom bar) and the full-screen destinations around it.
                val seen = onboardingSeen
                if (seen != null) NavHost(
                    navController = rootNav,
                    startDestination = Screen.MainGraph.route,
                    modifier = Modifier.fillMaxSize(),
                    enterTransition = { fadeIn() },
                    exitTransition = { fadeOut() }
                ) {
                    navigation(startDestination = if (seen) Screen.Home.route else Screen.Welcome.route, route = Screen.MainGraph.route) {
                        composable(Screen.Home.route) {
                            HomeScreen(
                                tabRequest = pendingTab,
                                onTabRequestHandled = { pendingTab = null },
                                onOpen = ::open
                            )
                        }
                        composable(Screen.Welcome.route) { WelcomeScreen(onFinish = ::finishOnboarding) }
                        composable(Screen.OnboardingReplay.route) { WelcomeScreen(onFinish = ::finishOnboarding) }
                        composable(Screen.ActiveTimer.route) { ActiveTimerRoute(onNavigate = ::open) }
                        composable(Screen.FocusRecovery.route) { FocusRecoveryRoute(onNavigate = ::open) }
                        composable(Screen.SessionComplete.route) {
                            SessionCompleteScreen(
                                session = activeSession ?: finishedSession,
                                onSaveEnergyAndFinish = { energy ->
                                    if (energy != null && finishedSession != null) {
                                        sessionRepository.saveSession(finishedSession.copy(energyAfter = energy))
                                    }
                                    showTab(Screen.Dashboard.route)
                                },
                                onStartBreak = {
                                    scope.launch {
                                        timerEngine.startSession(
                                            preset = FocusPreset.CUSTOM,
                                            durationMinutes = 5,
                                            taskTitle = currentStrings.calmBreakTaskTitle
                                        )
                                        open(Screen.ActiveTimer.route)
                                    }
                                }
                            )
                        }
                        composable(Screen.Mahalla.route) {
                            MahallaRoute(onBack = dropUnlessResumed { rootNav.popBackStack() })
                        }
                        composable(Screen.Achievements.route) {
                            AchievementsRoute(onBack = dropUnlessResumed { rootNav.popBackStack() })
                        }
                        composable(Screen.NotificationCenter.route) {
                            NotificationCenterRoute(onBack = dropUnlessResumed { rootNav.popBackStack() })
                        }
                    }
                }

                AchievementBanner(
                    unlocked = achievementState.banner,
                    onDismiss = achievementTracker::dismissBanner,
                    onOpen = { open(Screen.Achievements.route) },
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                // Top subtle gradient scrim (lets scrolled content pass behind status bar cleanly)
                // (Not over the full-screen mahalla map, which draws its own glass top bar.)
                val topScrimColor = MaterialTheme.colorScheme.background
                val rootEntry by rootNav.currentBackStackEntryAsState()
                if (rootEntry?.destination?.route != Screen.Mahalla.route) Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .windowInsetsTopHeight(WindowInsets.statusBars)
                        .background(
                            Brush.verticalGradient(
                                0f to topScrimColor.copy(alpha = 0.94f),
                                0.7f to topScrimColor.copy(alpha = 0.75f),
                                1f to topScrimColor.copy(alpha = 0.4f)
                            )
                        )
                )
            }
        }
    }
}
