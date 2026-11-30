package com.medical.doglyad.ai.tests

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.selectneuralmodel.*
import com.medical.doglyad.ai.ui.DThemeWrapperModifier
import io.ivangalkindeveloper.router.RouteSheet
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class SelectNeuralModelInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().context

    @Test
    fun selectionFailurePreservesCurrentValueAndTheSheetCanRetry() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val models =
            fixture.container.ultrasoundExaminationNeuralModels.filter {
                it.entitlement == SubscriptionType.base &&
                    it.accessibility == UltrasoundExaminationNeuralModelAccessibility.available
            }
        val current =
            models
                .first()
                .copy(
                    id = "previous",
                )
        val next = models.first()
        var attempts = 0
        var isFailure = true
        val model =
            SelectNeuralModelViewModel(
                arguments =
                    SelectNeuralModelArguments(
                        current,
                    ) {
                        attempts++
                        if (isFailure)
                            throw java.io.IOException(
                                "locked",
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
            )
        compose.setContent {
            DThemeWrapperModifier {
                SelectNeuralModelBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            fixture.router.push(
                RouteSheet(
                    SheetType.selectNeuralModel,
                ),
            )
            model.onModelTap(
                next,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            attempts == 1
        }
        compose.runOnIdle {
            assertEquals(
                current,
                model.state.value.currentValue,
            )
            assertNotNull(
                fixture.router.state.value.sheetEntry,
            )
            isFailure = false
            model.onModelTap(
                next,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value.currentValue == next
        }
        assertEquals(
            2,
            attempts,
        )
        assertNull(
            fixture.router.state.value.sheetEntry,
        )
    }

    @Test
    fun proModelRoutesToPaywallWithoutSelectingOrWritingIt() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val next =
            fixture.container.ultrasoundExaminationNeuralModels.first {
                it.entitlement == SubscriptionType.pro &&
                    it.accessibility == UltrasoundExaminationNeuralModelAccessibility.available
            }
        var writes = 0
        val model =
            SelectNeuralModelViewModel(
                arguments =
                    SelectNeuralModelArguments(
                        null,
                    ) {
                        writes++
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
                SelectNeuralModelBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            fixture.router.push(
                RouteSheet(
                    SheetType.selectNeuralModel,
                ),
            )
            assertTrue(
                model.isProBadgeVisible(
                    next,
                ),
            )
            model.onModelTap(
                next,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            fixture.router.state.value.screenEntries.isNotEmpty()
        }
        compose.runOnIdle {
            assertEquals(
                0,
                writes,
            )
            assertNull(
                model.state.value.currentValue,
            )
            assertNull(
                fixture.router.state.value.sheetEntry,
            )
            assertEquals(
                ScreenType.subscriptionPaywall,
                fixture.router.state.value.screenEntries
                    .last()
                    .route
                    .type,
            )
        }
    }

    @Test
    fun disabledModelsNeverReachTheSelectionCallback() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        var writes = 0
        val current = fixture.container.ultrasoundExaminationNeuralModels.first()
        val model =
            SelectNeuralModelViewModel(
                arguments =
                    SelectNeuralModelArguments(
                        current,
                    ) {
                        writes++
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
        compose.setContent {}
        compose.runOnIdle {
            for (availability in
                listOf(
                    UltrasoundExaminationNeuralModelAccessibility
                        .comingSoon,
                    UltrasoundExaminationNeuralModelAccessibility
                        .unavailable,
                )) {
                val next =
                    current.copy(
                        accessibility = availability,
                    )
                assertFalse(
                    model.isSelectionEnabled(
                        next,
                    ),
                )
                model.onModelTap(
                    next,
                )
            }
            assertTrue(
                model.isSelected(
                    current,
                ),
            )
            assertEquals(
                0,
                writes,
            )
        }
    }

    @Test
    fun lateWriteAfterClosingCannotChangeSelectionOrDismissANewerSheet() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val next =
            fixture.container.ultrasoundExaminationNeuralModels.first {
                it.entitlement == SubscriptionType.base &&
                    it.accessibility == UltrasoundExaminationNeuralModelAccessibility.available
            }
        val gate = CompletableDeferred<Unit>()
        val started = CompletableDeferred<Unit>()
        val finished = CompletableDeferred<Unit>()
        var writes = 0
        val model =
            SelectNeuralModelViewModel(
                arguments =
                    SelectNeuralModelArguments(
                        null,
                    ) {
                        writes++
                        started.complete(
                            Unit,
                        )
                        withContext(
                            NonCancellable,
                        ) {
                            gate.await()
                        }
                        finished.complete(
                            Unit,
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
            )
        compose.setContent {}
        compose.runOnIdle {
            fixture.router.push(
                RouteSheet(
                    SheetType.selectNeuralModel,
                ),
            )
            model.onModelTap(
                next,
            )
            model.onModelTap(
                next,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            started.isCompleted
        }
        compose.runOnIdle {
            model.onTapBack()
            model.onDisappear()
            fixture.router.push(
                RouteSheet(
                    SheetType.selectTemplate,
                ),
            )
            gate.complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            finished.isCompleted
        }
        compose.runOnIdle {
            assertEquals(
                1,
                writes,
            )
            assertNull(
                model.state.value.currentValue,
            )
            assertEquals(
                SheetType.selectTemplate,
                fixture.router.state.value.sheetEntry
                    ?.route
                    ?.type,
            )
        }
    }
}
