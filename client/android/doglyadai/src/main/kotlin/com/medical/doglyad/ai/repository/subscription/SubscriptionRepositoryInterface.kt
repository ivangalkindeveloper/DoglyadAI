package com.medical.doglyad.ai.repository

import com.medical.doglyad.ai.domain.*

interface SubscriptionRepositoryInterface {
    suspend fun fetchCatalog(): SubscriptionCatalog

    suspend fun purchase(
        plan: SubscriptionPlan,
        isAutoRenewing: Boolean,
        onPurchasePrepared:
            (SubscriptionPurchaseContextInterface) -> Unit,
    ): SubscriptionPurchaseOutcome

    suspend fun restorePurchases(): SubscriptionRestoreStrategy

    suspend fun manageSubscription()

    suspend fun requestRefund()
}
