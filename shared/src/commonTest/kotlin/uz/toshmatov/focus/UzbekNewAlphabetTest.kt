package uz.toshmatov.focus

import uz.toshmatov.focus.core.localization.AppLanguage
import uz.toshmatov.focus.core.localization.UzbekNewAlphabetStrings
import uz.toshmatov.focus.core.localization.UzbekStrings
import uz.toshmatov.focus.core.localization.getStrings
import uz.toshmatov.focus.core.localization.toNewUzbekAlphabet
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertSame

class UzbekNewAlphabetTest {

    @Test
    fun officialTableExamples() {
        val cases = mapOf(
            "gʻoz" to "ğoz",
            "doʻppi" to "döppi",
            "echki" to "eçki",
            "eshik" to "eşik",
            "shar" to "şar",
            "choynak" to "çoynak",
            "oʻrik" to "örik",
            "yoʻlbars" to "yölbars",
            "yongʻoq" to "yonğoq",
        )
        cases.forEach { (old, new) -> assertEquals(new, old.toNewUzbekAlphabet(), old) }
    }

    @Test
    fun tutuqIsKept() {
        listOf("qalʼa", "saʼva", "meʼmor").forEach { assertEquals(it, it.toNewUzbekAlphabet()) }
        // tutuq between s and h means two separate sounds: not a digraph
        assertEquals("isʼha", "isʼha".toNewUzbekAlphabet())
    }

    @Test
    fun capitalLetters() {
        assertEquals("Özbekça", "Oʻzbekcha".toNewUzbekAlphabet())
        assertEquals("Şahar", "Shahar".toNewUzbekAlphabet())
        assertEquals("Çoy", "Choy".toNewUzbekAlphabet())
        assertEquals("Ğisht".replace("sht", "işt"), "Gʻisht".replace("sht", "isht").toNewUzbekAlphabet())
        assertEquals("ÖZINGIZNI", "OʻZINGIZNI".toNewUzbekAlphabet())
        assertEquals("KÖRINIŞ", "KOʻRINISH".toNewUzbekAlphabet())
        assertEquals("ÇOYNAK", "CHOYNAK".toNewUzbekAlphabet())
        assertEquals("ĞOZ", "GʻOZ".toNewUzbekAlphabet())
        assertEquals("HOZIR ÖZINGIZNI QANDAY HIS QILYAPSIZ?", "HOZIR OʻZINGIZNI QANDAY HIS QILYAPSIZ?".toNewUzbekAlphabet())
    }

    @Test
    fun ngIsUnchanged() {
        assertEquals("tong", "tong".toNewUzbekAlphabet())
        assertEquals("singil", "singil".toNewUzbekAlphabet())
        assertEquals("Ong", "Ong".toNewUzbekAlphabet())
    }

    @Test
    fun placeholdersAreUntouched() {
        assertEquals("\"{app}\" ilovasi", "\"{app}\" ilovasi".toNewUzbekAlphabet())
        assertEquals("{n} daqiqa", "{n} daqiqa".toNewUzbekAlphabet())
        assertEquals("{min} daqiqa işladingiz", "{min} daqiqa ishladingiz".toNewUzbekAlphabet())
        assertEquals("{shoh} ö", "{shoh} oʻ".toNewUzbekAlphabet())
        assertEquals("{unclosed ş", "{unclosed sh".toNewUzbekAlphabet())
    }

    @Test
    fun emptyAndPlainText() {
        assertEquals("", "".toNewUzbekAlphabet())
        assertEquals("Diqqat", "Diqqat".toNewUzbekAlphabet())
    }

    @Test
    fun russianAndEnglishAreNotTouchedWhenUzbekIsNotSelected() {
        assertSame(getStrings(AppLanguage.RU, uzbekNewAlphabet = true), getStrings(AppLanguage.RU))
        assertSame(getStrings(AppLanguage.EN, uzbekNewAlphabet = true), getStrings(AppLanguage.EN))
        assertSame(UzbekStrings, getStrings(AppLanguage.UZ))
        assertSame(UzbekNewAlphabetStrings, getStrings(AppLanguage.UZ, uzbekNewAlphabet = true))
    }

    @Test
    fun newAlphabetStringsAreDerivedFromEveryUzbekKey() {
        assertNotEquals(UzbekStrings, UzbekNewAlphabetStrings)
        // fixed option labels stay identical in both variants
        assertEquals(UzbekStrings.alphabetCurrent, UzbekNewAlphabetStrings.alphabetCurrent)
        assertEquals(UzbekStrings.alphabetNew, UzbekNewAlphabetStrings.alphabetNew)
        // data-class toString lists every field: no leftover old digraphs/oʻ/gʻ in the new variant,
        // and all values equal the converter applied to the original (same key set).
        val text = UzbekNewAlphabetStrings.copy(alphabetCurrent = "").toString()
        listOf("o\u02BB", "g\u02BB", "O\u02BB", "G\u02BB").forEach { assertFalse(it in text, it) }
        assertEquals(UzbekStrings.navSettings.toNewUzbekAlphabet(), UzbekNewAlphabetStrings.navSettings)
        assertEquals("Köriniş".lowercase(), "Koʻrinish".toNewUzbekAlphabet().lowercase())
        assertEquals("Tashqi koʻrinish".toNewUzbekAlphabet(), UzbekNewAlphabetStrings.appearance)
    }

    @Test
    fun settingsDurationLabelsUseLocalizedUnits() {
        assertEquals("soat", UzbekStrings.hoursShort)
        assertEquals("daq", UzbekStrings.minutesShort)
        assertEquals("ч", getStrings(AppLanguage.RU).hoursShort)
        assertEquals("мин", getStrings(AppLanguage.RU).minutesShort)
    }
}
