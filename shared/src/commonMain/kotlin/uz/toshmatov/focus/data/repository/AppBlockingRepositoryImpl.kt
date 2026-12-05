package uz.toshmatov.focus.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import uz.toshmatov.focus.domain.model.AppBlockingConfig
import uz.toshmatov.focus.domain.model.BlockableApp
import uz.toshmatov.focus.domain.model.BlockingAuthorizationStatus
import uz.toshmatov.focus.domain.model.BlockingMode
import uz.toshmatov.focus.domain.repository.AppBlockingRepository

class AppBlockingRepositoryImpl : AppBlockingRepository {
    private val configState = MutableStateFlow(AppBlockingConfig())

    override fun observeConfig(): Flow<AppBlockingConfig> = configState.asStateFlow()

    override suspend fun getConfig(): AppBlockingConfig = configState.value

    override suspend fun updateConfig(config: AppBlockingConfig) {
        configState.value = config
    }

    override suspend fun setEnabled(enabled: Boolean) {
        configState.value = configState.value.copy(isEnabled = enabled)
    }

    override suspend fun setMode(mode: BlockingMode) {
        configState.value = configState.value.copy(mode = mode)
    }

    override suspend fun toggleAppSelection(app: BlockableApp) {
        val current = configState.value.selectedApps.toMutableList()
        val exists = current.any { it.packageName == app.packageName }
        if (exists) {
            current.removeAll { it.packageName == app.packageName }
        } else {
            current.add(app)
        }
        configState.value = configState.value.copy(selectedApps = current)
    }

    override suspend fun updateAuthorizationStatus(status: BlockingAuthorizationStatus) {
        configState.value = configState.value.copy(authorizationStatus = status)
    }
}
