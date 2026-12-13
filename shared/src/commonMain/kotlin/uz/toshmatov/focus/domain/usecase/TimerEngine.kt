package uz.toshmatov.focus.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import uz.toshmatov.focus.domain.model.EnergyLevel
import uz.toshmatov.focus.domain.model.FocusPreset
import uz.toshmatov.focus.domain.model.FocusSession
import uz.toshmatov.focus.domain.model.SessionPhase
import uz.toshmatov.focus.domain.model.SessionStatus
import uz.toshmatov.focus.domain.model.TimingConfidence
import uz.toshmatov.focus.core.localization.AppLanguage
import uz.toshmatov.focus.core.localization.getStrings
import uz.toshmatov.focus.domain.repository.AppBlockingRepository
import uz.toshmatov.focus.domain.repository.HabitRepository
import uz.toshmatov.focus.domain.repository.PreferencesRepository
import uz.toshmatov.focus.domain.repository.SessionRepository
import uz.toshmatov.focus.domain.repository.TaskRepository
import uz.toshmatov.focus.platform.AppBlockingManager
import uz.toshmatov.focus.platform.NotificationScheduler
import uz.toshmatov.focus.platform.PlatformClock

class TimerEngine(
    private val sessionRepository: SessionRepository,
    private val appBlockingRepository: AppBlockingRepository,
    private val blockingManager: AppBlockingManager,
    private val notificationScheduler: NotificationScheduler,
    val clock: PlatformClock,
    private val taskRepository: TaskRepository,
    private val habitRepository: HabitRepository? = null,
    private val preferencesRepository: PreferencesRepository? = null
) {
    /** Notification text in the user's language (falls back to Uzbek, the app default). */
    private suspend fun notificationStrings() = runCatching {
        val prefs = preferencesRepository?.getPreferences()
        getStrings(AppLanguage.entries.find { it.code == prefs?.languageCode } ?: AppLanguage.UZ, prefs?.uzbekNewAlphabet ?: false)
    }.getOrElse { getStrings(AppLanguage.UZ) }

    /** Serializes completion so concurrent callers cannot both see the session as RUNNING. */
    private val completeMutex = Mutex()

    private val _currentSession = MutableStateFlow<FocusSession?>(null)
    val currentSession: Flow<FocusSession?> = _currentSession.asStateFlow()

    private var lastObservedUtc: Long = 0L
    private var lastObservedMonotonic: Long = 0L

    suspend fun startSession(
        preset: FocusPreset,
        durationMinutes: Int = preset.defaultMinutes,
        taskId: String? = null,
        taskTitle: String? = null,
        habitId: String? = null,
        energyBefore: EnergyLevel? = null,
        phase: SessionPhase = SessionPhase.FOCUS
    ): FocusSession {
        val nowUtc = clock.currentTimeUtcMillis()
        val nowMonotonic = clock.monotonicTimeMillis()
        val durationMs = durationMinutes * 60 * 1000L

        lastObservedUtc = nowUtc
        lastObservedMonotonic = nowMonotonic
        FocusSession.SystemTimeSnapshot = nowUtc

        val sessionId = "session-${nowUtc}"
        val session = FocusSession(
            id = sessionId,
            taskId = taskId,
            taskTitleSnapshot = taskTitle,
            habitId = habitId,
            preset = preset,
            status = SessionStatus.RUNNING,
            phase = phase,
            startedAtUtc = nowUtc,
            plannedDurationMs = durationMs,
            accumulatedPausedMs = 0L,
            pausedAtUtc = null,
            expectedEndAtUtc = nowUtc + durationMs,
            energyBefore = energyBefore,
            timingConfidence = TimingConfidence.ACCURATE
        )

        // 1. Persist state transactionally before UI updates
        sessionRepository.saveSession(session)
        _currentSession.value = session

        // 2. Schedule notification for session deadline
        notificationScheduler.scheduleSessionCompletion(
            sessionId = session.id,
            title = notificationStrings().notifSessionTitle,
            body = notificationStrings().notifSessionBody,
            channelName = notificationStrings().sessionChannelName,
            channelDescription = notificationStrings().sessionChannelDesc,
            triggerAfterMs = durationMs
        )

        // 3. Trigger App Blocking if enabled
        val blockingConfig = appBlockingRepository.getConfig()
        if (blockingConfig.isEnabled && blockingConfig.selectedApps.isNotEmpty()) {
            blockingManager.startBlocking(
                packageNames = blockingConfig.selectedApps.map { it.packageName },
                durationMs = durationMs
            )
        }

        return session
    }

    suspend fun pauseSession(): FocusSession? {
        val session = _currentSession.value ?: sessionRepository.getActiveSession() ?: return null
        if (session.status != SessionStatus.RUNNING) return session

        val nowUtc = clock.currentTimeUtcMillis()
        val updated = session.copy(
            status = SessionStatus.PAUSED,
            pausedAtUtc = nowUtc
        )

        sessionRepository.saveSession(updated)
        _currentSession.value = updated

        // Cancel scheduled notification while paused
        notificationScheduler.cancelSessionNotification(session.id)
        return updated
    }

    suspend fun resumeSession(): FocusSession? {
        val session = _currentSession.value ?: sessionRepository.getActiveSession() ?: return null
        if (session.status != SessionStatus.PAUSED) return session

        val nowUtc = clock.currentTimeUtcMillis()
        val pausedAt = session.pausedAtUtc ?: nowUtc
        val additionalPauseMs = maxOf(0L, nowUtc - pausedAt)
        val newAccumulatedPausedMs = session.accumulatedPausedMs + additionalPauseMs
        val remainingMs = maxOf(0L, session.plannedDurationMs - ((nowUtc - session.startedAtUtc) - newAccumulatedPausedMs))

        val updated = session.copy(
            status = SessionStatus.RUNNING,
            accumulatedPausedMs = newAccumulatedPausedMs,
            pausedAtUtc = null,
            expectedEndAtUtc = nowUtc + remainingMs
        )

        sessionRepository.saveSession(updated)
        _currentSession.value = updated

        // Reschedule notification with remaining duration
        if (remainingMs > 0) {
            notificationScheduler.scheduleSessionCompletion(
                sessionId = session.id,
                title = notificationStrings().notifSessionTitle,
                body = notificationStrings().notifSessionBody,
                channelName = notificationStrings().sessionChannelName,
                channelDescription = notificationStrings().sessionChannelDesc,
                triggerAfterMs = remainingMs
            )
        }

        return updated
    }

    /**
     * Natural completion. The single place that counts a pomodoro for the session's task:
     * only a RUNNING -> COMPLETED transition counts, so repeated/concurrent calls count once.
     */
    suspend fun completeSession(energyAfter: EnergyLevel? = null): FocusSession? = completeMutex.withLock {
        val session = _currentSession.value ?: sessionRepository.getActiveSession() ?: return@withLock null
        if (session.status != SessionStatus.RUNNING) return@withLock null
        val nowUtc = clock.currentTimeUtcMillis()

        val updated = session.copy(
            status = SessionStatus.COMPLETED,
            endedAtUtc = nowUtc,
            energyAfter = energyAfter
        )

        sessionRepository.saveSession(updated)
        _currentSession.value = null

        notificationScheduler.cancelSessionNotification(session.id)
        blockingManager.stopBlocking()

        session.taskId?.let { taskRepository.incrementSessionCount(it, (session.plannedDurationMs / 60_000L).toInt()) }
        session.habitId?.let { habitRepository?.incrementHabitStreak(it) }

        updated
    }

    suspend fun endSessionEarly(energyAfter: EnergyLevel? = null): FocusSession? {
        val session = _currentSession.value ?: sessionRepository.getActiveSession() ?: return null
        val nowUtc = clock.currentTimeUtcMillis()

        // Time spent paused right before ending must not count as focus time.
        val pendingPauseMs = if (session.status == SessionStatus.PAUSED) {
            maxOf(0L, nowUtc - (session.pausedAtUtc ?: nowUtc))
        } else 0L

        val updated = session.copy(
            status = SessionStatus.ENDED_EARLY,
            endedAtUtc = nowUtc,
            accumulatedPausedMs = session.accumulatedPausedMs + pendingPauseMs,
            pausedAtUtc = null,
            energyAfter = energyAfter
        )

        sessionRepository.saveSession(updated)
        _currentSession.value = null

        notificationScheduler.cancelSessionNotification(session.id)
        blockingManager.stopBlocking()

        return updated
    }

    suspend fun discardSession(): FocusSession? {
        val session = _currentSession.value ?: sessionRepository.getActiveSession() ?: return null
        val updated = session.copy(status = SessionStatus.DISCARDED)

        sessionRepository.saveSession(updated)
        _currentSession.value = null

        notificationScheduler.cancelSessionNotification(session.id)
        blockingManager.stopBlocking()

        return updated
    }

    /**
     * Called on each UI frame / tick (derived UI state, does NOT write to database each second).
     */
    fun onTick(): Long {
        val nowUtc = clock.currentTimeUtcMillis()
        val nowMonotonic = clock.monotonicTimeMillis()

        FocusSession.SystemTimeSnapshot = nowUtc

        // Check for clock jumps
        val session = _currentSession.value
        if (session != null && session.status == SessionStatus.RUNNING) {
            if (clock.isClockJumpDetected(lastObservedUtc, lastObservedMonotonic)) {
                val updated = session.copy(
                    timingConfidence = TimingConfidence.ESTIMATED_AFTER_CLOCK_JUMP
                )
                _currentSession.value = updated
                // Asynchronously or immediately persist updated confidence
                sessionRepository.saveSession(updated)
            }
        }

        lastObservedUtc = nowUtc
        lastObservedMonotonic = nowMonotonic

        return session?.calculateRemainingMs(nowUtc) ?: 0L
    }

    fun calculateRemainingMs(session: FocusSession): Long {
        val nowUtc = clock.currentTimeUtcMillis()
        FocusSession.SystemTimeSnapshot = nowUtc
        return session.calculateRemainingMs(nowUtc)
    }

    /**
     * Synchronizes and restores active session from persistence.
     */
    suspend fun reconcileActiveSession(): FocusSession? {
        val active = sessionRepository.getActiveSession() ?: return null
        val nowUtc = clock.currentTimeUtcMillis()

        FocusSession.SystemTimeSnapshot = nowUtc

        if (active.status == SessionStatus.RUNNING) {
            val remainingMs = active.calculateRemainingMs(nowUtc)
            if (remainingMs <= 0) {
                // Completed while backgrounded
                val completed = active.copy(
                    status = SessionStatus.COMPLETED,
                    endedAtUtc = active.expectedEndAtUtc
                )
                sessionRepository.saveSession(completed)
                _currentSession.value = null
                blockingManager.stopBlocking()
                return completed
            }
        }

        _currentSession.value = active
        return active
    }
}
