package uz.toshmatov.focus.feature.mahalla

import uz.toshmatov.focus.core.localization.EnglishStrings
import uz.toshmatov.focus.core.localization.FocusStrings
import uz.toshmatov.focus.core.localization.RussianStrings
import uz.toshmatov.focus.core.localization.UzbekNewAlphabetStrings
import uz.toshmatov.focus.core.localization.toNewUzbekAlphabet

/**
 * Texts of the mahalla map. Kept out of [FocusStrings] on purpose: that data class sits exactly at the
 * JVM limit of 255 constructor arguments, so one more field breaks it.
 */
data class MahallaStrings(
    val mapHint: String,
    val nextPlot: String,
    val mapDescription: String
)

private val UzbekMahallaStrings = MahallaStrings(
    mapHint = "Xaritani suring, binoni bosing",
    nextPlot = "Keyingi bino shu yerda quriladi",
    mapDescription = "Mahalla xaritasi"
)

private val UzbekNewMahallaStrings = MahallaStrings(
    mapHint = UzbekMahallaStrings.mapHint.toNewUzbekAlphabet(),
    nextPlot = UzbekMahallaStrings.nextPlot.toNewUzbekAlphabet(),
    mapDescription = UzbekMahallaStrings.mapDescription.toNewUzbekAlphabet()
)

private val RussianMahallaStrings = MahallaStrings(
    mapHint = "Двигайте карту, нажмите на здание",
    nextPlot = "Здесь появится следующее здание",
    mapDescription = "Карта махалли"
)

private val EnglishMahallaStrings = MahallaStrings(
    mapHint = "Drag the map, tap a building",
    nextPlot = "Your next building rises here",
    mapDescription = "Mahalla map"
)

/** Picks the set matching the app strings currently provided (same language and alphabet). */
val FocusStrings.mahalla: MahallaStrings
    get() = when {
        this === RussianStrings -> RussianMahallaStrings
        this === EnglishStrings -> EnglishMahallaStrings
        this === UzbekNewAlphabetStrings -> UzbekNewMahallaStrings
        else -> UzbekMahallaStrings
    }
