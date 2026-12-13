package uz.toshmatov.focus.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import uz.toshmatov.focus.core.design.components.CalmSecondaryButton
import uz.toshmatov.focus.core.design.components.FocusCard
import uz.toshmatov.focus.core.design.components.FocusTopBar
import uz.toshmatov.focus.core.design.components.FocusTopBarContentOffset
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.design.theme.AccentPalette
import uz.toshmatov.focus.core.localization.AppLanguage
import uz.toshmatov.focus.core.localization.themes
import uz.toshmatov.focus.feature.settings.component.AccentPaletteRow
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.core.localization.rememberOnboardingStrings
import uz.toshmatov.focus.feature.settings.component.BackupCard
import uz.toshmatov.focus.feature.settings.component.BreakDurationSelectorCard
import uz.toshmatov.focus.feature.settings.component.ImportBackupConfirmDialog
import uz.toshmatov.focus.feature.settings.component.ClearDataConfirmDialog
import uz.toshmatov.focus.feature.settings.component.DailyGoalSelectorCard
import uz.toshmatov.focus.feature.settings.component.FocusSoundCard
import uz.toshmatov.focus.feature.settings.component.LanguageSelectorRow
import uz.toshmatov.focus.feature.settings.component.DailyReminderCard
import uz.toshmatov.focus.feature.settings.component.NotificationPermissionCard
import uz.toshmatov.focus.feature.settings.component.ReminderReliabilityCard
import uz.toshmatov.focus.feature.settings.component.SettingsSectionHeader
import uz.toshmatov.focus.feature.settings.component.SettingsSwitchRow
import uz.toshmatov.focus.feature.settings.component.ThemeMockupCard
import uz.toshmatov.focus.feature.settings.component.UzbekAlphabetSelector
import uz.toshmatov.focus.feature.settings.mvi.SettingsEffect
import uz.toshmatov.focus.feature.settings.mvi.SettingsIntent
import uz.toshmatov.focus.feature.settings.mvi.SettingsUiState

