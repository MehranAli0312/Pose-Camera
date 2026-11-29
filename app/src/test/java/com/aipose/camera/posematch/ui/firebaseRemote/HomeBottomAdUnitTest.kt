package com.aipose.camera.posematch.ui.firebaseRemote

import com.aipose.camera.posematch.ads.HomeBottom
import com.example.ads.AdFormat
import com.example.ads.AdPlacement
import com.example.ads.AdRemoteStyles
import com.example.ads.AdSlotStyle
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeBottomAdUnitTest {

    @Test
    fun homeBottomUsesSharedActivityUnits() {
        val units = AdUnitIds(activityBanner = "shared-banner", activityNative = "shared-native")

        assertEquals("shared-native", units.unitFor(AdFormat.NATIVE, AdPlacement.HomeBottom))
        assertEquals("shared-banner", units.unitFor(AdFormat.BANNER, AdPlacement.HomeBottom))
    }

    @Test
    fun homeBottomStyleComesFromItsOwnKey() {
        val config = AdsRemoteConfig(homeBottomAd = AdRemoteStyles.NATIVE_MEDIUM)

        assertEquals(
            AdRemoteStyles.bannerOrNative(AdRemoteStyles.NATIVE_MEDIUM),
            config.slotStyleFor(AdPlacement.HomeBottom),
        )
        assertEquals(AdSlotStyle.Hidden, AdsRemoteConfig().slotStyleFor(AdPlacement.HomeBottom))
    }
}
