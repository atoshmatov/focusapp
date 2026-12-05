package uz.toshmatov.focus.platform

import uz.toshmatov.focus.domain.model.BlockableApp
import uz.toshmatov.focus.domain.model.BlockingAuthorizationStatus

interface AppBlockingManager {
    suspend fun requestAuthorization(): BlockingAuthorizationStatus
    fun getAuthorizationStatus(): BlockingAuthorizationStatus
    suspend fun selectApplications(): List<String>
    suspend fun getInstalledApplications(): List<BlockableApp>
    suspend fun startBlocking(packageNames: List<String>, durationMs: Long): Boolean
    suspend fun stopBlocking(): Boolean
    fun getBlockingStatus(): Boolean
}

expect fun createPlatformAppBlockingManager(): AppBlockingManager
