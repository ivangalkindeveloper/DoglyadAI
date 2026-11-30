package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.repository.SubscriptionRobokassaPurchaseContext
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class SubscriptionPurchaseContextTest constructor() {
    private val backend = SubscriptionBackendRepositoryDouble()
    private val context =
        SubscriptionRobokassaPurchaseContext(
            backend,
            "payment",
            "plan",
        )
    private val response =
        BillingPaymentResponse(
            "payment",
            "plan",
            BillingPaymentState.succeeded,
        )

    @Test
    fun exactVerifiedPaymentConfirmsPurchase() = runTest {
        backend.check = { id, isAbandoned ->
            assertEquals(
                "payment",
                id,
            )
            assertFalse(
                isAbandoned,
            )
            response
        }
        assertEquals(
            SubscriptionPurchaseOutcome.Completed(
                null,
            ),
            context.check(),
        )
    }

    @Test
    fun anotherPaymentCannotConfirmPurchase() = runTest {
        backend.check = { _, _ ->
            response.copy(
                id = "other",
            )
        }
        try {
            context.check()
            fail(
                "Different payment accepted",
            )
        } catch (
        error: SubscriptionError,
        ) {
            assertEquals(
                SubscriptionError.Code.unverifiedTransaction,
                error.code,
            )
        }
    }

    @Test
    fun anotherPlanCannotConfirmPurchase() = runTest {
        backend.check = { _, _ ->
            response.copy(
                planId = "other",
            )
        }
        try {
            context.check()
            fail(
                "Different plan accepted",
            )
        } catch (
        error: SubscriptionError,
        ) {
            assertEquals(
                SubscriptionError.Code.unverifiedTransaction,
                error.code,
            )
        }
    }

    @Test
    fun pendingPaymentDoesNotGrantAccess() = runTest {
        backend.check = { _, _ ->
            response.copy(
                status = BillingPaymentState.pending,
            )
        }
        assertEquals(
            SubscriptionPurchaseOutcome.Pending,
            context.resume(),
        )
    }

    @Test
    fun refundedPaymentDoesNotGrantAccess() = runTest {
        backend.check = { _, _ ->
            response.copy(
                status = BillingPaymentState.refunded,
            )
        }
        assertEquals(
            SubscriptionPurchaseOutcome.Cancelled,
            context.check(),
        )
    }

    @Test
    fun reviewStateDoesNotGrantAccessOrCancelThePayment() = runTest {
        backend.check = { _, _ ->
            response.copy(
                status = BillingPaymentState.needsReview,
            )
        }
        assertEquals(
            SubscriptionPurchaseOutcome.Pending,
            context.check(),
        )
    }
}
