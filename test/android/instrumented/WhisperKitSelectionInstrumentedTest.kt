package com.medical.doglyad.ai.tests

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.domain.TranscriberType
import com.medical.doglyad.ai.module.selecttranscriber.*
import com.medical.doglyad.ai.speech.DSpeechEngine
import com.medical.doglyad.ai.ui.DThemeWrapperModifier
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class WhisperKitSelectionInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()

    @Test
    fun whisperKitSelectionDoesNotWaitForTheSystemRecognizer() {
        val fixture =
            AndroidTestModuleFactory(
                InstrumentationRegistry.getInstrumentation()
                    .targetContext,
            )
        val systemCheck = CompletableDeferred<DSpeechEngine?>()
        var selected: TranscriberType? = null
        val model =
            SelectTranscriberViewModel(
                container = fixture.container,
                router = fixture.router,
                arguments =
                    SelectTranscriberArguments(
                        TranscriberType.tOne,
                    ) {
                        selected = it
                    },
                messager = fixture.messager,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                getSettingsAI = fixture.getSettingsAI,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
                getAvailableAndroidEngine = {
                    systemCheck.await()
                },
                getIsWhisperKitAvailable = { true },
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
                "selectTranscriber.whisperKit",
            )
            .assertIsDisplayed()
            .assertIsEnabled()
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            selected == TranscriberType.whisperKit
        }
        compose.runOnIdle {
            assertFalse(
                systemCheck.isCompleted,
            )
            model.onDisappear()
        }
    }

    @Test
    fun unavailableWhisperKitCannotBeSavedFromAnOldOption() {
        val fixture =
            AndroidTestModuleFactory(
                InstrumentationRegistry.getInstrumentation()
                    .targetContext,
            )
        var isAvailable = true
        var selections = 0
        val model =
            SelectTranscriberViewModel(
                container = fixture.container,
                router = fixture.router,
                arguments =
                    SelectTranscriberArguments(
                        TranscriberType.tOne,
                    ) {
                        selections++
                    },
                messager = fixture.messager,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                getSettingsAI = fixture.getSettingsAI,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
                getAvailableAndroidEngine = { null },
                getIsWhisperKitAvailable = { isAvailable },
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
                "selectTranscriber.whisperKit",
            )
            .assertIsDisplayed()
        compose.runOnIdle { isAvailable = false }
        compose
            .onNodeWithTag(
                "selectTranscriber.whisperKit",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            TranscriberType.whisperKit !in model.state.value.options
        }
        compose
            .onNodeWithTag(
                "selectTranscriber.whisperKit",
            )
            .assertDoesNotExist()
        compose.runOnIdle {
            assertEquals(
                0,
                selections,
            )
            model.onDisappear()
        }
    }
}
