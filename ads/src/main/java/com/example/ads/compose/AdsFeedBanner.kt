package com.example.ads.compose

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import com.example.ads.AdsManager
import com.example.ads.internal.AdRetryState
import com.example.ads.internal.BannerFeedSlot
import org.koin.compose.koinInject

@Composable
fun AdsFeedBanner(
    feed: BannerAdFeed,
    slotIndex: Int,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Unspecified,
    showPlaceholderWhileLoading: Boolean = true,
) {
    val adsManager: AdsManager = koinInject()
    val isPro by adsManager.isPro.collectAsState()
    val isReady by adsManager.isReady.collectAsState()
    if (isPro || LocalInspectionMode.current) return

    val slotColor = containerColor.takeOrElse { AdSlotDefaults.colors.container }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val widthDp = maxWidth.value.toInt()

        LaunchedEffect(feed, slotIndex, isReady, widthDp) {
            if (isReady) feed.request(slotIndex, widthDp)
        }

        when (val slot = feed.slot(slotIndex)) {
            is BannerFeedSlot.Loaded -> key(slot.ad) {
                DisposableEffect(feed, slot.ad) {
                    feed.onShown(slot.ad)
                    onDispose { feed.onHidden(slot.ad) }
                }
                val adSize = slot.ad.getAdSize()
                BannerAdView(
                    ad = slot.ad,
                    widthDp = adSize.width,
                    heightDp = adSize.height,
                    containerColor = slotColor,
                )
            }

            is BannerFeedSlot.Failed -> {
                val retryState = remember(feed, slotIndex, slot) { AdRetryState().apply { markFailed() } }
                AdRetryEffect(failed = true, retryState = retryState) {
                    feed.request(slotIndex, widthDp, ignoreRetryGap = true)
                }
            }

            null, BannerFeedSlot.Loading -> if (showPlaceholderWhileLoading) {
                val requestedSize = remember(feed, widthDp) { feed.controller.adSizeFor(feed.style, widthDp) }
                AdSlotPlaceholder(height = requestedSize.height.dp)
            }
        }
    }
}
