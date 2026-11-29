package com.aipose.camera.posematch.poseengine

sealed interface PoseDetectionState {

    data object Ready : PoseDetectionState

    data object Missing : PoseDetectionState

    data object Starting : PoseDetectionState

    data class Downloading(val progressPercent: Int) : PoseDetectionState

    data object Installing : PoseDetectionState

    data object NeedsConfirmation : PoseDetectionState

    data class Failed(val isNetworkError: Boolean) : PoseDetectionState
}
