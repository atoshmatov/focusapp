package uz.toshmatov.focus

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import uz.toshmatov.focus.widget.HomeWidget
import uz.toshmatov.focus.domain.reminder.LaunchRequests

class MainActivity : ComponentActivity() {
    private var permissionResult: CompletableDeferred<Boolean>? = null
    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            permissionResult?.complete(granted)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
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
                kotlinx.coroutines.MainScope().launch { HomeWidget().updateAll(ctx) }
            }
        }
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

    private fun handleReminderIntent(intent: Intent?) {
        intent?.getStringExtra("extra_task_id")?.let(LaunchRequests::openTask)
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
