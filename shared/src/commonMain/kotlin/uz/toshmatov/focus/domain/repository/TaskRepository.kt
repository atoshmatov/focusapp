package uz.toshmatov.focus.domain.repository

import kotlinx.coroutines.flow.Flow
import uz.toshmatov.focus.domain.model.TaskItem

interface TaskRepository {
    fun observeTasks(): Flow<List<TaskItem>>
    suspend fun getTaskById(id: String): TaskItem?
    suspend fun saveTask(task: TaskItem)
    suspend fun deleteTask(id: String)
    suspend fun toggleTaskCompletion(id: String)
    /** Counts one finished pomodoro for the task and adds its [focusedMinutes] to the task total. */
    suspend fun incrementSessionCount(id: String, focusedMinutes: Int = 0)
    suspend fun clearAllTasks()
    suspend fun getAllTasks(): List<TaskItem>
    /** Backup restore: the stored tasks become exactly [tasks]. */
    suspend fun replaceAll(tasks: List<TaskItem>)
}
