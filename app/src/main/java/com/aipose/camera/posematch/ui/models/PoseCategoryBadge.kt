package com.aipose.camera.posematch.ui.models

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.aipose.camera.posematch.R

@Immutable
data class PoseCategoryBadge(
    @DrawableRes val iconRes: Int,
    val palette: PoseBadgePalette
)

private val categoryBadges = mapOf(
    PoseCategories.VIRAL to PoseCategoryBadge(R.drawable.ic_pose_trending, PoseBadgePalette.Rose),
    PoseCategories.COUPLE to PoseCategoryBadge(R.drawable.ic_pose_couple, PoseBadgePalette.Pink),
    PoseCategories.SUNSET to PoseCategoryBadge(R.drawable.ic_pose_sun, PoseBadgePalette.Amber),
    PoseCategories.DARK to PoseCategoryBadge(R.drawable.ic_pose_moon, PoseBadgePalette.Indigo),
    PoseCategories.MIRROR to PoseCategoryBadge(R.drawable.ic_pose_mirror, PoseBadgePalette.Sky),
    PoseCategories.BEACH to PoseCategoryBadge(R.drawable.ic_pose_beach, PoseBadgePalette.Cyan),
    PoseCategories.CAFE to PoseCategoryBadge(R.drawable.ic_pose_cafe, PoseBadgePalette.Orange),
    PoseCategories.FAMILY to PoseCategoryBadge(R.drawable.ic_pose_family, PoseBadgePalette.Violet),
    PoseCategories.NATURE to PoseCategoryBadge(R.drawable.ic_pose_leaf, PoseBadgePalette.Emerald),
    PoseCategories.WATERFALL to PoseCategoryBadge(R.drawable.ic_pose_waterfall, PoseBadgePalette.Blue),
)

private val fallbackBadge =
    PoseCategoryBadge(R.drawable.ic_pose_explore, PoseBadgePalette.Violet)

fun badgeForCategory(category: String): PoseCategoryBadge =
    categoryBadges[category] ?: fallbackBadge
