package uz.toshmatov.focus.feature.mahalla

import kotlinx.datetime.LocalDate
import uz.toshmatov.focus.core.design.components.SeededRandom
import uz.toshmatov.focus.core.design.components.stableSeed
import uz.toshmatov.focus.domain.model.BuildingType

/*
 * Mahalla parts that are neither buildings nor habit trees: street lamps, walls, wells, benches,
 * footbridges, ponds, flower beds and plane trees. They unlock as the mahalla grows (building count)
 * or as habits keep a streak, and each kind has its own fixed slots, so a newly unlocked part never
 * moves an older one, a building or a tree. Pure Kotlin, no Compose: tested in commonTest.
 */

/** Order here is the order shown in the catalog. */
enum class DecorKind { LAMP, WALL, WELL, BENCH, BRIDGE, POND, FLOWER_BED, PLANE_TREE }

enum class UnlockSource {
    /** One more part every [DecorRule.every] buildings. */
    BUILDINGS,
    /** One more part for every [DecorRule.every] consecutive days with a habit done. */
    STREAK
}

data class DecorRule(val kind: DecorKind, val source: UnlockSource, val every: Int)

object DecorRules {
    val all: List<DecorRule> = listOf(
        DecorRule(DecorKind.LAMP, UnlockSource.BUILDINGS, 3),
        // A wall goes up around a block as soon as its last plot is built.
        DecorRule(DecorKind.WALL, UnlockSource.BUILDINGS, MapSpec.LOTS_PER_BLOCK),
        DecorRule(DecorKind.WELL, UnlockSource.BUILDINGS, 5),
        DecorRule(DecorKind.BENCH, UnlockSource.BUILDINGS, 6),
        DecorRule(DecorKind.BRIDGE, UnlockSource.BUILDINGS, 8),
        DecorRule(DecorKind.POND, UnlockSource.BUILDINGS, 10),
        DecorRule(DecorKind.FLOWER_BED, UnlockSource.STREAK, 7),
        DecorRule(DecorKind.PLANE_TREE, UnlockSource.STREAK, 30)
    )

    fun of(kind: DecorKind): DecorRule = all.first { it.kind == kind }
}

/**
 * What the unlock rules look at. [streakRuns] are the lengths of every run of consecutive habit days,
 * oldest first; [currentStreak] is the run that is still alive today (0 if it broke).
 */
data class DecorProgress(
    val buildings: Int,
    val streakRuns: List<Int> = emptyList(),
    val currentStreak: Int = 0
)

/** How many parts of this kind are unlocked. Never goes down while the mahalla only grows. */
fun DecorRule.unlockedCount(p: DecorProgress): Int = when (source) {
    UnlockSource.BUILDINGS -> p.buildings / every
    // Each run pays out on its own, so a broken streak never takes back what it earned.
    UnlockSource.STREAK -> p.streakRuns.sumOf { it / every }
}

/** Building number (BUILDINGS) or streak length in days (STREAK) at which the next part opens. */
fun DecorRule.nextUnlockAt(p: DecorProgress): Int = when (source) {
    UnlockSource.BUILDINGS -> (unlockedCount(p) + 1) * every
    UnlockSource.STREAK -> every
}

/** Progress toward the next part: (done, needed). */
fun DecorRule.progressToNext(p: DecorProgress): Pair<Int, Int> = when (source) {
    UnlockSource.BUILDINGS -> (p.buildings % every) to every
    UnlockSource.STREAK -> (p.currentStreak % every) to every
}

/** Runs of consecutive days in [dates] ("yyyy-MM-dd"), oldest first. Unparseable dates are ignored. */
fun streakRuns(dates: Collection<String>): List<Int> {
    val days = dates.mapNotNull { runCatching { LocalDate.parse(it).toEpochDays().toLong() }.getOrNull() }
        .distinct().sorted()
    if (days.isEmpty()) return emptyList()
    val runs = ArrayList<Int>()
    var run = 1
    for (i in 1 until days.size) {
        if (days[i] == days[i - 1] + 1) run++ else { runs += run; run = 1 }
    }
    runs += run
    return runs
}

