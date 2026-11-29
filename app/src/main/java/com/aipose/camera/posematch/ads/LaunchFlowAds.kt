package com.aipose.camera.posematch.ads

import com.aipose.camera.posematch.ui.firebaseRemote.AdsRemoteConfigStore
import com.aipose.camera.posematch.ui.screens.launch.models.LaunchStep
import com.example.ads.AdPlacement
import com.example.ads.AdsManager

class LaunchFlowAds(
    private val adsManager: AdsManager,
    private val store: AdsRemoteConfigStore,
) {

    fun preloadFor(step: LaunchStep) {
        if (!adsManager.proStatus.value.isEligibleForAds) return
        when (step) {
            LaunchStep.Language -> adsManager.preloadFor(listOf(AdPlacement.LanguageScreenBottom))
            LaunchStep.Onboarding -> preloadOnboard()
            LaunchStep.Home -> adsManager.preloadFor(listOf(AdPlacement.HomeInlineNative, AdPlacement.HomeBottom))
            LaunchStep.Premium -> Unit
        }
    }

    private fun preloadOnboard() {
        adsManager.prepareSlot(AdPlacement.OnboardScreenBottom)
        if (store.current.onboardingNativeAd.afterStepCount != null) {
            adsManager.prepareSlot(AdPlacement.OnboardingFullScreenNative)
        }
    }
}
