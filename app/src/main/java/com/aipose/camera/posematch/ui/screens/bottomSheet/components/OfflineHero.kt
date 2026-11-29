package com.aipose.camera.posematch.ui.screens.bottomSheet.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.aipose.camera.posematch.R

private val HeroSize = 112.dp
private val HeroShape = RoundedCornerShape(28.dp)
private val BadgeOverlap = 16.dp
private const val OFFLINE_IMAGE_ALPHA = 0.55f

@Composable
internal fun OfflineHero(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(width = HeroSize, height = HeroSize + BadgeOverlap),
        contentAlignment = Alignment.TopCenter,
    ) {
        Image(
            painter = painterResource(R.mipmap.ic_launcher_foreground),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(HeroSize)
                .clip(HeroShape)
                .alpha(OFFLINE_IMAGE_ALPHA),
        )
        OfflineBadge(modifier = Modifier.align(Alignment.BottomCenter))
    }
}
