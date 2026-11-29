package com.aipose.camera.posematch.domain.usecase

import com.aipose.camera.posematch.domain.models.AdAnalyticsEvent
import com.aipose.camera.posematch.domain.models.AnalyticsEvent
import com.aipose.camera.posematch.domain.models.PaywallAnalyticsEvent
import com.aipose.camera.posematch.domain.models.PoseAnalyticsEvent
import com.aipose.camera.posematch.domain.models.UserFlow
import com.aipose.camera.posematch.domain.repo.AnalyticsRepository

class TrackEventUseCase(private val analyticsRepository: AnalyticsRepository) {

    suspend fun track(event: AnalyticsEvent) {
        val userFlow = analyticsRepository.userFlow()
        val isFirstTime = userFlow == UserFlow.FirstTime &&
            analyticsRepository.markFirstOccurrence(event)
        val eventName = if (isFirstTime) FIRST_TIME_PREFIX + event.eventName else event.eventName
        analyticsRepository.logEvent(eventName, mapOf(USER_FLOW_PARAM to userFlow.value))
    }

    suspend fun trackAd(event: AdAnalyticsEvent) {
        val params = buildMap {
            put(AD_FORMAT_PARAM, event.format)
            put(AD_PLACEMENT_PARAM, event.placement)
            event.detail?.let { detail -> put(AD_DETAIL_PARAM, detail) }
            put(USER_FLOW_PARAM, analyticsRepository.userFlow().value)
        }
        analyticsRepository.logEvent(event.action.eventName, params)
    }

    suspend fun trackPose(event: PoseAnalyticsEvent) {
        val pose = event.pose
        val params = buildMap {
            put(POSE_ID_PARAM, pose.id.toString())
            put(POSE_NAME_PARAM, pose.title.take(MAX_PARAM_VALUE_LENGTH))
            put(POSE_CATEGORY_PARAM, pose.category)
            event.categoryIndex?.let { index ->
                put(POSE_INDEX_PARAM, index.toString())
                put(POSE_CATEGORY_INDEX_PARAM, pose.category + CATEGORY_INDEX_SEPARATOR + index)
            }
            put(POSE_LOCKED_PARAM, event.isLocked.toString())
            put(POSE_SOURCE_PARAM, event.source.value)
            put(USER_FLOW_PARAM, analyticsRepository.userFlow().value)
        }
        analyticsRepository.logEvent(event.action.eventName, params)
    }

    suspend fun trackPaywall(event: PaywallAnalyticsEvent) {
        val params = buildMap {
            put(USER_FLOW_PARAM, analyticsRepository.userFlow().value)
            event.plan?.let { put(PLAN_PARAM, it.productId) }
        }
        analyticsRepository.logEvent(event.action.eventName, params)
    }

    private companion object {
        const val FIRST_TIME_PREFIX = "firstTime_"
        const val USER_FLOW_PARAM = "user_flow"
        const val AD_FORMAT_PARAM = "ad_format"
        const val AD_PLACEMENT_PARAM = "ad_placement"
        const val AD_DETAIL_PARAM = "ad_detail"
        const val PLAN_PARAM = "plan"
        const val POSE_ID_PARAM = "pose_id"
        const val POSE_NAME_PARAM = "pose_name"
        const val POSE_CATEGORY_PARAM = "pose_category"
        const val POSE_INDEX_PARAM = "pose_index"
        const val POSE_CATEGORY_INDEX_PARAM = "pose_category_index"
        const val POSE_LOCKED_PARAM = "pose_locked"
        const val POSE_SOURCE_PARAM = "pose_source"
        const val CATEGORY_INDEX_SEPARATOR = "_"
        const val MAX_PARAM_VALUE_LENGTH = 100
    }
}
