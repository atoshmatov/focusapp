package uz.toshmatov.focus.feature.mahalla

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.toshmatov.focus.core.design.components.BuildingLook
import uz.toshmatov.focus.core.design.components.FocusBottomSheet
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.components.MahallaBuilding
import uz.toshmatov.focus.core.design.components.drawBench
import uz.toshmatov.focus.core.design.components.drawBlockWall
import uz.toshmatov.focus.core.design.components.drawFlowerBed
import uz.toshmatov.focus.core.design.components.drawFootbridge
import uz.toshmatov.focus.core.design.components.drawGuzarPond
import uz.toshmatov.focus.core.design.components.drawPlaneTree
import uz.toshmatov.focus.core.design.components.drawStreetLamp
import uz.toshmatov.focus.core.design.components.drawWell
import uz.toshmatov.focus.core.design.components.mahallaPalette
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.core.localization.buildingName
import uz.toshmatov.focus.domain.model.BuildingType
import uz.toshmatov.focus.feature.mahalla.MapSpec.LOT_H
import uz.toshmatov.focus.feature.mahalla.MapSpec.LOT_W

// ---------------------------------------------------------------------------------------------
// On the map
// ---------------------------------------------------------------------------------------------

/** Well or plane tree as its own sprite (depth-sorted with buildings), anchored at its ground line. */
@Composable
internal fun StandingDecorSprite(p: PlacedDecor, ox: Float, oy: Float) {
    val pal = mahallaPalette()
    val base = standingBaseY(p)
    val (w, h) = if (p.kind == DecorKind.WELL) 16f to 17f else 36f to 44f
    Canvas(
        Modifier
            .offset((p.x - w / 2f + ox).dp, (base - h + 2f + oy).dp)
            .size(w.dp, h.dp)
    ) {
        val s = size.width / w
        val ground = size.height - 2f * s
        if (p.kind == DecorKind.WELL) drawWell(pal, size.width / 2f, ground, s, p.variant)
        else drawPlaneTree(pal, size.width / 2f, ground, s, p.variant)
    }
}

/** Plan number in the corner of a planned plot; later plots also carry a faint "?" (type not known yet). */
@Composable
internal fun PlanMarker(number: Int, plot: Plot, ox: Float, oy: Float, showUnknown: Boolean) {
    val scheme = MaterialTheme.colorScheme
    val label = LocalStrings.current.mahalla.plannedPlot.replace("{n}", "$number")
    Box(
        Modifier
            .offset((plot.left + ox).dp, (plot.top + oy).dp)
            .size(LOT_W.dp, LOT_H.dp)
            .clearAndSetSemantics { contentDescription = label }
    ) {
        if (showUnknown) {
            Text(
                text = "?",
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = scheme.primary.copy(alpha = if (number == 2) 0.4f else 0.28f),
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.align(Alignment.Center)
            )
        }
        val first = number == 1
        Box(
            Modifier
                .padding(5.dp)
                .size(18.dp)
                .clip(CircleShape)
                .background(if (first) scheme.primary else scheme.surface.copy(alpha = 0.92f))
                .border(1.dp, scheme.primary.copy(alpha = if (first) 1f else 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$number",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp, lineHeight = 10.sp, fontWeight = FontWeight.Bold,
                    color = if (first) scheme.onPrimary else scheme.primary
                )
            )
        }
    }
}

