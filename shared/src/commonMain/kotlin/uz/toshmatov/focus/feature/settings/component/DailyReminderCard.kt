package uz.toshmatov.focus.feature.settings.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.components.TimeChipRow
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.core.localization.reminder
import uz.toshmatov.focus.domain.model.UserPreferences
import uz.toshmatov.focus.feature.settings.mvi.SettingsIntent

/** Evening choices for the daily nudge (default 19:00 first-class). */
private val DailyReminderTimes = listOf("09:00", "12:00", "17:00", "19:00", "20:00", "21:00", "22:00")

/** Two independent switches: the smart daily reminder (with its time) and the mahalla fading effect. */
@Composable
fun DailyReminderCard(
    preferences: UserPreferences,
    onIntent: (SettingsIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val texts = LocalStrings.current.reminder
    FocusCard(modifier = modifier.fillMaxWidth(), contentPadding = 18.dp) {
        SettingsSwitchRow(
            icon = FocusIcons.Bell,
            title = texts.dailyReminderTitle,
            description = texts.dailyReminderDesc,
            checked = preferences.dailyReminderEnabled,
            onCheckedChange = { onIntent(SettingsIntent.ToggleDailyReminder(it)) }
        )
        AnimatedVisibility(visible = preferences.dailyReminderEnabled) {
            Column {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = texts.reminderTimeLabel,
                    style = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
                Spacer(Modifier.height(6.dp))
                TimeChipRow(
                    selected = preferences.dailyReminderTime,
                    onSelect = { onIntent(SettingsIntent.SetDailyReminderTime(it)) },
                    options = (DailyReminderTimes + preferences.dailyReminderTime).distinct().sorted(),
                    edgePadding = 18.dp
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        SettingsSwitchRow(
            icon = FocusIcons.Leaf,
            title = texts.mahallaDecayTitle,
            description = texts.mahallaDecayDesc,
            checked = preferences.mahallaDecayEnabled,
            onCheckedChange = { onIntent(SettingsIntent.ToggleMahallaDecay(it)) }
        )
    }
}
