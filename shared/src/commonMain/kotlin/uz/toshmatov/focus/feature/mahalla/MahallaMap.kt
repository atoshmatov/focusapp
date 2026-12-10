package uz.toshmatov.focus.feature.mahalla

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import uz.toshmatov.focus.core.design.components.softClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.components.MahallaBuilding
import uz.toshmatov.focus.core.design.components.MahallaPalette
import uz.toshmatov.focus.core.design.components.MahallaTree
import uz.toshmatov.focus.core.design.components.SeededRandom
import uz.toshmatov.focus.core.design.components.mahallaPalette
import uz.toshmatov.focus.core.design.components.stableSeed
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.design.theme.FocusTextStyles
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.core.localization.buildingName
import uz.toshmatov.focus.domain.model.BuildingType
import uz.toshmatov.focus.feature.mahalla.MapSpec.BLOCK_H
import uz.toshmatov.focus.feature.mahalla.MapSpec.BLOCK_W
import uz.toshmatov.focus.feature.mahalla.MapSpec.LOT_H
import uz.toshmatov.focus.feature.mahalla.MapSpec.LOT_W
import uz.toshmatov.focus.feature.mahalla.MapSpec.PITCH_X
import uz.toshmatov.focus.feature.mahalla.MapSpec.PITCH_Y
import uz.toshmatov.focus.feature.mahalla.MapSpec.ROAD
import uz.toshmatov.focus.feature.mahalla.MapSpec.SPRITE_H
import uz.toshmatov.focus.feature.mahalla.MapSpec.SPRITE_W
import uz.toshmatov.focus.feature.mahalla.MapSpec.TREE_H
import uz.toshmatov.focus.feature.mahalla.MapSpec.TREE_W
import uz.toshmatov.focus.feature.mahalla.MapSpec.VERGE

/** Ground colours of the map, derived from the theme and the building palette (no new tokens). */
private class MapColors(
    val field: Color,
    val fieldDot: Color,
    val pavement: Color,
    val verge: Color,
    val lot: Color,
    val lotEdge: Color,
    val road: Color,
    val kerb: Color,
    val dash: Color,
    val water: Color,
    val waterHi: Color,
    val bush: Color,
    val next: Color
)

@Composable
private fun mapColors(pal: MahallaPalette): MapColors {
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.background.luminance() < 0.5f
    return remember(scheme, pal) {
        val field = lerp(scheme.primaryContainer, pal.grass, if (dark) 0.22f else 0.3f)
        val road = lerp(scheme.background, scheme.onSurfaceVariant, if (dark) 0.16f else 0.2f)
        val pavement = lerp(scheme.surface, pal.clay, if (dark) 0.22f else 0.3f)
        MapColors(
            field = field,
            fieldDot = lerp(field, pal.leafDark, 0.28f),
            pavement = pavement,
            verge = lerp(field, pal.grass, 0.55f),
            lot = lerp(pavement, pal.clay, if (dark) 0.3f else 0.42f),
            lotEdge = pal.wallEdge.copy(alpha = 0.45f),
            road = road,
            kerb = lerp(road, Color.Black, if (dark) 0.25f else 0.1f),
            dash = Color.White.copy(alpha = if (dark) 0.16f else 0.8f),
            water = pal.water.copy(alpha = 0.8f),
            waterHi = pal.waterHi.copy(alpha = 0.7f),
            bush = pal.leaf,
            next = scheme.primary
        )
    }
}

/**
 * The mahalla as a small street map: blocks, roads, tree-lined verges with an ariq, a plot per building.
 * Scrolls in both directions when it is larger than the viewport and centres on the newest building.
 * Tapping a building shows its card; everything on the map is drawn statically (no ambient loops).
 */
