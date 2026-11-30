package com.medical.doglyad.ai.tests

import android.util.Base64
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.network.DHttpError
import com.medical.doglyad.ai.network.DHttpErrorResponse
import com.medical.doglyad.ai.repository.UltrasoundReportRepositoryInterface
import com.medical.doglyad.ai.utility.mock.DefaultMockFactory
import java.io.IOException
import java.time.Instant
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ScanPersistenceCaptureInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context = InstrumentationRegistry.getInstrumentation().context
    private val drafts = ScanDraftRepositoryDouble()
    private lateinit var fixture: AndroidTestModuleFactory

    @Test
    fun unreadableDraftKeepsTheFormUsableAndReappearingRestoresTheSamePatientAndPhoto() {
        fixture =
            AndroidTestModuleFactory(
                context,
                makeDraftRepository = { drafts },
            )
        compose.runOnUiThread {
            fixture.subscription.update(
                fixture.subscriptionStatus(),
            )
        }
        val original =
            seed(
                "Regression initialization",
            )
        var isUnreadable = true
        drafts.read = {
            if (isUnreadable)
                throw IOException(
                    "Draft read failure",
                )
            else drafts.draft
        }
        compose.setContent {
            RegressionNavigation(
                fixture,
            )
        }
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertIsDisplayed()
        for (id in
            listOf(
                "scan.settings",
                "scan.type",
                "scan.speech",
                "scan.generate",
            )) compose
            .onNodeWithTag(
                id,
            )
            .assertIsEnabled()
        field().assertIsEnabled()
        compose
            .onNodeWithTag(
                "scan.restoreDraft",
            )
            .assertDoesNotExist()
        RegressionCapture.save(
            compose,
            "Scan-initialization-failed",
        )
        assertEquals(
            original,
            drafts.draft,
        )
        compose.runOnIdle { fixture.messager.hide() }
        compose
            .onNodeWithTag(
                "scan.settings",
            )
            .performClick()
        compose
            .onNodeWithTag(
                "menu.screen",
            )
            .assertIsDisplayed()
        compose.runOnIdle { isUnreadable = false }
        compose
            .onNodeWithTag(
                "navigation.back",
            )
            .performClick()
        field()
            .assertTextContains(
                original.form.patientName,
            )
        photo().assertExists()
        assertEquals(
            original,
            drafts.draft,
        )
        RegressionCapture.save(
            compose,
            "Scan-initialization-restored-draft",
        )
    }

    @Test
    fun failedAutosaveRetainsTheEditAndTheNextEditSurvivesAReopenedForm() {
        fixture =
            AndroidTestModuleFactory(
                context,
                makeDraftRepository = { drafts },
            )
        val original =
            seed(
                "Retained after draft failure",
            )
        var isBlocked = true
        val storedName = original.form.patientName
        drafts.save = {
            if (isBlocked)
                throw IOException(
                    "Draft write failure",
                )
        }
        compose.setContent {
            RegressionNavigation(
                fixture,
            )
        }
        field()
            .assertTextContains(
                storedName,
            )
            .performTextReplacement(
                "$storedName retained",
            )
        compose.waitUntil(
            10000,
        ) {
            fixture.messager.message.value != null
        }
        compose
            .onNodeWithText(
                "Не удалось сохранить черновик",
            )
            .assertIsDisplayed()
        field()
            .assertTextContains(
                "$storedName retained",
            )
        assertEquals(
            original,
            drafts.draft,
        )
        RegressionCapture.save(
            compose,
            "Scan-draft-save-failed",
        )
        compose.runOnIdle {
            isBlocked = false
            fixture.messager.hide()
        }
        val retry = "$storedName retained retry"
        field()
            .performTextReplacement(
                retry,
            )
        compose.waitUntil(
            10000,
        ) {
            drafts.draft?.form?.patientName == retry
        }
        compose
            .onNodeWithTag(
                "scan.settings",
            )
            .performClick()
        compose
            .onNodeWithTag(
                "menu.screen",
            )
            .assertIsDisplayed()
        compose
            .onNodeWithTag(
                "navigation.back",
            )
            .performClick()
        field()
            .assertTextContains(
                retry,
            )
        photo().assertExists()
        assertEquals(
            original.photos,
            drafts.draft?.photos,
        )
        RegressionCapture.save(
            compose,
            "Scan-draft-save-retried",
        )
    }

    @Test
    fun failedReportSaveStartsNoJobAndRetryStoresExactlyOneCompletedReport() {
        var writes = 0
        val started = mutableListOf<UltrasoundReportGenerationRequest>()
        fixture =
            AndroidTestModuleFactory(
                context,
                makeDraftRepository = { drafts },
                makeReportRepository = { delegate ->
                    object : UltrasoundReportRepositoryInterface by delegate {
                        override suspend fun setReport(
                            report:
                                UltrasoundExaminationReport,
                        ) {
                            if (++writes == 1)
                                throw IOException(
                                    "Required report save failed",
                                )
                            delegate.setReport(
                                report,
                            )
                        }

                        override suspend fun generation(
                            id: String,
                        ): UltrasoundReportGenerationResponse {
                            assertTrue(
                                "Only a new job can be started",
                                started.none {
                                    it.requestId == id
                                },
                            )
                            throw DHttpError(
                                404,
                                DHttpErrorResponse(
                                    "not_found",
                                    "Unknown generation",
                                ),
                            )
                        }

                        override suspend fun startGeneration(
                            data: String,
                        ): UltrasoundReportGenerationResponse {
                            val request =
                                Json.decodeFromString<
                                    UltrasoundReportGenerationRequest
                                >(
                                    data,
                                )
                            assertEquals(
                                1,
                                delegate.getReportsCount(),
                            )
                            started.add(
                                request,
                            )
                            val model =
                                requireNotNull(
                                    request.examination.settingsAI
                                        .selectedNeuralModelId,
                                )
                            val example =
                                Json.parseToJsonElement(
                                        context.assets
                                            .open(
                                                "report.json",
                                            )
                                            .bufferedReader()
                                            .use {
                                                it.readText()
                                            },
                                    )
                                    .jsonObject
                                    .getValue(
                                        "report",
                                    )
                                    .jsonObject
                            return UltrasoundReportGenerationResponse(
                                model,
                                request.requestId,
                                UltrasoundReportGenerationServerStatus
                                    .completed,
                                1,
                                UltrasoundReportPreviewResponse(
                                    null,
                                    null,
                                    null,
                                    null,
                                ),
                                UltrasoundExaminationModelReport(
                                    date =
                                        Instant.now()
                                            .toString(),
                                    modelId = model,
                                    description =
                                        example
                                            .getValue(
                                                "description",
                                            )
                                            .jsonPrimitive
                                            .content,
                                    conclusion =
                                        example
                                            .getValue(
                                                "conclusion",
                                            )
                                            .jsonPrimitive
                                            .content,
                                ),
                            )
                        }
                    }
                },
                makeSubscriptionBackendRepository = {
                    SubscriptionBackendRepositoryDouble().apply {
                        readStatus = { fixture.subscriptionStatus() }
                    }
                },
                startReportGeneration = { request, old ->
                    fixture.ultrasound.reportGenerations
                        .start(
                            request,
                            old,
                        )
                },
                currentReport = {
                    fixture.ultrasound.reportGenerations
                        .current(
                            it,
                        )
                },
                observeReports = {
                    fixture.ultrasound.reportGenerations
                        .observe(
                            it,
                        )
                },
            )
        val original =
            seed(
                "Regression scan save",
                "REG-SCAN-SAVE",
            )
        runBlocking {
            fixture.container.userSettingsRepository
                .setIsNeedPatientConsent(
                    false,
                )
        }
        compose.runOnUiThread {
            fixture.subscription.update(
                fixture.subscriptionStatus(),
            )
        }
        compose.setContent {
            RegressionNavigation(
                fixture,
            )
        }
        field()
            .assertTextContains(
                original.form.patientName,
            )
        compose
            .onNodeWithTag(
                "scan.generate",
            )
            .assertIsEnabled()
            .performClick()
        compose.waitUntil(
            8000,
        ) {
            writes == 1 && fixture.messager.message.value != null
        }
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertIsDisplayed()
        compose
            .onNodeWithText(
                "К протоколу",
            )
            .assertDoesNotExist()
        assertTrue(
            started.isEmpty(),
        )
        assertEquals(
            0,
            runBlocking {
                fixture.container.ultrasoundReportRepository.getReportsCount()
            },
        )
        RegressionCapture.save(
            compose,
            "Scan-report-save-failed",
        )
        compose.runOnIdle { fixture.messager.hide() }
        field()
            .performScrollTo()
            .assertTextContains(
                original.form.patientName,
            )
        photo().assertExists()
        compose
            .onNodeWithTag(
                "scan.generate",
            )
            .assertIsEnabled()
            .performClick()
        compose.waitUntil(
            10000,
        ) {
            compose
                .onAllNodesWithText(
                    "К протоколу",
                )
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        compose
            .onNodeWithText(
                "К протоколу",
            )
            .assertIsDisplayed()
        val saved = runBlocking {
            fixture.container.ultrasoundReportRepository
                .getReports(
                    2,
                    0,
                )
                .single()
        }
        assertEquals(
            original.form.examinationNumber,
            saved.examinationData.examinationNumber,
        )
        assertEquals(
            original.photos.map { it.id },
            saved.examinationData.photos.map { it.id },
        )
        assertEquals(
            started.single().requestId,
            saved.actualModelReport.generation.id,
        )
        assertEquals(
            UltrasoundReportGenerationStatus.completed,
            saved.actualModelReport.generation.status,
        )
        RegressionCapture.save(
            compose,
            "Scan-report-save-retried",
        )
    }

    private fun seed(
        name: String,
        number: String = "1",
    ): UltrasoundExaminationDraft {
        val mock = DefaultMockFactory()
        val form =
            UltrasoundExaminationDraftForm(
                number,
                name,
                PatientGender.male,
                "1990-01-01",
                "170",
                "70",
                mock.fillPatientComplaints(
                    fixture.l10n,
                ),
                mock.fillExaminationDescription(
                    fixture.l10n,
                ),
                true,
            )
        val encoded =
            context.assets
                .open(
                    "01-camera.png",
                )
                .use {
                    Base64.encodeToString(
                        it.readBytes(),
                        Base64.NO_WRAP,
                    )
                }
        val draft =
            UltrasoundExaminationDraft(
                form,
                listOf(
                    UltrasoundExaminationScanPhoto(
                        id =
                            "00000000-0000-4000-8000-00000000c001",
                        data = encoded,
                    ),
                ),
            )
        drafts.draft = draft
        runBlocking {
            fixture.container.ultrasoundReportRepository
                .setSelectedExaminationTypeId(
                    mock.examinationTypeId,
                )
        }
        return draft
    }

    private fun field() =
        compose.onNode(
            hasTestTag(
                "scan.patientName",
            ) and hasSetTextAction(),
        )

    private fun photo() =
        compose.onNodeWithTag(
            "scan.photo.1.00000000-0000-4000-8000-00000000c001",
        )
}
