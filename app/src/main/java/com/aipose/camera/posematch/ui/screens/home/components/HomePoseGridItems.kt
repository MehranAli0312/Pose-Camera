package com.aipose.camera.posematch.ui.screens.home.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.aipose.camera.posematch.ads.HomeInlineAdCard
import com.aipose.camera.posematch.domain.models.Pose
import com.aipose.camera.posematch.ui.screens.poseAlbum.components.ExplorePoseCard
import com.example.ads.AdSlotStyle
import com.example.ads.compose.BannerAdFeed
import com.example.ads.compose.NativeAdFeed

private const val INLINE_AD_KEY = "home_inline_ad_"

internal fun LazyGridScope.homePoseGridItems(
    poses: List<Pose>,
    savedPoseIds: Set<Int>,
    lockedPoseIds: Set<Int>,
    adPositions: List<Int>,
    adStyle: AdSlotStyle,
    adFeed: NativeAdFeed?,
    bannerFeed: BannerAdFeed?,
    itemPadding: Dp,
    onPoseClick: (pose: Pose, isLocked: Boolean) -> Unit,
    onToggleSaved: (Pose) -> Unit,
) {
    fun poseCards(from: Int, to: Int) {
        if (from >= to) return
        items(poses.subList(from, to), key = { pose -> pose.id }) { pose ->
            val isLocked = pose.id in lockedPoseIds
            ExplorePoseCard(
                pose = pose,
                isSaved = pose.id in savedPoseIds,
                isLocked = isLocked,
                onClick = { onPoseClick(pose, isLocked) },
                onToggleSaved = { onToggleSaved(pose) },
                modifier = Modifier.padding(itemPadding),
            )
        }
    }

    var shownUntil = 0
    adPositions.forEachIndexed { slotIndex, position ->
        poseCards(shownUntil, position)
        item(key = INLINE_AD_KEY + slotIndex, span = { GridItemSpan(maxLineSpan) }) {
            HomeInlineAdCard(
                style = adStyle,
                nativeFeed = adFeed,
                bannerFeed = bannerFeed,
                slotIndex = slotIndex,
                modifier = Modifier.padding(itemPadding),
            )
        }
        shownUntil = position
    }
    poseCards(shownUntil, poses.size)
}