@Composable
internal fun MahallaMapView(
    map: MahallaMapLayout,
    selectedId: String?,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
    overlay: @Composable () -> Unit = {}
) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    val pal = mahallaPalette()
    val colors = mapColors(pal)
    val shape = RoundedCornerShape(24.dp)

    BoxWithConstraints(
        modifier
            .clip(shape)
            .border(1.dp, scheme.outline.copy(alpha = 0.6f), shape)
            .background(colors.field)
    ) {
        val viewW = maxWidth.value
        val viewH = maxHeight.value
        // Canvas is at least the viewport even fully zoomed out; the map sits in its centre, the street grid fills the rest.
        val canvasW = max(map.width, viewW / MapZoom.MIN)
        val canvasH = max(map.height + 40f, viewH / MapZoom.MIN)
        val ox = (canvasW - map.width) / 2f - map.minX
        // An empty mahalla sits higher, clear of the empty-state card at the bottom.
        val emptyLift = if (map.buildings.isEmpty()) min(viewH * 0.16f, (canvasH - map.height) / 2f) else 0f
        val oy = (canvasH - map.height) / 2f - map.minY - emptyLift

        val hScroll = rememberScrollState()
        val vScroll = rememberScrollState()
        val density = LocalDensity.current.density
        var zoom by remember { mutableFloatStateOf(MapZoom.DEFAULT) }
        // Scroll offset to apply once the zoomed content has been laid out (scroll ranges grow with the zoom).
        var pendingScroll by remember { mutableStateOf<Pair<Int, Int>?>(null) }
        val currentZoom by rememberUpdatedState(zoom)

        /** Zooms to [target] keeping the content under the focal point ([fx], [fy] in viewport px) in place. */
        fun zoomTo(target: Float, fx: Float, fy: Float) {
            val old = currentZoom
            val new = MapZoom.clamp(target)
            if (new == old) return
            val sx = MapZoom.scrollForZoom(hScroll.value.toFloat(), fx, old, new)
            val sy = MapZoom.scrollForZoom(vScroll.value.toFloat(), fy, old, new)
            zoom = new
            pendingScroll = sx.roundToInt() to sy.roundToInt()
        }
        LaunchedEffect(pendingScroll) {
            val target = pendingScroll ?: return@LaunchedEffect
            withFrameNanos { } // the new content size is laid out by the next frame
            hScroll.scrollTo(target.first)
            vScroll.scrollTo(target.second)
        }
        // Newest building (or the first block) in the middle of the viewport.
        val focus = map.buildings.maxByOrNull { it.item.startedAtUtc }
        val focusX = focus?.x ?: (map.blocks.first().left + BLOCK_W / 2f)
        val focusY = focus?.let { it.baseY - 40f } ?: (map.blocks.first().top + BLOCK_H / 2f)
        LaunchedEffect(focus?.item?.sessionId, canvasW, canvasH) {
            withFrameNanos { } // let the scroll ranges settle after layout
            hScroll.scrollTo((((focusX + ox) - viewW / 2f) * density).roundToInt())
            vScroll.scrollTo((((focusY + oy) - viewH / 2f) * density).roundToInt())
        }

        val noRipple = remember { MutableInteractionSource() }
        Box(
            Modifier
                .fillMaxSize()
                .mapGestures(
                    onZoom = { factor, focal -> zoomTo(currentZoom * factor, focal.x, focal.y) },
                    onDoubleTap = { p -> zoomTo(MapZoom.doubleTap(currentZoom), p.x, p.y) }
                )
                .verticalScroll(vScroll)
                .horizontalScroll(hScroll)
        ) {
            // Layout size follows the zoom (so the scroll ranges do); the content itself is scaled from its top-left.
            Box(Modifier.size((canvasW * zoom).dp, (canvasH * zoom).dp)) {
            Box(
                Modifier
                    .wrapContentSize(Alignment.TopStart, unbounded = true)
                    .size(canvasW.dp, canvasH.dp)
                    .graphicsLayer {
                        scaleX = zoom
                        scaleY = zoom
                        transformOrigin = TransformOrigin(0f, 0f)
                    }
                    .clickable(interactionSource = noRipple, indication = null) { onSelect(null) }
                    .semantics { contentDescription = strings.mahalla.mapDescription }
            ) {
                Canvas(Modifier.fillMaxSize()) { drawGround(map, colors, ox, oy, density) }

                // Sprites back to front, so nearer things overlap farther ones.
                val sprites = remember(map) {
                    buildList<Pair<Float, Any>> {
                        map.trees.forEach { add(it.baseY to it) }
                        map.buildings.forEach { add(it.baseY to it) }
                        add(map.nextPlot.bottom - 4f to map.nextPlot)
                    }.sortedBy { it.first }.map { it.second }
                }
                sprites.forEach { s ->
                    when (s) {
                        is PlacedTree -> key("t:" + s.item.key) {
                            MahallaTree(
                                pomegranate = s.item.isPomegranate,
                                modifier = Modifier
                                    .offset((s.x - TREE_W / 2f + ox).dp, (s.baseY - TREE_H * 64f / 70f + oy).dp)
                                    .width(TREE_W.dp)
                            )
                        }
                        is PlacedBuilding -> key("b:" + s.item.sessionId) {
                            MapBuilding(
                                placed = s, selected = s.item.sessionId == selectedId,
                                ox = ox, oy = oy,
                                onClick = { onSelect(if (s.item.sessionId == selectedId) null else s.item.sessionId) }
                            )
                        }
                        is Plot -> key("next") {
                            // The next plot: a construction-site ghost (blueprint, scaffold and crane).
                            MahallaBuilding(
                                type = BuildingType.HOUSE,
                                progress = 0f,
                                modifier = Modifier
                                    .offset((s.left + LOT_W / 2f - SPRITE_W / 2f + ox).dp, (s.bottom - 4f - SPRITE_H * 82f / 90f + oy).dp)
                                    .width(SPRITE_W.dp),
                                contentDescription = strings.mahalla.nextPlot,
                                animateEntrance = false,
                                reduceMotion = true
                            )
                        }
                    }
                }
            }
            }
        }
        Box(Modifier.align(Alignment.BottomCenter).padding(10.dp)) { overlay() }
        ZoomControls(
            zoom = zoom,
            onZoomIn = { zoomTo(MapZoom.step(currentZoom, true), viewW * density / 2f, viewH * density / 2f) },
            onZoomOut = { zoomTo(MapZoom.step(currentZoom, false), viewW * density / 2f, viewH * density / 2f) },
            modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
        )
    }
}

