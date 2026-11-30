package com.medical.doglyad.ai.repository

import com.medical.doglyad.ai.domain.*

class SubscriptionRobokassaPurchaseContext
constructor(
    private val backend:
        SubscriptionBackendRepositoryInterface,
    private val paymentID: String,
    private val planID: String,
) : SubscriptionPurchaseContextInterface {
    override suspend fun check(): SubscriptionPurchaseOutcome =
        check(
            isAbandoned = false,
        )

    override suspend fun resume(): SubscriptionPurchaseOutcome = check()

    suspend fun check(
        isAbandoned: Boolean,
    ): SubscriptionPurchaseOutcome {
        val payment =
            backend.checkPayment(
                paymentID,
                isAbandoned,
            )
        if (payment.id != paymentID || payment.planId != planID)
            throw SubscriptionError.unverifiedTransaction
        return when (payment.status) {
            BillingPaymentState.succeeded ->
                SubscriptionPurchaseOutcome.Completed(
                    null,
                )
            BillingPaymentState.canceled,
            BillingPaymentState.refunded -> SubscriptionPurchaseOutcome.Cancelled
            BillingPaymentState.created,
            BillingPaymentState.pending,
            BillingPaymentState.needsReview -> SubscriptionPurchaseOutcome.Pending
        }
    }
}
