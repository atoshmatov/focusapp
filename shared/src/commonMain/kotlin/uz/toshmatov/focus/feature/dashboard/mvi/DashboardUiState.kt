package uz.toshmatov.focus.feature.dashboard.mvi

import uz.toshmatov.focus.core.mvi.UiState
import uz.toshmatov.focus.domain.model.AppBlockingConfig
import uz.toshmatov.focus.domain.model.EnergyLevel
import uz.toshmatov.focus.domain.model.FocusPreset
import uz.toshmatov.focus.domain.model.FocusSession
import uz.toshmatov.focus.domain.model.HabitItem
import uz.toshmatov.focus.domain.model.TaskItem
import uz.toshmatov.focus.domain.usecase.Celebration

data class DashboardUiState(
    val activeSession: FocusSession? = null,
    val selectedPreset: FocusPreset = FocusPreset.CLASSIC_POMODORO,
    val customMinutes: Int = 25,
    val remainingMs: Long = 25 * 60 * 1000L,
    val todayFocusMinutes: Int = 0,
    val dailyGoalMinutes: Int = 120,
    val hapticsEnabled: Boolean = true,
    val streakDays: Int = 0,
    val shieldCount: Int = 0,
    /** Congratulation currently on screen; already recorded as shown, so it never repeats. */
    val celebration: Celebration? = null,
    val energyToday: EnergyLevel? = null,
    val currentTask: TaskItem? = null,
    val allTasks: List<TaskItem> = emptyList(),
    val habits: List<HabitItem> = emptyList(),
    val blockingConfig: AppBlockingConfig = AppBlockingConfig(),
    val isCustomTimeSheetOpen: Boolean = false,
    val isTaskSelectionSheetOpen: Boolean = false,
    val isAddHabitSheetOpen: Boolean = false,
    /** Non-null while the habit sheet edits an existing habit instead of creating one. */
    val editingHabitId: String? = null,
    /** Habit awaiting delete confirmation; non-null shows the dialog. Lives in state so it survives rotation. */
    val habitToDeleteId: String? = null,
    val isLoading: Boolean = false
) : UiState
