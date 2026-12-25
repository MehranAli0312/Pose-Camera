package com.aipose.camera.posematch.domain.usecase

import com.aipose.camera.posematch.domain.models.Pose
import com.aipose.camera.posematch.domain.models.PoseAnalyticsAction
import com.aipose.camera.posematch.domain.models.PoseAnalyticsEvent
import com.aipose.camera.posematch.domain.models.PoseAnalyticsSource
import com.aipose.camera.posematch.domain.models.categoryIndexes
import com.aipose.camera.posematch.domain.repo.PoseRepository
import kotlinx.coroutines.flow.first

class PoseAnalyticsUseCase(
    private val poseRepository: PoseRepository,
    private val trackEventUseCase: TrackEventUseCase,
) {

    suspend fun track(action: PoseAnalyticsAction, pose: Pose, source: PoseAnalyticsSource) {
        val poses = poseRepository.observePoses().first()
        trackEventUseCase.trackPose(
            PoseAnalyticsEvent(
                action = action,
                pose = pose,
                categoryIndex = poses.categoryIndexes()[pose.id],
                source = source,
            ),
        )
    }
}
