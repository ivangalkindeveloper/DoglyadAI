package com.medical.doglyad.ai.tests

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.subscriptionautorenewaldisabling.*
import com.medical.doglyad.ai.module.subscriptionrecovery.*
import com.medical.doglyad.ai.ui.*
import io.ivangalkindeveloper.router.*
import java.io.IOException
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class SubscriptionFormsInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().context

    @Test
    fun recoveryTrimsCapturedInputRetainsControllerAndRetriesWithoutLosingLaterEdits() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        fixture.router.push(
            RouteScreen(
                ScreenType.subscriptionRecovery,
            ),
        )
        val gate = CompletableDeferred<SubscriptionStatus?>()
        val sent = mutableListOf<String>()
        var recovered = 0
        val model =
            SubscriptionRecoveryViewModel(
                arguments =
                    SubscriptionRecoveryArguments() {
                        assertEquals(
                            ScreenType.scan,
                            fixture.router.state.value.currentScreenEntry.route
                                .type,
                        )
                        assertNotNull(
                            fixture.subscription.status,
                        )
                        recovered++
                    },
                recover = { key ->
                    sent.add(
                        key,
                    )
                    if (sent.size == 1) gate.await() else fixture.subscriptionStatus()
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
        compose.setContent {
            DThemeWrapperModifier {
                SubscriptionRecoveryScreenView(
                    model,
                )
            }
        }
        val controller = model.recoveryTextController
        compose.runOnIdle {
            controller.setText(
                "  DEMO-KEY \n",
            )
            model.onFocusChanged(
                SubscriptionRecoveryFocus.key,
            )
            model.onTapRestore()
            model.onTapRestore()
            assertNull(
                model.focus,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            sent.size == 1
        }
        compose
            .onNodeWithTag(
                "subscriptionRecovery.restore",
            )
            .assertIsEnabled()
        compose.runOnIdle {
            controller.setText(
                "EDITED-KEY",
            )
            gate.completeExceptionally(
                IOException(),
            )
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SubscriptionRecoveryInitialState
        }
        compose.runOnIdle {
            assertSame(
                controller,
                model.recoveryTextController,
            )
            assertEquals(
                "EDITED-KEY",
                controller.text,
            )
            assertEquals(
                listOf(
                    "DEMO-KEY",
                ),
                sent,
            )
            model.onTapRestore()
        }
        compose.waitUntil(
            5000,
        ) {
            recovered == 1
        }
        compose.runOnIdle {
            assertEquals(
                listOf(
                    "DEMO-KEY",
                    "EDITED-KEY",
                ),
                sent,
            )
            model.onDisappear()
        }
    }

    @Test
    fun recoveryLateResultCannotPublishOrDismissAfterBackAndReappearanceRetainsInput() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        fixture.router.push(
            RouteScreen(
                ScreenType.subscriptionRecovery,
            ),
        )
        val gate = CompletableDeferred<SubscriptionStatus?>()
        var started = false
        var recovered = 0
        val model =
            SubscriptionRecoveryViewModel(
                arguments =
                    SubscriptionRecoveryArguments() {
                        recovered++
                    },
                recover = {
                    started = true
                    withContext(
                        NonCancellable,
                    ) {
                        gate.await()
                    }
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
        compose.setContent {
            DThemeWrapperModifier {
                SubscriptionRecoveryScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.recoveryTextController.setText(
                "retained",
            )
            model.onTapRestore()
        }
        compose.waitUntil(
            5000,
        ) {
            started
        }
        compose.runOnIdle {
            model.onTapBack()
            model.onDisappear()
            gate.complete(
                fixture.subscriptionStatus(),
            )
        }
        compose.waitForIdle()
        compose.runOnIdle {
            assertNull(
                fixture.subscription.status,
            )
            assertEquals(
                0,
                recovered,
            )
            assertTrue(
                model.state.value
                    is SubscriptionRecoveryInitialState,
            )
            assertEquals(
                "retained",
                model.recoveryTextController.text,
            )
            assertEquals(
                ScreenType.scan,
                fixture.router.state.value.currentScreenEntry.route
                    .type,
            )
        }
    }

    @Test
    fun renewalFailureCanRetrySuccessCallbackFollowsDismissalAndDuplicateTapsAreIgnored() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        fixture.router.push(
            RouteSheet(
                SheetType.subscriptionAutoRenewalDisabling,
            ),
        )
        val gate = CompletableDeferred<Unit>()
        var calls = 0
        var completed = 0
        val model =
            SubscriptionAutoRenewalDisablingViewModel(
                arguments =
                    SubscriptionAutoRenewalDisablingArguments() {
                        assertNull(
                            fixture.router.state.value
                                .sheetEntry,
                        )
                        completed++
                    },
                disableAutoRenewal = {
                    calls++
                    if (calls == 1) gate.await()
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
        compose.setContent {
            DThemeWrapperModifier {
                SubscriptionAutoRenewalDisablingBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.onTapConfirm()
            model.onTapConfirm()
        }
        compose.waitUntil(
            5000,
        ) {
            calls == 1
        }
        compose
            .onNodeWithTag(
                "subscriptionAutoRenewalDisabling.confirmation.action",
            )
            .assertIsEnabled()
        compose.runOnIdle {
            gate.completeExceptionally(
                IOException(),
            )
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SubscriptionAutoRenewalDisablingInitialState
        }
        compose.runOnIdle {
            assertEquals(
                0,
                completed,
            )
            assertNotNull(
                fixture.router.state.value.sheetEntry,
            )
            model.onTapConfirm()
        }
        compose.waitUntil(
            5000,
        ) {
            completed == 1
        }
        compose.runOnIdle {
            assertEquals(
                2,
                calls,
            )
            model.onDisappear()
        }
    }

    @Test
    fun cancelledRenewalRejectsLateSuccessCallback() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        fixture.router.push(
            RouteSheet(
                SheetType.subscriptionAutoRenewalDisabling,
            ),
        )
        val gate = CompletableDeferred<Unit>()
        var started = false
        var completed = 0
        val model =
            SubscriptionAutoRenewalDisablingViewModel(
                arguments =
                    SubscriptionAutoRenewalDisablingArguments() {
                        completed++
                    },
                disableAutoRenewal = {
                    started = true
                    withContext(
                        NonCancellable,
                    ) {
                        gate.await()
                    }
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
        compose.setContent {
            DThemeWrapperModifier {
                SubscriptionAutoRenewalDisablingBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle { model.onTapConfirm() }
        compose.waitUntil(
            5000,
        ) {
            started
        }
        compose.runOnIdle {
            model.onTapBack()
            model.onDisappear()
            gate.complete(
                Unit,
            )
        }
        compose.waitForIdle()
        compose.runOnIdle {
            assertEquals(
                0,
                completed,
            )
            assertNull(
                fixture.router.state.value.sheetEntry,
            )
        }
    }
}
