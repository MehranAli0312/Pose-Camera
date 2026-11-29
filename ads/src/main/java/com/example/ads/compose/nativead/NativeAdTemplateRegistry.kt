package com.example.ads.compose.nativead

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.ads.NativeAdColors
import com.example.ads.NativeAdDesign
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd

internal object NativeAdTemplateRegistry {

    @Composable
    fun Render(
        design: NativeAdDesign,
        nativeAd: NativeAd,
        colors: NativeAdColors,
        modifier: Modifier = Modifier,
        onDismiss: () -> Unit = {},
    ) {
        var collapsed by remember(nativeAd) { mutableStateOf(false) }
        NativeAdContainer(nativeAd = nativeAd, modifier = modifier) {
            when (design) {
                NativeAdDesign.SMALL -> SmallNativeTemplate(nativeAd, colors)
                NativeAdDesign.MEDIUM -> MediumNativeTemplate(nativeAd, colors)
                NativeAdDesign.LARGE -> LargeNativeTemplate(nativeAd, colors)
                NativeAdDesign.FULL_SCREEN -> FullScreenNativeTemplate(nativeAd, colors)
                NativeAdDesign.COLLAPSIBLE ->
                    if (collapsed || !nativeAd.hasMedia()) {
                        SmallNativeTemplate(nativeAd, colors)
                    } else {
                        CloseableNativeTemplate(
                            nativeAd = nativeAd,
                            colors = colors,
                            closeAction = NativeAdCloseAction.Collapse,
                            onClose = { collapsed = true },
                        )
                    }
                NativeAdDesign.DISMISSIBLE -> CloseableNativeTemplate(
                    nativeAd = nativeAd,
                    colors = colors,
                    closeAction = NativeAdCloseAction.Dismiss,
                    onClose = onDismiss,
                )
            }
        }
    }

    fun placeholderHeightDp(design: NativeAdDesign): Int = when (design) {
        NativeAdDesign.SMALL -> 64
        NativeAdDesign.MEDIUM -> 180
        NativeAdDesign.LARGE -> 320
        NativeAdDesign.FULL_SCREEN -> 480
        NativeAdDesign.COLLAPSIBLE, NativeAdDesign.DISMISSIBLE -> 300
    }
}
