package uz.toshmatov.focus.domain.backup

import kotlinx.serialization.Serializable
import uz.toshmatov.focus.domain.model.FocusSession
import uz.toshmatov.focus.domain.model.HabitCompletion
import uz.toshmatov.focus.domain.model.HabitItem
import uz.toshmatov.focus.domain.model.TaskItem
import uz.toshmatov.focus.domain.model.UserPreferences

/**
 * Everything the user created, in one JSON file. Bump [CURRENT_VERSION] on any change a v1 reader cannot handle;
 * older files stay readable because every data class defaults its new fields.
 */
@Serializable
data class BackupFile(
    val format: String = FORMAT,
    val version: Int = CURRENT_VERSION,
    val exportedAtUtc: Long,
    val preferences: UserPreferences,
    val tasks: List<TaskItem>,
    val habits: List<HabitItem>,
    val habitCompletions: List<HabitCompletion>,
    /** Finished sessions (completed or ended early). A session still running is not part of a backup. */
    val sessions: List<FocusSession>
) {
    companion object {
        const val FORMAT = "focusapp-backup"
        const val CURRENT_VERSION = 1
    }
}

enum class BackupError {
    /** Not JSON, or JSON that is not a Tomatree backup. */
    NOT_A_BACKUP,
    /** A Tomatree backup that is damaged: truncated, missing parts, wrong types, broken ids. */
    CORRUPT,
    /** Written by a newer app version than this one understands. */
    TOO_NEW,
    /** The file could not be read at all. */
    UNREADABLE
}

sealed interface BackupParseResult {
    data class Valid(val backup: BackupFile) : BackupParseResult
    data class Invalid(val error: BackupError) : BackupParseResult
}
