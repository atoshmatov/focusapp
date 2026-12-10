package uz.toshmatov.focus.feature.mahalla

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import uz.toshmatov.focus.core.mvi.MviViewModel
import uz.toshmatov.focus.domain.repository.SessionRepository

class MahallaViewModel(
    sessionRepository: SessionRepository
) : MviViewModel<MahallaUiState, MahallaIntent, MahallaEffect>(MahallaUiState()) {

    init {
        viewModelScope.launch {
            sessionRepository.observeSessionHistory().collect { history ->
                updateState { copy(buildings = buildMahalla(history)) }
            }
        }
    }

    override fun onIntent(intent: MahallaIntent) = Unit
}
