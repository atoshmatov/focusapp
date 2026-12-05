package uz.toshmatov.focus.platform

import android.os.SystemClock

class AndroidPlatformClock : PlatformClock {
    override fun currentTimeUtcMillis(): Long = System.currentTimeMillis()
    override fun monotonicTimeMillis(): Long = SystemClock.elapsedRealtime()
}

actual fun createPlatformClock(): PlatformClock = AndroidPlatformClock()
