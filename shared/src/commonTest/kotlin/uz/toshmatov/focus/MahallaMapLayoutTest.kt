package uz.toshmatov.focus

import uz.toshmatov.focus.core.design.components.BuildingLook
import uz.toshmatov.focus.core.design.components.stableSeed
import uz.toshmatov.focus.domain.model.BuildingType
import uz.toshmatov.focus.feature.mahalla.MahallaBuildingItem
import uz.toshmatov.focus.feature.mahalla.MahallaTreeItem
import uz.toshmatov.focus.feature.mahalla.layoutMahalla
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class MahallaMapLayoutTest {

    private fun building(i: Int) = MahallaBuildingItem(
        sessionId = "session-$i", type = BuildingType.TEA_HOUSE, progress = 1f,
        focusMinutes = 25, startedAtUtc = 1_700_000_000_000L + i * 3_600_000L
    )

    private fun tree(i: Int) = MahallaTreeItem(habitId = "habit-${i % 3}", date = "2026-01-${(i / 3 + 1).toString().padStart(2, '0')}")

    @Test
    fun sameInputGivesSameLayoutAndLooks() {
        val items = (0 until 23).map(::building)
        val trees = (0 until 40).map(::tree)
        assertEquals(layoutMahalla(items, trees), layoutMahalla(items.shuffled(), trees.reversed()))
    }

    @Test
    fun addingABuildingNeverMovesTheOldOnes() {
        val all = (0 until 60).map(::building)
        for (n in 1 until all.size) {
            val before = layoutMahalla(all.take(n), emptyList()).buildings.associateBy { it.item.sessionId }
            val after = layoutMahalla(all.take(n + 1), emptyList()).buildings.associateBy { it.item.sessionId }
            before.forEach { (id, placed) -> assertEquals(placed, after.getValue(id), "building $id moved when #$n was added") }
            // The newcomer takes the plot that was announced as "next".
            assertEquals(layoutMahalla(all.take(n), emptyList()).nextPlot, after.getValue("session-$n").plot)
        }
    }

    @Test
    fun addingATreeNeverMovesTheOldOnes() {
        val all = (0 until 50).map(::tree)
        for (n in 1 until all.size) {
            val before = layoutMahalla(emptyList(), all.take(n)).trees.map { it.x to it.baseY }
            val after = layoutMahalla(emptyList(), all.take(n + 1)).trees.take(n).map { it.x to it.baseY }
            assertEquals(before, after)
        }
    }

    @Test
    fun tickingHabitsTodayNeverMovesTreesOfEarlierDays() {
        val past = (0 until 30).map(::tree) // days 01..10
        fun positions(trees: List<MahallaTreeItem>) =
            layoutMahalla(emptyList(), trees).trees.filter { it.item.date < "2026-01-11" }.associate { it.item.key to (it.x to it.baseY) }
        val base = positions(past)
        val today = listOf("habit-z", "habit-a", "habit-m").map { MahallaTreeItem(it, "2026-01-11") }
        // Ticked out of habitId order, then one unticked again.
        assertEquals(base, positions(past + today[0]))
        assertEquals(base, positions(past + today[0] + today[1]))
        assertEquals(base, positions(past + today))
        assertEquals(base, positions(past + today[0] + today[2]))
    }

    @Test
    fun everyBuildingHasItsOwnPlot() {
        val placed = layoutMahalla((0 until 45).map(::building), emptyList()).buildings
        assertEquals(placed.size, placed.map { it.plot }.toSet().size)
    }

    @Test
    fun emptyMahallaStillHasOneBlockAndANextPlot() {
        val map = layoutMahalla(emptyList(), emptyList())
        assertEquals(1, map.blocks.size)
        assertTrue(map.width > 0f && map.height > 0f)
    }

    @Test
    fun lookIsStablePerSessionAndVariesAcrossSessions() {
        assertEquals(BuildingLook.fromSeed(stableSeed("abc")), BuildingLook.fromSeed(stableSeed("abc")))
        // FNV-1a reference value: guards against an accidental change of the seed function.
        assertEquals(0x1A47E90B, stableSeed("abc"))
        val looks = (0 until 40).map { BuildingLook.fromSeed(stableSeed("session-$it")) }.toSet()
        assertTrue(looks.size > 30, "looks should almost never repeat, got ${looks.size}")
        assertNotEquals(BuildingLook.Default, BuildingLook.fromSeed(stableSeed("session-1")))
    }
}
