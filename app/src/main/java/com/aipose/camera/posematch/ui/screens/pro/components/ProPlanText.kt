package com.aipose.camera.posematch.ui.screens.pro.components

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.aipose.camera.posematch.R
import com.aipose.camera.posematch.domain.models.PremiumIntroductoryPrice
import com.aipose.camera.posematch.domain.models.PremiumPlan
import com.aipose.camera.posematch.domain.models.ProPlan
import com.aipose.camera.posematch.ui.screens.pro.models.ProEvent
import com.aipose.camera.posematch.ui.screens.pro.models.ProPlanOption
import com.aipose.camera.posematch.ui.screens.pro.models.ProPlansState
import com.aipose.camera.posematch.util.bidiIsolate

@Composable
internal fun proPlanTitle(plan: ProPlan): String = stringResource(
    when (plan) {
        ProPlan.YEARLY -> R.string.pro_plan_yearly
        ProPlan.WEEKLY -> R.string.pro_plan_weekly
        ProPlan.LIFETIME -> R.string.pro_plan_lifetime
    },
)

@Composable
internal fun proPlanPrice(details: PremiumPlan): String =
    (details.introductoryPrice?.formattedPrice ?: details.formattedPrice).bidiIsolate()

@Composable
private fun proIntroductoryTerms(offer: PremiumIntroductoryPrice): String {
    if (offer.isFirstYear) return stringResource(R.string.pro_offer_first_year)
    val periodRes = when (offer.periodUnit) {
        PremiumIntroductoryPrice.Unit.DAY -> R.plurals.pro_offer_days
        PremiumIntroductoryPrice.Unit.WEEK -> R.plurals.pro_offer_weeks
        PremiumIntroductoryPrice.Unit.MONTH -> R.plurals.pro_offer_months
        PremiumIntroductoryPrice.Unit.YEAR -> R.plurals.pro_offer_years
    }
    val period = pluralStringResource(periodRes, offer.periodQuantity, offer.periodQuantity)
    return if (offer.billingCycleCount == 1) {
        stringResource(R.string.pro_offer_for_period, period)
    } else {
        pluralStringResource(
            R.plurals.pro_offer_period_cycles,
            offer.billingCycleCount,
            period,
            offer.billingCycleCount,
        )
    }
}

@Composable
internal fun proPlanSubtitle(plan: ProPlan, details: PremiumPlan?): String {
    if (details == null) return stringResource(R.string.pro_plan_unavailable)
    details.introductoryPrice?.let { offer ->
        return stringResource(
            R.string.pro_offer_terms,
            proIntroductoryTerms(offer),
            proRecurringPrice(details),
        )
    }
    if (details.hasTrial) {
        return pluralStringResource(
            R.plurals.pro_trial_then_price,
            details.trialDays,
            details.trialDays,
            proRecurringPrice(details),
        )
    }
    return stringResource(
        when (plan) {
            ProPlan.YEARLY -> R.string.pro_plan_yearly_note
            ProPlan.WEEKLY -> R.string.pro_plan_weekly_note
            ProPlan.LIFETIME -> R.string.pro_plan_lifetime_note
        },
    )
}

@Composable
private fun proRecurringPrice(details: PremiumPlan): String {
    val price = details.formattedPrice.bidiIsolate()
    return when (details.plan) {
        ProPlan.YEARLY -> stringResource(R.string.pro_price_per_year, price)
        ProPlan.WEEKLY -> stringResource(R.string.pro_price_per_week, price)
        ProPlan.LIFETIME -> price
    }
}

@Composable
internal fun proPlanBadge(option: ProPlanOption, isRecommended: Boolean): String? = when {
    option.details.isOneTime -> stringResource(R.string.pro_badge_one_time)
    option.details.introductoryPrice != null -> {
        val offer = option.details.introductoryPrice
        when {
            offer.isFirstYear && offer.discountPercent != null ->
                stringResource(R.string.pro_offer_discount_first_year, offer.discountPercent)
            offer.isFirstYear -> stringResource(R.string.pro_offer_fallback_first_year)
            else -> stringResource(R.string.pro_offer_badge)
        }
    }
    isRecommended -> stringResource(R.string.pro_best_value)
    else -> null
}

@Composable
internal fun proCtaText(state: ProPlansState): String {
    if (state is ProPlansState.Unavailable) return stringResource(R.string.pro_retry)
    val offer = (state as? ProPlansState.Content)?.selectedPlan?.introductoryPrice
    val discount = offer?.takeIf { it.isFirstYear }?.discountPercent
    return if (discount != null) {
        stringResource(R.string.pro_cta_get_discount, discount)
    } else {
        stringResource(R.string.pro_cta_continue)
    }
}

@Composable
internal fun proFootnote(state: ProPlansState): String = when (state) {
    ProPlansState.Unavailable -> stringResource(R.string.pro_store_unavailable)
    else -> stringResource(R.string.pro_cancel_anytime_google_play)
}

internal fun Context.proEventMessage(event: ProEvent): String = when (event) {
    ProEvent.Purchased -> getString(R.string.pro_purchase_success)
    ProEvent.AlreadyOwned -> getString(R.string.pro_purchase_already_owned)
    ProEvent.PurchasePending -> getString(R.string.pro_purchase_pending)
    ProEvent.PurchaseCancelled -> getString(R.string.pro_purchase_cancelled)
    is ProEvent.PurchaseFailed -> getString(R.string.pro_purchase_failed, event.reason)
    ProEvent.Restored -> getString(R.string.pro_restore_success)
    ProEvent.NothingToRestore -> getString(R.string.pro_restore_nothing_found)
    ProEvent.RestoreFailed -> getString(R.string.pro_restore_failed)
}
