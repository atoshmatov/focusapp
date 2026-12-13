package uz.toshmatov.focus.platform

/**
 * Moves the backup JSON in and out of the app through the OS: Android uses the Storage Access Framework
 * (CreateDocument / OpenDocument), iOS the share sheet (UIActivityViewController) and the document picker.
 */
interface BackupFileHandler {
    /** Lets the user save / share [content] as [fileName]. Returns true when it was saved or shared. */
    suspend fun export(fileName: String, content: String): Boolean

    /** Lets the user pick a backup file and returns its text; null when cancelled. Throws if the file cannot be read. */
    suspend fun pick(): String?
}

expect fun createPlatformBackupFileHandler(): BackupFileHandler

/** Largest backup file the app will read into memory. Real backups are a few hundred KB. */
const val MAX_BACKUP_BYTES = 20 * 1024 * 1024
