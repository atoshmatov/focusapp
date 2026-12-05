package uz.toshmatov.focus.feature.settings.mvi

import uz.toshmatov.focus.core.mvi.UiEffect

sealed interface SettingsEffect : UiEffect {
    data class NavigateTo(val route: String) : SettingsEffect
    data object DataCleared : SettingsEffect
}
