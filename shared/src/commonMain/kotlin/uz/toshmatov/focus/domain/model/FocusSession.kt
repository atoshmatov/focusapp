package uz.toshmatov.focus.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class FocusSession(
    val id: String,
    val taskId: String? = null,
    val taskTitleSnapshot: String? = null,
    /** Set when the session was started from a FOCUS habit; completing it marks that habit done. */
    val habitId: String? = null,
    val preset: FocusPreset = FocusPreset.CLASSIC_POMODORO,
    val status: SessionStatus = SessionStatus.READY,
    val phase: SessionPhase = SessionPhase.FOCUS,
    val startedAtUtc: Long = 0L,
    val plannedDurationMs: Long = 25 * 60 * 1000L,
    val accumulatedPausedMs: Long = 0L,
    val pausedAtUtc: Long? = null,
    val expectedEndAtUtc: Long = 0L,
    val endedAtUtc: Long? = null,
    val energyBefore: EnergyLevel? = null,
    val energyAfter: EnergyLevel? = null,
    val timingConfidence: TimingConfidence = TimingConfidence.ACCURATE
) {
    /**
     * Calculates remaining time in milliseconds given current UTC instant.
     */
    fun calculateRemainingMs(nowUtc: Long): Long {
        return when (status) {
            SessionStatus.READY -> plannedDurationMs
            SessionStatus.PAUSED -> {
                val pausedAt = pausedAtUtc ?: nowUtc
                val effectiveRunMs = (pausedAt - startedAtUtc) - accumulatedPausedMs
                maxOf(0L, plannedDurationMs - effectiveRunMs)
            }
            SessionStatus.RUNNING -> {
                val totalRunningMs = (nowUtc - startedAtUtc) - accumulatedPausedMs
                maxOf(0L, plannedDurationMs - totalRunningMs)
            }
            SessionStatus.COMPLETED, SessionStatus.ENDED_EARLY, SessionStatus.DISCARDED -> 0L
        }
    }

    /**
     * Calculates elapsed actual focus time in milliseconds.
     */
    fun calculateElapsedMs(nowUtc: Long): Long {
        return when (status) {
            SessionStatus.READY -> 0L
            SessionStatus.PAUSED -> {
                val pausedAt = pausedAtUtc ?: nowUtc
                maxOf(0L, (pausedAt - startedAtUtc) - accumulatedPausedMs)
            }
            SessionStatus.RUNNING -> {
                maxOf(0L, (nowUtc - startedAtUtc) - accumulatedPausedMs)
            }
            SessionStatus.COMPLETED -> plannedDurationMs
            SessionStatus.ENDED_EARLY -> {
                val end = endedAtUtc ?: nowUtc
                maxOf(0L, (end - startedAtUtc) - accumulatedPausedMs)
            }
            SessionStatus.DISCARDED -> 0L
        }
    }

    val progressFraction: Float
        get() = if (plannedDurationMs > 0) {
            val remaining = calculateRemainingMs(nowUtc = SystemTimeSnapshot)
            1f - (remaining.toFloat() / plannedDurationMs.toFloat()).coerceIn(0f, 1f)
        } else 0f

    companion object {
        // Fallback reference for static evaluation if outside active tick
        var SystemTimeSnapshot: Long = 0L
    }
}
