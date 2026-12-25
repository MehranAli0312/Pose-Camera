package com.pdfutility.billing.domain

import com.android.billingclient.api.ProductDetails
import com.pdfutility.billing.data.repository.BillingRepository
import com.pdfutility.billing.data.entities.product.PricingPhase
import com.pdfutility.billing.data.entities.product.ProductDetail
import com.pdfutility.billing.data.entities.product.RecurringMode
import com.pdfutility.billing.presentation.enums.ProductType
import com.pdfutility.billing.presentation.states.BillingState
import com.pdfutility.billing.presentation.states.QueryResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext

internal class UseCaseQueryProducts(private val repository: BillingRepository) {

    private val mutex = Mutex()

    suspend fun queryProducts(
        nonConsumableIds: List<String>,
        consumableIds: List<String>,
        subscriptionIds: List<String>
    ): QueryResponse<List<ProductDetail>> = withContext(Dispatchers.Default) {

        /* ─── Guard clauses ─────────────────────────── */
        if (!repository.isBillingClientReady) {
            repository.currentState = BillingState.CONNECTION_INVALID
            return@withContext QueryResponse.Error("Play Billing not ready. Try again.")
        }

        if (nonConsumableIds.isEmpty() && consumableIds.isEmpty() && subscriptionIds.isEmpty()) {
            repository.currentState = BillingState.USER_QUERY_LIST_EMPTY
            return@withContext QueryResponse.Error("No product IDs provided.")
        }

        /* ─── Ensure single flight using mutex ───────── */
        if (!mutex.tryLock()) return@withContext QueryResponse.Loading
        repository.currentState = BillingState.FETCHING_PRODUCTS

        val result = runCatching {
            coroutineScope {

                /* Fire Play queries in parallel */
                val inAppNonDeferred = nonConsumableIds
                    .takeIf { it.isNotEmpty() }
                    ?.let { async { repository.queryInAppProductDetails(it) } }

                val inAppConDeferred = consumableIds
                    .takeIf { it.isNotEmpty() }
                    ?.let { async { repository.queryInAppProductDetails(it) } }

                val subDeferred = subscriptionIds
                    .takeIf { it.isNotEmpty() }
                    ?.let { async { repository.querySubsProductDetails(it) } }

                val inAppNon = inAppNonDeferred?.await().orEmpty()
                val inAppCon = inAppConDeferred?.await().orEmpty()
                val subs = subDeferred?.await().orEmpty()

                inAppNon.map { it.toDomain(ProductType.inapp) } +
                        inAppCon.map { it.toDomain(ProductType.inapp) } +
                        subs.flatMap { it.toDomainList() }
            }
        }

        val response = result.fold(
            onSuccess = {
                repository.currentState = BillingState.FETCHING_PRODUCTS_SUCCESS
                QueryResponse.Success(it)
            },
            onFailure = {
                repository.currentState = BillingState.FETCHING_PRODUCTS_FAILED
                QueryResponse.Error("Failed to fetch product details: ${it.message}")
            }
        )

        mutex.unlock()

        response
    }

    /* ─── mapping helpers ─────────────────────────────────── */

    private fun ProductDetails.toDomain(type: ProductType): ProductDetail {
        val oneTimeOffer = oneTimePurchaseOfferDetails ?: oneTimePurchaseOfferDetailsList?.firstOrNull()
        return ProductDetail(
            productId = productId,
            planId = "",
            productTitle = title,
            productType = type,
            pricingDetails = listOf(
                PricingPhase(
                    recurringMode = RecurringMode.ORIGINAL,
                    price = oneTimeOffer?.formattedPrice.clean(),
                    currencyCode = oneTimeOffer?.priceCurrencyCode.orEmpty(),
                    planTitle = "",
                    billingCycleCount = 0,
                    billingPeriod = "",
                    priceAmountMicros = oneTimeOffer?.priceAmountMicros ?: 0L,
                    freeTrialPeriod = 0
                )
            )
        )
    }

    /** Subscriptions may contain multiple offers (weekly, monthly, etc.). */
    private fun ProductDetails.toDomainList(): List<ProductDetail> = subscriptionOfferDetails?.map { offer ->
        ProductDetail(
            productId = productId,
            planId = offer.basePlanId,
            productTitle = title,
            productType = ProductType.subs,
            pricingDetails = offer.pricingPhases.pricingPhaseList.let { phases ->
                phases.mapIndexed { index, phase -> phase.toPhase(hasFollowingPhase = index < phases.lastIndex) }
            },
            offerId = offer.offerId,
            offerTags = offer.offerTags,
        )
    }.orEmpty()

    private fun ProductDetails.PricingPhase.toPhase(hasFollowingPhase: Boolean) = PricingPhase(
        recurringMode = when {
            priceAmountMicros == 0L -> RecurringMode.FREE
            recurrenceMode == ProductDetails.RecurrenceMode.FINITE_RECURRING ||
                (recurrenceMode == ProductDetails.RecurrenceMode.NON_RECURRING && hasFollowingPhase) ->
                RecurringMode.DISCOUNTED
            else -> RecurringMode.ORIGINAL
        },
        planTitle = billingPeriod.toPlanTitle(),
        price = formattedPrice,
        currencyCode = priceCurrencyCode,
        billingCycleCount = if (recurrenceMode == 2) billingCycleCount else 0,
        billingPeriod = billingPeriod,
        priceAmountMicros = priceAmountMicros,
        freeTrialPeriod = if (priceAmountMicros == 0L) billingPeriod.toTrialDays() else 0
    )

    /* ─── small extension helpers ─────────────────────────── */

    private fun String?.clean(): String = this?.removeSuffix(".00").orEmpty()

    private fun String?.toPlanTitle(): String = when (this) {
        "P1W" -> "Weekly"
        "P4W" -> "Four weeks"
        "P1M" -> "Monthly"
        "P2M" -> "2 months"
        "P3M" -> "3 months"
        "P4M" -> "4 months"
        "P6M" -> "6 months"
        "P8M" -> "8 months"
        "P1Y" -> "Yearly"
        else -> ""
    }

    private fun String?.toTrialDays(): Int = when (this) {
        "P1D" -> 1; "P2D" -> 2; "P3D" -> 3; "P4D" -> 4
        "P5D" -> 5; "P6D" -> 6; "P7D", "P1W" -> 7
        "P2W" -> 14; "P3W" -> 21; "P4W" -> 28; "P1M" -> 30
        else -> 0
    }
}