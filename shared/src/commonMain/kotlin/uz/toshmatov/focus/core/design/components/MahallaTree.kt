package uz.toshmatov.focus.core.design.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/**
 * A small mahalla tree (one habit done on one day): a mulberry (tut) or a pomegranate (anor) in the same
 * palette as the buildings. Drawn in a 60 x 70 unit box, static, much smaller than any building.
 */
private const val TREE_W = 60f
private const val TREE_H = 70f
private val MulberryFruit = Color(0xFF7A4A9E)

@Composable
fun MahallaTree(
    pomegranate: Boolean,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    val level = LocalMahallaDecay.current
    val decay = animateFloatAsState(level.severity, tween(900), label = "treeDecay")
    val pal = mahallaPalette()
    Canvas(
        modifier = modifier
            .aspectRatio(TREE_W / TREE_H)
            .let { m -> if (contentDescription != null) m.semantics { this.contentDescription = contentDescription } else m }
    ) {
        drawTree(pal.yellowed(decay.value), size.width / TREE_W, pomegranate)
    }
}

private fun DrawScope.drawTree(pal: MahallaPalette, u: Float, pomegranate: Boolean) {
    // Ground shadow and a tuft of grass.
    drawOval(pal.shadow, Offset(10f * u, 61f * u), Size(40f * u, 7f * u))
    box(pal.grass, 14f, 62f, 46f, 66f, u, 2f)

    // Trunk with a little fork.
    box(pal.woodDark, 27f, 38f, 33f, 64f, u, 2f)
    box(pal.wood, 27f, 38f, 31f, 64f, u, 2f)
    drawPath(
        Path().apply {
            moveTo(30f * u, 48f * u); lineTo(40f * u, 38f * u); lineTo(42f * u, 40f * u); lineTo(31f * u, 53f * u); close()
        },
        pal.woodDark
    )

    // Crown: dark back lobes, lighter front lobes.
    listOf(
        Triple(19f, 30f, 14f), Triple(41f, 29f, 14f), Triple(30f, 18f, 16f)
    ).forEach { (x, y, r) -> drawCircle(pal.leafDark, r * u, Offset(x * u, y * u)) }
    listOf(
        Triple(24f, 32f, 12f), Triple(37f, 31f, 12f), Triple(30f, 22f, 13f)
    ).forEach { (x, y, r) -> drawCircle(pal.leaf, r * u, Offset(x * u, y * u)) }

    // Fruit; the pomegranate also carries a couple of blossoms.
    val fruit = if (pomegranate) pal.fruit else MulberryFruit
    listOf(21f to 34f, 33f to 36f, 40f to 27f, 28f to 24f, 36f to 40f).forEach { (x, y) ->
        drawCircle(fruit, 2.4f * u, Offset(x * u, y * u))
    }
    if (pomegranate) {
        listOf(25f to 21f, 41f to 36f).forEach { (x, y) -> drawCircle(pal.blossom, 2f * u, Offset(x * u, y * u)) }
    }
}
