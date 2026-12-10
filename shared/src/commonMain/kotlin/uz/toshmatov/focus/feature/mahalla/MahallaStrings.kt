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
    val mapDescription: String,
    val zoomIn: String,
    val zoomOut: String
)

private val UzbekMahallaStrings = MahallaStrings(
    mapHint = "Xaritani suring, binoni bosing",
    nextPlot = "Keyingi bino shu yerda quriladi",
    mapDescription = "Mahalla xaritasi",
    zoomIn = "Xaritani kattalashtirish",
    zoomOut = "Xaritani kichraytirish"
)

private val UzbekNewMahallaStrings = MahallaStrings(
    mapHint = UzbekMahallaStrings.mapHint.toNewUzbekAlphabet(),
    nextPlot = UzbekMahallaStrings.nextPlot.toNewUzbekAlphabet(),
    mapDescription = UzbekMahallaStrings.mapDescription.toNewUzbekAlphabet(),
    zoomIn = UzbekMahallaStrings.zoomIn.toNewUzbekAlphabet(),
    zoomOut = UzbekMahallaStrings.zoomOut.toNewUzbekAlphabet()
)

private val RussianMahallaStrings = MahallaStrings(
    mapHint = "Двигайте карту, нажмите на здание",
    nextPlot = "Здесь появится следующее здание",
    mapDescription = "Карта махалли",
    zoomIn = "Увеличить карту",
    zoomOut = "Уменьшить карту"
)

private val EnglishMahallaStrings = MahallaStrings(
    mapHint = "Drag the map, tap a building",
    nextPlot = "Your next building rises here",
    mapDescription = "Mahalla map",
    zoomIn = "Zoom in",
    zoomOut = "Zoom out"
)

/** Picks the set matching the app strings currently provided (same language and alphabet). */
val FocusStrings.mahalla: MahallaStrings
    get() = when {
        this === RussianStrings -> RussianMahallaStrings
        this === EnglishStrings -> EnglishMahallaStrings
        this === UzbekNewAlphabetStrings -> UzbekNewMahallaStrings
        else -> UzbekMahallaStrings
    }
