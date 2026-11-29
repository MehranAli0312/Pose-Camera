package com.aipose.camera.posematch.ui.screens.camera.models

import com.aipose.camera.posematch.domain.models.ColorGrade
import com.aipose.camera.posematch.ui.models.CaptureTimer
import com.aipose.camera.posematch.domain.models.Pose
import com.aipose.camera.posematch.domain.models.PoseMatch

data class PoseCameraUiState(
    val poses: List<Pose> = emptyList(),
    val lockedPoseIds: Set<Int> = emptySet(),
    val lockedPose: Pose? = null,
    val selectedPose: Pose? = null,
    val overlay: OverlayTransform = OverlayTransform(),
    val cameraFacing: CameraFacing = CameraFacing.Back,
    val flashMode: FlashMode = FlashMode.Off,
    val timer: CaptureTimer = CaptureTimer.Off,
    val countdownSeconds: Int = 0,
    val isGridVisible: Boolean = false,
    val isTimerMenuVisible: Boolean = false,
    val autoGrade: ColorGrade? = null,
    val autoSwatchColor: Int? = null,
    val activeGrade: ColorGrade? = null,
    val match: PoseMatch = PoseMatch(),
    val zoom: CameraZoom = CameraZoom.One,
    val latestCaptureImagePath: String? = null,
    val isPoseOverlayEnabled: Boolean = true,
    val isGreatMatchVisible: Boolean = false,
    val isCapturing: Boolean = false,
    val pendingCaptureTarget: String? = null,
    val capturedPath: String? = null
) {
    val isCountdownRunning: Boolean get() = countdownSeconds > 0

    val feedback: MatchFeedback get() = MatchFeedback.forScore(match.score)

    val overlayImagePath: String?
        get() = if (isPoseOverlayEnabled) selectedPose?.imagePath else null
}
