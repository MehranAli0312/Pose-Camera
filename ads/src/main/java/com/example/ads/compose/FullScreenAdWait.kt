package com.example.ads.compose

import com.example.ads.AdsManager
import kotlinx.coroutines.flow.first

internal suspend fun AdsManager.awaitNoFullScreenAd() {
    isFullScreenAdVisible.first { visible -> !visible }
}
