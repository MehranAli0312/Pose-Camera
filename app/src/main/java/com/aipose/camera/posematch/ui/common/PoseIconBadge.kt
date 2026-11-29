package com.aipose.camera.posematch.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.aipose.camera.posematch.ui.models.PoseBadgePalette

private const val CORNER_RATIO = 0.3214f

@Composable
fun PoseIconBadge(
    @DrawableRes iconRes: Int,
    palette: PoseBadgePalette,
    size: Dp,
    modifier: Modifier = Modifier,
    glyphSize: Dp = size,
    contentDescription: String? = null,
) {
    SolidIconShape(
        iconRes = iconRes,
        palette = palette,
        size = size,
        shape = RoundedCornerShape(size * CORNER_RATIO),
        glyphSize = glyphSize,
        contentDescription = contentDescription,
        modifier = modifier,
    )
}

@Composable
fun PoseIconCircle(
    @DrawableRes iconRes: Int,
    palette: PoseBadgePalette,
    size: Dp,
    modifier: Modifier = Modifier,
    glyphSize: Dp = size,
    contentDescription: String? = null,
) {
    SolidIconShape(
        iconRes = iconRes,
        palette = palette,
        size = size,
        shape = CircleShape,
        glyphSize = glyphSize,
        contentDescription = contentDescription,
        modifier = modifier,
    )
}

@Composable
private fun SolidIconShape(
    @DrawableRes iconRes: Int,
    palette: PoseBadgePalette,
    size: Dp,
    shape: Shape,
    glyphSize: Dp,
    contentDescription: String?,
    modifier: Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(palette.mid),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            modifier = if (glyphSize == size) Modifier.fillMaxSize() else Modifier.size(glyphSize),
        )
    }
}
