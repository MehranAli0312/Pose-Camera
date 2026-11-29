package com.aipose.camera.posematch.ui.firebaseRemote

import com.example.ads.AdSlotStyle

data class HomeInlineAdRules(
    val style: AdSlotStyle,
    val firstAdAfterRows: Int,
    val adEveryRows: Int,
    val maxAds: Int,
) {
    fun adPositions(poseCount: Int, columns: Int): List<Int> {
        if (style == AdSlotStyle.Hidden || poseCount <= 0 || columns <= 0 || maxAds <= 0) return emptyList()
        return generateSequence(firstAdAfterRows) { rows -> rows + adEveryRows }
            .map { rows -> rows * columns }
            .take(maxAds)
            .withIndex()
            .takeWhile { (index, position) -> index == 0 || position < poseCount }
            .map { (_, position) -> position.coerceAtMost(poseCount) }
            .toList()
    }
}
