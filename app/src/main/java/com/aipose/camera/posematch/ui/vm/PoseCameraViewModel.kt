package com.aipose.camera.posematch.ui.vm

import androidx.camera.core.ImageAnalysis
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aipose.camera.posematch.data.pose.PoseFrameAnalyzer
import com.aipose.camera.posematch.domain.models.PoseAnalyticsAction
import com.aipose.camera.posematch.domain.models.PoseAnalyticsSource
import com.aipose.camera.posematch.domain.models.AnalyticsEvent
import com.aipose.camera.posematch.domain.models.CaptureDraft
import com.aipose.camera.posematch.domain.models.NormalizedPoint
import com.aipose.camera.posematch.domain.models.PhotoFilterId
import com.aipose.camera.posematch.domain.models.Pose
import com.aipose.camera.posematch.domain.models.PoseJoint
import com.aipose.camera.posematch.domain.usecase.CameraSettingsUseCase
import com.aipose.camera.posematch.domain.usecase.CaptureUseCase
import com.aipose.camera.posematch.domain.usecase.PhotoEditUseCase
import com.aipose.camera.posematch.domain.usecase.PoseLibraryUseCase
import com.aipose.camera.posematch.domain.usecase.PoseLockUseCase
import com.aipose.camera.posematch.domain.usecase.PoseMatchUseCase
import com.aipose.camera.posematch.domain.usecase.PoseAnalyticsUseCase
import com.aipose.camera.posematch.domain.usecase.TrackEventUseCase
import com.aipose.camera.posematch.domain.models.PoseMatch
import com.aipose.camera.posematch.ui.screens.camera.models.CameraZoom
import com.aipose.camera.posematch.ui.models.CaptureTimer
import com.aipose.camera.posematch.ui.screens.camera.models.PoseCameraUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PoseCameraViewModel(
    private val poseLibraryUseCase: PoseLibraryUseCase,
    private val poseMatchUseCase: PoseMatchUseCase,
    private val captureUseCase: CaptureUseCase,
    private val cameraSettingsUseCase: CameraSettingsUseCase,
    private val photoEditUseCase: PhotoEditUseCase,
    private val poseLockUseCase: PoseLockUseCase,
    private val poseFrameAnalyzer: PoseFrameAnalyzer,
    private val trackEventUseCase: TrackEventUseCase,
    private val poseAnalyticsUseCase: PoseAnalyticsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PoseCameraUiState())
    val uiState = _uiState.asStateFlow()

    private var referenceLandmarks: Map<PoseJoint, NormalizedPoint> = emptyMap()
    private var referenceJob: Job? = null
    private var countdownJob: Job? = null
    private var greatMatchJob: Job? = null
    private var isPoseCleared = false
    private var requestedPoseId: Int? = null
    private var promptedRequestedPoseId: Int? = null
    private var cameraOpenTrackedPoseId: Int? = null

    val frameAnalyzer: ImageAnalysis.Analyzer = poseFrameAnalyzer

    init {
        poseFrameAnalyzer.onLandmarks = ::onUserLandmarks
        observePoses()
        observePoseOverlayPreference()
        observeTimerPreference()
        observeLatestCapture()
        viewModelScope.launch { trackEventUseCase.track(AnalyticsEvent.Camera) }
    }

    fun onPoseRequested(poseId: Int) {
        if (requestedPoseId == poseId) return
        requestedPoseId = poseId
        _uiState.value.poses.firstOrNull { it.id == poseId }?.let(::openRequestedPose)
    }

    fun onPoseTapped(pose: Pose) {
        trackPose(PoseAnalyticsAction.Click, pose, PoseAnalyticsSource.CameraStrip)
        if (pose.id in _uiState.value.lockedPoseIds) showLockedPose(pose) else selectPose(pose)
    }

    fun onPoseDetectionReady() {
        if (referenceLandmarks.isEmpty()) _uiState.value.selectedPose?.let(::loadReference)
    }

    fun dismissLockedPose() {
        _uiState.update { state -> state.copy(lockedPose = null) }
    }

    fun unlockAfterRewardedAd(pose: Pose) {
        viewModelScope.launch { trackEventUseCase.track(AnalyticsEvent.PoseUnlocked) }
        _uiState.update { state -> state.copy(lockedPose = null) }
        viewModelScope.launch {
            poseLockUseCase.unlockWithRewardedAd(pose.id)
            poseAnalyticsUseCase.track(PoseAnalyticsAction.UnlockSuccess, pose, PoseAnalyticsSource.Camera)
            selectPose(pose)
        }
    }

    private fun showLockedPose(pose: Pose) {
        _uiState.update { state ->
            state.copy(lockedPose = pose)
        }
    }

    private fun trackCameraOpen(pose: Pose) {
        if (cameraOpenTrackedPoseId == pose.id) return
        cameraOpenTrackedPoseId = pose.id
        trackPose(PoseAnalyticsAction.CameraOpen, pose, PoseAnalyticsSource.Camera)
    }

    private fun trackPose(action: PoseAnalyticsAction, pose: Pose, source: PoseAnalyticsSource) {
        viewModelScope.launch { poseAnalyticsUseCase.track(action, pose, source) }
    }

    private fun openRequestedPose(pose: Pose) {
        if (pose.id !in _uiState.value.lockedPoseIds) {
            trackCameraOpen(pose)
            selectPose(pose)
            return
        }
        if (promptedRequestedPoseId == pose.id) return
        promptedRequestedPoseId = pose.id
        showLockedPose(pose)
    }

    fun clearPose() {
        isPoseCleared = true
        referenceJob?.cancel()
        referenceLandmarks = emptyMap()
        _uiState.update { state ->
            state.copy(
                selectedPose = null,
                match = PoseMatch(),
                autoGrade = null,
                autoSwatchColor = null,
                activeGrade = null
            )
        }
    }

    fun selectPose(pose: Pose) {
        isPoseCleared = false
        viewModelScope.launch { trackEventUseCase.track(AnalyticsEvent.PoseSelected) }
        if (_uiState.value.selectedPose?.id == pose.id) return
        _uiState.update { state ->
            state.copy(
                selectedPose = pose,
                overlay = state.overlay.withGestures(
                    scale = OVERLAY_RESET_SCALE,
                    offsetX = 0f,
                    offsetY = 0f,
                    rotation = 0f
                ),
                autoGrade = null,
                autoSwatchColor = null,
                activeGrade = null
            )
        }
        loadReference(pose)
    }

    fun updateOverlayOpacity(opacity: Float) {
        _uiState.update { state -> state.copy(overlay = state.overlay.withOpacity(opacity)) }
    }

    fun updateOverlayGestures(scale: Float, offsetX: Float, offsetY: Float, rotation: Float) {
        _uiState.update { state ->
            state.copy(overlay = state.overlay.withGestures(scale, offsetX, offsetY, rotation))
        }
    }

    fun toggleFlashMode() {
        _uiState.update { state -> state.copy(flashMode = state.flashMode.next()) }
    }

    fun toggleCameraFacing() {
        _uiState.update { state -> state.copy(cameraFacing = state.cameraFacing.toggled()) }
    }

    fun showTimerMenu() {
        _uiState.update { state -> state.copy(isTimerMenuVisible = true) }
    }

    fun hideTimerMenu() {
        _uiState.update { state -> state.copy(isTimerMenuVisible = false) }
    }

    fun setTimer(timer: CaptureTimer) {
        _uiState.update { state -> state.copy(timer = timer, isTimerMenuVisible = false) }
        viewModelScope.launch { cameraSettingsUseCase.setCaptureTimerSeconds(timer.seconds) }
    }

    fun setZoom(zoom: CameraZoom) {
        _uiState.update { state -> state.copy(zoom = zoom) }
    }

    fun toggleGrid() {
        _uiState.update { state -> state.copy(isGridVisible = !state.isGridVisible) }
    }

    fun onShutterClicked() {
        val state = _uiState.value
        if (state.isCapturing || state.isCountdownRunning) return
        val timerSeconds = state.timer.seconds
        if (timerSeconds <= 0) {
            prepareCaptureTarget()
            return
        }
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            var remaining = timerSeconds
            while (remaining > 0) {
                _uiState.update { current -> current.copy(countdownSeconds = remaining) }
                delay(COUNTDOWN_STEP_MILLIS)
                remaining--
            }
            _uiState.update { current -> current.copy(countdownSeconds = 0) }
            prepareCaptureTarget()
        }
    }

    fun onCaptureSucceeded(path: String) {
        viewModelScope.launch { trackEventUseCase.track(AnalyticsEvent.CaptureSuccess) }
        val state = _uiState.value
        captureUseCase.putDraft(
            CaptureDraft(
                imagePath = path,
                poseId = state.selectedPose?.id,
                poseTitle = state.selectedPose?.title.orEmpty(),
                category = state.selectedPose?.category.orEmpty(),
                matchScore = state.match.score,
                referenceImagePath = state.selectedPose?.imagePath
            )
        )
        _uiState.update { current ->
            current.copy(isCapturing = false, pendingCaptureTarget = null, capturedPath = path)
        }
    }

    fun onCaptureFailed() {
        viewModelScope.launch { trackEventUseCase.track(AnalyticsEvent.CaptureFailed) }
        val target = _uiState.value.pendingCaptureTarget
        _uiState.update { state -> state.copy(isCapturing = false, pendingCaptureTarget = null) }
        if (target != null) viewModelScope.launch { captureUseCase.discardFile(target) }
    }

    fun onCapturedPathHandled() {
        _uiState.update { state -> state.copy(capturedPath = null) }
    }

    private fun prepareCaptureTarget() {
        viewModelScope.launch {
            val target = captureUseCase.createCaptureTarget()
            _uiState.update { state ->
                state.copy(isCapturing = true, pendingCaptureTarget = target)
            }
        }
    }

    private fun onUserLandmarks(landmarks: Map<PoseJoint, NormalizedPoint>) {
        _uiState.update { state ->
            val match = poseMatchUseCase.match(state.selectedPose, landmarks, referenceLandmarks)
            val smoothedScore = poseMatchUseCase.smoothScore(state.match.score, match.score)
            state.copy(match = match.copy(score = smoothedScore))
        }
        maybeCelebrate(_uiState.value.match.score)
    }

    private fun maybeCelebrate(score: Int) {
        val isGreat = score >= GREAT_MATCH_SCORE
        if (!isGreat || _uiState.value.isGreatMatchVisible) return
        greatMatchJob?.cancel()
        greatMatchJob = viewModelScope.launch {
            _uiState.update { state -> state.copy(isGreatMatchVisible = true) }
            delay(GREAT_MATCH_VISIBLE_MILLIS)
            _uiState.update { state -> state.copy(isGreatMatchVisible = false) }
        }
    }

    private fun observePoses() {
        viewModelScope.launch {
            combine(
                poseLibraryUseCase.observePoses(),
                poseLockUseCase.observeAccess(),
            ) { poses, access -> poses to access.lockedIdsIn(poses) }.collect { (poses, lockedIds) ->
                _uiState.update { state -> state.copy(poses = poses, lockedPoseIds = lockedIds) }
                val requested = requestedPoseId
                if (requested != null && _uiState.value.selectedPose?.id != requested) {
                    poses.firstOrNull { it.id == requested }?.let(::openRequestedPose)
                }
                if (_uiState.value.selectedPose == null && !isPoseCleared) {
                    poses.firstOrNull { it.id !in lockedIds }?.let(::selectPose)
                }
            }
        }
    }

    private fun observeTimerPreference() {
        viewModelScope.launch {
            cameraSettingsUseCase.getCaptureTimerSeconds().collect { seconds ->
                _uiState.update { state -> state.copy(timer = CaptureTimer.fromSeconds(seconds)) }
            }
        }
    }

    private fun observePoseOverlayPreference() {
        viewModelScope.launch {
            cameraSettingsUseCase.getKeepPoseOverlay().collect { keepOverlay ->
                _uiState.update { state -> state.copy(isPoseOverlayEnabled = keepOverlay) }
            }
        }
    }

    private fun observeLatestCapture() {
        viewModelScope.launch {
            captureUseCase.observeCaptures()
                .map { captures -> captures.maxByOrNull { it.capturedAtMillis }?.imagePath }
                .distinctUntilChanged()
                .collect { path -> _uiState.update { state -> state.copy(latestCaptureImagePath = path) } }
        }
    }

    private fun loadReference(pose: Pose) {
        referenceJob?.cancel()
        referenceLandmarks = emptyMap()
        referenceJob = viewModelScope.launch {
            val look = photoEditUseCase.extractReferenceLook(pose.imagePath)
            referenceLandmarks = poseLibraryUseCase.detectLandmarks(pose.imagePath)
            _uiState.update { state ->
                if (state.selectedPose?.id != pose.id) {
                    state
                } else {
                    state.copy(
                        autoGrade = look?.grade,
                        autoSwatchColor = look?.dominantColor,
                        activeGrade = photoEditUseCase.gradeFor(PhotoFilterId.Auto, look?.grade)
                    )
                }
            }
        }
    }

    override fun onCleared() {
        poseFrameAnalyzer.onLandmarks = null
        super.onCleared()
    }

    private companion object {
        const val GREAT_MATCH_SCORE = 85
        const val GREAT_MATCH_VISIBLE_MILLIS = 1_300L
        const val COUNTDOWN_STEP_MILLIS = 1_000L
        const val OVERLAY_RESET_SCALE = 1f
    }
}
