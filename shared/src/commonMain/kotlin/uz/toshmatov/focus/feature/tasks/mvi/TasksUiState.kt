package uz.toshmatov.focus.feature.tasks.mvi

import uz.toshmatov.focus.core.mvi.UiState
import uz.toshmatov.focus.domain.model.ReminderRepeat
import uz.toshmatov.focus.domain.model.TaskItem

data class TasksUiState(
    val tasks: List<TaskItem> = emptyList(),
    val selectedTaskId: String? = null,
    val isAddingTaskSheetOpen: Boolean = false,
    val taskToDeleteId: String? = null,
    /** Non-null while the sheet edits an existing task instead of creating one. */
    val editingTaskId: String? = null,
    val newTaskTitle: String = "",
    val newTaskDuration: Int = 25,
    val newTaskNote: String = "",
    /** Reminder time "HH:mm"; null = no reminder. Picking a time is what turns the reminder on. */
    val newReminderTime: String? = null,
    /** Planned pomodoros for the task; 0 = not set. */
    val newTargetPomodoros: Int = 0,
    val newReminderRepeat: ReminderRepeat = ReminderRepeat.ONCE,
    val newReminderDays: List<Int> = listOf(1, 2, 3, 4, 5),
    val isLoading: Boolean = false
) : UiState {
    val newReminderEnabled: Boolean get() = newReminderTime != null
}
