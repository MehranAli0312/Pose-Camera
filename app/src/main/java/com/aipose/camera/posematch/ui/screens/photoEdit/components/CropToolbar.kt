package com.aipose.camera.posematch.ui.screens.photoEdit.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aipose.camera.posematch.ui.common.click
import com.aipose.camera.posematch.ui.screens.photoEdit.models.CropAspect
import com.aipose.camera.posematch.ui.screens.photoEdit.models.CropTransform
import com.aipose.camera.posematch.ui.theme.LocalAppPalette
import com.aipose.camera.posematch.ui.theme.PoseTextBright
import com.aipose.camera.posematch.ui.theme.Violet
import com.aipose.camera.posematch.ui.theme.poseTextStyle

private val ChipHeight = 32.dp
private val ChipShape = RoundedCornerShape(16.dp)
private val TransformSize = 40.dp
private val TransformGlyphSize = 22.dp
private val DividerWidth = 1.dp
private val DividerHeight = 24.dp
private const val DIVIDER_ALPHA = 0.15f

@Composable
internal fun CropToolbar(
    selectedAspect: CropAspect,
    onAspectSelected: (CropAspect) -> Unit,
    onTransform: (CropTransform) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CropAspect.entries.forEach { aspect ->
            CropAspectChip(
                label = stringResource(aspect.labelRes),
                isSelected = aspect == selectedAspect,
                onClick = { onAspectSelected(aspect) },
            )
        }
        Box(
            modifier = Modifier
                .padding(horizontal = 6.dp)
                .width(DividerWidth)
                .height(DividerHeight)
                .background(Color.White.copy(alpha = DIVIDER_ALPHA)),
        )
        CropTransform.entries.forEach { transform ->
            CropTransformAction(
                transform = transform,
                onClick = { onTransform(transform) },
            )
        }
    }
}

@Composable
private fun CropAspectChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .height(ChipHeight)
            .clip(ChipShape)
            .background(if (isSelected) Violet else Color.Transparent)
            .click(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = poseTextStyle(
                12.sp,
                FontWeight.Bold,
                if (isSelected) Color.White else LocalAppPalette.current.textMuted,
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun CropTransformAction(
    transform: CropTransform,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(TransformSize)
            .click(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(transform.iconRes),
            contentDescription = stringResource(transform.labelRes),
            colorFilter = ColorFilter.tint(PoseTextBright),
            modifier = Modifier.size(TransformGlyphSize),
        )
    }
}
