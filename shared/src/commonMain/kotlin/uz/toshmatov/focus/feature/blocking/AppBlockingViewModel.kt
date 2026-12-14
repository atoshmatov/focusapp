package uz.toshmatov.focus.feature.blocking

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import uz.toshmatov.focus.core.mvi.MviViewModel
import uz.toshmatov.focus.domain.model.AppBlockingConfig
import uz.toshmatov.focus.domain.model.BlockingAuthorizationStatus
import uz.toshmatov.focus.domain.usecase.ManageAppBlockingUseCase
import uz.toshmatov.focus.feature.blocking.mvi.AppBlockingEffect
import uz.toshmatov.focus.feature.blocking.mvi.AppBlockingIntent
import uz.toshmatov.focus.feature.blocking.mvi.AppBlockingUiState

class AppBlockingViewModel(
    private val manageAppBlockingUseCase: ManageAppBlockingUseCase
) : MviViewModel<AppBlockingUiState, AppBlockingIntent, AppBlockingEffect>(AppBlockingUiState()) {

    init {
        observeConfig()
        loadInstalledApps()
        checkAuthorization()
    }

    private fun checkAuthorization() {
        val status = manageAppBlockingUseCase.getAuthorizationStatus()
        updateState { copy(authorizationStatus = status, systemSelection = manageAppBlockingUseCase.systemSelection()) }
    }

    /** iOS: the picker needs Screen Time consent first, so ask for it on the same tap when missing. */
    private suspend fun openSystemPicker() {
        if (currentState.authorizationStatus != BlockingAuthorizationStatus.AUTHORIZED) {
            val status = manageAppBlockingUseCase.requestAuthorization()
            updateState { copy(authorizationStatus = status) }
            if (status != BlockingAuthorizationStatus.AUTHORIZED) return
        }
        val selection = manageAppBlockingUseCase.openSystemPicker()
        updateState { copy(systemSelection = selection) }
    }

    /**
     * Android: Usage access is a sensitive permission, so the user first sees an in-app disclosure
     * (`systemSelection == null` means no OS picker, i.e. Android). iOS asks Screen Time consent directly.
     */
    private suspend fun requestAccess() {
        if (currentState.systemSelection == null) {
            updateState { copy(isUsageDisclosureVisible = true) }
        } else {
            val status = manageAppBlockingUseCase.requestAuthorization()
            updateState { copy(authorizationStatus = status) }
        }
    }

    private fun observeConfig() {
        viewModelScope.launch {
            manageAppBlockingUseCase.observeConfig().collect { config ->
                updateState { copy(config = config) }
            }
        }
    }

    private fun loadInstalledApps() {
        viewModelScope.launch {
            val apps = manageAppBlockingUseCase.getInstalledApplications()
            val finalApps = if (apps.isNotEmpty()) apps else AppBlockingConfig.defaultDistractingApps()
            updateState { copy(availableDeviceApps = finalApps) }
        }
    }

    override fun onIntent(intent: AppBlockingIntent) {
        when (intent) {
            is AppBlockingIntent.ToggleProtection -> {
                viewModelScope.launch {
                    manageAppBlockingUseCase.setEnabled(intent.enabled)
                    if (intent.enabled && currentState.authorizationStatus != BlockingAuthorizationStatus.AUTHORIZED) {
                        requestAccess()
                    }
                }
            }
            is AppBlockingIntent.SelectMode -> {
                viewModelScope.launch {
                    manageAppBlockingUseCase.setMode(intent.mode)
                }
            }
            is AppBlockingIntent.ToggleAppSelection -> {
                viewModelScope.launch {
                    manageAppBlockingUseCase.toggleAppSelection(intent.app)
                }
            }
            is AppBlockingIntent.OpenAppPicker -> {
                updateState { copy(isAppPickerOpen = true, searchQuery = "") }
            }
            is AppBlockingIntent.CloseAppPicker -> {
                updateState { copy(isAppPickerOpen = false) }
            }
            is AppBlockingIntent.UpdateSearchQuery -> {
                updateState { copy(searchQuery = intent.query) }
            }
            is AppBlockingIntent.RequestSystemPermission -> {
                viewModelScope.launch { requestAccess() }
            }
            is AppBlockingIntent.ConfirmUsageDisclosure -> {
                updateState { copy(isUsageDisclosureVisible = false) }
                viewModelScope.launch {
                    val status = manageAppBlockingUseCase.requestAuthorization()
                    updateState { copy(authorizationStatus = status) }
                }
            }
            is AppBlockingIntent.DismissUsageDisclosure -> {
                updateState { copy(isUsageDisclosureVisible = false) }
            }
            is AppBlockingIntent.OpenSystemPicker -> {
                viewModelScope.launch { openSystemPicker() }
            }
        }
    }
}
