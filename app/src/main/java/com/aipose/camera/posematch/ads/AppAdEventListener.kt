package com.aipose.camera.posematch.ads

import com.aipose.camera.posematch.domain.models.AdAnalyticsAction
import com.aipose.camera.posematch.domain.models.AdAnalyticsEvent
import com.aipose.camera.posematch.domain.usecase.TrackEventUseCase
import com.example.ads.AdEvent
import com.example.ads.AdEventListener
import com.example.ads.AdFormat
import com.example.ads.AdPlacement
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppAdEventListener(private val trackEventUseCase: TrackEventUseCase) : AdEventListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onAdEvent(event: AdEvent, format: AdFormat, placement: AdPlacement, detail: String?) {
        val analyticsEvent = AdAnalyticsEvent(
            action = event.toAnalyticsAction(),
            format = format.name.lowercase(),
            placement = placement.id,
            detail = detail?.normalizedAdDetail()?.takeIf(String::isNotEmpty),
        )
        scope.launch { trackEventUseCase.trackAd(analyticsEvent) }
    }

    private fun AdEvent.toAnalyticsAction(): AdAnalyticsAction = when (this) {
        AdEvent.REQUESTED -> AdAnalyticsAction.Requested
        AdEvent.SHOW_CALLED -> AdAnalyticsAction.ShowCalled
        AdEvent.SHOW_SKIPPED -> AdAnalyticsAction.ShowSkipped
        AdEvent.REWARD_EARNED -> AdAnalyticsAction.RewardEarned
        AdEvent.LOADED -> AdAnalyticsAction.Loaded
        AdEvent.FAILED -> AdAnalyticsAction.Failed
        AdEvent.SHOWN -> AdAnalyticsAction.Shown
        AdEvent.IMPRESSION -> AdAnalyticsAction.Impression
        AdEvent.CLICKED -> AdAnalyticsAction.Clicked
        AdEvent.DISMISSED -> AdAnalyticsAction.Dismissed
    }

    private fun String.normalizedAdDetail(): String =
        lowercase().replace(NON_ALPHANUMERIC, "_").trim('_').take(MAX_AD_DETAIL_LENGTH)

    private companion object {
        const val MAX_AD_DETAIL_LENGTH = 40
        val NON_ALPHANUMERIC = Regex("[^a-z0-9]+")
    }
}
