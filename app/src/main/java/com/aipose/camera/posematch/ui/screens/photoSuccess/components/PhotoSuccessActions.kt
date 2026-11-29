package com.aipose.camera.posematch.ui.screens.photoSuccess.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aipose.camera.posematch.R
import com.aipose.camera.posematch.ui.common.bounceClick
import com.aipose.camera.posematch.ui.theme.Violet
import com.aipose.camera.posematch.ui.theme.poseTextStyle

private val ButtonHeight = 46.dp
private val ButtonShape = RoundedCornerShape(23.dp)
private val ButtonGlyphSize = 18.dp
private const val SECONDARY_BORDER_ALPHA = 0.2f

@Composable
internal fun PhotoSuccessActions(
    onShare: () -> Unit,
    onViewCollections: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ActionButton(
            iconRes = R.drawable.ic_saved_share,
            label = stringResource(R.string.action_share),
            onClick = onShare,
            modifier = Modifier
                .weight(1f)
                .clip(ButtonShape)
                .border(1.dp, Color.White.copy(alpha = SECONDARY_BORDER_ALPHA), ButtonShape),
        )
        ActionButton(
            iconRes = R.drawable.ic_pose_nav_collections,
            label = stringResource(R.string.nav_gallery),
            onClick = onViewCollections,
            modifier = Modifier
                .weight(1f)
                .clip(ButtonShape)
                .background(Violet),
        )
    }
}

@Composable
private fun ActionButton(
    @DrawableRes iconRes: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(ButtonHeight)
            .bounceClick(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            colorFilter = ColorFilter.tint(Color.White),
            modifier = Modifier.size(ButtonGlyphSize),
        )
        Text(
            text = label,
            style = poseTextStyle(14.sp, FontWeight.SemiBold, Color.White),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
