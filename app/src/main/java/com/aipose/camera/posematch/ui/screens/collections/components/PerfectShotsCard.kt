package com.aipose.camera.posematch.ui.screens.collections.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aipose.camera.posematch.R
import com.aipose.camera.posematch.domain.models.PERFECT_MATCH_SCORE
import com.aipose.camera.posematch.ui.common.PoseIconBadge
import com.aipose.camera.posematch.ui.common.bounceClick
import com.aipose.camera.posematch.ui.common.poseRaisedCard
import com.aipose.camera.posematch.ui.models.PoseBadgePalette
import com.aipose.camera.posematch.ui.theme.PoseDailyMid
import com.aipose.camera.posematch.ui.theme.PoseDailyTitle
import com.aipose.camera.posematch.ui.theme.poseTextStyle

private val CardHeight = 100.dp
private val CardCorner = 26.dp
private val BadgeSize = 40.dp
private val ArrowSize = 40.dp
private val ArrowGlyphWidth = 8.dp
private val ArrowGlyphHeight = 14.dp
private const val CARD_BORDER_ALPHA = 0.14f
private const val ARROW_FILL_ALPHA = 0.16f

@Composable
internal fun PerfectShotsCard(
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(CardHeight)
            .poseRaisedCard(
                cornerRadius = CardCorner,
                brush = SolidColor(PoseDailyMid),
                borderColor = Color.White.copy(alpha = CARD_BORDER_ALPHA),
            )
            .bounceClick(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        PoseIconBadge(
            iconRes = R.drawable.ic_pose_trophy,
            palette = PoseBadgePalette.Amber,
            size = BadgeSize,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = pluralStringResource(R.plurals.collections_perfect_title, count, count),
                style = poseTextStyle(15.sp, FontWeight.Bold, Color.White),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = pluralStringResource(
                    R.plurals.collections_perfect_subtitle,
                    count,
                    PERFECT_MATCH_SCORE,
                    count,
                ),
                style = poseTextStyle(10.5.sp, FontWeight.Normal, PoseDailyTitle),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier = Modifier
                .size(ArrowSize)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = ARROW_FILL_ALPHA)),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_pose_chevron_end),
                contentDescription = null,
                colorFilter = ColorFilter.tint(Color.White),
                modifier = Modifier.size(width = ArrowGlyphWidth, height = ArrowGlyphHeight),
            )
        }
    }
}
