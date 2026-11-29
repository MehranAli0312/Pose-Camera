package com.aipose.camera.posematch.ui.screens.achievements.models

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import com.aipose.camera.posematch.ui.models.PoseBadgePalette

@Immutable
data class AchievementBadgeStyle(
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int,
    val palette: PoseBadgePalette,
    val glyphSize: Dp
)
