package com.aipose.camera.posematch.ui.screens.photoSuccess.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aipose.camera.posematch.R
import com.aipose.camera.posematch.ui.common.PoseImage
import com.aipose.camera.posematch.ui.theme.PoseEmerald600
import com.aipose.camera.posematch.ui.theme.poseTextStyle

private const val DEFAULT_SHOT_ASPECT_RATIO = 3f / 4f
private val ShotShape = RoundedCornerShape(16.dp)
private val BadgeHeight = 24.dp
private val BadgeShape = RoundedCornerShape(12.dp)
private val BadgeCheckSize = 9.dp
private val BadgeInset = 12.dp
private const val BADGE_ALPHA = 0.85f

@Composable
internal fun PhotoSuccessShot(
    imagePath: String,
    matchScore: Int?,
    modifier: Modifier = Modifier,
) {
    var aspectRatio by remember(imagePath) { mutableFloatStateOf(DEFAULT_SHOT_ASPECT_RATIO) }
    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        val containerAspect = if (maxHeight.value > 0f) maxWidth / maxHeight else aspectRatio
        Box(
            modifier = Modifier
                .aspectRatio(aspectRatio, matchHeightConstraintsFirst = containerAspect > aspectRatio)
                .clip(ShotShape),
        ) {
            PoseImage(
                imagePath = imagePath,
                contentDescription = stringResource(R.string.saved_photo),
                contentScale = ContentScale.Crop,
                onImageSizeKnown = { size ->
                    if (size.isSpecified && size.width > 0f && size.height > 0f) {
                        aspectRatio = size.width / size.height
                    }
                },
                modifier = Modifier.matchParentSize(),
            )
            if (matchScore != null) {
                MatchBadge(
                    score = matchScore,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(BadgeInset),
                )
            }
        }
    }
}

@Composable
private fun MatchBadge(
    score: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(BadgeHeight)
            .clip(BadgeShape)
            .background(PoseEmerald600.copy(alpha = BADGE_ALPHA))
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_pose_check_small),
            contentDescription = null,
            colorFilter = ColorFilter.tint(Color.White),
            modifier = Modifier.size(BadgeCheckSize),
        )
        Text(
            text = stringResource(R.string.edit_match_badge, score),
            style = poseTextStyle(9.5.sp, FontWeight.Bold, Color.White),
            maxLines = 1,
        )
    }
}
