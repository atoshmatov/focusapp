package uz.toshmatov.focus

import uz.toshmatov.focus.core.design.icon.HabitIconCategory
import uz.toshmatov.focus.core.design.icon.HabitIcons
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HabitIconsTest {

    @Test
    fun legacyIdsResolveToThemselves() {
        listOf("book", "code", "globe", "heart", "sparkle").forEach { id ->
            assertEquals(id, HabitIcons.resolve(id).id, "legacy id $id")
        }
    }

    @Test
    fun blankNullAndUnknownFallBackToDefault() {
        assertEquals(HabitIcons.Default, HabitIcons.resolve(null))
        assertEquals(HabitIcons.Default, HabitIcons.resolve(""))
        assertEquals(HabitIcons.Default, HabitIcons.resolve("   "))
        assertEquals(HabitIcons.Default, HabitIcons.resolve("no_such_icon_42"))
        assertEquals("sparkle", HabitIcons.Default.id)
    }

    @Test
    fun idsAreCaseAndWhitespaceTolerant() {
        assertEquals("book", HabitIcons.resolve(" Book ").id)
    }

    @Test
    fun emojiMapToIcons() {
        assertEquals("book", HabitIcons.resolve("📚").id)
        assertEquals("code", HabitIcons.resolve("💻").id)
        assertEquals("globe", HabitIcons.resolve("🌍").id)
        assertEquals("heart", HabitIcons.resolve("❤️").id)
        assertEquals("sparkle", HabitIcons.resolve("✨").id)
        assertEquals("run", HabitIcons.resolve("🏃").id)
        assertEquals("water", HabitIcons.resolve("💧").id)
        assertEquals("meditation", HabitIcons.resolve("🧘").id)
    }

    @Test
    fun catalogueIsLargeUniqueAndCoversEveryCategory() {
        val ids = HabitIcons.all.map { it.id }
        assertTrue(ids.size >= 48, "expected >= 48 icons, got ${ids.size}")
        assertEquals(ids.size, ids.toSet().size, "duplicate icon ids")
        HabitIconCategory.entries.forEach { cat ->
            assertTrue(HabitIcons.byCategory.getValue(cat).isNotEmpty(), "empty category $cat")
        }
    }
}
