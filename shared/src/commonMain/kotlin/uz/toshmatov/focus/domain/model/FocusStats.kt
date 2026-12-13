package uz.toshmatov.focus.domain.model

import kotlinx.serialization.Serializable
import uz.toshmatov.focus.domain.usecase.ShieldState

@Serializable
data class FocusStats(
    val todayFocusMinutes: Int = 0,
    val weeklyFocusMinutes: Int = 0,
    val completedSessionsCount: Int = 0,
    val taskCompletionRatePercent: Int = 0,
    val averageSessionMinutes: Int = 0,
    val recentSessions: List<FocusSession> = emptyList(),
    val weeklyHistory: List<DailyFocusRecord> = emptyList(),
    val streakDays: Int = 0,
    /** Not serialized state: derived from the focus history on every emission. */
    @kotlinx.serialization.Transient val shield: ShieldState = ShieldState.NONE,
    val energyToday: EnergyLevel? = null // latest energy check-in of today, if any
)
