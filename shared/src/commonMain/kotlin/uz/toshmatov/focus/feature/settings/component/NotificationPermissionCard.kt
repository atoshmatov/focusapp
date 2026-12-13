package uz.toshmatov.focus.feature.settings.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.runtime.collectAsState
import uz.toshmatov.focus.core.localization.AppLanguage
import uz.toshmatov.focus.core.localization.getNotificationPermissionStrings
import uz.toshmatov.focus.domain.model.UserPreferences
import uz.toshmatov.focus.domain.repository.PreferencesRepository
import uz.toshmatov.focus.platform.NotificationPermissionStatus
import uz.toshmatov.focus.platform.NotificationScheduler

/** Shown only when the OS notification permission was denied: explains why reminders are silent and opens Settings. */
@Composable
fun NotificationPermissionCard(
    modifier: Modifier = Modifier,
    scheduler: NotificationScheduler = koinInject(),
    preferencesRepository: PreferencesRepository = koinInject()
) {
    val prefs by preferencesRepository.observePreferences().collectAsState(initial = UserPreferences())
    val strings = getNotificationPermissionStrings(
        AppLanguage.entries.find { it.code == prefs.languageCode } ?: AppLanguage.UZ,
        prefs.uzbekNewAlphabet
    )
    val scheme = MaterialTheme.colorScheme
    var status by remember { mutableStateOf(NotificationPermissionStatus.GRANTED) }
    // Re-read on entry and after the user returns from system Settings.
    var tick by remember { mutableStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { tick++ }
    LaunchedEffect(tick) { status = scheduler.permissionStatus() }
    if (status != NotificationPermissionStatus.DENIED) return

    FocusCard(modifier = modifier.fillMaxWidth(), contentPadding = 18.dp) {
        Text(
            text = strings.title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = scheme.onSurface
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = strings.description,
            style = MaterialTheme.typography.bodySmall.copy(color = scheme.onSurfaceVariant)
        )
        Spacer(Modifier.height(10.dp))
        CalmSecondaryButton(
            text = strings.button,
            onClick = scheduler::openNotificationSettings,
            icon = FocusIcons.Bell,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
