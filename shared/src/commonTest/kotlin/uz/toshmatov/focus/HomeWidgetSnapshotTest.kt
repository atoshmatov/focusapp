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

    @Test
    fun carriesIconToneProgressAndRollsTheWeek() {
        val week = (1..7).map { uz.toshmatov.focus.domain.widget.WidgetDay(dow = it, minutes = 10) }
        val s = HomeWidgetSnapshot.build(
            listOf(HabitItem(id = "1", title = "Water", iconType = "water", isCompletedToday = true), habit("2", false)),
            3, today, AppLanguage.EN, false,
            uz.toshmatov.focus.domain.widget.WidgetFocusInput(todayMinutes = 40, goalMinutes = 120, week = week, buildings = 2, lastFocusDate = today)
        )
        assertEquals("water", s.habits.last().icon)
        assertEquals("SKY", s.habits.last().tone)
        assertEquals("1 of 2 done", s.progressLabel)
        assertEquals("NONE", s.mahallaDecay)
        assertEquals(s, HomeWidgetSnapshot.fromJson(s.toJson()))
        // Two days later: today's minutes reset, the week shifts by two, a 2-day gap is still inside the grace.
        val later = s.forToday(LocalDate(2026, 12, 15))
        assertEquals(0, later.focusMinutesToday)
        assertEquals(7, later.week.size)
        assertEquals(listOf(0, 0), later.week.takeLast(2).map { it.minutes })
        assertEquals(2, later.week.last().dow) // 2026-12-15 is a Tuesday
        assertEquals("NONE", later.mahallaDecay)
        assertEquals("OVERGROWN", s.forToday(LocalDate(2026, 12, 25)).mahallaDecay)
    }
}
