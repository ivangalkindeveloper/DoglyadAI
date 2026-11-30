package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.database.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.repository.*
import kotlinx.coroutines.*
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test

class SubscriptionBackendRepositoryTest constructor() {
    private val entitlement =
        SubscriptionEntitlement(
            30,
            SubscriptionFeatureAvailability.available,
            SubscriptionFeatureAvailability.available,
            SubscriptionFeatureAvailability.available,
        )
    private val config =
        mapOf(
            SubscriptionType.pro to entitlement,
        )
    private val status =
        BillingStatusResponse(
            SubscriptionType.pro,
            SubscriptionSource.robokassa,
            "pro_monthly",
            "2026-12-01T12:00:00Z",
            true,
            "recovery-key",
            12,
        )

    @Test
    fun statusUsesConfiguredEntitlementsAndPersistsTheReturnedRecoveryKey() = runBlocking {
        val http = BillingHttpClientDouble()
        val security =
            DSecurityDatabase(
                MemoryKeyValueStore(),
            )
        security.setBillingIdentity(
            BillingIdentityDB(
                "owner",
                "secret",
                null,
            ),
        )
        val repository =
            SubscriptionBackendRepository(
                http,
                security,
                SharedRepository(
                    MemoryDatabase(),
                )::getAcceptedLegalDocumentDate,
                Json,
            )
        http.read = {
            Json.encodeToString(
                status,
            )
        }
        val value =
            repository.fetchStatus(
                config,
            )!!
        assertEquals(
            entitlement,
            value.entitlement,
        )
        assertEquals(
            30,
            value.requestCountPerDay,
        )
        assertEquals(
            12,
            value.availableCountPerDay,
        )
        assertTrue(
            value.isReportGenerationSettingsAvailable,
        )
        assertEquals(
            "recovery-key",
            security.fetchBillingIdentity()?.recoveryKey,
        )
        try {
            repository.fetchStatus(
                emptyMap(),
            )
            fail(
                "Missing entitlement must not create an active subscription",
            )
        } catch (
        error: SubscriptionError,
        ) {
            assertEquals(
                SubscriptionError.Code.offeringsUnavailable,
                error.code,
            )
        }
    }

    @Test
    fun absentStatusIsDifferentFromAbsentIdentityAndNeitherFabricatesAccess() = runBlocking {
        val http = BillingHttpClientDouble()
        val security =
            DSecurityDatabase(
                MemoryKeyValueStore(),
            )
        val repository =
            SubscriptionBackendRepository(
                http,
                security,
                SharedRepository(
                    MemoryDatabase(),
                )::getAcceptedLegalDocumentDate,
                Json,
            )
        http.read = { "null" }
        try {
            repository.fetchStatus(
                config,
            )
            fail(
                "An owner is required",
            )
        } catch (
        _: SubscriptionError,
        ) {}
        assertEquals(
            0,
            http.requestCount,
        )
        security.setBillingIdentity(
            BillingIdentityDB(
                "owner",
                "secret",
                null,
            ),
        )
        assertNull(
            repository.fetchStatus(
                config,
            ),
        )
    }

    @Test
    fun anOldOwnersResponseCannotReplaceTheNewOwnersRecoveryKey() = runBlocking {
        val http = BillingHttpClientDouble()
        val security =
            DSecurityDatabase(
                MemoryKeyValueStore(),
            )
        security.setBillingIdentity(
            BillingIdentityDB(
                "old",
                "old-secret",
                null,
            ),
        )
        val repository =
            SubscriptionBackendRepository(
                http,
                security,
                SharedRepository(
                    MemoryDatabase(),
                )::getAcceptedLegalDocumentDate,
                Json,
            )
        http.read = {
            security.setBillingIdentity(
                BillingIdentityDB(
                    "new",
                    "new-secret",
                    "new-key",
                ),
            )
            Json.encodeToString(
                status,
            )
        }
        try {
            repository.fetchStatus(
                config,
            )
            fail(
                "Stale owner response must be cancelled",
            )
        } catch (
        _: CancellationException,
        ) {}
        assertEquals(
            "new-key",
            security.fetchBillingIdentity()?.recoveryKey,
        )
    }

    @Test
    fun preparePaymentUsesTheExactDisplayedPriceAndAcceptedLegalDateBeforePublishingItsKey() =
        runBlocking {
            val http = BillingHttpClientDouble()
            val security =
                DSecurityDatabase(
                    MemoryKeyValueStore(),
                )
            val shared =
                SharedRepository(
                    MemoryDatabase(),
                )
            security.setBillingIdentity(
                BillingIdentityDB(
                    "owner",
                    "secret",
                    null,
                ),
            )
            shared.acceptLegal(
                "2026-11-01T00:00:00Z",
            )
            val repository =
                SubscriptionBackendRepository(
                    http,
                    security,
                    shared::getAcceptedLegalDocumentDate,
                    Json,
                )
            val price =
                BillingPrice(
                    10000,
                    12000,
                    "RUB",
                )
            http.send = { path, body ->
                assertEquals(
                    "/subscriptions/prepare_payment",
                    path,
                )
                val request =
                    Json.decodeFromString<
                        BillingPreparePaymentRequest
                    >(
                        body!!,
                    )
                assertEquals(
                    "pro_monthly",
                    request.planId,
                )
                assertEquals(
                    price,
                    request.price,
                )
                assertFalse(
                    request.isAutoRenewing,
                )
                assertEquals(
                    "2026-11-01T00:00:00Z",
                    request.legalDate,
                )
                Json.encodeToString(
                    BillingPreparePaymentResponse(
                        BillingPaymentResponse(
                            "payment",
                            "pro_monthly",
                            BillingPaymentState.pending,
                            recoveryKey = "new-key",
                        ),
                        "https://auth.robokassa.ru/checkout",
                    ),
                )
            }
            val prepared =
                repository.preparePayment(
                    "pro_monthly",
                    price,
                    false,
                )
            assertEquals(
                "payment",
                prepared.payment.id,
            )
            assertEquals(
                "new-key",
                security.fetchBillingIdentity()?.recoveryKey,
            )
        }
}
