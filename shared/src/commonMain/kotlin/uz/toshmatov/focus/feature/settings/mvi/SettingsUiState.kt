package uz.toshmatov.focus.feature.settings.mvi

import uz.toshmatov.focus.core.mvi.UiState
import uz.toshmatov.focus.domain.model.UserPreferences

data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val showClearDataDialog: Boolean = false
) : UiState
