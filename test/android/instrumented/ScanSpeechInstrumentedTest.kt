package com.medical.doglyad.ai.tests

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.analytics.AnalyticsManager
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.scanspeech.*
import com.medical.doglyad.ai.neuralmodel.*
import com.medical.doglyad.ai.speech.*
import com.medical.doglyad.ai.ui.DThemeWrapperModifier
import kotlinx.coroutines.*
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ScanSpeechInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()

    @Test
    fun openingDictationCreatesTheConfiguredRecorderAndLeavesTheInitialCheckingState() {
        val context = InstrumentationRegistry.getInstrumentation().context
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val model =
            ScanSpeechViewModel(
                arguments =
                    ScanSpeechArguments(
                        fixture.container.ultrasoundExaminationTypeGroups
                            .first()
                            .examinationTypes
                            .first(),
                    ) {
                        true
                    },
                context = context,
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
        compose.runOnIdle { model.onAppear() }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is ScanSpeechReadyState
        }
        compose.runOnIdle {
            assertTrue(
                model.speechController
                    is DSpeechControllerTOne,
            )
            model.onDisappear()
        }
    }

    @Test
    fun tOneUsesCombinedResponseAndRequiresReviewThenEditedTextIsParsedOnce() {
        val context = InstrumentationRegistry.getInstrumentation().context
        val response =
            Json.decodeFromString<
                UltrasoundAudioParseResponse
            >(
                """{"transcript":"Рост пациента 180 см","result":{"proposals":[{"fieldId":"patient_height_cm","value":180,"evidence":"Рост пациента 180 см","accuracy":"full"}]}}""",
            )
        var serverRequests = 0
        val events = mutableListOf<Pair<String, Map<String, Any>>>()
        lateinit var repository: SpeechReportRepositoryDouble
        val fixture =
            AndroidTestModuleFactory(
                context,
                analytics =
                    AnalyticsManager(
                        logEvent = { name, values ->
                            events.add(
                                name to values,
                            )
                        },
                    ),
                makeReportRepository = {
                    SpeechReportRepositoryDouble(
                            it,
                            response,
                        )
                        .also { repository = it }
                },
                parseTranscript = { _, _, _ ->
                    serverRequests++
                    response.result
                },
            )
        var applied = 0
        val controller = SpeechControllerDouble()
        val model =
            ScanSpeechViewModel(
                arguments =
                    ScanSpeechArguments(
                        fixture.container.ultrasoundExaminationTypeGroups
                            .first()
                            .examinationTypes
                            .first(),
                    ) {
                        applied += it.size
                        true
                    },
                context = context,
                speechController = controller,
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
        controller.finish = {
            val text =
                model.parseAudio(
                    byteArrayOf(
                        0,
                        1,
                    ),
                )
            DSpeechTranscript(
                text,
                text,
                fixture.l10n.locale,
                DSpeechEngine.tOne,
                DSpeechCompletion.finished,
            )
        }
        compose.setContent {
            DThemeWrapperModifier {
                ScanSpeechBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle { model.onAppear() }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is ScanSpeechReadyState
        }
        compose.runOnIdle {
            model.onTapSpeech()
            model.onTapSpeech()
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is ScanSpeechReviewProposalState
        }
        assertEquals(
            1,
            repository.audioRequests,
        )
        assertEquals(
            0,
            serverRequests,
        )
        assertEquals(
            0,
            applied,
        )
        compose
            .onNodeWithTag(
                "scanSpeech.apply",
            )
            .assertDoesNotExist()
        compose.runOnIdle {
            model.onTapBackToTranscript()
            model.transcriptTextController.setText(
                "Рост пациента 180 см.",
            )
            model.onTapContinue()
            model.onTapContinue()
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is ScanSpeechReviewProposalState
        }
        assertEquals(
            1,
            serverRequests,
        )
        assertEquals(
            1,
            repository.audioRequests,
        )
        compose.runOnIdle {
            model.onTapProposal(
                DNeuralUltrasoundVoiceFieldId.patientHeightCM,
            )
        }
        compose
            .onNodeWithTag(
                "scanSpeech.apply",
            )
            .assertIsEnabled()
            .performClick()
        compose.runOnIdle {
            assertEquals(
                1,
                applied,
            )
            assertEquals(
                listOf(
                    "stopped",
                    "recording",
                ),
                events
                    .filter { it.second["button"] == "speech_toggle" }
                    .map { it.second["source"] },
            )
            assertEquals(
                1,
                events.count {
                    it.second["action"] == "voice_transcript_edited"
                },
            )
            val generated = events.filter { it.second["action"] == "voice_proposals_generated" }
            assertEquals(
                2,
                generated.size,
            )
            assertTrue(
                generated.all {
                    (it.second["duration_ms"] as Long) >= 0L && it.second["item_count"] == 1L
                },
            )
            val appliedEvent =
                events.single { it.second["action"] == "voice_proposal_applied" }.second
            assertEquals(
                "reviewed",
                appliedEvent["source"],
            )
            assertEquals(
                1L,
                appliedEvent["item_count"],
            )
            assertFalse(
                events
                    .toString()
                    .contains(
                        response.transcript,
                    ),
            )
            model.onDisappear()
        }
    }

    @Test
    fun dismissedRecordingRejectsNonCancellableLateTranscript() {
        val context = InstrumentationRegistry.getInstrumentation().context
        var parseRequests = 0
        val fixture =
            AndroidTestModuleFactory(
                context,
                parseTranscript = { _, _, _ ->
                    parseRequests++
                    error(
                        "A dismissed recording must not start parsing",
                    )
                },
            )
        val controller = SpeechControllerDouble()
        val pending = CompletableDeferred<DSpeechTranscript>()
        val started = CompletableDeferred<Unit>()
        val finished = CompletableDeferred<Unit>()
        controller.finish = {
            started.complete(
                Unit,
            )
            val result =
                withContext(
                    NonCancellable,
                ) {
                    pending.await()
                }
            finished.complete(
                Unit,
            )
            result
        }
        val model =
            ScanSpeechViewModel(
                arguments =
                    ScanSpeechArguments(
                        fixture.container.ultrasoundExaminationTypeGroups
                            .first()
                            .examinationTypes
                            .first(),
                    ) {
                        error(
                            "Cannot apply dismissed dictation",
                        )
                    },
                context = context,
                speechController = controller,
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
                ScanSpeechBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle { model.onAppear() }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is ScanSpeechReadyState
        }
        compose.runOnIdle {
            model.onTapSpeech()
            model.onTapSpeech()
        }
        compose.waitUntil(
            5000,
        ) {
            started.isCompleted
        }
        compose.runOnIdle {
            model.onTapBack()
            model.onDisappear()
            pending.complete(
                DSpeechTranscript(
                    "Рост 180 см",
                    "Рост 180 см",
                    fixture.l10n.locale,
                    DSpeechEngine.tOne,
                    DSpeechCompletion.finished,
                ),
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
                parseRequests,
            )
            assertFalse(
                model.state.value
                    is ScanSpeechReviewProposalState,
            )
        }
    }
}
