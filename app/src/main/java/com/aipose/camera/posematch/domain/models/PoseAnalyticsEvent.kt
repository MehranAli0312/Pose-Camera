package com.aipose.camera.posematch.domain.models

data class PoseAnalyticsEvent(
    val action: PoseAnalyticsAction,
    val pose: Pose,
    val categoryIndex: Int?,
    val isLocked: Boolean,
    val source: PoseAnalyticsSource,
)
