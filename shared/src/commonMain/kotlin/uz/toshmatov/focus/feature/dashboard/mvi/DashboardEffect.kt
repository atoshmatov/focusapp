package uz.toshmatov.focus.feature.dashboard.mvi

import uz.toshmatov.focus.core.navigation.AppRoute
import uz.toshmatov.focus.core.mvi.UiEffect

sealed interface DashboardEffect : UiEffect {
    data class NavigateTo(val route: AppRoute) : DashboardEffect
}
