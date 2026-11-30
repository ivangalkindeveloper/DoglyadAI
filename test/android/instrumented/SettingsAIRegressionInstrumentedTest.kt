package com.medical.doglyad.ai.tests

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.module.settingsai.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class SettingsAIRegressionInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val fixture =
        AndroidTestModuleFactory(
                InstrumentationRegistry.getInstrumentation()
                    .context,
            )
            .also {
                it.subscription.update(
                    it.subscriptionStatus(),
                )
            }
    private var model by
        mutableStateOf(
            makeModel(),
        )

    @Test
    fun rejectsTemperatureAboveTwo() {
        assertRejected(
            "settingsAI.temperature",
            "2.1",
            L10NKey
                .errorInvalidSettingsAITemperatureDescription,
        )
        RegressionCapture.save(
            compose,
            "SettingsAI-temperature-high",
        )
    }

    @Test
    fun rejectsZeroMaxTokens() {
        assertRejected(
            "settingsAI.maxTokens",
            "0",
            L10NKey
                .errorInvalidSettingsAIMaxTokensDescription,
        )
        RegressionCapture.save(
            compose,
            "SettingsAI-tokens-zero",
        )
    }

    @Test
    fun rejectsMoreThan4096Tokens() {
        assertRejected(
            "settingsAI.maxTokens",
            "4097",
            L10NKey
                .errorInvalidSettingsAIMaxTokensDescription,
        )
        RegressionCapture.save(
            compose,
            "SettingsAI-tokens-high",
        )
    }

    @Test
    fun savesAndReopensTheMinimumGenerationParameters() {
        saveParameters(
            "0",
            1,
        )
        RegressionCapture.save(
            compose,
            "SettingsAI-parameters-0-1",
        )
    }

    @Test
    fun savesAndReopensTheIntermediateGenerationParameters() {
        saveParameters(
            "0.7",
            1024,
        )
        RegressionCapture.save(
            compose,
            "SettingsAI-parameters-0_7-1024",
        )
    }

    @Test
    fun savesAndReopensTheMaximumGenerationParameters() {
        saveParameters(
            "2",
            4096,
        )
        RegressionCapture.save(
            compose,
            "SettingsAI-parameters-2-4096",
        )
    }

    @Test
    fun disablesMarkdownAndReopensTheSavedChoice() {
        saveMarkdown(
            false,
        )
        RegressionCapture.save(
            compose,
            "SettingsAI-markdown-false",
        )
    }

    @Test
    fun enablesMarkdownAndReopensTheSavedChoice() {
        saveMarkdown(
            true,
        )
        RegressionCapture.save(
            compose,
            "SettingsAI-markdown-true",
        )
    }

    @Test
    fun failedTemperatureWriteKeepsTheEditAndRetryPersistsIt() {
        val baseline = fixture.getSettingsAI()
        runBlocking {
            fixture.onSettingsSaved(
                baseline.transcriberType,
                baseline.transcriptParserType,
                true,
                0.5,
                1024,
            )
        }
        var writes = 0
        model =
            SettingsAIViewModel(
                    onSettingsSaved = { transcriber, parser, markdown, temperature, tokens ->
                        if (++writes == 1)
                            throw java.io.IOException(
                                "Test write failure",
                            )
                        fixture.onSettingsSaved(
                            transcriber,
                            parser,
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
                .also {
                    it.onSubscriptionChanged(
                        fixture.subscriptionStatus(),
                    )
                }
        openSettings()
        field(
                "settingsAI.temperature",
            )
            .performTextReplacement(
                "0.7",
            )
        compose
            .onNodeWithTag(
                "settingsAI.save",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            model.state.value is SettingsAIErrorState
        }
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertIsDisplayed()
        field(
                "settingsAI.temperature",
            )
            .assertTextContains(
                "0.7",
            )
        assertEquals(
            0.5,
            runBlocking { fixture.container.settingsAIRepository.getSettings() }
                ?.temperature,
        )
        RegressionCapture.save(
            compose,
            "SettingsAI-save-failed",
        )
        compose
            .onNodeWithTag(
                "settingsAI.save",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            fixture.getSettingsAI().temperature == 0.7
        }
        compose
            .onNodeWithTag(
                "message.success",
                useUnmergedTree = true,
            )
            .assertIsDisplayed()
        compose.runOnIdle {
            fixture.messager.hide()
            model = makeModel()
        }
        field(
                "settingsAI.temperature",
            )
            .assertTextContains(
                "0.7",
            )
        assertEquals(
            0.7,
            runBlocking { fixture.container.settingsAIRepository.getSettings() }
                ?.temperature,
        )
        assertEquals(
            2,
            writes,
        )
        RegressionCapture.save(
            compose,
            "SettingsAI-save-retried",
        )
    }

    private fun makeModel(): SettingsAIViewModel =
        SettingsAIViewModel(
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                onNeuralModelSelected =
                    fixture.onNeuralModelSelected,
                onSettingsSaved = fixture.onSettingsSaved,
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
            .also {
                it.onSubscriptionChanged(
                    fixture.subscriptionStatus(),
                )
            }

    private fun openSettings() {
        compose.setContent {
            key(
                model,
            ) {
                RegressionScreen(
                    fixture,
                ) {
                    SettingsAIScreenView(
                        model,
                    )
                }
            }
        }
    }

    private fun field(
        tag: String,
    ): SemanticsNodeInteraction {
        compose
            .onNode(
                hasScrollToIndexAction(),
            )
            .performScrollToNode(
                hasTestTag(
                    tag,
                ),
            )
        return compose.onNodeWithTag(
            tag,
        )
    }

    private fun assertRejected(
        tag: String,
        value: String,
        error: L10NKey,
    ) {
        openSettings()
        field(
                tag,
            )
            .performTextReplacement(
                value,
            )
        compose
            .onNodeWithTag(
                "settingsAI.save",
            )
            .performClick()
        compose
            .onNodeWithText(
                fixture.l10n[error],
            )
            .assertIsDisplayed()
        compose
            .onNodeWithTag(
                tag,
            )
            .assertTextContains(
                value,
            )
        assertNull(
            runBlocking {
                fixture.container.settingsAIRepository.getSettings()
            },
        )
    }

    private fun saveParameters(
        temperature: String,
        tokens: Int,
    ) {
        openSettings()
        field(
                "settingsAI.temperature",
            )
            .performTextReplacement(
                temperature,
            )
        compose
            .onNodeWithTag(
                "settingsAI.temperature",
            )
            .assertIsFocused()
            .performImeAction()
        compose.waitUntil(
            5000,
        ) {
            compose
                .onAllNodes(
                    hasTestTag(
                        "settingsAI.maxTokens",
                    ) and isFocused(),
                )
                .fetchSemanticsNodes()
                .size == 1
        }
        compose
            .onNodeWithTag(
                "settingsAI.maxTokens",
            )
            .assertIsDisplayed()
            .assertIsEnabled()
            .performTextReplacement(
                tokens.toString(),
            )
        saveAndReopen()
        val settings = runBlocking {
            requireNotNull(
                fixture.container.settingsAIRepository
                    .getSettings(),
            )
        }
        assertEquals(
            temperature.toDouble(),
            settings.temperature!!,
            0.0,
        )
        assertEquals(
            tokens,
            settings.maxTokens,
        )
        field(
                "settingsAI.temperature",
            )
            .assertIsDisplayed()
        assertEquals(
            temperature.toDouble(),
            model.temperatureTextController.text.toDouble(),
            0.0,
        )
        field(
                "settingsAI.maxTokens",
            )
            .assertIsDisplayed()
            .assertTextContains(
                tokens.toString(),
            )
    }

    private fun saveMarkdown(
        isEnabled: Boolean,
    ) {
        val current = fixture.getSettingsAI()
        runBlocking {
            fixture.onSettingsSaved(
                current.transcriberType,
                current.transcriptParserType,
                !isEnabled,
                current.temperature,
                current.maxTokens,
            )
        }
        model = makeModel()
        openSettings()
        val toggle =
            field(
                "settingsAI.markdown",
            )
        if (isEnabled) toggle.assertIsNotSelected() else toggle.assertIsSelected()
        toggle.performClick()
        saveAndReopen()
        val saved = runBlocking {
            requireNotNull(
                fixture.container.settingsAIRepository
                    .getSettings(),
            )
        }
        assertEquals(
            isEnabled,
            saved.isMarkdown,
        )
        val restored =
            field(
                    "settingsAI.markdown",
                )
                .assertIsDisplayed()
        if (isEnabled) restored.assertIsSelected() else restored.assertIsNotSelected()
    }

    private fun saveAndReopen() {
        compose
            .onNodeWithTag(
                "settingsAI.save",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            fixture.messager.message.value?.type == com.medical.doglyad.ai.ui.DMessageType.success
        }
        compose.runOnIdle {
            model.onDisappear()
            fixture.messager.hide()
            model = makeModel()
        }
    }
}
