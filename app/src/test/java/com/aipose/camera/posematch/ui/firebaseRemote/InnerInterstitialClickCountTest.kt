package com.aipose.camera.posematch.ui.firebaseRemote

import org.junit.Assert.assertEquals
import org.junit.Test

class InnerInterstitialClickCountTest {

    @Test
    fun defaultShowsOnEveryThirdClick() {
        assertEquals(3, AdsRemoteConfig().innerInterstitialClicksPerAd)
    }

    @Test
    fun remoteClickCountIsClamped() {
        assertEquals(1, AdsRemoteConfig(innerInterstitialClickCount = 0).innerInterstitialClicksPerAd)
        assertEquals(5, AdsRemoteConfig(innerInterstitialClickCount = 5).innerInterstitialClicksPerAd)
        assertEquals(50, AdsRemoteConfig(innerInterstitialClickCount = 500).innerInterstitialClicksPerAd)
    }

    @Test
    fun remoteJsonReadsClickCount() {
        val config = AdsRemoteConfig.fromJsonOrNull("""{"inner_interstitial_click_count": 2}""")

        assertEquals(2, config?.innerInterstitialClicksPerAd)
    }
}
