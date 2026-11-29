package com.aipose.camera.posematch.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aipose.camera.posematch.ui.models.PoseBadgePalette
import com.aipose.camera.posematch.ui.theme.LocalAppPalette
import com.aipose.camera.posematch.ui.theme.PoseRaisedTop

private val BorderWidth = 1.dp
private const val RAISED_SURFACE_BORDER_ALPHA = 0.09f
private const val ELEVATED_BORDER_ALPHA = 0.1f

fun Modifier.poseRaisedSurface(
    shape: Shape,
    borderAlpha: Float = RAISED_SURFACE_BORDER_ALPHA,
): Modifier = this
    .clip(shape)
    .background(PoseRaisedTop)
    .border(BorderWidth, Color.White.copy(alpha = borderAlpha), shape)

fun Modifier.poseElevatedSurface(
    cornerRadius: Dp,
    borderAlpha: Float = ELEVATED_BORDER_ALPHA,
): Modifier = poseRaisedSurface(RoundedCornerShape(cornerRadius), borderAlpha)

@Composable
fun Modifier.poseCard(shape: Shape): Modifier {
    val palette = LocalAppPalette.current
    return this
        .clip(shape)
        .background(palette.card)
        .border(BorderWidth, palette.cardBorder, shape)
}

fun Modifier.poseRaisedCard(
    cornerRadius: Dp,
    brush: Brush,
    borderColor: Color,
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .clip(shape)
        .background(brush)
        .border(BorderWidth, borderColor, shape)
}

fun Modifier.poseSolidPill(
    palette: PoseBadgePalette,
    cornerRadius: Dp,
): Modifier = this
    .clip(RoundedCornerShape(cornerRadius))
    .background(palette.mid)
