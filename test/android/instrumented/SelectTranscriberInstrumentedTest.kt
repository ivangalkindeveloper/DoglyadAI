package com.medical.doglyad.ai.tests

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.router.SheetType
import com.medical.doglyad.ai.domain.TranscriberType
import com.medical.doglyad.ai.module.selecttranscriber.*
import com.medical.doglyad.ai.speech.DSpeechEngine
import com.medical.doglyad.ai.ui.*
import io.ivangalkindeveloper.router.RouteSheet
import java.io.IOException
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class SelectTranscriberInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun serverRemainsAvailableDuringTheDeviceCheckAndAnUnavailableEngineIsNeverSelected() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val gate = CompletableDeferred<DSpeechEngine?>()
        var engine: DSpeechEngine? = DSpeechEngine.speechRecognizer
        var checks = 0
        var selections = 0
        val model =
            SelectTranscriberViewModel(
                arguments =
                    SelectTranscriberArguments(
                        TranscriberType.tOne,
                    ) {
                        selections++
                    },
                getIsWhisperKitAvailable = { false },
                getAvailableAndroidEngine = {
                    checks++
                    if (checks == 1) gate.await() else engine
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
                SelectTranscriberBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle { model.onAppear() }
        compose
            .onNodeWithTag(
                "selectTranscriber.tOne",
            )
            .assertIsEnabled()
        compose
            .onNodeWithTag(
                "selectTranscriber.speechRecognizer",
            )
            .assertDoesNotExist()
        compose.runOnIdle {
            gate.complete(
                DSpeechEngine.speechRecognizer,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value.options.contains(
                TranscriberType.speechRecognizer,
            )
        }
        compose.runOnIdle { engine = null }
        compose
            .onNodeWithTag(
                "selectTranscriber.speechRecognizer",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            !model.state.value.options.contains(
                TranscriberType.speechRecognizer,
            )
        }
        compose.runOnIdle {
            assertEquals(
                0,
                selections,
            )
            model.onDisappear()
        }
    }

    @Test
    fun failedSelectionKeepsTheSheetUsableAndRetryDismissesOnlyAfterSaving() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val gate = CompletableDeferred<Unit>()
        var writes = 0
        val model =
            SelectTranscriberViewModel(
                arguments =
                    SelectTranscriberArguments(
                        TranscriberType.speechRecognizer,
                    ) {
                        writes++
                        if (writes == 1)
                            throw IOException(
                                "Disk",
                            )
                        gate.await()
                    },
                getIsWhisperKitAvailable = { false },
                getAvailableAndroidEngine = {
                    DSpeechEngine.speechRecognizer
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
                SelectTranscriberBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            fixture.router.push(
                RouteSheet(
                    SheetType.selectTranscriber,
                ),
            )
            model.onAppear()
            model.onSelect(
                TranscriberType.tOne,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            fixture.messager.message.value != null
        }
        compose.runOnIdle {
            assertNotNull(
                fixture.router.sheet,
            )
            model.onSelect(
                TranscriberType.tOne,
            )
            model.onSelect(
                TranscriberType.tOne,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            writes == 2
        }
        compose
            .onNodeWithTag(
                "selectTranscriber.tOne",
            )
            .assertIsEnabled()
        compose.runOnIdle {
            assertNotNull(
                fixture.router.sheet,
            )
            gate.complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            fixture.router.sheet == null
        }
        compose.runOnIdle {
            assertEquals(
                2,
                writes,
            )
            model.onDisappear()
        }
    }

    @Test
    fun disappearedSheetRejectsTheOldDeviceAvailabilityResult() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val gate = CompletableDeferred<Unit>()
        val started = CompletableDeferred<Unit>()
        val finished = CompletableDeferred<Unit>()
        val model =
            SelectTranscriberViewModel(
                arguments =
                    SelectTranscriberArguments(
                        TranscriberType.tOne,
                    ) {},
                getIsWhisperKitAvailable = { false },
                getAvailableAndroidEngine = {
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
                    DSpeechEngine.speechRecognizer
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
                SelectTranscriberBottomSheetView(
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
                listOf(
                    TranscriberType.tOne,
                ),
                model.state.value.options,
            )
        }
    }
}
