package com.aipose.camera.posematch.ui.firebaseRemote

import com.example.ads.AdRemoteStyles
import com.example.ads.AdSlotStyle
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeInlineAdRulesTest {

    private val nativeStyle = AdRemoteStyles.bannerOrNative(AdRemoteStyles.NATIVE_MEDIUM)

    @Test
    fun firstAdAfterFirstRowThenEveryThreeRowsUpToMax() {
        val rules = HomeInlineAdRules(nativeStyle, firstAdAfterRows = 1, adEveryRows = 3, maxAds = 2)

        assertEquals(listOf(2, 8), rules.adPositions(poseCount = 15, columns = 2))
    }

    @Test
    fun maxAdsLimitsTheNumberOfAds() {
        val rules = HomeInlineAdRules(nativeStyle, firstAdAfterRows = 1, adEveryRows = 2, maxAds = 3)

        assertEquals(listOf(2, 6, 10), rules.adPositions(poseCount = 40, columns = 2))
        assertEquals(listOf(2), rules.copy(maxAds = 1).adPositions(poseCount = 40, columns = 2))
    }

    @Test
    fun rowsFollowTheColumnCount() {
        val rules = HomeInlineAdRules(nativeStyle, firstAdAfterRows = 2, adEveryRows = 3, maxAds = 2)

        assertEquals(listOf(6, 15), rules.adPositions(poseCount = 30, columns = 3))
    }

    @Test
    fun laterAdsNeedPosesBelowThem() {
        val rules = HomeInlineAdRules(nativeStyle, firstAdAfterRows = 1, adEveryRows = 3, maxAds = 3)

        assertEquals(listOf(2), rules.adPositions(poseCount = 8, columns = 2))
        assertEquals(listOf(1), rules.adPositions(poseCount = 1, columns = 2))
    }

    @Test
    fun hiddenStyleZeroMaxOrEmptyListShowNoAds() {
        val rules = HomeInlineAdRules(nativeStyle, firstAdAfterRows = 1, adEveryRows = 3, maxAds = 2)

        assertEquals(emptyList<Int>(), rules.copy(style = AdSlotStyle.Hidden).adPositions(15, 2))
        assertEquals(emptyList<Int>(), rules.copy(maxAds = 0).adPositions(15, 2))
        assertEquals(emptyList<Int>(), rules.adPositions(0, 2))
    }

    @Test
    fun remoteValuesAreClamped() {
        val rules = AdsRemoteConfig(
            homeInlineNativeAd = AdRemoteStyles.NATIVE_SMALL,
            homeInlineAdFirstRow = 0,
            homeInlineAdEveryRows = -4,
            homeInlineAdMax = 99,
        ).homeInlineAdRules

        assertEquals(1, rules.firstAdAfterRows)
        assertEquals(1, rules.adEveryRows)
        assertEquals(10, rules.maxAds)
    }
}
