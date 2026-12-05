package uz.toshmatov.focus.feature.recovery.mvi

import uz.toshmatov.focus.core.mvi.UiEffect

sealed interface RecoveryEffect : UiEffect {
    data class NavigateTo(val route: String) : RecoveryEffect
}
