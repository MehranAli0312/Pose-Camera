package com.aipose.camera.posematch.ui.screens.collections.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aipose.camera.posematch.R
import com.aipose.camera.posematch.domain.models.Capture
import com.aipose.camera.posematch.ui.common.PoseImage
import com.aipose.camera.posematch.ui.common.PoseScorePill
import com.aipose.camera.posematch.ui.common.bounceClick
import com.aipose.camera.posematch.ui.theme.PosePhotoScrim
import com.aipose.camera.posematch.ui.theme.PosePinkSoft

internal val CaptureShotGap = 6.dp
internal val CaptureShotSidePadding = 16.dp
private val CardShape = RoundedCornerShape(12.dp)
private val HeartBadgeSize = 24.dp
private val HeartGlyphSize = 11.dp
private val OverlayInset = 6.dp
private const val CARD_ASPECT_RATIO = 3f / 4f
private const val HEART_FILL_ALPHA = 0.5f

@Composable
internal fun CaptureShotCard(
    capture: Capture,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .aspectRatio(CARD_ASPECT_RATIO)
            .clip(CardShape)
            .background(PosePhotoScrim)
            .bounceClick(onClick = onClick),
    ) {
        PoseImage(
            imagePath = capture.imagePath,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        if (capture.isFavorite) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(OverlayInset)
                    .size(HeartBadgeSize)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = HEART_FILL_ALPHA)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_pose_heart),
                    contentDescription = stringResource(R.string.action_favorite),
                    colorFilter = ColorFilter.tint(PosePinkSoft),
                    modifier = Modifier.size(HeartGlyphSize),
                )
            }
        }
        if (capture.matchScore > 0) {
            PoseScorePill(
                score = capture.matchScore,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(OverlayInset),
            )
        }
    }
}
