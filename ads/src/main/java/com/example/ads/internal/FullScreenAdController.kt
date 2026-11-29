package com.example.ads.internal

import android.app.Activity
import android.os.SystemClock
import com.example.ads.AdEvent
import com.example.ads.AdEventListener
import com.example.ads.AdFormat
import com.example.ads.AdPlacement
import com.example.ads.AdResult
import com.google.android.libraries.ads.mobile.sdk.appopen.AppOpenAd
import com.google.android.libraries.ads.mobile.sdk.appopen.AppOpenAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadResult
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAd
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAd
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAdEventCallback
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

internal class FullScreenAdController(
    private val scope: CoroutineScope,
    private val gate: AdGate,
    private val state: AdsRuntimeState,
    private val events: AdEventListener,
    private val log: AdsLog,
) {

    private val onDemandAds = ConcurrentHashMap<String, OnDemandAd>()

    private val onDemandLoads = ConcurrentHashMap<String, Deferred<Boolean>>()

    suspend fun loadOnDemand(format: AdFormat, placement: AdPlacement) {
        awaitOnDemand(format, placement)
    }

    suspend fun awaitOnDemand(format: AdFormat, placement: AdPlacement): Boolean =
        reusableOrNewLoad(format, placement)?.await() ?: false

    private fun reusableOrNewLoad(format: AdFormat, placement: AdPlacement): Deferred<Boolean>? {
        gate.resolveConfiguredUnit(format, placement) ?: return null
        val key = key(format)
        if (freshOnDemandAd(key) != null) return CompletableDeferred(true)
        onDemandLoads[key]?.let { inFlight -> return inFlight }
        if (!canShowNow(format)) {
            log.d("$format request skipped for ${placement.id}: no valid show opportunity")
            return null
        }
        val adUnitId = gate.resolveRequestableUnit(format, placement) ?: return null
        return sharedOnDemandLoad(key, format, adUnitId, placement)
    }

    private fun sharedOnDemandLoad(
        key: String,
        format: AdFormat,
        adUnitId: String,
        placement: AdPlacement,
    ): Deferred<Boolean> {
        onDemandLoads[key]?.let { inFlight ->
            log.d("$format on-demand load already running for ${placement.id}, joining it")
            return inFlight
        }
        val load = scope.async(start = CoroutineStart.LAZY) {
            loadAndKeepOnDemand(key, format, adUnitId, placement)
        }
        val inFlight = onDemandLoads.putIfAbsent(key, load)
        if (inFlight != null) {
            load.cancel()
            return inFlight
        }
        load.invokeOnCompletion { onDemandLoads.remove(key, load) }
        load.start()
        return load
    }

    private suspend fun loadAndKeepOnDemand(
        key: String,
        format: AdFormat,
        adUnitId: String,
        placement: AdPlacement,
    ): Boolean = try {
        val ad = loadDirect(format, adUnitId, placement)
        if (ad != null) {
            onDemandAds[key] = OnDemandAd(ad, SystemClock.elapsedRealtime())
            log.d("$format loaded on demand for ${placement.id}")
        }
        ad != null
    } catch (error: Throwable) {
        log.w("$format on-demand load failed for ${placement.id}", error)
        report(AdEvent.FAILED, format, placement, error.message)
        false
    }

    fun isLoadedOnDemand(format: AdFormat, placement: AdPlacement): Boolean {
        gate.resolveConfiguredUnit(format, placement) ?: return false
        return freshOnDemandAd(key(format)) != null
    }

    fun isLoadingOnDemand(format: AdFormat, placement: AdPlacement): Boolean {
        gate.resolveConfiguredUnit(format, placement) ?: return false
        return onDemandLoads[key(format)]?.isActive == true
    }

    suspend fun awaitLoadInFlight(format: AdFormat, placement: AdPlacement): Boolean {
        gate.resolveConfiguredUnit(format, placement) ?: return false
        val key = key(format)
        if (freshOnDemandAd(key) != null) return true
        val inFlight = onDemandLoads[key] ?: return false
        return inFlight.await()
    }

    fun canShowNow(format: AdFormat): Boolean = gate.canShowFullScreenNow(format)

    suspend fun showOnDemand(
        activity: Activity,
        format: AdFormat,
        placement: AdPlacement,
        onShown: (() -> Unit)? = null,
    ): AdResult {
        report(AdEvent.SHOW_CALLED, format, placement)
        return showLoaded(activity, format, placement, onShown)
    }

    private suspend fun showLoaded(
        activity: Activity,
        format: AdFormat,
        placement: AdPlacement,
        onShown: (() -> Unit)?,
    ): AdResult {
        gate.resolveConfiguredUnit(format, placement)
            ?: return skipped(format, placement, SkipReason.NOT_REQUESTABLE, AdResult.NotEligible)

        val key = key(format)
        if (freshOnDemandAd(key) == null) {
            return skipped(format, placement, SkipReason.NOT_LOADED, AdResult.NotAvailable)
        }

        if (format == AdFormat.INTERSTITIAL && !gate.passesInterstitialFrequency()) {
            return skipped(format, placement, SkipReason.FREQUENCY_CAP, AdResult.NotEligible)
        }

        if (!gate.tryAcquireFullScreen(format)) {
            return skipped(format, placement, SkipReason.FULLSCREEN_BUSY, AdResult.NotEligible)
        }

        return try {
            val ad = onDemandAds.remove(key)?.ad ?: return AdResult.NotAvailable
            present(ad, activity, format, placement, onShown)
        } catch (error: Throwable) {
            log.w("Showing on-demand $format failed", error)
            AdResult.Failed(error.message ?: "unknown error")
        } finally {
            state.releaseFullScreen()
        }
    }

    suspend fun loadAndShow(
        activity: Activity,
        format: AdFormat,
        placement: AdPlacement,
        onShown: (() -> Unit)? = null,
        loadTimeoutMs: Long? = null,
        onLoadStarted: (() -> Unit)? = null,
    ): AdResult {
        report(AdEvent.SHOW_CALLED, format, placement)
        gate.resolveConfiguredUnit(format, placement)
            ?: return skipped(format, placement, SkipReason.NOT_REQUESTABLE, AdResult.NotEligible)
        if (freshOnDemandAd(key(format)) == null) {
            val load = reusableOrNewLoad(format, placement)
                ?: return skipped(format, placement, SkipReason.NOT_REQUESTABLE, AdResult.NotEligible)
            onLoadStarted?.invoke()
            val loaded = if (loadTimeoutMs == null) {
                load.await()
            } else {
                withTimeoutOrNull(loadTimeoutMs) { load.await() } ?: false
            }
            if (!loaded) return skipped(format, placement, SkipReason.LOAD_FAILED_OR_TIMEOUT, AdResult.NotAvailable)
        }
        return showLoaded(activity, format, placement, onShown)
    }

    fun destroy() {
        onDemandAds.clear()
        onDemandLoads.values.forEach { load -> load.cancel() }
        onDemandLoads.clear()
    }

    private suspend fun loadDirect(format: AdFormat, adUnitId: String, placement: AdPlacement): Any? {
        val request = AdRequests.fullScreen(adUnitId)
        report(AdEvent.REQUESTED, format, placement)
        val result: AdLoadResult<*> = when (format) {
            AdFormat.INTERSTITIAL -> InterstitialAd.load(request)
            AdFormat.REWARDED -> RewardedAd.load(request)
            AdFormat.APP_OPEN -> AppOpenAd.load(request)
            AdFormat.BANNER, AdFormat.NATIVE -> return null
        }

        return when (result) {
            is AdLoadResult.Success -> {
                report(AdEvent.LOADED, format, placement)
                result.ad
            }
            is AdLoadResult.Failure -> {
                log.w("$format direct load failed: ${result.error.message}")
                report(AdEvent.FAILED, format, placement, result.error.message)
                null
            }
        }
    }

    private suspend fun present(
        ad: Any,
        activity: Activity,
        format: AdFormat,
        placement: AdPlacement,
        onShown: (() -> Unit)? = null,
    ): AdResult {
        if (!withContext(Dispatchers.Main.immediate) { canPresentOn(activity) }) {
            log.d("$format blocked: app is not in foreground")
            return skipped(format, placement, SkipReason.APP_IN_BACKGROUND, AdResult.NotEligible)
        }

        val presentation = AdPresentation(
            onShownCallback = {
                state.markFullScreenVisible()
                report(AdEvent.SHOWN, format, placement)
                onShown?.invoke()
            },
        )
        val onDismissed = {
            report(AdEvent.DISMISSED, format, placement)
            presentation.onDismissed()
        }
        val onShowFailed = { error: FullScreenContentError ->
            report(AdEvent.FAILED, format, placement, error.message)
            presentation.onFailed(error.message)
        }
        val onImpression = { report(AdEvent.IMPRESSION, format, placement) }
        val onClicked = {
            state.markAdClicked()
            report(AdEvent.CLICKED, format, placement)
        }

        when (ad) {
            is InterstitialAd -> {
                ad.adEventCallback = object : InterstitialAdEventCallback {
                    override fun onAdShowedFullScreenContent() = presentation.onShown()
                    override fun onAdDismissedFullScreenContent() = onDismissed()
                    override fun onAdFailedToShowFullScreenContent(
                        fullScreenContentError: FullScreenContentError,
                    ) = onShowFailed(fullScreenContentError)
                    override fun onAdImpression() = onImpression()
                    override fun onAdClicked() = onClicked()
                }
                withContext(Dispatchers.Main.immediate) { ad.show(activity) }
            }

            is RewardedAd -> {
                ad.adEventCallback = object : RewardedAdEventCallback {
                    override fun onAdShowedFullScreenContent() = presentation.onShown()
                    override fun onAdDismissedFullScreenContent() = onDismissed()
                    override fun onAdFailedToShowFullScreenContent(
                        fullScreenContentError: FullScreenContentError,
                    ) = onShowFailed(fullScreenContentError)
                    override fun onAdImpression() = onImpression()
                    override fun onAdClicked() = onClicked()
                }
                withContext(Dispatchers.Main.immediate) {
                    ad.show(activity) { item ->
                        report(AdEvent.REWARD_EARNED, format, placement, item.type)
                        presentation.onReward(item.type, item.amount)
                    }
                }
            }

            is AppOpenAd -> {
                ad.adEventCallback = object : AppOpenAdEventCallback {
                    override fun onAdShowedFullScreenContent() = presentation.onShown()
                    override fun onAdDismissedFullScreenContent() = onDismissed()
                    override fun onAdFailedToShowFullScreenContent(
                        fullScreenContentError: FullScreenContentError,
                    ) = onShowFailed(fullScreenContentError)
                    override fun onAdImpression() = onImpression()
                    override fun onAdClicked() = onClicked()
                }
                withContext(Dispatchers.Main.immediate) { ad.show(activity) }
            }

            else -> return AdResult.NotAvailable
        }

        val result = presentation.await()
        log.d("$format finished with $result")
        return result
    }

    private fun canPresentOn(activity: Activity): Boolean =
        state.foreground.value && !activity.isFinishing && !activity.isDestroyed

    private fun freshOnDemandAd(key: String): OnDemandAd? {
        val loaded = onDemandAds[key] ?: return null
        if (SystemClock.elapsedRealtime() - loaded.loadedAt < ON_DEMAND_AD_TTL_MS) return loaded
        onDemandAds.remove(key, loaded)
        log.d("On-demand ad expired for $key")
        return null
    }

    private fun key(format: AdFormat) = format.name

    private fun report(
        event: AdEvent,
        format: AdFormat,
        placement: AdPlacement,
        detail: String? = null,
    ) = events.onAdEvent(event, format, placement, detail)

    private fun skipped(
        format: AdFormat,
        placement: AdPlacement,
        reason: String,
        result: AdResult,
    ): AdResult {
        report(AdEvent.SHOW_SKIPPED, format, placement, reason)
        return result
    }

    private object SkipReason {
        const val NOT_REQUESTABLE = "not_requestable"
        const val NOT_LOADED = "not_loaded"
        const val FREQUENCY_CAP = "frequency_cap"
        const val FULLSCREEN_BUSY = "fullscreen_busy"
        const val LOAD_FAILED_OR_TIMEOUT = "load_failed_or_timeout"
        const val APP_IN_BACKGROUND = "app_in_background"
    }

    private class OnDemandAd(val ad: Any, val loadedAt: Long)

    private companion object {
        const val ON_DEMAND_AD_TTL_MS = 55L * 60L * 1000L
    }
}
