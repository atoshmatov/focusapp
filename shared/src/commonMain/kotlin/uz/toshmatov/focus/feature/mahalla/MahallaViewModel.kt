package uz.toshmatov.focus.feature.mahalla

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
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
                buildMahalla(history) to buildTrees(completions)
            }.collect { (buildings, trees) ->
                updateState { copy(buildings = buildings, trees = trees) }
            }
        }
    }

    override fun onIntent(intent: MahallaIntent) = Unit
}
