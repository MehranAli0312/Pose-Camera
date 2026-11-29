package com.aipose.camera.posematch.ads

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import org.koin.compose.koinInject

@Stable
class MissedSplashAdTrigger internal constructor(
    private val missedSplashAd: MissedSplashAd,
    private val ads: ScreenAds,
    private val activity: ComponentActivity?,
) {
    fun showAtLanguageDoneThen(onContinue: () -> Unit) =
        missedSplashAd.showAtLanguageDoneThen(ads, onContinue)

    fun showAtOnboardEndThen(showPremiumAfterOnboarding: Boolean, onContinue: () -> Unit) =
        missedSplashAd.showAtOnboardEndThen(ads, activity, showPremiumAfterOnboarding, onContinue)

    fun prepareOnboardEndInterstitial() = missedSplashAd.prepareOnboardEndInterstitial(ads)

    fun showAtPremiumExitThen(onContinue: () -> Unit) =
        missedSplashAd.showAtPremiumExitThen(ads, activity, onContinue)

    fun clear() = missedSplashAd.clear()
}

@Composable
fun rememberMissedSplashAd(): MissedSplashAdTrigger {
    val missedSplashAd: MissedSplashAd = koinInject()
    val ads = rememberScreenAds()
    val context = LocalContext.current

    return remember(missedSplashAd, ads, context) {
        MissedSplashAdTrigger(missedSplashAd, ads, context.findComponentActivity())
    }
}
