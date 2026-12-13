package uz.toshmatov.focus.di

import focusapp.shared.generated.resources.Res
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.context.startKoin
import uz.toshmatov.focus.domain.backup.BackupService
import uz.toshmatov.focus.platform.createPlatformBackupFileHandler
import uz.toshmatov.focus.domain.sound.FocusSoundController
import uz.toshmatov.focus.platform.FocusSoundPlayer
import uz.toshmatov.focus.platform.createPlatformFocusSoundPlayer
import org.koin.core.module.dsl.viewModel
import uz.toshmatov.focus.feature.notifications.inbox.NotificationInboxStore
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module
import uz.toshmatov.focus.data.repository.AppBlockingRepositoryImpl
import uz.toshmatov.focus.data.repository.HabitRepositoryImpl
import uz.toshmatov.focus.data.repository.PreferencesRepositoryImpl
import uz.toshmatov.focus.data.repository.SessionRepositoryImpl
import uz.toshmatov.focus.data.repository.TaskRepositoryImpl
import uz.toshmatov.focus.domain.repository.AppBlockingRepository
import uz.toshmatov.focus.domain.repository.HabitRepository
import uz.toshmatov.focus.domain.repository.PreferencesRepository
import uz.toshmatov.focus.domain.repository.SessionRepository
import uz.toshmatov.focus.domain.repository.TaskRepository
import uz.toshmatov.focus.domain.usecase.ManageAppBlockingUseCase
import uz.toshmatov.focus.domain.usecase.ManageTasksUseCase
import uz.toshmatov.focus.domain.usecase.CalendarStatsUseCase
import uz.toshmatov.focus.domain.usecase.StatsUseCase
import uz.toshmatov.focus.domain.usecase.TimerEngine
import uz.toshmatov.focus.feature.analytics.AnalyticsViewModel
import uz.toshmatov.focus.feature.mahalla.MahallaViewModel
import uz.toshmatov.focus.feature.blocking.AppBlockingViewModel
import uz.toshmatov.focus.feature.dashboard.DashboardViewModel
import uz.toshmatov.focus.feature.focus.ActiveTimerViewModel
import uz.toshmatov.focus.feature.recovery.RecoveryViewModel
import uz.toshmatov.focus.feature.settings.SettingsViewModel
import uz.toshmatov.focus.feature.tasks.TasksViewModel
import uz.toshmatov.focus.platform.AppBlockingManager
import uz.toshmatov.focus.platform.NotificationScheduler
import uz.toshmatov.focus.domain.achievement.AchievementTracker
import uz.toshmatov.focus.domain.reminder.ReminderCoordinator
import uz.toshmatov.focus.domain.reminder.ReminderOnboarding
import uz.toshmatov.focus.domain.widget.HomeWidgetPublisher
import uz.toshmatov.focus.platform.createPlatformHomeWidgetSink
import uz.toshmatov.focus.platform.PlatformClock
import uz.toshmatov.focus.platform.ReminderReliability
import uz.toshmatov.focus.platform.createPlatformKeyValueStorage
import uz.toshmatov.focus.platform.createPlatformReminderReliability
import uz.toshmatov.focus.platform.createPlatformAppBlockingManager
import uz.toshmatov.focus.platform.createPlatformClock
import uz.toshmatov.focus.platform.createPlatformNotificationScheduler

