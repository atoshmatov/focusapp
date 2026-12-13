package uz.toshmatov.focus.feature.dashboard.mvi

import uz.toshmatov.focus.core.mvi.UiIntent
import uz.toshmatov.focus.domain.model.FocusPreset
import uz.toshmatov.focus.domain.model.HabitItem
import uz.toshmatov.focus.domain.model.HabitType
import uz.toshmatov.focus.domain.model.TaskItem

sealed interface DashboardIntent : UiIntent {
    data class SelectPreset(val preset: FocusPreset) : DashboardIntent
    data class SetCustomDuration(val minutes: Int) : DashboardIntent
    data object OpenCustomTimeSheet : DashboardIntent
    data object CloseCustomTimeSheet : DashboardIntent
    data object OpenTaskSelectionSheet : DashboardIntent
    data object CloseTaskSelectionSheet : DashboardIntent
    data object OpenAddHabitSheet : DashboardIntent
    data object CloseAddHabitSheet : DashboardIntent
    data class CreateCustomHabit(
        val title: String,
        val type: HabitType,
        val durationMinutes: Int,
        val scheduledTime: String,
        val iconType: String,
        val startNow: Boolean = false
    ) : DashboardIntent
    data class OpenEditHabitSheet(val habitId: String) : DashboardIntent
    /** Only opens the confirmation dialog; nothing is deleted yet. */
    data class RequestDeleteHabit(val habitId: String) : DashboardIntent
    data object ConfirmDeleteHabit : DashboardIntent
    data object DismissDeleteHabit : DashboardIntent
    data class SelectTask(val task: TaskItem) : DashboardIntent
    data object ClearSelectedTask : DashboardIntent
    data class ToggleTaskCompleted(val taskId: String) : DashboardIntent
    data class StartHabitFocus(val habit: HabitItem) : DashboardIntent
    data class ToggleHabitDone(val habitId: String) : DashboardIntent
    data object StartSession : DashboardIntent
    data object ToggleTimer : DashboardIntent // Inline start / pause / resume directly on dashboard
    data object ResetTimer : DashboardIntent
    data object CompleteSession : DashboardIntent
    data object NavigateToActiveTimer : DashboardIntent
    data object NavigateToRecovery : DashboardIntent
    data object NavigateToTasks : DashboardIntent
    data object NavigateToBlocking : DashboardIntent
    data object DismissCelebration : DashboardIntent
}
