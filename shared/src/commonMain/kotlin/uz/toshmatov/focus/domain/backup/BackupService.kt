package uz.toshmatov.focus.domain.backup

import uz.toshmatov.focus.domain.repository.HabitRepository
import uz.toshmatov.focus.domain.repository.PreferencesRepository
import uz.toshmatov.focus.domain.repository.SessionRepository
import uz.toshmatov.focus.domain.repository.TaskRepository
import uz.toshmatov.focus.platform.PlatformClock

/** Builds a backup from the repositories and restores one back. Parsing never touches the stored data. */
class BackupService(
    private val taskRepository: TaskRepository,
    private val habitRepository: HabitRepository,
    private val sessionRepository: SessionRepository,
    private val preferencesRepository: PreferencesRepository,
    private val clock: PlatformClock
) {
    suspend fun snapshot(): BackupFile = BackupFile(
        exportedAtUtc = clock.currentTimeUtcMillis(),
        preferences = preferencesRepository.getPreferences(),
        tasks = taskRepository.getAllTasks(),
        habits = habitRepository.getAllHabits(),
        habitCompletions = habitRepository.getAllCompletions(),
        sessions = sessionRepository.getSessionHistory()
    )

    suspend fun exportJson(): String = BackupCodec.encode(snapshot())

    fun parse(text: String): BackupParseResult = BackupCodec.decode(text)

    /** Replaces the existing tasks, habits, sessions and settings with the contents of [backup]. */
    suspend fun restore(backup: BackupFile) {
        val current = preferencesRepository.getPreferences()
        taskRepository.replaceAll(backup.tasks)
        habitRepository.replaceAll(backup.habits, backup.habitCompletions)
        sessionRepository.replaceHistory(backup.sessions)
        // The user is already past onboarding on this device; the restored file must not send them back to it.
        preferencesRepository.updatePreferences(
            backup.preferences.copy(
                isOnboardingCompleted = current.isOnboardingCompleted,
                lastAppOpenDate = current.lastAppOpenDate
            )
        )
    }

    companion object {
        fun fileName(isoDate: String) = "focusapp-backup-$isoDate.json"
    }
}
