package uz.toshmatov.focus.core.localization

import uz.toshmatov.focus.core.design.theme.AccentPalette

/** In-app texts of the colour-palette picker. Separate from [FocusStrings] (255-argument JVM limit). */
data class ThemeStrings(
    val accentTitle: String,
    val calm: String,
    val sage: String,
    val ocean: String,
    val sunset: String,
    val lavender: String
) {
    fun mapAll(f: (String) -> String) = ThemeStrings(f(accentTitle), f(calm), f(sage), f(ocean), f(sunset), f(lavender))

    fun nameOf(palette: AccentPalette): String = when (palette) {
        AccentPalette.CALM -> calm
        AccentPalette.SAGE -> sage
        AccentPalette.OCEAN -> ocean
        AccentPalette.SUNSET -> sunset
        AccentPalette.LAVENDER -> lavender
    }
}

private val UzbekThemeStrings = ThemeStrings(
    accentTitle = "Rang palitrasi",
    calm = "Sokin",
    sage = "Shalfey",
    ocean = "Okean",
    sunset = "Shafaq",
    lavender = "Lavanda"
)

private val RussianThemeStrings = ThemeStrings(
    accentTitle = "Цветовая палитра",
    calm = "Спокойная",
    sage = "Шалфей",
    ocean = "Океан",
    sunset = "Закат",
    lavender = "Лаванда"
)

private val EnglishThemeStrings = ThemeStrings(
    accentTitle = "Colour palette",
    calm = "Calm",
    sage = "Sage",
    ocean = "Ocean",
    sunset = "Sunset",
    lavender = "Lavender"
)

private val UzbekNewThemeStrings = UzbekThemeStrings.mapAll { it.toNewUzbekAlphabet() }

val FocusStrings.themes: ThemeStrings
    get() = when {
        this === RussianStrings -> RussianThemeStrings
        this === EnglishStrings -> EnglishThemeStrings
        this === UzbekNewAlphabetStrings -> UzbekNewThemeStrings
        else -> UzbekThemeStrings
    }
