package uz.toshmatov.focus.platform

import platform.Foundation.NSDate
import platform.Foundation.timeIntervalSince1970
import platform.QuartzCore.CACurrentMediaTime

class IosPlatformClock : PlatformClock {
    override fun currentTimeUtcMillis(): Long {
        return (NSDate().timeIntervalSince1970 * 1000.0).toLong()
    }

    override fun monotonicTimeMillis(): Long {
        return (CACurrentMediaTime() * 1000.0).toLong()
    }
}

actual fun createPlatformClock(): PlatformClock = IosPlatformClock()
