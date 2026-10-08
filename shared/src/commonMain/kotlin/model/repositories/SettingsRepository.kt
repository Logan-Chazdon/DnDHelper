package model.repositories

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.io.IOException
import model.preferences.DisplayMode
import model.preferences.UserSettings


class SettingsRepository(
    private val dataStore: DataStore<Preferences>
) {
    private object PreferencesKeys {
        val DISPLAY_MODE = stringPreferencesKey("display_mode")
        val FULL_SIZE_CHARACTERISTICS = booleanPreferencesKey("full_size_characteristics")
        val AUTO_SAVE = booleanPreferencesKey("auto_save")
    }


    val userSettingsFlow: Flow<UserSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            val displayMode =
                DisplayMode.valueOf(
                    preferences[PreferencesKeys.DISPLAY_MODE] ?: DisplayMode.System.name
                )

            val fullSizeCharacteristics = preferences[PreferencesKeys.FULL_SIZE_CHARACTERISTICS] ?: false
            val autoSave = preferences[PreferencesKeys.AUTO_SAVE] ?: true

            UserSettings(
                displayMode = displayMode,
                fullSizeCharacteristics = fullSizeCharacteristics,
                autoSave = autoSave,
            )
        }


    private suspend fun <T> updatePreference(value: T, key: Preferences.Key<T>) {
        dataStore.edit { preferences ->
            preferences[key] = value
        }
    }

    suspend fun setDisplayMode(displayMode: DisplayMode) = updatePreference(displayMode.name, PreferencesKeys.DISPLAY_MODE)
    suspend fun setFullSizeCharacteristics(enabled: Boolean) = updatePreference(enabled, PreferencesKeys.FULL_SIZE_CHARACTERISTICS)
    suspend fun setAutoSave(enabled: Boolean) = updatePreference(enabled, PreferencesKeys.AUTO_SAVE)
}