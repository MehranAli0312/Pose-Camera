package com.aipose.camera.posematch.data.local.mapper

import com.aipose.camera.posematch.domain.models.PremiumIntroductoryPrice
import com.aipose.camera.posematch.domain.models.PremiumPlan
import com.aipose.camera.posematch.domain.models.ProPlan
import com.pdfutility.billing.data.entities.product.ProductDetail
import com.pdfutility.billing.data.entities.product.RecurringMode
import com.pdfutility.billing.utilities.extensions.freeTrialPhase
import com.pdfutility.billing.utilities.extensions.regularPhase

private const val YEARLY_BASE_PLAN_ID = "yearly-pro"
private const val YEARLY_OFFER_ID = "yearly-offer"
private val OfferPeriod = Regex("P([1-9][0-9]*)([DWMY])")
private val FirstYearDiscountTag = Regex("first-year-off-([1-9][0-9]?)")

fun List<ProductDetail>.toPremiumPlans(): List<PremiumPlan> =
    ProPlan.entries.mapNotNull { plan -> toPremiumPlan(plan) }

private fun List<ProductDetail>.toPremiumPlan(plan: ProPlan): PremiumPlan? {
    val productOffers = filter { it.productId == plan.productId }
    val basePlanId = productOffers.firstOrNull {
        plan == ProPlan.YEARLY && it.planId == YEARLY_BASE_PLAN_ID && it.offerId == null
    }?.planId ?: productOffers.preferredBasePlanId(plan.billingPeriod) ?: return null
    val candidates = productOffers.filter { it.planId == basePlanId }
    val yearlyOffer = candidates.firstOrNull {
        plan == ProPlan.YEARLY && basePlanId == YEARLY_BASE_PLAN_ID && it.offerId == YEARLY_OFFER_ID
    }
    val introductoryPrice = yearlyOffer?.introductoryPrice()
    val trialOffer = candidates.firstOrNull {
        it.offerId != null && it.offerId != YEARLY_OFFER_ID && it.freeTrialPhase != null
    }
    val product = yearlyOffer?.takeIf { introductoryPrice != null }
        ?: trialOffer ?: candidates.firstOrNull { it.offerId == null } ?: return null
    val regularPhase = product.regularPhase ?: return null
    val formattedPrice = regularPhase.price.takeIf { it.isNotBlank() } ?: return null
    return PremiumPlan(
        plan = plan,
        basePlanId = basePlanId.takeUnless { plan.isOneTime },
        offerId = product.offerId,
        formattedPrice = formattedPrice,
        priceMicros = regularPhase.priceAmountMicros,
        currencyCode = regularPhase.currencyCode,
        trialDays = product.freeTrialPhase?.freeTrialPeriod?.coerceAtLeast(0) ?: 0,
        introductoryPrice = introductoryPrice,
    )
}

private fun ProductDetail.introductoryPrice(): PremiumIntroductoryPrice? {
    if (pricingDetails.size != 2) return null
    val (intro, renewal) = pricingDetails
    if (intro.recurringMode != RecurringMode.DISCOUNTED || intro.price.isBlank() ||
        renewal.recurringMode != RecurringMode.ORIGINAL || renewal.price.isBlank() ||
        renewal.billingPeriod != ProPlan.YEARLY.billingPeriod ||
        intro.currencyCode != renewal.currencyCode
    ) return null

    val (quantityText, unitText) = OfferPeriod.matchEntire(intro.billingPeriod)?.destructured ?: return null
    val quantity = quantityText.toIntOrNull() ?: return null
    val unit = when (unitText) {
        "D" -> PremiumIntroductoryPrice.Unit.DAY
        "W" -> PremiumIntroductoryPrice.Unit.WEEK
        "M" -> PremiumIntroductoryPrice.Unit.MONTH
        else -> PremiumIntroductoryPrice.Unit.YEAR
    }
    val discountPercent = offerTags.mapNotNull { tag ->
        FirstYearDiscountTag.matchEntire(tag)?.groupValues?.get(1)?.toInt()
    }.distinct().singleOrNull()
    return PremiumIntroductoryPrice(
        formattedPrice = intro.price,
        periodQuantity = quantity,
        periodUnit = unit,
        billingCycleCount = intro.billingCycleCount.coerceAtLeast(1),
        discountPercent = discountPercent ?: 50.takeIf {
            intro.priceAmountMicros > 0 &&
                renewal.priceAmountMicros % 2 == 0L &&
                intro.priceAmountMicros == renewal.priceAmountMicros / 2
        },
    )
}

private fun List<ProductDetail>.preferredBasePlanId(billingPeriod: String?): String? {
    val basePlans = filter { it.offerId == null }
    val matching = basePlans.firstOrNull { it.regularPhase?.billingPeriod == billingPeriod }
    return (matching ?: basePlans.firstOrNull())?.planId
}
