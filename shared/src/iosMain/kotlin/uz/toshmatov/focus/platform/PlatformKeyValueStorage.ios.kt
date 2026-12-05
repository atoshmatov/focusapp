package uz.toshmatov.focus.platform

import platform.Foundation.NSUserDefaults

class IosPlatformKeyValueStorage : PlatformKeyValueStorage {
    private val defaults: NSUserDefaults = NSUserDefaults.standardUserDefaults

    override fun getString(key: String): String? {
        return defaults.stringForKey(key)
    }

    override fun putString(key: String, value: String) {
        defaults.setObject(value, forKey = key)
        defaults.synchronize()
    }

    override fun getBoolean(key: String, default: Boolean): Boolean {
        if (defaults.objectForKey(key) == null) return default
        return defaults.boolForKey(key)
    }

    override fun putBoolean(key: String, value: Boolean) {
        defaults.setBool(value, forKey = key)
        defaults.synchronize()
    }

    override fun remove(key: String) {
        defaults.removeObjectForKey(key)
        defaults.synchronize()
    }

    override fun clear() {
        // Clear standard custom entries
        remove("pref_user_settings")
        remove("pref_tasks_json")
        remove("pref_sessions_json")
        remove("pref_blocking_json")
        defaults.synchronize()
    }
}

actual fun createPlatformKeyValueStorage(): PlatformKeyValueStorage = IosPlatformKeyValueStorage()
