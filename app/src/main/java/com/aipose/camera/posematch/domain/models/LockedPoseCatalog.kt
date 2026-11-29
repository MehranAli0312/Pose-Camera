package com.aipose.camera.posematch.domain.models

import com.aipose.camera.posematch.ui.models.PoseCategories

object LockedPoseCatalog {

    private val defaultLockedIndexesByCategory: Map<String, Set<Int>> = mapOf(
        PoseCategories.VIRAL to setOf(1, 3, 5, 6, 9),
        PoseCategories.COUPLE to setOf(2, 5, 7, 9),
        PoseCategories.SUNSET to setOf(0, 3, 5, 9, 13, 17),
        PoseCategories.DARK to setOf(0, 2, 3, 8, 10, 11),
        PoseCategories.MIRROR to setOf(0, 2, 3, 7, 11, 12),
        PoseCategories.BEACH to setOf(1, 2, 5, 8, 9),
        PoseCategories.CAFE to setOf(0, 1, 6, 8, 10),
        PoseCategories.FAMILY to setOf(1, 5, 8, 10),
        PoseCategories.NATURE to setOf(2, 4, 5, 7, 11, 15),
        PoseCategories.WATERFALL to setOf(3, 5, 7, 8, 10),
    )

    fun lockedIds(
        poses: List<Pose>,
        remoteLockedIndexesByCategory: Map<String, Set<Int>>,
    ): Set<Int> {
        val remoteIndexes = remoteLockedIndexesByCategory.mapKeys { (category, _) -> category.lowercase() }
        val indexes = poses.categoryIndexes()
        return poses
            .filter { pose ->
                val lockedIndexes = remoteIndexes[pose.category.lowercase()]
                    ?: defaultLockedIndexesByCategory[pose.category]
                    ?: emptySet()
                indexes[pose.id]?.let { index -> index in lockedIndexes } == true
            }
            .mapTo(mutableSetOf()) { pose -> pose.id }
    }
}
