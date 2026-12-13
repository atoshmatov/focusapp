package uz.toshmatov.focus.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import uz.toshmatov.focus.domain.model.CalendarDay
import uz.toshmatov.focus.domain.model.FocusSession
import uz.toshmatov.focus.domain.model.HabitCompletion
import uz.toshmatov.focus.domain.model.HabitItem
import uz.toshmatov.focus.domain.model.MonthCalendar
import uz.toshmatov.focus.domain.model.PeriodSummary
import uz.toshmatov.focus.domain.model.SessionPhase
import uz.toshmatov.focus.domain.model.SessionStatus
import uz.toshmatov.focus.domain.repository.HabitRepository
import uz.toshmatov.focus.domain.repository.SessionRepository
import uz.toshmatov.focus.platform.PlatformClock

/** Builds the habit calendar / heat map and the week + month totals from sessions and habit completions. */
class CalendarStatsUseCase(
    private val sessionRepository: SessionRepository,
    private val habitRepository: HabitRepository,
    private val clock: PlatformClock,
    private val timeZone: () -> TimeZone = { TimeZone.currentSystemDefault() }
) {
    /** [monthOffset] 0 = the current month, -1 = the previous one, and so on. */
    fun observeMonth(monthOffset: Int): Flow<MonthCalendar> = combine(
        sessionRepository.observeSessionHistory(),
        habitRepository.observeCompletions(),
        habitRepository.observeHabits()
    ) { sessions, completions, habits ->
        val tz = timeZone()
        val nowUtc = clock.currentTimeUtcMillis()
        val today = Instant.fromEpochMilliseconds(nowUtc).toLocalDateTime(tz).date
        val target = LocalDate(today.year, today.month, 1).plus(monthOffset, DateTimeUnit.MONTH)
        CalendarBuilder.build(target.year, target.month.ordinal + 1, sessions, completions, habits, nowUtc, tz)
    }
}

object CalendarBuilder {
    fun build(
        year: Int,
        month: Int,
        sessions: List<FocusSession>,
        completions: List<HabitCompletion>,
        habits: List<HabitItem>,
        nowUtc: Long,
        tz: TimeZone
    ): MonthCalendar {
        val today = Instant.fromEpochMilliseconds(nowUtc).toLocalDateTime(tz).date
        val first = LocalDate(year, month, 1)
        val daysInMonth = first.daysUntil(first.plus(1, DateTimeUnit.MONTH))

        // Sessions grouped by the local day they started on (so month edges follow the user's time zone).
        val finished = sessions.filter {
            it.phase == SessionPhase.FOCUS &&
                (it.status == SessionStatus.COMPLETED || it.status == SessionStatus.ENDED_EARLY)
        }
        val sessionsByDay = finished.groupBy { Instant.fromEpochMilliseconds(it.startedAtUtc).toLocalDateTime(tz).date }
        val habitById = habits.associateBy { it.id }
        val doneByDay = completions.groupBy({ it.date }, { it.habitId })

        fun day(date: LocalDate): CalendarDay {
            val daySessions = sessionsByDay[date].orEmpty()
            val doneHabits = doneByDay[date.toString()].orEmpty().distinct().mapNotNull { habitById[it] }
            return CalendarDay(
                date = date,
                completedHabitTitles = doneHabits.map { it.title },
                focusMinutes = daySessions.sumOf { (it.calculateElapsedMs(nowUtc) / 60_000L).toInt() },
                pomodoroCount = daySessions.count { it.status == SessionStatus.COMPLETED },
                intensity = if (habits.isEmpty()) 0f else (doneHabits.size.toFloat() / habits.size).coerceIn(0f, 1f),
                isToday = date == today,
                isFuture = date > today
            )
        }

        val monthDays = (0 until daysInMonth).map { day(first.plus(it, DateTimeUnit.DAY)) }
        val weekDays = (6 downTo 0).map { day(today.minus(DatePeriod(days = it))) }

        return MonthCalendar(
            year = year,
            month = month,
            leadingBlankDays = first.dayOfWeek.ordinal, // Monday = 0
            days = monthDays,
            isCurrentMonth = today.year == year && today.month.ordinal + 1 == month,
            monthSummary = summarize(monthDays),
            weekSummary = summarize(weekDays)
        )
    }

    private fun summarize(days: List<CalendarDay>): PeriodSummary {
        val elapsed = days.filterNot { it.isFuture }
        if (elapsed.isEmpty()) return PeriodSummary()
        val total = elapsed.sumOf { it.focusMinutes }
        var best = 0
        var run = 0
        for (d in elapsed) {
            run = if (d.focusMinutes > 0 || d.completedHabitTitles.isNotEmpty()) run + 1 else 0
            if (run > best) best = run
        }
        return PeriodSummary(total, best, total / elapsed.size)
    }
}
