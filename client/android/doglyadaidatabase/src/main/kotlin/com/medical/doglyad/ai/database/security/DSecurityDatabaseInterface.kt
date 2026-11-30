package com.medical.doglyad.ai.database
interface DSecurityDatabaseInterface : DDatabaseClearInterface {
    suspend fun fetchBillingIdentity(): BillingIdentityDB?

    suspend fun setBillingIdentity(
        value: BillingIdentityDB,
    )

    suspend fun removeBillingIdentity()

    suspend fun setBillingRecoveryKey(
        ownerId: String,
        value: String,
    )

    suspend fun getPendingPaymentData(): String?

    suspend fun setPendingPaymentData(
        ownerId: String,
        value: String,
    )

    suspend fun removePendingPaymentData(
        expectedValue: String?,
    ): Boolean
}
