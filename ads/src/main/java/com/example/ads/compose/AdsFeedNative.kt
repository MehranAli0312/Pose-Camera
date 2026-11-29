package com.example.ads.compose

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import com.example.ads.AdsManager
import com.example.ads.compose.nativead.NativeAdTemplateRegistry
import com.example.ads.internal.AdRetryState
import com.example.ads.internal.NativeFeedSlot
import com.example.ads.nativeDesignOr
import org.koin.compose.koinInject

@Composable
fun AdsFeedNative(
    feed: NativeAdFeed,
    slotIndex: Int,
    modifier: Modifier = Modifier,
    showPlaceholderWhileLoading: Boolean = true,
) {
    val adsManager: AdsManager = koinInject()
    val isPro by adsManager.isPro.collectAsState()
    val isReady by adsManager.isReady.collectAsState()
    if (isPro || LocalInspectionMode.current) return

    val design = adsManager.styleFor(feed.placement).nativeDesignOr(null) ?: return

    LaunchedEffect(feed, slotIndex, isReady) {
        if (isReady) feed.request(slotIndex)
    }

    when (val slot = feed.slot(slotIndex)) {
        is NativeFeedSlot.Loaded -> key(slot.ad) {
            DisposableEffect(feed, slot.ad) {
                feed.onShown(slot.ad)
                onDispose { feed.onHidden(slot.ad) }
            }
            NativeAdTemplateRegistry.Render(
                design = design,
                nativeAd = slot.ad,
                colors = adsManager.nativeAdColors(),
                modifier = modifier.fillMaxWidth(),
                onDismiss = { feed.dismiss(slotIndex, slot.ad) },
            )
        }

        is NativeFeedSlot.Failed -> {
            val retryState = remember(feed, slotIndex, slot) { AdRetryState().apply { markFailed() } }
            AdRetryEffect(failed = true, retryState = retryState) {
                feed.request(slotIndex, ignoreRetryGap = true)
            }
        }

        null, NativeFeedSlot.Loading -> if (showPlaceholderWhileLoading) {
            AdSlotPlaceholder(
                height = NativeAdTemplateRegistry.placeholderHeightDp(design).dp,
                modifier = modifier,
            )
        }
    }
}
