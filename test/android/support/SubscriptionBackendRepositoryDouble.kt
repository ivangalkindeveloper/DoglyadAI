package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.repository.SubscriptionBackendRepositoryInterface

class SubscriptionBackendRepositoryDouble constructor() : SubscriptionBackendRepositoryInterface {
    var ownerID = "owner"
    var readOwnerID: suspend () -> String = { ownerID }
    var catalog =
        BillingProductsResponse(
            emptyList(),
            emptyList(),
        )
    var readCatalog: suspend () -> BillingProductsResponse = { catalog }
    var catalogCount = 0
    var readRecoveryKey: suspend () -> String = { "fixture-key" }
    var readStatus: suspend () -> SubscriptionStatus? = { null }
    var disableRenewal: suspend (Boolean) -> SubscriptionStatus? = {
        error(
            "Unexpected renewal",
        )
    }
    var recoverOwner: suspend (String) -> SubscriptionStatus? = {
        error(
            "Unexpected recovery",
        )
    }
    var prepare: suspend (String, BillingPrice, Boolean) -> BillingPreparePaymentResponse =
        { _, _, _ ->
            error(
                "Unexpected prepare",
            )
        }
    var check: suspend (String, Boolean) -> BillingPaymentResponse = { _, _ ->
        error(
            "Unexpected check",
        )
    }
    var prepareCount = 0
    var checkCount = 0
    var statusCount = 0

    override suspend fun configureIdentity() {}

    override suspend fun fetchOwnerID(): String = readOwnerID()

    override suspend fun fetchPlans(): BillingProductsResponse {
        catalogCount++
        return readCatalog()
    }

    override suspend fun fetchStatus(
        configEntitlements:
            Map<SubscriptionType, SubscriptionEntitlement>,
    ): SubscriptionStatus? {
        statusCount++
        return readStatus()
    }

    override suspend fun setAutoRenewal(
        isAutoRenewing: Boolean,
        configEntitlements:
            Map<SubscriptionType, SubscriptionEntitlement>,
    ): SubscriptionStatus? =
        disableRenewal(
            isAutoRenewing,
        )

    override suspend fun fetchRecoveryKey(): String = readRecoveryKey()

    override suspend fun recover(
        key: String,
        configEntitlements:
            Map<SubscriptionType, SubscriptionEntitlement>,
    ): SubscriptionStatus? =
        recoverOwner(
            key,
        )

    override suspend fun preparePayment(
        planID: String,
        price: BillingPrice,
        isAutoRenewing: Boolean,
    ): BillingPreparePaymentResponse {
        prepareCount++
        return prepare(
            planID,
            price,
            isAutoRenewing,
        )
    }

    override suspend fun checkPayment(
        id: String,
        isAbandoned: Boolean,
    ): BillingPaymentResponse {
        checkCount++
        return check(
            id,
            isAbandoned,
        )
    }
}
