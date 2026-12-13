package uz.toshmatov.focus.domain.usecase

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import uz.toshmatov.focus.domain.model.FocusSession
import uz.toshmatov.focus.domain.model.SessionStatus

/** A new shield is earned every time the streak reaches a multiple of this many days. */
const val SHIELD_EARN_EVERY_DAYS = 7

/** At most this many shields are kept; further ones are not banked. */
const val SHIELD_MAX = 2

/** Result of replaying the focus history. Never stored as the truth: it is derived, then cached in preferences. */
data class ShieldState(
    val streak: Int,
    /** Shields in the bank right now. */
    val shields: Int,
    /** Days a shield forgave (oldest first). */
    val spentDays: List<LocalDate>,
    /** Shielded days after the latest real focus day: they soften the mahalla decay. */
    val trailingShieldDays: Int,
    /** Today already has a real focus day (a milestone is only celebrated on the day it is reached). */
    val focusedToday: Boolean = false
) {
    companion object {
        val NONE = ShieldState(0, 0, emptyList(), 0)
    }
}

/**
 * Pure streak-with-shield rule (no clock, no storage: [today] is passed in).
 *
 * A missed day is forgiven when a shield is banked, the day before it was a real focus day and the day after it is a
 * real focus day or [today] (still open). Two missed days in a row always break the streak, shield or not.
 * A forgiven day keeps the streak alive but does not add to it. Shields are earned at 7, 14, 21... days, max [SHIELD_MAX].
 */
object StreakShield {
    private val oneDay = DatePeriod(days = 1)

    fun compute(focusDays: Set<LocalDate>, today: LocalDate): ShieldState {
        val real = focusDays.filter { it <= today }.toSet()
        if (real.isEmpty()) return ShieldState.NONE
        var streak = 0
        var shields = 0
        val spent = mutableListOf<LocalDate>()
        var day = real.min()
        while (day <= today) {
            when {
                day in real -> {
                    streak++
                    if (streak % SHIELD_EARN_EVERY_DAYS == 0) shields = minOf(SHIELD_MAX, shields + 1)
                }
                day == today -> Unit // today is still open: neither a miss nor a break
                else -> {
                    val next = day.plus(oneDay)
                    val canForgive = shields > 0 && day.minus(oneDay) in real && (next in real || next == today)
                    if (canForgive) {
                        shields--
                        spent += day
                    } else {
                        streak = 0
                    }
                }
            }
            day = day.plus(oneDay)
        }
        val lastReal = real.max()
        return ShieldState(streak, shields, spent, spent.count { it > lastReal }, today in real)
    }
}

/** Local days with at least one minute of finished focus (same rule the stats use). */
fun focusDaysOf(sessions: List<FocusSession>, nowUtcMs: Long, zone: TimeZone): Set<LocalDate> =
    sessions
        .filter { it.status == SessionStatus.COMPLETED || it.status == SessionStatus.ENDED_EARLY }
        .filter { it.calculateElapsedMs(nowUtcMs) >= 60_000L }
        .map { Instant.fromEpochMilliseconds(it.startedAtUtc).toLocalDateTime(zone).date }
        .toSet()
