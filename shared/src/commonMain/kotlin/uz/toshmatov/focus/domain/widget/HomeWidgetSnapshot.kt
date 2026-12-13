package uz.toshmatov.focus.domain.widget

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import uz.toshmatov.focus.platform.createPlatformClock
import uz.toshmatov.focus.platform.createPlatformKeyValueStorage
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import uz.toshmatov.focus.core.localization.AppLanguage
import uz.toshmatov.focus.core.localization.HomeWidgetStrings
import uz.toshmatov.focus.core.localization.getHomeWidgetStrings
import uz.toshmatov.focus.domain.model.HabitItem

/** One habit row of the home-screen widget. */
@Serializable
data class WidgetHabit(val title: String, val done: Boolean, val id: String = "")

/**
 * Everything the home-screen widgets (Android Glance, iOS WidgetKit) show, already localized, so the platform
 * widget code only draws it. [date] is the local day it was built for (ISO "yyyy-MM-dd"): a widget that is
 * redrawn later (new day, app not opened) calls [forToday] to avoid showing yesterday's ticks as today's.
 */
@Serializable
data class HomeWidgetSnapshot(
    val date: String,
    val done: Int,
    val total: Int,
    val streakDays: Int,
    val habits: List<WidgetHabit>,
    val title: String,
    val streakLabel: String,
    val emptyLabel: String,
    val allDoneLabel: String = ""
) {
    /** The snapshot as it should look on [today]: a past day resets the ticks and drops a streak that already broke. */
    fun forToday(today: LocalDate): HomeWidgetSnapshot {
        val built = runCatching { LocalDate.parse(date) }.getOrNull() ?: return this
        if (built >= today) return this
        val yesterday = today.minus(DatePeriod(days = 1))
        return copy(
            date = today.toString(),
            done = 0,
            habits = habits.map { it.copy(done = false) },
            streakDays = if (built >= yesterday) streakDays else 0
        )
    }

    /** Optimistic update after a tick from the widget itself: marks [habitId], recounts and keeps pending habits first. */
    fun withHabitDone(habitId: String, done: Boolean): HomeWidgetSnapshot {
        val target = habits.firstOrNull { it.id == habitId } ?: return this
        if (target.done == done) return this
        val updated = habits.map { if (it.id == habitId) it.copy(done = done) else it }.sortedBy { it.done }
        return copy(habits = updated, done = (this.done + if (done) 1 else -1).coerceIn(0, total))
    }

    fun toJson(): String = widgetJson.encodeToString(this)

    companion object {
        /** Habits shown in the list; the total counter still covers all of them. */
        const val MAX_LISTED = 8
        const val STORAGE_KEY = "uz.toshmatov.focus.home_widget"
        /** iOS: JSON array of habit ids ticked from the widget extension, waiting for the app to apply them. */
        const val PENDING_KEY = "uz.toshmatov.focus.home_widget_pending"
        /** UserDefaults suite shared between the iOS app and its widget extension (App Group id). */
        const val IOS_APP_GROUP = "group.uz.toshmatov.focus.FocusApp"

        private val widgetJson = Json { ignoreUnknownKeys = true; encodeDefaults = true }

        /** Reads the last published snapshot from the platform storage, adjusted to the current day. */
        fun loadForToday(): HomeWidgetSnapshot? {
            val today = Instant.fromEpochMilliseconds(createPlatformClock().currentTimeUtcMillis())
                .toLocalDateTime(TimeZone.currentSystemDefault()).date
            return fromJson(createPlatformKeyValueStorage().getString(STORAGE_KEY))?.forToday(today)
        }

        fun fromJson(json: String?): HomeWidgetSnapshot? =
            json?.takeIf { it.isNotBlank() }?.let { runCatching { widgetJson.decodeFromString<HomeWidgetSnapshot>(it) }.getOrNull() }

        /** Pending habits first, so the short list shows what is still left to do. */
        fun build(
            habits: List<HabitItem>,
            streakDays: Int,
            today: LocalDate,
            strings: HomeWidgetStrings
        ): HomeWidgetSnapshot = HomeWidgetSnapshot(
            date = today.toString(),
            done = habits.count { it.isCompletedToday },
            total = habits.size,
            streakDays = streakDays,
            habits = habits.sortedBy { it.isCompletedToday }.take(MAX_LISTED).map { WidgetHabit(it.title, it.isCompletedToday, it.id) },
            title = strings.title,
            streakLabel = strings.streakDays(streakDays),
            emptyLabel = strings.noHabits,
            allDoneLabel = strings.allDone
        )

        fun build(
            habits: List<HabitItem>,
            streakDays: Int,
            today: LocalDate,
            language: AppLanguage,
            uzbekNewAlphabet: Boolean
        ) = build(habits, streakDays, today, getHomeWidgetStrings(language, uzbekNewAlphabet))
    }
}
