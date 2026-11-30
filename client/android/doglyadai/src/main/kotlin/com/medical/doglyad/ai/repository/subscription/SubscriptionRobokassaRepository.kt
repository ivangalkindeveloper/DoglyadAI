package com.medical.doglyad.ai.repository

import com.medical.doglyad.ai.database.DSecurityDatabaseInterface
import com.medical.doglyad.ai.domain.*
import java.net.URI
import java.text.NumberFormat
import java.util.Currency
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.serialization.json.Json

class SubscriptionRobokassaRepository
constructor(
    private val backend:
        SubscriptionBackendRepositoryInterface,
    private val securityDatabase: DSecurityDatabaseInterface,
    private val json: Json,
    private val openCheckout: suspend (String) -> Boolean,
) : SubscriptionRepositoryInterface {
    override suspend fun fetchCatalog(): SubscriptionCatalog {
        val catalog = backend.fetchPlans()
        val plans =
            catalog.products.map { plan ->
                val formatter =
                    NumberFormat.getCurrencyInstance().apply {
                        currency =
                            Currency.getInstance(
                                plan.price.currencyIso2Code,
                            )
                    }
                SubscriptionPlan(
                    plan.id,
                    SubscriptionSource.robokassa,
                    plan.entitlement,
                    plan.period,
                    plan.title,
                    plan.priceTemplate.replace(
                        "{price}",
                        formatter.format(
                            plan.price.amountMinor
                                .toBigDecimal()
                                .movePointLeft(
                                    2,
                                ),
                        ),
                    ),
                    formatter.format(
                        plan.price.oldAmountMinor
                            .toBigDecimal()
                            .movePointLeft(
                                2,
                            ),
                    ),
                    plan.price,
                )
            }
        return SubscriptionCatalog(
            catalog.tiers,
            plans,
        )
    }

    override suspend fun purchase(
        plan: SubscriptionPlan,
        isAutoRenewing: Boolean,
        onPurchasePrepared:
            (SubscriptionPurchaseContextInterface) -> Unit,
    ): SubscriptionPurchaseOutcome {
        when (plan.source) {
            SubscriptionSource.robokassa -> Unit
            SubscriptionSource.apple -> throw SubscriptionError.offeringsUnavailable
        }
        val price = plan.billingPrice ?: throw SubscriptionError.offeringsUnavailable
        currentCoroutineContext().ensureActive()
        val ownerID = backend.fetchOwnerID()
        currentCoroutineContext().ensureActive()
        val prepared =
            backend.preparePayment(
                plan.id,
                price,
                isAutoRenewing,
            )
        if (prepared.payment.planId != plan.id) throw SubscriptionError.unverifiedTransaction
        val context =
            SubscriptionRobokassaPurchaseContext(
                backend,
                prepared.payment.id,
                plan.id,
            )

        securityDatabase.setPendingPaymentData(
            ownerID,
            json.encodeToString(
                BillingPendingPayment(
                    ownerID,
                    prepared.payment.id,
                    plan,
                ),
            ),
        )
        onPurchasePrepared(
            context,
        )
        when (prepared.payment.status) {
            BillingPaymentState.succeeded ->
                return SubscriptionPurchaseOutcome.Completed(
                    null,
                )
            BillingPaymentState.canceled,
            BillingPaymentState.refunded -> return SubscriptionPurchaseOutcome.Cancelled
            BillingPaymentState.needsReview -> return SubscriptionPurchaseOutcome.Pending
            BillingPaymentState.created,
            BillingPaymentState.pending -> Unit
        }
        val url = prepared.checkoutUrl ?: throw SubscriptionError.unverifiedTransaction
        val uri =
            try {
                URI(
                    url,
                )
            } catch (
            _: Exception,
            ) {
                throw SubscriptionError.unverifiedTransaction
            }
        if (uri.scheme != "https" || uri.host != "auth.robokassa.ru")
            throw SubscriptionError.unverifiedTransaction
        currentCoroutineContext().ensureActive()
        val isReturned =
            openCheckout(
                url,
            )
        return context.check(
            isAbandoned = !isReturned,
        )
    }

    override suspend fun restorePurchases(): SubscriptionRestoreStrategy =
        SubscriptionRestoreStrategy.RecoveryKeyRequired

    override suspend fun manageSubscription() {
        throw SubscriptionError.offeringsUnavailable
    }

    override suspend fun requestRefund() {
        throw SubscriptionError.offeringsUnavailable
    }
}
