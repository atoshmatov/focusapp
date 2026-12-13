package uz.toshmatov.focus

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import uz.toshmatov.focus.core.localization.AppLanguage
import uz.toshmatov.focus.core.localization.getDeleteConfirmStrings
import uz.toshmatov.focus.data.repository.AppBlockingRepositoryImpl
import uz.toshmatov.focus.data.repository.HabitRepositoryImpl
import uz.toshmatov.focus.data.repository.PreferencesRepositoryImpl
import uz.toshmatov.focus.data.repository.SessionRepositoryImpl
import uz.toshmatov.focus.data.repository.TaskRepositoryImpl
import uz.toshmatov.focus.domain.model.HabitItem
import uz.toshmatov.focus.domain.model.HabitType
import uz.toshmatov.focus.domain.model.TaskItem
import uz.toshmatov.focus.domain.reminder.ReminderOnboarding
import uz.toshmatov.focus.domain.usecase.ManageTasksUseCase
import uz.toshmatov.focus.domain.usecase.StatsUseCase
import uz.toshmatov.focus.domain.usecase.TimerEngine
import uz.toshmatov.focus.feature.dashboard.DashboardViewModel
import uz.toshmatov.focus.feature.dashboard.mvi.DashboardIntent
import uz.toshmatov.focus.feature.tasks.TasksViewModel
import uz.toshmatov.focus.feature.tasks.mvi.TasksIntent
import uz.toshmatov.focus.platform.ReminderReliability
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class HabitEditTest {

    private lateinit var taskRepo: TaskRepositoryImpl
    private lateinit var habitRepo: HabitRepositoryImpl
    private lateinit var tasksVm: TasksViewModel
    private lateinit var dashboardVm: DashboardViewModel

    @BeforeTest
    fun setUp() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        val clock = FakePlatformClock(currentUtc = 1_000_000L)
        taskRepo = TaskRepositoryImpl(FakeKeyValueStorage())
        taskRepo.clearAllTasks()
        taskRepo.saveTask(TaskItem(id = "t1", title = "Read", durationMinutes = 25, isCompleted = true, createdAtUtc = 1L))
        habitRepo = HabitRepositoryImpl(FakeKeyValueStorage(), clock)
        habitRepo.saveHabit(HabitItem(id = "h1", title = "Run", streakDays = 7, isCompletedToday = true, scheduledTime = "07:00"))
        tasksVm = TasksViewModel(ManageTasksUseCase(taskRepo))

        val sessions = SessionRepositoryImpl(FakeKeyValueStorage())
        val blocking = AppBlockingRepositoryImpl()
        val engine = TimerEngine(sessions, blocking, FakeAppBlockingManager(), FakeNotificationScheduler(), clock, taskRepo)
        val reliability = object : ReminderReliability {
            override val isApplicable = false
            override fun isBatteryOptimized() = false
            override fun isExactAlarmMissing() = false
            override fun openBatterySettings() = Unit
            override fun openExactAlarmSettings() = Unit
        }
        dashboardVm = DashboardViewModel(
            engine, sessions, taskRepo, habitRepo, blocking,
            StatsUseCase(sessions, taskRepo, clock),
            PreferencesRepositoryImpl(FakeKeyValueStorage()),
            ReminderOnboarding(FakeNotificationScheduler(), reliability, FakeKeyValueStorage())
        )
    }

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun saveEditUpdatesInsteadOfCreating() = runTest {
        val countBefore = habitRepo.observeHabits().first().size
        dashboardVm.onIntent(DashboardIntent.OpenEditHabitSheet("h1"))
        assertEquals("h1", dashboardVm.currentState.editingHabitId)
        assertTrue(dashboardVm.currentState.isAddHabitSheetOpen)

        dashboardVm.onIntent(
            DashboardIntent.CreateCustomHabit(
                title = " Walk ", type = HabitType.TODO, durationMinutes = 15,
                scheduledTime = "08:15", iconType = "heart"
            )
        )

        val habits = habitRepo.observeHabits().first()
        assertEquals(countBefore, habits.size)
        val saved = habits.single { it.id == "h1" }
        assertEquals("h1", saved.id)
        assertEquals("Walk", saved.title)
        assertEquals("08:15", saved.scheduledTime)
        assertEquals("heart", saved.iconType)
        assertEquals(7, saved.streakDays)
        assertTrue(saved.isCompletedToday)
        assertNull(dashboardVm.currentState.editingHabitId)
        assertFalse(dashboardVm.currentState.isAddHabitSheetOpen)
    }

    @Test
    fun addAfterEditCreatesNewHabit() = runTest {
        val countBefore = habitRepo.observeHabits().first().size
        dashboardVm.onIntent(DashboardIntent.OpenEditHabitSheet("h1"))
        dashboardVm.onIntent(DashboardIntent.CloseAddHabitSheet)
        assertNull(dashboardVm.currentState.editingHabitId)
        dashboardVm.onIntent(DashboardIntent.OpenAddHabitSheet)
        dashboardVm.onIntent(
            DashboardIntent.CreateCustomHabit("New", HabitType.FOCUS, 20, "09:00", "book")
        )
        assertEquals(countBefore + 1, habitRepo.observeHabits().first().size)
    }
}
