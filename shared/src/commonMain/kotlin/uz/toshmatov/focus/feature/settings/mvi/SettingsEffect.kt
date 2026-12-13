package uz.toshmatov.focus.feature.settings.mvi

import uz.toshmatov.focus.core.navigation.AppRoute
import uz.toshmatov.focus.core.mvi.UiEffect

sealed interface SettingsEffect : UiEffect {
    data class NavigateTo(val route: AppRoute) : SettingsEffect
    data object DataCleared : SettingsEffect
}
