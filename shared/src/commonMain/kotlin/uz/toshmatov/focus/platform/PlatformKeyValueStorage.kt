package uz.toshmatov.focus.platform

interface PlatformKeyValueStorage {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
    fun getBoolean(key: String, default: Boolean): Boolean
    fun putBoolean(key: String, value: Boolean)
    fun remove(key: String)
    fun clear()
}

expect fun createPlatformKeyValueStorage(): PlatformKeyValueStorage