/** Small +/- buttons in the corner of the map (for accessibility, emulators and one-handed use). */
@Composable
private fun ZoomControls(zoom: Float, onZoomIn: () -> Unit, onZoomOut: () -> Unit, modifier: Modifier = Modifier) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            Triple(FocusIcons.Add, strings.mahalla.zoomIn, onZoomIn) to (zoom < MapZoom.MAX),
            Triple(FocusIcons.Minus, strings.mahalla.zoomOut, onZoomOut) to (zoom > MapZoom.MIN)
        ).forEach { (spec, enabled) ->
            val (icon, label, click) = spec
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(scheme.surface.copy(alpha = 0.92f))
                    .border(1.dp, scheme.outline.copy(alpha = 0.4f), CircleShape)
                    .semantics {
                        contentDescription = label
                        role = Role.Button
                    }
                    .softClickable(onClick = click, shape = CircleShape, pressedScale = 0.92f, enabled = enabled),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon, contentDescription = null,
                    tint = scheme.onSurface.copy(alpha = if (enabled) 1f else 0.35f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Gestures observed on the Initial pass, so they work next to the scroll containers and the clickable
 * children: a two-finger pinch (zoom factor + centroid, consumed) and a double tap (position, not consumed).
 * Single-finger drags and taps are left to scrolling and tapping.
 */
private fun Modifier.mapGestures(
    onZoom: (factor: Float, focal: Offset) -> Unit,
    onDoubleTap: (Offset) -> Unit
): Modifier = pointerInput(Unit) {
    var lastTapUp = -1L
    var lastTapPos = Offset.Zero
    val slop = viewConfiguration.touchSlop
    val timeout = viewConfiguration.doubleTapTimeoutMillis
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        var pinched = false
        var moved = false
        var upTime = down.uptimeMillis
        do {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            upTime = event.changes.first().uptimeMillis
            if (event.changes.count { it.pressed } >= 2) {
                pinched = true
                val factor = event.calculateZoom()
                if (factor != 1f) onZoom(factor, event.calculateCentroid(useCurrent = true))
                event.changes.forEach { if (it.positionChanged()) it.consume() }
            } else if ((event.changes.first().position - down.position).getDistance() > slop) {
                moved = true
            }
        } while (event.changes.any { it.pressed })

        val isTap = !pinched && !moved && upTime - down.uptimeMillis < timeout
        if (!isTap) {
            lastTapUp = -1L
        } else if (lastTapUp >= 0 && down.uptimeMillis - lastTapUp < timeout &&
            (down.position - lastTapPos).getDistance() < slop * 4
        ) {
            lastTapUp = -1L
            onDoubleTap(down.position)
        } else {
            lastTapUp = upTime
            lastTapPos = down.position
        }
    }
}


@Composable
private fun MapBuilding(
    placed: PlacedBuilding,
    selected: Boolean,
    ox: Float,
    oy: Float,
    onClick: () -> Unit
) {
    val strings = LocalStrings.current
    val primary = MaterialTheme.colorScheme.primary
    val lift by animateFloatAsState(
        if (selected) 1f else 0f,
        spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow),
        label = "select"
    )
    val name = strings.buildingName(placed.item.type)
    Box(
        Modifier
            .offset((placed.x - SPRITE_W / 2f + ox).dp, (placed.baseY - SPRITE_H * 82f / 90f + oy).dp)
            .size(SPRITE_W.dp, SPRITE_H.dp)
            .drawBehind {
                if (lift > 0.01f) {
                    val w = size.width * (0.8f + 0.12f * lift)
                    drawOval(
                        primary.copy(alpha = 0.4f * lift),
                        Offset((size.width - w) / 2f, size.height * 0.84f),
                        Size(w, size.height * 0.14f)
                    )
                }
            }
            .graphicsLayer {
                val s = 1f + 0.06f * lift
                scaleX = s
                scaleY = s
                transformOrigin = TransformOrigin(0.5f, 0.92f)
            }
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
    ) {
        MahallaBuilding(
            type = placed.item.type,
            progress = placed.item.progress,
            modifier = Modifier.fillMaxWidth(),
            contentDescription = "$name, ${formatDay(placed.item.startedAtUtc)}, ${placed.item.focusMinutes} ${strings.minutesShort}",
            animateEntrance = false,
            reduceMotion = true,
            look = placed.look
        )
    }
}

