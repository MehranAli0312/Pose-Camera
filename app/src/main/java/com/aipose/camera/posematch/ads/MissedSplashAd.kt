package com.aipose.camera.posematch.ads

import androidx.activity.ComponentActivity
import com.example.ads.AdPlacement
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MissedSplashAd(
    private val commercialBreakAds: CommercialBreakAds,
) {

    private val pending = AtomicBoolean(false)

    private val isShowing = AtomicBoolean(false)

    private val shownOnSplash = MutableStateFlow(false)

    val wasShownOnSplash: StateFlow<Boolean> = shownOnSplash.asStateFlow()

    fun onSplashAdResult(
        ads: ScreenAds,
        wasShown: Boolean,
    ) {
        val missed = !wasShown &&
            ads.isAdsAllowedNow() &&
            ads.styleFor(AdPlacement.SplashFullscreen).format != null
        SplashAdLog.d(
            "missed-check: wasShown=$wasShown " +
                "adsAllowed=${ads.isAdsAllowedNow()} " +
                "format=${ads.styleFor(AdPlacement.SplashFullscreen).format} -> pending=$missed",
        )
        pending.set(missed)
        shownOnSplash.value = wasShown
    }

    fun showThen(ads: ScreenAds, continueWhenShown: Boolean, onContinue: () -> Unit) {
        if (isShowing.get()) {
            onContinue()
            return
        }
        val canShow = pending.get() &&
            ads.isAdsAllowedNow() &&
            ads.isLoadedOnDemand(AdPlacement.SplashFullscreen)
        SplashAdLog.d(
            "missed-retry: pending=${pending.get()} adsAllowed=${ads.isAdsAllowedNow()} " +
                "loaded=${ads.isLoadedOnDemand(AdPlacement.SplashFullscreen)} -> canShow=$canShow",
        )
        if (!canShow) {
            onContinue()
            return
        }
        if (!isShowing.compareAndSet(false, true)) {
            onContinue()
            return
        }
        ads.fullscreen(
            placement = AdPlacement.SplashFullscreen,
            continueWhenShown = continueWhenShown,
            onResult = { result ->
                SplashAdLog.d("missed-retry result=$result")
                if (result.wasShown) clear()
            },
        ) {
            isShowing.set(false)
            onContinue()
        }
    }

    fun showAtLanguageDoneThen(
        ads: ScreenAds,
        onContinue: () -> Unit,
    ) {
        if (pending.get()) {
            showThen(ads, continueWhenShown = false, onContinue = onContinue)
            return
        }
        onContinue()
    }

    fun showAtOnboardEndThen(
        ads: ScreenAds,
        onContinue: () -> Unit,
    ) = showThen(ads, continueWhenShown = true, onContinue = onContinue)

    fun showAtPremiumExitThen(
        ads: ScreenAds,
        onContinue: () -> Unit,
    ) = showThen(ads, continueWhenShown = true, onContinue = onContinue)

    fun isPending(): Boolean = pending.get()

    fun showOnHomeThen(
        activity: ComponentActivity,
        onShown: () -> Unit,
        onContinue: () -> Unit,
    ) {
        if (!isShowing.compareAndSet(false, true)) {
            onContinue()
            return
        }
        commercialBreakAds.showThen(
            activity = activity,
            placement = AdPlacement.SplashFullscreen,
            onResult = { result ->
                SplashAdLog.d("missed-home result=$result")
                isShowing.set(false)
                if (result.wasShown) {
                    clear()
                    onShown()
                }
            },
            onContinue = onContinue,
        )
    }

    fun clear() {
        pending.set(false)
    }
}
