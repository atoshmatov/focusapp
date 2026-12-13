package uz.toshmatov.focus.domain.backup

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.int
import kotlinx.serialization.json.intOrNull

/** JSON <-> [BackupFile], with the format / version / sanity checks that keep a bad file away from the user's data. */
object BackupCodec {
    private val json = Json {
        ignoreUnknownKeys = true // files from a newer minor revision may carry extra fields
        encodeDefaults = true
        prettyPrint = true
    }

    fun encode(backup: BackupFile): String = json.encodeToString(BackupFile.serializer(), backup)

    fun decode(text: String): BackupParseResult {
        val root = try {
            json.parseToJsonElement(text)
        } catch (_: Exception) {
            return BackupParseResult.Invalid(BackupError.NOT_A_BACKUP)
        }
        if (root !is JsonObject) return BackupParseResult.Invalid(BackupError.NOT_A_BACKUP)
        val format = (root["format"] as? JsonPrimitive)?.takeIf { it.isString }?.content
        if (format != BackupFile.FORMAT) return BackupParseResult.Invalid(BackupError.NOT_A_BACKUP)

        val version = (root["version"] as? JsonPrimitive)?.intOrNull
            ?: return BackupParseResult.Invalid(BackupError.CORRUPT)
        if (version < 1) return BackupParseResult.Invalid(BackupError.CORRUPT)
        if (version > BackupFile.CURRENT_VERSION) return BackupParseResult.Invalid(BackupError.TOO_NEW)

        val backup = try {
            json.decodeFromJsonElement(BackupFile.serializer(), root)
        } catch (_: Exception) {
            return BackupParseResult.Invalid(BackupError.CORRUPT)
        }
        return if (backup.isSane()) BackupParseResult.Valid(backup) else BackupParseResult.Invalid(BackupError.CORRUPT)
    }

    /** Ids are what the app keys everything on: blank or repeated ones would corrupt the restored data. */
    private fun BackupFile.isSane(): Boolean =
        tasks.all { it.id.isNotBlank() } && tasks.map { it.id }.toSet().size == tasks.size &&
            habits.all { it.id.isNotBlank() } && habits.map { it.id }.toSet().size == habits.size &&
            sessions.all { it.id.isNotBlank() } && sessions.map { it.id }.toSet().size == sessions.size &&
            habitCompletions.all { it.habitId.isNotBlank() && it.date.isNotBlank() }
}
