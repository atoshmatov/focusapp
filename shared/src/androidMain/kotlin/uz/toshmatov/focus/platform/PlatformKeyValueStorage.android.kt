package uz.toshmatov.focus.platform

import android.content.Context
import android.content.SharedPreferences

object AndroidPlatformContext {
    var appContext: Context? = null

    /** Set by MainActivity: shows the POST_NOTIFICATIONS system dialog and returns the answer. */
    var notificationPermissionRequester: (suspend () -> Boolean)? = null

    /** Set by MainActivity: redraws the home-screen widget after the app published fresh data. */
    var homeWidgetRefresher: (() -> Unit)? = null

    /** Set by MainActivity: opens the "save as" dialog and writes the text there; true if the user saved it. */
    var backupExporter: (suspend (fileName: String, content: String) -> Boolean)? = null

    /** Set by MainActivity: opens the file picker and returns the chosen file's text; null if cancelled. */
    var backupImporter: (suspend () -> String?)? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }
}

class AndroidPlatformKeyValueStorage : PlatformKeyValueStorage {
    private val prefs: SharedPreferences?
        get() = AndroidPlatformContext.appContext?.getSharedPreferences("focus_flow_prefs", Context.MODE_PRIVATE)

    private val memoryFallback = mutableMapOf<String, Any>()

    override fun getString(key: String): String? {
        return prefs?.getString(key, null) ?: (memoryFallback[key] as? String)
    }

    override fun putString(key: String, value: String) {
        memoryFallback[key] = value
        prefs?.edit()?.putString(key, value)?.apply()
    }

    override fun getBoolean(key: String, default: Boolean): Boolean {
        return prefs?.getBoolean(key, default) ?: (memoryFallback[key] as? Boolean ?: default)
    }

    override fun putBoolean(key: String, value: Boolean) {
        memoryFallback[key] = value
        prefs?.edit()?.putBoolean(key, value)?.apply()
    }

    override fun remove(key: String) {
        memoryFallback.remove(key)
        prefs?.edit()?.remove(key)?.apply()
    }

    override fun clear() {
        memoryFallback.clear()
        prefs?.edit()?.clear()?.apply()
    }
}

actual fun createPlatformKeyValueStorage(): PlatformKeyValueStorage = AndroidPlatformKeyValueStorage()
