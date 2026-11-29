package com.aipose.camera.posematch.ui.screens.camera.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

internal const val CAMERA_GLASS_SCRIM_ALPHA = 0.45f
internal const val CAMERA_CARD_SCRIM_ALPHA = 0.5f
internal const val CAMERA_GLASS_BORDER_ALPHA = 0.2f

internal fun Modifier.cameraGlass(
    shape: Shape,
    scrimAlpha: Float = CAMERA_GLASS_SCRIM_ALPHA,
    borderColor: Color = Color.White.copy(alpha = CAMERA_GLASS_BORDER_ALPHA),
): Modifier = this
    .clip(shape)
    .background(Color.Black.copy(alpha = scrimAlpha))
    .border(1.dp, borderColor, shape)
