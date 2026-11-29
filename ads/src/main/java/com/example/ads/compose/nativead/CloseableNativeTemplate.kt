package com.example.ads.compose.nativead

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ads.NativeAdColors
import com.example.ads.R
import com.example.ads.compose.AdSlotDefaults
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd

@Composable
internal fun CloseableNativeTemplate(
    nativeAd: NativeAd,
    colors: NativeAdColors,
    closeAction: NativeAdCloseAction,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NativeAdSurface(modifier) {
        Column(modifier = Modifier.fillMaxWidth()) {
            CloseableNativeMedia(nativeAd, closeAction, onClose)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = DetailsHorizontalPadding, vertical = DetailsVerticalPadding),
                verticalArrangement = Arrangement.spacedBy(DetailsSpacing),
            ) {
                CloseableNativeText(nativeAd, colors)
                NativeAdCta(
                    nativeAd = nativeAd,
                    colors = colors,
                    fillWidth = true,
                    verticalPadding = CtaVerticalPadding,
                    shape = RoundedCornerShape(CtaCornerRadius),
                )
            }
        }
    }
}

@Composable
private fun CloseableNativeMedia(
    nativeAd: NativeAd,
    closeAction: NativeAdCloseAction,
    onClose: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        if (nativeAd.hasMedia()) {
            NativeAdMediaView(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(MEDIA_ASPECT_RATIO),
            )
        } else {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ControlRowHeight),
            )
        }
        NativeAdCloseButton(
            closeAction = closeAction,
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(ControlInset),
        )
        NativeAdChoicesView(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(ControlInset),
        )
    }
}

@Composable
private fun CloseableNativeText(nativeAd: NativeAd, colors: NativeAdColors) {
    Row(horizontalArrangement = Arrangement.spacedBy(BadgeSpacing)) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(TextSpacing),
        ) {
            NativeAdHeadlineView {
                Text(
                    text = nativeAd.headline.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AdSlotDefaults.colors.headline,
                    maxLines = 1,
                    modifier = Modifier.basicMarquee(),
                )
            }
            nativeAd.body?.takeIf { it.isNotBlank() }?.let { body ->
                NativeAdBodyView {
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodySmall,
                        color = AdSlotDefaults.colors.body,
                        maxLines = BODY_MAX_LINES,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        AdAttributionBadge(colors)
    }
}

@Composable
private fun NativeAdCloseButton(
    closeAction: NativeAdCloseAction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (icon, description) = when (closeAction) {
        NativeAdCloseAction.Collapse -> R.drawable.ads_ic_collapse to R.string.ads_collapse_ad
        NativeAdCloseAction.Dismiss -> R.drawable.ads_ic_close to R.string.ads_close_ad
    }
    Box(
        modifier = modifier
            .size(CloseButtonSize)
            .clip(CircleShape)
            .background(AdSlotDefaults.colors.container)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = stringResource(description),
            tint = AdSlotDefaults.colors.headline,
            modifier = Modifier.size(CloseIconSize),
        )
    }
}

private const val MEDIA_ASPECT_RATIO = 2f
private const val BODY_MAX_LINES = 2
private val ControlInset = 8.dp
private val ControlRowHeight = 44.dp
private val CloseButtonSize = 28.dp
private val CloseIconSize = 20.dp
private val DetailsHorizontalPadding = 12.dp
private val DetailsVerticalPadding = 10.dp
private val DetailsSpacing = 12.dp
private val TextSpacing = 2.dp
private val BadgeSpacing = 8.dp
private val CtaVerticalPadding = 14.dp
private val CtaCornerRadius = 12.dp
