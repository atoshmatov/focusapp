package uz.toshmatov.focus.feature.settings

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import uz.toshmatov.focus.core.mvi.MviViewModel
import uz.toshmatov.focus.core.navigation.Screen
import uz.toshmatov.focus.domain.achievement.AchievementTracker
import uz.toshmatov.focus.domain.repository.PreferencesRepository
import uz.toshmatov.focus.domain.repository.SessionRepository
import uz.toshmatov.focus.domain.repository.TaskRepository
import uz.toshmatov.focus.domain.sound.FocusSoundController
import uz.toshmatov.focus.domain.backup.BackupError
import uz.toshmatov.focus.domain.backup.BackupParseResult
import uz.toshmatov.focus.domain.backup.BackupService
import uz.toshmatov.focus.feature.settings.mvi.BackupStatus
import uz.toshmatov.focus.feature.settings.mvi.PendingImport
import uz.toshmatov.focus.platform.BackupFileHandler
import uz.toshmatov.focus.platform.PlatformClock
import kotlinx.coroutines.CancellationException
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import uz.toshmatov.focus.feature.settings.mvi.SettingsEffect
import uz.toshmatov.focus.feature.settings.mvi.SettingsIntent
import uz.toshmatov.focus.feature.settings.mvi.SettingsUiState

class SettingsViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val sessionRepository: SessionRepository,
    private val taskRepository: TaskRepository,
    private val achievementTracker: AchievementTracker,
    private val focusSoundController: FocusSoundController? = null,
    private val backupService: BackupService,
    private val backupFiles: BackupFileHandler,
    private val clock: PlatformClock
) : MviViewModel<SettingsUiState, SettingsIntent, SettingsEffect>(SettingsUiState()) {

    init {
        observePreferences()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            preferencesRepository.observePreferences().collect { prefs ->
                updateState { copy(preferences = prefs) }
            }
        }
    }

    override fun onIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.ToggleSound -> {
                viewModelScope.launch {
                    preferencesRepository.updatePreferences(currentState.preferences.copy(soundEnabled = intent.enabled))
                }
            }
            is SettingsIntent.ToggleDailyReminder -> viewModelScope.launch {
                preferencesRepository.updatePreferences(currentState.preferences.copy(dailyReminderEnabled = intent.enabled))
            }
            is SettingsIntent.SetDailyReminderTime -> viewModelScope.launch {
                preferencesRepository.updatePreferences(currentState.preferences.copy(dailyReminderTime = intent.time))
            }
            is SettingsIntent.ToggleMahallaDecay -> viewModelScope.launch {
                preferencesRepository.updatePreferences(currentState.preferences.copy(mahallaDecayEnabled = intent.enabled))
            }
            is SettingsIntent.ToggleHaptics -> {
                viewModelScope.launch {
                    preferencesRepository.updatePreferences(currentState.preferences.copy(hapticsEnabled = intent.enabled))
                }
            }
            is SettingsIntent.SelectTheme -> {
                viewModelScope.launch {
                    preferencesRepository.updatePreferences(currentState.preferences.copy(darkTheme = intent.darkTheme))
                }
            }
            is SettingsIntent.SelectAccentPalette -> {
                viewModelScope.launch {
                    preferencesRepository.updatePreferences(currentState.preferences.copy(accentPalette = intent.paletteId))
                }
            }
            is SettingsIntent.SelectLanguage -> {
                viewModelScope.launch {
                    preferencesRepository.updatePreferences(currentState.preferences.copy(languageCode = intent.langCode))
                }
            }
            is SettingsIntent.SetUzbekNewAlphabet -> {
                viewModelScope.launch {
                    preferencesRepository.updatePreferences(currentState.preferences.copy(uzbekNewAlphabet = intent.enabled))
                }
            }
            is SettingsIntent.ToggleAutoBreaks -> {
                viewModelScope.launch {
                    preferencesRepository.updatePreferences(currentState.preferences.copy(autoStartBreaks = intent.enabled))
                }
            }
            is SettingsIntent.SetDailyGoal -> {
                viewModelScope.launch {
                    preferencesRepository.updatePreferences(currentState.preferences.copy(dailyGoalMinutes = intent.minutes))
                }
            }
            is SettingsIntent.SetBreakDuration -> {
                viewModelScope.launch {
                    preferencesRepository.updatePreferences(currentState.preferences.copy(breakDurationMinutes = intent.minutes))
                }
            }
            is SettingsIntent.ToggleKeepScreenAwake -> {
                viewModelScope.launch {
                    preferencesRepository.updatePreferences(currentState.preferences.copy(keepScreenAwake = intent.enabled))
                }
            }
            is SettingsIntent.SetSoundChime -> {
                viewModelScope.launch {
                    preferencesRepository.updatePreferences(currentState.preferences.copy(soundChime = intent.chime))
                }
            }
            is SettingsIntent.SetFocusSound -> viewModelScope.launch {
                val prefs = currentState.preferences
                preferencesRepository.updatePreferences(prefs.copy(focusSound = intent.sound.id))
                focusSoundController?.preview(intent.sound, prefs.focusSoundVolume)
            }
            is SettingsIntent.SetFocusSoundVolume -> viewModelScope.launch {
                preferencesRepository.updatePreferences(currentState.preferences.copy(focusSoundVolume = intent.volume.coerceIn(0f, 1f)))
            }
            is SettingsIntent.ExportBackup -> exportBackup()
            is SettingsIntent.ImportBackup -> importBackup()
            is SettingsIntent.ConfirmImportBackup -> confirmImport()
            is SettingsIntent.DismissImportBackup -> updateState { copy(pendingImport = null) }
            is SettingsIntent.ReplayOnboarding -> {
                sendEffect(SettingsEffect.NavigateTo(Screen.OnboardingReplay.route))
            }
            is SettingsIntent.RequestClearAllData -> {
                updateState { copy(showClearDataDialog = true) }
            }
            is SettingsIntent.ConfirmClearAllData -> {
                viewModelScope.launch {
                    sessionRepository.clearAllSessions()
                    taskRepository.clearAllTasks()
                    preferencesRepository.clearPreferences()
                    achievementTracker.reset()
                    updateState { copy(showClearDataDialog = false) }
                    sendEffect(SettingsEffect.DataCleared)
                    sendEffect(SettingsEffect.NavigateTo(Screen.Welcome.route))
                }
            }
            is SettingsIntent.DismissClearDataDialog -> {
                updateState { copy(showClearDataDialog = false) }
            }
        }
    }

    private fun exportBackup() {
        if (currentState.backupBusy) return
        viewModelScope.launch {
            updateState { copy(backupBusy = true, backupStatus = BackupStatus.None) }
            val status = try {
                val today = Instant.fromEpochMilliseconds(clock.currentTimeUtcMillis())
                    .toLocalDateTime(TimeZone.currentSystemDefault()).date.toString()
                val saved = backupFiles.export(BackupService.fileName(today), backupService.exportJson())
                if (saved) BackupStatus.ExportDone else BackupStatus.None // cancelled: say nothing
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                BackupStatus.ExportFailed
            }
            updateState { copy(backupBusy = false, backupStatus = status) }
        }
    }

    /** Picks and validates the file; nothing is replaced until the user confirms the dialog. */
    private fun importBackup() {
        if (currentState.backupBusy) return
        viewModelScope.launch {
            updateState { copy(backupBusy = true, backupStatus = BackupStatus.None) }
            try {
                val text = backupFiles.pick()
                if (text == null) {
                    updateState { copy(backupBusy = false) }
                    return@launch
                }
                when (val result = backupService.parse(text)) {
                    is BackupParseResult.Valid ->
                        updateState { copy(backupBusy = false, pendingImport = PendingImport(result.backup)) }
                    is BackupParseResult.Invalid ->
                        updateState { copy(backupBusy = false, backupStatus = BackupStatus.ImportFailed(result.error)) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                updateState { copy(backupBusy = false, backupStatus = BackupStatus.ImportFailed(BackupError.UNREADABLE)) }
            }
        }
    }

    private fun confirmImport() {
        val pending = currentState.pendingImport ?: return
        viewModelScope.launch {
            updateState { copy(pendingImport = null) }
            val status = try {
                backupService.restore(pending.backup)
                BackupStatus.ImportDone
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                BackupStatus.ImportFailed(BackupError.CORRUPT)
            }
            updateState { copy(backupStatus = status) }
        }
    }
}
