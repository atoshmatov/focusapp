package uz.toshmatov.focus.feature.settings.mvi

import uz.toshmatov.focus.core.mvi.UiState
import uz.toshmatov.focus.domain.model.UserPreferences

data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val showClearDataDialog: Boolean = false,
    val backupStatus: BackupStatus = BackupStatus.None,
    /** Non-null while the "replace your data?" dialog is up. */
    val pendingImport: PendingImport? = null,
    val backupBusy: Boolean = false
) : UiState