val appModule = module {
    // Platform Singletons
    single<PlatformClock> { createPlatformClock() }
    single<AppBlockingManager> { createPlatformAppBlockingManager() }
    single<NotificationScheduler> { createPlatformNotificationScheduler() }
    single<ReminderReliability> { createPlatformReminderReliability() }
    single {
        ReminderOnboarding(
            scheduler = get(),
            reliability = get(),
            storage = createPlatformKeyValueStorage(),
            onPermissionGranted = { get<ReminderCoordinator>().refresh() }
        )
    }
    single {
        ReminderCoordinator(
            taskRepository = get(),
            habitRepository = get(),
            preferencesRepository = get(),
            scheduler = get(),
            clock = get(),
            sessionRepository = get()
        )
    }

    single {
        HomeWidgetPublisher(
            habitRepository = get(),
            statsUseCase = get(),
            preferencesRepository = get(),
            clock = get(),
            sink = createPlatformHomeWidgetSink(),
            sessionRepository = get()
        )
    }

    single {
        AchievementTracker(
            sessionRepository = get(),
            habitRepository = get(),
            clock = get(),
            storage = createPlatformKeyValueStorage()
        )
    }

    // Notification inbox read / dismissed state
    single { NotificationInboxStore(createPlatformKeyValueStorage(), get()) }

    // Background focus sound: one process-wide controller follows the active session (kept alive in the background)
    single<FocusSoundPlayer> { createPlatformFocusSoundPlayer() }
    single(createdAtStart = true) {
        FocusSoundController(
            sessionRepository = get(),
            preferencesRepository = get(),
            player = get(),
            clock = get(),
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Main),
            loadAudio = { sound -> sound.resourcePath?.let { Res.readBytes(it) } }
        ).also { it.start() }
    }

    // Repositories
    single<SessionRepository> { SessionRepositoryImpl() }
    single<TaskRepository> { TaskRepositoryImpl() }
    single<HabitRepository> { HabitRepositoryImpl() }
    single<AppBlockingRepository> { AppBlockingRepositoryImpl() }
    single<PreferencesRepository> { PreferencesRepositoryImpl() }

    single {
        BackupService(
            taskRepository = get(),
            habitRepository = get(),
            sessionRepository = get(),
            preferencesRepository = get(),
            clock = get()
        )
    }

    // Use cases / Engines
    single {
        TimerEngine(
            sessionRepository = get(),
            appBlockingRepository = get(),
            blockingManager = get(),
            notificationScheduler = get(),
            clock = get(),
            taskRepository = get(),
            habitRepository = get(),
            preferencesRepository = get()
        )
    }
    single {
        StatsUseCase(
            sessionRepository = get(),
            taskRepository = get(),
            clock = get()
        )
    }
    single {
        CalendarStatsUseCase(
            sessionRepository = get(),
            habitRepository = get(),
            clock = get()
        )
    }
    single {
        ManageTasksUseCase(
            taskRepository = get()
        )
    }
    single {
        ManageAppBlockingUseCase(
            repository = get(),
            manager = get()
        )
    }

    // MVI ViewModels registered via Koin viewModel DSL
    viewModel {
        DashboardViewModel(
            timerEngine = get(),
            sessionRepository = get(),
            taskRepository = get(),
            habitRepository = get(),
            appBlockingRepository = get(),
            statsUseCase = get(),
            preferencesRepository = get(),
            reminderOnboarding = get()
        )
    }
    viewModel {
        ActiveTimerViewModel(
            timerEngine = get(),
            sessionRepository = get(),
            preferencesRepository = get(),
            focusSoundController = get()
        )
    }
    viewModel {
        TasksViewModel(
            manageTasksUseCase = get(),
            reminderOnboarding = get(),
            timerEngine = get(),
            sessionRepository = get()
        )
    }
    viewModel {
        AppBlockingViewModel(
            manageAppBlockingUseCase = get()
        )
    }
    viewModel {
        AnalyticsViewModel(
            statsUseCase = get(),
            calendarStatsUseCase = get()
        )
    }
    viewModel {
        MahallaViewModel(
            sessionRepository = get(),
            habitRepository = get(),
            preferencesRepository = get(),
            clock = get(),
            storage = createPlatformKeyValueStorage()
        )
    }
    viewModel {
        SettingsViewModel(
            preferencesRepository = get(),
            sessionRepository = get(),
            taskRepository = get(),
            achievementTracker = get(),
            focusSoundController = get(),
            backupService = get(),
            backupFiles = createPlatformBackupFileHandler(),
            clock = get()
        )
    }
    viewModel {
        RecoveryViewModel(
            timerEngine = get(),
            sessionRepository = get()
        )
    }
}

fun initKoin(appDeclaration: KoinAppDeclaration = {}) =
    startKoin {
        appDeclaration()
        modules(appModule)
    }
