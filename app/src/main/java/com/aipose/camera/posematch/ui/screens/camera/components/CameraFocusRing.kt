package com.aipose.camera.posematch.ui.screens.camera.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.aipose.camera.posematch.ui.theme.PoseAmber400
import kotlin.math.roundToInt

private val RingSize = 64.dp
private val RingStroke = 1.5.dp

@Composable
internal fun CameraFocusRing(
    point: Offset,
    modifier: Modifier = Modifier,
) {
    val half = with(LocalDensity.current) { RingSize.toPx() / 2f }
    Box(
        modifier = modifier
            .offset { IntOffset((point.x - half).roundToInt(), (point.y - half).roundToInt()) }
            .size(RingSize)
            .border(RingStroke, PoseAmber400, CircleShape),
    )
}
