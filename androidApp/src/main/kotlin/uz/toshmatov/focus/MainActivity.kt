package uz.toshmatov.focus

import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import uz.toshmatov.focus.platform.MAX_BACKUP_BYTES
import java.io.InputStream
import kotlinx.coroutines.launch
import uz.toshmatov.focus.widget.HomeWidget
import uz.toshmatov.focus.domain.reminder.LaunchRequests

class MainActivity : ComponentActivity() {
    private var permissionResult: CompletableDeferred<Boolean>? = null
    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            permissionResult?.complete(granted)
        }

    // Backup export / import go through the Storage Access Framework; the launchers must be registered up front.
    private var exportResult: CompletableDeferred<Uri?>? = null
    private val createBackupDocument =
        registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            exportResult?.complete(uri)
        }
    private var importResult: CompletableDeferred<Uri?>? = null
    private val openBackupDocument =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            importResult?.complete(uri)
        }

    private suspend fun exportBackup(fileName: String, content: String): Boolean {
        val uri = CompletableDeferred<Uri?>().also {
            exportResult = it
            createBackupDocument.launch(fileName)
        }.await() ?: return false
        return withContext(Dispatchers.IO) {
            contentResolver.openOutputStream(uri, "wt")?.use { it.write(content.toByteArray(Charsets.UTF_8)) } != null
        }
    }

    private suspend fun importBackup(): String? {
        val uri = CompletableDeferred<Uri?>().also {
            importResult = it
            // Many providers label JSON as octet-stream or text/plain, so do not filter too tightly.
            openBackupDocument.launch(arrayOf("application/json", "text/plain", "application/octet-stream", "*/*"))
        }.await() ?: return null
        return withContext(Dispatchers.IO) {
            val stream = contentResolver.openInputStream(uri) ?: error("Cannot open backup file")
            stream.use {
                val bytes = it.readNBytesCapped(MAX_BACKUP_BYTES)
                String(bytes, Charsets.UTF_8)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Swaps the Starting theme for the normal one once the first frame is ready; must run before super.onCreate.
        installSplashScreen()
        enableEdgeToEdge()
        configureLockScreenFlags()
        uz.toshmatov.focus.platform.AndroidPlatformContext.init(this)
        uz.toshmatov.focus.platform.AndroidPlatformContext.notificationPermissionRequester = {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                true
            } else {
                CompletableDeferred<Boolean>().also {
                    permissionResult = it
                    notificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                }.await()
            }
        }
        uz.toshmatov.focus.platform.AndroidPlatformContext.homeWidgetRefresher = {
            // Habit/streak data changed in the app: redraw every placed widget.
            applicationContext.let { ctx ->
                kotlinx.coroutines.MainScope().launch { uz.toshmatov.focus.widget.refreshHomeWidgets(ctx) }
            }
        }
        uz.toshmatov.focus.platform.AndroidPlatformContext.backupExporter = ::exportBackup
        uz.toshmatov.focus.platform.AndroidPlatformContext.backupImporter = ::importBackup
        handleReminderIntent(intent)
        super.onCreate(savedInstanceState)

        setContent {
            App()
        }
    }

    // singleTask: a notification tap while the app is open arrives here.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleReminderIntent(intent)
    }

    companion object {
        /** Widget tap target (see LaunchRequests.openFromWidget): "focus", "mahalla", "achievements", "habits". */
        const val EXTRA_WIDGET_OPEN = "extra_widget_open"
    }

    private fun handleReminderIntent(intent: Intent?) {
        intent?.getStringExtra("extra_task_id")?.let(LaunchRequests::openTask)
        intent?.getStringExtra(EXTRA_WIDGET_OPEN)?.let(LaunchRequests::openFromWidget)
        intent?.removeExtra(EXTRA_WIDGET_OPEN)
    }

    private fun configureLockScreenFlags() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}

/** Reads the stream fully but refuses anything over [limit] bytes, so a wrong huge file cannot exhaust memory. */
private fun InputStream.readNBytesCapped(limit: Int): ByteArray {
    val out = java.io.ByteArrayOutputStream()
    val buffer = ByteArray(16 * 1024)
    var total = 0
    while (true) {
        val n = read(buffer)
        if (n < 0) break
        total += n
        if (total > limit) error("Backup file too large")
        out.write(buffer, 0, n)
    }
    return out.toByteArray()
}
