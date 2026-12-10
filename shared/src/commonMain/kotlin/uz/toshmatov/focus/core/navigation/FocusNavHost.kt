package uz.toshmatov.focus.core.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import uz.toshmatov.focus.core.design.components.CalmBottomNavBar
import uz.toshmatov.focus.core.design.theme.FocusTheme
import uz.toshmatov.focus.core.localization.AppLanguage
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.core.localization.getStrings
import uz.toshmatov.focus.domain.model.FocusPreset
import uz.toshmatov.focus.domain.model.SessionStatus
import uz.toshmatov.focus.domain.model.UserPreferences
import uz.toshmatov.focus.domain.repository.PreferencesRepository
import uz.toshmatov.focus.domain.repository.SessionRepository
import uz.toshmatov.focus.domain.reminder.LaunchRequests
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import uz.toshmatov.focus.domain.reminder.ReminderCoordinator
import uz.toshmatov.focus.domain.reminder.ReminderOnboarding
import uz.toshmatov.focus.domain.usecase.TimerEngine
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import uz.toshmatov.focus.feature.analytics.AnalyticsRoute
import uz.toshmatov.focus.feature.blocking.AppBlockingRoute
import uz.toshmatov.focus.feature.dashboard.DashboardRoute
import uz.toshmatov.focus.feature.focus.ActiveTimerRoute
import uz.toshmatov.focus.feature.mahalla.MahallaRoute
import uz.toshmatov.focus.feature.onboarding.WelcomeScreen
import uz.toshmatov.focus.feature.recovery.FocusRecoveryRoute
import uz.toshmatov.focus.feature.recovery.SessionCompleteScreen
import uz.toshmatov.focus.feature.settings.SettingsRoute
import uz.toshmatov.focus.feature.tasks.TaskListRoute
import uz.toshmatov.focus.platform.PlatformBackHandler
import uz.toshmatov.focus.platform.SystemBarsEffect

