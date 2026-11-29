package com.aipose.camera.posematch.ui.screens.photoEdit.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aipose.camera.posematch.ui.common.click
import com.aipose.camera.posematch.ui.screens.photoEdit.models.AdjustTool
import com.aipose.camera.posematch.ui.theme.LocalAppPalette
import com.aipose.camera.posematch.ui.theme.PoseTextLavender
import com.aipose.camera.posematch.ui.theme.PoseVioletLight
import com.aipose.camera.posematch.ui.theme.Violet
import com.aipose.camera.posematch.ui.theme.poseTextStyle

private val ItemWidth = 68.dp
private val IconSlotSize = 32.dp
private val GlyphSize = 24.dp
private val TouchedDotSize = 5.dp
private val ActiveDotSize = 4.dp

@Composable
internal fun AdjustToolRail(
    activeTool: AdjustTool,
    isToolTouched: (AdjustTool) -> Boolean,
    onToolSelected: (AdjustTool) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp),
    ) {
        AdjustTool.entries.forEach { tool ->
            AdjustToolItem(
                tool = tool,
                isActive = tool == activeTool,
                isTouched = isToolTouched(tool),
                onClick = { onToolSelected(tool) },
            )
        }
    }
}

@Composable
private fun AdjustToolItem(
    tool: AdjustTool,
    isActive: Boolean,
    isTouched: Boolean,
    onClick: () -> Unit,
) {
    val label = stringResource(tool.labelRes)
    Column(
        modifier = Modifier
            .width(ItemWidth)
            .click(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.size(IconSlotSize),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(tool.iconRes),
                contentDescription = label,
                colorFilter = ColorFilter.tint(if (isActive) PoseVioletLight else PoseTextLavender),
                modifier = Modifier.size(GlyphSize),
            )
            if (isTouched) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(TouchedDotSize)
                        .clip(CircleShape)
                        .background(Violet),
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = poseTextStyle(
                10.5.sp,
                if (isActive) FontWeight.Bold else FontWeight.Normal,
                if (isActive) Color.White else LocalAppPalette.current.textMuted,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .size(ActiveDotSize)
                .clip(CircleShape)
                .background(if (isActive) PoseVioletLight else Color.Transparent),
        )
    }
}
