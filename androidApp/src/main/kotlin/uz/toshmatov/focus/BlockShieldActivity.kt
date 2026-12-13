package uz.toshmatov.focus

import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import kotlinx.coroutines.runBlocking
import uz.toshmatov.focus.core.design.theme.FocusTheme
import uz.toshmatov.focus.core.localization.AppLanguage
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.core.localization.getStrings
import uz.toshmatov.focus.data.repository.PreferencesRepositoryImpl
import uz.toshmatov.focus.feature.blocking.BlockShieldScreen
import uz.toshmatov.focus.platform.AndroidPlatformContext

/**
 * 100% Full-Screen Blocker Shield Activity for Android.
 * Appears when user opens a blocked/distracting app during an active focus session.
 * Displays over Lock Screen (showWhenLocked + turnScreenOn) and prevents bypassing.
 */
class BlockShieldActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        configureLockScreenFlags()
        AndroidPlatformContext.init(this)
        super.onCreate(savedInstanceState)

        // This Activity runs outside FocusMainApp (no Koin / LocalStrings), so read the saved
        // language and theme straight from the same persisted preferences.
        val preferences = runBlocking { PreferencesRepositoryImpl().getPreferences() }
        val strings = getStrings(
            AppLanguage.entries.find { it.code == preferences.languageCode } ?: AppLanguage.UZ,
            preferences.uzbekNewAlphabet
        )

        val systemDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

        val blockedPkg = intent.getStringExtra(EXTRA_BLOCKED_PACKAGE) ?: strings.shieldUnknownApp
        val appName = intent.getStringExtra(EXTRA_APP_NAME) ?: blockedPkg

        setContent {
            CompositionLocalProvider(LocalStrings provides strings) {
                FocusTheme(darkTheme = preferences.darkTheme ?: systemDark) {
                    BlockShieldScreen(
                        blockedAppName = appName,
                        onReturnToFocus = {
                            val mainIntent = Intent(this, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            }
                            startActivity(mainIntent)
                            finish()
                        },
                        onGoHome = {
                            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                                addCategory(Intent.CATEGORY_HOME)
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                            startActivity(homeIntent)
                            finish()
                        }
                    )
                }
            }
        }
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

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Prevent backing into the blocked app - navigate to Home screen
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(homeIntent)
        finish()
    }

    companion object {
        const val EXTRA_BLOCKED_PACKAGE = "extra_blocked_package"
        const val EXTRA_APP_NAME = "extra_app_name"
    }
}
