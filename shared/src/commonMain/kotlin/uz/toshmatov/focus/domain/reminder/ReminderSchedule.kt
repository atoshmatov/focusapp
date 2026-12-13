package uz.toshmatov.focus.domain.reminder

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.Serializable
import uz.toshmatov.focus.domain.model.ReminderRepeat
import kotlin.time.Instant

enum class ReminderKind(val prefix: String) {
    TASK("task"),
    HABIT("habit"),
    /** The smart daily nudge ([planSmartReminders]); one one-shot reminder per planned day. */
    SMART("smart");

    /** Alarm/notification key. The prefix keeps task and habit ids in separate namespaces. */
    fun keyFor(id: String): String = "$prefix:$id"
}

/**
 * A timed reminder, platform independent. Everything the platform needs to show it (and to re-arm it after a
 * reboot or after it fired) is inside, so no app state / DI is required at fire time.
 */
@Serializable
data class ReminderSpec(
    val key: String,
    val kind: ReminderKind,
    val refId: String,
    val title: String,
    val body: String,
    val channelName: String,
    val channelDescription: String,
    /** "HH:mm" */
    val time: String,
    val repeat: ReminderRepeat,
    /** ISO weekdays 1..7 (WEEKLY only). */
    val days: List<Int> = emptyList(),
    /** Exact instant for ONCE. */
    val onceAtUtc: Long? = null,
    /**
     * The reminder must not fire before this instant (null = no limit). A daily habit already done today gets the
     * start of tomorrow here, so today's occurrence is skipped and tomorrow's still fires.
     */
    val notBeforeUtc: Long? = null
)

fun parseTime(time: String): Pair<Int, Int>? {
    val parts = time.split(":")
    if (parts.size != 2) return null
    val h = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    if (h !in 0..23 || m !in 0..59) return null
    return h to m
}

/** The next instant strictly after [nowUtc] this reminder should fire, or null if it never fires again. */
fun nextReminderTriggerUtc(spec: ReminderSpec, nowUtc: Long, zone: TimeZone = TimeZone.currentSystemDefault()): Long? =
    nextReminderTriggerUtc(spec.time, spec.repeat, spec.days, spec.onceAtUtc, spec.notBeforeUtc?.let { maxOf(nowUtc, it - 1) } ?: nowUtc, zone)

fun nextReminderTriggerUtc(
    time: String,
    repeat: ReminderRepeat,
    days: List<Int>,
    onceAtUtc: Long?,
    nowUtc: Long,
    zone: TimeZone = TimeZone.currentSystemDefault()
): Long? {
    if (repeat == ReminderRepeat.ONCE) return onceAtUtc?.takeIf { it > nowUtc }
    val (h, m) = parseTime(time) ?: return null
    val allowed = if (repeat == ReminderRepeat.WEEKLY) days.filter { it in 1..7 }.toSet() else (1..7).toSet()
    if (allowed.isEmpty()) return null
    val today = Instant.fromEpochMilliseconds(nowUtc).toLocalDateTime(zone).date
    // Looking 8 days ahead always covers "same weekday next week".
    for (offset in 0..7) {
        val date = today.plus(DatePeriod(days = offset))
        if (date.dayOfWeek.ordinal + 1 !in allowed) continue
        val at = LocalDateTime(date.year, date.month.ordinal + 1, date.day, h, m).toInstant(zone).toEpochMilliseconds()
        if (at > nowUtc) return at
    }
    return null
}

/** For a ONCE reminder: the next occurrence of [time] (today if still ahead, otherwise tomorrow). */
fun nextOccurrenceOfTime(time: String, nowUtc: Long, zone: TimeZone = TimeZone.currentSystemDefault()): Long? =
    nextReminderTriggerUtc(time, ReminderRepeat.DAILY, emptyList(), null, nowUtc, zone)

