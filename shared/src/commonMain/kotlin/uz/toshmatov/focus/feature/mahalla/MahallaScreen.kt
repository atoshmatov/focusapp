package uz.toshmatov.focus.feature.mahalla

import uz.toshmatov.focus.core.design.theme.FocusTextStyles
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import org.koin.compose.viewmodel.koinViewModel
import uz.toshmatov.focus.core.design.components.FocusEmptyState
import uz.toshmatov.focus.core.design.components.FocusTopBar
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
    MahallaScreen(state = state, onBack = onBack, modifier = modifier, onIntent = viewModel::onIntent)
}

@Composable
fun MahallaScreen(
    state: MahallaUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onIntent: (MahallaIntent) -> Unit = {}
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

    val barHeight = topInset + MapTopBarHeight
    Box(modifier = modifier.fillMaxSize().clipToBounds().background(scheme.background)) {
        // The map is the whole screen: it runs under the status bar, the top bar and the navigation bar.
        MahallaMapView(
            map = state.map,
            selectedId = selected?.item?.sessionId,
            onSelect = { selectedId = it },
            modifier = Modifier.fillMaxSize(),
            preview = preview,
            topInset = barHeight,
            bottomInset = bottomInset,
            decay = state.decay,
            topStart = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!isEmpty) MahallaSummary(state)
                    PlanButton(onClick = { planOpen = true })
                }
            },
            overlay = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    MapOverlaySlot(visible = preview != null) {
                        val shown = remember { mutableStateOf<BuildingType?>(null) }
                        if (preview != null) shown.value = preview
                        shown.value?.let { PreviewBanner(it, onClose = { previewName = null }) }
                    }
                    MapOverlaySlot(visible = isEmpty && preview == null) {
                        // Glass backing so the text stays readable over roads and fields.
                        val glass = RoundedCornerShape(24.dp)
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clip(glass)
                                .background(scheme.surface.copy(alpha = 0.86f))
                                .border(1.dp, scheme.outline.copy(alpha = 0.35f), glass)
                                .padding(horizontal = 12.dp)
                        ) {
                            FocusEmptyState(
                                icon = FocusIcons.Leaf,
                                title = strings.mahallaEmptyTitle,
                                subtitle = strings.mahallaEmptyBody,
                                verticalPadding = 16.dp
                            )
                        }
                    }
                    val decayNote = state.decay != DecayLevel.NONE || state.justRevived
                    MapOverlaySlot(visible = !isEmpty && selected == null && preview == null && decayNote) {
                        MahallaDecayNote(revived = state.justRevived)
                    }
                    MapOverlaySlot(visible = !isEmpty && selected == null && preview == null && !decayNote) { MapHint(strings.mahalla.mapHint) }
                    MapOverlaySlot(visible = selected != null) {
                        // Keep the last card while it slides out.
                        val shown = remember { mutableStateOf<PlacedBuilding?>(null) }
                        if (selected != null) shown.value = selected
                        shown.value?.let { MahallaBuildingDetail(it, onClose = { selectedId = null }) }
                    }
                }
            }
        )

        if (state.justRevived) {
            MahallaReviveBurst(onDone = { onIntent(MahallaIntent.RevivalShown) }, modifier = Modifier.fillMaxSize())
        }

        // Glass top bar: transparent over the map, with a soft fade so the title stays readable.
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(barHeight + 12.dp)
                .background(
                    Brush.verticalGradient(
                        0f to scheme.background.copy(alpha = 0.78f),
                        0.7f to scheme.background.copy(alpha = 0.45f),
                        1f to Color.Transparent
                    )
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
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

/** Height of the pinned top bar below the status bar (bar 48 + 2 * 6 padding). */
private val MapTopBarHeight = 60.dp

/** Compact glass chip over the map: finished buildings, trees and focus minutes. */
@Composable
private fun MahallaSummary(state: MahallaUiState) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(scheme.surface.copy(alpha = 0.82f))
            .border(1.dp, scheme.outline.copy(alpha = 0.35f), shape)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SummaryStat(strings.mahallaBuildingsLabel, "${state.buildings.count { it.isComplete }}")
        SummaryStat(strings.mahallaTreesLabel, "${state.treeCount}")
        SummaryStat(strings.mahallaFocusLabel, "${state.totalFocusMinutes} ${strings.minutesShort}")
    }
}

@Composable
private fun SummaryStat(label: String, value: String, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = scheme.onSurfaceVariant),
            maxLines = 1
        )
        Text(
            text = value,
            style = FocusTextStyles.Stat.copy(fontSize = 15.sp, color = scheme.primary),
            maxLines = 1
        )
    }
}

internal fun formatDay(utcMs: Long): String {
    val d = Instant.fromEpochMilliseconds(utcMs).toLocalDateTime(TimeZone.currentSystemDefault())
    return "${d.day.toString().padStart(2, '0')}.${(d.month.ordinal + 1).toString().padStart(2, '0')}"
}
