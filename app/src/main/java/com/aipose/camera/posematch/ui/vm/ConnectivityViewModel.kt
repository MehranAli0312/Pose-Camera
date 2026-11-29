package com.aipose.camera.posematch.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aipose.camera.posematch.domain.usecase.InternetAccessUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ConnectivityViewModel(
    private val internetAccessUseCase: InternetAccessUseCase,
) : ViewModel() {

    private val _openWifiSettings = MutableStateFlow(false)
    val openWifiSettings: StateFlow<Boolean> = _openWifiSettings.asStateFlow()

    val showOfflineDialog: StateFlow<Boolean> = internetAccessUseCase.observeConfirmedOffline()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), false)

    fun retry() {
        viewModelScope.launch {
            if (!internetAccessUseCase.isOnline()) _openWifiSettings.value = true
        }
    }

    fun onWifiSettingsOpened() {
        _openWifiSettings.value = false
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
