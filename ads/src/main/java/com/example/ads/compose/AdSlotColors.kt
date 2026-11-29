package com.example.ads.compose

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class AdSlotColors(
    val container: Color,
    val headline: Color,
    val body: Color,
    val placeholderBone: Color = body.copy(alpha = PLACEHOLDER_BONE_ALPHA),
    val nativeStroke: Color = headline.copy(alpha = NATIVE_STROKE_ALPHA),
)

val LocalAdSlotColors = staticCompositionLocalOf<AdSlotColors?> { null }

object AdSlotDefaults {
    val topSpacing: Dp = 8.dp

    val colors: AdSlotColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAdSlotColors.current ?: AdSlotColors(
            container = MaterialTheme.colorScheme.surface,
            headline = MaterialTheme.colorScheme.onSurface,
            body = MaterialTheme.colorScheme.onSurfaceVariant,
        )
}

private const val PLACEHOLDER_BONE_ALPHA = 0.25f
private const val NATIVE_STROKE_ALPHA = 0.85f
