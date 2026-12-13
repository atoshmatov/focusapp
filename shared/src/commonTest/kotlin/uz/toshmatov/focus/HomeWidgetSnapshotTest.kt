package uz.toshmatov.focus

import kotlinx.datetime.LocalDate
import uz.toshmatov.focus.core.localization.AppLanguage
import uz.toshmatov.focus.domain.model.HabitItem
import uz.toshmatov.focus.domain.widget.HomeWidgetSnapshot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class HomeWidgetSnapshotTest {
    private val today = LocalDate(2026, 12, 13)
    private fun habit(id: String, done: Boolean) = HabitItem(id = id, title = "H$id", isCompletedToday = done)

    @Test
    fun countsDoneAndTotal_listsPendingFirst_capsList() {
        val habits = listOf(habit("1", true), habit("2", false), habit("3", true), habit("4", false), habit("5", false), habit("6", true))
        val s = HomeWidgetSnapshot.build(habits, 7, today, AppLanguage.EN, false)
        assertEquals(3, s.done)
        assertEquals(6, s.total)
        assertEquals(6, s.habits.size)
        assertEquals(listOf(false, false, false, true, true, true), s.habits.map { it.done })
        assertEquals("7-day streak", s.streakLabel)
    }

    @Test
    fun jsonRoundTrip() {
        val s = HomeWidgetSnapshot.build(listOf(habit("1", true)), 2, today, AppLanguage.RU, false)
        assertEquals(s, HomeWidgetSnapshot.fromJson(s.toJson()))
        assertNull(HomeWidgetSnapshot.fromJson(null))
        assertNull(HomeWidgetSnapshot.fromJson("{broken"))
    }

    @Test
    fun forToday_resetsTicksOnNewDay_andDropsBrokenStreak() {
        val s = HomeWidgetSnapshot.build(listOf(habit("1", true)), 5, today, AppLanguage.EN, false)
        assertEquals(s, s.forToday(today))
        val tomorrow = s.forToday(LocalDate(2026, 12, 14))
        assertEquals(0, tomorrow.done)
        assertFalse(tomorrow.habits.single().done)
        assertEquals(5, tomorrow.streakDays)
        assertEquals(0, s.forToday(LocalDate(2026, 12, 20)).streakDays)
        assertNotNull(tomorrow.title)
    }

    @Test
    fun withHabitDone_updatesCounterAndKeepsPendingFirst() {
        val s = HomeWidgetSnapshot.build(listOf(habit("1", false), habit("2", false), habit("3", true)), 1, today, AppLanguage.EN, false)
        val ticked = s.withHabitDone("1", true)
        assertEquals(2, ticked.done)
        assertEquals(listOf("2", "1", "3"), ticked.habits.map { it.id })
        assertEquals(s, s.withHabitDone("3", true))
        assertEquals(s, s.withHabitDone("missing", true))
        assertEquals(1, ticked.withHabitDone("1", false).done)
    }
}
