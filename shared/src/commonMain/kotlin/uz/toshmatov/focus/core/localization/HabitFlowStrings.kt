package uz.toshmatov.focus.core.localization

/**
 * Texts of the add-habit flow. Kept out of [FocusStrings] on purpose: that data class sits at the JVM limit
 * of 255 method arguments (see [HabitIconStrings]); one more field makes the class unloadable.
 */
data class HabitFlowStrings(
    val saveAndStart: String,
    val addHabitSubtitle: String
) {
    internal fun convert(f: (String) -> String) = HabitFlowStrings(f(saveAndStart), f(addHabitSubtitle))
}

private val UzbekHabitFlowStrings = HabitFlowStrings("Saqlab, boshlash", "Nom, vaqt va ikonka tanlang")
private val RussianHabitFlowStrings = HabitFlowStrings("Сохранить и начать", "Название, время и иконка")
private val EnglishHabitFlowStrings = HabitFlowStrings("Save and start", "Pick a name, time and icon")

fun getHabitFlowStrings(language: AppLanguage, uzbekNewAlphabet: Boolean = false): HabitFlowStrings =
    when (language) {
        AppLanguage.UZ -> if (uzbekNewAlphabet) UzbekHabitFlowStrings.convert(String::toNewUzbekAlphabet) else UzbekHabitFlowStrings
        AppLanguage.RU -> RussianHabitFlowStrings
        AppLanguage.EN -> EnglishHabitFlowStrings
    }
