package uz.toshmatov.focus.feature.mahalla

import uz.toshmatov.focus.core.design.components.BuildingLook
import uz.toshmatov.focus.core.design.components.SeededRandom
import uz.toshmatov.focus.core.design.components.stableSeed
import kotlin.math.max
import kotlin.math.min

/*
 * Mahalla map: a street grid of blocks. Each block has 2 x 2 building plots and a tree-lined verge
 * (with an ariq) along its top and bottom edge. Blocks are taken in a square spiral around the first
 * one, plots and verge slots in an order shuffled once per block (seeded by its grid position).
 *
 * Everything is in dp of "world" space and depends only on the chronological index of an item, so a
 * new session only adds a building (and maybe a block) and no existing building ever moves. Trees of
 * past days never move either (see [chronologicalTrees]).
 */
object MapSpec {
    const val LOT_W = 88f
    const val LOT_H = 72f
    const val LOT_GAP = 8f
    const val SIDE = 10f        // block edge left/right of the plots
    const val VERGE = 22f       // tree strip above and below the plots
    const val ROAD = 26f
    const val BLOCK_W = SIDE * 2 + LOT_W * 2 + LOT_GAP
    const val BLOCK_H = VERGE * 2 + LOT_H * 2 + LOT_GAP
    const val PITCH_X = BLOCK_W + ROAD
    const val PITCH_Y = BLOCK_H + ROAD
    const val LOTS_PER_BLOCK = 4
    const val TREES_PER_EDGE = 8
    const val TREES_PER_BLOCK = TREES_PER_EDGE * 2

    /** Building sprite (100 x 90 drawing box), bottom-centred on its plot. */
    const val SPRITE_W = 84f
    const val SPRITE_H = SPRITE_W * 0.9f
    const val TREE_W = 22f
    const val TREE_H = TREE_W * 70f / 60f

    /** Plots announced ahead on the map ("1", "2", "3"): where the next buildings will rise. */
    const val PLAN_AHEAD = 3
}

data class BlockCell(val bx: Int, val by: Int) {
    val left: Float get() = bx * MapSpec.PITCH_X
    val top: Float get() = by * MapSpec.PITCH_Y
}

/** A plot rectangle in world dp. */
data class Plot(val left: Float, val top: Float) {
    val right: Float get() = left + MapSpec.LOT_W
    val bottom: Float get() = top + MapSpec.LOT_H
}

/** [x] is the horizontal centre, [baseY] the ground line the sprite stands on. */
data class PlacedBuilding(val item: MahallaBuildingItem, val plot: Plot, val x: Float, val baseY: Float, val look: BuildingLook)
data class PlacedTree(val item: MahallaTreeItem, val x: Float, val baseY: Float)

data class MahallaMapLayout(
    val blocks: List<BlockCell>,
    val buildings: List<PlacedBuilding>,
    val trees: List<PlacedTree>,
    /** Where the next building will rise. */
    val nextPlot: Plot,
    /** The next [MapSpec.PLAN_AHEAD] plots in build order; the first is [nextPlot]. */
    val upcoming: List<Plot> = listOf(nextPlot),
    /** Walls, lamps, wells... unlocked so far (see [DecorRules]). */
    val decor: List<PlacedDecor> = emptyList(),
    /** What the unlock rules were computed from (current streak is filled in by the caller). */
    val progress: DecorProgress = DecorProgress(0),
    /** World bounds including the outer roads. */
    val minX: Float, val minY: Float, val maxX: Float, val maxY: Float
) {
    val width: Float get() = maxX - minX
    val height: Float get() = maxY - minY
}

/** Square spiral of block cells: (0,0), then down, right, up, left... so the map grows in both directions. */
internal fun spiralCells(count: Int): List<BlockCell> {
    val out = ArrayList<BlockCell>(count)
    if (count <= 0) return out
    var x = 0
    var y = 0
    out += BlockCell(0, 0)
    val dirs = listOf(0 to 1, 1 to 0, 0 to -1, -1 to 0)
    var d = 0
    var step = 1
    while (out.size < count) {
        repeat(2) {
            val (dx, dy) = dirs[d]
            repeat(step) {
                x += dx
                y += dy
                if (out.size < count) out += BlockCell(x, y)
            }
            d = (d + 1) % 4
        }
        step++
    }
    return out
}

private fun cellSeed(c: BlockCell): Int = stableSeed("block:${c.bx}:${c.by}")

private fun shuffled(n: Int, seed: Int): List<Int> = seededShuffle(n, seed)

/**
 * Build order inside a block: the k-th building of the block takes plot slot `result[k]`
 * (slot = row * 2 + col). Same order for the same block, always.
 */
fun lotOrderInBlock(cell: BlockCell): List<Int> = shuffled(MapSpec.LOTS_PER_BLOCK, cellSeed(cell))