/** Minutes of focus that make each building type (mirrors [BuildingType.forMinutes]). */
fun BuildingType.minuteRange(): IntRange = when (this) {
    BuildingType.HOUSE -> 1..15
    BuildingType.TEA_HOUSE -> 16..25
    BuildingType.BAZAAR -> 26..45
    BuildingType.GARDEN -> 46..60
    BuildingType.DOME -> 61..Int.MAX_VALUE
}

/** A decor part on the map. [x]/[y] are world dp: the anchor each kind is drawn from (see [layoutDecor]). */
data class PlacedDecor(
    val kind: DecorKind,
    /** n-th part of this kind (0-based), in unlock order. */
    val index: Int,
    val x: Float,
    val y: Float,
    /** Small stable variation (colour, shape) picked from the kind and index. */
    val variant: Int,
    /** The block the part belongs to (junction parts: the block that first owned the junction). */
    val cell: BlockCell
)

/** Grid corner where four roads cross; (jx, jy) is the corner at the top-left of cell (jx, jy). */
data class Junction(val jx: Int, val jy: Int) {
    val centerX: Float get() = jx * MapSpec.PITCH_X - MapSpec.ROAD / 2f
    val centerY: Float get() = jy * MapSpec.PITCH_Y - MapSpec.ROAD / 2f
}

private val PER_BLOCK = mapOf(
    DecorKind.LAMP to 4,
    DecorKind.WALL to 1,
    DecorKind.WELL to 1,
    DecorKind.BENCH to 2,
    DecorKind.BRIDGE to 2,
    DecorKind.FLOWER_BED to 2
)

/** Ponds take the even junctions, plane trees the odd ones: the two never compete for a slot. */
private val JUNCTION_KINDS = listOf(DecorKind.POND, DecorKind.PLANE_TREE)

/**
 * Junctions in a stable order: walking the blocks in spiral order, each block adds its four corners
 * (in a per-block shuffled order) unless an earlier block already took them. A prefix of the cells
 * always gives a prefix of this list, so a junction never changes its index as the map grows.
 */
internal fun junctionStream(cells: List<BlockCell>): List<Pair<Junction, BlockCell>> {
    val seen = HashSet<Junction>()
    val out = ArrayList<Pair<Junction, BlockCell>>()
    cells.forEach { c ->
        val corners = listOf(
            Junction(c.bx, c.by), Junction(c.bx + 1, c.by), Junction(c.bx, c.by + 1), Junction(c.bx + 1, c.by + 1)
        )
        seededShuffle(4, stableSeed("junctions:${c.bx}:${c.by}")).forEach { k ->
            if (seen.add(corners[k])) out += corners[k] to c
        }
    }
    return out
}

/** Blocks needed so that every unlocked part has a slot. */
internal fun blocksNeededForDecor(counts: Map<DecorKind, Int>): Int {
    var need = 0
    PER_BLOCK.forEach { (kind, per) ->
        val n = counts[kind] ?: 0
        need = maxOf(need, (n + per - 1) / per)
    }
    val junctionsNeeded = JUNCTION_KINDS.withIndex().maxOf { (i, kind) ->
        val n = counts[kind] ?: 0
        if (n == 0) 0 else (n - 1) * JUNCTION_KINDS.size + i + 1
    }
    if (junctionsNeeded > 0) {
        var blocks = maxOf(need, 1)
        while (junctionStream(spiralCells(blocks)).size < junctionsNeeded) blocks++
        need = maxOf(need, blocks)
    }
    return need
}

internal fun unlockedCounts(p: DecorProgress): Map<DecorKind, Int> =
    DecorRules.all.associate { it.kind to it.unlockedCount(p) }

