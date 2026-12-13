package uz.toshmatov.focus.domain.widget

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.isoDayNumber
import uz.toshmatov.focus.core.localization.getStrings
import uz.toshmatov.focus.core.localization.weekdayShort
import uz.toshmatov.focus.domain.repository.SessionRepository
import uz.toshmatov.focus.feature.mahalla.buildMahalla
import uz.toshmatov.focus.feature.mahalla.lastFocusDate
import kotlinx.coroutines.launch
import kotlin.coroutines.coroutineContext
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import uz.toshmatov.focus.core.localization.AppLanguage
import uz.toshmatov.focus.data.repository.HabitRepositoryImpl
import uz.toshmatov.focus.domain.repository.HabitRepository
import uz.toshmatov.focus.domain.repository.PreferencesRepository
import uz.toshmatov.focus.domain.usecase.StatsUseCase
import uz.toshmatov.focus.platform.PlatformClock
import uz.toshmatov.focus.platform.createPlatformKeyValueStorage

/** Platform side of the widget: stores the snapshot where the widget can read it and asks the OS to redraw it. */
interface HomeWidgetSink {
    fun publish(snapshot: HomeWidgetSnapshot)

    /**
     * Habit ids ticked from the widget while the app could not be reached (iOS: the widget extension cannot write the
     * app's habit storage). Read once and cleared; the app applies them with [HomeWidgetPublisher.applyPending].
     */
    fun takePendingCompletions(): List<String> = emptyList()
}

/** Ticking a habit from the widget (Android Glance action) without needing the Compose UI or Koin to be alive. */
object HomeWidgetHabitActions {
    /** Repository of the running app UI (set by [HomeWidgetPublisher]); null when the widget runs on its own. */
    @kotlin.concurrent.Volatile
    internal var live: HabitRepository? = null

    /** Sets [habitId] done/undone and writes the optimistic result into the widget snapshot. */
    suspend fun setDone(habitId: String, done: Boolean) {
        val repository = live ?: HabitRepositoryImpl()
        val habit = repository.getHabitById(habitId)
        if (habit != null) {
            if (done && !habit.isCompletedToday) repository.incrementHabitStreak(habitId)
            if (!done && habit.isCompletedToday) repository.toggleHabitCompleted(habitId)
        }
        HomeWidgetSnapshot.loadForToday()?.withHabitDone(habitId, done)?.let {
            createPlatformKeyValueStorage().putString(HomeWidgetSnapshot.STORAGE_KEY, it.toJson())
        }
    }
}

/**
 * Pushes today's habits + streak to the home-screen widget whenever a habit, the focus streak or the language
 * changes, for as long as the app UI lives (same lifetime as ReminderCoordinator).
 */
class HomeWidgetPublisher(
    private val habitRepository: HabitRepository,
    private val statsUseCase: StatsUseCase,
    private val preferencesRepository: PreferencesRepository,
    private val clock: PlatformClock,
    private val sink: HomeWidgetSink,
    private val sessionRepository: SessionRepository? = null
) {
    /** Applies habits ticked from the widget while the app was closed (see [HomeWidgetSink.takePendingCompletions]). */
    suspend fun applyPending() {
        sink.takePendingCompletions().distinct().forEach { id ->
            val habit = habitRepository.getHabitById(id)
            if (habit != null && !habit.isCompletedToday) habitRepository.incrementHabitStreak(id)
        }
    }

    fun start(scope: CoroutineScope): Job = scope.launch {
        HomeWidgetHabitActions.live = habitRepository
        coroutineContext[Job]?.invokeOnCompletion { if (HomeWidgetHabitActions.live === habitRepository) HomeWidgetHabitActions.live = null }
        applyPending()
        combine(
            habitRepository.observeHabits(),
            statsUseCase.observeStats(),
            preferencesRepository.observePreferences(),
            sessionRepository?.observeSessionHistory() ?: flowOf(emptyList())
        ) { habits, stats, prefs, sessions ->
            val zone = TimeZone.currentSystemDefault()
            val today = Instant.fromEpochMilliseconds(clock.currentTimeUtcMillis()).toLocalDateTime(zone).date
            val language = AppLanguage.entries.firstOrNull { it.code == prefs.languageCode } ?: AppLanguage.UZ
            val strings = getStrings(language, prefs.uzbekNewAlphabet)
            val focus = WidgetFocusInput(
                todayMinutes = stats.todayFocusMinutes,
                goalMinutes = prefs.dailyGoalMinutes,
                shields = stats.shield.shields,
                week = stats.weeklyHistory.takeLast(7).map { day ->
                    WidgetDay(day.dayOfWeek.isoDayNumber, day.totalFocusMinutes, shielded = day.dateIso in stats.shield.spentDays.map { it.toString() })
                },
                buildings = buildMahalla(sessions).count { it.isComplete },
                lastFocusDate = lastFocusDate(sessions, zone),
                decayEnabled = prefs.mahallaDecayEnabled,
                shieldDays = stats.shield.trailingShieldDays,
                weekdayLabels = DayOfWeek.entries.map { strings.weekdayShort(it) }
            )
            HomeWidgetSnapshot.build(habits, stats.streakDays, today, language, prefs.uzbekNewAlphabet, focus)
        }.distinctUntilChanged().collect { sink.publish(it) }
    }
}
