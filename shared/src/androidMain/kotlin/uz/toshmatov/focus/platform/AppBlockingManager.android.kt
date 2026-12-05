package uz.toshmatov.focus.platform

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.provider.Settings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import uz.toshmatov.focus.domain.model.AppBlockingConfig
import uz.toshmatov.focus.domain.model.BlockableApp
import uz.toshmatov.focus.domain.model.BlockingAuthorizationStatus

class AndroidAppBlockingManager : AppBlockingManager {
    private var isBlockingActive = false
    private var blockedPackages = listOf<String>()
    private var monitorJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    override suspend fun requestAuthorization(): BlockingAuthorizationStatus {
        val context = AndroidPlatformContext.appContext ?: return BlockingAuthorizationStatus.DENIED
        try {
            val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (_: Exception) {}
        return getAuthorizationStatus()
    }

    override fun getAuthorizationStatus(): BlockingAuthorizationStatus {
        val context = AndroidPlatformContext.appContext ?: return BlockingAuthorizationStatus.NOT_DETERMINED
        return try {
            val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager
                ?: return BlockingAuthorizationStatus.NOT_DETERMINED
            val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                appOps.unsafeCheckOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(),
                    context.packageName
                )
            } else {
                appOps.checkOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    Process.myUid(),
                    context.packageName
                )
            }
            if (mode == AppOpsManager.MODE_ALLOWED) {
                BlockingAuthorizationStatus.AUTHORIZED
            } else {
                BlockingAuthorizationStatus.DENIED
            }
        } catch (_: Exception) {
            BlockingAuthorizationStatus.NOT_DETERMINED
        }
    }

    override suspend fun selectApplications(): List<String> {
        return blockedPackages
    }

    override suspend fun getInstalledApplications(): List<BlockableApp> {
        val context = AndroidPlatformContext.appContext ?: return AppBlockingConfig.defaultDistractingApps()
        return try {
            val pm = context.packageManager
            val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolveInfos = pm.queryIntentActivities(mainIntent, 0)
            val myPackage = context.packageName

            val realApps = resolveInfos
                .filter { it.activityInfo != null && it.activityInfo.packageName != myPackage }
                .map { resolveInfo ->
                    val pkg = resolveInfo.activityInfo.packageName
                    val label = resolveInfo.loadLabel(pm).toString()
                    BlockableApp(
                        packageName = pkg,
                        appName = label,
                        category = "Device App"
                    )
                }
                .distinctBy { it.packageName }
                .sortedBy { it.appName }

            if (realApps.isNotEmpty()) realApps else AppBlockingConfig.defaultDistractingApps()
        } catch (_: Exception) {
            AppBlockingConfig.defaultDistractingApps()
        }
    }

    override suspend fun startBlocking(packageNames: List<String>, durationMs: Long): Boolean {
        blockedPackages = packageNames
        isBlockingActive = true
        startMonitoringLoop()
        return true
    }

    override suspend fun stopBlocking(): Boolean {
        isBlockingActive = false
        monitorJob?.cancel()
        monitorJob = null
        return true
    }

    override fun getBlockingStatus(): Boolean = isBlockingActive

    private fun startMonitoringLoop() {
        monitorJob?.cancel()
        val context = AndroidPlatformContext.appContext ?: return
        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return

        monitorJob = scope.launch {
            while (isActive && isBlockingActive) {
                delay(800)
                try {
                    val now = System.currentTimeMillis()
                    val events = usageStatsManager.queryEvents(now - 2500, now)
                    val event = UsageEvents.Event()
                    var lastForegroundPkg: String? = null
                    while (events.hasNextEvent()) {
                        events.getNextEvent(event)
                        if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                            lastForegroundPkg = event.packageName
                        }
                    }
                    if (lastForegroundPkg != null && blockedPackages.contains(lastForegroundPkg) && lastForegroundPkg != context.packageName) {
                        // Immediately open full-screen 100% BlockShieldActivity over the app/lockscreen
                        try {
                            val pm = context.packageManager
                            val appName = try {
                                val appInfo = pm.getApplicationInfo(lastForegroundPkg, 0)
                                pm.getApplicationLabel(appInfo).toString()
                            } catch (_: Exception) {
                                lastForegroundPkg
                            }

                            val shieldIntent = Intent().apply {
                                setClassName(context.packageName, "uz.toshmatov.focus.BlockShieldActivity")
                                putExtra("extra_blocked_package", lastForegroundPkg)
                                putExtra("extra_app_name", appName)
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            }
                            context.startActivity(shieldIntent)
                        } catch (_: Exception) {
                            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                                addCategory(Intent.CATEGORY_HOME)
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                            context.startActivity(homeIntent)
                        }
                    }
                } catch (_: Exception) {}
            }
        }
    }
}

actual fun createPlatformAppBlockingManager(): AppBlockingManager = AndroidAppBlockingManager()