/** Card for the tapped building: picture, name, date and minutes, paused-construction note. */
@Composable
internal fun MahallaBuildingDetail(item: PlacedBuilding, onClose: () -> Unit) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    FocusCard(modifier = Modifier.fillMaxWidth(), contentPadding = 10.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(width = 72.dp, height = 64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(scheme.primaryContainer)
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                MahallaBuilding(
                    type = item.item.type, progress = item.item.progress,
                    modifier = Modifier.fillMaxWidth(),
                    animateEntrance = false, reduceMotion = true, look = item.look
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = strings.buildingName(item.item.type),
                    style = FocusTextStyles.BuildingName.copy(fontSize = 16.sp, color = scheme.onSurface),
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${formatDay(item.item.startedAtUtc)}  •  ${item.item.focusMinutes} ${strings.minutesShort}",
                    style = MaterialTheme.typography.labelMedium.copy(color = scheme.onSurfaceVariant),
                    maxLines = 1
                )
                if (!item.item.isComplete) {
                    Text(
                        text = strings.mahallaPausedConstruction,
                        style = MaterialTheme.typography.labelSmall.copy(color = scheme.onSurfaceVariant.copy(alpha = 0.8f)),
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(onClick = onClose) {
                Icon(FocusIcons.Close, contentDescription = null, tint = scheme.onSurfaceVariant)
            }
        }
    }
}

/** Small pill over the map ("drag the map, tap a building"). */
@Composable
internal fun MapHint(text: String) {
    val scheme = MaterialTheme.colorScheme
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(color = scheme.onSurfaceVariant),
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(scheme.surface.copy(alpha = 0.92f))
            .padding(horizontal = 14.dp, vertical = 7.dp)
    )
}

