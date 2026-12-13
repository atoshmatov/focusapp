package uz.toshmatov.focus

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import uz.toshmatov.focus.core.localization.AppLanguage
import uz.toshmatov.focus.core.localization.getNotificationUiStrings
import uz.toshmatov.focus.domain.model.FocusSession
import uz.toshmatov.focus.domain.model.HabitCompletion
import uz.toshmatov.focus.domain.model.HabitItem
import uz.toshmatov.focus.domain.model.ReminderRepeat
import uz.toshmatov.focus.domain.model.SessionStatus
import uz.toshmatov.focus.domain.model.TaskItem
import uz.toshmatov.focus.feature.notifications.inbox.InboxGroup
import uz.toshmatov.focus.feature.notifications.inbox.InboxKind
import uz.toshmatov.focus.feature.notifications.inbox.InboxState
import uz.toshmatov.focus.feature.notifications.inbox.NotificationFeed
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NotificationFeedTest {
    private val utc = TimeZone.UTC
    private fun at(d: Int, h: Int, mi: Int) = LocalDateTime(2026, 12, d, h, mi).toInstant(utc).toEpochMilliseconds()
    private val now = at(10, 12, 0)
    private val strings = getNotificationUiStrings(AppLanguage.EN)

    private val habit = HabitItem(id = "h1", title = "Read", scheduledTime = "09:00", iconType = "book")
    private val laterHabit = HabitItem(id = "h2", title = "Run", scheduledTime = "18:00")

    private fun build(state: InboxState = InboxState(), completions: List<HabitCompletion> = emptyList()) =
        NotificationFeed.build(
            habits = listOf(habit, laterHabit),
            completions = completions,
            tasks = listOf(
                TaskItem(id = "t1", title = "Report", createdAtUtc = at(1, 0, 0), reminderTime = "10:30", reminderRepeat = ReminderRepeat.DAILY)
            ),
            sessions = listOf(
                FocusSession(id = "s1", taskTitleSnapshot = "Report", status = SessionStatus.COMPLETED, endedAtUtc = at(9, 20, 0))
            ),
            state = state,
            strings = strings,
            nowUtc = now,
            zone = utc
        )

    @Test
    fun onlyPastOccurrencesNewestFirst() {
        val feed = build()
        assertTrue(feed.none { it.id.startsWith("habit:h2") }, "18:00 is still ahead")
        assertEquals(feed.sortedByDescending { it.atUtc }, feed)
        assertEquals(InboxKind.TASK_REMINDER, feed.first().kind) // 10:30 today beats 09:00
        assertTrue(feed.any { it.kind == InboxKind.SESSION_DONE })
        assertEquals("book", feed.first { it.kind == InboxKind.HABIT_REMINDER }.iconId)
    }

    @Test
    fun yesterdayHabitOnlyWhenHabitExisted() {
        assertFalse(build().any { it.id == "habit:h1:2026-12-09" })
        val withHistory = build(completions = listOf(HabitCompletion("h1", "2026-12-08")))
        assertTrue(withHistory.any { it.id == "habit:h1:2026-12-09" })
    }

    @Test
    fun readAndDismissedState() {
        val all = build()
        val dismissed = all.first().id
        val feed = build(InboxState(dismissedIds = setOf(dismissed), readBeforeUtc = at(10, 0, 0)))
        assertTrue(feed.none { it.id == dismissed })
        assertTrue(feed.filter { it.atUtc <= at(10, 0, 0) }.all { it.isRead })
        assertTrue(feed.filter { it.atUtc > at(10, 0, 0) }.none { it.isRead })
    }

    @Test
    fun groups() {
        assertEquals(InboxGroup.TODAY, NotificationFeed.groupOf(at(10, 1, 0), now, utc))
        assertEquals(InboxGroup.YESTERDAY, NotificationFeed.groupOf(at(9, 23, 0), now, utc))
        assertEquals(InboxGroup.EARLIER, NotificationFeed.groupOf(at(7, 9, 0), now, utc))
    }

    @Test
    fun russianRelativePlurals() {
        val ru = getNotificationUiStrings(AppLanguage.RU)
        assertEquals("1 минуту назад", ru.relative(60_000L, AppLanguage.RU))
        assertEquals("3 часа назад", ru.relative(3 * 3_600_000L, AppLanguage.RU))
        assertEquals("5 дней назад", ru.relative(5 * 86_400_000L, AppLanguage.RU))
    }
}
