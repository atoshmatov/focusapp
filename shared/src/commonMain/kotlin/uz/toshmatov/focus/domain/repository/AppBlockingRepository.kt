package uz.toshmatov.focus.domain.repository

import kotlinx.coroutines.flow.Flow
import uz.toshmatov.focus.domain.model.AppBlockingConfig
import uz.toshmatov.focus.domain.model.BlockableApp
import uz.toshmatov.focus.domain.model.BlockingAuthorizationStatus
import uz.toshmatov.focus.domain.model.BlockingMode

interface AppBlockingRepository {
    fun observeConfig(): Flow<AppBlockingConfig>
    suspend fun getConfig(): AppBlockingConfig
    suspend fun updateConfig(config: AppBlockingConfig)
    suspend fun setEnabled(enabled: Boolean)
    suspend fun setMode(mode: BlockingMode)
    suspend fun toggleAppSelection(app: BlockableApp)
    suspend fun updateAuthorizationStatus(status: BlockingAuthorizationStatus)
}
