package uz.toshmatov.focus.feature.settings.component

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import focusapp.shared.generated.resources.Res
import focusapp.shared.generated.resources.flag_en
import focusapp.shared.generated.resources.flag_ru
import focusapp.shared.generated.resources.flag_uz
import org.jetbrains.compose.resources.painterResource
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.components.softClickable
import uz.toshmatov.focus.core.localization.AppLanguage
import uz.toshmatov.focus.core.localization.LocalStrings

@Composable
fun LanguageSelectorRow(
    selectedLanguageCode: String,
    onSelectLanguage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme

    FocusCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = 8.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppLanguage.entries.forEach { lang ->
                val isSelected = selectedLanguageCode == lang.code
                val chipShape = RoundedCornerShape(14.dp)

                val flagDrawable = when (lang) {
                    AppLanguage.UZ -> Res.drawable.flag_uz
                    AppLanguage.RU -> Res.drawable.flag_ru
                    AppLanguage.EN -> Res.drawable.flag_en
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(chipShape)
                        .background(
                            if (isSelected) scheme.primaryContainer
                            else scheme.surfaceVariant.copy(alpha = 0.35f)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) scheme.primary else scheme.outline.copy(alpha = 0.3f),
                            shape = chipShape
                        )
                        .softClickable(
                            onClick = { onSelectLanguage(lang.code) },
                            shape = chipShape,
                            pressedScale = 0.94f
                        )
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(flagDrawable),
                            contentDescription = lang.title,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = lang.title,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) scheme.onPrimaryContainer else scheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    }
}

/** Segmented "Alifbo" choice shown under the language cards while Uzbek is selected. */
@Composable
fun UzbekAlphabetSelector(
    newAlphabet: Boolean,
    onSelect: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val segments = listOf(false to strings.alphabetCurrent, true to strings.alphabetNew)

    FocusCard(modifier = modifier.fillMaxWidth(), contentPadding = 8.dp) {
        Column {
            Text(
                text = strings.alphabetLabel,
                style = MaterialTheme.typography.labelMedium.copy(color = scheme.onSurfaceVariant),
                modifier = Modifier.padding(start = 6.dp, top = 2.dp, bottom = 8.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                segments.forEach { (isNew, label) ->
                    val isSelected = newAlphabet == isNew
                    val shape = RoundedCornerShape(14.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(shape)
                            .background(
                                if (isSelected) scheme.primaryContainer
                                else scheme.surfaceVariant.copy(alpha = 0.35f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) scheme.primary else scheme.outline.copy(alpha = 0.3f),
                                shape = shape
                            )
                            .softClickable(
                                onClick = { onSelect(isNew) },
                                shape = shape,
                                pressedScale = 0.96f
                            )
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) scheme.onPrimaryContainer else scheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    }
}
