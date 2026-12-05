package uz.toshmatov.focus

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import uz.toshmatov.focus.data.repository.TaskRepositoryImpl
import uz.toshmatov.focus.domain.model.TaskItem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TaskRepositoryTest {

    @Test
    fun testTaskLifecycle() = runTest {
        val repo = TaskRepositoryImpl()
        repo.clearAllTasks()

        val task = TaskItem(
            id = "test-task-1",
            title = "Implement Focus Recovery",
            durationMinutes = 45,
            isCompleted = false,
            createdAtUtc = 1_000_000L
        )

        // Save
        repo.saveTask(task)
        val loaded = repo.getTaskById("test-task-1")
        assertEquals("Implement Focus Recovery", loaded?.title)
        assertFalse(loaded?.isCompleted ?: true)

        // Toggle completion
        repo.toggleTaskCompletion("test-task-1")
        val completed = repo.getTaskById("test-task-1")
        assertTrue(completed?.isCompleted ?: false)

        // Increment session count
        repo.incrementSessionCount("test-task-1")
        val incremented = repo.getTaskById("test-task-1")
        assertEquals(1, incremented?.completedSessionsCount)

        // Delete
        repo.deleteTask("test-task-1")
        assertNull(repo.getTaskById("test-task-1"))
    }
}
