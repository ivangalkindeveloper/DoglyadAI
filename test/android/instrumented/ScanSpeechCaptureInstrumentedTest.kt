package com.medical.doglyad.ai.tests

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.lifecycle.ViewModelProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.module.scan.*
import com.medical.doglyad.ai.module.scanspeech.*
import com.medical.doglyad.ai.neuralmodel.*
import com.medical.doglyad.ai.speech.*
import io.ivangalkindeveloper.router.RouteSheet
import io.ivangalkindeveloper.router.compose.RouterBuilderProtocol
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ScanSpeechCaptureInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context = InstrumentationRegistry.getInstrumentation().context
    private val voice =
        Json.parseToJsonElement(
                context.assets
                    .open(
                        "voice_form.json",
                    )
                    .bufferedReader()
                    .use { it.readText() },
            )
            .jsonObject
    private val transcript =
        voice
            .getValue(
                "transcript",
            )
            .jsonPrimitive
            .content
    private val proposals =
        DNeuralUltrasoundVoiceFormParseResponseDTO(
            voice
                .getValue(
                    "generation",
                )
                .jsonArray
                .map { value ->
                    val fields = value.jsonObject
                    Json.decodeFromJsonElement<
                        DNeuralUltrasoundVoiceFieldProposalDTO
                    >(
                        buildJsonObject {
                            put(
                                "fieldId",
                                fields.getValue(
                                    "field_id",
                                ),
                            )
                            for (key in
                                listOf(
                                    "value",
                                    "evidence",
                                    "accuracy",
                                )) put(
                                key,
                                fields.getValue(
                                    key,
                                ),
                            )
                        },
                    )
                },
        )
    private lateinit var fixture: AndroidTestModuleFactory
    private lateinit var scan: ScanViewModel
    private lateinit var speech: ScanSpeechViewModel
    private var attempts = 0

    @Test
    fun nativeSpeechMatchesUnicodeWordsAndRetainsMeasurementsAndSeparators() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val corrector =
            DSpeechLexiconCorrector(
                listOf(
                    "митральный клапан",
                ),
                fixture.l10n.voice.speech,
            )
        assertEquals(
            "Митральный\u00A0клапан: 7,5\u202Fмм.",
            corrector.correct(
                "Митральный\u00A0клопан: 7,5\u202Fмм.",
            ),
        )
        val rechecked = "Размер\u00A0٧,٥\u202Fмм"
        val span =
            DSpeechDecodingSpan(
                0,
                rechecked.length,
                -0.1,
                0.0,
                1.0,
                rechecked,
            )
        assertTrue(
            span.isStable(
                "размер ٧,٥ мм",
            ),
        )
        assertFalse(
            span.isStable(
                "размер ٧,٦ мм",
            ),
        )
    }

    @Test
    fun preparationRetryStartsRecordingAndAppliesOnlyTheSelectedName() {
        open(
            isFirstPreparationFailed = true,
        )
        compose
            .onNodeWithText(
                "Повторить",
            )
            .assertIsDisplayed()
        compose
            .onNodeWithText(
                "Начать запись",
            )
            .assertDoesNotExist()
        RegressionCapture.save(
            compose,
            "ScanSpeech-model-preparation-failed",
        )
        compose.runOnIdle { fixture.messager.hide() }
        compose
            .onNodeWithText(
                "Повторить",
            )
            .performClick()
        button(
            "Начать запись",
        )
        RegressionCapture.save(
            compose,
            "ScanSpeech-model-ready",
        )
        button(
                "Начать запись",
            )
            .performClick()
        button(
            "Разобрать диктовку",
        )
        RegressionCapture.save(
            compose,
            "ScanSpeech-recording",
        )
        button(
                "Разобрать диктовку",
            )
            .performClick()
        review()
        val name = "scanSpeech.proposal.patientName.selected."
        val off =
            compose.onNodeWithTag(
                name + "false",
            )
        val on =
            compose.onNodeWithTag(
                name + "true",
            )
        off.performScrollTo().assertIsDisplayed().performClick()
        on.performClick()
        compose
            .onNodeWithTag(
                "scanSpeech.apply",
            )
            .assertDoesNotExist()
        off.performClick()
        on.assertIsDisplayed()
        RegressionCapture.save(
            compose,
            "ScanSpeech-selected-name",
        )
        compose
            .onNodeWithTag(
                "scanSpeech.apply",
            )
            .assertIsEnabled()
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            fixture.router.sheet == null
        }
        compose.runOnIdle {
            assertEquals(
                "Иванов Иван Иванович",
                scan.patientNameTextController.text,
            )
            assertNotEquals(
                "123",
                scan.examinationNumberTextController.text,
            )
            assertEquals(
                1,
                attempts,
            )
        }
    }

    @Test
    fun failedParserRetainsTheTranscriptAndParsesTheRetryAndEachEditOnce() {
        open { text ->
            if (attempts == 1)
                throw IOException(
                    "Regression parsing failure",
                )
            if (text == transcript) proposals
            else
                DNeuralUltrasoundVoiceFormParseResponseDTO(
                    emptyList(),
                )
        }
        button(
                "Начать запись",
            )
            .performClick()
        button(
                "Разобрать диктовку",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            speech.state.value is ScanSpeechReviewTranscriptState
        }
        field()
            .assertTextContains(
                transcript,
            )
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertIsDisplayed()
        continueButton().assertIsEnabled()
        RegressionCapture.save(
            compose,
            "ScanSpeech-parsing-failed-transcript-kept",
        )
        compose.runOnIdle { fixture.messager.hide() }
        continueButton().performClick()
        review()
        assertEquals(
            2,
            attempts,
        )
        RegressionCapture.save(
            compose,
            "ScanSpeech-parsing-retried",
        )
        compose
            .onNodeWithText(
                "Вернуться к диктовке",
            )
            .performClick()
        field()
            .performTextReplacement(
                "",
            )
        continueButton().assertIsNotEnabled()
        RegressionCapture.save(
            compose,
            "ScanSpeech-empty-transcript",
        )
        val edited = "Regression edited transcript"
        field()
            .performTextReplacement(
                edited,
            )
        continueButton().assertIsEnabled().performClick()
        compose.waitUntil(
            5000,
        ) {
            attempts == 3 && speech.state.value is ScanSpeechReviewTranscriptState
        }
        field()
            .assertIsEnabled()
            .assertTextContains(
                edited,
            )
        RegressionCapture.save(
            compose,
            "ScanSpeech-edited-transcript-parsed",
        )
        compose
            .onNodeWithText(
                "Записать заново",
            )
            .performClick()
        button(
                "Разобрать диктовку",
            )
            .performClick()
        review()
        compose.runOnIdle {
            assertEquals(
                4,
                attempts,
            )
            assertEquals(
                transcript,
                speech.originalTranscript?.correctedText,
            )
        }
    }

    @Test
    fun closingRecordingOrPendingParsingDiscardsTheLateResult() {
        val pending = CompletableDeferred<Unit>()
        val returned = CompletableDeferred<Unit>()
        open {
            withContext(
                NonCancellable,
            ) {
                pending.await()
            }
            returned.complete(
                Unit,
            )
            proposals
        }
        val before = compose.runOnIdle { scan.makeDraftSnapshot() }
        button(
                "Начать запись",
            )
            .performClick()
        button(
            "Разобрать диктовку",
        )
        RegressionCapture.save(
            compose,
            "ScanSpeech-cancel-recording",
        )
        compose
            .onNodeWithTag(
                "bottomSheet.close",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            fixture.router.sheet == null
        }
        assertEquals(
            0,
            attempts,
        )
        compose
            .onNodeWithTag(
                "scan.speech",
            )
            .performClick()
        button(
                "Начать запись",
            )
            .performClick()
        button(
                "Разобрать диктовку",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            attempts == 1 && speech.state.value is ScanSpeechTranscriptionLoadingState
        }
        RegressionCapture.save(
            compose,
            "ScanSpeech-cancel-parsing",
        )
        compose
            .onNodeWithTag(
                "bottomSheet.close",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            fixture.router.sheet == null
        }
        compose.runOnIdle {
            pending.complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            returned.isCompleted
        }
        compose.runOnIdle {
            assertEquals(
                before,
                scan.makeDraftSnapshot(),
            )
            assertNull(
                fixture.router.sheet,
            )
        }
    }

    private fun open(
        isFirstPreparationFailed: Boolean = false,
        parse: suspend (String) -> DNeuralUltrasoundVoiceFormParseResponseDTO = {
            proposals
        },
    ) {
        fixture =
            AndroidTestModuleFactory(
                context,
                parseTranscript = { _, _, text ->
                    attempts++
                    parse(
                        text,
                    )
                },
            )
        compose.runOnUiThread {
            fixture.subscription.update(
                fixture.subscriptionStatus(),
            )
        }
        var preparations = 0
        val base =
            RouterBuilder(
                fixture.router,
                fixture.moduleStores,
            )
        val builder =
            object : RouterBuilderProtocol<ScreenType, SheetType, FullScreenCoverType> by base {
                @Composable
                override fun build(
                    route: RouteSheet<SheetType>,
                ) {
                    if (route.type != SheetType.scanSpeech) {
                        base.build(
                            route,
                        )
                        return
                    }
                    val model =
                        remember(
                            route,
                        ) {
                            val adapter =
                                SpeechControllerDouble(
                                    preparation = {
                                        preparations++
                                        if (isFirstPreparationFailed && preparations == 1)
                                            DSpeechModelPreparationStatus.Failed
                                        else DSpeechModelPreparationStatus.Ready
                                    },
                                )
                            adapter.finish = {
                                DSpeechTranscript(
                                    transcript,
                                    transcript,
                                    fixture.l10n.locale,
                                    DSpeechEngine
                                        .speechRecognizer,
                                    DSpeechCompletion
                                        .finished,
                                )
                            }
                            ScanSpeechViewModel(
                                    arguments =
                                        route.arguments
                                            as
                                            ScanSpeechArguments,
                                    context = context,
                                    speechController =
                                        adapter,
                                    container =
                                        fixture.container,
                                    router = fixture.router,
                                    messager =
                                        fixture.messager,
                                    getSettingsAI =
                                        fixture
                                            .getSettingsAI,
                                    getSubscriptionStatus =
                                        fixture
                                            .getSubscriptionStatus,
                                    observeSubscriptionStatus =
                                        fixture
                                            .observeSubscriptionStatus,
                                    onSubscriptionStatusUpdated =
                                        fixture
                                            .onSubscriptionStatusUpdated,
                                    onRefreshSubscriptionStatus =
                                        fixture
                                            .onRefreshSubscriptionStatus,
                                )
                                .also { speech = it }
                        }
                    DisposableEffect(
                        model,
                    ) {
                        model.onAppear()
                        onDispose { model.onDisappear() }
                    }
                    ScanSpeechBottomSheetView(
                        model,
                    )
                }
            }
        compose.setContent {
            RegressionNavigation(
                fixture,
                builder,
            )
        }
        compose.runOnIdle {
            val root = fixture.router.state.value.rootEntry
            scan =
                ViewModelProvider(
                    fixture.moduleStores.owner(
                        root.key,
                    ),
                )["Scan.default", ScanViewModel::class.java]
        }
        compose
            .onNodeWithTag(
                "scan.speech",
            )
            .assertIsEnabled()
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            ::speech.isInitialized
        }
    }

    private fun review() {
        compose.waitUntil(
            5000,
        ) {
            speech.state.value is ScanSpeechReviewProposalState
        }
        compose
            .onNodeWithTag(
                "scanSpeech.proposal.patientName.selected.false",
            )
            .assertExists()
        compose
            .onNodeWithText(
                "Вернуться к диктовке",
            )
            .assertIsDisplayed()
    }

    private fun button(
        text: String,
    ) =
        compose
            .onNodeWithText(
                text,
            )
            .assertIsDisplayed()
            .assertIsEnabled()

    private fun field() =
        compose.onNode(
            hasTestTag(
                "scanSpeech.transcript",
            ) and hasSetTextAction(),
        )

    private fun continueButton() =
        compose.onNodeWithTag(
            "scanSpeech.continue",
        )
}
