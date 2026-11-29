package com.aipose.camera.posematch.ads

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.aipose.camera.posematch.ui.firebaseRemote.AdsRemoteConfigStore
import com.aipose.camera.posematch.ui.firebaseRemote.HomeInlineAdRules
import com.example.ads.AdPlacement
import com.example.ads.AdSlotStyle
import com.example.ads.AdsManager
import com.example.ads.compose.AdsFeedBanner
import com.example.ads.compose.AdsFeedNative
import com.example.ads.compose.AdsSlot
import com.example.ads.compose.BannerAdFeed
import com.example.ads.compose.NativeAdFeed
import com.example.ads.compose.rememberBannerAdFeed
import com.example.ads.compose.rememberNativeAdFeed
import org.koin.compose.koinInject

@Composable
fun rememberHomeInlineAdRules(): HomeInlineAdRules {
    val adsManager: AdsManager = koinInject()
    val store: AdsRemoteConfigStore = koinInject()
    val isPro by adsManager.isPro.collectAsState()
    val config by store.config.collectAsState()
    val rules = config.homeInlineAdRules
    return if (isPro) rules.copy(style = AdSlotStyle.Hidden) else rules
}

@Composable
fun rememberHomeInlineAdFeed(
    slotCount: Int,
    style: AdSlotStyle,
): NativeAdFeed? = if (style is AdSlotStyle.Native) {
    rememberNativeAdFeed(AdPlacement.HomeInlineNative, slotCount)
} else {
    null
}

@Composable
fun rememberHomeInlineBannerFeed(style: AdSlotStyle): BannerAdFeed? = if (style is AdSlotStyle.Banner) {
    rememberBannerAdFeed(AdPlacement.HomeInlineNative, style.style)
} else {
    null
}

@Composable
fun HomeInlineAdCard(
    style: AdSlotStyle,
    nativeFeed: NativeAdFeed?,
    bannerFeed: BannerAdFeed?,
    slotIndex: Int,
    modifier: Modifier = Modifier,
) {
    when (style) {
        AdSlotStyle.Hidden -> Unit

        is AdSlotStyle.Native -> if (nativeFeed != null) {
            AdsFeedNative(
                feed = nativeFeed,
                slotIndex = slotIndex,
                modifier = modifier,
            )
        }

        is AdSlotStyle.Banner -> if (bannerFeed != null) {
            AdsFeedBanner(
                feed = bannerFeed,
                slotIndex = slotIndex,
                modifier = modifier,
                containerColor = Color.Transparent,
            )
        }

        is AdSlotStyle.BannerWithNativeBackfill -> AdsSlot(
            placement = AdPlacement.HomeInlineNative,
            modifier = modifier,
            style = style,
            topSpacing = 0.dp,
        )
    }
}
