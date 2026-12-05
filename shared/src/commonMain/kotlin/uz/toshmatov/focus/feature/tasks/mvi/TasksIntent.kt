package uz.toshmatov.focus.feature.tasks.mvi

import uz.toshmatov.focus.core.mvi.UiIntent
import uz.toshmatov.focus.domain.model.TaskItem

sealed interface TasksIntent : UiIntent {
    data class SelectTask(val task: TaskItem) : TasksIntent
    data class ToggleTaskCompletion(val taskId: String) : TasksIntent
    data object OpenAddTaskSheet : TasksIntent
    data object CloseAddTaskSheet : TasksIntent
    data class UpdateNewTaskTitle(val title: String) : TasksIntent
    data class UpdateNewTaskDuration(val durationMinutes: Int) : TasksIntent
    data class UpdateNewTaskNote(val note: String) : TasksIntent
    data object SaveNewTask : TasksIntent
    data class RequestDeleteTask(val taskId: String) : TasksIntent
    data object ConfirmDeleteTask : TasksIntent
    data object DismissDeleteDialog : TasksIntent
}
