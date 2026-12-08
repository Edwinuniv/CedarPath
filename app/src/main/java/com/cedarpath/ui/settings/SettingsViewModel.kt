package com.cedarpath.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cedarpath.data.ReminderSettings
import com.cedarpath.data.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Holds the reminder switches for the Settings screen and saves the changes.
class SettingsViewModel(private val settingsRepository: SettingsRepository) : ViewModel() {

    // Starts with every reminder on until DataStore answers.
    val settings = settingsRepository.reminderSettings.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        ReminderSettings()
    )

    fun setDayBefore(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setDayBefore(enabled) }
    }

    fun setWeather(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setWeather(enabled) }
    }

    fun setJournal(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setJournal(enabled) }
    }

    fun setNewHike(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setNewHike(enabled) }
    }
}
