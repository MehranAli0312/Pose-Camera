package com.aipose.camera.posematch.domain.models

data class PoseLockAccess(
    val isLockingEnabled: Boolean = false,
    val unlockedPoseIds: Set<Int> = emptySet(),
    val lockedIndexesByCategory: Map<String, Set<Int>> = emptyMap(),
) {

    fun lockedIdsIn(poses: List<Pose>): Set<Int> = if (isLockingEnabled) {
        LockedPoseCatalog.lockedIds(poses, lockedIndexesByCategory) - unlockedPoseIds
    } else {
        emptySet()
    }
}
