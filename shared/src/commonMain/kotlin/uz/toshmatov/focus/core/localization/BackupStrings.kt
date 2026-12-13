package uz.toshmatov.focus.core.localization

import uz.toshmatov.focus.core.brand.AppBrand
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import uz.toshmatov.focus.domain.backup.BackupError

/**
 * Texts of the Settings data-backup card and its import confirmation. Kept out of [FocusStrings] on purpose: that
 * data class sits at the JVM limit of 255 constructor arguments. [confirmMessageTemplate] carries `{tasks}`,
 * `{habits}` and `{sessions}` placeholders.
 */
data class BackupStrings(
    val title: String,
    val description: String,
    val exportAction: String,
    val importAction: String,
    val exportDone: String,
    val importDone: String,
    val confirmTitle: String,
    val confirmMessageTemplate: String,
    val confirmAction: String,
    val cancel: String,
    val errorNotBackup: String,
    val errorCorrupt: String,
    val errorTooNew: String,
    val errorUnreadable: String,
    val errorExport: String
) {
    fun confirmMessage(tasks: Int, habits: Int, sessions: Int): String =
        confirmMessageTemplate
            .replace("{tasks}", tasks.toString())
            .replace("{habits}", habits.toString())
            .replace("{sessions}", sessions.toString())

    fun errorText(error: BackupError): String = when (error) {
        BackupError.NOT_A_BACKUP -> errorNotBackup
        BackupError.CORRUPT -> errorCorrupt
        BackupError.TOO_NEW -> errorTooNew
        BackupError.UNREADABLE -> errorUnreadable
    }

    internal fun convert(f: (String) -> String) = BackupStrings(
        f(title), f(description), f(exportAction), f(importAction), f(exportDone), f(importDone), f(confirmTitle),
        f(confirmMessageTemplate), f(confirmAction), f(cancel), f(errorNotBackup), f(errorCorrupt), f(errorTooNew),
        f(errorUnreadable), f(errorExport)
    )
}

private val UzbekBackupStrings = BackupStrings(
    title = "Zaxira nusxa",
    description = "Barcha odatlar, vazifalar, sessiyalar va sozlamalarni bitta JSON faylga saqlang yoki shu fayldan tiklang",
    exportAction = "Maʼlumotlarni eksport qilish",
    importAction = "Import qilish",
    exportDone = "Zaxira nusxa saqlandi",
    importDone = "Maʼlumotlar tiklandi",
    confirmTitle = "Maʼlumotlarni almashtirasizmi?",
    confirmMessageTemplate = "Hozirgi barcha odat, vazifa, sessiya va sozlamalar fayldagilar bilan almashtiriladi: {habits} ta odat, {tasks} ta vazifa, {sessions} ta sessiya. Bu amalni qaytarib boʻlmaydi.",
    confirmAction = "Almashtirish",
    cancel = "Bekor qilish",
    errorNotBackup = "Bu ${AppBrand.APP_NAME} zaxira fayli emas. Maʼlumotlaringiz oʻzgarmadi.",
    errorCorrupt = "Fayl shikastlangan yoki toʻliq emas. Maʼlumotlaringiz oʻzgarmadi.",
    errorTooNew = "Fayl ilovaning yangiroq versiyasida yaratilgan. Ilovani yangilang. Maʼlumotlaringiz oʻzgarmadi.",
    errorUnreadable = "Faylni oʻqib boʻlmadi. Maʼlumotlaringiz oʻzgarmadi.",
    errorExport = "Zaxira nusxani saqlab boʻlmadi"
)

private val RussianBackupStrings = BackupStrings(
    title = "Резервная копия",
    description = "Сохраните все привычки, задачи, сессии и настройки в один JSON-файл или восстановите их из такого файла",
    exportAction = "Экспорт данных",
    importAction = "Импорт",
    exportDone = "Резервная копия сохранена",
    importDone = "Данные восстановлены",
    confirmTitle = "Заменить данные?",
    confirmMessageTemplate = "Все текущие привычки, задачи, сессии и настройки будут заменены данными из файла: привычек {habits}, задач {tasks}, сессий {sessions}. Это нельзя отменить.",
    confirmAction = "Заменить",
    cancel = "Отмена",
    errorNotBackup = "Это не файл резервной копии ${AppBrand.APP_NAME}. Ваши данные не изменены.",
    errorCorrupt = "Файл повреждён или неполон. Ваши данные не изменены.",
    errorTooNew = "Файл создан более новой версией приложения. Обновите приложение. Ваши данные не изменены.",
    errorUnreadable = "Не удалось прочитать файл. Ваши данные не изменены.",
    errorExport = "Не удалось сохранить резервную копию"
)

private val EnglishBackupStrings = BackupStrings(
    title = "Backup",
    description = "Save all your habits, tasks, sessions and settings to one JSON file, or restore them from such a file",
    exportAction = "Export data",
    importAction = "Import",
    exportDone = "Backup saved",
    importDone = "Data restored",
    confirmTitle = "Replace your data?",
    confirmMessageTemplate = "Everything you have now (habits, tasks, sessions and settings) will be replaced by the file: {habits} habits, {tasks} tasks, {sessions} sessions. This cannot be undone.",
    confirmAction = "Replace",
    cancel = "Cancel",
    errorNotBackup = "This is not a ${AppBrand.APP_NAME} backup file. Your data was not changed.",
    errorCorrupt = "The file is damaged or incomplete. Your data was not changed.",
    errorTooNew = "The file was made by a newer version of the app. Please update the app. Your data was not changed.",
    errorUnreadable = "The file could not be read. Your data was not changed.",
    errorExport = "The backup could not be saved"
)

fun getBackupStrings(language: AppLanguage, uzbekNewAlphabet: Boolean = false): BackupStrings =
    when (language) {
        AppLanguage.UZ -> if (uzbekNewAlphabet) UzbekBackupStrings.convert(String::toNewUzbekAlphabet) else UzbekBackupStrings
        AppLanguage.RU -> RussianBackupStrings
        AppLanguage.EN -> EnglishBackupStrings
    }

@Composable
fun rememberBackupStrings(): BackupStrings {
    val language = LocalLanguageSelection.current
    return remember(language) { getBackupStrings(language.language, language.uzbekNewAlphabet) }
}
