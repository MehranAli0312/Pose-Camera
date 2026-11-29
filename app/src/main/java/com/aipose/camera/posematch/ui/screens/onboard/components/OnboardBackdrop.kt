package com.aipose.camera.posematch.ui.screens.onboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.aipose.camera.posematch.ui.theme.studioBackgroundBrush

@Composable
internal fun OnboardBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(studioBackgroundBrush()),
        content = content,
    )
}
