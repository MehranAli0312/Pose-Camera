package com.aipose.camera.posematch.data.pose

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.aipose.camera.posematch.domain.models.NormalizedPoint
import com.aipose.camera.posematch.domain.models.PoseJoint
import com.aipose.camera.posematch.poseengine.PoseDetectionModule

class PoseFrameAnalyzer(private val poseDetectionModule: PoseDetectionModule) : ImageAnalysis.Analyzer {

    @Volatile
    var onLandmarks: ((Map<PoseJoint, NormalizedPoint>) -> Unit)? = null

    private var lastAnalyzedTimestampNanos = Long.MIN_VALUE

    override fun analyze(image: ImageProxy) {
        val listener = onLandmarks
        val engine = poseDetectionModule.engine()
        val timestampNanos = image.imageInfo.timestamp
        if (listener == null || engine == null || isTooSoon(timestampNanos)) {
            image.close()
            return
        }
        lastAnalyzedTimestampNanos = timestampNanos
        engine.detectStream(image, listener)
    }

    private fun isTooSoon(timestampNanos: Long): Boolean =
        lastAnalyzedTimestampNanos != Long.MIN_VALUE &&
            timestampNanos - lastAnalyzedTimestampNanos in 0 until MIN_FRAME_INTERVAL_NANOS

    private companion object {
        const val MIN_FRAME_INTERVAL_NANOS = 100_000_000L
    }
}
