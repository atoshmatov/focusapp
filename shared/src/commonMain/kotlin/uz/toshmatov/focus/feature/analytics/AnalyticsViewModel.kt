package uz.toshmatov.focus.feature.analytics

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import uz.toshmatov.focus.core.mvi.MviViewModel
import uz.toshmatov.focus.domain.usecase.CalendarStatsUseCase
import uz.toshmatov.focus.domain.usecase.StatsUseCase
import uz.toshmatov.focus.feature.analytics.mvi.AnalyticsEffect
import uz.toshmatov.focus.feature.analytics.mvi.AnalyticsIntent
import uz.toshmatov.focus.feature.analytics.mvi.AnalyticsUiState

class AnalyticsViewModel(
    private val statsUseCase: StatsUseCase,
    private val calendarStatsUseCase: CalendarStatsUseCase
) : MviViewModel<AnalyticsUiState, AnalyticsIntent, AnalyticsEffect>(AnalyticsUiState()) {

    private val monthOffset = MutableStateFlow(0)

    init {
        observeStats()
        observeCalendar()
    }

    private fun observeStats() {
        viewModelScope.launch {
            statsUseCase.observeStats().collect { newStats ->
                updateState { copy(stats = newStats) }
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeCalendar() {
        viewModelScope.launch {
            monthOffset
                .flatMapLatest { calendarStatsUseCase.observeMonth(it) }
                .collect { month -> updateState { copy(calendar = month) } }
        }
    }

    private fun changeMonth(offset: Int) {
        if (offset > 0 || offset == monthOffset.value) return
        monthOffset.value = offset
        updateState { copy(monthOffset = offset, selectedDay = null) }
    }

    override fun onIntent(intent: AnalyticsIntent) {
        when (intent) {
            is AnalyticsIntent.RefreshStats -> {
                observeStats()
            }
            AnalyticsIntent.PreviousMonth -> changeMonth(monthOffset.value - 1)
            AnalyticsIntent.NextMonth -> changeMonth(monthOffset.value + 1)
            is AnalyticsIntent.SelectDay -> updateState { copy(selectedDay = intent.date) }
            AnalyticsIntent.DismissDay -> updateState { copy(selectedDay = null) }
        }
    }
}
