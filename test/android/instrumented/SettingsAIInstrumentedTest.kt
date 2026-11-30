package com.medical.doglyad.ai.tests

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.settingsai.*
import com.medical.doglyad.ai.ui.DThemeWrapperModifier
import io.ivangalkindeveloper.router.RouteScreen
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class SettingsAIInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().context

    private val pro =
        AndroidTestModuleFactory(
                context,
            )
            .subscriptionStatus(
                SubscriptionType.pro,
                SubscriptionSource.robokassa,
                "pro_monthly",
                null,
                true,
                availableCountPerDay = 10,
            )

    @Test
    fun numericValidationUsesTheSameBoundsAndFocusOrderAsIOS() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        var saves = 0
        val model =
            SettingsAIViewModel(
                onSettingsSaved = { _, _, _, _, _ ->
                    saves++
                },
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                onNeuralModelSelected =
                    fixture.onNeuralModelSelected,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
                getInitialNeuralModel = {
                    fixture.ultrasound.neuralModel
                },
                getInitialIsMarkdown = {
                    fixture.ultrasound.isMarkdown
                },
                getInitialTemperature = {
                    fixture.ultrasound.temperature
                },
                getInitialMaxTokens = {
                    fixture.ultrasound.maxTokens
                },
            )
        model.onSubscriptionChanged(
            pro,
        )
        compose.setContent {
            DThemeWrapperModifier {
                SettingsAIScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.temperatureTextController.restoreText(
                "2.01",
            )
            model.maxTokensTextController.restoreText(
                "4097",
            )
            model.onTapSave()
            assertEquals(
                SettingsAIFocus.temperature,
                model.focus,
            )
            assertEquals(
                0,
                saves,
            )
        }
        compose
            .onNodeWithTag(
                "settingsAI.temperature",
            )
            .performScrollTo()
            .assertIsFocused()
        compose
            .onNodeWithTag(
                "settingsAI.temperature",
            )
            .performTextReplacement(
                "0,3",
            )
        compose.runOnIdle {
            assertEquals(
                "0.3",
                model.temperatureTextController.text,
            )
            model.onTapSave()
            assertEquals(
                SettingsAIFocus.length,
                model.focus,
            )
            assertTrue(
                model.maxTokensTextController.isError,
            )
            model.maxTokensTextController.setText(
                "4096",
            )
            model.onTapToolbarUp()
            assertEquals(
                SettingsAIFocus.temperature,
                model.focus,
            )
            model.onSubmit()
            assertEquals(
                SettingsAIFocus.length,
                model.focus,
            )
            model.onTapSave()
        }
        compose.waitUntil(
            5000,
        ) {
            saves == 1
        }
        compose.runOnIdle { model.onDisappear() }
    }

    @Test
    fun losingEntitlementStopsEditingAndRetainsTheInitialPaidValuesOnSave() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        var saved: Triple<Boolean, Double?, Int?>? = null
        val model =
            SettingsAIViewModel(
                getInitialIsMarkdown = { false },
                getInitialTemperature = { .3 },
                getInitialMaxTokens = { 2048 },
                onSettingsSaved = { _, _, markdown, temperature, tokens ->
                    saved =
                        Triple(
                            markdown,
                            temperature,
                            tokens,
                        )
                },
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                onNeuralModelSelected =
                    fixture.onNeuralModelSelected,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
                getInitialNeuralModel = {
                    fixture.ultrasound.neuralModel
                },
            )
        model.onSubscriptionChanged(
            pro,
        )
        compose.setContent {
            DThemeWrapperModifier {
                SettingsAIScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.toggleIsMarkdown()
            model.temperatureTextController.setText(
                "9",
            )
            model.maxTokensTextController.setText(
                "9999",
            )
            model.onFocusChanged(
                SettingsAIFocus.temperature,
            )
            model.onSubscriptionChanged(
                null,
            )
            assertNull(
                model.focus,
            )
            assertTrue(
                model.focusList.isEmpty(),
            )
        }
        compose
            .onNodeWithTag(
                "settingsAI.temperature",
            )
            .performScrollTo()
            .assertIsNotEnabled()
        compose
            .onNodeWithTag(
                "settingsAI.save",
            )
            .assertIsEnabled()
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            saved != null
        }
        assertEquals(
            Triple(
                false,
                .3,
                2048,
            ),
            saved,
        )
    }

    @Test
    fun unavailableGeminiOpensTheSelectorWithoutSavingOrChangingParser() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        var checks = 0
        var saves = 0
        val model =
            SettingsAIViewModel(
                onSettingsSaved = { _, _, _, _, _ ->
                    saves++
                },
                isLocalParserAvailable = {
                    checks++
                    false
                },
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                onNeuralModelSelected =
                    fixture.onNeuralModelSelected,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
                getInitialNeuralModel = {
                    fixture.ultrasound.neuralModel
                },
                getInitialIsMarkdown = {
                    fixture.ultrasound.isMarkdown
                },
                getInitialTemperature = {
                    fixture.ultrasound.temperature
                },
                getInitialMaxTokens = {
                    fixture.ultrasound.maxTokens
                },
            )
        compose.setContent {}
        compose.runOnIdle {
            model.transcriberType = TranscriberType.speechRecognizer
            model.transcriptParserType = TranscriptParserType.geminiNano
            model.onTapSave()
        }
        compose.waitUntil(
            5000,
        ) {
            fixture.router.state.value.sheetEntry != null
        }
        compose.runOnIdle {
            assertEquals(
                1,
                checks,
            )
            assertEquals(
                0,
                saves,
            )
            assertEquals(
                TranscriptParserType.geminiNano,
                model.transcriptParserType,
            )
            assertEquals(
                SheetType.selectTranscriptParser,
                fixture.router.state.value.sheetEntry
                    ?.route
                    ?.type,
            )
            model.onDisappear()
        }
    }

    @Test
    fun tOneUsesServerWithoutOverwritingTheRememberedLocalParser() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        var parser: TranscriptParserType? = null
        val model =
            SettingsAIViewModel(
                onSettingsSaved = { _, value, _, _, _ ->
                    parser = value
                },
                isLocalParserAvailable = {
                    error(
                        "T-one must not check AICore",
                    )
                },
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                onNeuralModelSelected =
                    fixture.onNeuralModelSelected,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
                getInitialNeuralModel = {
                    fixture.ultrasound.neuralModel
                },
                getInitialIsMarkdown = {
                    fixture.ultrasound.isMarkdown
                },
                getInitialTemperature = {
                    fixture.ultrasound.temperature
                },
                getInitialMaxTokens = {
                    fixture.ultrasound.maxTokens
                },
            )
        compose.setContent {}
        compose.runOnIdle {
            model.transcriberType = TranscriberType.tOne
            model.transcriptParserType = TranscriptParserType.geminiNano
            assertFalse(
                model.isTranscriptParserSelectionEnabled,
            )
            assertEquals(
                TranscriptParserType.server,
                model.effectiveTranscriptParserType,
            )
            model.onTapSave()
        }
        compose.waitUntil(
            5000,
        ) {
            parser != null
        }
        assertEquals(
            TranscriptParserType.geminiNano,
            parser,
        )
    }

    @Test
    fun failedWriteKeepsControllersAndRetryUsesOnlyTheLatestInputs() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        var isFailure = true
        var attempts = 0
        var savedTemperature: Double? = null
        val model =
            SettingsAIViewModel(
                onSettingsSaved = { _, _, _, temperature, _ ->
                    attempts++
                    if (isFailure)
                        throw java.io.IOException(
                            "locked",
                        )
                    savedTemperature = temperature
                },
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                onNeuralModelSelected =
                    fixture.onNeuralModelSelected,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
                getInitialNeuralModel = {
                    fixture.ultrasound.neuralModel
                },
                getInitialIsMarkdown = {
                    fixture.ultrasound.isMarkdown
                },
                getInitialTemperature = {
                    fixture.ultrasound.temperature
                },
                getInitialMaxTokens = {
                    fixture.ultrasound.maxTokens
                },
            )
        model.onSubscriptionChanged(
            pro,
        )
        val controller = model.temperatureTextController
        compose.setContent {
            DThemeWrapperModifier {
                SettingsAIScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.temperatureTextController.setText(
                "0.4",
            )
            model.onTapSave()
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SettingsAIErrorState
        }
        compose
            .onNodeWithTag(
                "settingsAI.save",
            )
            .assertIsEnabled()
        compose.runOnIdle {
            assertSame(
                controller,
                model.temperatureTextController,
            )
            assertEquals(
                "0.4",
                controller.text,
            )
            isFailure = false
            controller.setText(
                "0.8",
            )
            model.onTapSave()
        }
        compose.waitUntil(
            5000,
        ) {
            savedTemperature == .8
        }
        assertEquals(
            2,
            attempts,
        )
    }

    @Test
    fun editsDuringWriteKeepTheScreenOpenAndDuplicateTapsDoNotWriteTwice() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val gate = CompletableDeferred<Unit>()
        var writes = 0
        var savedTemperature: Double? = null
        val model =
            SettingsAIViewModel(
                onSettingsSaved = { _, _, _, temperature, _ ->
                    writes++
                    gate.await()
                    savedTemperature = temperature
                },
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                onNeuralModelSelected =
                    fixture.onNeuralModelSelected,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
                getInitialNeuralModel = {
                    fixture.ultrasound.neuralModel
                },
                getInitialIsMarkdown = {
                    fixture.ultrasound.isMarkdown
                },
                getInitialTemperature = {
                    fixture.ultrasound.temperature
                },
                getInitialMaxTokens = {
                    fixture.ultrasound.maxTokens
                },
            )
        model.onSubscriptionChanged(
            pro,
        )
        compose.setContent {
            DThemeWrapperModifier {
                SettingsAIScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            fixture.router.push(
                RouteScreen(
                    ScreenType.settingsAI,
                ),
            )
            model.temperatureTextController.setText(
                "0.3",
            )
            model.onTapSave()
            model.onTapSave()
            model.temperatureTextController.setText(
                "0.9",
            )
        }
        compose
            .onNodeWithTag(
                "settingsAI.save",
            )
            .assertIsEnabled()
        compose.runOnIdle {
            gate.complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            savedTemperature != null
        }
        compose.runOnIdle {
            assertEquals(
                1,
                writes,
            )
            assertEquals(
                .3,
                savedTemperature!!,
                .0001,
            )
            assertEquals(
                "0.9",
                model.temperatureTextController.text,
            )
            assertEquals(
                1,
                fixture.router.state.value.screenEntries.size,
            )
        }
    }

    @Test
    fun disappearedScreenDiscardsLateAvailabilityAndDoesNotWrite() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val gate = CompletableDeferred<Boolean>()
        val started = CompletableDeferred<Unit>()
        val finished = CompletableDeferred<Unit>()
        var writes = 0
        val model =
            SettingsAIViewModel(
                onSettingsSaved = { _, _, _, _, _ ->
                    writes++
                },
                isLocalParserAvailable = {
                    started.complete(
                        Unit,
                    )
                    val result =
                        withContext(
                            NonCancellable,
                        ) {
                            gate.await()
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
                onNeuralModelSelected =
                    fixture.onNeuralModelSelected,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
                getInitialNeuralModel = {
                    fixture.ultrasound.neuralModel
                },
                getInitialIsMarkdown = {
                    fixture.ultrasound.isMarkdown
                },
                getInitialTemperature = {
                    fixture.ultrasound.temperature
                },
                getInitialMaxTokens = {
                    fixture.ultrasound.maxTokens
                },
            )
        compose.setContent {}
        compose.runOnIdle {
            model.transcriberType = TranscriberType.speechRecognizer
            model.transcriptParserType = TranscriptParserType.geminiNano
            model.onTapSave()
        }
        compose.waitUntil(
            5000,
        ) {
            started.isCompleted
        }
        compose.runOnIdle {
            model.onDisappear()
            gate.complete(
                true,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            finished.isCompleted
        }
        compose.runOnIdle {
            assertEquals(
                0,
                writes,
            )
            assertNull(
                fixture.router.state.value.sheetEntry,
            )
        }
    }
}
