package com.aipose.camera.posematch.ads

import androidx.activity.ComponentActivity
import com.aipose.camera.posematch.ui.firebaseRemote.AdsRemoteConfigStore
import com.example.ads.AdPlacement
import java.util.concurrent.atomic.AtomicBoolean

class MissedSplashAd(
    private val store: AdsRemoteConfigStore,
    private val commercialBreakAds: CommercialBreakAds,
) {

    private val pending = AtomicBoolean(false)

    private val isShowing = AtomicBoolean(false)

    private val onboardEndInterstitialEligible = AtomicBoolean(false)

    private val onboardEndInterstitialPending = AtomicBoolean(false)

    fun onSplashAdResult(
        ads: ScreenAds,
        wasShown: Boolean,
        isFirstSession: Boolean,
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
        val config = store.current
        onboardEndInterstitialEligible.set(
            wasShown &&
                isFirstSession &&
                config.showOnboardingScreen &&
                config.onboardInterAd,
        )
        onboardEndInterstitialPending.set(false)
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
        activity: ComponentActivity?,
        showPremiumAfterOnboarding: Boolean,
        onContinue: () -> Unit,
    ) {
        if (pending.get()) {
            showThen(ads, continueWhenShown = true, onContinue = onContinue)
            return
        }
        if (showPremiumAfterOnboarding) {
            onContinue()
            return
        }
        showOnboardEndInterstitialThen(ads, activity, onContinue)
    }

    fun prepareOnboardEndInterstitial(ads: ScreenAds) {
        val canPrepare = !pending.get() &&
            onboardEndInterstitialEligible.compareAndSet(true, false)
        if (!canPrepare) return
        onboardEndInterstitialPending.set(true)
        ads.loadOnDemand(AdPlacement.OnboardEndInterstitial)
        SplashAdLog.d("onboard-end: loading interstitial from onboarding last page")
    }

    fun showAtPremiumExitThen(
        ads: ScreenAds,
        activity: ComponentActivity?,
        onContinue: () -> Unit,
    ) {
        if (pending.get()) {
            showThen(ads, continueWhenShown = true, onContinue = onContinue)
            return
        }
        showOnboardEndInterstitialThen(ads, activity, onContinue)
    }

    private fun showOnboardEndInterstitialThen(
        ads: ScreenAds,
        activity: ComponentActivity?,
        onContinue: () -> Unit,
    ) {
        val canShow = onboardEndInterstitialPending.getAndSet(false) &&
            store.current.onboardInterAd &&
            ads.isAdsAllowedNow()
        SplashAdLog.d("onboard-end: canShow=$canShow")
        if (!canShow || activity == null) {
            onContinue()
            return
        }
        commercialBreakAds.showThen(
            activity = activity,
            placement = AdPlacement.OnboardEndInterstitial,
            onResult = { result -> SplashAdLog.d("onboard-end result=$result") },
            onContinue = onContinue,
        )
    }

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
        onboardEndInterstitialEligible.set(false)
        onboardEndInterstitialPending.set(false)
    }
}
