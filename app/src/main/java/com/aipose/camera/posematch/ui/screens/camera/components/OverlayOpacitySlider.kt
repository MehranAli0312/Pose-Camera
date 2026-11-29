package com.aipose.camera.posematch.ui.screens.camera.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aipose.camera.posematch.R
import com.aipose.camera.posematch.ui.common.PoseGradientSlider
import com.aipose.camera.posematch.ui.theme.poseTextStyle
import com.aipose.camera.posematch.util.bidiIsolate
import kotlin.math.roundToInt

private const val PERCENT_FACTOR = 100

@Composable
internal fun OverlayOpacitySlider(
    opacity: Float,
    onOpacityChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.camera_overlay_opacity),
            style = poseTextStyle(12.sp, FontWeight.Bold, Color.White),
            maxLines = 1,
        )
        Spacer(modifier = Modifier.width(10.dp))
        PoseGradientSlider(
            value = opacity,
            onValueChange = onOpacityChange,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = stringResource(R.string.score_percent, (opacity * PERCENT_FACTOR).roundToInt()).bidiIsolate(),
            style = poseTextStyle(12.sp, FontWeight.Bold, Color.White),
            maxLines = 1,
        )
    }
}
