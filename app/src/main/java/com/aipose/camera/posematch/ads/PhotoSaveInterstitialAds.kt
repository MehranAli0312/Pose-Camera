package com.aipose.camera.posematch.ads

import androidx.activity.ComponentActivity
import com.example.ads.AdPlacement
import com.example.ads.AdsManager

class PhotoSaveInterstitialAds(
    private val adsManager: AdsManager,
    private val commercialBreakAds: CommercialBreakAds,
) {

    private val placement: AdPlacement get() = AdPlacement.PhotoSaveInterstitial

    private val isEnabled: Boolean
        get() = adsManager.fullscreenStyleFor(placement).isVisible

    fun prepare() {
        if (!isEnabled) return
        adsManager.loadOnDemand(placement)
    }

    fun showThen(activity: ComponentActivity?, onContinue: () -> Unit) {
        if (activity == null || !isEnabled) {
            onContinue()
            return
        }
        commercialBreakAds.showThen(
            activity = activity,
            placement = placement,
            onResult = {},
            onContinue = onContinue,
        )
    }
}
