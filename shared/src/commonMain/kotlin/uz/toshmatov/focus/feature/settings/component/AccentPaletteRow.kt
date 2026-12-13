package uz.toshmatov.focus.feature.settings.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.design.theme.AccentPalette
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.core.localization.themes

/** Row of colour swatches, one per [AccentPalette]; the swatch shows the palette in the currently shown brightness. */
@Composable
fun AccentPaletteRow(
    selected: AccentPalette,
    dark: Boolean,
    onSelect: (AccentPalette) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val names = LocalStrings.current.themes
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        AccentPalette.entries.forEach { palette ->
            val isSelected = palette == selected
            val tones = palette.tones(dark)
            val name = names.nameOf(palette)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .semantics { role = Role.RadioButton; this.selected = isSelected; contentDescription = name }
                    .softClickable(onClick = { onSelect(palette) }, shape = CircleShape, pressedScale = 0.92f)
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(tones.background)
                        .border(if (isSelected) 2.5.dp else 1.dp, if (isSelected) scheme.primary else scheme.outline, CircleShape)
                        .padding(5.dp)
                        .clip(CircleShape)
                        .background(tones.accent),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(FocusIcons.Check, contentDescription = null, tint = tones.onAccent, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) scheme.onSurface else scheme.onSurfaceVariant
                    ),
                    maxLines = 1
                )
            }
        }
    }
}
