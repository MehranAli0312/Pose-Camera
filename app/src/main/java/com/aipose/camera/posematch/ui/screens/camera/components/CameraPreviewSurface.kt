package com.aipose.camera.posematch.ui.screens.camera.components

import android.view.Surface
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.aipose.camera.posematch.ui.screens.camera.models.CameraFacing
import com.aipose.camera.posematch.ui.screens.camera.models.CameraZoom
import com.aipose.camera.posematch.ui.screens.camera.models.FlashMode
import java.io.File
import java.util.concurrent.Executors

@Composable
internal fun CameraPreviewSurface(
    facing: CameraFacing,
    flashMode: FlashMode,
    zoom: CameraZoom,
    focusPoint: Offset?,
    frameAnalyzer: ImageAnalysis.Analyzer,
    captureTarget: String?,
    onCaptured: (String) -> Unit,
    onCaptureFailed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }
    val imageCapture = remember { ImageCapture.Builder().build() }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    val currentOnCaptured by rememberUpdatedState(onCaptured)
    val currentOnCaptureFailed by rememberUpdatedState(onCaptureFailed)

    LaunchedEffect(facing) {
        runCatching {
            val provider = ProcessCameraProvider.awaitInstance(context)
            cameraProvider = provider
            val rotation = previewView.display?.rotation ?: Surface.ROTATION_0
            val preview = Preview.Builder()
                .setTargetRotation(rotation)
                .build()
                .also { it.surfaceProvider = previewView.surfaceProvider }
            imageCapture.targetRotation = rotation
            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also { it.setAnalyzer(cameraExecutor, frameAnalyzer) }
            provider.unbindAll()
            camera = provider.bindToLifecycle(
                lifecycleOwner,
                if (facing == CameraFacing.Back) {
                    CameraSelector.DEFAULT_BACK_CAMERA
                } else {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                },
                preview,
                imageCapture,
                analysis,
            )
        }
    }

    LaunchedEffect(camera, zoom) {
        camera?.cameraControl?.setZoomRatio(zoom.ratio)
    }

    LaunchedEffect(camera, focusPoint) {
        val point = focusPoint ?: return@LaunchedEffect
        val meteringPoint = previewView.meteringPointFactory.createPoint(point.x, point.y)
        camera?.cameraControl?.startFocusAndMetering(FocusMeteringAction.Builder(meteringPoint).build())
    }

    LaunchedEffect(captureTarget) {
        val target = captureTarget ?: return@LaunchedEffect
        imageCapture.flashMode = when (flashMode) {
            FlashMode.On -> ImageCapture.FLASH_MODE_ON
            FlashMode.Auto -> ImageCapture.FLASH_MODE_AUTO
            FlashMode.Off -> ImageCapture.FLASH_MODE_OFF
        }
        val options = ImageCapture.OutputFileOptions.Builder(File(target)).build()
        imageCapture.takePicture(
            options,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    currentOnCaptured(target)
                }

                override fun onError(exception: ImageCaptureException) {
                    currentOnCaptureFailed()
                }
            },
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { cameraProvider?.unbindAll() }
            cameraExecutor.shutdown()
        }
    }

    AndroidView(
        factory = {
            previewView.scaleType = PreviewView.ScaleType.FILL_CENTER
            previewView.implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            previewView
        },
        modifier = modifier,
    )
}
