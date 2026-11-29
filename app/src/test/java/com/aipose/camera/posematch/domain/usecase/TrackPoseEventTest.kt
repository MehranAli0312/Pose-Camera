package com.aipose.camera.posematch.domain.usecase

import com.aipose.camera.posematch.domain.models.AnalyticsEvent
import com.aipose.camera.posematch.domain.models.Pose
import com.aipose.camera.posematch.domain.models.PoseAnalyticsAction
import com.aipose.camera.posematch.domain.models.PoseAnalyticsEvent
import com.aipose.camera.posematch.domain.models.PoseAnalyticsSource
import com.aipose.camera.posematch.domain.models.PoseSource
import com.aipose.camera.posematch.domain.models.UserFlow
import com.aipose.camera.posematch.domain.models.categoryIndexes
import com.aipose.camera.posematch.domain.repo.AnalyticsRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class TrackPoseEventTest {

    @Test
    fun poseClickLogsReadableCategoryIndexParams() = runBlocking {
        val repository = RecordingAnalyticsRepository()
        val pose = pose(id = 4, title = "Viral Pose 4", category = "Viral")

        TrackEventUseCase(repository).trackPose(
            PoseAnalyticsEvent(
                action = PoseAnalyticsAction.Click,
                pose = pose,
                categoryIndex = 3,
                isLocked = true,
                source = PoseAnalyticsSource.Home,
            ),
        )

        assertEquals("pose_click", repository.eventName)
        assertEquals(
            mapOf(
                "pose_id" to "4",
                "pose_name" to "Viral Pose 4",
                "pose_category" to "Viral",
                "pose_index" to "3",
                "pose_category_index" to "Viral_3",
                "pose_locked" to "true",
                "pose_source" to "home",
                "user_flow" to "returning",
            ),
            repository.params,
        )
    }

    @Test
    fun categoryIndexStartsAtZeroPerCategorySortedById() {
        val poses = listOf(
            pose(id = 20, category = "Couple"),
            pose(id = 3, category = "Viral"),
            pose(id = 1, category = "Viral"),
            pose(id = 16, category = "Couple"),
        )

        assertEquals(mapOf(1 to 0, 3 to 1, 16 to 0, 20 to 1), poses.categoryIndexes())
    }

    private fun pose(id: Int, title: String = "", category: String) = Pose(
        id = id,
        title = title,
        category = category,
        description = "",
        difficulty = "",
        tags = emptyList(),
        imagePath = "",
        source = PoseSource.Bundled,
        landmarks = emptyMap(),
    )

    private class RecordingAnalyticsRepository : AnalyticsRepository {
        var eventName: String? = null
        var params: Map<String, String> = emptyMap()

        override suspend fun userFlow(): UserFlow = UserFlow.Returning

        override suspend fun markFirstOccurrence(event: AnalyticsEvent): Boolean = false

        override fun logEvent(eventName: String, params: Map<String, String>) {
            this.eventName = eventName
            this.params = params
        }
    }
}
