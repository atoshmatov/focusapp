package uz.toshmatov.focus.core.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import uz.toshmatov.focus.core.design.icon.FocusIcons

/**
 * Premium Calm Modal BottomSheet.
 * Modeled after the Genomika bottom sheet: full width, 28dp top corner radius,
 * subtle drag handle, and bottom navigation bar insets.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusBottomSheet(
    onDismiss: () -> Unit,
    title: String? = null,
    skipPartiallyExpanded: Boolean = true,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = skipPartiallyExpanded),
        sheetMaxWidth = Dp.Unspecified,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        containerColor = scheme.surface,
        dragHandle = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(scheme.outline.copy(alpha = 0.5f))
                )
            }
        },
        // Insets are applied once, below, as ime U navigationBars (the keyboard already covers the nav bar).
        contentWindowInsets = { WindowInsets(0) }
    ) {
        BoxWithConstraints {
            val cap = if (constraints.hasBoundedHeight) maxHeight * 0.88f else Dp.Unspecified
            val hPad = FocusBottomSheetDefaults.HorizontalPadding
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = cap)
                    .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
            ) {
                if (title != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = hPad)
                            .padding(bottom = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = scheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .softClickable(
                                    onClick = onDismiss,
                                    shape = CircleShape,
                                    pressedScale = 0.88f
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = FocusIcons.Close,
                                contentDescription = "Close",
                                tint = scheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                if (footer == null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = hPad)
                            .padding(bottom = 24.dp)
                    ) { content() }
                } else {
                    // Floating footer: content scrolls underneath it (a short fade keeps the buttons legible)
                    // and gets bottom space equal to the footer height, so the last field can still be reached.
                    val density = LocalDensity.current
                    var footerHeight by remember { mutableStateOf(0.dp) }
                    Box(modifier = Modifier.weight(1f, fill = false).fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = hPad)
                                .padding(bottom = footerHeight + 8.dp)
                        ) { content() }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .onSizeChanged { footerHeight = with(density) { it.height.toDp() } }
                                .background(
                                    Brush.verticalGradient(
                                        0f to scheme.surface.copy(alpha = 0f),
                                        0.28f to scheme.surface.copy(alpha = 0.92f),
                                        1f to scheme.surface
                                    )
                                )
                                .padding(horizontal = hPad)
                                .padding(top = 28.dp, bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) { footer() }
                    }
                }
            }
        }
    }
}

object FocusBottomSheetDefaults {
    /** Inner horizontal padding of every sheet; horizontal scrollers bleed through it (see bleedHorizontally). */
    val HorizontalPadding = 24.dp
}
