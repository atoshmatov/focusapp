package uz.toshmatov.focus.feature.dashboard

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import uz.toshmatov.focus.core.mvi.MviViewModel
import uz.toshmatov.focus.core.navigation.AppRoute
import uz.toshmatov.focus.domain.model.FocusPreset
import uz.toshmatov.focus.domain.model.FocusSession
import uz.toshmatov.focus.domain.model.FocusStats
import uz.toshmatov.focus.domain.model.HabitItem
import uz.toshmatov.focus.domain.model.HabitType
import uz.toshmatov.focus.domain.model.SessionStatus
import uz.toshmatov.focus.domain.model.TaskItem
import uz.toshmatov.focus.domain.repository.AppBlockingRepository
import uz.toshmatov.focus.domain.repository.HabitRepository
import uz.toshmatov.focus.domain.repository.PreferencesRepository
import uz.toshmatov.focus.domain.repository.SessionRepository
import uz.toshmatov.focus.domain.repository.TaskRepository
import uz.toshmatov.focus.domain.reminder.LaunchRequests
import uz.toshmatov.focus.domain.reminder.ReminderOnboarding
import uz.toshmatov.focus.domain.usecase.CelebrationPlanner
import uz.toshmatov.focus.domain.usecase.StatsUseCase
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import uz.toshmatov.focus.domain.usecase.TimerEngine
import uz.toshmatov.focus.feature.dashboard.mvi.DashboardEffect
import uz.toshmatov.focus.feature.dashboard.mvi.DashboardIntent
import uz.toshmatov.focus.feature.dashboard.mvi.DashboardUiState