/** "Building plan" pill in the corner of the map. */
@Composable
internal fun PlanButton(onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val text = LocalStrings.current.mahalla.planButton
    val shape = RoundedCornerShape(50)
    Row(
        Modifier
            .height(40.dp)
            .clip(shape)
            .background(scheme.surface.copy(alpha = 0.92f))
            .border(1.dp, scheme.outline.copy(alpha = 0.4f), shape)
            .semantics { role = Role.Button }
            .softClickable(onClick = onClick, shape = shape, pressedScale = 0.95f)
            .padding(start = 12.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(FocusIcons.Sparkle, contentDescription = null, tint = scheme.primary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(color = scheme.onSurface, fontWeight = FontWeight.SemiBold)
        )
    }
}

/** Card over the map while a type is previewed on plot 1. */
@Composable
internal fun PreviewBanner(type: BuildingType, onClose: () -> Unit) {
    val strings = LocalStrings.current
    val ms = strings.mahalla
    val scheme = MaterialTheme.colorScheme
    FocusCard(modifier = Modifier.fillMaxWidth(), contentPadding = 10.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(width = 56.dp, height = 50.dp).clip(RoundedCornerShape(10.dp))
                    .background(scheme.primaryContainer).padding(5.dp),
                contentAlignment = Alignment.Center
            ) {
                MahallaBuilding(type, 1f, Modifier.fillMaxWidth(), animateEntrance = false, reduceMotion = true)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    ms.previewBanner.replace("{name}", strings.buildingName(type)),
                    style = MaterialTheme.typography.titleSmall.copy(color = scheme.onSurface, fontWeight = FontWeight.Bold),
                    maxLines = 2, overflow = TextOverflow.Ellipsis
                )
                Text(
                    ms.previewWhere.replace("{min}", minutesLabel(type, strings.minutesShort)),
                    style = MaterialTheme.typography.labelMedium.copy(color = scheme.onSurfaceVariant),
                    maxLines = 2
                )
            }
            Spacer(Modifier.width(8.dp))
            SmallPill(ms.close, onClose, filled = true)
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Plan sheet
// ---------------------------------------------------------------------------------------------

internal fun minutesLabel(type: BuildingType, minutesShort: String): String {
    val r = type.minuteRange()
    return when {
        r.last == Int.MAX_VALUE -> "${r.first}+ $minutesShort"
        r.first <= 1 -> "≤ ${r.last} $minutesShort"
        else -> "${r.first}–${r.last} $minutesShort"
    }
}

/**
 * Catalog of everything the mahalla can grow: building types with their focus minutes, the build order
 * (plots inside the current block, blocks in a spiral) and every decor part with its unlock state.
 */
@Composable
internal fun MahallaPlanSheet(state: MahallaUiState, onDismiss: () -> Unit, onPreview: (BuildingType) -> Unit) {
    val strings = LocalStrings.current
    val ms = strings.mahalla
    val scheme = MaterialTheme.colorScheme
    FocusBottomSheet(onDismiss = onDismiss, title = ms.planTitle) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
            Text(
                ms.planSubtitle,
                style = MaterialTheme.typography.bodyMedium.copy(color = scheme.onSurfaceVariant, lineHeight = 20.sp)
            )

            SectionHeader(ms.buildingsSection, ms.buildingsHint)
            BuildingType.entries.forEach { type ->
                PlanRow(
                    preview = {
                        MahallaBuilding(
                            type, 1f, Modifier.fillMaxWidth(),
                            animateEntrance = false, reduceMotion = true, look = BuildingLook.Default
                        )
                    },
                    title = strings.buildingName(type),
                    chip = minutesLabel(type, strings.minutesShort),
                    body = ms.blurb(type),
                    status = ms.builtCount.replace("{n}", "${state.countOf(type)}"),
                    trailing = { SmallPill(ms.previewAction, { onPreview(type) }, filled = false) }
                )
            }

            SectionHeader(ms.orderSection, null)
            OrderDiagram(state)
            Spacer(Modifier.height(12.dp))
            ms.orderRules.forEachIndexed { i, rule -> RuleLine(i + 1, rule) }

            SectionHeader(ms.decorSection, ms.decorHint)
            val progress = state.decorProgress
            DecorRules.all.forEach { rule -> DecorRow(rule, progress) }
        }
    }
}

