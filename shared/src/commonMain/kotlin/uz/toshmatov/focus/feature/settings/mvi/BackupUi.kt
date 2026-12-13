package uz.toshmatov.focus.feature.settings.mvi

import uz.toshmatov.focus.domain.backup.BackupError
import uz.toshmatov.focus.domain.backup.BackupFile

/** Result line shown in the Settings backup card. */
sealed interface BackupStatus {
    data object None : BackupStatus
    data object ExportDone : BackupStatus
    data object ExportFailed : BackupStatus
    data object ImportDone : BackupStatus
    data class ImportFailed(val error: BackupError) : BackupStatus
}

/** A parsed, valid file waiting for the user to confirm the replacement. */
data class PendingImport(val backup: BackupFile) {
    val tasks: Int get() = backup.tasks.size
    val habits: Int get() = backup.habits.size
    val sessions: Int get() = backup.sessions.size
}
