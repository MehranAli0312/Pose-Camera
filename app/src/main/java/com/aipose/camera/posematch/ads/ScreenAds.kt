package com.aipose.camera.posematch.ads

import android.content.Context
import android.content.ContextWrapper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import com.aipose.camera.posematch.ui.firebaseRemote.AdsRemoteConfigStore
import com.example.ads.AdPlacement
import com.example.ads.AdResult
import com.example.ads.AdSlotStyle
import com.example.ads.AdsManager
import com.example.ads.FullscreenAdStyle
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

class ScreenAds internal constructor(
    private val adsManager: AdsManager,
    private val store: AdsRemoteConfigStore,
    private val activity: ComponentActivity?,
    private val onFallbackInterstitialShown: () -> Unit = {},
) {

    fun styleFor(placement: AdPlacement): FullscreenAdStyle =
        adsManager.fullscreenStyleFor(placement)

    suspend fun awaitAdsAllowed(): Boolean =
        adsManager.proStatus.first { it.isResolved }.isEligibleForAds

    suspend fun awaitReady() {
        adsManager.isReady.first { it }
    }

    fun loadOnDemand(placement: AdPlacement) {
        adsManager.loadOnDemand(placement)
    }

    fun isLoadedOnDemand(placement: AdPlacement): Boolean =
        adsManager.isLoadedOnDemand(placement)

    fun isAdsAllowedNow(): Boolean = adsManager.proStatus.value.isEligibleForAds

    fun preload(placement: AdPlacement) {
        adsManager.preloadFor(listOf(placement))
    }

    fun isSlotEnabled(placement: AdPlacement): Boolean =
        adsManager.styleFor(placement) != AdSlotStyle.Hidden

    fun prepareSlot(placement: AdPlacement) {
        adsManager.prepareSlot(placement)
    }

    fun isSlotPrepared(placement: AdPlacement): Flow<Boolean> =
        adsManager.isSlotPrepared(placement)

    fun releaseSlot(placement: AdPlacement) {
        adsManager.releaseSlot(placement)
    }

    fun unlockWithAd(
        rewardedPlacement: AdPlacement,
        interstitialPlacement: AdPlacement,
        onAdShown: () -> Unit = {},
        onFinished: (UnlockAdResult) -> Unit,
    ) {
        val activity = activity
        if (activity == null) {
            onFinished(UnlockAdResult.NotAvailable)
            return
        }
        activity.lifecycleScope.launch {
            val adShown = CompletableDeferred<Unit>()
            val notifyWhenAdCoversScreen = launch {
                adShown.await()
                activity.lifecycle.currentStateFlow.first { state -> !state.isAtLeast(Lifecycle.State.RESUMED) }
                onAdShown()
            }
            val result = try {
                showUnlockAd(activity, rewardedPlacement, interstitialPlacement) { adShown.complete(Unit) }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                UnlockAdResult.NotAvailable
            }
            notifyWhenAdCoversScreen.cancel()
            onFinished(result)
        }
    }

    private suspend fun showUnlockAd(
        activity: ComponentActivity,
        rewardedPlacement: AdPlacement,
        interstitialPlacement: AdPlacement,
        onAdShown: () -> Unit,
    ): UnlockAdResult {
        val rewarded = showRewarded(activity, rewardedPlacement, onAdShown)
        if (rewarded.wasRewarded) return UnlockAdResult.Unlocked
        if (rewarded.wasShown) return UnlockAdResult.Dismissed
        return showFallbackInterstitial(activity, interstitialPlacement, onAdShown)
    }

    private suspend fun showRewarded(
        activity: ComponentActivity,
        placement: AdPlacement,
        onAdShown: () -> Unit,
    ): AdResult {
        if (!adsManager.awaitOnDemand(placement, store.current.rewardedLoadWaitMs)) {
            return AdResult.NotAvailable
        }
        return adsManager.showOnDemand(activity, placement, onAdShown)
    }

    private suspend fun showFallbackInterstitial(
        activity: ComponentActivity,
        placement: AdPlacement,
        onAdShown: () -> Unit,
    ): UnlockAdResult {
        if (!adsManager.canShowFullScreenNow(placement)) return UnlockAdResult.NotAvailable
        val result = adsManager.loadAndShow(
            activity = activity,
            placement = placement,
            onShown = onAdShown,
            loadTimeoutMs = store.current.rewardedFallbackWaitMs,
        )
        if (!result.wasShown) return UnlockAdResult.NotAvailable
        onFallbackInterstitialShown()
        return UnlockAdResult.Unlocked
    }

    fun fullscreen(
        placement: AdPlacement,
        continueWhenShown: Boolean = false,
        onResult: (AdResult) -> Unit = {},
        onDone: () -> Unit,
    ) {
        val activity = activity
        if (activity == null) {
            onDone()
            return
        }

        activity.lifecycleScope.launch {
            val done = AtomicBoolean(false)
            fun doneOnce() {
                if (!done.compareAndSet(false, true)) return
                activity.runOnUiThread(onDone)
            }

            val onShown = if (continueWhenShown) ({ doneOnce() }) else null
            val result = runCatching {
                adsManager.showOnDemand(activity, placement, onShown)
            }.getOrElse { error -> AdResult.Failed(error.message.orEmpty()) }
            onResult(result)
            doneOnce()
        }
    }
}

@Composable
fun rememberScreenAds(): ScreenAds {
    val adsManager: AdsManager = koinInject()
    val store: AdsRemoteConfigStore = koinInject()
    val missedSplashAd: MissedSplashAd = koinInject()
    val context = LocalContext.current

    return remember(adsManager, store, missedSplashAd, context) {
        ScreenAds(adsManager, store, context.findComponentActivity(), missedSplashAd::clear)
    }
}

internal tailrec fun Context.findComponentActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findComponentActivity()
    else -> null
}
