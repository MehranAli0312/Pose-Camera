package com.example.ads.compose

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.example.ads.AdPlacement
import com.example.ads.AdsManager
import com.example.ads.internal.NativeAdController
import com.example.ads.internal.NativeFeedSlot
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

class NativeAdFeed internal constructor(
    internal val placement: AdPlacement,
    private val adsManager: AdsManager,
    private val controller: NativeAdController,
    private val scope: CoroutineScope,
) {

    private val slots = mutableStateMapOf<Int, NativeFeedSlot>()

    private val requests = HashMap<Int, Job>()

    private val shownAds = HashSet<NativeAd>()

    private val dismissedSlots = HashSet<Int>()

    private var slotCount = 0

    internal fun slot(index: Int): NativeFeedSlot? = slots[index]

    internal fun updateSlotCount(count: Int) {
        slotCount = count
    }

    internal fun warmUp() {
        val filledSlots = slots.values.count { it !is NativeFeedSlot.Failed }
        if (filledSlots < slotCount) adsManager.preloadFor(listOf(placement))
    }

    internal fun request(index: Int, ignoreRetryGap: Boolean = false) {
        if (index in dismissedSlots) return
        if (requests[index]?.isActive == true) return
        val now = SystemClock.elapsedRealtime()
        val previous = slots[index]
        val shouldLoad = when (previous) {
            null, NativeFeedSlot.Loading -> true
            is NativeFeedSlot.Loaded -> previous.isStale(now)
            is NativeFeedSlot.Failed -> previous.canRetry(now, ignoreRetryGap)
        }
        if (!shouldLoad) return
        if (previous !is NativeFeedSlot.Loaded) slots[index] = NativeFeedSlot.Loading
        requests[index] = scope.launch {
            adsManager.awaitNoFullScreenAd()
            onLoadFinished(index, previous, controller.load(placement))
        }
    }

    internal fun onShown(ad: NativeAd) {
        shownAds += ad
    }

    internal fun onHidden(ad: NativeAd) {
        shownAds -= ad
        if (!isHeld(ad)) controller.recycle(ad)
    }

    internal fun dismiss(index: Int, ad: NativeAd) {
        val loaded = slots[index] as? NativeFeedSlot.Loaded ?: return
        if (loaded.ad !== ad) return
        dismissedSlots += index
        slots.remove(index)
        shownAds -= ad
        controller.discard(ad)
    }

    internal fun clear() {
        requests.values.forEach(Job::cancel)
        requests.clear()
        slots.values
            .filterIsInstance<NativeFeedSlot.Loaded>()
            .filterNot { it.ad in shownAds }
            .forEach { controller.recycle(it.ad) }
        slots.clear()
        dismissedSlots.clear()
    }

    private fun onLoadFinished(index: Int, previous: NativeFeedSlot?, ad: NativeAd?) {
        val now = SystemClock.elapsedRealtime()
        slots[index] = when {
            ad != null -> NativeFeedSlot.Loaded(ad, now)
            previous is NativeFeedSlot.Loaded -> previous.copy(shownSince = now)
            else -> NativeFeedSlot.Failed(now, ((previous as? NativeFeedSlot.Failed)?.attempts ?: 0) + 1)
        }
        if (ad == null) return
        val replaced = (previous as? NativeFeedSlot.Loaded)?.ad
        if (replaced != null && replaced !in shownAds) controller.recycle(replaced)
        warmUp()
    }

    private fun isHeld(ad: NativeAd): Boolean =
        slots.values.any { it is NativeFeedSlot.Loaded && it.ad === ad }
}

@Composable
fun rememberNativeAdFeed(placement: AdPlacement, slotCount: Int): NativeAdFeed {
    val adsManager: AdsManager = koinInject()
    val controller: NativeAdController = koinInject()
    val scope = rememberCoroutineScope()
    val feed = remember(placement, adsManager, controller, scope) {
        NativeAdFeed(placement, adsManager, controller, scope)
    }
    val isReady by adsManager.isReady.collectAsState()

    DisposableEffect(feed) { onDispose { feed.clear() } }

    LaunchedEffect(feed, slotCount, isReady) {
        feed.updateSlotCount(slotCount)
        if (isReady) feed.warmUp()
    }
    return feed
}
