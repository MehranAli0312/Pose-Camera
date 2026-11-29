package com.aipose.camera.posematch.domain.models

fun List<Pose>.categoryIndexes(): Map<Int, Int> = groupBy { pose -> pose.category }
    .values
    .flatMap { categoryPoses ->
        categoryPoses.sortedBy { pose -> pose.id }
            .mapIndexed { index, pose -> pose.id to index }
    }
    .toMap()
