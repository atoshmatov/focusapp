package uz.toshmatov.focus.domain.usecase

import kotlinx.coroutines.flow.Flow
import uz.toshmatov.focus.domain.model.TaskItem
import uz.toshmatov.focus.domain.repository.TaskRepository

class ManageTasksUseCase(
    private val taskRepository: TaskRepository
) {
    fun observeTasks(): Flow<List<TaskItem>> = taskRepository.observeTasks()

    suspend fun getTask(id: String): TaskItem? = taskRepository.getTaskById(id)

    suspend fun saveTask(task: TaskItem) = taskRepository.saveTask(task)

    suspend fun deleteTask(id: String) = taskRepository.deleteTask(id)

    suspend fun toggleTaskCompletion(id: String) = taskRepository.toggleTaskCompletion(id)

    suspend fun incrementSessionCount(id: String, focusedMinutes: Int = 0) =
        taskRepository.incrementSessionCount(id, focusedMinutes)

    suspend fun clearAllTasks() = taskRepository.clearAllTasks()
}
