package com.example.ads.compose

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ads.AdPlacement
import com.example.ads.bannerStyleOr
import com.example.ads.AdsManager
import com.example.ads.BannerStyle
import com.example.ads.internal.AdRetryState
import com.example.ads.internal.BannerAdController
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import org.koin.compose.koinInject

@Composable
fun AdsBanner(
    placement: AdPlacement,
    modifier: Modifier = Modifier,
    style: BannerStyle? = null,
    showPlaceholderWhileLoading: Boolean = true,
    containerColor: Color = Color.Unspecified,
    topSpacing: Dp = 0.dp,
    refreshKey: Long = 0L,
    onRefreshFinished: (Boolean) -> Unit = {},
    onFailed: () -> Unit = {},
) {
    val adsManager: AdsManager = koinInject()
    val controller: BannerAdController = koinInject()

    val isPro by adsManager.isPro.collectAsState()
    val isReady by adsManager.isReady.collectAsState()
    val currentOnRefreshFinished by rememberUpdatedState(onRefreshFinished)

    if (isPro || LocalInspectionMode.current) return

    val resolvedStyle = adsManager.styleFor(placement).bannerStyleOr(style) ?: return
    val slotColor = containerColor.takeOrElse { AdSlotDefaults.colors.container }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val widthDp = maxWidth.value.toInt()

        var bannerAd by remember(placement, resolvedStyle) { mutableStateOf<BannerAd?>(null) }
        var handledRefreshKey by remember(placement, resolvedStyle) { mutableStateOf(refreshKey) }
        var failed by remember(placement, resolvedStyle) { mutableStateOf(false) }
        val retryState = remember(placement, resolvedStyle) { AdRetryState() }

        AdRetryEffect(failed = failed, retryState = retryState) {
            failed = false
        }

        LaunchedEffect(placement, resolvedStyle, widthDp, isReady, retryState.attempt, refreshKey) {
            if (!isReady || widthDp <= 0) return@LaunchedEffect
            adsManager.awaitNoFullScreenAd()
            if (bannerAd == null && !failed) {
                val loadedAd = controller.load(placement, resolvedStyle, widthDp)
                if (loadedAd == null) {
                    retryState.markFailed()
                    failed = true
                    onFailed()
                } else {
                    bannerAd = loadedAd
                }
                return@LaunchedEffect
            }
            if (bannerAd == null || refreshKey == handledRefreshKey) return@LaunchedEffect
            handledRefreshKey = refreshKey
            val refreshedAd = controller.loadFresh(placement, resolvedStyle, widthDp)
            if (refreshedAd != null) bannerAd = refreshedAd
            currentOnRefreshFinished(refreshedAd != null)
        }

        val requestedAdSize = remember(resolvedStyle, widthDp) {
            controller.adSizeFor(resolvedStyle, widthDp)
        }
        val ad = bannerAd
        val displayedAdSize = ad?.getAdSize() ?: requestedAdSize

        when {
            failed -> Unit

            ad != null -> key(ad) {
                DisposableEffect(ad) { onDispose { controller.recycle(ad) } }
                BannerAdView(
                    ad = ad,
                    widthDp = displayedAdSize.width,
                    heightDp = displayedAdSize.height,
                    containerColor = slotColor,
                    modifier = Modifier.padding(top = topSpacing),
                )
            }

            showPlaceholderWhileLoading -> AdSlotPlaceholder(
                height = requestedAdSize.height.dp,
                modifier = Modifier.padding(top = topSpacing),
            )
        }
    }
}
