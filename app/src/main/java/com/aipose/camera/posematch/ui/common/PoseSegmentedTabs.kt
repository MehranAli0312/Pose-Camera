package com.aipose.camera.posematch.ui.common

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aipose.camera.posematch.ui.theme.LocalAppPalette
import com.aipose.camera.posematch.ui.theme.poseTextStyle

private val DefaultTrackHeight = 44.dp
private val DefaultLabelSize = 12.5.sp
private val PillInset = 4.dp

private const val PILL_ANIMATION_MS = 220

@Composable
fun PoseSegmentedTabs(
    labels: List<String>,
    selectedIndex: Int,
    pillBrush: Brush,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = DefaultTrackHeight,
    labelSize: TextUnit = DefaultLabelSize,
) {
    val mutedColor = LocalAppPalette.current.textMuted
    val trackShape = RoundedCornerShape(height / 2)
    val pillShape = RoundedCornerShape((height - PillInset * 2) / 2)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .poseRaisedSurface(trackShape),
    ) {
        val segmentWidth = (maxWidth - PillInset * 2) / labels.size.coerceAtLeast(1)
        val pillOffset by animateFloatAsState(
            targetValue = selectedIndex.toFloat(),
            animationSpec = tween(PILL_ANIMATION_MS),
            label = "segmentedTabPill",
        )
        Box(
            modifier = Modifier
                .padding(PillInset)
                .offset(x = segmentWidth * pillOffset)
                .width(segmentWidth)
                .fillMaxSize()
                .clip(pillShape)
                .background(pillBrush),
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = PillInset),
        ) {
            labels.forEachIndexed { index, label ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .click { onSelect(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = poseTextStyle(
                            labelSize,
                            FontWeight.Bold,
                            if (index == selectedIndex) Color.White else mutedColor,
                        ),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

