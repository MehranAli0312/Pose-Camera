package com.aipose.camera.posematch.ui.screens.photoEdit.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aipose.camera.posematch.R
import com.aipose.camera.posematch.domain.models.ColorGrade
import com.aipose.camera.posematch.domain.models.PhotoFilterId
import com.aipose.camera.posematch.ui.common.PoseGradientSlider
import com.aipose.camera.posematch.util.bidiIsolate
import kotlin.math.roundToInt

private const val PERCENT_FACTOR = 100

@Composable
internal fun FiltersPanel(
    imagePath: String,
    filterGrades: Map<PhotoFilterId, ColorGrade?>,
    selectedFilter: PhotoFilterId,
    intensity: Float,
    onFilterSelected: (PhotoFilterId) -> Unit,
    onIntensityChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (selectedFilter != PhotoFilterId.Original) {
            EditValueSlider(
                label = stringResource(R.string.edit_intensity),
                value = stringResource(R.string.score_percent, (intensity * PERCENT_FACTOR).roundToInt()).bidiIsolate(),
                valueColor = Color.White,
            ) {
                PoseGradientSlider(
                    value = intensity,
                    onValueChange = onIntensityChange,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
        PhotoFilterStrip(
            imagePath = imagePath,
            filterGrades = filterGrades,
            selectedFilter = selectedFilter,
            onFilterSelected = onFilterSelected,
        )
    }
}
