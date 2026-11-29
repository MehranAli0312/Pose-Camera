package com.aipose.camera.posematch.ui.vm

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aipose.camera.posematch.R
import com.aipose.camera.posematch.domain.models.AnalyticsEvent
import com.aipose.camera.posematch.domain.models.Capture
import com.aipose.camera.posematch.domain.usecase.CaptureUseCase
import com.aipose.camera.posematch.domain.usecase.TrackEventUseCase
import com.aipose.camera.posematch.ui.screens.captureAlbum.models.CaptureAlbumUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CaptureAlbumViewModel(
    private val context: Context,
    private val captureUseCase: CaptureUseCase,
    private val trackEventUseCase: TrackEventUseCase,
) : ViewModel() {

    init {
        viewModelScope.launch { trackEventUseCase.track(AnalyticsEvent.CaptureAlbum) }
    }

    private val _locationLabel = MutableStateFlow<String?>(null)

    val uiState: StateFlow<CaptureAlbumUiState> = combine(
        captureUseCase.observeCaptures(),
        _locationLabel,
    ) { captures, locationLabel ->
        if (locationLabel == null) return@combine CaptureAlbumUiState.Loading
        val albumCaptures = captures.filter { it.locationLabel() == locationLabel }
        if (albumCaptures.isEmpty()) return@combine CaptureAlbumUiState.Removed
        CaptureAlbumUiState.Content(
            locationLabel = locationLabel,
            shots = albumCaptures.sortedByDescending { it.capturedAtMillis },
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(SUBSCRIPTION_TIMEOUT),
        CaptureAlbumUiState.Loading,
    )

    fun onAlbumRequested(locationLabel: String) {
        _locationLabel.value = locationLabel
    }

    private fun Capture.locationLabel(): String =
        location.name ?: context.getString(R.string.unknown_location)

    private companion object {
        const val SUBSCRIPTION_TIMEOUT = 5_000L
    }
}
