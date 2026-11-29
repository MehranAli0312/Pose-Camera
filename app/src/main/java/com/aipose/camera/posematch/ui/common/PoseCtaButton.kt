package com.aipose.camera.posematch.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aipose.camera.posematch.ui.models.PoseBadgePalette
import com.aipose.camera.posematch.ui.theme.poseTextStyle

val PoseCtaHeight = 58.dp
private val CtaIconWidth = 8.dp
private val CtaIconHeight = 14.dp
private val CtaLabelSize = 16.sp
private val CtaLabelGap = 10.dp

@Composable
fun PoseCtaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes trailingIconRes: Int? = null,
    palette: PoseBadgePalette = PoseBadgePalette.HeroCta,
) {
    val shape = RoundedCornerShape(PoseCtaHeight / 2f)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(PoseCtaHeight)
            .clip(shape)
            .background(palette.mid)
            .bounceClick(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(CtaLabelGap, Alignment.CenterHorizontally),
    ) {
        Text(
            text = text,
            style = poseTextStyle(CtaLabelSize, FontWeight.Bold, Color.White),
        )
        if (trailingIconRes != null) {
            Icon(
                painter = painterResource(trailingIconRes),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(width = CtaIconWidth, height = CtaIconHeight),
            )
        }
    }
}

