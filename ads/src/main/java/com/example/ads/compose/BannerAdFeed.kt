package com.example.ads.compose

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.example.ads.AdPlacement
import com.example.ads.AdsManager
import com.example.ads.BannerStyle
import com.example.ads.internal.BannerAdController
import com.example.ads.internal.BannerFeedSlot
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

class BannerAdFeed internal constructor(
    internal val placement: AdPlacement,
    internal val style: BannerStyle,
    private val adsManager: AdsManager,
    internal val controller: BannerAdController,
    private val scope: CoroutineScope,
) {

    private val slots = mutableStateMapOf<Int, BannerFeedSlot>()

    private val requests = HashMap<Int, Job>()

    private val shownAds = HashSet<BannerAd>()

    internal fun slot(index: Int): BannerFeedSlot? = slots[index]

    internal fun request(index: Int, widthDp: Int, ignoreRetryGap: Boolean = false) {
        if (widthDp <= 0 || requests[index]?.isActive == true) return
        val now = SystemClock.elapsedRealtime()
        val previous = slots[index]
        val shouldLoad = when (previous) {
            null, BannerFeedSlot.Loading -> true
            is BannerFeedSlot.Loaded -> previous.isStale(now)
            is BannerFeedSlot.Failed -> previous.canRetry(now, ignoreRetryGap)
        }
        if (!shouldLoad) return
        if (previous !is BannerFeedSlot.Loaded) slots[index] = BannerFeedSlot.Loading
        requests[index] = scope.launch {
            adsManager.awaitNoFullScreenAd()
            onLoadFinished(index, previous, controller.load(placement, style, widthDp))
        }
    }

    internal fun onShown(ad: BannerAd) {
        shownAds += ad
    }

    internal fun onHidden(ad: BannerAd) {
        shownAds -= ad
        if (!isHeld(ad)) controller.recycle(ad)
    }

    internal fun clear() {
        requests.values.forEach(Job::cancel)
        requests.clear()
        slots.values
            .filterIsInstance<BannerFeedSlot.Loaded>()
            .filterNot { it.ad in shownAds }
            .forEach { controller.recycle(it.ad) }
        slots.clear()
    }

    private fun onLoadFinished(index: Int, previous: BannerFeedSlot?, ad: BannerAd?) {
        val now = SystemClock.elapsedRealtime()
        slots[index] = when {
            ad != null -> BannerFeedSlot.Loaded(ad, now)
            previous is BannerFeedSlot.Loaded -> previous.copy(shownSince = now)
            else -> BannerFeedSlot.Failed(now, ((previous as? BannerFeedSlot.Failed)?.attempts ?: 0) + 1)
        }
        if (ad == null) return
        val replaced = (previous as? BannerFeedSlot.Loaded)?.ad
        if (replaced != null && replaced !in shownAds) controller.recycle(replaced)
    }

    private fun isHeld(ad: BannerAd): Boolean =
        slots.values.any { it is BannerFeedSlot.Loaded && it.ad === ad }
}

@Composable
fun rememberBannerAdFeed(placement: AdPlacement, style: BannerStyle): BannerAdFeed {
    val adsManager: AdsManager = koinInject()
    val controller: BannerAdController = koinInject()
    val scope = rememberCoroutineScope()
    val feed = remember(placement, style, adsManager, controller, scope) {
        BannerAdFeed(placement, style, adsManager, controller, scope)
    }

    DisposableEffect(feed) { onDispose { feed.clear() } }

    return feed
}
