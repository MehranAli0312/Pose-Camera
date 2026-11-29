package com.aipose.camera.posematch.ui.screens.photoEdit.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aipose.camera.posematch.R
import com.aipose.camera.posematch.ui.theme.PoseEmerald600
import com.aipose.camera.posematch.ui.theme.poseTextStyle

private val BadgeHeight = 24.dp
private val BadgeShape = RoundedCornerShape(12.dp)
private val CheckGlyphSize = 9.dp
private val CompareSize = 36.dp
private val CompareGlyphSize = 18.dp
private const val BADGE_ALPHA = 0.85f
private const val COMPARE_SCRIM_ALPHA = 0.5f

@Composable
internal fun EditMatchBadge(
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
            modifier = Modifier.size(CheckGlyphSize),
        )
        Text(
            text = stringResource(R.string.edit_match_badge, score),
            style = poseTextStyle(9.5.sp, FontWeight.Bold, Color.White),
            maxLines = 1,
        )
    }
}

@Composable
internal fun EditCompareButton(
    onCompareChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(CompareSize)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = COMPARE_SCRIM_ALPHA))
            .holdToCompare(onCompareChange),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_edit_compare),
            contentDescription = stringResource(R.string.edit_hold_to_compare),
            colorFilter = ColorFilter.tint(Color.White),
            modifier = Modifier.size(CompareGlyphSize),
        )
    }
}
