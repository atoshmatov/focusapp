package uz.toshmatov.focus.core.localization

import uz.toshmatov.focus.core.design.icon.HabitIconCategory

/**
 * Texts of the habit icon picker. Kept out of [FocusStrings] on purpose: that data class sits exactly at the
 * JVM limit of 255 method arguments (its generated copy$default), so one more field breaks it.
 */
data class HabitIconStrings(
    val sectionTitle: String,
    val health: String,
    val mind: String,
    val learning: String,
    val sport: String,
    val home: String,
    val creative: String,
    val social: String,
    val faith: String,
    val work: String
) {
    fun category(category: HabitIconCategory): String = when (category) {
        HabitIconCategory.HEALTH -> health
        HabitIconCategory.MIND -> mind
        HabitIconCategory.LEARNING -> learning
        HabitIconCategory.SPORT -> sport
        HabitIconCategory.HOME -> home
        HabitIconCategory.CREATIVE -> creative
        HabitIconCategory.SOCIAL -> social
        HabitIconCategory.FAITH -> faith
        HabitIconCategory.WORK -> work
    }

    internal fun convert(f: (String) -> String) = HabitIconStrings(
        sectionTitle = f(sectionTitle),
        health = f(health),
        mind = f(mind),
        learning = f(learning),
        sport = f(sport),
        home = f(home),
        creative = f(creative),
        social = f(social),
        faith = f(faith),
        work = f(work)
    )
}

private val UzbekHabitIconStrings = HabitIconStrings(
    sectionTitle = "Ikonka",
    health = "Sogʻliq",
    mind = "Ruhiyat",
    learning = "Oʻrganish",
    sport = "Sport",
    home = "Uy va hayot",
    creative = "Ijod",
    social = "Yaqinlar",
    faith = "Ibodat",
    work = "Ish"
)

private val RussianHabitIconStrings = HabitIconStrings(
    sectionTitle = "Иконка",
    health = "Здоровье",
    mind = "Разум",
    learning = "Учёба",
    sport = "Спорт",
    home = "Дом и быт",
    creative = "Творчество",
    social = "Близкие",
    faith = "Вера",
    work = "Работа"
)

private val EnglishHabitIconStrings = HabitIconStrings(
    sectionTitle = "Icon",
    health = "Health",
    mind = "Mind",
    learning = "Learning",
    sport = "Sport",
    home = "Home & life",
    creative = "Creative",
    social = "People",
    faith = "Faith",
    work = "Work"
)

fun getHabitIconStrings(language: AppLanguage, uzbekNewAlphabet: Boolean = false): HabitIconStrings =
    when (language) {
        AppLanguage.UZ -> if (uzbekNewAlphabet) {
            UzbekHabitIconStrings.convert(String::toNewUzbekAlphabet)
        } else {
            UzbekHabitIconStrings
        }
        AppLanguage.RU -> RussianHabitIconStrings
        AppLanguage.EN -> EnglishHabitIconStrings
    }
