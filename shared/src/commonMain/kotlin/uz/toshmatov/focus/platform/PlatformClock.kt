package uz.toshmatov.focus.platform

interface PlatformClock {
    fun currentTimeUtcMillis(): Long
    fun monotonicTimeMillis(): Long

    /**
     * Detects if device wall clock jumped materially compared to monotonic elapsed time.
     */
    fun isClockJumpDetected(
        lastObservedUtc: Long,
        lastObservedMonotonic: Long,
        toleranceMs: Long = 120_000L // 2 minutes
    ): Boolean {
        if (lastObservedUtc <= 0L || lastObservedMonotonic <= 0L) return false
        val utcDelta = currentTimeUtcMillis() - lastObservedUtc
        val monotonicDelta = monotonicTimeMillis() - lastObservedMonotonic

        // If clock jumped backwards or delta discrepancy exceeds tolerance
        return utcDelta < -5000L || kotlin.math.abs(utcDelta - monotonicDelta) > toleranceMs
    }
}

expect fun createPlatformClock(): PlatformClock