class DashboardViewModel(
    private val timerEngine: TimerEngine,
    private val sessionRepository: SessionRepository,
    private val taskRepository: TaskRepository,
    private val habitRepository: HabitRepository,
    private val appBlockingRepository: AppBlockingRepository,
    private val statsUseCase: StatsUseCase,
    private val preferencesRepository: PreferencesRepository,
    private val reminderOnboarding: ReminderOnboarding,
    private val zone: TimeZone = TimeZone.currentSystemDefault()
) : MviViewModel<DashboardUiState, DashboardIntent, DashboardEffect>(DashboardUiState()) {

    private var tickerJob: Job? = null

    init {
        observeData()
        observeLaunchRequests()
        viewModelScope.launch {
            preferencesRepository.observePreferences().collect { prefs ->
                updateState { copy(dailyGoalMinutes = prefs.dailyGoalMinutes, hapticsEnabled = prefs.hapticsEnabled) }
            }
        }
    }

    private suspend fun startHabitFocus(habit: HabitItem) {
        updateState {
            copy(
                selectedPreset = FocusPreset.CUSTOM,
                customMinutes = habit.durationMinutes,
                remainingMs = habit.durationMinutes * 60 * 1000L
            )
        }
        val session = timerEngine.startSession(
            preset = FocusPreset.CUSTOM,
            durationMinutes = habit.durationMinutes,
            taskTitle = habit.title,
            habitId = habit.id
        )
        updateState { copy(activeSession = session) }
        startTicker()
        sendEffect(DashboardEffect.NavigateTo(AppRoute.ActiveTimer))
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (isActive) {
                val active = currentState.activeSession
                if (active != null && active.status == SessionStatus.RUNNING) {
                    val rem = timerEngine.calculateRemainingMs(active)
                    updateState { copy(remainingMs = rem) }
                    if (rem <= 0L) {
                        timerEngine.completeSession()
                        val mins = if (currentState.selectedPreset == FocusPreset.CUSTOM) {
                            currentState.customMinutes
                        } else {
                            currentState.selectedPreset.defaultMinutes
                        }
                        updateState { copy(remainingMs = mins * 60 * 1000L) }
                        break
                    }
                } else if (active != null && active.status == SessionStatus.PAUSED) {
                    val rem = timerEngine.calculateRemainingMs(active)
                    updateState { copy(remainingMs = rem) }
                    break
                } else {
                    break
                }
                delay(1000L)
            }
        }
    }

    /** A tapped task reminder opens the dashboard with that task already selected for focus. */
    private fun observeLaunchRequests() {
        viewModelScope.launch {
            LaunchRequests.pendingTaskId.collect { id ->
                if (id == null) return@collect
                val task = taskRepository.getTaskById(id)
                if (task != null && !task.isCompleted) onIntent(DashboardIntent.SelectTask(task))
                LaunchRequests.pendingTaskId.value = null
            }
        }
        // The focus widget's start button: begin a session with the current preset unless one is already running.
        viewModelScope.launch {
            LaunchRequests.pendingStartFocus.collect { start ->
                if (!start) return@collect
                LaunchRequests.pendingStartFocus.value = false
                if (sessionRepository.getActiveSession() == null) onIntent(DashboardIntent.StartSession)
            }
        }
    }

    private fun observeData() {
        viewModelScope.launch {
            combine(
                sessionRepository.observeActiveSession(),
                taskRepository.observeTasks(),
                habitRepository.observeHabits(),
                appBlockingRepository.observeConfig(),
                statsUseCase.observeStats()
            ) { active, tasks, habits, config, stats ->
                val boundTask = if (active?.taskId != null) {
                    tasks.find { it.id == active.taskId }
                } else {
                    // Re-read by id so the card shows fresh data (e.g. pomodoro count), not a stale copy.
                    currentState.currentTask?.let { cur -> tasks.find { it.id == cur.id } }
                        ?: tasks.firstOrNull { !it.isCompleted }
                }

                val rem = when {
                    active == null || active.status == SessionStatus.READY -> {
                        val mins = if (currentState.selectedPreset == FocusPreset.CUSTOM) {
                            currentState.customMinutes
                        } else {
                            currentState.selectedPreset.defaultMinutes
                        }
                        mins * 60 * 1000L
                    }
                    active.status == SessionStatus.RUNNING -> {
                        timerEngine.calculateRemainingMs(active)
                    }
                    active.status == SessionStatus.PAUSED -> {
                        timerEngine.calculateRemainingMs(active)
                    }
                    else -> {
                        val mins = if (currentState.selectedPreset == FocusPreset.CUSTOM) {
                            currentState.customMinutes
                        } else {
                            currentState.selectedPreset.defaultMinutes
                        }
                        mins * 60 * 1000L
                    }
                }

                updateState {
                    copy(
                        activeSession = active,
                        allTasks = tasks,
                        habits = habits,
                        blockingConfig = config,
                        todayFocusMinutes = stats.todayFocusMinutes,
                        streakDays = stats.streakDays,
                        shieldCount = stats.shield.shields,
                        energyToday = stats.energyToday,
                        currentTask = boundTask,
                        remainingMs = rem
                    )
                }

                syncShieldAndCelebrate(stats)

                if (active?.status == SessionStatus.RUNNING) {
                    startTicker()
                } else {
                    tickerJob?.cancel()
                }
            }.collect {}
        }
    }

    /** Caches the shield state in preferences and, if nothing is on screen, picks the next congratulation. */
    private suspend fun syncShieldAndCelebrate(stats: FocusStats) {
        val shield = stats.shield
        var prefs = preferencesRepository.getPreferences()
        val spentIso = shield.spentDays.map { it.toString() }
        if (prefs.shieldCount != shield.shields || prefs.shieldSpentDays != spentIso) {
            prefs = prefs.copy(shieldCount = shield.shields, shieldSpentDays = spentIso)
            preferencesRepository.updatePreferences(prefs)
        }
        if (currentState.celebration != null) return
        val today = Instant.fromEpochMilliseconds(timerEngine.clock.currentTimeUtcMillis()).toLocalDateTime(zone).date
        val next = CelebrationPlanner.next(
            today = today,
            todayMinutes = stats.todayFocusMinutes,
            goalMinutes = prefs.dailyGoalMinutes,
            shield = shield,
            prefs = prefs
        ) ?: return
        preferencesRepository.updatePreferences(CelebrationPlanner.markShown(next, today, shield, prefs))
        updateState { copy(celebration = next) }
    }

    override fun onIntent(intent: DashboardIntent) {
        when (intent) {
            is DashboardIntent.DismissCelebration -> updateState { copy(celebration = null) }
            is DashboardIntent.SelectPreset -> {
                val mins = if (intent.preset == FocusPreset.CUSTOM) currentState.customMinutes else intent.preset.defaultMinutes
                updateState {
                    copy(
                        selectedPreset = intent.preset,
                        remainingMs = if (currentState.activeSession == null || currentState.activeSession?.status == SessionStatus.READY) mins * 60 * 1000L else currentState.remainingMs
                    )
                }
            }
            is DashboardIntent.SetCustomDuration -> {
                val mins = intent.minutes.coerceIn(1, 180)
                updateState {
                    copy(
                        selectedPreset = FocusPreset.CUSTOM,
                        customMinutes = mins,
                        remainingMs = if (currentState.activeSession == null || currentState.activeSession?.status == SessionStatus.READY) mins * 60 * 1000L else currentState.remainingMs,
                        isCustomTimeSheetOpen = false
                    )
                }
            }
            is DashboardIntent.OpenCustomTimeSheet -> {
                updateState { copy(isCustomTimeSheetOpen = true) }
            }
            is DashboardIntent.CloseCustomTimeSheet -> {
                updateState { copy(isCustomTimeSheetOpen = false) }
            }
            is DashboardIntent.OpenTaskSelectionSheet -> {
                updateState { copy(isTaskSelectionSheetOpen = true) }
            }
            is DashboardIntent.CloseTaskSelectionSheet -> {
                updateState { copy(isTaskSelectionSheetOpen = false) }
            }
            is DashboardIntent.SelectTask -> {
                val task = intent.task
                updateState {
                    copy(
                        currentTask = task,
                        selectedPreset = FocusPreset.CUSTOM,
                        customMinutes = task.durationMinutes,
                        remainingMs = if (currentState.activeSession == null || currentState.activeSession?.status == SessionStatus.READY) task.durationMinutes * 60 * 1000L else currentState.remainingMs,
                        isTaskSelectionSheetOpen = false
                    )
                }
            }
            is DashboardIntent.ClearSelectedTask -> {
                updateState { copy(currentTask = null) }
            }
            is DashboardIntent.ToggleTaskCompleted -> {
                viewModelScope.launch {
                    taskRepository.toggleTaskCompletion(intent.taskId)
                }
            }
            is DashboardIntent.StartHabitFocus -> {
                viewModelScope.launch { startHabitFocus(intent.habit) }
            }
            is DashboardIntent.ToggleHabitDone -> {
                viewModelScope.launch {
                    habitRepository.toggleHabitCompleted(intent.habitId)
                }
            }
            is DashboardIntent.OpenAddHabitSheet -> {
                updateState { copy(isAddHabitSheetOpen = true, editingHabitId = null) }
            }
            is DashboardIntent.OpenEditHabitSheet -> {
                if (currentState.habits.none { it.id == intent.habitId }) return
                updateState { copy(isAddHabitSheetOpen = true, editingHabitId = intent.habitId) }
            }
            is DashboardIntent.CloseAddHabitSheet -> {
                updateState { copy(isAddHabitSheetOpen = false, editingHabitId = null) }
            }
            is DashboardIntent.CreateCustomHabit -> {
                viewModelScope.launch {
                    // Edit mode: keep identity and progress (id, streak, today's completion); replace form fields only.
                    val existing = currentState.editingHabitId?.let { id -> currentState.habits.find { it.id == id } }
                    val newHabit = (existing ?: HabitItem(
                        id = "habit-${timerEngine.clock.currentTimeUtcMillis()}",
                        title = "",
                        streakDays = 0,
                        isCompletedToday = false
                    )).copy(
                        title = intent.title.trim().ifEmpty { "Yangi odat" },
                        type = intent.type,
                        durationMinutes = intent.durationMinutes,
                        scheduledTime = intent.scheduledTime,
                        iconType = intent.iconType
                    )
                    habitRepository.saveHabit(newHabit)
                    reminderOnboarding.onReminderSet()
                    updateState { copy(isAddHabitSheetOpen = false, editingHabitId = null) }
                    if (intent.startNow && newHabit.type == HabitType.FOCUS) startHabitFocus(newHabit)
                }
            }
            is DashboardIntent.RequestDeleteHabit -> {
                updateState { copy(habitToDeleteId = intent.habitId) }
            }
            is DashboardIntent.ConfirmDeleteHabit -> {
                val id = currentState.habitToDeleteId ?: return
                updateState { copy(habitToDeleteId = null) }
                viewModelScope.launch { habitRepository.deleteHabit(id) }
            }
            is DashboardIntent.DismissDeleteHabit -> {
                updateState { copy(habitToDeleteId = null) }
            }
            is DashboardIntent.ToggleTimer -> {
                viewModelScope.launch {
                    val active = currentState.activeSession
                    if (active == null || active.status == SessionStatus.READY || active.status == SessionStatus.COMPLETED) {
                        val task = currentState.currentTask
                        val duration = if (currentState.selectedPreset == FocusPreset.CUSTOM) {
                            currentState.customMinutes
                        } else {
                            currentState.selectedPreset.defaultMinutes
                        }
                        val session = timerEngine.startSession(
                            preset = currentState.selectedPreset,
                            durationMinutes = duration,
                            taskId = task?.id,
                            taskTitle = task?.title
                        )
                        updateState {
                            copy(
                                activeSession = session,
                                remainingMs = duration * 60 * 1000L
                            )
                        }
                        startTicker()
                        sendEffect(DashboardEffect.NavigateTo(AppRoute.ActiveTimer))
                    } else if (active.status == SessionStatus.RUNNING) {
                        tickerJob?.cancel()
                        val paused = timerEngine.pauseSession()
                        if (paused != null) {
                            val rem = timerEngine.calculateRemainingMs(paused)
                            updateState { copy(activeSession = paused, remainingMs = rem) }
                        }
                    } else if (active.status == SessionStatus.PAUSED) {
                        val resumed = timerEngine.resumeSession()
                        if (resumed != null) {
                            val rem = timerEngine.calculateRemainingMs(resumed)
                            updateState { copy(activeSession = resumed, remainingMs = rem) }
                            startTicker()
                        }
                    }
                }
            }
            is DashboardIntent.ResetTimer -> {
                viewModelScope.launch {
                    tickerJob?.cancel()
                    val active = currentState.activeSession
                    if (active != null) {
                        timerEngine.discardSession()
                    }
                    val mins = if (currentState.selectedPreset == FocusPreset.CUSTOM) {
                        currentState.customMinutes
                    } else {
                        currentState.selectedPreset.defaultMinutes
                    }
                    updateState {
                        copy(
                            activeSession = null,
                            remainingMs = mins * 60 * 1000L
                        )
                    }
                }
            }
            is DashboardIntent.CompleteSession -> {
                viewModelScope.launch {
                    tickerJob?.cancel()
                    val active = currentState.activeSession
                    if (active != null) {
                        // Manual finish: record the real elapsed time, never the planned length.
                        val remaining = timerEngine.calculateRemainingMs(active)
                        if (remaining <= 0L) {
                            timerEngine.completeSession()
                            } else {
                            timerEngine.endSessionEarly()
                        }
                        sendEffect(DashboardEffect.NavigateTo(AppRoute.SessionComplete))
                    }
                    val mins = if (currentState.selectedPreset == FocusPreset.CUSTOM) {
                        currentState.customMinutes
                    } else {
                        currentState.selectedPreset.defaultMinutes
                    }
                    updateState {
                        copy(
                            activeSession = null,
                            remainingMs = mins * 60 * 1000L
                        )
                    }
                }
            }
            is DashboardIntent.StartSession -> {
                viewModelScope.launch {
                    val task = currentState.currentTask
                    val duration = if (currentState.selectedPreset == FocusPreset.CUSTOM) {
                        currentState.customMinutes
                    } else {
                        currentState.selectedPreset.defaultMinutes
                    }
                    val session = timerEngine.startSession(
                        preset = currentState.selectedPreset,
                        durationMinutes = duration,
                        taskId = task?.id,
                        taskTitle = task?.title
                    )
                    updateState {
                        copy(
                            activeSession = session,
                            remainingMs = duration * 60 * 1000L
                        )
                    }
                    startTicker()
                    sendEffect(DashboardEffect.NavigateTo(AppRoute.ActiveTimer))
                }
            }
            is DashboardIntent.NavigateToActiveTimer -> {
                sendEffect(DashboardEffect.NavigateTo(AppRoute.ActiveTimer))
            }
            is DashboardIntent.NavigateToRecovery -> {
                sendEffect(DashboardEffect.NavigateTo(AppRoute.FocusRecovery))
            }
            is DashboardIntent.NavigateToTasks -> {
                sendEffect(DashboardEffect.NavigateTo(AppRoute.TaskList))
            }
            is DashboardIntent.NavigateToBlocking -> {
                sendEffect(DashboardEffect.NavigateTo(AppRoute.AppBlocking))
            }
        }
    }
}
