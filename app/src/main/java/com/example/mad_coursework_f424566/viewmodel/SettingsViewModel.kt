package com.example.mad_coursework_f424566.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mad_coursework_f424566.data.SettingsPreferenceManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// androidviewmodel gives access to the application context needed to initialise the datastore
class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsPreferenceManager = SettingsPreferenceManager(application)

    // convert the flow to a stateflow so the ui can observe it with collect as state
    val notificationsEnabled: StateFlow<Boolean> = settingsPreferenceManager.notificationsEnabledFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )

    fun saveNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsPreferenceManager.saveNotificationsEnabled(enabled)
        }
    }
}
