package com.aipose.camera.posematch.data.pose

import android.graphics.Bitmap
import androidx.camera.core.ImageProxy
import com.aipose.camera.posematch.domain.models.NormalizedPoint
import com.aipose.camera.posematch.domain.models.PoseJoint

interface PoseLandmarkEngine {

    suspend fun detect(bitmap: Bitmap): Map<PoseJoint, NormalizedPoint>

    fun detectStream(imageProxy: ImageProxy, onDetected: (Map<PoseJoint, NormalizedPoint>) -> Unit)
}
