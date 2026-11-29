package com.aipose.camera.posematch.ui.screens.camera.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.aipose.camera.posematch.R
import com.aipose.camera.posematch.ui.common.click
import com.aipose.camera.posematch.ui.theme.PoseVioletPale
import com.aipose.camera.posematch.ui.theme.poseTextStyle

private val MenuShape = RoundedCornerShape(14.dp)
private val MenuMinWidth = 140.dp
private val MenuGlyphSize = 18.dp

@Composable
internal fun CameraMoreMenu(
    isGridVisible: Boolean,
    onToggleGrid: () -> Unit,
    onDismiss: () -> Unit,
) {
    val offsetY = with(LocalDensity.current) { CameraTopBarButtonSize.roundToPx() }
    val tint = if (isGridVisible) PoseVioletPale else Color.White
    Popup(
        alignment = Alignment.TopEnd,
        offset = IntOffset(0, offsetY),
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
    ) {
        Row(
            modifier = Modifier
                .widthIn(min = MenuMinWidth)
                .cameraGlass(shape = MenuShape, scrimAlpha = CAMERA_CARD_SCRIM_ALPHA)
                .click(onClick = onToggleGrid)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.ic_camera_grid),
                contentDescription = null,
                colorFilter = ColorFilter.tint(tint),
                modifier = Modifier.size(MenuGlyphSize),
            )
            Text(
                text = stringResource(R.string.camera_grid),
                style = poseTextStyle(13.sp, FontWeight.SemiBold, tint),
                maxLines = 1,
            )
        }
    }
}
