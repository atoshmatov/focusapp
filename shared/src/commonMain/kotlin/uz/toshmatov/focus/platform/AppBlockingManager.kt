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

    /**
     * Non-null only where apps are chosen in the OS's own picker (iOS Screen Time): the app never sees which apps
     * were picked, only how many. Android lists installed apps itself, so it keeps the default `null`.
     */
    fun systemSelection(): SystemAppSelection? = null

    /** Opens the OS app picker and returns the saved selection; `null` where there is no such picker. */
    suspend fun openSystemPicker(): SystemAppSelection? = null
}

/** What the OS picker holds: counts only, the app identities stay with the OS. */
data class SystemAppSelection(val apps: Int, val categories: Int) {
    val isEmpty: Boolean get() = apps == 0 && categories == 0
}

expect fun createPlatformAppBlockingManager(): AppBlockingManager
