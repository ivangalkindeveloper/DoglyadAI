package com.medical.doglyad.ai.tests

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.lifecycle.ViewModelStore
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.root.*
import com.medical.doglyad.ai.core.initialization.*
import com.medical.doglyad.ai.ui.DThemeWrapperModifier
import io.ivangalkindeveloper.dependencyinitializer.*
import java.io.IOException
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class InitializationInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun retryKeepsTheErrorScreenAndOneAppearanceWhileRejectingDuplicateInitialization() {
        val gate = CompletableDeferred<Unit>()
        val events = mutableListOf<Pair<String, Map<String, Any>>>()
        val analytics =
            AnalyticsManager(
                logEvent = { event, parameters ->
                    events.add(
                        event to parameters,
                    )
                },
            )
        var attempts = 0
        val model =
            ApplicationRootViewModel(
                createProcess = {
                    makeProcess().also { it.analytics = analytics }
                },
                stepSets =
                    listOf(
                        StepSet(
                            async =
                                listOf(
                                    AsyncInitializationStep(
                                        title =
                                            "Controlled failure",
                                    ) { _: InitializationProcess ->
                                        attempts++
                                        if (attempts == 1)
                                            throw InitializationError.noInternetConnection
                                        gate.await()
                                        throw InitializationError
                                            .serviceUnavailable(
                                                "support@example.invalid",
                                            )
                                    },
                                ),
                        ),
                    ),
            )
        val store =
            ViewModelStore().also {
                it.put(
                    "root",
                    model,
                )
            }
        compose.setContent {
            DThemeWrapperModifier {
                ApplicationRootView(
                    model,
                )
            }
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is ApplicationRootErrorState
        }
        compose
            .onNodeWithTag(
                "initialization.retry",
            )
            .assertIsDisplayed()
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            attempts == 2
        }
        compose.runOnIdle {
            model.initialize()
            model.retryInitialization()
            assertEquals(
                2,
                attempts,
            )
            val loading = model.state.value as ApplicationRootLoadingState
            assertEquals(
                ApplicationRootViewType.error,
                loading.id,
            )
            assertEquals(
                InitializationError.noInternetConnection,
                loading.previousFailure?.error,
            )
        }
        compose
            .onNodeWithTag(
                "application.splash",
            )
            .assertDoesNotExist()
        compose
            .onNodeWithTag(
                "initialization.retry",
            )
            .assertIsDisplayed()
            .assertIsEnabled()
        compose.runOnIdle {
            assertEquals(
                1,
                events.count { it.first == "screen_view" },
            )
            gate.complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            (model.state.value as? ApplicationRootErrorState)?.error is
                InitializationError.serviceUnavailable
        }
        compose
            .onNodeWithTag(
                "initialization.retry",
            )
            .assertDoesNotExist()
        compose
            .onNodeWithText(
                "support@example.invalid",
            )
            .assertIsDisplayed()
        compose.runOnIdle {
            assertEquals(
                2,
                events.count { it.first == "screen_view" },
            )
            store.clear()
        }
    }

    @Test
    fun cancellationRejectsALateNonCooperativeFailure() {
        val gate = CompletableDeferred<Unit>()
        var isStarted = false
        var isReturned = false
        val model =
            ApplicationRootViewModel(
                createProcess = ::makeProcess,
                stepSets =
                    listOf(
                        StepSet(
                            async =
                                listOf(
                                    AsyncInitializationStep(
                                        title =
                                            "Late callback",
                                    ) { _: InitializationProcess ->
                                        isStarted = true
                                        withContext(
                                            NonCancellable,
                                        ) {
                                            gate.await()
                                            isReturned = true
                                        }
                                        throw IOException(
                                            "must never become a visible initialization error",
                                        )
                                    },
                                ),
                        ),
                    ),
            )
        val store =
            ViewModelStore().also {
                it.put(
                    "root",
                    model,
                )
            }
        compose.setContent {}
        compose.runOnIdle { model.initialize() }
        compose.waitUntil(
            5000,
        ) {
            isStarted
        }
        compose.runOnIdle {
            store.clear()
            gate.complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            isReturned
        }
        compose.waitForIdle()
        compose.runOnIdle {
            assertTrue(
                model.state.value
                    is ApplicationRootLoadingState,
            )
        }
    }

    @Test
    fun processCreationAndContainerFailuresLeaveLoadingAndAllowRetry() {
        var creations = 0
        val model =
            ApplicationRootViewModel(
                createProcess = {
                    creations++
                    if (creations == 1)
                        throw IOException(
                            "construction failure",
                        )
                    makeProcess()
                },
                stepSets =
                    listOf(
                        StepSet(
                            sync =
                                listOf(
                                    SyncInitializationStep(
                                        title =
                                            "Empty process",
                                    ) { _: InitializationProcess ->
                                    },
                                ),
                        ),
                    ),
            )
        val store =
            ViewModelStore().also {
                it.put(
                    "root",
                    model,
                )
            }
        compose.setContent {}
        compose.runOnIdle { model.initialize() }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is ApplicationRootErrorState
        }
        compose.runOnIdle { model.retryInitialization() }
        compose.waitUntil(
            5000,
        ) {
            (model.state.value as? ApplicationRootErrorState)?.error is
                UninitializedPropertyAccessException
        }
        compose.runOnIdle {
            assertEquals(
                2,
                creations,
            )
            store.clear()
        }
    }

    private fun makeProcess(): InitializationProcess =
        InitializationProcess(
            context,
            { false },
            { false },
        )
}
