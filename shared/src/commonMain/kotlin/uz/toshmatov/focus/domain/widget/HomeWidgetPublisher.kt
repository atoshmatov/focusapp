package uz.toshmatov.focus.domain.widget

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import uz.toshmatov.focus.core.localization.AppLanguage
import uz.toshmatov.focus.domain.repository.HabitRepository
import uz.toshmatov.focus.domain.repository.PreferencesRepository
import uz.toshmatov.focus.domain.usecase.StatsUseCase
import uz.toshmatov.focus.platform.PlatformClock

/** Platform side of the widget: stores the snapshot where the widget can read it and asks the OS to redraw it. */
interface HomeWidgetSink {
    fun publish(snapshot: HomeWidgetSnapshot)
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
    private val sink: HomeWidgetSink
) {
    fun start(scope: CoroutineScope): Job = scope.launch {
        combine(
            habitRepository.observeHabits(),
            statsUseCase.observeStats(),
            preferencesRepository.observePreferences()
        ) { habits, stats, prefs ->
            val today = Instant.fromEpochMilliseconds(clock.currentTimeUtcMillis())
                .toLocalDateTime(TimeZone.currentSystemDefault()).date
            val language = AppLanguage.entries.firstOrNull { it.code == prefs.languageCode } ?: AppLanguage.UZ
            HomeWidgetSnapshot.build(habits, stats.streakDays, today, language, prefs.uzbekNewAlphabet)
        }.distinctUntilChanged().collect { sink.publish(it) }
    }
}
