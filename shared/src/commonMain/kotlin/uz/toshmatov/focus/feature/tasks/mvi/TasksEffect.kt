package uz.toshmatov.focus.feature.tasks.mvi

import uz.toshmatov.focus.core.navigation.AppRoute
import uz.toshmatov.focus.core.mvi.UiEffect

sealed interface TasksEffect : UiEffect {
    data class ShowMessage(val message: String) : TasksEffect
    data class NavigateTo(val route: AppRoute) : TasksEffect
}
