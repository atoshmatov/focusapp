package uz.toshmatov.focus.feature.mahalla

import uz.toshmatov.focus.core.design.theme.FocusTextStyles
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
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
    val isEmpty = state.buildings.isEmpty() && state.trees.isEmpty()
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    // Plan sheet and the "preview a type on plot 1" mode: view-only, never saved anywhere.
    var planOpen by rememberSaveable { mutableStateOf(false) }
    var previewName by rememberSaveable { mutableStateOf<String?>(null) }
    val preview = previewName?.let { name -> BuildingType.entries.firstOrNull { it.name == name } }
    val selected = state.map.buildings.firstOrNull { it.item.sessionId == selectedId }.takeIf { preview == null }

    Box(modifier = modifier.fillMaxSize().background(scheme.background)) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(top = topInset + 54.dp + 10.dp, bottom = bottomInset + 16.dp)
        ) {
            if (!isEmpty) {
                Box(Modifier.padding(horizontal = 20.dp)) { MahallaSummary(state) }
                Spacer(Modifier.height(12.dp))
            }
            MahallaMapView(
                map = state.map,
                selectedId = selected?.item?.sessionId,
                onSelect = { selectedId = it },
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp),
                preview = preview,
                topStart = { PlanButton(onClick = { planOpen = true }) },
                overlay = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MapOverlaySlot(visible = preview != null) {
                            val shown = remember { mutableStateOf<BuildingType?>(null) }
                            if (preview != null) shown.value = preview
                            shown.value?.let { PreviewBanner(it, onClose = { previewName = null }) }
                        }
                        MapOverlaySlot(visible = isEmpty && preview == null) {
                            FocusEmptyState(
                                icon = FocusIcons.Leaf,
                                title = strings.mahallaEmptyTitle,
                                subtitle = strings.mahallaEmptyBody,
                                verticalPadding = 16.dp
                            )
                        }
                        MapOverlaySlot(visible = !isEmpty && selected == null && preview == null) { MapHint(strings.mahalla.mapHint) }
                        MapOverlaySlot(visible = selected != null) {
                            // Keep the last card while it slides out.
                            val shown = remember { mutableStateOf<PlacedBuilding?>(null) }
                            if (selected != null) shown.value = selected
                            shown.value?.let { MahallaBuildingDetail(it, onClose = { selectedId = null }) }
                        }
                    }
                }
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(scheme.background)
                .padding(top = topInset)
                .padding(vertical = 6.dp) // FocusTopBar owns its horizontal insets
        ) {
            FocusTopBar(title = strings.mahallaTitle, onBack = onBack)
        }
    }

    if (planOpen) {
        MahallaPlanSheet(
            state = state,
            onDismiss = { planOpen = false },
            onPreview = { type ->
                selectedId = null
                previewName = type.name
                planOpen = false
            }
        )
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

internal fun formatDay(utcMs: Long): String {
    val d = Instant.fromEpochMilliseconds(utcMs).toLocalDateTime(TimeZone.currentSystemDefault())
    return "${d.day.toString().padStart(2, '0')}.${(d.month.ordinal + 1).toString().padStart(2, '0')}"
}
