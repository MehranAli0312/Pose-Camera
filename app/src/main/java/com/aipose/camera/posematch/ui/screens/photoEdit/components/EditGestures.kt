package com.aipose.camera.posematch.ui.screens.photoEdit.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput

@Composable
internal fun Modifier.onDoubleTapPassThrough(onDoubleTap: () -> Unit): Modifier {
    val currentOnDoubleTap by rememberUpdatedState(onDoubleTap)
    return pointerInput(Unit) {
        var lastTapMillis = 0L
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val up = waitForUpOrCancellation(PointerEventPass.Initial) ?: return@awaitEachGesture
            val isTap = (up.position - down.position).getDistance() < viewConfiguration.touchSlop
            if (!isTap) {
                lastTapMillis = 0L
            } else if (up.uptimeMillis - lastTapMillis < viewConfiguration.doubleTapTimeoutMillis) {
                lastTapMillis = 0L
                currentOnDoubleTap()
            } else {
                lastTapMillis = up.uptimeMillis
            }
        }
    }
}

@Composable
internal fun Modifier.holdToCompare(onCompareChange: ((Boolean) -> Unit)?): Modifier {
    if (onCompareChange == null) return this
    val currentOnCompareChange by rememberUpdatedState(onCompareChange)
    return pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            currentOnCompareChange(true)
            waitForUpOrCancellation()
            currentOnCompareChange(false)
        }
    }
}
