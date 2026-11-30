package com.medical.doglyad.ai.repository

import com.medical.doglyad.ai.domain.*

interface SubscriptionBackendRepositoryInterface {
    suspend fun configureIdentity()

    suspend fun fetchOwnerID(): String

    suspend fun fetchPlans(): BillingProductsResponse

    suspend fun fetchStatus(
        configEntitlements:
            Map<SubscriptionType, SubscriptionEntitlement>,
    ): SubscriptionStatus?

    suspend fun setAutoRenewal(
        isAutoRenewing: Boolean,
        configEntitlements:
            Map<SubscriptionType, SubscriptionEntitlement>,
    ): SubscriptionStatus?

    suspend fun fetchRecoveryKey(): String

    suspend fun recover(
        key: String,
        configEntitlements:
            Map<SubscriptionType, SubscriptionEntitlement>,
    ): SubscriptionStatus?

    suspend fun preparePayment(
        planID: String,
        price: BillingPrice,
        isAutoRenewing: Boolean,
    ): BillingPreparePaymentResponse

    suspend fun checkPayment(
        id: String,
        isAbandoned: Boolean,
    ): BillingPaymentResponse
}
