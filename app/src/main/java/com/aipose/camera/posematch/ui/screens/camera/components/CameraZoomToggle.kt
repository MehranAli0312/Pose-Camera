package com.aipose.camera.posematch.ui.screens.camera.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aipose.camera.posematch.R
import com.aipose.camera.posematch.ui.common.click
import com.aipose.camera.posematch.ui.screens.camera.models.CameraZoom
import com.aipose.camera.posematch.ui.theme.PoseAmber400
import com.aipose.camera.posematch.ui.theme.poseTextStyle
import com.aipose.camera.posematch.util.bidiIsolate

private val ToggleShape = RoundedCornerShape(20.dp)
private val OptionSize = 30.dp
private const val SELECTED_FILL_ALPHA = 0.18f

@Composable
internal fun CameraZoomToggle(
    selected: CameraZoom,
    onSelect: (CameraZoom) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .cameraGlass(shape = ToggleShape)
            .padding(3.dp),
    ) {
        CameraZoom.entries.forEach { zoom ->
            val isSelected = zoom == selected
            val description = stringResource(R.string.camera_zoom, zoom.label)
            Box(
                modifier = Modifier
                    .size(OptionSize)
                    .clip(CircleShape)
                    .background(if (isSelected) Color.White.copy(alpha = SELECTED_FILL_ALPHA) else Color.Transparent)
                    .click(onClick = { onSelect(zoom) })
                    .semantics {
                        contentDescription = description
                        this.selected = isSelected
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.camera_zoom_short, zoom.label).bidiIsolate(),
                    style = poseTextStyle(
                        11.sp,
                        FontWeight.Bold,
                        if (isSelected) PoseAmber400 else Color.White,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}
