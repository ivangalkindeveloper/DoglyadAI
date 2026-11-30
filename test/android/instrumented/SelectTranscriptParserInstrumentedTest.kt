package com.medical.doglyad.ai.tests

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.domain.TranscriptParserType
import com.medical.doglyad.ai.module.selecttranscriptparser.*
import com.medical.doglyad.ai.ui.DThemeWrapperModifier
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class SelectTranscriptParserInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()

    @Test
    fun serverStaysSelectableWhileLocalAvailabilityIsPending() {
        val fixture =
            AndroidTestModuleFactory(
                InstrumentationRegistry.getInstrumentation()
                    .context,
            )
        val availability = CompletableDeferred<Boolean>()
        var selected: TranscriptParserType? = null
        val model =
            SelectTranscriptParserViewModel(
                arguments =
                    SelectTranscriptParserArguments(
                        TranscriptParserType.server,
                    ) {
                        selected = it
                    },
                getGeminiNanoAvailability = {
                    availability.await()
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
                SelectTranscriptParserBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle { model.onAppear() }
        compose
            .onNodeWithTag(
                "selectTranscriptParser.geminiNano",
            )
            .assertIsNotEnabled()
        compose
            .onNodeWithTag(
                "selectTranscriptParser.server",
            )
            .assertIsEnabled()
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            selected == TranscriptParserType.server
        }
        compose.runOnIdle { model.onDisappear() }
    }

    @Test
    fun selectionRechecksAvailabilityAndNeverReplacesLocalWithServer() {
        val fixture =
            AndroidTestModuleFactory(
                InstrumentationRegistry.getInstrumentation()
                    .context,
            )
        var isAvailable = true
        var selectionCount = 0
        val model =
            SelectTranscriptParserViewModel(
                arguments =
                    SelectTranscriptParserArguments(
                        TranscriptParserType.server,
                    ) {
                        selectionCount++
                    },
                getGeminiNanoAvailability = { isAvailable },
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
                SelectTranscriptParserBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle { model.onAppear() }
        compose.waitUntil(
            5000,
        ) {
            model.state.value.isGeminiNanoAvailable
        }
        compose
            .onNodeWithTag(
                "selectTranscriptParser.geminiNano",
            )
            .assertIsEnabled()
        compose.runOnIdle { isAvailable = false }
        compose
            .onNodeWithTag(
                "selectTranscriptParser.geminiNano",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            !model.state.value.isGeminiNanoAvailable
        }
        assertEquals(
            0,
            selectionCount,
        )
        compose
            .onNodeWithTag(
                "selectTranscriptParser.geminiNano",
            )
            .assertIsNotEnabled()
        compose.runOnIdle { model.onDisappear() }
    }

    @Test
    fun disappearedSheetIgnoresNonCancellableAvailabilityResult() {
        val fixture =
            AndroidTestModuleFactory(
                InstrumentationRegistry.getInstrumentation()
                    .context,
            )
        val availability = CompletableDeferred<Boolean>()
        val started = CompletableDeferred<Unit>()
        val finished = CompletableDeferred<Unit>()
        val model =
            SelectTranscriptParserViewModel(
                arguments =
                    SelectTranscriptParserArguments(
                        TranscriptParserType.server,
                    ) {
                        error(
                            "No selection",
                        )
                    },
                getGeminiNanoAvailability = {
                    started.complete(
                        Unit,
                    )
                    val result =
                        withContext(
                            NonCancellable,
                        ) {
                            availability.await()
                        }
                    finished.complete(
                        Unit,
                    )
                    result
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
                SelectTranscriptParserBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle { model.onAppear() }
        compose.waitUntil(
            5000,
        ) {
            started.isCompleted
        }
        compose.runOnIdle {
            model.onDisappear()
            availability.complete(
                true,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            finished.isCompleted
        }
        compose.runOnIdle {
            assertFalse(
                model.state.value.isGeminiNanoAvailable,
            )
        }
    }
}
