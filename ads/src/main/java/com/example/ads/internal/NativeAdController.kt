package com.example.ads.internal

import com.example.ads.AdEvent
import com.example.ads.AdEventListener
import com.example.ads.AdFormat
import com.example.ads.AdPlacement
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoader
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoaderCallback
import kotlin.coroutines.resume
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.suspendCancellableCoroutine

internal class NativeAdController(
    scope: CoroutineScope,
    private val gate: AdGate,
    private val state: AdsRuntimeState,
    private val events: AdEventListener,
    private val log: AdsLog,
) {

    private val pool = AdPool<NativeAd>(scope, log) { ad -> ad.destroy() }

    suspend fun load(placement: AdPlacement): NativeAd? {
        val adUnitId = gate.resolveConfiguredUnit(AdFormat.NATIVE, placement) ?: return null
        val ad = pool.acquire(adUnitId) {
            gate.resolveRequestableUnit(AdFormat.NATIVE, placement)
                ?.let { requestableUnit -> loadDirect(requestableUnit, placement) }
        } ?: return null
        ad.adEventCallback = engagementCallback(placement, ad)
        return ad
    }

    suspend fun loadFresh(placement: AdPlacement): NativeAd? {
        val adUnitId = gate.resolveRequestableUnit(AdFormat.NATIVE, placement) ?: return null
        val ad = loadDirect(adUnitId, placement) ?: return null
        ad.adEventCallback = engagementCallback(placement, ad)
        return ad
    }

    fun preload(placement: AdPlacement) {
        val adUnitId = gate.resolveRequestableUnit(AdFormat.NATIVE, placement) ?: return
        pool.prefetch(adUnitId) { loadDirect(adUnitId, placement) }
    }

    fun recycle(ad: NativeAd) = pool.recycle(ad)

    fun loadedAt(ad: NativeAd): Long? = pool.loadedAt(ad)

    fun discard(ad: NativeAd) {
        pool.markImpressed(ad)
    }

    private suspend fun loadDirect(adUnitId: String, placement: AdPlacement): NativeAd? =
        suspendCancellableCoroutine { continuation ->
            var settled = false
            fun settle(ad: NativeAd?) {
                if (!settled && continuation.isActive) {
                    settled = true
                    continuation.resume(ad)
                } else {
                    ad?.destroy()
                }
            }

            report(AdEvent.REQUESTED, placement)
            NativeAdLoader.load(
                AdRequests.native(adUnitId),
                object : NativeAdLoaderCallback {
                    override fun onNativeAdLoaded(nativeAd: NativeAd) {
                        log.d("Native loaded for ${placement.id}")
                        report(AdEvent.LOADED, placement)
                        nativeAd.adEventCallback = engagementCallback(placement, nativeAd)
                        settle(nativeAd)
                    }

                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        log.w("Native failed for ${placement.id}: ${adError.message}")
                        report(AdEvent.FAILED, placement, adError.message)
                        settle(null)
                    }
                },
            )

            continuation.invokeOnCancellation { settled = true }
        }

    private fun engagementCallback(placement: AdPlacement, ad: NativeAd) = object : NativeAdEventCallback {
        override fun onAdImpression() {
            pool.markImpressed(ad)
            report(AdEvent.IMPRESSION, placement)
        }
        override fun onAdClicked() {
            state.markAdClicked()
            report(AdEvent.CLICKED, placement)
        }
    }

    private fun report(event: AdEvent, placement: AdPlacement, detail: String? = null) =
        events.onAdEvent(event, AdFormat.NATIVE, placement, detail)

    fun destroy() = pool.clear()
}
