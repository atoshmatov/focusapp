package uz.toshmatov.focus.domain.usecase

import kotlinx.coroutines.flow.Flow
import uz.toshmatov.focus.domain.model.AppBlockingConfig
import uz.toshmatov.focus.domain.model.BlockableApp
import uz.toshmatov.focus.domain.model.BlockingAuthorizationStatus
import uz.toshmatov.focus.domain.model.BlockingMode
import uz.toshmatov.focus.domain.repository.AppBlockingRepository
import uz.toshmatov.focus.platform.AppBlockingManager
import uz.toshmatov.focus.platform.SystemAppSelection

class ManageAppBlockingUseCase(
    private val repository: AppBlockingRepository,
    private val manager: AppBlockingManager
) {
    fun observeConfig(): Flow<AppBlockingConfig> = repository.observeConfig()

    suspend fun setEnabled(enabled: Boolean) = repository.setEnabled(enabled)

    suspend fun setMode(mode: BlockingMode) = repository.setMode(mode)

    suspend fun toggleAppSelection(app: BlockableApp) = repository.toggleAppSelection(app)

    suspend fun requestAuthorization(): BlockingAuthorizationStatus {
        val status = manager.requestAuthorization()
        repository.updateAuthorizationStatus(status)
        return status
    }

    fun getAuthorizationStatus(): BlockingAuthorizationStatus = manager.getAuthorizationStatus()

    suspend fun getInstalledApplications(): List<BlockableApp> = manager.getInstalledApplications()

    fun systemSelection(): SystemAppSelection? = manager.systemSelection()

    suspend fun openSystemPicker(): SystemAppSelection? = manager.openSystemPicker()
}
