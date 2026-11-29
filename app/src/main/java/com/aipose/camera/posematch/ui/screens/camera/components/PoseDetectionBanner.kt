package com.aipose.camera.posematch.ui.screens.camera.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aipose.camera.posematch.R
import com.aipose.camera.posematch.poseengine.PoseDetectionState
import com.aipose.camera.posematch.ui.common.AppButton
import com.aipose.camera.posematch.ui.theme.PoseTextLavender
import com.aipose.camera.posematch.ui.theme.PoseVioletLight
import com.aipose.camera.posematch.ui.theme.poseTextStyle

private val BannerShape = RoundedCornerShape(18.dp)
private val BannerMaxWidth = 320.dp
private val ProgressHeight = 4.dp
private val ProgressShape = RoundedCornerShape(2.dp)
private const val PERCENT_SPAN = 100f
private const val TRACK_ALPHA = 0.2f

@Composable
internal fun PoseDetectionBanner(
    state: PoseDetectionState,
    onDownload: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state == PoseDetectionState.Ready) return
    Column(
        modifier = modifier
            .widthIn(max = BannerMaxWidth)
            .cameraGlass(shape = BannerShape, scrimAlpha = CAMERA_CARD_SCRIM_ALPHA)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = stringResource(R.string.pose_ai_title),
            style = poseTextStyle(13.sp, FontWeight.Bold, Color.White),
            textAlign = TextAlign.Center,
        )
        Text(
            text = state.message(),
            style = poseTextStyle(12.sp, FontWeight.Medium, PoseTextLavender),
            textAlign = TextAlign.Center,
        )
        when (state) {
            is PoseDetectionState.Downloading -> PoseDetectionProgress(progress = state.progressPercent / PERCENT_SPAN)
            PoseDetectionState.Starting,
            PoseDetectionState.Installing,
                -> PoseDetectionProgress(progress = null)
            PoseDetectionState.Missing,
            PoseDetectionState.NeedsConfirmation,
            is PoseDetectionState.Failed,
                -> AppButton(
                    text = stringResource(
                        if (state is PoseDetectionState.Failed) R.string.pose_ai_retry else R.string.pose_ai_download,
                    ),
                    onClick = onDownload,
                    horizontalPadding = 20.dp,
                    verticalPadding = 8.dp,
                    textStyle = poseTextStyle(13.sp, FontWeight.Bold, Color.White),
                )
            PoseDetectionState.Ready -> Unit
        }
        if (state != PoseDetectionState.Missing && state != PoseDetectionState.NeedsConfirmation) {
            Text(
                text = stringResource(R.string.pose_ai_keep_shooting),
                style = poseTextStyle(11.sp, FontWeight.Normal, PoseTextLavender),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun PoseDetectionProgress(progress: Float?) {
    val modifier = Modifier
        .fillMaxWidth()
        .height(ProgressHeight)
        .clip(ProgressShape)
    val trackColor = Color.White.copy(alpha = TRACK_ALPHA)
    if (progress == null) {
        LinearProgressIndicator(modifier = modifier, color = PoseVioletLight, trackColor = trackColor)
    } else {
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = modifier,
            color = PoseVioletLight,
            trackColor = trackColor,
        )
    }
}

@Composable
private fun PoseDetectionState.message(): String = when (this) {
    PoseDetectionState.Missing,
    PoseDetectionState.NeedsConfirmation,
    PoseDetectionState.Ready,
        -> stringResource(R.string.pose_ai_needs_download)
    PoseDetectionState.Starting -> stringResource(R.string.pose_ai_starting)
    is PoseDetectionState.Downloading -> stringResource(R.string.pose_ai_downloading, progressPercent)
    PoseDetectionState.Installing -> stringResource(R.string.pose_ai_installing)
    is PoseDetectionState.Failed -> stringResource(
        if (isNetworkError) R.string.pose_ai_offline else R.string.pose_ai_failed,
    )
}