@Composable
fun FocusMainApp(
    timerEngine: TimerEngine = koinInject(),
    preferencesRepository: PreferencesRepository = koinInject(),
    sessionRepository: SessionRepository = koinInject(),
    reminderCoordinator: ReminderCoordinator = koinInject(),
    reminderOnboarding: ReminderOnboarding = koinInject()
) {
    val scope = rememberCoroutineScope()
    val preferences by preferencesRepository.observePreferences().collectAsState(initial = UserPreferences())
    val activeSession by sessionRepository.observeActiveSession().collectAsState(initial = null)
    val sessionHistory by sessionRepository.observeSessionHistory().collectAsState(initial = emptyList())
    // Active session is cleared once finished, so the completion screen reads the latest finished one.
    val finishedSession = sessionHistory.maxByOrNull { it.startedAtUtc }

    var currentRoute by rememberSaveable {
        mutableStateOf(Screen.Dashboard.route)
    }

    // System Back: inner screens return to Dashboard (a running session keeps running);
    // on Dashboard/Welcome the handler is disabled so Back exits the app as usual.
    PlatformBackHandler(
        enabled = currentRoute != Screen.Dashboard.route && currentRoute != Screen.Welcome.route
    ) {
        currentRoute = Screen.Dashboard.route
    }

    // Reconcile session on launch to maintain accurate state without disruptive screen jumps
    LaunchedEffect(Unit) {
        timerEngine.reconcileActiveSession()
    }

    // Keep platform alarms equal to tasks/habits for as long as the app UI lives.
    LaunchedEffect(Unit) {
        reminderCoordinator.start(this)
    }
    // Notifications may have been switched on in system Settings meanwhile: re-arm on every return to foreground.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { reminderCoordinator.refresh() }

    // A tapped task reminder asks for the dashboard (the focus start screen); the dashboard picks the task up.
    val pendingTaskId by LaunchRequests.pendingTaskId.collectAsState()
    LaunchedEffect(pendingTaskId) {
        if (pendingTaskId != null) currentRoute = Screen.Dashboard.route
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

    CompositionLocalProvider(LocalStrings provides currentStrings) {
        FocusTheme(darkTheme = isDarkTheme) {
            if (hintVisible) {
                AlertDialog(
                    onDismissRequest = reminderOnboarding::dismissHint,
                    title = { Text(currentStrings.reliabilityTitle) },
                    text = { Text(currentStrings.reliabilityHintBody) },
                    confirmButton = {
                        TextButton(onClick = {
                            reminderOnboarding.dismissHint()
                            currentRoute = Screen.Settings.route
                        }) { Text(currentStrings.reliabilityHintOpen) }
                    },
                    dismissButton = {
                        TextButton(onClick = reminderOnboarding::dismissHint) { Text(currentStrings.reliabilityHintLater) }
                    }
                )
            }
            val showBottomNav = currentRoute in listOf(
                Screen.Dashboard.route,
                Screen.TaskList.route,
                Screen.AppBlocking.route,
                Screen.Analytics.route,
                Screen.Settings.route
            )

            val navLabels = mapOf(
                NavigationItem.DASHBOARD to currentStrings.navFocus,
                NavigationItem.TASKS to currentStrings.navTasks,
                NavigationItem.BLOCKING to currentStrings.navShield,
                NavigationItem.ANALYTICS to currentStrings.navStats,
                NavigationItem.SETTINGS to currentStrings.navSettings
            )

            val scheme = MaterialTheme.colorScheme
            val navInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            val bottomKeepClear = if (showBottomNav) navInset + 62.dp + 16.dp else navInset

            // Root container with true edge-to-edge fullscreen
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(scheme.background)
            ) {
                // Content Layer - Fullscreen edge-to-edge without status bar clip
                Box(modifier = Modifier.fillMaxSize()) {
                    AnimatedContent(
                        targetState = currentRoute,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "screenTransition"
                    ) { route ->
                        when (route) {
                            Screen.Welcome.route -> {
                                WelcomeScreen(
                                    onContinue = {
                                        scope.launch {
                                            preferencesRepository.setOnboardingCompleted(true)
                                            currentRoute = Screen.Dashboard.route
                                        }
                                    }
                                )
                            }

                            Screen.Dashboard.route -> {
                                DashboardRoute(
                                    onNavigate = { currentRoute = it }
                                )
                            }

                            Screen.ActiveTimer.route -> {
                                ActiveTimerRoute(
                                    onNavigate = { currentRoute = it }
                                )
                            }

                            Screen.FocusRecovery.route -> {
                                FocusRecoveryRoute(
                                    onNavigate = { currentRoute = it }
                                )
                            }

                            Screen.SessionComplete.route -> {
                                SessionCompleteScreen(
                                    session = activeSession ?: finishedSession,
                                    onSaveEnergyAndFinish = { energy ->
                                        if (energy != null && finishedSession != null) {
                                            sessionRepository.saveSession(finishedSession.copy(energyAfter = energy))
                                        }
                                        currentRoute = Screen.Dashboard.route
                                    },
                                    onStartBreak = {
                                        scope.launch {
                                            timerEngine.startSession(
                                                preset = FocusPreset.CUSTOM,
                                                durationMinutes = 5,
                                                taskTitle = currentStrings.calmBreakTaskTitle
                                            )
                                            currentRoute = Screen.ActiveTimer.route
                                        }
                                    }
                                )
                            }

                            Screen.TaskList.route -> {
                                TaskListRoute()
                            }

                            Screen.AppBlocking.route -> {
                                AppBlockingRoute()
                            }

                            Screen.Analytics.route -> {
                                AnalyticsRoute(
                                    onOpenMahalla = { currentRoute = Screen.Mahalla.route }
                                )
                            }

                            Screen.Mahalla.route -> {
                                MahallaRoute(
                                    onBack = { currentRoute = Screen.Dashboard.route }
                                )
                            }

                            Screen.Settings.route -> {
                                SettingsRoute(
                                    onNavigate = { currentRoute = it }
                                )
                            }

                            Screen.NotificationCenter.route -> {
                                uz.toshmatov.focus.feature.notifications.NotificationCenterRoute(
                                    onBack = { currentRoute = Screen.Dashboard.route }
                                )
                            }

                            else -> {
                                DashboardRoute(
                                    onNavigate = { currentRoute = it }
                                )
                            }
                        }
                    }
                }

                // Top subtle gradient scrim (lets scrolled content pass behind status bar cleanly)
                val topScrimColor = scheme.background
                Box(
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

                // Bottom gradient veil behind the floating pill navigation bar
                if (showBottomNav) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(bottomKeepClear)
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Transparent,
                                    0.45f to scheme.background.copy(alpha = 0.85f),
                                    1f to scheme.background.copy(alpha = 0.98f)
                                )
                            )
                    )

                    // Floating pill bottom navigation resting naturally at navigation boundary
                    CalmBottomNavBar(
                        currentRoute = currentRoute,
                        onNavigate = { currentRoute = it },
                        labels = navLabels,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = navInset, start = 14.dp, end = 14.dp)
                            .fillMaxWidth()
                    )
                }
            }
        }
    }
}
