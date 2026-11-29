package com.aipose.camera.posematch.ui.screens.captureAlbum.models

import com.aipose.camera.posematch.domain.models.Capture

sealed interface CaptureAlbumUiState {

    data object Loading : CaptureAlbumUiState

    data object Removed : CaptureAlbumUiState

    data class Content(
        val locationLabel: String,
        val shots: List<Capture>
    ) : CaptureAlbumUiState
}
