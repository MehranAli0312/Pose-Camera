package com.aipose.camera.posematch.domain.models

data class PremiumIntroductoryPrice(
    val formattedPrice: String,
    val periodQuantity: Int,
    val periodUnit: Unit,
    val billingCycleCount: Int,
    val discountPercent: Int? = null,
) {
    enum class Unit { DAY, WEEK, MONTH, YEAR }

    val isFirstYear: Boolean
        get() = billingCycleCount == 1 &&
            ((periodQuantity == 1 && periodUnit == Unit.YEAR) ||
                (periodQuantity == 12 && periodUnit == Unit.MONTH))
}
