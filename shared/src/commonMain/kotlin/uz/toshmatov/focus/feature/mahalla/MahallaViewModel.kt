package uz.toshmatov.focus.feature.mahalla

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import uz.toshmatov.focus.core.mvi.MviViewModel
import uz.toshmatov.focus.domain.repository.HabitRepository
import uz.toshmatov.focus.domain.repository.SessionRepository

class MahallaViewModel(
    sessionRepository: SessionRepository,
    habitRepository: HabitRepository
) : MviViewModel<MahallaUiState, MahallaIntent, MahallaEffect>(MahallaUiState()) {

    init {
        viewModelScope.launch {
            combine(
                sessionRepository.observeSessionHistory(),
                habitRepository.observeCompletions()
            ) { history, completions ->
                val buildings = buildMahalla(history)
                val trees = buildTrees(completions)
                val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
                MahallaUiState(buildings, trees, layoutMahalla(buildings, trees), currentHabitStreak(trees, today))
            }.collect { next ->
                updateState { next }
            }
        }
    }

    override fun onIntent(intent: MahallaIntent) = Unit
}
