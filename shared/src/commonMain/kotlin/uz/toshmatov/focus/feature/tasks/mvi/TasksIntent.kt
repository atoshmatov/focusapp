package uz.toshmatov.focus.feature.tasks.mvi

import uz.toshmatov.focus.core.mvi.UiIntent
import uz.toshmatov.focus.domain.model.ReminderRepeat
import uz.toshmatov.focus.domain.model.TaskItem

sealed interface TasksIntent : UiIntent {
    data class SelectTask(val task: TaskItem) : TasksIntent
    data class ToggleTaskCompletion(val taskId: String) : TasksIntent
    data object OpenAddTaskSheet : TasksIntent
    data class OpenEditTaskSheet(val taskId: String) : TasksIntent
    data object CloseAddTaskSheet : TasksIntent
    data class UpdateNewTaskTitle(val title: String) : TasksIntent
    data class UpdateNewTaskDuration(val durationMinutes: Int) : TasksIntent
    data class UpdateNewTaskNote(val note: String) : TasksIntent
    data object ClearReminder : TasksIntent
    data class SetTargetPomodoros(val count: Int) : TasksIntent
    data class StartPomodoro(val taskId: String) : TasksIntent
    data class SetReminderTime(val time: String) : TasksIntent
    data class SetReminderRepeat(val repeat: ReminderRepeat) : TasksIntent
    data class ToggleReminderDay(val isoDay: Int) : TasksIntent
    data object SaveNewTask : TasksIntent
    data class RequestDeleteTask(val taskId: String) : TasksIntent
    data object ConfirmDeleteTask : TasksIntent
    data object DismissDeleteDialog : TasksIntent
}
