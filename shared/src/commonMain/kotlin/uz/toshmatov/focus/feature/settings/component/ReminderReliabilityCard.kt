package uz.toshmatov.focus.feature.settings.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import org.koin.compose.koinInject
import uz.toshmatov.focus.core.design.components.CalmSecondaryButton
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.platform.ReminderReliability

/**
 * "For reliable reminders": shows what stops timed reminders (battery optimization, missing exact-alarm
 * permission) with a button that opens the matching system screen. Re-reads the state when the user comes back.
 */
@Composable
fun ReminderReliabilityCard(
    modifier: Modifier = Modifier,
    reliability: ReminderReliability = koinInject()
) {
    if (!reliability.isApplicable) return
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme

    var batteryOptimized by remember { mutableStateOf(reliability.isBatteryOptimized()) }
    var exactMissing by remember { mutableStateOf(reliability.isExactAlarmMissing()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        batteryOptimized = reliability.isBatteryOptimized()
        exactMissing = reliability.isExactAlarmMissing()
    }

    FocusCard(modifier = modifier.fillMaxWidth(), contentPadding = 18.dp) {
        Text(
            text = strings.reliabilityTitle,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = scheme.onSurface
        )
        Spacer(Modifier.height(6.dp))
        if (!batteryOptimized && !exactMissing) {
            Text(
                text = strings.reliabilityOk,
                style = MaterialTheme.typography.bodySmall.copy(color = scheme.primary, fontWeight = FontWeight.Medium)
            )
        }
        if (batteryOptimized) {
            Text(
                text = strings.reliabilityBatteryDesc,
                style = MaterialTheme.typography.bodySmall.copy(color = scheme.onSurfaceVariant)
            )
            Spacer(Modifier.height(10.dp))
            CalmSecondaryButton(
                text = strings.reliabilityBatteryButton,
                onClick = reliability::openBatterySettings,
                icon = FocusIcons.Bell,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (exactMissing) {
            if (batteryOptimized) Spacer(Modifier.height(16.dp))
            Text(
                text = strings.reliabilityExactDesc,
                style = MaterialTheme.typography.bodySmall.copy(color = scheme.onSurfaceVariant)
            )
            Spacer(Modifier.height(10.dp))
            CalmSecondaryButton(
                text = strings.reliabilityExactButton,
                onClick = reliability::openExactAlarmSettings,
                icon = FocusIcons.Clock,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
