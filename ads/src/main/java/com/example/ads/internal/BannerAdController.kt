package com.example.ads.internal

import android.content.Context
import com.example.ads.AdEvent
import com.example.ads.AdEventListener
import com.example.ads.AdFormat
import com.example.ads.AdPlacement
import com.example.ads.BannerStyle
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import kotlin.coroutines.resume
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.suspendCancellableCoroutine

internal class BannerAdController(
    private val context: Context,
    scope: CoroutineScope,
    private val gate: AdGate,
    private val state: AdsRuntimeState,
    private val events: AdEventListener,
    private val log: AdsLog,
) {

    private val pool = AdPool<BannerAd>(scope, log) { ad -> ad.destroy() }

    suspend fun load(placement: AdPlacement, style: BannerStyle, widthDp: Int): BannerAd? {
        val adUnitId = gate.resolveConfiguredUnit(AdFormat.BANNER, placement) ?: return null
        val adSize = adSizeFor(style, widthDp)
        val ad = pool.acquire(poolKey(adUnitId, style, adSize)) {
            gate.resolveRequestableUnit(AdFormat.BANNER, placement)
                ?.let { requestableUnit -> loadDirect(placement, requestableUnit, style, adSize) }
        } ?: return null
        ad.adEventCallback = engagementCallback(placement, ad)
        return ad
    }

    suspend fun loadFresh(placement: AdPlacement, style: BannerStyle, widthDp: Int): BannerAd? {
        val adUnitId = gate.resolveRequestableUnit(AdFormat.BANNER, placement) ?: return null
        val ad = loadDirect(placement, adUnitId, style, adSizeFor(style, widthDp)) ?: return null
        ad.adEventCallback = engagementCallback(placement, ad)
        return ad
    }

    fun preload(placement: AdPlacement, style: BannerStyle) {
        val adUnitId = gate.resolveRequestableUnit(AdFormat.BANNER, placement) ?: return
        val adSize = screenAdSize(style)
        pool.prefetch(poolKey(adUnitId, style, adSize)) {
            loadDirect(placement, adUnitId, style, adSize)
        }
    }

    fun recycle(ad: BannerAd) = pool.recycle(ad)

    fun loadedAt(ad: BannerAd): Long? = pool.loadedAt(ad)

    private fun screenAdSize(style: BannerStyle): AdSize = adSizeFor(style, screenWidthDp())

    private suspend fun loadDirect(
        placement: AdPlacement,
        adUnitId: String,
        style: BannerStyle,
        adSize: AdSize,
    ): BannerAd? {
        log.d("Banner request for ${placement.id}: $style ${adSize.width}x${adSize.height}")
        report(AdEvent.REQUESTED, placement)
        val request = AdRequests.banner(adUnitId, adSize, style)
        return suspendCancellableCoroutine { continuation ->
            var settled = false
            fun settle(ad: BannerAd?) {
                if (!settled && continuation.isActive) {
                    settled = true
                    continuation.resume(ad)
                } else {
                    ad?.destroy()
                }
            }

            BannerAd.load(
                request,
                object : AdLoadCallback<BannerAd> {
                    override fun onAdLoaded(ad: BannerAd) {
                        log.d("Banner loaded for ${placement.id}")
                        report(AdEvent.LOADED, placement)
                        ad.adEventCallback = engagementCallback(placement, ad)
                        settle(ad)
                    }

                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        log.w("Banner failed for ${placement.id}: ${adError.message}")
                        report(AdEvent.FAILED, placement, adError.message)
                        settle(null)
                    }
                },
            )

            continuation.invokeOnCancellation { settled = true }
        }
    }

    fun adSizeFor(style: BannerStyle, widthDp: Int): AdSize {
        val width = widthDp.coerceAtLeast(MIN_BANNER_WIDTH_DP)
        return when (style) {
            BannerStyle.INLINE ->
                AdSize.getInlineAdaptiveBannerAdSize(width, INLINE_BANNER_MAX_HEIGHT_DP)

            BannerStyle.MEDIUM_RECTANGLE -> AdSize.MEDIUM_RECTANGLE

            BannerStyle.ADAPTIVE,
            BannerStyle.COLLAPSIBLE_TOP,
            BannerStyle.COLLAPSIBLE_BOTTOM,
                -> AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, width)
        }
    }

    private fun engagementCallback(placement: AdPlacement, ad: BannerAd) = object : BannerAdEventCallback {
        override fun onAdImpression() {
            pool.markImpressed(ad)
            report(AdEvent.IMPRESSION, placement)
        }

        override fun onAdClicked() {
            state.markAdClicked()
            report(AdEvent.CLICKED, placement)
        }
    }

    private fun poolKey(adUnitId: String, style: BannerStyle, adSize: AdSize): String =
        "$adUnitId:${style.name}:${adSize.width}x${adSize.height}"

    fun destroy() = pool.clear()

    private fun report(event: AdEvent, placement: AdPlacement, detail: String? = null) =
        events.onAdEvent(event, AdFormat.BANNER, placement, detail)

    fun screenWidthDp(): Int = context.resources.configuration.screenWidthDp

    private companion object {
        const val MIN_BANNER_WIDTH_DP = 320
        const val INLINE_BANNER_MAX_HEIGHT_DP = 250
    }
}
