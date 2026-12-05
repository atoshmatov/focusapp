package uz.toshmatov.focus.feature.analytics

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import uz.toshmatov.focus.core.mvi.MviViewModel
import uz.toshmatov.focus.domain.usecase.StatsUseCase
import uz.toshmatov.focus.feature.analytics.mvi.AnalyticsEffect
import uz.toshmatov.focus.feature.analytics.mvi.AnalyticsIntent
import uz.toshmatov.focus.feature.analytics.mvi.AnalyticsUiState

class AnalyticsViewModel(
    private val statsUseCase: StatsUseCase
) : MviViewModel<AnalyticsUiState, AnalyticsIntent, AnalyticsEffect>(AnalyticsUiState()) {

    init {
        observeStats()
    }

    private fun observeStats() {
        viewModelScope.launch {
            statsUseCase.observeStats().collect { newStats ->
                updateState { copy(stats = newStats) }
            }
        }
    }

    override fun onIntent(intent: AnalyticsIntent) {
        when (intent) {
            is AnalyticsIntent.RefreshStats -> {
                observeStats()
            }
        }
    }
}
