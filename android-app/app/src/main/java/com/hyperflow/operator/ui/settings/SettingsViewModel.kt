package com.hyperflow.operator.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hyperflow.operator.data.network.ApiClientProvider
import com.hyperflow.operator.data.network.ConnectionState
import com.hyperflow.operator.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    apiClientProvider: ApiClientProvider,
) : ViewModel() {

    val settings = settingsRepository.settings.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), null,
    )

    val connectionState: StateFlow<ConnectionState> = apiClientProvider.connectionState

    fun save(baseUrl: String, token: String) {
        viewModelScope.launch {
            settingsRepository.save(baseUrl, token)
        }
    }

    fun disconnect() {
        viewModelScope.launch {
            settingsRepository.clear()
        }
    }
}