@Composable
internal fun MapOverlaySlot(visible: Boolean, content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { it / 3 },
        exit = fadeOut() + slideOutVertically { it / 3 }
    ) { content() }
}

// ---------------------------------------------------------------------------------------------
// Ground
// ---------------------------------------------------------------------------------------------

private fun DrawScope.drawGround(map: MahallaMapLayout, c: MapColors, ox: Float, oy: Float, d: Float) {
    fun x(w: Float) = (w + ox) * d
    fun y(w: Float) = (w + oy) * d
    val used = map.blocks.toHashSet()
    val occupied = map.buildings.map { it.plot }.toHashSet()

    // Every block cell visible on the canvas: a built block or an open field with bushes.
    val bx0 = floor((-ox) / PITCH_X).toInt() - 1
    val bx1 = floor((size.width / d - ox) / PITCH_X).toInt() + 1
    val by0 = floor((-oy) / PITCH_Y).toInt() - 1
    val by1 = floor((size.height / d - oy) / PITCH_Y).toInt() + 1
    for (bx in bx0..bx1) for (by in by0..by1) {
        val cell = BlockCell(bx, by)
        if (cell in used) drawBlock(cell, c, occupied, map.nextPlot, ::x, ::y, d)
        else drawField(cell, c, ::x, ::y, d)
    }

    // Roads: the gaps between cells, full length, with a kerb line and a dashed centre line.
    val roadPx = ROAD * d
    for (bx in bx0..bx1 + 1) {
        val left = x(bx * PITCH_X - ROAD)
        drawRect(c.road, Offset(left, 0f), Size(roadPx, size.height))
        drawRect(c.kerb, Offset(left, 0f), Size(1f * d, size.height))
        drawRect(c.kerb, Offset(left + roadPx - 1f * d, 0f), Size(1f * d, size.height))
    }
    for (by in by0..by1 + 1) {
        val top = y(by * PITCH_Y - ROAD)
        drawRect(c.road, Offset(0f, top), Size(size.width, roadPx))
        drawRect(c.kerb, Offset(0f, top), Size(size.width, 1f * d))
        drawRect(c.kerb, Offset(0f, top + roadPx - 1f * d), Size(size.width, 1f * d))
    }
    // Junctions are plain asphalt: paint them over the kerb lines, then dash only between junctions.
    val dash = PathEffect.dashPathEffect(floatArrayOf(8f * d, 7f * d))
    for (bx in bx0..bx1 + 1) for (by in by0..by1 + 1) {
        drawRect(c.road, Offset(x(bx * PITCH_X - ROAD), y(by * PITCH_Y - ROAD)), Size(roadPx, roadPx))
    }
    for (bx in bx0..bx1 + 1) for (by in by0..by1) {
        val cx = x(bx * PITCH_X - ROAD / 2f)
        drawLine(c.dash, Offset(cx, y(by * PITCH_Y + 6f)), Offset(cx, y(by * PITCH_Y + BLOCK_H - 6f)), 1.4f * d, pathEffect = dash)
    }
    for (by in by0..by1 + 1) for (bx in bx0..bx1) {
        val cy = y(by * PITCH_Y - ROAD / 2f)
        drawLine(c.dash, Offset(x(bx * PITCH_X + 6f), cy), Offset(x(bx * PITCH_X + BLOCK_W - 6f), cy), 1.4f * d, pathEffect = dash)
    }
}

