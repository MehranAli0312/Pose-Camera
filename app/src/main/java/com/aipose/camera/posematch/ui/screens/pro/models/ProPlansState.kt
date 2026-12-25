package com.aipose.camera.posematch.ui.screens.pro.models

import com.aipose.camera.posematch.domain.models.PremiumPlan

sealed interface ProPlansState {

    data object Loading : ProPlansState

    data class Content(
        val options: List<ProPlanOption>,
        val selectedPlan: PremiumPlan,
        val recommendedPlan: PremiumPlan?,
        val isPurchasing: Boolean,
    ) : ProPlansState {
    }

    data object Unavailable : ProPlansState
}
