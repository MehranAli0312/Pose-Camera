package com.aipose.camera.posematch.domain.models

import com.aipose.camera.posematch.ui.models.PoseCategories
import org.junit.Assert.assertEquals
import org.junit.Test

class PoseLockAccessTest {

    private val viralPoses = (1..5).map { id -> pose(id, PoseCategories.VIRAL) }
    private val couplePoses = (11..14).map { id -> pose(id, PoseCategories.COUPLE) }
    private val poses = (viralPoses + couplePoses).shuffled()

    @Test
    fun remoteIndexesReplaceDefaultsOnlyForListedCategories() {
        val access = PoseLockAccess(
            isLockingEnabled = true,
            lockedIndexesByCategory = mapOf("viral" to setOf(0, 4)),
        )

        assertEquals(setOf(1, 5, 13), access.lockedIdsIn(poses))
    }

    @Test
    fun emptyRemoteIndexesUnlockTheWholeCategory() {
        val access = PoseLockAccess(
            isLockingEnabled = true,
            lockedIndexesByCategory = mapOf(PoseCategories.VIRAL to emptySet(), PoseCategories.COUPLE to emptySet()),
        )

        assertEquals(emptySet<Int>(), access.lockedIdsIn(poses))
    }

    @Test
    fun defaultsUseZeroBasedIndexesSortedByPoseId() {
        val access = PoseLockAccess(isLockingEnabled = true)

        assertEquals(setOf(2, 4, 13), access.lockedIdsIn(poses))
    }

    @Test
    fun unlockedAndDisabledLockingKeepPosesOpen() {
        val unlocked = PoseLockAccess(isLockingEnabled = true, unlockedPoseIds = setOf(2, 13))
        val disabled = PoseLockAccess(isLockingEnabled = false)

        assertEquals(setOf(4), unlocked.lockedIdsIn(poses))
        assertEquals(emptySet<Int>(), disabled.lockedIdsIn(poses))
    }

    private fun pose(id: Int, category: String) = Pose(
        id = id,
        title = "",
        category = category,
        description = "",
        difficulty = "",
        tags = emptyList(),
        imagePath = "",
        source = PoseSource.Bundled,
        landmarks = emptyMap(),
    )
}