@Composable
private fun SectionHeader(title: String, hint: String?) {
    val scheme = MaterialTheme.colorScheme
    Spacer(Modifier.height(22.dp))
    Text(
        title,
        style = MaterialTheme.typography.titleMedium.copy(color = scheme.onSurface, fontWeight = FontWeight.Bold)
    )
    if (hint != null) {
        Spacer(Modifier.height(2.dp))
        Text(hint, style = MaterialTheme.typography.labelMedium.copy(color = scheme.onSurfaceVariant))
    }
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun PlanRow(
    preview: @Composable () -> Unit,
    title: String,
    chip: String?,
    body: String,
    status: String?,
    statusAccent: Boolean = false,
    dim: Boolean = false,
    progress: Float? = null,
    leadingStatusIcon: Boolean = false,
    trailing: (@Composable () -> Unit)? = null
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(shape)
            .border(1.dp, scheme.outline.copy(alpha = 0.45f), shape)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(width = 68.dp, height = 58.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(scheme.primaryContainer.copy(alpha = if (dim) 0.45f else 1f))
                .padding(5.dp)
                .graphicsLayer { alpha = if (dim) 0.45f else 1f },
            contentAlignment = Alignment.Center
        ) { preview() }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall.copy(color = scheme.onSurface, fontWeight = FontWeight.Bold),
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }
            if (chip != null) {
                Text(
                    chip,
                    style = MaterialTheme.typography.labelMedium.copy(color = scheme.primary, fontWeight = FontWeight.SemiBold),
                    maxLines = 1
                )
            }
            Text(
                body,
                style = MaterialTheme.typography.bodySmall.copy(color = scheme.onSurfaceVariant, lineHeight = 16.sp),
                maxLines = 2, overflow = TextOverflow.Ellipsis
            )
            if (status != null) {
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (leadingStatusIcon) {
                        Icon(FocusIcons.Lock, null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(
                        status,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (statusAccent) scheme.primary else scheme.onSurfaceVariant,
                            fontWeight = if (statusAccent) FontWeight.SemiBold else FontWeight.Normal
                        ),
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (progress != null) {
                Spacer(Modifier.height(5.dp))
                Box(
                    Modifier.fillMaxWidth().height(4.dp).clip(CircleShape)
                        .background(scheme.outline.copy(alpha = 0.3f))
                ) {
                    Box(
                        Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(4.dp).clip(CircleShape)
                            .background(scheme.primary)
                    )
                }
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
private fun DecorRow(rule: DecorRule, p: DecorProgress) {
    val ms = LocalStrings.current.mahalla
    val count = rule.unlockedCount(p)
    val (done, needed) = rule.progressToNext(p)
    val ruleText = when {
        rule.kind == DecorKind.WALL -> ms.ruleFullBlock
        rule.source == UnlockSource.BUILDINGS -> ms.ruleEveryBuildings.replace("{n}", "${rule.every}")
        else -> ms.ruleStreak.replace("{n}", "${rule.every}")
    }
    val next = when (rule.source) {
        UnlockSource.BUILDINGS -> ms.nextBuildings.replace("{n}", "${rule.nextUnlockAt(p)}")
        UnlockSource.STREAK -> ms.streakProgress.replace("{a}", "$done").replace("{b}", "$needed")
    }
    val status = if (count > 0) {
        ms.unlocked.replace("{n}", "$count") + "  ·  " + next
    } else when (rule.source) {
        UnlockSource.BUILDINGS -> ms.lockedBuildings.replace("{n}", "${rule.nextUnlockAt(p)}") + "  ·  $done/$needed"
        UnlockSource.STREAK -> ms.lockedStreak.replace("{n}", "${rule.every}") + "  ·  $done/$needed"
    }
    PlanRow(
        preview = { DecorPreview(rule.kind, Modifier.fillMaxWidth().height(46.dp)) },
        title = ms.decorName(rule.kind),
        chip = ruleText,
        body = ms.decorBlurb(rule.kind),
        status = status,
        statusAccent = count > 0,
        dim = count == 0,
        progress = if (count == 0) done.toFloat() / needed else null,
        leadingStatusIcon = count == 0
    )
}

/** One part on a small patch of ground, drawn with the same functions as the map. */
@Composable
internal fun DecorPreview(kind: DecorKind, modifier: Modifier = Modifier, variant: Int = 0) {
    val pal = mahallaPalette()
    val island = MaterialTheme.colorScheme.surface
    Canvas(modifier) {
        // 40 x 32 "dp" drawing box, scaled to the canvas.
        val s = minOf(size.width / 40f, size.height / 32f)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val ground = cy + 12f * s
        when (kind) {
            DecorKind.LAMP -> drawStreetLamp(pal, cx, ground + 3f * s, s * 1.15f, variant)
            DecorKind.BENCH -> drawBench(pal, cx, ground - 3f * s, s * 2f, variant)
            DecorKind.WELL -> drawWell(pal, cx, ground + 2f * s, s * 1.75f, variant)
            DecorKind.PLANE_TREE -> drawPlaneTree(pal, cx, ground + 3f * s, s * 0.72f, variant)
            DecorKind.FLOWER_BED -> drawFlowerBed(pal, cx, cy, s * 1.9f, variant)
            DecorKind.POND -> drawGuzarPond(pal, cx, cy, s * 1.3f, variant, island)
            DecorKind.BRIDGE -> {
                drawRect(
                    pal.grass.copy(alpha = 0.55f),
                    androidx.compose.ui.geometry.Offset(cx - 18f * s, cy - 8f * s),
                    androidx.compose.ui.geometry.Size(36f * s, 16f * s)
                )
                drawRect(
                    pal.water,
                    androidx.compose.ui.geometry.Offset(cx - 18f * s, cy - 2.6f * s),
                    androidx.compose.ui.geometry.Size(36f * s, 5.2f * s)
                )
                drawFootbridge(pal, cx, cy, s * 1.6f, variant)
            }
            DecorKind.WALL -> drawBlockWall(
                pal, cx - 15f * s, cy - 11f * s, cx + 15f * s, cy + 11f * s, s * 1.3f, variant = 2, gateHalf = 3f
            )
        }
    }
}

/** Build order: the current block's four plots by number, and the first blocks of the spiral. */
@Composable
private fun OrderDiagram(state: MahallaUiState) {
    val ms = LocalStrings.current.mahalla
    val scheme = MaterialTheme.colorScheme
    val n = state.map.progress.buildings
    val blockIndex = n / MapSpec.LOTS_PER_BLOCK
    val cell = state.map.blocks.getOrElse(blockIndex) { spiralCells(blockIndex + 1).last() }
    val order = lotOrderInBlock(cell)
    val numberOfSlot = IntArray(MapSpec.LOTS_PER_BLOCK).also { a -> order.forEachIndexed { k, slot -> a[slot] = k } }
    val builtHere = n % MapSpec.LOTS_PER_BLOCK

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        DiagramCard(ms.orderInBlock, Modifier.weight(1f)) {
            // Verge strips above and below, like on the map.
            Box(Modifier.width(102.dp).height(5.dp).clip(CircleShape).background(scheme.primary.copy(alpha = 0.18f)))
            Spacer(Modifier.height(4.dp))
            for (row in 0..1) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (col in 0..1) {
                        val k = numberOfSlot[row * 2 + col]
                        val built = k < builtHere
                        val next = k == builtHere
                        Box(
                            Modifier.size(width = 49.dp, height = 38.dp).clip(RoundedCornerShape(8.dp))
                                .background(
                                    when {
                                        next -> scheme.primary
                                        built -> scheme.primaryContainer
                                        else -> scheme.surface
                                    }
                                )
                                .border(1.dp, scheme.primary.copy(alpha = if (built) 0.25f else 0.5f), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (built) "✓" else "${k + 1}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        next -> scheme.onPrimary
                                        built -> scheme.onSurfaceVariant
                                        else -> scheme.primary
                                    }
                                )
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
            }
            Box(Modifier.width(102.dp).height(5.dp).clip(CircleShape).background(scheme.primary.copy(alpha = 0.18f)))
        }
        DiagramCard(ms.orderBlocks, Modifier.weight(1f)) {
            val spiral = spiralCells(9)
            for (by in -1..1) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (bx in -1..1) {
                        val idx = spiral.indexOf(BlockCell(bx, by))
                        val built = idx < blockIndex
                        val current = idx == blockIndex
                        Box(
                            Modifier.size(width = 32.dp, height = 26.dp).clip(RoundedCornerShape(6.dp))
                                .background(
                                    when {
                                        current -> scheme.primary
                                        built -> scheme.primaryContainer
                                        else -> scheme.surface
                                    }
                                )
                                .border(1.dp, scheme.primary.copy(alpha = if (current) 1f else 0.35f), RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "${idx + 1}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        current -> scheme.onPrimary
                                        built -> scheme.onSurfaceVariant
                                        else -> scheme.primary.copy(alpha = 0.75f)
                                    }
                                )
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun DiagramCard(title: String, modifier: Modifier, content: @Composable () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier
            .clip(shape)
            .border(1.dp, scheme.outline.copy(alpha = 0.45f), shape)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            title,
            style = MaterialTheme.typography.labelMedium.copy(color = scheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun RuleLine(n: Int, text: String) {
    val scheme = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        Box(
            Modifier.padding(top = 1.dp).size(18.dp).clip(CircleShape).background(scheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "$n",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp, lineHeight = 10.sp, fontWeight = FontWeight.Bold, color = scheme.primary
                )
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodySmall.copy(color = scheme.onSurface, lineHeight = 18.sp),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SmallPill(text: String, onClick: () -> Unit, filled: Boolean) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(50)
    Box(
        Modifier
            .clip(shape)
            .background(if (filled) scheme.primary else scheme.primary.copy(alpha = 0.1f))
            .semantics { role = Role.Button }
            .softClickable(onClick = onClick, shape = shape, pressedScale = 0.94f)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge.copy(
                color = if (filled) scheme.onPrimary else scheme.primary,
                fontWeight = FontWeight.SemiBold
            ),
            maxLines = 1
        )
    }
}
