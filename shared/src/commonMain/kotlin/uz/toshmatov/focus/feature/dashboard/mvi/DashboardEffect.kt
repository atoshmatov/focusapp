package uz.toshmatov.focus.feature.dashboard.mvi

import uz.toshmatov.focus.core.mvi.UiEffect

sealed interface DashboardEffect : UiEffect {
    data class NavigateTo(val route: String) : DashboardEffect
}
