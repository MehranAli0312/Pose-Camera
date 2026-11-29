package com.aipose.camera.posematch.ui.screens.photoEdit.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aipose.camera.posematch.R
import com.aipose.camera.posematch.ui.common.PoseGradientSlider
import com.aipose.camera.posematch.ui.screens.photoEdit.models.AdjustTool
import com.aipose.camera.posematch.ui.theme.PoseIndigo400
import com.aipose.camera.posematch.ui.theme.PoseVioletBright
import com.aipose.camera.posematch.ui.theme.PoseVioletLight
import com.aipose.camera.posematch.util.bidiIsolate
import java.util.Locale
import kotlin.math.roundToInt

private const val ADJUST_MINIMUM = -1f
private const val ADJUST_MAXIMUM = 1f
private const val DISPLAY_FACTOR = 100
private const val SIGNED_VALUE_FORMAT = "%+d"
private val AdjustSliderColors = listOf(PoseIndigo400, PoseVioletBright)

@Composable
internal fun AdjustPanel(
    activeTool: AdjustTool,
    value: Float,
    isToolTouched: (AdjustTool) -> Boolean,
    onToolSelected: (AdjustTool) -> Unit,
    onValueChange: (Float) -> Unit,
    onResetTool: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        EditValueSlider(
            label = stringResource(activeTool.labelRes),
            value = stringResource(R.string.edit_signed_value, value.displayValue().bidiIsolate()),
            valueColor = PoseVioletLight,
        ) {
            PoseGradientSlider(
                value = value,
                onValueChange = onValueChange,
                valueRange = ADJUST_MINIMUM..ADJUST_MAXIMUM,
                isCentered = true,
                activeColors = AdjustSliderColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .onDoubleTapPassThrough(onResetTool),
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        AdjustToolRail(
            activeTool = activeTool,
            isToolTouched = isToolTouched,
            onToolSelected = onToolSelected,
        )
    }
}

private fun Float.displayValue(): String {
    val scaled = (this * DISPLAY_FACTOR).roundToInt()
    return if (scaled == 0) scaled.toString() else SIGNED_VALUE_FORMAT.format(Locale.getDefault(), scaled)
}
