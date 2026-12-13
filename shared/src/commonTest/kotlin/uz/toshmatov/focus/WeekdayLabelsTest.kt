package uz.toshmatov.focus

import kotlinx.datetime.DayOfWeek
import uz.toshmatov.focus.core.localization.AppLanguage
import uz.toshmatov.focus.core.localization.getStrings
import uz.toshmatov.focus.core.localization.weekdayShort
import kotlin.test.Test
import kotlin.test.assertEquals

class WeekdayLabelsTest {

    private fun labels(language: AppLanguage, newAlphabet: Boolean = false) =
        DayOfWeek.entries.map { getStrings(language, newAlphabet).weekdayShort(it) }

    @Test
    fun everyLanguageGivesSevenUniqueLabels() {
        listOf(
            labels(AppLanguage.UZ),
            labels(AppLanguage.UZ, newAlphabet = true),
            labels(AppLanguage.RU),
            labels(AppLanguage.EN)
        ).forEach { list ->
            assertEquals(7, list.size)
            assertEquals(7, list.toSet().size, list.toString())
        }
    }

    @Test
    fun mondayFirst() {
        assertEquals("Du", labels(AppLanguage.UZ).first())
        assertEquals("Пн", labels(AppLanguage.RU).first())
        assertEquals("Mon", labels(AppLanguage.EN).first())
    }

    @Test
    fun newAlphabetLabels() {
        assertEquals(listOf("Du", "Se", "Ç", "Pa", "Ju", "Ş", "Ya"), labels(AppLanguage.UZ, newAlphabet = true))
    }
}
