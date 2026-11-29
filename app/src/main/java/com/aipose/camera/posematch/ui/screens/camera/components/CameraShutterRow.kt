package com.aipose.camera.posematch.ui.screens.camera.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aipose.camera.posematch.R
import com.aipose.camera.posematch.ui.common.PoseImage
import com.aipose.camera.posematch.ui.common.bounceClick

private val SideButtonSize = 46.dp
private val ThumbShape = RoundedCornerShape(12.dp)
private val SideGlyphSize = 22.dp
private const val SIDE_FILL_ALPHA = 0.14f
private const val THUMB_BORDER_ALPHA = 0.6f

@Composable
internal fun CameraShutterRow(
    latestCaptureImagePath: String?,
    onShutter: () -> Unit,
    onOpenCollections: () -> Unit,
    onFlipCamera: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LatestCaptureButton(
            imagePath = latestCaptureImagePath,
            onClick = onOpenCollections,
        )
        CameraShutterButton(onClick = onShutter)
        Box(
            modifier = Modifier
                .size(SideButtonSize)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = SIDE_FILL_ALPHA))
                .bounceClick(onClick = onFlipCamera),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_camera_flip),
                contentDescription = stringResource(R.string.camera_switch),
                colorFilter = ColorFilter.tint(Color.White),
                modifier = Modifier.size(SideGlyphSize),
            )
        }
    }
}

@Composable
private fun LatestCaptureButton(
    imagePath: String?,
    onClick: () -> Unit,
) {
    val description = stringResource(R.string.camera_last_photo)
    Box(
        modifier = Modifier
            .size(SideButtonSize)
            .clip(ThumbShape)
            .background(Color.White.copy(alpha = SIDE_FILL_ALPHA))
            .border(1.5.dp, Color.White.copy(alpha = THUMB_BORDER_ALPHA), ThumbShape)
            .bounceClick(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (imagePath != null) {
            PoseImage(
                imagePath = imagePath,
                contentDescription = description,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Image(
                painter = painterResource(R.drawable.ic_pose_nav_collections),
                contentDescription = description,
                colorFilter = ColorFilter.tint(Color.White),
                modifier = Modifier.size(SideGlyphSize),
            )
        }
    }
}