private fun DrawScope.drawBlock(
    cell: BlockCell, c: MapColors, occupied: Set<Plot>, next: Plot,
    x: (Float) -> Float, y: (Float) -> Float, d: Float
) {
    val l = cell.left
    val t = cell.top
    // Pavement of the block.
    drawRoundRect(c.pavement, Offset(x(l), y(t)), Size(BLOCK_W * d, BLOCK_H * d), CornerRadius(10f * d))
    // Verges with an ariq along the street side.
    listOf(t + 3f to true, t + BLOCK_H - VERGE + 3f to false).forEach { (vt, top) ->
        drawRoundRect(c.verge, Offset(x(l + 4f), y(vt)), Size((BLOCK_W - 8f) * d, (VERGE - 6f) * d), CornerRadius(6f * d))
        val wy = if (top) vt + 1.5f else vt + VERGE - 9f
        drawRoundRect(c.water, Offset(x(l + 8f), y(wy)), Size((BLOCK_W - 16f) * d, 2.6f * d), CornerRadius(1.3f * d))
        drawLine(c.waterHi, Offset(x(l + 14f), y(wy + 0.9f)), Offset(x(l + 40f), y(wy + 0.9f)), 0.8f * d)
    }
    // Plots.
    for (row in 0..1) for (col in 0..1) {
        val p = Plot(l + MapSpec.SIDE + col * (LOT_W + MapSpec.LOT_GAP), t + VERGE + row * (LOT_H + MapSpec.LOT_GAP))
        val topLeft = Offset(x(p.left), y(p.top))
        val sz = Size(LOT_W * d, LOT_H * d)
        when {
            p in occupied -> {
                drawRoundRect(c.lot, topLeft, sz, CornerRadius(8f * d))
                drawRoundRect(c.lotEdge, topLeft, sz, CornerRadius(8f * d), style = Stroke(1.2f * d))
            }
            p == next -> {
                drawRoundRect(c.next.copy(alpha = 0.08f), topLeft, sz, CornerRadius(8f * d))
                drawRoundRect(
                    c.next.copy(alpha = 0.6f), topLeft, sz, CornerRadius(8f * d),
                    style = Stroke(1.5f * d, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f * d, 5f * d)))
                )
            }
            else -> {
                // Empty plot: a small lawn with a few bushes.
                drawRoundRect(c.verge, topLeft, sz, CornerRadius(8f * d))
                val r = SeededRandom(stableSeed("plot:${p.left}:${p.top}"))
                repeat(4) {
                    val bx = p.left + 12f + r.nextInt((LOT_W - 24f).toInt())
                    val by = p.top + 12f + r.nextInt((LOT_H - 24f).toInt())
                    drawCircle(c.fieldDot, 5.5f * d, Offset(x(bx), y(by + 1.5f)))
                    drawCircle(c.bush, 4.5f * d, Offset(x(bx), y(by)))
                }
            }
        }
    }
}

private fun DrawScope.drawField(cell: BlockCell, c: MapColors, x: (Float) -> Float, y: (Float) -> Float, d: Float) {
    // Open land around the mahalla: a few soft tufts, stable per cell.
    val r = SeededRandom(stableSeed("field:${cell.bx}:${cell.by}"))
    repeat(7) {
        val fx = cell.left + 10f + r.nextInt((BLOCK_W - 20f).toInt())
        val fy = cell.top + 10f + r.nextInt((BLOCK_H - 20f).toInt())
        drawCircle(c.fieldDot, (3f + r.nextInt(4)) * d, Offset(x(fx), y(fy)))
    }
}
