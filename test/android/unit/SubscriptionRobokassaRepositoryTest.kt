package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.database.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.repository.*
import java.io.IOException
import kotlinx.coroutines.*
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class SubscriptionRobokassaRepositoryTest constructor() {
    private val plan =
        SubscriptionPlan(
            "plan",
            SubscriptionSource.robokassa,
            SubscriptionType.pro,
            SubscriptionPeriod.monthly,
            "Plan",
            "10",
            "20",
            BillingPrice(
                1000,
                2000,
                "RUB",
            ),
        )
    private val backend = SubscriptionBackendRepositoryDouble()
    private val storage = MemoryKeyValueStore()
    private val security =
        DSecurityDatabase(
            storage,
        )
    private val payment =
        BillingPaymentResponse(
            "payment",
            "plan",
            BillingPaymentState.pending,
        )

    @Test
    fun browserStartsOnlyAfterDurableExactIdentityAndContextPublication() = runTest {
        security.setBillingIdentity(
            BillingIdentityDB(
                "owner",
                "secret",
            ),
        )
        var isPrepared = false
        backend.prepare = { id, price, isAutoRenewing ->
            assertEquals(
                plan.id,
                id,
            )
            assertEquals(
                plan.billingPrice,
                price,
            )
            assertFalse(
                isAutoRenewing,
            )
            BillingPreparePaymentResponse(
                payment,
                "https://auth.robokassa.ru/checkout",
            )
        }
        backend.check = { id, isAbandoned ->
            assertEquals(
                payment.id,
                id,
            )
            assertTrue(
                isAbandoned,
            )
            payment
        }
        val repository =
            SubscriptionRobokassaRepository(
                backend,
                security,
                Json,
            ) { url ->
                assertTrue(
                    isPrepared,
                )
                assertEquals(
                    "https://auth.robokassa.ru/checkout",
                    url,
                )
                assertEquals(
                    BillingPendingPayment(
                        "owner",
                        "payment",
                        plan,
                    ),
                    Json.decodeFromString<
                        BillingPendingPayment
                    >(
                        security.getPendingPaymentData()!!,
                    ),
                )
                false
            }
        assertEquals(
            SubscriptionPurchaseOutcome.Pending,
            repository.purchase(
                plan,
                false,
            ) {
                isPrepared = true
            },
        )
        assertEquals(
            1,
            backend.prepareCount,
        )
        assertEquals(
            1,
            backend.checkCount,
        )
    }

    @Test
    fun unsupportedProviderAndMissingPriceHaveNoSideEffects() = runTest {
        val repository =
            SubscriptionRobokassaRepository(
                backend,
                security,
                Json,
            ) {
                error(
                    "Browser must not open",
                )
            }
        for (value in
            listOf(
                plan.copy(
                    source = SubscriptionSource.apple,
                ),
                plan.copy(
                    billingPrice = null,
                ),
            )) {
            try {
                repository.purchase(
                    value,
                    true,
                ) {
                    fail(
                        "Prepared invalid plan",
                    )
                }
                fail(
                    "Accepted invalid plan",
                )
            } catch (
            error: SubscriptionError,
            ) {
                assertEquals(
                    SubscriptionError.Code
                        .offeringsUnavailable,
                    error.code,
                )
            }
        }
        assertEquals(
            0,
            backend.prepareCount,
        )
        assertNull(
            security.getPendingPaymentData(),
        )
    }

    @Test
    fun persistenceFailurePreventsCheckoutAndPublication() = runTest {
        security.setBillingIdentity(
            BillingIdentityDB(
                "owner",
                "secret",
            ),
        )
        backend.prepare = { _, _, _ ->
            BillingPreparePaymentResponse(
                payment,
                "https://auth.robokassa.ru/checkout",
            )
        }
        storage.beforeCommit = {
            throw IOException(
                "disk full",
            )
        }
        val repository =
            SubscriptionRobokassaRepository(
                backend,
                security,
                Json,
            ) {
                error(
                    "Browser must not open",
                )
            }
        try {
            repository.purchase(
                plan,
                true,
            ) {
                fail(
                    "Published without durable identity",
                )
            }
            fail(
                "Ignored storage error",
            )
        } catch (
        _: IOException,
        ) {}
        assertNull(
            security.getPendingPaymentData(),
        )
    }

    @Test
    fun reviewStateRemainsPendingWithoutBrowserAndInvalidPlanIsRejected() = runTest {
        security.setBillingIdentity(
            BillingIdentityDB(
                "owner",
                "secret",
            ),
        )
        val repository =
            SubscriptionRobokassaRepository(
                backend,
                security,
                Json,
            ) {
                error(
                    "Browser must not open",
                )
            }
        backend.prepare = { _, _, _ ->
            BillingPreparePaymentResponse(
                payment.copy(
                    status = BillingPaymentState.needsReview,
                ),
                null,
            )
        }
        assertEquals(
            SubscriptionPurchaseOutcome.Pending,
            repository.purchase(
                plan,
                true,
            ) {},
        )
        val saved = security.getPendingPaymentData()
        backend.prepare = { _, _, _ ->
            BillingPreparePaymentResponse(
                payment.copy(
                    planId = "other",
                ),
                null,
            )
        }
        try {
            repository.purchase(
                plan,
                true,
            ) {
                fail(
                    "Wrong plan prepared",
                )
            }
            fail(
                "Wrong plan accepted",
            )
        } catch (
        error: SubscriptionError,
        ) {
            assertEquals(
                SubscriptionError.Code.unverifiedTransaction,
                error.code,
            )
        }
        assertEquals(
            saved,
            security.getPendingPaymentData(),
        )
    }

    @Test
    fun invalidCheckoutHostCannotOpenBrowserButKeepsPaymentForReconciliation() = runTest {
        security.setBillingIdentity(
            BillingIdentityDB(
                "owner",
                "secret",
            ),
        )
        val repository =
            SubscriptionRobokassaRepository(
                backend,
                security,
                Json,
            ) {
                error(
                    "Browser must not open",
                )
            }
        backend.prepare = { _, _, _ ->
            BillingPreparePaymentResponse(
                payment,
                "https://auth.robokassa.ru.other.invalid/pay",
            )
        }
        try {
            repository.purchase(
                plan,
                true,
            ) {}
            fail(
                "Accepted wrong host",
            )
        } catch (
        error: SubscriptionError,
        ) {
            assertEquals(
                SubscriptionError.Code.unverifiedTransaction,
                error.code,
            )
        }
        assertNotNull(
            security.getPendingPaymentData(),
        )
    }

    @Test
    fun staleOwnerCannotPersistPaymentAndLateCleanupCannotRemoveNewPayment() = runTest {
        security.setBillingIdentity(
            BillingIdentityDB(
                "owner",
                "secret",
            ),
        )
        security.setPendingPaymentData(
            "owner",
            "first",
        )
        security.setPendingPaymentData(
            "owner",
            "second",
        )
        assertFalse(
            security.removePendingPaymentData(
                "first",
            ),
        )
        security.setBillingIdentity(
            BillingIdentityDB(
                "new",
                "new-secret",
            ),
        )
        try {
            security.setPendingPaymentData(
                "owner",
                "stale",
            )
            fail(
                "Old owner wrote checkout",
            )
        } catch (
        _: CancellationException,
        ) {}
        assertEquals(
            "second",
            security.getPendingPaymentData(),
        )
    }
}