@Composable
fun SettingsRoute(
    onNavigate: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val viewModel: SettingsViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is SettingsEffect.NavigateTo -> onNavigate(effect.route)
                is SettingsEffect.DataCleared -> {}
            }
        }
    }

    SettingsScreen(
        state = state,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onIntent: (SettingsIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val onboardingStrings = rememberOnboardingStrings()
    val scheme = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()
    val preferences = state.preferences
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val palette = AccentPalette.fromId(preferences.accentPalette)
    val previewDark = preferences.darkTheme ?: isSystemInDarkTheme()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(scheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
                .padding(top = topInset + FocusTopBarContentOffset, bottom = 150.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // 1. Visual Mockup Theme Cards
            SettingsSectionHeader(title = strings.appearance.uppercase(), icon = FocusIcons.Sun)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ThemeMockupCard(
                    title = strings.themeLight,
                    isSelected = preferences.darkTheme == false,
                    onClick = { onIntent(SettingsIntent.SelectTheme(false)) },
                    isDark = false,
                    isSystem = false,
                    palette = palette,
                    modifier = Modifier.weight(1f)
                )

                ThemeMockupCard(
                    title = strings.themeDark,
                    isSelected = preferences.darkTheme == true,
                    onClick = { onIntent(SettingsIntent.SelectTheme(true)) },
                    isDark = true,
                    isSystem = false,
                    palette = palette,
                    modifier = Modifier.weight(1f)
                )

                ThemeMockupCard(
                    title = strings.themeSystem,
                    isSelected = preferences.darkTheme == null,
                    onClick = { onIntent(SettingsIntent.SelectTheme(null)) },
                    isDark = false,
                    isSystem = true,
                    palette = palette,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            FocusCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                Text(
                    text = strings.themes.accentTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = scheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))
                AccentPaletteRow(
                    selected = palette,
                    dark = previewDark,
                    onSelect = { onIntent(SettingsIntent.SelectAccentPalette(it.id)) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 2. Language Selector Section
            SettingsSectionHeader(title = strings.language.uppercase(), icon = FocusIcons.Globe)

            LanguageSelectorRow(
                selectedLanguageCode = preferences.languageCode,
                onSelectLanguage = { onIntent(SettingsIntent.SelectLanguage(it)) }
            )

            AnimatedVisibility(
                visible = preferences.languageCode == AppLanguage.UZ.code,
                enter = expandVertically(tween(280)) + fadeIn(tween(280)),
                exit = shrinkVertically(tween(250)) + fadeOut(tween(200))
            ) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    UzbekAlphabetSelector(
                        newAlphabet = preferences.uzbekNewAlphabet,
                        onSelect = { onIntent(SettingsIntent.SetUzbekNewAlphabet(it)) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. Daily Focus Goal Section
            SettingsSectionHeader(title = strings.dailyGoal.uppercase(), icon = FocusIcons.Flame)

            DailyGoalSelectorCard(
                dailyGoalMinutes = preferences.dailyGoalMinutes,
                onSelectGoal = { onIntent(SettingsIntent.SetDailyGoal(it)) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 4. Break Interval Duration Section
            SettingsSectionHeader(title = strings.breakDuration.uppercase(), icon = FocusIcons.Timer)

            BreakDurationSelectorCard(
                breakDurationMinutes = preferences.breakDurationMinutes,
                onSelectBreakDuration = { onIntent(SettingsIntent.SetBreakDuration(it)) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 5. Audio, Haptics & Screen Keep Awake Section
            SettingsSectionHeader(title = strings.notifications.uppercase(), icon = FocusIcons.Bell)

            FocusCard(modifier = Modifier.fillMaxWidth(), contentPadding = 18.dp) {
                SettingsSwitchRow(
                    icon = FocusIcons.Sun,
                    title = strings.keepScreenAwake,
                    description = strings.keepScreenAwakeDesc,
                    checked = preferences.keepScreenAwake,
                    onCheckedChange = { onIntent(SettingsIntent.ToggleKeepScreenAwake(it)) }
                )

                Spacer(modifier = Modifier.height(18.dp))

                SettingsSwitchRow(
                    icon = FocusIcons.Volume,
                    title = strings.soundEffects,
                    description = strings.soundEffectsDesc,
                    checked = preferences.soundEnabled,
                    onCheckedChange = { onIntent(SettingsIntent.ToggleSound(it)) }
                )

                Spacer(modifier = Modifier.height(18.dp))

                SettingsSwitchRow(
                    icon = FocusIcons.Vibrate,
                    title = strings.hapticFeedback,
                    description = strings.hapticFeedbackDesc,
                    checked = preferences.hapticsEnabled,
                    onCheckedChange = { onIntent(SettingsIntent.ToggleHaptics(it)) }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            FocusSoundCard(
                selectedSoundId = preferences.focusSound,
                volume = preferences.focusSoundVolume,
                onSelectSound = { onIntent(SettingsIntent.SetFocusSound(it)) },
                onVolumeChange = { onIntent(SettingsIntent.SetFocusSoundVolume(it)) }
            )

            Spacer(modifier = Modifier.height(12.dp))
            NotificationPermissionCard()
            Spacer(modifier = Modifier.height(12.dp))
            DailyReminderCard(preferences = preferences, onIntent = onIntent)
            ReminderReliabilityCard()

            Spacer(modifier = Modifier.height(24.dp))

            // Replay the first-run introduction
            SettingsSectionHeader(title = onboardingStrings.replayTitle.uppercase(), icon = FocusIcons.Sparkle)

            FocusCard(modifier = Modifier.fillMaxWidth(), contentPadding = 18.dp) {
                Text(
                    text = onboardingStrings.replayDescription,
                    style = MaterialTheme.typography.bodySmall.copy(color = scheme.onSurfaceVariant)
                )
                Spacer(modifier = Modifier.height(16.dp))
                CalmSecondaryButton(
                    text = onboardingStrings.replayTitle,
                    onClick = { onIntent(SettingsIntent.ReplayOnboarding) },
                    icon = FocusIcons.Sparkle,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 6. Privacy & Data
            SettingsSectionHeader(title = strings.privacyPolicy.uppercase(), icon = FocusIcons.Trash)

            FocusCard(modifier = Modifier.fillMaxWidth(), contentPadding = 18.dp) {
                Text(
                    text = strings.offlineStorageTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = scheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = strings.offlineStorageDesc,
                    style = MaterialTheme.typography.bodySmall.copy(color = scheme.onSurfaceVariant)
                )

                Spacer(modifier = Modifier.height(16.dp))

                CalmSecondaryButton(
                    text = strings.clearData,
                    onClick = { onIntent(SettingsIntent.RequestClearAllData) },
                    icon = FocusIcons.Trash,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            BackupCard(status = state.backupStatus, busy = state.backupBusy, onIntent = onIntent)

            Spacer(modifier = Modifier.height(28.dp))

            // 7. About / Philosophy Note
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "FocusFlow • v1.0.0",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = scheme.onSurfaceVariant
                    )
                    Text(
                        text = strings.philosophySubtitle,
                        style = MaterialTheme.typography.bodySmall.copy(color = scheme.onSurfaceVariant.copy(alpha = 0.7f))
                    )
                }
            }
        }

        // Translucent Pinned TopBar & Status Bar Layer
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
                .padding(vertical = 6.dp) // FocusTopBar owns its horizontal insets
        ) {
            FocusTopBar()
        }
    }

    // Modal Confirmation Dialog
    if (state.showClearDataDialog) {
        ClearDataConfirmDialog(
            onConfirm = { onIntent(SettingsIntent.ConfirmClearAllData) },
            onDismiss = { onIntent(SettingsIntent.DismissClearDataDialog) }
        )
    }

    state.pendingImport?.let { ImportBackupConfirmDialog(pending = it, onIntent = onIntent) }
}
