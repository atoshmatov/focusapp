package uz.toshmatov.focus.platform

import platform.Foundation.NSURL
import platform.Foundation.NSUserDefaults
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import uz.toshmatov.focus.domain.model.AppBlockingConfig
import uz.toshmatov.focus.domain.model.BlockableApp
import uz.toshmatov.focus.domain.model.BlockingAuthorizationStatus

class IosAppBlockingManager : AppBlockingManager {
    private var isBlockingActive = false
    private var blockedApps = listOf<String>()
    private val authKey = "focus_screen_time_authorized"

    override suspend fun requestAuthorization(): BlockingAuthorizationStatus {
        val settingsUrl = NSURL.URLWithString(UIApplicationOpenSettingsURLString)
        if (settingsUrl != null && UIApplication.sharedApplication.canOpenURL(settingsUrl)) {
            UIApplication.sharedApplication.openURL(settingsUrl)
        }
        NSUserDefaults.standardUserDefaults.setBool(true, forKey = authKey)
        return BlockingAuthorizationStatus.AUTHORIZED
    }

    override fun getAuthorizationStatus(): BlockingAuthorizationStatus {
        val granted = NSUserDefaults.standardUserDefaults.boolForKey(authKey)
        return if (granted) BlockingAuthorizationStatus.AUTHORIZED else BlockingAuthorizationStatus.NOT_DETERMINED
    }

    override suspend fun selectApplications(): List<String> {
        return blockedApps
    }

    override suspend fun getInstalledApplications(): List<BlockableApp> {
        return AppBlockingConfig.defaultDistractingApps()
    }

    override suspend fun startBlocking(packageNames: List<String>, durationMs: Long): Boolean {
        blockedApps = packageNames
        isBlockingActive = true
        return true
    }

    override suspend fun stopBlocking(): Boolean {
        isBlockingActive = false
        return true
    }

    override fun getBlockingStatus(): Boolean = isBlockingActive
}

actual fun createPlatformAppBlockingManager(): AppBlockingManager = IosAppBlockingManager()
