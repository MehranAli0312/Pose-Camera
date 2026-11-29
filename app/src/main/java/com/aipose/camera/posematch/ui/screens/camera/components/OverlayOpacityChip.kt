package com.aipose.camera.posematch.ui.screens.camera.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aipose.camera.posematch.R
import com.aipose.camera.posematch.ui.common.bounceClick
import com.aipose.camera.posematch.ui.theme.poseTextStyle
import com.aipose.camera.posematch.util.bidiIsolate
import kotlin.math.roundToInt

private val ChipHeight = 34.dp
private val ChipShape = RoundedCornerShape(17.dp)
private val ChipGlyphSize = 16.dp
private const val PERCENT_FACTOR = 100

@Composable
internal fun OverlayOpacityChip(
    opacity: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(ChipHeight)
            .cameraGlass(shape = ChipShape)
            .bounceClick(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_adjust_contrast),
            contentDescription = stringResource(R.string.camera_overlay_opacity),
            colorFilter = ColorFilter.tint(Color.White),
            modifier = Modifier.size(ChipGlyphSize),
        )
        Text(
            text = stringResource(R.string.score_percent, (opacity * PERCENT_FACTOR).roundToInt()).bidiIsolate(),
            style = poseTextStyle(12.sp, FontWeight.Bold, Color.White),
            maxLines = 1,
        )
    }
}
