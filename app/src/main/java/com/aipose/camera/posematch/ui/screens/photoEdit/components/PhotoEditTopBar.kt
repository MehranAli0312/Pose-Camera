package com.aipose.camera.posematch.ui.screens.photoEdit.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size

import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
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
import com.aipose.camera.posematch.R
import com.aipose.camera.posematch.ui.common.PoseBackButton
import com.aipose.camera.posematch.ui.common.PoseScreenGutter
import com.aipose.camera.posematch.ui.common.bounceClick
import com.aipose.camera.posematch.ui.common.click
import com.aipose.camera.posematch.ui.theme.Violet
import com.aipose.camera.posematch.ui.theme.poseTextStyle

private val TopBarHeight = 52.dp
private val ActionSize = 40.dp
private val ActionGlyphSize = 22.dp
private val SaveHeight = 34.dp
private val SaveMinWidth = 72.dp
private val SaveShape = RoundedCornerShape(17.dp)
private val SaveProgressSize = 16.dp
private const val DISABLED_ACTION_ALPHA = 0.3f

@Composable
internal fun PhotoEditTopBar(
    isSaving: Boolean,
    canUndo: Boolean,
    canRedo: Boolean,
    onDiscard: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onReset: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = TopBarHeight)
            .padding(horizontal = PoseScreenGutter),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PoseBackButton(onClick = onDiscard)
        Spacer(modifier = Modifier.weight(1f))
        TopBarAction(
            iconRes = R.drawable.ic_edit_revert,
            contentDescription = stringResource(R.string.action_undo),
            isEnabled = canUndo,
            onClick = onUndo,
        )
        TopBarAction(
            iconRes = R.drawable.ic_edit_redo,
            contentDescription = stringResource(R.string.action_redo),
            isEnabled = canRedo,
            onClick = onRedo,
        )
        TopBarAction(
            iconRes = R.drawable.ic_edit_reset,
            contentDescription = stringResource(R.string.action_reset),
            isEnabled = canUndo || canRedo,
            onClick = onReset,
        )
        Spacer(modifier = Modifier.weight(1f))
        SaveButton(isSaving = isSaving, onClick = onSave)
    }
}

@Composable
private fun TopBarAction(
    iconRes: Int,
    contentDescription: String,
    isEnabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(ActionSize)
            .click(enabled = isEnabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            colorFilter = ColorFilter.tint(Color.White.copy(alpha = if (isEnabled) 1f else DISABLED_ACTION_ALPHA)),
            modifier = Modifier.size(ActionGlyphSize),
        )
    }
}

@Composable
private fun SaveButton(
    isSaving: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .widthIn(min = SaveMinWidth)
            .height(SaveHeight)
            .clip(SaveShape)
            .background(Violet)
            .bounceClick(enabled = !isSaving, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (isSaving) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.dp,
                modifier = Modifier.size(SaveProgressSize),
            )
        } else {
            Text(
                text = stringResource(R.string.action_save),
                style = poseTextStyle(14.sp, FontWeight.Bold, Color.White),
                maxLines = 1,
            )
        }
    }
}
