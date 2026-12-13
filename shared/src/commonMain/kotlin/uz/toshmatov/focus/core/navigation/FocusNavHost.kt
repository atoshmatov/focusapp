package uz.toshmatov.focus.core.navigation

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
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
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
import uz.toshmatov.focus.feature.analytics.AnalyticsRoute
import uz.toshmatov.focus.feature.blocking.AppBlockingRoute
import uz.toshmatov.focus.feature.dashboard.DashboardRoute
import uz.toshmatov.focus.feature.settings.SettingsRoute
import uz.toshmatov.focus.feature.tasks.TaskListRoute
import uz.toshmatov.focus.domain.model.SessionPhase
import uz.toshmatov.focus.feature.achievements.AchievementBanner
import uz.toshmatov.focus.feature.achievements.AchievementsRoute
import uz.toshmatov.focus.feature.mahalla.MahallaRoute
import uz.toshmatov.focus.domain.achievement.AchievementTracker
import uz.toshmatov.focus.feature.notifications.NotificationCenterRoute
import uz.toshmatov.focus.core.brand.BrandSplash
import uz.toshmatov.focus.feature.onboarding.WelcomeScreen
import uz.toshmatov.focus.feature.recovery.FocusRecoveryRoute
import uz.toshmatov.focus.feature.recovery.SessionCompleteScreen
import uz.toshmatov.focus.platform.SystemBarsEffect

/**
 * Root of the app UI: ONE type-safe Navigation Compose NavHost.
 *
 * ```
 * NavHost
 * ├── dashboard · task_list · app_blocking · analytics · settings   tabs (bottom bar shown), see [navigateToTab]
 * └── welcome · active_timer · focus_recovery · session_complete · mahalla · achievements · notifications
 * ```
 * There is deliberately no nested NavHost for the tabs: a second NavHost inside a destination registers its own
 * back handler whenever that destination is composed, including during the root's predictive-back animation, and a
 * cancelled back swipe on a page above the tabs then left the root NavHost stuck mid-gesture (Back swallowed, or
 * the app closed). With a single NavHost there is a single back handler and a single source of truth.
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

    fun showTab(tab: NavigationItem) = rootNav.showTab(tab)
    fun open(route: AppRoute) = rootNav.open(route)

    /** Remember that the introduction was seen, then land on the dashboard. */
    fun finishOnboarding() {
        scope.launch {
            preferencesRepository.setOnboardingCompleted(true)
            showTab(NavigationItem.DASHBOARD)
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
        if (openRequests > handledOpenRequests) showTab(NavigationItem.DASHBOARD)
        handledOpenRequests = openRequests
    }
    // A home-screen widget asked for the mahalla or the achievements screen.
    val widgetScreen by LaunchRequests.pendingScreen.collectAsState()
    LaunchedEffect(widgetScreen) {
        when (widgetScreen) {
            LaunchRequests.WIDGET_MAHALLA -> open(AppRoute.Mahalla)
            LaunchRequests.WIDGET_ACHIEVEMENTS -> open(AppRoute.Achievements)
        }
        LaunchRequests.pendingScreen.value = null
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
                            showTab(NavigationItem.SETTINGS)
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
                val seen = onboardingSeen
                if (seen == null) BrandSplash()
                if (seen != null) NavHost(
                    navController = rootNav,
                    startDestination = if (seen) AppRoute.Dashboard else AppRoute.Welcome,
                    modifier = Modifier.fillMaxSize(),
                    enterTransition = NavTransitions.enter,
                    exitTransition = NavTransitions.exit,
                    popEnterTransition = NavTransitions.popEnter,
                    popExitTransition = NavTransitions.popExit,
                    predictivePopEnterTransition = NavTransitions.predictivePopEnter,
                    predictivePopExitTransition = NavTransitions.predictivePopExit
                ) {
                    composable<AppRoute.Dashboard> { DashboardRoute(onNavigate = ::open) }
                    composable<AppRoute.TaskList> { TaskListRoute(onNavigate = ::open) }
                    composable<AppRoute.AppBlocking> { AppBlockingRoute() }
                    composable<AppRoute.Analytics> {
                        AnalyticsRoute(
                            onOpenMahalla = { open(AppRoute.Mahalla) },
                            onOpenAchievements = { open(AppRoute.Achievements) }
                        )
                    }
                    composable<AppRoute.Settings> { SettingsRoute(onNavigate = ::open) }

                    composable<AppRoute.Welcome> { WelcomeScreen(onFinish = ::finishOnboarding) }
                    composable<AppRoute.ActiveTimer> { ActiveTimerRoute(onNavigate = ::open) }
                    composable<AppRoute.FocusRecovery> { FocusRecoveryRoute(onNavigate = ::open) }
                    composable<AppRoute.SessionComplete> {
                        SessionCompleteScreen(
                            session = activeSession ?: finishedSession,
                            onSaveEnergyAndFinish = { energy ->
                                if (energy != null && finishedSession != null) {
                                    sessionRepository.saveSession(finishedSession.copy(energyAfter = energy))
                                }
                                showTab(NavigationItem.DASHBOARD)
                            },
                            onStartBreak = {
                                scope.launch {
                                    timerEngine.startSession(
                                        preset = FocusPreset.CUSTOM,
                                        durationMinutes = 5,
                                        taskTitle = currentStrings.calmBreakTaskTitle,
                                        // A break: silent (no focus sound) and not counted as focus time.
                                        phase = SessionPhase.SHORT_BREAK
                                    )
                                    open(AppRoute.ActiveTimer)
                                }
                            }
                        )
                    }
                    composable<AppRoute.Mahalla> {
                        MahallaRoute(onBack = dropUnlessResumed { rootNav.popBackStack() })
                    }
                    composable<AppRoute.Achievements> {
                        AchievementsRoute(onBack = dropUnlessResumed { rootNav.popBackStack() })
                    }
                    composable<AppRoute.NotificationCenter> {
                        NotificationCenterRoute(onBack = dropUnlessResumed { rootNav.popBackStack() })
                    }
                }

                // Bottom bar: only on the tabs. It sits outside the NavHost so the selection pill can glide
                // between tabs; it fades with the tab pages when a full-screen page is pushed or popped.
                val rootEntry by rootNav.currentBackStackEntryAsState()
                val currentTab = NavigationItem.of(rootEntry?.destination)
                TabBottomBar(
                    currentTab = currentTab,
                    onSelect = rootNav::navigateToTab,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )

                AchievementBanner(
                    unlocked = achievementState.banner,
                    onDismiss = achievementTracker::dismissBanner,
                    onOpen = { open(AppRoute.Achievements) },
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                // Top subtle gradient scrim (lets scrolled content pass behind status bar cleanly)
                // (Not over the full-screen mahalla map, which draws its own glass top bar.)
                val topScrimColor = MaterialTheme.colorScheme.background
                if (rootEntry?.destination?.hasRoute<AppRoute.Mahalla>() != true) Box(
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
