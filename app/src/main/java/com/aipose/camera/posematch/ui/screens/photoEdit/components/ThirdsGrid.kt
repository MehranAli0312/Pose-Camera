package com.aipose.camera.posematch.ui.screens.photoEdit.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

private const val THIRD = 1f / 3f
private const val TWO_THIRDS = 2f / 3f

internal fun DrawScope.drawThirdsGrid(bounds: Rect, color: Color, strokeWidth: Float) {
    listOf(THIRD, TWO_THIRDS).forEach { fraction ->
        val x = bounds.left + bounds.width * fraction
        val y = bounds.top + bounds.height * fraction
        drawLine(color, Offset(x, bounds.top), Offset(x, bounds.bottom), strokeWidth)
        drawLine(color, Offset(bounds.left, y), Offset(bounds.right, y), strokeWidth)
    }
}
