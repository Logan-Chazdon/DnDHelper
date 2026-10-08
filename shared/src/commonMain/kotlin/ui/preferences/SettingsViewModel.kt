package ui.preferences

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import model.preferences.DisplayMode
import model.preferences.UserSettings
import model.repositories.SettingsRepository
import org.koin.core.annotation.KoinViewModel


@KoinViewModel
class SettingsViewModel(
    private val repository: SettingsRepository
) : ViewModel() {
    val userSettings: StateFlow<UserSettings> = repository.userSettingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSettings.getDefaultInstance()
        )


    fun setDisplayMode(displayMode: DisplayMode) =
        viewModelScope.launch { repository.setDisplayMode(displayMode) }

    fun setFullSizeCharacteristics(enabled: Boolean) =
        viewModelScope.launch { repository.setFullSizeCharacteristics(enabled) }

    fun setAutoSave(enabled: Boolean) =
        viewModelScope.launch { repository.setAutoSave(enabled) }
}