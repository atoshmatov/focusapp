package uz.toshmatov.focus.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import uz.toshmatov.focus.domain.model.TaskItem
import uz.toshmatov.focus.domain.repository.TaskRepository
import uz.toshmatov.focus.platform.PlatformKeyValueStorage
import uz.toshmatov.focus.platform.createPlatformKeyValueStorage

class TaskRepositoryImpl(
    private val storage: PlatformKeyValueStorage = createPlatformKeyValueStorage()
) : TaskRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val tasksState = MutableStateFlow<List<TaskItem>>(loadInitialTasks())

    private fun loadInitialTasks(): List<TaskItem> {
        return try {
            val savedJson = storage.getString(KEY_TASKS)
            if (!savedJson.isNullOrBlank()) {
                json.decodeFromString<List<TaskItem>>(savedJson)
            } else {
                createSampleTasks()
            }
        } catch (e: Exception) {
            createSampleTasks()
        }
    }

    private fun persist(tasks: List<TaskItem>) {
        tasksState.value = tasks
        try {
            storage.putString(KEY_TASKS, json.encodeToString(tasks))
        } catch (_: Exception) {}
    }

    override fun observeTasks(): Flow<List<TaskItem>> = tasksState.asStateFlow()

    override suspend fun getTaskById(id: String): TaskItem? {
        return tasksState.value.find { it.id == id }
    }

    override suspend fun saveTask(task: TaskItem) {
        val list = tasksState.value.toMutableList()
        val index = list.indexOfFirst { it.id == task.id }
        if (index >= 0) {
            list[index] = task
        } else {
            list.add(0, task)
        }
        persist(list)
    }

    override suspend fun deleteTask(id: String) {
        persist(tasksState.value.filterNot { it.id == id })
    }

    override suspend fun toggleTaskCompletion(id: String) {
        val updated = tasksState.value.map { task ->
            if (task.id == id) {
                task.copy(isCompleted = !task.isCompleted)
            } else task
        }
        persist(updated)
    }

    override suspend fun incrementSessionCount(id: String, focusedMinutes: Int) {
        val updated = tasksState.value.map { task ->
            if (task.id == id) {
                task.copy(
                    completedSessionsCount = task.completedSessionsCount + 1,
                    focusedMinutes = task.focusedMinutes + focusedMinutes.coerceAtLeast(0)
                )
            } else task
        }
        persist(updated)
    }

    override suspend fun clearAllTasks() {
        storage.remove(KEY_TASKS)
        tasksState.value = emptyList()
    }

    override suspend fun getAllTasks(): List<TaskItem> = tasksState.value

    override suspend fun replaceAll(tasks: List<TaskItem>) {
        persist(tasks)
    }

    private fun createSampleTasks(): List<TaskItem> {
        val now = 1732900000000L
        return listOf(
            TaskItem(
                id = "task-1",
                title = "Design Calm Architecture & Models",
                durationMinutes = 45,
                isCompleted = false,
                completedSessionsCount = 1,
                createdAtUtc = now - 3600_000L,
                note = "Establish Clean Architecture boundaries for Android and iOS"
            ),
            TaskItem(
                id = "task-2",
                title = "Write Focus Timer Engine Tests",
                durationMinutes = 25,
                isCompleted = false,
                completedSessionsCount = 0,
                createdAtUtc = now - 1800_000L,
                note = "Verify monotonic reconciliation and clock-jump safety"
            ),
            TaskItem(
                id = "task-3",
                title = "Review App Blocking Permissions Flow",
                durationMinutes = 30,
                isCompleted = true,
                completedSessionsCount = 2,
                createdAtUtc = now - 7200_000L,
                completedAtUtc = now - 3600_000L,
                note = "Check Google Play policy compliance"
            )
        )
    }

    companion object {
        private const val KEY_TASKS = "pref_tasks_data_v1"
    }
}
