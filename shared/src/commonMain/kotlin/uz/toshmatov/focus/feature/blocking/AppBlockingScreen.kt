package uz.toshmatov.focus.feature.blocking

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import uz.toshmatov.focus.core.localization.AppLanguage
import uz.toshmatov.focus.core.localization.IosBlockingStrings
import uz.toshmatov.focus.core.localization.UsageAccessStrings
import uz.toshmatov.focus.core.localization.getIosBlockingStrings
import uz.toshmatov.focus.core.localization.getUsageAccessStrings
import uz.toshmatov.focus.domain.model.UserPreferences
import uz.toshmatov.focus.domain.repository.PreferencesRepository
import uz.toshmatov.focus.feature.blocking.component.IosAppSelectionCard
import uz.toshmatov.focus.feature.blocking.component.IosScreenTimePermissionCard
import uz.toshmatov.focus.core.design.components.FocusEmptyState
import uz.toshmatov.focus.core.design.components.FocusTextField
import uz.toshmatov.focus.core.design.components.TabContentTopGap
import uz.toshmatov.focus.core.design.icon.FocusIcons
import uz.toshmatov.focus.core.localization.LocalStrings
import uz.toshmatov.focus.domain.model.BlockingAuthorizationStatus
import uz.toshmatov.focus.feature.blocking.component.AppPickerBottomSheet
import uz.toshmatov.focus.feature.blocking.component.BlockableAppItemCard
import uz.toshmatov.focus.feature.blocking.component.BlockingModeSelector
import uz.toshmatov.focus.feature.blocking.component.MasterProtectionCard
import uz.toshmatov.focus.feature.blocking.component.PermissionBannerCard
import uz.toshmatov.focus.feature.blocking.mvi.AppBlockingIntent
import uz.toshmatov.focus.feature.blocking.mvi.AppBlockingUiState

@Composable
fun AppBlockingRoute(
    modifier: Modifier = Modifier
) {
    val viewModel: AppBlockingViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsState()
    val preferencesRepository: PreferencesRepository = koinInject()
    val prefs by preferencesRepository.observePreferences().collectAsState(initial = UserPreferences())
    val iosStrings = getIosBlockingStrings(
        AppLanguage.entries.find { it.code == prefs.languageCode } ?: AppLanguage.UZ,
        prefs.uzbekNewAlphabet
    )
    val language = AppLanguage.entries.find { it.code == prefs.languageCode } ?: AppLanguage.UZ
    AppBlockingScreen(
        state = state,
        onIntent = viewModel::onIntent,
        modifier = modifier,
        iosStrings = iosStrings,
        usageStrings = getUsageAccessStrings(language, prefs.uzbekNewAlphabet)
    )
}

