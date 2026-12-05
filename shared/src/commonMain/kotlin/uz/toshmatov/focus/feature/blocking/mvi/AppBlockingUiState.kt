package uz.toshmatov.focus.feature.blocking.mvi

import uz.toshmatov.focus.core.mvi.UiState
import uz.toshmatov.focus.domain.model.AppBlockingConfig
import uz.toshmatov.focus.domain.model.BlockableApp
import uz.toshmatov.focus.domain.model.BlockingAuthorizationStatus

data class AppBlockingUiState(
    val config: AppBlockingConfig = AppBlockingConfig(),
    val availableDeviceApps: List<BlockableApp> = AppBlockingConfig.defaultDistractingApps(),
    val authorizationStatus: BlockingAuthorizationStatus = BlockingAuthorizationStatus.NOT_DETERMINED,
    val searchQuery: String = "",
    val isAppPickerOpen: Boolean = false,
    val isLoading: Boolean = false
) : UiState {
    val filteredApps: List<BlockableApp>
        get() = if (searchQuery.isBlank()) {
            availableDeviceApps
        } else {
            availableDeviceApps.filter {
                it.appName.contains(searchQuery, ignoreCase = true) ||
                it.packageName.contains(searchQuery, ignoreCase = true)
            }
        }
}