/**
 * Places [counts] parts of each kind on [cells]. Each kind walks its own slots (block after block in
 * spiral order, slots shuffled once per block), so the i-th part of a kind is always in the same spot.
 */
internal fun layoutDecor(counts: Map<DecorKind, Int>, cells: List<BlockCell>): List<PlacedDecor> {
    val out = ArrayList<PlacedDecor>()
    DecorKind.entries.forEach { kind ->
        val n = counts[kind] ?: 0
        if (n == 0) return@forEach
        if (kind in JUNCTION_KINDS) {
            val junctions = junctionStream(cells)
            val lane = JUNCTION_KINDS.indexOf(kind)
            for (i in 0 until n) {
                val (j, owner) = junctions[i * JUNCTION_KINDS.size + lane]
                out += PlacedDecor(kind, i, j.centerX, j.centerY, variantOf(kind, i), owner)
            }
            return@forEach
        }
        val per = PER_BLOCK.getValue(kind)
        for (i in 0 until n) {
            val cell = cells[i / per]
            val slot = seededShuffle(per, stableSeed("decor:${kind.name}:${cell.bx}:${cell.by}"))[i % per]
            val (x, y) = slotPosition(kind, slot, cell)
            out += PlacedDecor(kind, i, x, y, variantOf(kind, i), cell)
        }
    }
    return out
}

private fun variantOf(kind: DecorKind, index: Int): Int =
    SeededRandom(stableSeed("variant:${kind.name}:$index")).nextInt(4)

/**
 * Fixed spots inside a block (world dp). Lamps stand at the outer ends of the tree verges, benches,
 * flower beds and the well sit on the inner lane between the two plot rows, bridges cross the ariq
 * in front of the block's gates, and the wall wraps the plots (anchor = block corner).
 */
private fun slotPosition(kind: DecorKind, slot: Int, c: BlockCell): Pair<Float, Float> {
    val l = c.left
    val t = c.top
    val laneTop = t + MapSpec.VERGE + MapSpec.LOT_H
    val laneBottom = laneTop + MapSpec.LOT_GAP
    val midX = l + MapSpec.BLOCK_W / 2f
    return when (kind) {
        DecorKind.LAMP -> {
            val x = if (slot % 2 == 0) l + 7f else l + MapSpec.BLOCK_W - 7f
            val y = if (slot < 2) t + MapSpec.VERGE - 3f else t + MapSpec.BLOCK_H - 3f
            x to y
        }
        DecorKind.WALL -> l to t
        DecorKind.WELL -> midX to laneBottom - 0.5f
        DecorKind.BENCH -> (if (slot == 0) l + MapSpec.SIDE + 26f else l + MapSpec.BLOCK_W - MapSpec.SIDE - 26f) to laneBottom - 0.5f
        DecorKind.FLOWER_BED -> (if (slot == 0) l + 68f else l + MapSpec.BLOCK_W - 68f) to (laneTop + laneBottom) / 2f
        DecorKind.BRIDGE -> midX to (if (slot == 0) t + ARIQ_TOP_Y else t + MapSpec.BLOCK_H - ARIQ_BOTTOM_FROM_END)
        DecorKind.POND, DecorKind.PLANE_TREE -> error("junction kind")
    }
}

/** Centre line of the ariq on the top verge, from the block top (matches the ground drawing). */
internal const val ARIQ_TOP_Y = 5.8f
/** Centre line of the ariq on the bottom verge, measured up from the block bottom. */
internal const val ARIQ_BOTTOM_FROM_END = 4.7f

/** Fisher-Yates with a seeded generator: the same permutation of 0 until n for the same seed. */
internal fun seededShuffle(n: Int, seed: Int): List<Int> {
    val a = (0 until n).toMutableList()
    val r = SeededRandom(seed)
    for (i in n - 1 downTo 1) {
        val j = r.nextInt(i + 1)
        val t = a[i]; a[i] = a[j]; a[j] = t
    }
    return a
}
