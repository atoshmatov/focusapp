package uz.toshmatov.focus.feature.blocking.mvi

import uz.toshmatov.focus.core.mvi.UiEffect

sealed interface AppBlockingEffect : UiEffect {
    data class ShowMessage(val text: String) : AppBlockingEffect
}