internal fun plotOf(index: Int, cells: List<BlockCell>): Plot {
    val cell = cells[index / MapSpec.LOTS_PER_BLOCK]
    val slot = lotOrderInBlock(cell)[index % MapSpec.LOTS_PER_BLOCK]
    val col = slot % 2
    val row = slot / 2
    return Plot(
        left = cell.left + MapSpec.SIDE + col * (MapSpec.LOT_W + MapSpec.LOT_GAP),
        top = cell.top + MapSpec.VERGE + row * (MapSpec.LOT_H + MapSpec.LOT_GAP)
    )
}

/** Buildings oldest first: the order that never changes when a session is added. */
internal fun chronological(buildings: List<MahallaBuildingItem>): List<MahallaBuildingItem> =
    buildings.sortedWith(compareBy<MahallaBuildingItem> { it.startedAtUtc }.thenBy { it.sessionId })

/**
 * Trees by day, then habit. Completions are only ever added or removed for today, so trees of earlier
 * days keep their place; only today's few trees may swap slots while the user ticks habits on and off.
 */
private fun chronologicalTrees(trees: List<MahallaTreeItem>): List<MahallaTreeItem> =
    trees.sortedWith(compareBy<MahallaTreeItem> { it.date }.thenBy { it.habitId })

fun layoutMahalla(buildings: List<MahallaBuildingItem>, trees: List<MahallaTreeItem>): MahallaMapLayout {
    val ordered = chronological(buildings)
    val orderedTrees = chronologicalTrees(trees)
    val progress = DecorProgress(buildings = ordered.size, streakRuns = streakRuns(orderedTrees.map { it.date }))
    val decorCounts = unlockedCounts(progress)
    // Room for the planned plots too, so the next buildings always have a place on the map.
    val blockCount = maxOf(
        (ordered.size + MapSpec.PLAN_AHEAD + MapSpec.LOTS_PER_BLOCK - 1) / MapSpec.LOTS_PER_BLOCK,
        (orderedTrees.size + MapSpec.TREES_PER_BLOCK - 1) / MapSpec.TREES_PER_BLOCK,
        blocksNeededForDecor(decorCounts),
        1
    )
    val cells = spiralCells(blockCount)

    val placed = ordered.mapIndexed { i, item ->
        val plot = plotOf(i, cells)
        val seed = stableSeed(item.sessionId)
        val jitter = SeededRandom(seed xor 0x5bd1e995).nextSigned() * 3f
        PlacedBuilding(
            item = item, plot = plot,
            x = plot.left + MapSpec.LOT_W / 2f + jitter,
            baseY = plot.bottom - 4f,
            look = BuildingLook.fromSeed(seed)
        )
    }

    val usableW = MapSpec.BLOCK_W - 2 * MapSpec.SIDE - MapSpec.TREE_W
    val placedTrees = orderedTrees.mapIndexed { i, item ->
        val cell = cells[i / MapSpec.TREES_PER_BLOCK]
        val slot = shuffled(MapSpec.TREES_PER_BLOCK, cellSeed(cell) xor 0x2f6b)[i % MapSpec.TREES_PER_BLOCK]
        val k = slot % MapSpec.TREES_PER_EDGE
        val bottomEdge = slot >= MapSpec.TREES_PER_EDGE
        val jitter = SeededRandom(stableSeed(item.key)).nextSigned() * 2f
        PlacedTree(
            item = item,
            x = cell.left + MapSpec.SIDE + MapSpec.TREE_W / 2f + usableW * k / (MapSpec.TREES_PER_EDGE - 1) + jitter,
            baseY = cell.top + if (bottomEdge) MapSpec.BLOCK_H - 3f else MapSpec.VERGE - 3f
        )
    }

    var minBx = 0; var maxBx = 0; var minBy = 0; var maxBy = 0
    cells.forEach { minBx = min(minBx, it.bx); maxBx = max(maxBx, it.bx); minBy = min(minBy, it.by); maxBy = max(maxBy, it.by) }
    return MahallaMapLayout(
        blocks = cells,
        buildings = placed,
        trees = placedTrees,
        nextPlot = plotOf(ordered.size, cells),
        upcoming = (0 until MapSpec.PLAN_AHEAD).map { plotOf(ordered.size + it, cells) },
        decor = layoutDecor(decorCounts, cells),
        progress = progress,
        minX = minBx * MapSpec.PITCH_X - MapSpec.ROAD,
        minY = minBy * MapSpec.PITCH_Y - MapSpec.ROAD,
        maxX = maxBx * MapSpec.PITCH_X + MapSpec.BLOCK_W + MapSpec.ROAD,
        maxY = maxBy * MapSpec.PITCH_Y + MapSpec.BLOCK_H + MapSpec.ROAD
    )
}
