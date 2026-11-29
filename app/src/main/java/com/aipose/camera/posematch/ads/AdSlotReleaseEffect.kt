package com.aipose.camera.posematch.ads

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import com.example.ads.AdPlacement

@Composable
fun AdSlotReleaseEffect(placement: AdPlacement) {
    val ads = rememberScreenAds()
    val activity = LocalContext.current.findComponentActivity()
    DisposableEffect(ads, activity, placement) {
        onDispose {
            if (activity?.isChangingConfigurations != true) ads.releaseSlot(placement)
        }
    }
}
