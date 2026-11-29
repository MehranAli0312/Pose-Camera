package com.aipose.camera.posematch.ui.screens.splash.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aipose.camera.posematch.R
import com.aipose.camera.posematch.ui.theme.PoseVioletLight
import com.aipose.camera.posematch.ui.theme.poseTextStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun SplashBrandTitle(modifier: Modifier = Modifier) {
    val alpha = remember { Animatable(0f) }
    val offset = remember { Animatable(TITLE_START_OFFSET) }
    LaunchedEffect(Unit) {
        delay(TITLE_DELAY_MILLIS)
        launch { alpha.animateTo(1f, tween(TITLE_ENTER_MILLIS, easing = FastOutSlowInEasing)) }
        offset.animateTo(0f, tween(TITLE_ENTER_MILLIS, easing = FastOutSlowInEasing))
    }
    val titleStyle = poseTextStyle(TitleSize, FontWeight.Bold, Color.White)
    Text(
        text = buildAnnotatedString {
            append(stringResource(R.string.home_title_pose))
            withStyle(titleStyle.toSpanStyle().copy(color = PoseVioletLight)) {
                append(stringResource(R.string.home_title_ai))
            }
        },
        style = titleStyle,
        modifier = modifier.graphicsLayer {
            this.alpha = alpha.value
            translationY = offset.value * density
        },
    )
}

private val TitleSize = 30.sp
private const val TITLE_START_OFFSET = 16f
private const val TITLE_DELAY_MILLIS = 250L
private const val TITLE_ENTER_MILLIS = 500
