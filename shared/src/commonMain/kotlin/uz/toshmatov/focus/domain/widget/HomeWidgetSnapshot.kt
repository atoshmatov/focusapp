package uz.toshmatov.focus.domain.widget

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import uz.toshmatov.focus.platform.createPlatformClock
import uz.toshmatov.focus.platform.createPlatformKeyValueStorage
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import uz.toshmatov.focus.core.design.icon.HabitIcons
import uz.toshmatov.focus.core.design.icon.HabitTone
import uz.toshmatov.focus.core.localization.AppLanguage
import uz.toshmatov.focus.core.localization.HomeWidgetStrings
import uz.toshmatov.focus.core.localization.getHomeWidgetStrings
import uz.toshmatov.focus.domain.model.HabitItem
import uz.toshmatov.focus.core.localization.WidgetExtraStrings
import uz.toshmatov.focus.feature.mahalla.DecayLevel
import uz.toshmatov.focus.feature.mahalla.decayLevelFor

/**
 * One habit row of the home-screen widget. [icon] is the resolved [HabitIcons] id and [tone] its [HabitTone] name,
 * so the widgets draw the same tonal badge as the app (empty in snapshots from older versions).
 */
@Serializable
data class WidgetHabit(val title: String, val done: Boolean, val id: String = "", val icon: String = "", val tone: String = "")

/** One day of the streak widget's mini week: [dow] 1 = Monday .. 7 = Sunday. */
@Serializable
data class WidgetDay(val dow: Int, val minutes: Int, val shielded: Boolean = false) {
    val focused: Boolean get() = minutes > 0
}

/** Focus-side inputs of [HomeWidgetSnapshot.build] (Focus, Mahalla and Streak widgets). */
data class WidgetFocusInput(
    val todayMinutes: Int = 0,
    val goalMinutes: Int = 0,
    val shields: Int = 0,
    /** Last 7 days, oldest first, today last. */
    val week: List<WidgetDay> = emptyList(),
    val buildings: Int = 0,
    val lastFocusDate: LocalDate? = null,
    val decayEnabled: Boolean = true,
    /** Shield-forgiven days since the last focus (soften the decay). */
    val shieldDays: Int = 0,
    /** Short weekday names, Monday first. */
    val weekdayLabels: List<String> = emptyList()
)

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
    val allDoneLabel: String = "",
    val todayLabel: String = "",
    /** `{done}` / `{total}` placeholders; filled with [progressLabel]. */
    val progressTemplate: String = "",
    val addHabitLabel: String = "",
    val focusMinutesToday: Int = 0,
    val dailyGoalMinutes: Int = 0,
    val shields: Int = 0,
    /** Last 7 local days, oldest first (today last). */
    val week: List<WidgetDay> = emptyList(),
    /** Short weekday names, Monday first. */
    val weekdayLabels: List<String> = emptyList(),
    val mahallaBuildings: Int = 0,
    val lastFocusDate: String? = null,
    val decayEnabled: Boolean = true,
    val shieldDays: Int = 0,
    /** [DecayLevel] name: "NONE", "FADED" or "OVERGROWN". */
    val mahallaDecay: String = DecayLevel.NONE.name,
    val extra: WidgetExtraStrings = WidgetExtraStrings()
) {
    /** "3 / 5 done" in the snapshot's language (empty for snapshots from older versions). */
    val progressLabel: String
        get() = progressTemplate.replace("{done}", done.toString()).replace("{total}", total.toString())

    /** The snapshot as it should look on [today]: a past day resets the ticks and drops a streak that already broke. */
    fun forToday(today: LocalDate): HomeWidgetSnapshot {
        val built = runCatching { LocalDate.parse(date) }.getOrNull() ?: return this
        if (built >= today) return this
        val yesterday = today.minus(DatePeriod(days = 1))
        val gap = built.daysUntil(today).coerceAtMost(7)
        val rolledWeek = if (week.isEmpty()) week else week.drop(gap) + (gap - 1 downTo 0).map { back ->
            WidgetDay(today.minus(DatePeriod(days = back)).dayOfWeek.isoDayNumber, 0)
        }
        return copy(
            date = today.toString(),
            done = 0,
            habits = habits.map { it.copy(done = false) },
            streakDays = if (built >= yesterday) streakDays else 0,
            focusMinutesToday = 0,
            week = rolledWeek,
            mahallaDecay = decayFor(lastFocusDate, today, decayEnabled, shieldDays).name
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
            strings: HomeWidgetStrings,
            focus: WidgetFocusInput = WidgetFocusInput()
        ): HomeWidgetSnapshot = HomeWidgetSnapshot(
            date = today.toString(),
            done = habits.count { it.isCompletedToday },
            total = habits.size,
            streakDays = streakDays,
            habits = habits.sortedBy { it.isCompletedToday }.take(MAX_LISTED).map {
                val icon = HabitIcons.resolve(it.iconType)
                WidgetHabit(it.title, it.isCompletedToday, it.id, icon = icon.id, tone = icon.tone.name)
            },
            title = strings.title,
            streakLabel = strings.streakDays(streakDays),
            emptyLabel = strings.noHabits,
            allDoneLabel = strings.allDone,
            todayLabel = strings.today,
            progressTemplate = strings.progressTemplate,
            addHabitLabel = strings.addHabit,
            focusMinutesToday = focus.todayMinutes,
            dailyGoalMinutes = focus.goalMinutes,
            shields = focus.shields,
            week = focus.week,
            weekdayLabels = focus.weekdayLabels,
            mahallaBuildings = focus.buildings,
            lastFocusDate = focus.lastFocusDate?.toString(),
            decayEnabled = focus.decayEnabled,
            shieldDays = focus.shieldDays,
            mahallaDecay = decayFor(focus.lastFocusDate?.toString(), today, focus.decayEnabled, focus.shieldDays).name,
            extra = strings.extra
        )

        private fun decayFor(lastFocus: String?, today: LocalDate, enabled: Boolean, shieldDays: Int): DecayLevel {
            if (!enabled) return DecayLevel.NONE
            val last = lastFocus?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            return decayLevelFor(last?.daysUntil(today)?.coerceAtLeast(0), shieldDays)
        }

        fun build(
            habits: List<HabitItem>,
            streakDays: Int,
            today: LocalDate,
            language: AppLanguage,
            uzbekNewAlphabet: Boolean,
            focus: WidgetFocusInput = WidgetFocusInput()
        ) = build(habits, streakDays, today, getHomeWidgetStrings(language, uzbekNewAlphabet), focus)
    }
}
