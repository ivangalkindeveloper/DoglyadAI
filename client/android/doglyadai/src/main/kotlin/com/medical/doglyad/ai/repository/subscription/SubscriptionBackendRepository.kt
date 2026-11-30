package com.medical.doglyad.ai.repository

import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.network.DHttpClientInterface
import kotlinx.serialization.json.Json

class SubscriptionBackendRepository
constructor(
    private val httpClient: DHttpClientInterface,
    private val securityDatabase:
        com.medical.doglyad.ai.database.DSecurityDatabaseInterface,
    private val getAcceptedLegalDocumentDate:
        suspend () -> String?,
    private val json: Json,
) : SubscriptionBackendRepositoryInterface {
    override suspend fun configureIdentity() {
        if (securityDatabase.fetchBillingIdentity() != null) return
        val identity: BillingIdentityResponse =
            json.decodeFromString(
                httpClient.post(
                    endPoint = "/subscriptions/register",
                ),
            )
        saveIdentity(
            identity,
        )
    }

    override suspend fun fetchOwnerID(): String =
        securityDatabase.fetchBillingIdentity()?.ownerId
            ?: throw SubscriptionError.offeringsUnavailable

    override suspend fun fetchPlans(): BillingProductsResponse =
        json.decodeFromString(
            httpClient.get(
                "/subscriptions/plans",
            ),
        )

    override suspend fun fetchStatus(
        configEntitlements:
            Map<SubscriptionType, SubscriptionEntitlement>,
    ): SubscriptionStatus? {
        val ownerId = fetchOwnerID()
        val response =
            json.decodeFromString<BillingStatusResponse?>(
                httpClient.get(
                    "/subscriptions/status",
                ),
            )
        saveRecoveryKey(
            response?.recoveryKey,
            ownerId,
        )
        return buildSubscriptionStatus(
            response,
            configEntitlements,
        )
    }

    override suspend fun setAutoRenewal(
        isAutoRenewing: Boolean,
        configEntitlements:
            Map<SubscriptionType, SubscriptionEntitlement>,
    ): SubscriptionStatus? {
        val ownerId = fetchOwnerID()
        val response =
            json.decodeFromString<BillingStatusResponse?>(
                httpClient.post(
                    endPoint = "/subscriptions/auto_renewal",
                    body =
                        json.encodeToString(
                            BillingAutoRenewalRequest(
                                isAutoRenewing,
                            ),
                        ),
                ),
            )
        saveRecoveryKey(
            response?.recoveryKey,
            ownerId,
        )
        return buildSubscriptionStatus(
            response,
            configEntitlements,
        )
    }

    override suspend fun fetchRecoveryKey(): String {
        val identity =
            securityDatabase.fetchBillingIdentity() ?: throw SubscriptionError.offeringsUnavailable
        identity.recoveryKey?.let {
            return it
        }
        val response =
            json.decodeFromString<BillingRecoveryResponse>(
                httpClient.post(
                    endPoint = "/subscriptions/recovery_key",
                ),
            )
        securityDatabase.setBillingRecoveryKey(
            identity.ownerId,
            response.recoveryKey,
        )
        return response.recoveryKey
    }

    override suspend fun recover(
        key: String,
        configEntitlements:
            Map<SubscriptionType, SubscriptionEntitlement>,
    ): SubscriptionStatus? {
        val response =
            json.decodeFromString<
                BillingRecoveredAccessResponse
            >(
                httpClient.post(
                    endPoint = "/subscriptions/recover",
                    body =
                        json.encodeToString(
                            BillingRecoveryRequest(
                                key,
                            ),
                        ),
                ),
            )
        saveIdentity(
            response.identity,
        )
        return buildSubscriptionStatus(
            response.subscription,
            configEntitlements,
        )
    }

    override suspend fun preparePayment(
        planID: String,
        price: BillingPrice,
        isAutoRenewing: Boolean,
    ): BillingPreparePaymentResponse {
        val legalDate =
            getAcceptedLegalDocumentDate() ?: throw SubscriptionError.offeringsUnavailable
        val ownerId = fetchOwnerID()
        val request =
            BillingPreparePaymentRequest(
                planID,
                price,
                isAutoRenewing,
                legalDate,
            )
        val response =
            json.decodeFromString<
                BillingPreparePaymentResponse
            >(
                httpClient.post(
                    endPoint =
                        "/subscriptions/prepare_payment",
                    body =
                        json.encodeToString(
                            request,
                        ),
                ),
            )
        saveRecoveryKey(
            response.payment.recoveryKey,
            ownerId,
        )
        return response
    }

    override suspend fun checkPayment(
        id: String,
        isAbandoned: Boolean,
    ): BillingPaymentResponse {
        val ownerId = fetchOwnerID()
        val response =
            json.decodeFromString<BillingPaymentResponse>(
                httpClient.post(
                    endPoint =
                        "/subscriptions/check_payment",
                    body =
                        json.encodeToString(
                            BillingCheckPaymentRequest(
                                id,
                                isAbandoned,
                            ),
                        ),
                ),
            )
        saveRecoveryKey(
            response.recoveryKey,
            ownerId,
        )
        return response
    }

    private suspend fun saveIdentity(
        identity: BillingIdentityResponse,
    ) {
        val previous = securityDatabase.fetchBillingIdentity()
        securityDatabase.setBillingIdentity(
            com.medical.doglyad.ai.database
                .BillingIdentityDB(
                    identity.ownerId,
                    identity.accessToken,
                    identity.recoveryKey
                        ?: previous
                            ?.takeIf { it.ownerId == identity.ownerId }
                            ?.recoveryKey,
                ),
        )
    }

    private suspend fun saveRecoveryKey(
        key: String?,
        ownerId: String,
    ) {
        if (key != null)
            securityDatabase.setBillingRecoveryKey(
                ownerId,
                key,
            )
    }

    private fun buildSubscriptionStatus(
        response: BillingStatusResponse?,
        configEntitlements:
            Map<SubscriptionType, SubscriptionEntitlement>,
    ): SubscriptionStatus? {
        if (response == null) return null
        val entitlement =
            configEntitlements[response.type] ?: throw SubscriptionError.offeringsUnavailable
        return SubscriptionStatus(
            response.planId,
            response.type,
            entitlement,
            response.availableCountPerDay,
            response.source,
            response.expiresAt,
            response.isAutoRenewing,
        )
    }
}
