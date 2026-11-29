package com.aipose.camera.posematch.poseengine

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.aipose.camera.posematch.ads.findComponentActivity
import kotlinx.coroutines.flow.StateFlow
import org.koin.compose.koinInject

@Stable
class PoseDetectionTrigger internal constructor(
    private val module: PoseDetectionModule,
    private val activity: Activity?,
) {
    val state: StateFlow<PoseDetectionState> = module.state

    fun prefetch() = module.prefetch()

    fun download() {
        val confirmed = module.state.value == PoseDetectionState.NeedsConfirmation &&
            activity != null &&
            module.confirm(activity)
        if (!confirmed) module.install()
    }
}

@Composable
fun rememberPoseDetection(): PoseDetectionTrigger {
    val module: PoseDetectionModule = koinInject()
    val context = LocalContext.current
    return remember(module, context) {
        PoseDetectionTrigger(module, context.findComponentActivity())
    }
}
