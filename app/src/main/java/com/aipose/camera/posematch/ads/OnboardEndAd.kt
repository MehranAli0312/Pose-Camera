package com.aipose.camera.posematch.ads

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.ads.AdPlacement
import kotlinx.coroutines.flow.first
import org.koin.compose.koinInject

@Stable
class OnboardEndAd internal constructor(
    private val missedSplashAd: MissedSplashAd,
    private val commercialBreakAds: CommercialBreakAds,
    private val ads: ScreenAds,
    private val activity: ComponentActivity?,
) {

    private val isEnabled: Boolean
        get() = ads.styleFor(AdPlacement.OnboardEndInterstitial).isVisible

    suspend fun loadAfterSplashAd() {
        missedSplashAd.wasShownOnSplash.first { it }
        if (!isEnabled || !ads.awaitAdsAllowed()) return
        ads.awaitReady()
        SplashAdLog.d("onboard-end: loading interstitial")
        ads.loadOnDemand(AdPlacement.OnboardEndInterstitial)
    }

    fun showThen(onContinue: () -> Unit) {
        val canShow = missedSplashAd.wasShownOnSplash.value && isEnabled && ads.isAdsAllowedNow()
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
}

@Composable
fun rememberOnboardEndAd(): OnboardEndAd {
    val missedSplashAd: MissedSplashAd = koinInject()
    val commercialBreakAds: CommercialBreakAds = koinInject()
    val ads = rememberScreenAds()
    val context = LocalContext.current
    val onboardEndAd = remember(missedSplashAd, commercialBreakAds, ads, context) {
        OnboardEndAd(missedSplashAd, commercialBreakAds, ads, context.findComponentActivity())
    }

    LaunchedEffect(onboardEndAd) { onboardEndAd.loadAfterSplashAd() }

    return onboardEndAd
}
