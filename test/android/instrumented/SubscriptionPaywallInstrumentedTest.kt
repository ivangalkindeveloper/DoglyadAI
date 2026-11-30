package com.medical.doglyad.ai.tests

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.router.ScreenType
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.subscriptionpaywall.*
import com.medical.doglyad.ai.module.subscriptionrecovery.*
import com.medical.doglyad.ai.ui.*
import io.ivangalkindeveloper.router.RouteScreen
import java.io.IOException
import kotlinx.coroutines.*
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class SubscriptionPaywallInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().context

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun catalogPrefersProSortsPeriodsAndKeepsSelectionAndRenewalDuringPurchase() {
        val backend = backend()
        backend.catalog =
            backend.catalog.copy(
                products =
                    backend.catalog.products.reversed(),
            )
        val fixture =
            fixture(
                backend,
            )
        var purchases = 0
        val release = CompletableDeferred<SubscriptionPurchaseOutcome>()
        var requested: Pair<SubscriptionPlan, Boolean>? = null
        val model =
            SubscriptionPaywallViewModel(
                purchase = { plan, renewal ->
                    purchases++
                    requested = plan to renewal
                    release.await()
                },
                waitForPaymentCheck = {
                    awaitCancellation()
                },
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
                restorePurchases =
                    fixture.onRestorePurchases,
                checkPurchase = fixture.onCheckPurchase,
            )
        render(
            model,
        )
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SubscriptionPaywallSuccessState
        }
        compose.runOnIdle {
            val initial = model.state.value as SubscriptionPaywallSuccessState
            assertEquals(
                SubscriptionType.pro,
                initial.selectedType,
            )
            assertEquals(
                listOf(
                    SubscriptionPeriod.annual,
                    SubscriptionPeriod.sixMonth,
                    SubscriptionPeriod.monthly,
                    SubscriptionPeriod.weekly,
                ),
                initial.displayedPlans.map { it.period },
            )
            model.onSelectType(
                SubscriptionType.base,
            )
            val selected = model.state.value as SubscriptionPaywallSuccessState
            model.onTapPlan(
                selected.displayedPlans.last(),
            )
            model.onToggleAutoRenewal()
            model.onTapContinue()
            model.onTapContinue()
            model.onSelectType(
                SubscriptionType.pro,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            purchases == 1
        }
        compose
            .onNodeWithTag(
                "paywall.continue",
            )
            .assertIsEnabled()
        compose.runOnIdle {
            val loading = model.state.value as SubscriptionPaywallPurchaseLoadingState
            assertEquals(
                SubscriptionType.base,
                loading.selectedType,
            )
            assertEquals(
                SubscriptionPeriod.weekly,
                requested!!.first.period,
            )
            assertFalse(
                requested!!.second,
            )
            release.complete(
                SubscriptionPurchaseOutcome.Pending,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SubscriptionPaywallPaymentPendingState
        }
        compose.runOnIdle {
            val pending = model.state.value as SubscriptionPaywallPaymentPendingState
            assertFalse(
                pending.isAutoRenewing,
            )
            model.onToggleAutoRenewal()
            assertTrue(
                model.state.value
                    is SubscriptionPaywallPaymentPendingState,
            )
            assertTrue(
                (model.state.value as SubscriptionPaywallPaymentPendingState)
                    .isAutoRenewing,
            )
            model.onDisappear()
        }
    }

    @Test
    fun pendingPaymentStaysOpenWithExistingAccessUntilExactConfirmationAndChecksAreBounded() {
        val fixture =
            fixture(
                backend(),
            )
        val check = CompletableDeferred<Unit>()
        var checks = 0
        val model =
            SubscriptionPaywallViewModel(
                purchase = { _, _ ->
                    SubscriptionPurchaseOutcome.Pending
                },
                checkPurchase = {
                    checks++
                    SubscriptionPurchaseOutcome.Completed(
                        fixture.subscriptionStatus(),
                    )
                },
                waitForPaymentCheck = { check.await() },
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
                restorePurchases = fixture.onRestorePurchases,
            )
        render(
            model,
        )
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SubscriptionPaywallSuccessState
        }
        compose.runOnIdle { model.onTapContinue() }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SubscriptionPaywallPaymentPendingState
        }
        compose.runOnIdle {
            model.onSubscriptionChanged(
                fixture.subscriptionStatus(
                    planId = "previous-plan",
                ),
            )
            model.onSubscriptionChanged(
                fixture.subscriptionStatus(
                    planId = "previous-plan",
                ),
            )
            assertEquals(
                ScreenType.subscriptionPaywall,
                fixture.router.state.value.currentScreenEntry.route
                    .type,
            )
            check.complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            fixture.router.state.value.currentScreenEntry.route.type == ScreenType.scan
        }
        assertEquals(
            1,
            checks,
        )
        compose.runOnIdle { model.onDisappear() }
    }

    @Test
    fun purchaseAndCatalogErrorsRetainLoadedSelectionAndRetryOnlyTheFailedOperation() {
        val backend = backend()
        val fixture =
            fixture(
                backend,
            )
        var attempts = 0
        val model =
            SubscriptionPaywallViewModel(
                purchase = { _, _ ->
                    attempts++
                    if (attempts == 1)
                        throw IOException(
                            "checkout offline",
                        )
                    SubscriptionPurchaseOutcome.Cancelled
                },
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
                restorePurchases =
                    fixture.onRestorePurchases,
                checkPurchase = fixture.onCheckPurchase,
            )
        render(
            model,
        )
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SubscriptionPaywallSuccessState
        }
        compose.runOnIdle {
            model.onSelectType(
                SubscriptionType.base,
            )
            model.onToggleAutoRenewal()
            model.onTapContinue()
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SubscriptionPaywallOperationErrorState
        }
        compose.runOnIdle {
            val failed = model.state.value as SubscriptionPaywallOperationErrorState
            assertEquals(
                SubscriptionType.base,
                failed.selectedType,
            )
            assertFalse(
                failed.isAutoRenewing,
            )
            assertFalse(
                failed.previousState
                    is SubscriptionPaywallOperationErrorState,
            )
            model.onTapContinue()
        }
        compose.waitUntil(
            5000,
        ) {
            attempts == 2 && model.state.value is SubscriptionPaywallSuccessState
        }
        assertEquals(
            1,
            backend.catalogCount,
        )
        backend.readCatalog = {
            throw IOException(
                "catalog offline",
            )
        }
        compose.runOnIdle { model.onTapRetry() }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SubscriptionPaywallOperationErrorState
        }
        compose.runOnIdle {
            assertEquals(
                SubscriptionType.base,
                (model.state.value as SubscriptionPaywallOperationErrorState)
                    .selectedType,
            )
            model.onDisappear()
        }
    }

    @Test
    fun initialCatalogFailureHasBottomRetryAndLatePurchaseCannotNavigateAfterClosing() {
        val backend = backend()
        backend.readCatalog = {
            throw IOException(
                "offline",
            )
        }
        val fixture =
            fixture(
                backend,
            )
        val release = CompletableDeferred<Unit>()
        var isStarted = false
        val model =
            SubscriptionPaywallViewModel(
                purchase = { _, _ ->
                    isStarted = true
                    withContext(
                        NonCancellable,
                    ) {
                        release.await()
                    }
                    SubscriptionPurchaseOutcome.Completed(
                        fixture.subscriptionStatus(),
                    )
                },
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
                restorePurchases =
                    fixture.onRestorePurchases,
                checkPurchase = fixture.onCheckPurchase,
            )
        render(
            model,
        )
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SubscriptionPaywallCatalogErrorState
        }
        compose
            .onNodeWithTag(
                "paywall.retry",
            )
            .assertIsDisplayed()
        backend.readCatalog = { backend.catalog }
        compose
            .onNodeWithTag(
                "paywall.retry",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SubscriptionPaywallSuccessState
        }
        compose.runOnIdle { model.onTapContinue() }
        compose.waitUntil(
            5000,
        ) {
            isStarted
        }
        compose.runOnIdle {
            model.onTapClose()
            model.onDisappear()
            release.complete(
                Unit,
            )
        }
        compose.waitForIdle()
        assertEquals(
            ScreenType.scan,
            fixture.router.state.value.currentScreenEntry.route
                .type,
        )
        assertTrue(
            model.state.value
                is SubscriptionPaywallSuccessState,
        )
    }

    @Test
    fun emptyCatalogIsErrorAndPendingChecksStopAtTenWithoutBlockingTheCatalog() {
        val backend = backend()
        val full = backend.catalog
        backend.catalog =
            full.copy(
                products = emptyList(),
            )
        val fixture =
            fixture(
                backend,
            )
        var checks = 0
        val model =
            SubscriptionPaywallViewModel(
                purchase = { _, _ ->
                    SubscriptionPurchaseOutcome.Pending
                },
                checkPurchase = {
                    checks++
                    SubscriptionPurchaseOutcome.Pending
                },
                waitForPaymentCheck = { yield() },
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
                restorePurchases = fixture.onRestorePurchases,
            )
        render(
            model,
        )
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SubscriptionPaywallCatalogErrorState
        }
        backend.catalog = full
        compose.runOnIdle { model.onTapRetry() }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SubscriptionPaywallSuccessState
        }
        compose.runOnIdle { model.onTapContinue() }
        compose.waitUntil(
            5000,
        ) {
            checks == 10
        }
        compose.runOnIdle {
            assertTrue(
                model.state.value
                    is SubscriptionPaywallPaymentPendingState,
            )
            assertFalse(
                model.isProcessing,
            )
            assertTrue(
                model.isContinueEnabled,
            )
            model.onDisappear()
        }
    }

    @Test
    fun recoveryWithoutAccessRetainsTheFormAndDoesNotCompleteThePaywall() {
        val backend = backend()
        backend.recoverOwner = { null }
        val fixture =
            fixture(
                backend,
            )
        fixture.router.push(
            RouteScreen(
                ScreenType.subscriptionRecovery,
            ),
        )
        var recovered = 0
        val model =
            SubscriptionRecoveryViewModel(
                arguments =
                    SubscriptionRecoveryArguments() {
                        recovered++
                    },
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
                recover = fixture.onRecover,
            )
        compose.setContent {
            DThemeWrapperModifier {
                SubscriptionRecoveryScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.recoveryTextController.setText(
                "missing-access",
            )
            model.onTapRestore()
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SubscriptionRecoveryInitialState
        }
        compose.runOnIdle {
            assertEquals(
                "missing-access",
                model.recoveryTextController.text,
            )
            assertEquals(
                0,
                recovered,
            )
            assertEquals(
                ScreenType.subscriptionRecovery,
                fixture.router.state.value.currentScreenEntry.route
                    .type,
            )
            model.onDisappear()
        }
    }

    @Test
    fun recoveryThroughRouterReturnsToScanAfterPublishingAccess() {
        val backend = backend()
        val fixture =
            fixture(
                backend,
            )
        val status = fixture.subscriptionStatus()
        val recoveredKeys = mutableListOf<String>()
        backend.recoverOwner = { key ->
            recoveredKeys.add(
                key,
            )
            status
        }
        compose.setContent {
            RegressionNavigation(
                fixture,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            compose
                .onAllNodesWithTag(
                    "paywall.restore",
                )
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        compose
            .onNodeWithTag(
                "paywall.restore",
            )
            .performScrollTo()
            .performClick()
        compose
            .onNodeWithTag(
                "subscriptionRecovery.screen",
            )
            .assertIsDisplayed()
        compose
            .onNodeWithTag(
                "subscriptionRecovery.input",
            )
            .performTextInput(
                "  TEST-RECOVERY-KEY  ",
            )
        compose
            .onNodeWithTag(
                "subscriptionRecovery.input",
            )
            .performImeAction()
        compose.waitUntil(
            5000,
        ) {
            fixture.router.state.value.currentScreenEntry.route.type == ScreenType.scan
        }
        compose.runOnIdle {
            assertEquals(
                listOf(
                    "TEST-RECOVERY-KEY",
                ),
                recoveredKeys,
            )
            assertEquals(
                status,
                fixture.subscription.status,
            )
            assertTrue(
                fixture.router.state.value.screenEntries
                    .isEmpty(),
            )
        }
        compose
            .onNodeWithTag(
                "paywall.screen",
            )
            .assertDoesNotExist()
        compose
            .onNodeWithTag(
                "subscriptionRecovery.screen",
            )
            .assertDoesNotExist()
    }

    private fun backend(): SubscriptionBackendRepositoryDouble =
        SubscriptionBackendRepositoryDouble().apply {
            catalog =
                json.decodeFromJsonElement(
                    json
                        .parseToJsonElement(
                            context.assets
                                .open(
                                    "ru.json",
                                )
                                .bufferedReader()
                                .use { it.readText() },
                        )
                        .jsonObject
                        .getValue(
                            "products",
                        ),
                )
        }

    private fun fixture(
        backend: SubscriptionBackendRepositoryDouble,
    ): AndroidTestModuleFactory =
        AndroidTestModuleFactory(
                context,
                makeSubscriptionBackendRepository = {
                    backend
                },
            )
            .also {
                it.router.push(
                    RouteScreen(
                        ScreenType.subscriptionPaywall,
                    ),
                )
            }

    private fun render(
        model: SubscriptionPaywallViewModel,
    ) {
        compose.setContent {
            DisposableEffect(
                model,
            ) {
                model.onAppear()
                onDispose { model.onDisappear() }
            }
            DThemeWrapperModifier {
                SubscriptionPaywallScreenView(
                    model,
                )
            }
        }
    }
}
