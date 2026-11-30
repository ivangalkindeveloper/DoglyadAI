package com.medical.doglyad.ai.database

import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json

class DSecurityDatabase
constructor(
    private val storage: DKeyValueStoreInterface,
) : DSecurityDatabaseInterface {
    constructor(
        context: Context,
    ) : this(
        DEncryptedStore(
            context,
            "billing",
        ),
    )

    override suspend fun clearAll() = storage.clear()

    override suspend fun fetchBillingIdentity(): BillingIdentityDB? =
        storage
            .read(
                DKeystoreKey.billingIdentity.name,
            )
            ?.let {
                Json.decodeFromString(
                    it,
                )
            }

    override suspend fun setBillingIdentity(
        value: BillingIdentityDB,
    ) =
        storage.write(
            DKeystoreKey.billingIdentity.name,
            Json.encodeToString(
                value,
            ),
        )

    override suspend fun removeBillingIdentity() =
        storage.remove(
            DKeystoreKey.billingIdentity.name,
        )

    override suspend fun setBillingRecoveryKey(
        ownerId: String,
        value: String,
    ) =
        storage.transaction { snapshot ->
            val identity =
                snapshot[DKeystoreKey.billingIdentity.name]?.let {
                    Json.decodeFromString<BillingIdentityDB>(
                        it,
                    )
                }
            if (identity == null || identity.ownerId != ownerId)
                throw CancellationException(
                    "Billing identity changed",
                )
            snapshot[DKeystoreKey.billingIdentity.name] =
                Json.encodeToString(
                    identity.copy(
                        recoveryKey = value,
                    ),
                )
        }

    override suspend fun getPendingPaymentData(): String? =
        storage.read(
            DKeystoreKey.pendingPayment.name,
        )

    override suspend fun setPendingPaymentData(
        ownerId: String,
        value: String,
    ) =
        storage.transaction { snapshot ->
            val identity =
                snapshot[DKeystoreKey.billingIdentity.name]?.let {
                    Json.decodeFromString<BillingIdentityDB>(
                        it,
                    )
                }
            if (identity?.ownerId != ownerId)
                throw CancellationException(
                    "Billing identity changed",
                )
            snapshot[DKeystoreKey.pendingPayment.name] = value
        }

    override suspend fun removePendingPaymentData(
        expectedValue: String?,
    ): Boolean =
        storage.transaction { snapshot ->
            if (snapshot[DKeystoreKey.pendingPayment.name] != expectedValue) false
            else {
                snapshot.remove(
                    DKeystoreKey.pendingPayment.name,
                )
                true
            }
        }
}
