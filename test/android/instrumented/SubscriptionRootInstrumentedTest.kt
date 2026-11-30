package com.medical.doglyad.ai.tests

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.viewmodel.subscription.*
import com.medical.doglyad.ai.database.BillingIdentityDB
import com.medical.doglyad.ai.domain.*
import java.io.IOException
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class SubscriptionRootInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().context

    private val plan =
        SubscriptionPlan(
            "pro_monthly",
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
    private val payment =
        BillingPaymentResponse(
            "payment",
            plan.id,
            BillingPaymentState.pending,
        )

    @Test
    fun confirmedOutcomeSurvivesStatusFailureAndRetryDoesNotPrepareOrVerifyAgain() {
        val backend = SubscriptionBackendRepositoryDouble()
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeSubscriptionBackendRepository = {
                    backend
                },
            )
        val root =
            SubscriptionRootViewModel(
                fixture.container,
            )
        compose.setContent {}
        runBlocking(
            Dispatchers.Main,
        ) {
            fixture.container.securityDatabase
                .setBillingIdentity(
                    BillingIdentityDB(
                        "owner",
                        "token",
                    ),
                )
            backend.prepare = { _, _, _ ->
                BillingPreparePaymentResponse(
                    payment.copy(
                        status =
                            BillingPaymentState.succeeded,
                    ),
                    null,
                )
            }
            backend.readStatus = {
                throw IOException(
                    "status offline",
                )
            }
            try {
                root.purchase(
                    plan,
                )
                fail(
                    "Status failure ignored",
                )
            } catch (
            _: IOException,
            ) {}
            assertNull(
                root.status,
            )
            assertNotNull(
                fixture.container.securityDatabase
                    .getPendingPaymentData(),
            )
            val status = fixture.subscriptionStatus()
            backend.readStatus = { status }
            assertEquals(
                SubscriptionPurchaseOutcome.Completed(
                    status,
                ),
                root.purchase(
                    plan,
                ),
            )
            assertEquals(
                status,
                root.status,
            )
            assertEquals(
                1,
                backend.prepareCount,
            )
            assertEquals(
                0,
                backend.checkCount,
            )
            assertNull(
                fixture.container.securityDatabase
                    .getPendingPaymentData(),
            )
        }
    }

    @Test
    fun existingAccessAndBrowserReturnCannotConfirmPendingPaymentAndRetryKeepsItsIdentity() {
        val backend = SubscriptionBackendRepositoryDouble()
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeSubscriptionBackendRepository = {
                    backend
                },
                openCheckout = { true },
            )
        val root =
            SubscriptionRootViewModel(
                fixture.container,
            )
        compose.setContent {}
        runBlocking(
            Dispatchers.Main,
        ) {
            fixture.container.securityDatabase
                .setBillingIdentity(
                    BillingIdentityDB(
                        "owner",
                        "token",
                    ),
                )
            val existing =
                fixture.subscriptionStatus(
                    planId = "old_plan",
                )
            root.update(
                existing,
            )
            backend.readStatus = { existing }
            backend.prepare = { _, _, _ ->
                BillingPreparePaymentResponse(
                    payment,
                    "https://auth.robokassa.ru/checkout",
                )
            }
            backend.check = { _, _ -> payment }
            assertEquals(
                SubscriptionPurchaseOutcome.Pending,
                root.purchase(
                    plan,
                ),
            )
            assertEquals(
                SubscriptionPurchaseOutcome.Pending,
                root.checkPurchase(),
            )
            assertEquals(
                SubscriptionPurchaseOutcome.Pending,
                root.purchase(
                    plan,
                ),
            )
            assertEquals(
                1,
                backend.prepareCount,
            )
            assertEquals(
                existing,
                root.status,
            )
            assertNotNull(
                fixture.container.securityDatabase
                    .getPendingPaymentData(),
            )
        }
    }

    @Test
    fun lateStatusCannotReplaceRecoveredOwnersAccessAndObservationDeliversNewSnapshot() {
        val backend = SubscriptionBackendRepositoryDouble()
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeSubscriptionBackendRepository = {
                    backend
                },
            )
        val root =
            SubscriptionRootViewModel(
                fixture.container,
            )
        compose.setContent {}
        runBlocking(
            Dispatchers.Main,
        ) {
            val old =
                fixture.subscriptionStatus(
                    planId = "old",
                )
            val recovered =
                fixture.subscriptionStatus(
                    planId = "recovered",
                )
            val entered = CompletableDeferred<Unit>()
            val release = CompletableDeferred<Unit>()
            backend.readStatus = {
                entered.complete(
                    Unit,
                )
                release.await()
                old
            }
            backend.recoverOwner = { recovered }
            val request = async { root.fetchStatus() }
            withTimeout(
                2000,
            ) {
                entered.await()
            }
            assertEquals(
                recovered,
                root.recover(
                    "fixture-key",
                ),
            )
            release.complete(
                Unit,
            )
            try {
                request.await()
                fail(
                    "Stale owner status accepted",
                )
            } catch (
            _: CancellationException,
            ) {}
            assertEquals(
                recovered,
                root.status,
            )
            assertEquals(
                recovered,
                root.observeStatus().first(),
            )
        }
    }

    @Test
    fun cancelledCallerCancelsCheckoutButKeepsPreparedIdentityForReconciliation() {
        val backend = SubscriptionBackendRepositoryDouble()
        val entered = CompletableDeferred<Unit>()
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeSubscriptionBackendRepository = {
                    backend
                },
                openCheckout = {
                    entered.complete(
                        Unit,
                    )
                    awaitCancellation()
                },
            )
        val root =
            SubscriptionRootViewModel(
                fixture.container,
            )
        compose.setContent {}
        runBlocking(
            Dispatchers.Main,
        ) {
            fixture.container.securityDatabase
                .setBillingIdentity(
                    BillingIdentityDB(
                        "owner",
                        "token",
                    ),
                )
            backend.prepare = { _, _, _ ->
                BillingPreparePaymentResponse(
                    payment,
                    "https://auth.robokassa.ru/checkout",
                )
            }
            val purchase = launch {
                root.purchase(
                    plan,
                )
            }
            withTimeout(
                2000,
            ) {
                entered.await()
            }
            try {
                root.purchase(
                    plan,
                )
                fail(
                    "Duplicate checkout allowed",
                )
            } catch (
            error: SubscriptionError,
            ) {
                assertEquals(
                    SubscriptionError.Code.purchasePending,
                    error.code,
                )
            }
            purchase.cancelAndJoin()
            assertNotNull(
                fixture.container.securityDatabase
                    .getPendingPaymentData(),
            )
            backend.check = { _, _ ->
                payment.copy(
                    status = BillingPaymentState.succeeded,
                )
            }
            val status = fixture.subscriptionStatus()
            backend.readStatus = { status }
            assertEquals(
                SubscriptionPurchaseOutcome.Completed(
                    status,
                ),
                root.checkPurchase(),
            )
            assertEquals(
                1,
                backend.prepareCount,
            )
        }
    }

    @Test
    fun recreatedRootRestoresExactCheckoutAndRejectsAnotherOwnersPersistedPayment() {
        val backend = SubscriptionBackendRepositoryDouble()
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeSubscriptionBackendRepository = {
                    backend
                },
            )
        compose.setContent {}
        runBlocking(
            Dispatchers.Main,
        ) {
            val security = fixture.container.securityDatabase
            security.setBillingIdentity(
                BillingIdentityDB(
                    "owner",
                    "token",
                ),
            )
            val data =
                fixture.container.json.encodeToString(
                    BillingPendingPayment(
                        "owner",
                        payment.id,
                        plan,
                    ),
                )
            security.setPendingPaymentData(
                "owner",
                data,
            )
            backend.check = { id, isAbandoned ->
                assertEquals(
                    payment.id,
                    id,
                )
                assertFalse(
                    isAbandoned,
                )
                payment.copy(
                    status = BillingPaymentState.succeeded,
                )
            }
            val status = fixture.subscriptionStatus()
            backend.readStatus = { status }
            val recreated =
                SubscriptionRootViewModel(
                    fixture.container,
                )
            assertEquals(
                SubscriptionPurchaseOutcome.Completed(
                    status,
                ),
                recreated.checkPurchase(),
            )
            assertEquals(
                0,
                backend.prepareCount,
            )
            assertNull(
                security.getPendingPaymentData(),
            )
            security.setPendingPaymentData(
                "owner",
                data,
            )
            security.setBillingIdentity(
                BillingIdentityDB(
                    "new",
                    "token",
                ),
            )
            backend.ownerID = "new"
            val anotherOwner =
                SubscriptionRootViewModel(
                    fixture.container,
                )
            assertEquals(
                SubscriptionPurchaseOutcome.Pending,
                anotherOwner.checkPurchase(),
            )
            assertEquals(
                1,
                backend.checkCount,
            )
            assertNull(
                security.getPendingPaymentData(),
            )
        }
    }

    @Test
    fun replacementDuringForeignOwnerCleanupIsPreservedAndRestoredOnRetry() {
        val backend = SubscriptionBackendRepositoryDouble()
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeSubscriptionBackendRepository = {
                    backend
                },
            )
        compose.setContent {}
        runBlocking(
            Dispatchers.Main,
        ) {
            val security = fixture.container.securityDatabase
            security.setBillingIdentity(
                BillingIdentityDB(
                    "owner",
                    "token",
                ),
            )
            security.setPendingPaymentData(
                "owner",
                fixture.container.json.encodeToString(
                    BillingPendingPayment(
                        "owner",
                        "old",
                        plan,
                    ),
                ),
            )
            backend.ownerID = "new"
            security.setBillingIdentity(
                BillingIdentityDB(
                    "new",
                    "new-token",
                ),
            )
            val replacement =
                fixture.container.json.encodeToString(
                    BillingPendingPayment(
                        "new",
                        payment.id,
                        plan,
                    ),
                )
            backend.readOwnerID = {
                security.setPendingPaymentData(
                    "new",
                    replacement,
                )
                backend.readOwnerID = { backend.ownerID }
                backend.ownerID
            }
            val root =
                SubscriptionRootViewModel(
                    fixture.container,
                )
            try {
                root.checkPurchase()
                fail(
                    "Concurrent replacement must cancel stale cleanup",
                )
            } catch (
            _: CancellationException,
            ) {}
            assertEquals(
                replacement,
                security.getPendingPaymentData(),
            )
            assertEquals(
                0,
                backend.checkCount,
            )
            backend.check = { id, _ ->
                assertEquals(
                    payment.id,
                    id,
                )
                payment
            }
            assertEquals(
                SubscriptionPurchaseOutcome.Pending,
                root.checkPurchase(),
            )
            assertEquals(
                1,
                backend.checkCount,
            )
            assertEquals(
                0,
                backend.prepareCount,
            )
        }
    }

    @Test
    fun effectiveSettingsUseEntitlementsAndFailedRenewalRetainsPriorStatus() {
        val backend = SubscriptionBackendRepositoryDouble()
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeSubscriptionBackendRepository = {
                    backend
                },
            )
        val stored =
            fixture.container.initialSettingsAI.copy(
                isMarkdown = true,
                temperature = .9,
                maxTokens = 1000,
            )
        val root =
            SubscriptionRootViewModel(
                fixture.container,
                getStoredSettingsAI = { stored },
            )
        compose.setContent {}
        runBlocking(
            Dispatchers.Main,
        ) {
            val defaults = fixture.container.applicationConfig.ultrasound.neuralModel
            assertEquals(
                defaults.temperature,
                root.resolveSettingsAI().temperature,
            )
            assertFalse(
                root.resolveSettingsAI().isMarkdown,
            )
            val active = fixture.subscriptionStatus()
            root.update(
                active,
            )
            assertEquals(
                stored,
                root.resolveSettingsAI(),
            )
            backend.disableRenewal = {
                throw IOException(
                    "offline",
                )
            }
            try {
                root.setAutoRenewal(
                    false,
                )
                fail(
                    "Renewal error ignored",
                )
            } catch (
            _: IOException,
            ) {}
            assertEquals(
                active,
                root.status,
            )
            backend.disableRenewal = {
                active.copy(
                    isAutoRenewing = it,
                )
            }
            root.setAutoRenewal(
                false,
            )
            assertFalse(
                root.status!!.isAutoRenewing,
            )
            assertEquals(
                SubscriptionRestoreStrategy
                    .RecoveryKeyRequired,
                root.restorePurchases(),
            )
        }
    }
}
