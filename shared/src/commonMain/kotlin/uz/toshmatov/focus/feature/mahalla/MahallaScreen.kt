package uz.toshmatov.focus.feature.mahalla

import uz.toshmatov.focus.core.design.theme.FocusTextStyles
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import org.koin.compose.viewmodel.koinViewModel
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.components.FocusEmptyState
import uz.toshmatov.focus.core.design.components.FocusTopBar
import uz.toshmatov.focus.core.design.components.MahallaBuilding
import uz.toshmatov.focus.core.design.components.MahallaTree
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.core.localization.buildingName
import uz.toshmatov.focus.domain.model.BuildingType

@Composable
fun MahallaRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: MahallaViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsState()
    MahallaScreen(state = state, onBack = onBack, modifier = modifier)
}

@Composable
fun MahallaScreen(
    state: MahallaUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier = modifier.fillMaxSize().background(scheme.background)) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp, end = 20.dp,
                top = topInset + 54.dp + 10.dp,
                bottom = bottomInset + 24.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.buildings.isEmpty() && state.trees.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    FocusEmptyState(
                        icon = FocusIcons.Leaf,
                        title = strings.mahallaEmptyTitle,
                        subtitle = strings.mahallaEmptyBody
                    )
                }
            } else {
                item(span = { GridItemSpan(maxLineSpan) }) { MahallaSummary(state) }
                items(state.buildings, key = { it.sessionId }) { MahallaBuildingCard(it) }
                if (state.trees.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) { MahallaGrove(state.trees) }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        0f to scheme.background,
                        0.80f to scheme.background.copy(alpha = 0.96f),
                        1f to scheme.background.copy(alpha = 0.85f)
                    )
                )
                .padding(top = topInset)
                .padding(horizontal = 20.dp, vertical = 6.dp)
        ) {
            FocusTopBar(title = strings.mahallaTitle, onBack = onBack)
        }
    }
}

@Composable
private fun MahallaSummary(state: MahallaUiState) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    FocusCard(contentPadding = 14.dp) {
        Text(
            text = strings.mahallaCountSummary
                .replace("{b}", "${state.buildings.count { it.isComplete }}")
                .replace("{t}", "${state.treeCount}"),
            style = MaterialTheme.typography.titleSmall.copy(
                color = scheme.onSurface,
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            SummaryStat(strings.mahallaBuildingsLabel, "${state.completedCount}", Modifier.weight(1f))
            SummaryStat(
                strings.mahallaFocusLabel,
                "${state.totalFocusMinutes} ${strings.minutesShort}",
                Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            BuildingType.entries.forEach { type ->
                val n = state.countOf(type)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 2.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(scheme.primaryContainer.copy(alpha = if (n > 0) 1f else 0.45f))
                        .padding(vertical = 6.dp)
                        .clearAndSetSemantics { contentDescription = "${strings.buildingName(type)}: $n" },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MahallaBuilding(
                        type = type,
                        progress = 1f,
                        modifier = Modifier.width(36.dp),
                        animateEntrance = false,
                        reduceMotion = true
                    )
                    Text(
                        text = "$n",
                        style = FocusTextStyles.Stat.copy(
                            fontSize = 13.sp,
                            color = if (n > 0) scheme.onSurface else scheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    }
}

/** Habit trees: small, below the buildings (one per habit done on a day). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MahallaGrove(trees: List<MahallaTreeItem>) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    FocusCard(contentPadding = 12.dp) {
        Text(
            text = "${strings.mahallaTreesLabel}: ${trees.size}",
            style = MaterialTheme.typography.labelMedium.copy(color = scheme.onSurfaceVariant)
        )
        Spacer(Modifier.height(8.dp))
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(scheme.primaryContainer.copy(alpha = 0.6f))
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            trees.forEach { tree ->
                MahallaTree(
                    pomegranate = tree.isPomegranate,
                    modifier = Modifier.width(34.dp),
                    contentDescription = strings.mahallaTreeDescription
                )
            }
        }
    }
}

@Composable
private fun SummaryStat(label: String, value: String, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(color = scheme.onSurfaceVariant)
        )
        Text(
            text = value,
            style = FocusTextStyles.Stat.copy(
                color = scheme.primary
            )
        )
    }
}

@Composable
private fun MahallaBuildingCard(item: MahallaBuildingItem) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    val name = strings.buildingName(item.type)
    val date = remember(item.startedAtUtc) { formatDay(item.startedAtUtc) }
    val detail = "$date  •  ${item.focusMinutes} ${strings.minutesShort}"

    FocusCard(contentPadding = 10.dp) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(scheme.primaryContainer)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            // Static render (no entrance, no ambient loops): cheap with many cards, LazyGrid draws only visible ones.
            MahallaBuilding(
                type = item.type,
                progress = item.progress,
                modifier = Modifier.fillMaxWidth(),
                contentDescription = name,
                animateEntrance = false,
                reduceMotion = true
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = name,
            style = FocusTextStyles.BuildingName.copy(fontSize = 15.sp, color = scheme.onSurface),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = detail,
            style = MaterialTheme.typography.labelMedium.copy(color = scheme.onSurfaceVariant),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!item.isComplete) {
            Text(
                text = strings.mahallaPausedConstruction,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = scheme.onSurfaceVariant.copy(alpha = 0.8f),
                    fontSize = 11.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatDay(utcMs: Long): String {
    val d = Instant.fromEpochMilliseconds(utcMs).toLocalDateTime(TimeZone.currentSystemDefault())
    return "${d.day.toString().padStart(2, '0')}.${(d.month.ordinal + 1).toString().padStart(2, '0')}"
}
