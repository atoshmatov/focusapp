package uz.toshmatov.focus.feature.analytics.mvi

import uz.toshmatov.focus.core.mvi.UiIntent

sealed interface AnalyticsIntent : UiIntent {
    data object RefreshStats : AnalyticsIntent
}