@Composable
fun AppBlockingScreen(
    state: AppBlockingUiState,
    onIntent: (AppBlockingIntent) -> Unit,
    modifier: Modifier = Modifier,
    iosStrings: IosBlockingStrings? = null,
    usageStrings: UsageAccessStrings? = null
) {
    val strings = LocalStrings.current
    val scheme = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    val config = state.config
    val filteredApps = state.filteredApps
    // iOS: apps are picked in Apple's own picker; only the counts reach Kotlin.
    val systemSelection = state.systemSelection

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
                .padding(top = topInset + TabContentTopGap, bottom = 135.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Count only apps present in the available list, so it never exceeds the total.
            val selectedInstalledCount = systemSelection?.apps ?: state.availableDeviceApps.count { app ->
                config.selectedApps.any { it.packageName == app.packageName }
            }

            // 1. Master Protection Switch Card
            MasterProtectionCard(
                isEnabled = config.isEnabled,
                blockedAppsCount = selectedInstalledCount,
                onToggleProtection = { onIntent(AppBlockingIntent.ToggleProtection(it)) }
            )

            // 2. Authorization Status Banner
            if (state.authorizationStatus != BlockingAuthorizationStatus.AUTHORIZED && systemSelection != null && iosStrings != null) {
                Spacer(modifier = Modifier.height(14.dp))
                IosScreenTimePermissionCard(
                    status = state.authorizationStatus,
                    strings = iosStrings,
                    onRequest = { onIntent(AppBlockingIntent.RequestSystemPermission) }
                )
            } else if (state.authorizationStatus != BlockingAuthorizationStatus.AUTHORIZED) {
                Spacer(modifier = Modifier.height(14.dp))
                PermissionBannerCard(
                    onRequestPermission = { onIntent(AppBlockingIntent.RequestSystemPermission) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. Blocking Mode Selector
            BlockingModeSelector(
                selectedMode = config.mode,
                onSelectMode = { onIntent(AppBlockingIntent.SelectMode(it)) }
            )

            Spacer(modifier = Modifier.height(26.dp))

            if (systemSelection != null && iosStrings != null) {
                IosAppSelectionCard(
                    selection = systemSelection,
                    strings = iosStrings,
                    onOpenPicker = { onIntent(AppBlockingIntent.OpenSystemPicker) }
                )
            } else {
                // 4. Device Applications Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = strings.selectAppsTitle.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = scheme.onSurfaceVariant.copy(alpha = 0.8f),
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.1.sp
                            ),
                            modifier = Modifier.padding(start = 4.dp)
                        )
                        Text(
                            text = "$selectedInstalledCount / ${state.availableDeviceApps.size} ${strings.blockedAppsCount}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = scheme.onSurfaceVariant,
                                fontSize = 12.sp
                            ),
                            modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 5. Search Field
                FocusTextField(
                    value = state.searchQuery,
                    onValueChange = { onIntent(AppBlockingIntent.UpdateSearchQuery(it)) },
                    placeholder = strings.searchApps,
                    leadingIcon = {
                        Icon(
                            imageVector = FocusIcons.Search,
                            contentDescription = null,
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 6. Apps List
                if (filteredApps.isEmpty()) {
                    FocusEmptyState(
                        icon = FocusIcons.EmptyBox,
                        title = strings.noAppsFound,
                        subtitle = strings.noAppsFoundDesc,
                        verticalPadding = 24.dp
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        filteredApps.forEach { app ->
                            val isSelected = config.selectedApps.any { it.packageName == app.packageName }
                            BlockableAppItemCard(
                                app = app,
                                isSelected = isSelected,
                                onToggle = { onIntent(AppBlockingIntent.ToggleAppSelection(app)) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }

    }

    if (state.isUsageDisclosureVisible && usageStrings != null) {
        AlertDialog(
            onDismissRequest = { onIntent(AppBlockingIntent.DismissUsageDisclosure) },
            title = { Text(usageStrings.title) },
            text = {
                Text(
                    text = usageStrings.body,
                    modifier = Modifier.verticalScroll(rememberScrollState())
                )
            },
            confirmButton = {
                TextButton(onClick = { onIntent(AppBlockingIntent.ConfirmUsageDisclosure) }) {
                    Text(usageStrings.proceed)
                }
            },
            dismissButton = {
                TextButton(onClick = { onIntent(AppBlockingIntent.DismissUsageDisclosure) }) {
                    Text(usageStrings.cancel)
                }
            }
        )
    }

    // Modal BottomSheet for selecting from Real Installed Apps on Device
    if (state.isAppPickerOpen) {
        AppPickerBottomSheet(
            searchQuery = state.searchQuery,
            onSearchQueryChange = { onIntent(AppBlockingIntent.UpdateSearchQuery(it)) },
            filteredApps = filteredApps,
            selectedApps = config.selectedApps,
            onToggleAppSelection = { onIntent(AppBlockingIntent.ToggleAppSelection(it)) },
            onDismiss = { onIntent(AppBlockingIntent.CloseAppPicker) }
        )
    }
}
