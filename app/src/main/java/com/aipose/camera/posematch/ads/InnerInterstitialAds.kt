package com.aipose.camera.posematch.ads

import androidx.activity.ComponentActivity
import com.aipose.camera.posematch.ui.firebaseRemote.AdsRemoteConfigStore
import com.example.ads.AdPlacement
import com.example.ads.AdsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class InnerInterstitialAds(
    private val adsManager: AdsManager,
    private val store: AdsRemoteConfigStore,
    private val commercialBreakAds: CommercialBreakAds,
    private val missedSplashAd: MissedSplashAd,
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val clicksSinceLastFullScreenAd = MutableStateFlow(0)

    private val placement: AdPlacement get() = AdPlacement.InnerInterstitial

    private val isEnabled: Boolean
        get() = adsManager.fullscreenStyleFor(placement).isVisible

    private val clicksPerAd: Int
        get() = store.current.innerInterstitialClicksPerAd

    init {
        scope.launch {
            adsManager.isFullScreenAdVisible.collectLatest { isVisible ->
                if (isVisible) resetCounter() else reloadWhenFullScreenIsFree()
            }
        }
    }

    private val isLoadDue: Boolean
        get() = clicksSinceLastFullScreenAd.value >= clicksPerAd - CLICKS_LOADED_AHEAD

    private suspend fun reloadWhenFullScreenIsFree() {
        if (!isLoadDue) return
        withTimeoutOrNull(RELOAD_WAIT_MS) {
            while (!adsManager.canShowFullScreenNow(placement)) delay(RELOAD_POLL_MS)
        }
        requestLoad()
    }

    fun prepareWhileTriggerVisible() {
        requestLoad()
    }

    fun showThen(activity: ComponentActivity?, onContinue: () -> Unit) {
        if (activity != null && hasMissedSplashAdReady()) {
            missedSplashAd.showOnHomeThen(
                activity = activity,
                onShown = ::resetCounter,
                onContinue = onContinue,
            )
            return
        }
        if (activity == null || !isEnabled) {
            onContinue()
            return
        }
        val clicks = clicksSinceLastFullScreenAd.updateAndGet { count -> count + 1 }
        if (clicks < clicksPerAd) {
            requestLoad()
            onContinue()
            return
        }
        commercialBreakAds.showThen(
            activity = activity,
            placement = placement,
            onResult = { result ->
                if (result.wasShown) resetCounter()
                requestLoad()
            },
            onContinue = onContinue,
        )
    }

    private fun resetCounter() {
        clicksSinceLastFullScreenAd.value = 0
    }

    private fun hasMissedSplashAdReady(): Boolean {
        if (!missedSplashAd.isPending()) return false
        if (!adsManager.proStatus.value.isEligibleForAds) {
            missedSplashAd.clear()
            return false
        }
        if (adsManager.isLoadedOnDemand(AdPlacement.SplashFullscreen)) return true
        if (!adsManager.isLoadingOnDemand(AdPlacement.SplashFullscreen)) missedSplashAd.clear()
        return false
    }

    private fun requestLoad() {
        if (!isEnabled || !isLoadDue) return
        if (adsManager.isLoadedOnDemand(placement) || adsManager.isLoadingOnDemand(placement)) return
        adsManager.loadOnDemand(placement)
    }

    private companion object {
        const val CLICKS_LOADED_AHEAD = 1
        const val RELOAD_WAIT_MS = 3_000L
        const val RELOAD_POLL_MS = 100L
    }
}
