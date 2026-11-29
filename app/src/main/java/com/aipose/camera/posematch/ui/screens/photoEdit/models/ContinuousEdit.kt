package com.aipose.camera.posematch.ui.screens.photoEdit.models

sealed interface ContinuousEdit {
    data object FilterIntensity : ContinuousEdit
    data class Adjust(val tool: AdjustTool) : ContinuousEdit
    data object CropFrame : ContinuousEdit
    data object Straighten : ContinuousEdit
}
