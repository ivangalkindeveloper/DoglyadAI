package com.medical.doglyad.ai.tests

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.subscriptionchange.*
import com.medical.doglyad.ai.module.subscriptionmanage.*
import com.medical.doglyad.ai.ui.*
import io.ivangalkindeveloper.router.*
import java.io.IOException
import kotlinx.coroutines.*
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class SubscriptionManageInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().context

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun catalogFailureIsRequiredRetryHidesItsButtonAndRemovedProductRetainsAccess() {
        val backend = backend()
        val fixture =
            fixture(
                backend,
            )
        val status =
            fixture.subscriptionStatus(
                planId = "removed-product",
            )
        backend.readStatus = { status }
        backend.readCatalog = {
            throw IOException(
                "offline",
            )
        }
        val model =
            model(
                fixture,
            )
        render(
            model,
        )
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SubscriptionManageErrorState
        }
        compose
            .onNodeWithTag(
                "subscriptionManage.retry",
            )
            .assertIsDisplayed()
        val gate = CompletableDeferred<BillingProductsResponse>()
        compose.runOnIdle {
            backend.readCatalog = { gate.await() }
            model.onTapRetry()
            model.onTapRetry()
        }
        compose
            .onNodeWithTag(
                "subscriptionManage.retry",
            )
            .assertDoesNotExist()
        compose.runOnIdle {
            assertEquals(
                2,
                backend.catalogCount,
            )
            gate.complete(
                backend.catalog,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SubscriptionManageActiveState
        }
        compose.runOnIdle {
            assertNull(
                (model.state.value as SubscriptionManageActiveState)
                    .planTitle,
            )
            assertEquals(
                status,
                fixture.subscription.status,
            )
            model.onDisappear()
        }
    }

    @Test
    fun missingTierFailsAndLiveStatusUpdatesRetainCatalogAndErrorContext() {
        val backend = backend()
        val fixture =
            fixture(
                backend,
            )
        val status = fixture.subscriptionStatus()
        backend.readStatus = { status }
        val catalog = backend.catalog
        backend.catalog =
            catalog.copy(
                tiers =
                    catalog.tiers.filter {
                        it.id != SubscriptionType.pro
                    },
            )
        val model =
            model(
                fixture,
            )
        render(
            model,
        )
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SubscriptionManageErrorState
        }
        compose.runOnIdle {
            backend.catalog = catalog
            model.onTapRetry()
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SubscriptionManageActiveState
        }
        compose.runOnIdle {
            backend.readStatus = { throw IOException() }
            model.onRefresh()
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SubscriptionManageErrorState
        }
        compose.runOnIdle {
            fixture.subscription.update(
                null,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            (model.state.value as? SubscriptionManageErrorState)?.previousState is
                SubscriptionManageInactiveState
        }
        compose.runOnIdle {
            val failed = model.state.value as SubscriptionManageErrorState
            assertEquals(
                catalog,
                failed.previousState!!.catalog,
            )
            assertEquals(
                2,
                backend.catalogCount,
            )
            model.onDisappear()
        }
    }

    @Test
    fun refreshRejectsLateResultsAfterBackAndRetainsLoadedContent() {
        val backend = backend()
        val fixture =
            fixture(
                backend,
            )
        val initial = fixture.subscriptionStatus()
        backend.readStatus = { initial }
        val model =
            model(
                fixture,
            )
        render(
            model,
        )
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SubscriptionManageActiveState
        }
        val gate = CompletableDeferred<SubscriptionStatus?>()
        compose.runOnIdle {
            backend.readStatus = {
                withContext(
                    NonCancellable,
                ) {
                    gate.await()
                }
            }
            model.onRefresh()
            model.onRefresh()
            assertTrue(
                model.state.value
                    is SubscriptionManageRefreshLoadingState,
            )
            assertEquals(
                2,
                backend.statusCount,
            )
            model.onTapBack()
            model.onDisappear()
            gate.complete(
                null,
            )
        }
        compose.waitForIdle()
        compose.runOnIdle {
            assertEquals(
                initial,
                fixture.subscription.status,
            )
            assertTrue(
                model.state.value
                    is SubscriptionManageActiveState,
            )
            assertEquals(
                ScreenType.scan,
                fixture.router.state.value.currentScreenEntry.route
                    .type,
            )
        }
    }

    @Test
    fun restorationUsesRootResultKeepsNoPurchasesNoticeAndRoutesRecoveryOnce() {
        val backend = backend()
        val fixture =
            fixture(
                backend,
            )
        var attempts = 0
        var strategy: SubscriptionRestoreStrategy =
            SubscriptionRestoreStrategy.Completed(
                false,
            )
        val gate = CompletableDeferred<Unit>()
        val model =
            SubscriptionManageViewModel(
                copyRecoveryKey = {},
                openMail = { _, _, _ -> },
                restorePurchases = {
                    attempts++
                    gate.await()
                    strategy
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
            )
        render(
            model,
        )
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SubscriptionManageInactiveState
        }
        compose.runOnIdle {
            model.onTapRestore()
            model.onTapRestore()
        }
        compose.waitUntil(
            5000,
        ) {
            attempts == 1
        }
        compose.runOnIdle {
            gate.complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            (model.state.value as? SubscriptionManageInactiveState)?.notice != null
        }
        compose.runOnIdle {
            assertEquals(
                1,
                backend.catalogCount,
            )
            strategy = SubscriptionRestoreStrategy.RecoveryKeyRequired
            model.onTapRestore()
        }
        compose.waitUntil(
            5000,
        ) {
            fixture.router.state.value.currentScreenEntry.route.type ==
                ScreenType.subscriptionRecovery
        }
        compose.runOnIdle {
            assertEquals(
                2,
                attempts,
            )
            model.onDisappear()
        }
    }

    @Test
    fun recoveryKeyCopyIsSerializedWithoutLoadingAndFailureKeepsCatalog() {
        val backend = backend()
        val fixture =
            fixture(
                backend,
            )
        val key = CompletableDeferred<String>()
        backend.readRecoveryKey = { key.await() }
        val copied = mutableListOf<String>()
        val mail = mutableListOf<List<String>>()
        val model =
            SubscriptionManageViewModel(
                copyRecoveryKey = {
                    copied.add(
                        it,
                    )
                },
                openMail = { subject, body, recipient ->
                    mail.add(
                        listOf(
                            subject,
                            body,
                            recipient,
                        ),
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
                restorePurchases = fixture.onRestorePurchases,
            )
        render(
            model,
        )
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SubscriptionManageInactiveState
        }
        compose.runOnIdle {
            model.onTapCopyRecoveryKey()
            model.onTapCopyRecoveryKey()
            assertTrue(
                model.state.value
                    is SubscriptionManageInactiveState,
            )
            assertFalse(
                model.isProcessing,
            )
            key.complete(
                "recovery-key",
            )
        }
        compose.waitUntil(
            5000,
        ) {
            copied.size == 1
        }
        compose.runOnIdle {
            model.onTapSupport()
            assertEquals(
                fixture.l10n[
                        com.medical.doglyad.ai.application.l10n.L10NKey
                            .subscriptionManageTitle],
                mail.single()[0],
            )
            assertEquals(
                "",
                mail.single()[1],
            )
            assertEquals(
                fixture.container.applicationConfig
                    .contactEmail,
                mail.single()[2],
            )
            backend.readRecoveryKey = { throw IOException() }
            model.onTapCopyRecoveryKey()
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SubscriptionManageErrorState
        }
        compose.runOnIdle {
            assertNotNull(
                (model.state.value as SubscriptionManageErrorState)
                    .previousState,
            )
            model.onDisappear()
        }
    }

    @Test
    fun activePlanChangeUsesConfirmationInactivePlanOpensCatalogAndAppleUsesSupport() {
        val backend = backend()
        val fixture =
            fixture(
                backend,
            )
        val active =
            fixture.subscriptionStatus(
                source = SubscriptionSource.apple,
            )
        backend.readStatus = { active }
        var supports = 0
        val model =
            SubscriptionManageViewModel(
                copyRecoveryKey = {},
                openMail = { _, _, _ -> supports++ },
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
            model.state.value is SubscriptionManageActiveState
        }
        compose.runOnIdle {
            assertFalse(
                model.isManageAvailable,
            )
            model.onTapRefund()
            assertEquals(
                1,
                supports,
            )
            model.onTapChangeType()
            val args =
                fixture.router.state.value.sheetEntry!!.route.arguments
                    as SubscriptionChangeArguments
            assertEquals(
                SubscriptionSource.apple,
                args.source,
            )
            val confirmation =
                SubscriptionChangeViewModel(
                    arguments = args,
                    container = fixture.container,
                    router = fixture.router,
                    getSettingsAI = fixture.getSettingsAI,
                    getSubscriptionStatus =
                        fixture.getSubscriptionStatus,
                    observeSubscriptionStatus =
                        fixture.observeSubscriptionStatus,
                    onSubscriptionStatusUpdated =
                        fixture.onSubscriptionStatusUpdated,
                    onRefreshSubscriptionStatus =
                        fixture.onRefreshSubscriptionStatus,
                )
            confirmation.onTapConfirm()
            confirmation.onTapConfirm()
            assertNull(
                fixture.router.state.value.sheetEntry,
            )
            assertEquals(
                2,
                fixture.router.state.value.screenEntries.size,
            )
            assertEquals(
                ScreenType.subscriptionPaywall,
                fixture.router.state.value.currentScreenEntry.route
                    .type,
            )
            fixture.router.pop()
            fixture.subscription.update(
                null,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SubscriptionManageInactiveState
        }
        compose.runOnIdle {
            model.onTapChangeType()
            assertNull(
                fixture.router.state.value.sheetEntry,
            )
            assertEquals(
                ScreenType.subscriptionPaywall,
                fixture.router.state.value.currentScreenEntry.route
                    .type,
            )
            model.onDisappear()
        }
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
                        ScreenType.subscriptionManage,
                    ),
                )
            }

    private fun model(
        fixture: AndroidTestModuleFactory,
    ): SubscriptionManageViewModel =
        SubscriptionManageViewModel(
            copyRecoveryKey = {},
            openMail = { _, _, _ -> },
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

    private fun render(
        model: SubscriptionManageViewModel,
    ) {
        compose.setContent {
            DThemeWrapperModifier {
                DisposableEffect(
                    model,
                ) {
                    model.onAppear()
                    onDispose { model.onDisappear() }
                }
                SubscriptionManageScreenView(
                    model,
                )
            }
        }
    }
}
