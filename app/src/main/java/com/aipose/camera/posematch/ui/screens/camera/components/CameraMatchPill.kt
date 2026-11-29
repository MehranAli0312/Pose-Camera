package com.aipose.camera.posematch.ui.screens.camera.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aipose.camera.posematch.R
import com.aipose.camera.posematch.ui.screens.camera.models.MatchFeedback
import com.aipose.camera.posematch.ui.theme.poseTextStyle
import com.aipose.camera.posematch.util.bidiIsolate

private val PillShape = RoundedCornerShape(18.dp)
private val PillMaxWidth = 280.dp
private val RingSize = 16.dp
private val RingStroke = 2.5.dp
private const val TRACK_ALPHA = 0.2f
private const val FULL_SWEEP = 360f
private const val SWEEP_START = -90f
private const val PERCENT_SPAN = 100f
private const val RING_ANIMATION_MILLIS = 220

@Composable
internal fun CameraMatchPill(
    score: Int,
    feedback: MatchFeedback,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .widthIn(max = PillMaxWidth)
            .cameraGlass(shape = PillShape, scrimAlpha = CAMERA_CARD_SCRIM_ALPHA)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ScoreRing(score = score, color = feedback.ringColor)
        Text(
            text = stringResource(R.string.score_percent, score).bidiIsolate(),
            style = poseTextStyle(13.sp, FontWeight.Bold, feedback.ringColor),
            maxLines = 1,
        )
        Text(
            text = stringResource(feedback.hintRes),
            style = poseTextStyle(12.sp, FontWeight.Medium, Color.White),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ScoreRing(
    score: Int,
    color: Color,
) {
    val progress by animateFloatAsState(
        targetValue = (score / PERCENT_SPAN).coerceIn(0f, 1f),
        animationSpec = tween(RING_ANIMATION_MILLIS),
        label = "matchRing",
    )
    Box(modifier = Modifier.size(RingSize)) {
        Canvas(modifier = Modifier.size(RingSize)) {
            val stroke = RingStroke.toPx()
            val inset = stroke / 2f
            val diameter = size.minDimension - stroke
            drawArc(
                color = Color.White.copy(alpha = TRACK_ALPHA),
                startAngle = 0f,
                sweepAngle = FULL_SWEEP,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(diameter, diameter),
                style = Stroke(width = stroke),
            )
            drawArc(
                color = color,
                startAngle = SWEEP_START,
                sweepAngle = FULL_SWEEP * progress,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(diameter, diameter),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
    }
}
