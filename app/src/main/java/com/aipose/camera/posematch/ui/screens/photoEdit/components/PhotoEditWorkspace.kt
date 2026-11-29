package com.aipose.camera.posematch.ui.screens.photoEdit.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.aipose.camera.posematch.R
import com.aipose.camera.posematch.domain.models.PhotoCropRect
import com.aipose.camera.posematch.domain.models.PhotoSize
import com.aipose.camera.posematch.ui.screens.photoEdit.models.PhotoEditTab
import com.aipose.camera.posematch.ui.screens.photoEdit.models.PhotoEditUiState
import com.aipose.camera.posematch.util.bidiIsolate

private val CropImageInset = 20.dp
private val OverlayInset = 12.dp

@Composable
internal fun PhotoEditWorkspace(
    uiState: PhotoEditUiState,
    imagePath: String,
    onCompareChange: (Boolean) -> Unit,
    onCropRectChange: (PhotoCropRect) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isCropping = uiState.selectedTab == PhotoEditTab.Crop
    val frameSize = if (isCropping) uiState.rotatedSourceSize else uiState.outputSize
    PhotoEditPreview(
        imagePath = imagePath,
        colorFilter = uiState.previewGrade?.let { grade ->
            ColorFilter.colorMatrix(ColorMatrix(grade.values.toFloatArray()))
        },
        geometry = uiState.geometry,
        frameAspect = frameSize.aspect,
        onCompareChange = if (isCropping) null else onCompareChange,
        modifier = if (isCropping) modifier.padding(CropImageInset) else modifier,
    ) {
        if (isCropping) {
            CropFrameOverlay(
                cropRect = uiState.geometry.cropRect,
                lockedAspect = uiState.geometry.cropAspect,
                outputLabel = uiState.outputSize.outputLabel(),
                onCropRectChange = onCropRectChange,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            uiState.matchScore?.let { score ->
                EditMatchBadge(
                    score = score,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(OverlayInset),
                )
            }
            EditCompareButton(
                onCompareChange = onCompareChange,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(OverlayInset),
            )
        }
    }
}

@Composable
private fun PhotoSize.outputLabel(): String =
    if (isValid) stringResource(R.string.edit_output_size, width, height).bidiIsolate() else ""
