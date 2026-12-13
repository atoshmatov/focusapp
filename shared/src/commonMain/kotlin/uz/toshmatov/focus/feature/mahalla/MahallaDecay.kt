package uz.toshmatov.focus.feature.mahalla

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import uz.toshmatov.focus.domain.model.FocusSession
import uz.toshmatov.focus.domain.model.SessionPhase
import uz.toshmatov.focus.domain.model.SessionStatus

/**
 * How neglected the mahalla looks. Never stored: it is derived from the last finished focus session, so one
 * pomodoro always brings everything back. A building is never removed, only drawn run-down.
 */
enum class DecayLevel(
    /** 0 = fresh .. 1 = fully run-down; drives colours and the weeds. */
    val severity: Float
) {
    NONE(0f),
    /** Buildings dim, lamps go out, trees yellow. */
    FADED(0.5f),
    /** Grass takes over, dust and locusts. */
    OVERGROWN(1f)
}

/** 0..[GRACE_DAYS] days without a finished focus: nothing changes. */
const val DECAY_GRACE_DAYS = 2
const val DECAY_FADED_FROM_DAYS = 3
const val DECAY_OVERGROWN_FROM_DAYS = 6

/**
 * Pure rule. [daysSinceLastFocus] null = no finished focus session ever (nothing was built, so nothing decays).
 * [shieldDays] is the future streak-shield hook: each shielded day is taken off the count (no shield exists yet: 0).
 */
fun decayLevelFor(daysSinceLastFocus: Int?, shieldDays: Int = 0): DecayLevel {
    if (daysSinceLastFocus == null) return DecayLevel.NONE
    val days = (daysSinceLastFocus - shieldDays.coerceAtLeast(0)).coerceAtLeast(0)
    return when {
        days >= DECAY_OVERGROWN_FROM_DAYS -> DecayLevel.OVERGROWN
        days >= DECAY_FADED_FROM_DAYS -> DecayLevel.FADED
        else -> DecayLevel.NONE
    }
}

/** Day of the latest finished (completed) focus session, in [zone]; null when there is none. */
fun lastFocusDate(sessions: List<FocusSession>, zone: TimeZone): LocalDate? =
    sessions
        .filter { it.phase == SessionPhase.FOCUS && it.status == SessionStatus.COMPLETED }
        .maxOfOrNull { it.endedAtUtc ?: it.startedAtUtc }
        ?.let { Instant.fromEpochMilliseconds(it).toLocalDateTime(zone).date }

/** Whole calendar days from the last finished focus to [today] (never negative); null = never focused. */
fun daysSinceLastFocus(sessions: List<FocusSession>, today: LocalDate, zone: TimeZone): Int? =
    lastFocusDate(sessions, zone)?.let { it.daysUntil(today).coerceAtLeast(0) }

/** Decay straight from the session history, honouring the Settings switch (off = never shown). */
fun mahallaDecay(
    sessions: List<FocusSession>,
    today: LocalDate,
    zone: TimeZone,
    enabled: Boolean = true,
    shieldDays: Int = 0
): DecayLevel =
    if (!enabled) DecayLevel.NONE else decayLevelFor(daysSinceLastFocus(sessions, today, zone), shieldDays)

