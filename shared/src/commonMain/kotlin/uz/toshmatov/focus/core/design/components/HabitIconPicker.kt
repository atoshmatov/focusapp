package uz.toshmatov.focus.core.design.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.design.icon.HabitIcon
import uz.toshmatov.focus.core.design.icon.HabitIconCategory
import uz.toshmatov.focus.core.design.icon.HabitIcons
import uz.toshmatov.focus.core.design.icon.container
import uz.toshmatov.focus.core.design.icon.content
import uz.toshmatov.focus.core.design.theme.FocusTheme
import uz.toshmatov.focus.core.localization.AppLanguage
import uz.toshmatov.focus.core.localization.HabitIconStrings
import uz.toshmatov.focus.core.localization.getHabitIconStrings

private val CellSize = 52.dp
private val BadgeSize = 44.dp
private val CellGap = 8.dp

/**
 * Category tabs (horizontal scroll) + a grid of that category's icons.
 * - The tab row scrolls with [tabsContentPadding] as *inner* padding, so chips never clip at the edges:
 *   pass the sheet's horizontal padding here and let the picker bleed edge-to-edge if needed.
 * - The grid height is fixed to the tallest category, so switching tabs never makes the sheet jump.
 * - Selection: 2dp tone ring with a 2dp gap, a small check badge and a gentle spring lift.
 */
@Composable
fun HabitIconPicker(
    selectedId: String,
    onSelect: (String) -> Unit,
    strings: HabitIconStrings,
    modifier: Modifier = Modifier,
    /** Parent's horizontal padding: the tab row bleeds through it and re-applies it inside (no edge clipping). */
    edgePadding: androidx.compose.ui.unit.Dp = 0.dp,
    gridHorizontalPadding: androidx.compose.ui.unit.Dp = 0.dp
) {
    val selectedIcon = HabitIcons.resolve(selectedId)
    var category by remember { mutableStateOf(selectedIcon.category) }
    val categories = HabitIconCategory.entries
    val tabState = rememberLazyListState()
    LaunchedEffect(category) {
        val index = categories.indexOf(category)
        val visible = tabState.layoutInfo.visibleItemsInfo
        val fullyVisible = visible.any { it.index == index && it.offset >= 0 &&
            it.offset + it.size <= tabState.layoutInfo.viewportEndOffset }
        if (!fullyVisible) tabState.animateScrollToItem(index)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        LazyRow(
            state = tabState,
            modifier = Modifier
                .fillMaxWidth()
                .bleedHorizontally(edgePadding),
            contentPadding = PaddingValues(horizontal = edgePadding),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories, key = { it.name }) { cat ->
                CategoryTab(
                    label = strings.category(cat),
                    selected = cat == category,
                    containsSelection = cat == selectedIcon.category,
                    onClick = { category = cat }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = gridHorizontalPadding)
        ) {
            val columns = ((maxWidth + CellGap) / (CellSize + CellGap)).toInt().coerceAtLeast(4)
            val maxRows = HabitIcons.byCategory.values.maxOf { (it.size + columns - 1) / columns }
            val gridHeight = CellSize * maxRows + CellGap * (maxRows - 1)

            AnimatedContent(
                targetState = category,
                transitionSpec = { fadeIn(tween(180, delayMillis = 60)) togetherWith fadeOut(tween(120)) },
                label = "habit-icon-grid"
            ) { cat ->
                val icons = HabitIcons.byCategory.getValue(cat)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(gridHeight),
                    verticalArrangement = Arrangement.spacedBy(CellGap)
                ) {
                    icons.chunked(columns).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            row.forEach { icon ->
                                IconCell(
                                    icon = icon,
                                    selected = icon.id == selectedIcon.id,
                                    onClick = { onSelect(icon.id) }
                                )
                            }
                            // Keep the last row on the same column grid as the rows above.
                            repeat(columns - row.size) { Spacer(Modifier.size(CellSize)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryTab(
    label: String,
    selected: Boolean,
    containsSelection: Boolean,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(50)
    val bg by animateColorAsState(
        if (selected) scheme.primary else scheme.surfaceVariant.copy(alpha = 0.55f),
        tween(180), label = "tab-bg"
    )
    val fg by animateColorAsState(
        if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
        tween(180), label = "tab-fg"
    )
    Row(
        modifier = Modifier
            .semantics {
                role = Role.Tab
                this.selected = selected
            }
            .softClickable(onClick = onClick, shape = shape, pressedScale = 0.95f)
            .background(bg, shape)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = fg,
            maxLines = 1
        )
        if (containsSelection && !selected) {
            Spacer(Modifier.width(6.dp))
            Box(
                Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(scheme.primary)
            )
        }
    }
}

@Composable
private fun IconCell(
    icon: HabitIcon,
    selected: Boolean,
    onClick: () -> Unit
) {
    val tone = icon.tone.content()
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow),
        label = "cell-scale"
    )
    val ring by animateColorAsState(
        if (selected) tone else Color.Transparent,
        tween(160), label = "cell-ring"
    )
    val checkAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(160),
        label = "cell-check"
    )
    Box(
        modifier = Modifier
            .size(CellSize)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics {
                role = Role.RadioButton
                this.selected = selected
                contentDescription = icon.id.replace('_', ' ')
            },
        contentAlignment = Alignment.Center
    ) {
        // The press (and Android's circular ripple) lives on the ring; the check badge sits outside that
        // clip so the corner badge is never cut off by the circle.
        Box(
            Modifier
                .size(CellSize)
                .softClickable(onClick = onClick, shape = CircleShape, pressedScale = 0.9f)
                .border(2.dp, ring, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            HabitIconBadge(icon = icon, size = BadgeSize, iconSize = 22.dp)
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 1.dp, y = 1.dp)
                .graphicsLayer {
                    alpha = checkAlpha
                    scaleX = 0.6f + 0.4f * checkAlpha
                    scaleY = 0.6f + 0.4f * checkAlpha
                }
                .size(18.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .padding(2.dp)
                .clip(CircleShape)
                .background(tone),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = FocusIcons.Check,
                contentDescription = null,
                tint = icon.tone.container(),
                modifier = Modifier.size(9.dp)
            )
        }
    }
}

@Preview
@Composable
private fun HabitIconPickerPreview() {
    FocusTheme {
        HabitIconPicker(
            selectedId = "water",
            onSelect = {},
            strings = getHabitIconStrings(AppLanguage.UZ)
        )
    }
}
