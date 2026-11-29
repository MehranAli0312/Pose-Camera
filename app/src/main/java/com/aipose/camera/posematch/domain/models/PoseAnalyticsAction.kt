package com.aipose.camera.posematch.domain.models

enum class PoseAnalyticsAction(val eventName: String) {
    Click("pose_click"),
    CameraOpen("pose_camera_open"),
    UnlockSuccess("pose_unlock_success"),
}
