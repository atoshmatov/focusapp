package uz.toshmatov.focus

import kotlinx.datetime.LocalDate
import uz.toshmatov.focus.domain.model.BuildingType
import uz.toshmatov.focus.feature.mahalla.DecorKind
import uz.toshmatov.focus.feature.mahalla.DecorProgress
import uz.toshmatov.focus.feature.mahalla.DecorRules
import uz.toshmatov.focus.feature.mahalla.MahallaBuildingItem
import uz.toshmatov.focus.feature.mahalla.MahallaTreeItem
import uz.toshmatov.focus.feature.mahalla.MapSpec
import uz.toshmatov.focus.feature.mahalla.currentHabitStreak
import uz.toshmatov.focus.feature.mahalla.layoutMahalla
import uz.toshmatov.focus.feature.mahalla.minuteRange
import uz.toshmatov.focus.feature.mahalla.nextUnlockAt
import uz.toshmatov.focus.feature.mahalla.progressToNext
import uz.toshmatov.focus.feature.mahalla.streakRuns
import uz.toshmatov.focus.feature.mahalla.unlockedCount
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MahallaDecorTest {

    private fun building(i: Int) = MahallaBuildingItem(
        sessionId = "session-$i", type = BuildingType.HOUSE, progress = 1f,
        focusMinutes = 15, startedAtUtc = 1_700_000_000_000L + i * 3_600_000L
    )

    private fun day(i: Int): String = LocalDate.fromEpochDays(20_000 + i).toString()

    /** One habit done on each of [days] (day offsets). */
    private fun trees(days: Iterable<Int>) = days.map { MahallaTreeItem("habit-a", day(it)) }

    @Test
    fun buildingRulesUnlockOnTheirThresholds() {
        fun count(kind: DecorKind, n: Int) = DecorRules.of(kind).unlockedCount(DecorProgress(n))
        assertEquals(0, count(DecorKind.LAMP, 2)); assertEquals(1, count(DecorKind.LAMP, 3)); assertEquals(3, count(DecorKind.LAMP, 10))
        assertEquals(0, count(DecorKind.WALL, 3)); assertEquals(1, count(DecorKind.WALL, 4)); assertEquals(2, count(DecorKind.WALL, 8))
        assertEquals(0, count(DecorKind.WELL, 4)); assertEquals(1, count(DecorKind.WELL, 5)); assertEquals(2, count(DecorKind.WELL, 10))
        assertEquals(1, count(DecorKind.BENCH, 6)); assertEquals(1, count(DecorKind.BRIDGE, 8))
        assertEquals(0, count(DecorKind.POND, 9)); assertEquals(1, count(DecorKind.POND, 10))
        assertEquals(10, DecorRules.of(DecorKind.POND).nextUnlockAt(DecorProgress(3)))
        assertEquals(20, DecorRules.of(DecorKind.POND).nextUnlockAt(DecorProgress(12)))
        assertEquals(2 to 10, DecorRules.of(DecorKind.POND).progressToNext(DecorProgress(12)))
    }

    @Test
    fun streakRulesCountEachRunAndKeepWhatABrokenRunEarned() {
        assertEquals(listOf(3, 7, 1), streakRuns(listOf(day(0), day(1), day(2), day(5), day(6), day(7), day(8), day(9), day(10), day(11), day(20))))
        assertEquals(emptyList(), streakRuns(listOf("not-a-date")))
        val beds = DecorRules.of(DecorKind.FLOWER_BED)
        assertEquals(0, beds.unlockedCount(DecorProgress(0, listOf(6))))
        assertEquals(1, beds.unlockedCount(DecorProgress(0, listOf(7))))
        assertEquals(3, beds.unlockedCount(DecorProgress(0, listOf(14, 3, 9))))
        val plane = DecorRules.of(DecorKind.PLANE_TREE)
        assertEquals(0, plane.unlockedCount(DecorProgress(0, listOf(29))))
        assertEquals(1, plane.unlockedCount(DecorProgress(0, listOf(30, 12))))
        assertEquals(4 to 7, beds.progressToNext(DecorProgress(0, listOf(11), currentStreak = 11)))
    }

    @Test
    fun currentStreakCountsUpToTodayOrYesterday() {
        val t = trees(0..4)
        assertEquals(5, currentHabitStreak(t, LocalDate.fromEpochDays(20_004)))
        assertEquals(5, currentHabitStreak(t, LocalDate.fromEpochDays(20_005)))
        assertEquals(0, currentHabitStreak(t, LocalDate.fromEpochDays(20_006)))
    }

    @Test
    fun aNewBuildingNeverMovesOrChangesOlderDecor() {
        val all = (0 until 70).map(::building)
        for (n in 0 until all.size) {
            val before = layoutMahalla(all.take(n), emptyList()).decor.toSet()
            val after = layoutMahalla(all.take(n + 1), emptyList()).decor.toSet()
            assertTrue(after.containsAll(before), "decor moved when building #$n was added")
        }
    }

    @Test
    fun aGrowingStreakNeverMovesOlderDecorOrBuildings() {
        val buildings = (0 until 12).map(::building)
        var prev = layoutMahalla(buildings, emptyList())
        for (len in 1..65) {
            val next = layoutMahalla(buildings, trees(0 until len))
            assertTrue(next.decor.containsAll(prev.decor), "decor moved at streak $len")
            assertEquals(prev.buildings, next.buildings)
            prev = next
        }
        assertEquals(9, prev.decor.count { it.kind == DecorKind.FLOWER_BED })
        assertEquals(2, prev.decor.count { it.kind == DecorKind.PLANE_TREE })
    }

    @Test
    fun decorSlotsNeverCollide() {
        val map = layoutMahalla((0 until 100).map(::building), trees(0 until 90))
        val spots = map.decor.map { Triple(it.kind, it.x, it.y) }
        assertEquals(spots.size, spots.toSet().size, "two parts of one kind share a spot")
        // Ponds and plane trees both live on junctions; never the same one.
        val junctionSpots = map.decor.filter { it.kind == DecorKind.POND || it.kind == DecorKind.PLANE_TREE }.map { it.x to it.y }
        assertEquals(junctionSpots.size, junctionSpots.toSet().size)
        // Each wall surrounds a full block, in spiral order.
        val walls = map.decor.filter { it.kind == DecorKind.WALL }
        assertEquals(25, walls.size)
        walls.forEachIndexed { i, w -> assertEquals(map.blocks[i], w.cell) }
    }

    @Test
    fun plannedPlotsFollowTheBuildOrder() {
        val all = (0 until 30).map(::building)
        for (n in 0 until all.size - MapSpec.PLAN_AHEAD) {
            val plan = layoutMahalla(all.take(n), emptyList()).upcoming
            assertEquals(MapSpec.PLAN_AHEAD, plan.size)
            assertEquals(plan.size, plan.toSet().size)
            assertEquals(layoutMahalla(all.take(n), emptyList()).nextPlot, plan.first())
            // Each planned plot is exactly where the building really goes once it is built.
            val later = layoutMahalla(all.take(n + MapSpec.PLAN_AHEAD), emptyList()).buildings.associateBy { it.item.sessionId }
            plan.forEachIndexed { k, plot -> assertEquals(plot, later.getValue("session-${n + k}").plot) }
        }
    }

    @Test
    fun minuteRangesMatchBuildingTypes() {
        BuildingType.entries.forEach { type ->
            val r = type.minuteRange()
            assertEquals(type, BuildingType.forMinutes(r.first))
            if (r.last != Int.MAX_VALUE) {
                assertEquals(type, BuildingType.forMinutes(r.last))
                assertTrue(BuildingType.forMinutes(r.last + 1) != type)
            }
        }
    }
}
