package uz.toshmatov.focus.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.atStartOfDayIn
import kotlin.time.Instant
import uz.toshmatov.focus.domain.model.DailyFocusRecord
import uz.toshmatov.focus.domain.model.FocusStats
import uz.toshmatov.focus.domain.model.SessionStatus
import uz.toshmatov.focus.domain.repository.SessionRepository
import uz.toshmatov.focus.domain.repository.TaskRepository
import uz.toshmatov.focus.platform.PlatformClock

class StatsUseCase(
    private val sessionRepository: SessionRepository,
    private val taskRepository: TaskRepository,
    private val clock: PlatformClock
) {
    fun observeStats(): Flow<FocusStats> {
        return combine(
            sessionRepository.observeSessionHistory(),
            taskRepository.observeTasks()
        ) { sessions, tasks ->
            val nowUtc = clock.currentTimeUtcMillis()
            val oneDayMs = 24 * 60 * 60 * 1000L
            val sevenDaysAgoMs = nowUtc - (7 * oneDayMs)
            val tz = TimeZone.currentSystemDefault()
            val localDate = { ms: Long -> Instant.fromEpochMilliseconds(ms).toLocalDateTime(tz).date }
            val today = localDate(nowUtc)
            val todayStartMs = today.atStartOfDayIn(tz).toEpochMilliseconds()

            val completedSessions = sessions.filter { it.status == SessionStatus.COMPLETED || it.status == SessionStatus.ENDED_EARLY }

            // Today's focus minutes
            val todaySessions = completedSessions.filter { it.startedAtUtc >= todayStartMs }
            val todayMinutes = todaySessions.sumOf { (it.calculateElapsedMs(nowUtc) / 60_000L).toInt() }

            // Weekly focus minutes
            val weeklySessions = completedSessions.filter { it.startedAtUtc >= sevenDaysAgoMs }
            val weeklyMinutes = weeklySessions.sumOf { (it.calculateElapsedMs(nowUtc) / 60_000L).toInt() }

            // Average session duration
            val avgDuration = if (completedSessions.isNotEmpty()) {
                (completedSessions.sumOf { it.calculateElapsedMs(nowUtc) / 60_000L } / completedSessions.size).toInt()
            } else 0

            // Task completion rate
            val taskRate = if (tasks.isNotEmpty()) {
                val completed = tasks.count { it.isCompleted }
                ((completed.toFloat() / tasks.size.toFloat()) * 100).toInt()
            } else 0

            // Generate 7-day bar chart distribution
            val weeklyHistory = (0..6).map { dayOffset ->
                val dayStart = todayStartMs - ((6 - dayOffset) * oneDayMs)
                val dayEnd = dayStart + oneDayMs
                val daySessions = completedSessions.filter { it.startedAtUtc in dayStart until dayEnd }
                val dayMinutes = daySessions.sumOf { (it.calculateElapsedMs(nowUtc) / 60_000L).toInt() }
                val date = today.minus(6 - dayOffset, DateTimeUnit.DAY)
                DailyFocusRecord(
                    dateIso = date.toString(),
                    dayOfWeek = date.dayOfWeek,
                    totalFocusMinutes = dayMinutes,
                    completedSessionsCount = daySessions.count { it.status == SessionStatus.COMPLETED }
                )
            }

            val focusDays = completedSessions
                .filter { it.calculateElapsedMs(nowUtc) >= 60_000L }
                .map { localDate(it.startedAtUtc) }
                .toSet()
            val energyToday = todaySessions
                .filter { it.energyAfter != null }
                .maxByOrNull { it.startedAtUtc }
                ?.energyAfter

            FocusStats(
                todayFocusMinutes = todayMinutes,
                weeklyFocusMinutes = weeklyMinutes,
                completedSessionsCount = completedSessions.count { it.status == SessionStatus.COMPLETED },
                taskCompletionRatePercent = taskRate,
                averageSessionMinutes = avgDuration,
                recentSessions = completedSessions.take(10),
                weeklyHistory = weeklyHistory,
                streakDays = StreakCalculator.currentStreak(focusDays, today),
                energyToday = energyToday
            )
        }
    }
}
