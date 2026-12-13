package uz.toshmatov.focus.feature.focus.mvi

import uz.toshmatov.focus.core.navigation.AppRoute
import uz.toshmatov.focus.core.mvi.UiEffect

sealed interface ActiveTimerEffect : UiEffect {
    data class NavigateTo(val route: AppRoute) : ActiveTimerEffect
}
