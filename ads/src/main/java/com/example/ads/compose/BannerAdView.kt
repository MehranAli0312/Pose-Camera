package com.example.ads.compose

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd

@Composable
internal fun BannerAdView(
    ad: BannerAd,
    widthDp: Int,
    heightDp: Int,
    containerColor: Color,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() } ?: return
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        AndroidView(
            modifier = Modifier.size(widthDp.dp, heightDp.dp),
            factory = { viewContext -> FrameLayout(viewContext) },
            update = { container -> container.showOnly(ad.getView(activity)) },
            onRelease = { container -> container.removeAllViews() },
        )
    }
}

private fun FrameLayout.showOnly(adView: View) {
    if (adView.parent === this) return
    (adView.parent as? ViewGroup)?.removeView(adView)
    removeAllViews()
    addView(
        adView,
        FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.CENTER,
        ),
    )
}

internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
