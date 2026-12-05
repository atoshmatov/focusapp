package uz.toshmatov.focus.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import uz.toshmatov.focus.domain.model.FocusPreset
import uz.toshmatov.focus.domain.model.UserPreferences
import uz.toshmatov.focus.domain.repository.PreferencesRepository
import uz.toshmatov.focus.platform.PlatformKeyValueStorage
import uz.toshmatov.focus.platform.createPlatformKeyValueStorage

class PreferencesRepositoryImpl(
    private val storage: PlatformKeyValueStorage = createPlatformKeyValueStorage()
) : PreferencesRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val preferencesState = MutableStateFlow(loadInitialPreferences())

    private fun loadInitialPreferences(): UserPreferences {
        return try {
            val savedJson = storage.getString(KEY_PREFERENCES)
            if (!savedJson.isNullOrBlank()) {
                json.decodeFromString<UserPreferences>(savedJson)
            } else {
                UserPreferences()
            }
        } catch (e: Exception) {
            UserPreferences()
        }
    }

    private fun persist(prefs: UserPreferences) {
        preferencesState.value = prefs
        try {
            storage.putString(KEY_PREFERENCES, json.encodeToString(prefs))
        } catch (_: Exception) {}
    }

    override fun observePreferences(): Flow<UserPreferences> = preferencesState.asStateFlow()

    override suspend fun getPreferences(): UserPreferences = preferencesState.value

    override suspend fun updatePreferences(prefs: UserPreferences) {
        persist(prefs)
    }

    override suspend fun setDefaultPreset(preset: FocusPreset) {
        persist(preferencesState.value.copy(defaultPreset = preset))
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        persist(preferencesState.value.copy(isOnboardingCompleted = completed))
    }

    override suspend fun clearPreferences() {
        storage.remove(KEY_PREFERENCES)
        preferencesState.value = UserPreferences()
    }

    companion object {
        private const val KEY_PREFERENCES = "pref_user_preferences_v1"
    }
}
