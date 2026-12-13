package uz.toshmatov.focus.feature.analytics.mvi

import kotlinx.datetime.LocalDate
import uz.toshmatov.focus.core.mvi.UiIntent

sealed interface AnalyticsIntent : UiIntent {
    data object RefreshStats : AnalyticsIntent
    data object PreviousMonth : AnalyticsIntent
    data object NextMonth : AnalyticsIntent
    data class SelectDay(val date: LocalDate) : AnalyticsIntent
    data object DismissDay : AnalyticsIntent
}
