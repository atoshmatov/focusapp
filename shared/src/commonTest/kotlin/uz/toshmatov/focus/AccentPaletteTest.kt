package uz.toshmatov.focus

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import uz.toshmatov.focus.core.design.theme.AccentPalette
import uz.toshmatov.focus.core.design.theme.PaletteTones
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AccentPaletteTest {

    /** WCAG contrast ratio of two opaque colours. */
    private fun contrast(a: Color, b: Color): Double {
        val l1 = a.luminance().toDouble()
        val l2 = b.luminance().toDouble()
        return (maxOf(l1, l2) + 0.05) / (minOf(l1, l2) + 0.05)
    }

    private fun PaletteTones.pairs(): List<Triple<String, Color, Color>> = listOf(
        Triple("ink/background", ink, background),
        Triple("ink/surface", ink, surface),
        Triple("ink/surfaceVariant", ink, surfaceVariant),
        Triple("inkSoft/background", inkSoft, background),
        Triple("inkSoft/surface", inkSoft, surface),
        Triple("inkSoft/surfaceVariant", inkSoft, surfaceVariant),
        Triple("accent/background", accent, background),
        Triple("accent/surface", accent, surface),
        Triple("accent/accentContainer", accent, accentContainer),
        Triple("onAccent/accent", onAccent, accent),
        Triple("onPrimary/primary", onPrimary, primary),
        Triple("primary/surface", primary, surface),
        Triple("ink/accentContainer", ink, accentContainer),
        Triple("ink/accentSubtle", ink, accentSubtle)
    )

    @Test
    fun everyPaletteIsReadableInBothBrightnesses() {
        for (palette in AccentPalette.entries) for (dark in listOf(false, true)) {
            for ((name, fg, bg) in palette.tones(dark).pairs()) {
                val ratio = contrast(fg, bg)
                assertTrue(ratio >= 4.5, "${palette.id} dark=$dark $name contrast $ratio < 4.5")
            }
        }
    }

    @Test
    fun darkModesAreDark_lightModesAreLight() {
        for (palette in AccentPalette.entries) {
            assertTrue(palette.dark.background.luminance() < 0.1f, "${palette.id} dark bg")
            assertTrue(palette.light.background.luminance() > 0.8f, "${palette.id} light bg")
        }
    }

    @Test
    fun lookupByIdFallsBackToCalm() {
        assertEquals(AccentPalette.OCEAN, AccentPalette.fromId("ocean"))
        assertEquals(AccentPalette.CALM, AccentPalette.fromId("nonsense"))
        assertEquals(AccentPalette.CALM, AccentPalette.fromId(null))
        assertEquals(AccentPalette.entries.size, AccentPalette.entries.map { it.id }.toSet().size)
    }
}
