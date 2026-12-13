package uz.toshmatov.focus.feature.mahalla

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import uz.toshmatov.focus.core.mvi.MviViewModel
import uz.toshmatov.focus.domain.repository.HabitRepository
import uz.toshmatov.focus.domain.repository.PreferencesRepository
import uz.toshmatov.focus.domain.repository.SessionRepository
import uz.toshmatov.focus.domain.usecase.StreakShield
import uz.toshmatov.focus.domain.usecase.focusDaysOf
import uz.toshmatov.focus.platform.PlatformClock
import uz.toshmatov.focus.platform.PlatformKeyValueStorage

class MahallaViewModel(
    sessionRepository: SessionRepository,
    habitRepository: HabitRepository,
    preferencesRepository: PreferencesRepository,
    private val clock: PlatformClock,
    private val storage: PlatformKeyValueStorage,
    private val zone: TimeZone = TimeZone.currentSystemDefault()
) : MviViewModel<MahallaUiState, MahallaIntent, MahallaEffect>(MahallaUiState()) {

    init {
        viewModelScope.launch {
            combine(
                sessionRepository.observeSessionHistory(),
                habitRepository.observeCompletions(),
                preferencesRepository.observePreferences()
            ) { history, completions, prefs ->
                val buildings = buildMahalla(history)
                val trees = buildTrees(completions)
                val today = Instant.fromEpochMilliseconds(clock.currentTimeUtcMillis()).toLocalDateTime(zone).date
                val decay = mahallaDecay(history, today, zone, enabled = prefs.mahallaDecayEnabled, shieldDays = StreakShield.compute(focusDaysOf(history, clock.currentTimeUtcMillis(), zone), today).trailingShieldDays)
                MahallaUiState(
                    buildings, trees, layoutMahalla(buildings, trees), currentHabitStreak(trees, today),
                    decay = decay, justRevived = revivedSinceLastVisit(decay)
                )
            }.collect { next ->
                // A celebration already pending (not yet shown) must not be lost by the next emission.
                updateState { next.copy(justRevived = next.justRevived || currentState.justRevived) }
            }
        }
    }

    /**
     * The decay the user last saw is remembered; coming back to a fresh mahalla after a run-down one is the
     * moment to celebrate. Only visits to this screen count, so a decay the user never saw never celebrates.
     */
    private fun revivedSinceLastVisit(decay: DecayLevel): Boolean {
        val seen = storage.getString(KEY_SEEN_DECAY)?.let { name -> DecayLevel.entries.firstOrNull { it.name == name } }
        storage.putString(KEY_SEEN_DECAY, decay.name)
        return decay == DecayLevel.NONE && seen != null && seen != DecayLevel.NONE
    }

    override fun onIntent(intent: MahallaIntent) {
        when (intent) {
            MahallaIntent.RevivalShown -> updateState { copy(justRevived = false) }
        }
    }

    private companion object {
        const val KEY_SEEN_DECAY = "mahalla_seen_decay"
    }
}
