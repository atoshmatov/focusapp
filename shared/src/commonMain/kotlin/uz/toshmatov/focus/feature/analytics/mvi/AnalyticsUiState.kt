package uz.toshmatov.focus.feature.analytics.mvi

import uz.toshmatov.focus.core.mvi.UiState
import uz.toshmatov.focus.domain.model.FocusStats

data class AnalyticsUiState(
    val stats: FocusStats = FocusStats(),
    val isLoading: Boolean = false
) : UiState
