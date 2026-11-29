package com.aipose.camera.posematch.ui.screens.photoEdit.models

import com.aipose.camera.posematch.domain.models.PhotoAdjustments
import com.aipose.camera.posematch.domain.models.PhotoFilterId
import com.aipose.camera.posematch.domain.models.PhotoGeometry

data class PhotoEditSnapshot(
    val selectedFilter: PhotoFilterId,
    val filterIntensity: Float,
    val adjustments: PhotoAdjustments,
    val geometry: PhotoGeometry
)
