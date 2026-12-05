package uz.toshmatov.focus.domain.repository

import kotlinx.coroutines.flow.Flow
import uz.toshmatov.focus.domain.model.TaskItem

interface TaskRepository {
    fun observeTasks(): Flow<List<TaskItem>>
    suspend fun getTaskById(id: String): TaskItem?
    suspend fun saveTask(task: TaskItem)
    suspend fun deleteTask(id: String)
    suspend fun toggleTaskCompletion(id: String)
    suspend fun incrementSessionCount(id: String)
    suspend fun clearAllTasks()
}
