package uz.toshmatov.focus.platform

/**
 * Delegates to the Activity-result launchers that [AndroidPlatformContext] receives from MainActivity (they can only
 * be registered by the Activity, before it starts).
 */
class AndroidBackupFileHandler : BackupFileHandler {
    override suspend fun export(fileName: String, content: String): Boolean =
        AndroidPlatformContext.backupExporter?.invoke(fileName, content) ?: false

    override suspend fun pick(): String? = AndroidPlatformContext.backupImporter?.invoke()
}

actual fun createPlatformBackupFileHandler(): BackupFileHandler = AndroidBackupFileHandler()
