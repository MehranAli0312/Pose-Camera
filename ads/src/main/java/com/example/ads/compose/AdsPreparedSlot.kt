package com.example.ads.compose

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ads.AdPlacement
import com.example.ads.AdsManager
import com.example.ads.compose.nativead.NativeAdTemplateRegistry
import com.example.ads.internal.PreparedSlotAd
import com.example.ads.internal.PreparedSlotController
import org.koin.compose.koinInject

@Composable
fun AdsPreparedSlot(
    placement: AdPlacement,
    modifier: Modifier = Modifier,
    keepUntilReleased: Boolean = false,
) {
    val adsManager: AdsManager = koinInject()
    val controller: PreparedSlotController = koinInject()

    val isPro by adsManager.isPro.collectAsState()
    if (isPro || LocalInspectionMode.current) return

    val slotState = remember(controller, placement) { controller.state(placement) }
    val prepared by slotState.collectAsState()

    LaunchedEffect(adsManager, placement) { adsManager.prepareSlot(placement) }

    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    DisposableEffect(controller, placement, activity) {
        onDispose {
            if (activity == null || activity.isFinishing) controller.abandon(placement)
        }
    }

    val isFullScreenAdVisible by adsManager.isFullScreenAdVisible.collectAsState()
    var attachedAd by remember(controller, placement) { mutableStateOf<PreparedSlotAd?>(null) }
    val waitsForFullScreenAd = isFullScreenAdVisible && prepared !== attachedAd
    if (!waitsForFullScreenAd) SideEffect { attachedAd = prepared }

    when (val ad = prepared) {
        PreparedSlotAd.Empty -> Unit

        is PreparedSlotAd.Loading -> AdSlotPlaceholder(height = ad.heightDp.dp, modifier = modifier)

        is PreparedSlotAd.Banner, is PreparedSlotAd.Native ->
            if (waitsForFullScreenAd) AdSlotPlaceholder(height = ad.placeholderHeightDp(), modifier = modifier)
            else PreparedSlotContent(ad, placement, keepUntilReleased, controller, adsManager, modifier)
    }
}

@Composable
private fun PreparedSlotContent(
    prepared: PreparedSlotAd,
    placement: AdPlacement,
    keepUntilReleased: Boolean,
    controller: PreparedSlotController,
    adsManager: AdsManager,
    modifier: Modifier,
) {
    when (val ad = prepared) {
        PreparedSlotAd.Empty, is PreparedSlotAd.Loading -> Unit

        is PreparedSlotAd.Banner -> {
            if (!keepUntilReleased) ConsumeWhenHidden(controller, placement, ad)
            PreparedBanner(ad, modifier)
        }

        is PreparedSlotAd.Native -> {
            if (!keepUntilReleased) ConsumeWhenHidden(controller, placement, ad)
            NativeAdTemplateRegistry.Render(
                design = ad.design,
                nativeAd = ad.ad,
                colors = adsManager.nativeAdColors(),
                modifier = modifier.fillMaxWidth(),
                onDismiss = { controller.dismiss(placement) },
            )
        }
    }
}

@Composable
private fun ConsumeWhenHidden(
    controller: PreparedSlotController,
    placement: AdPlacement,
    shown: PreparedSlotAd,
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    DisposableEffect(controller, placement, shown, activity) {
        onDispose {
            val hostFinishing = activity == null || activity.isFinishing
            controller.consume(placement, shown, prepareNext = !hostFinishing)
        }
    }
}

@Composable
private fun PreparedBanner(banner: PreparedSlotAd.Banner, modifier: Modifier) {
    BannerAdView(
        ad = banner.ad,
        widthDp = banner.widthDp,
        heightDp = banner.heightDp,
        containerColor = AdSlotDefaults.colors.container,
        modifier = modifier,
    )
}

private fun PreparedSlotAd.placeholderHeightDp(): Dp = when (this) {
    is PreparedSlotAd.Banner -> heightDp.dp
    is PreparedSlotAd.Native -> NativeAdTemplateRegistry.placeholderHeightDp(design).dp
    is PreparedSlotAd.Loading -> heightDp.dp
    PreparedSlotAd.Empty -> 0.dp
}
