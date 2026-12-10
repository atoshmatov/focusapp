package uz.toshmatov.focus.platform

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import uz.toshmatov.focus.domain.model.BlockableApp
import uz.toshmatov.focus.domain.model.BlockingAuthorizationStatus
import kotlin.coroutines.resume

/**
 * iOS cannot list installed apps or block by bundle id: the user picks apps in Apple's FamilyActivityPicker and the
 * shield is applied to those opaque tokens by the Swift [ScreenTimeBridge]. So [startBlocking] ignores the Android
 * package names and shields whatever is saved in the system selection.
 */
class IosAppBlockingManager(
    private val bridgeProvider: () -> ScreenTimeBridge? = { screenTimeBridge }
) : AppBlockingManager {

    override suspend fun requestAuthorization(): BlockingAuthorizationStatus {
        val bridge = bridgeProvider() ?: return BlockingAuthorizationStatus.RESTRICTED
        val code = withContext(Dispatchers.Main) {
            suspendCancellableCoroutine { cont -> bridge.requestAuthorization { cont.resume(it) } }
        }
        return code.toStatus()
    }

    override fun getAuthorizationStatus(): BlockingAuthorizationStatus =
        bridgeProvider()?.authorizationStatus()?.toStatus() ?: BlockingAuthorizationStatus.RESTRICTED

    override suspend fun selectApplications(): List<String> = emptyList()

    override suspend fun getInstalledApplications(): List<BlockableApp> = emptyList()

    override suspend fun startBlocking(packageNames: List<String>, durationMs: Long): Boolean =
        withContext(Dispatchers.Main) { bridgeProvider()?.startShield() ?: false }

    override suspend fun stopBlocking(): Boolean = withContext(Dispatchers.Main) {
        bridgeProvider()?.stopShield()
        true
    }

    override fun getBlockingStatus(): Boolean = bridgeProvider()?.isShieldActive() ?: false

    override fun systemSelection(): SystemAppSelection {
        val bridge = bridgeProvider() ?: return SystemAppSelection(0, 0)
        return SystemAppSelection(bridge.selectedAppCount(), bridge.selectedCategoryCount())
    }

    override suspend fun openSystemPicker(): SystemAppSelection {
        val bridge = bridgeProvider() ?: return SystemAppSelection(0, 0)
        withContext(Dispatchers.Main) {
            suspendCancellableCoroutine { cont -> bridge.presentPicker { cont.resume(Unit) } }
        }
        return systemSelection()
    }

    private fun Int.toStatus(): BlockingAuthorizationStatus = when (this) {
        0 -> BlockingAuthorizationStatus.NOT_DETERMINED
        1 -> BlockingAuthorizationStatus.DENIED
        2 -> BlockingAuthorizationStatus.AUTHORIZED
        else -> BlockingAuthorizationStatus.RESTRICTED
    }
}

actual fun createPlatformAppBlockingManager(): AppBlockingManager = IosAppBlockingManager()
