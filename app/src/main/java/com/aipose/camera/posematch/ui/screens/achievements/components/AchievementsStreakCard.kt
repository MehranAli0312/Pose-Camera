package com.aipose.camera.posematch.ui.screens.achievements.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aipose.camera.posematch.R
import com.aipose.camera.posematch.domain.models.StreakDay
import com.aipose.camera.posematch.ui.common.PoseIconBadge
import com.aipose.camera.posematch.ui.models.PoseBadgePalette
import com.aipose.camera.posematch.ui.theme.PoseAchievementStreakMid
import com.aipose.camera.posematch.ui.theme.PoseStreakSand
import com.aipose.camera.posematch.ui.theme.poseTextStyle

private val CardCorner = 26.dp
private val CardShape = RoundedCornerShape(CardCorner)
private val CardMinHeight = 170.dp
private val FlameBadgeSize = 60.dp
private val FlameGlyphSize = 30.dp

private const val CARD_BORDER_ALPHA = 0.14f

@Composable
internal fun AchievementsStreakCard(
    currentStreak: Int,
    bestStreak: Int,
    week: List<StreakDay>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = CardMinHeight)
            .clip(CardShape)
            .background(PoseAchievementStreakMid)
            .border(1.dp, Color.White.copy(alpha = CARD_BORDER_ALPHA), CardShape)
            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PoseIconBadge(
                iconRes = R.drawable.ic_pose_flame,
                palette = PoseBadgePalette.Orange,
                size = FlameBadgeSize,
                glyphSize = FlameGlyphSize,
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pluralStringResource(
                        R.plurals.achievements_streak_title,
                        currentStreak,
                        currentStreak,
                    ),
                    style = poseTextStyle(24.sp, FontWeight.Bold, Color.White),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = pluralStringResource(
                        R.plurals.achievements_personal_best,
                        bestStreak,
                        bestStreak,
                    ),
                    style = poseTextStyle(11.5.sp, FontWeight.Normal, PoseStreakSand),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        StreakWeekRow(days = week)
    }
}

