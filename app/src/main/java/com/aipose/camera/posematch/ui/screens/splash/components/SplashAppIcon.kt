package com.aipose.camera.posematch.ui.screens.splash.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aipose.camera.posematch.R
import com.aipose.camera.posematch.ui.theme.PoseVioletLight
import kotlinx.coroutines.launch

@Composable
internal fun SplashAppIcon(modifier: Modifier = Modifier) {
    val scale = remember { Animatable(INITIAL_SCALE) }
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        launch { alpha.animateTo(1f, tween(ENTER_FADE_MILLIS, easing = FastOutSlowInEasing)) }
        scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }
    val breathing = rememberInfiniteTransition(label = BREATHING_LABEL)
    val glowScale by breathing.animateFloat(
        initialValue = GLOW_MIN_SCALE,
        targetValue = GLOW_MAX_SCALE,
        animationSpec = infiniteRepeatable(
            animation = tween(GLOW_PULSE_MILLIS, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = GLOW_LABEL,
    )

    Box(
        modifier = modifier
            .size(IconSize)
            .graphicsLayer {
                this.alpha = alpha.value
                scaleX = scale.value
                scaleY = scale.value
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(IconSize)
                .graphicsLayer {
                    scaleX = glowScale * GLOW_SPREAD
                    scaleY = glowScale * GLOW_SPREAD
                }
                .background(
                    Brush.radialGradient(
                        colors = listOf(IconGlowWarm, PoseVioletLight.copy(alpha = GLOW_VIOLET_ALPHA), Color.Transparent),
                    ),
                ),
        )
        Image(
            painter = painterResource(R.mipmap.ic_launcher_foreground),
            contentDescription = stringResource(R.string.app_name),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(IconSize)
                .shadow(elevation = IconElevation, shape = IconShape, ambientColor = IconGlowWarm, spotColor = IconGlowWarm)
                .clip(IconShape)
                .border(IconBorderWidth, IconBorder, IconShape),
        )
    }
}

private val IconSize = 148.dp
private const val GLOW_SPREAD = 1.8f
private val IconElevation = 24.dp
private val IconBorderWidth = 1.dp
private val IconShape = RoundedCornerShape(36.dp)
private val IconGlowWarm = Color(0x66FEA67E)
private val IconBorder = Color(0x33FFFFFF)
private const val GLOW_VIOLET_ALPHA = 0.18f
private const val INITIAL_SCALE = 0.6f
private const val GLOW_MIN_SCALE = 0.9f
private const val GLOW_MAX_SCALE = 1.08f
private const val ENTER_FADE_MILLIS = 450
private const val GLOW_PULSE_MILLIS = 1_400
private const val BREATHING_LABEL = "splashIconBreathing"
private const val GLOW_LABEL = "splashIconGlow"
