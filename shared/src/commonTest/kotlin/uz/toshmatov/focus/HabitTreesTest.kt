package uz.toshmatov.focus

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import uz.toshmatov.focus.data.repository.HabitRepositoryImpl
import uz.toshmatov.focus.domain.model.HabitCompletion
import uz.toshmatov.focus.domain.model.HabitItem
import uz.toshmatov.focus.feature.mahalla.MahallaUiState
import uz.toshmatov.focus.feature.mahalla.buildTrees
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HabitTreesTest {
    private val day = 86_400_000L

    private fun habit(id: String, streak: Int = 0) = HabitItem(id = id, title = "H $id", streakDays = streak)

    @Test
    fun freshInstallStartsEmpty() = runTest {
        val repo = HabitRepositoryImpl(FakeKeyValueStorage(), FakePlatformClock())
        assertTrue(repo.getAllHabits().isEmpty())
    }

    @Test
    fun emptyCompletionsGiveNoTrees() {
        assertTrue(buildTrees(emptyList()).isEmpty())
        assertEquals(0, MahallaUiState().treeCount)
    }

    @Test
    fun treeCountIsUniqueHabitDatePairs() {
        val trees = buildTrees(
            listOf(
                HabitCompletion("a", "2026-12-01"),
                HabitCompletion("a", "2026-12-01"), // duplicate
                HabitCompletion("a", "2026-12-02"),
                HabitCompletion("b", "2026-12-01")
            )
        )
        assertEquals(3, trees.size)
        assertEquals(3, MahallaUiState(trees = trees).treeCount)
        assertEquals("2026-12-02", trees.first().date)
    }

    @Test
    fun markingTwiceSameDayAddsOneTree() = runTest {
        val repo = HabitRepositoryImpl(FakeKeyValueStorage(), FakePlatformClock())
        repo.saveHabit(habit("habit-1", streak = 5))
        repo.incrementHabitStreak("habit-1")
        repo.incrementHabitStreak("habit-1")
        assertEquals(1, buildTrees(repo.observeCompletions().first()).size)
        assertEquals(6, repo.getHabitById("habit-1")!!.streakDays) // streak 5 + exactly one
    }

    @Test
    fun uncheckRemovesTreeAndRecheckDoesNotDuplicate() = runTest {
        val repo = HabitRepositoryImpl(FakeKeyValueStorage(), FakePlatformClock())
        repo.saveHabit(habit("habit-4"))
        repo.toggleHabitCompleted("habit-4")
        assertEquals(1, repo.observeCompletions().first().size)
        repo.toggleHabitCompleted("habit-4")
        assertEquals(0, repo.observeCompletions().first().size)
        repo.toggleHabitCompleted("habit-4")
        assertEquals(1, repo.observeCompletions().first().size)
    }

    @Test
    fun newDayAllowsNewTreeAndClearsDoneFlag() = runTest {
        val storage = FakeKeyValueStorage()
        val clock = FakePlatformClock()
        val first = HabitRepositoryImpl(storage, clock)
        first.saveHabit(habit("habit-4"))
        first.toggleHabitCompleted("habit-4")
        clock.advanceTime(2 * day)
        val next = HabitRepositoryImpl(storage, clock) // app restart on a later day
        assertEquals(false, next.getHabitById("habit-4")!!.isCompletedToday)
        next.toggleHabitCompleted("habit-4")
        assertEquals(2, buildTrees(next.observeCompletions().first()).size)
    }

    @Test
    fun oldSavedHabitsWithoutLogStillLoad() = runTest {
        val storage = FakeKeyValueStorage()
        storage.putString(
            "uz.toshmatov.focus.habits",
            """[{"id":"x","title":"Old","type":"TODO","scheduledTime":"08:00","streakDays":2,"isCompletedToday":true}]"""
        )
        val repo = HabitRepositoryImpl(storage, FakePlatformClock())
        assertEquals(1, repo.observeHabits().first().size)
        assertEquals(1, repo.observeCompletions().first().size) // flagged habit keeps today's tree
    }
}
