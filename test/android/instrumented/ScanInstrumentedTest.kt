package com.medical.doglyad.ai.tests

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.router.SheetType
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.scan.*
import com.medical.doglyad.ai.ui.DThemeWrapperModifier
import java.io.IOException
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ScanInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().context

    private val form =
        UltrasoundExaminationDraftForm(
            "1",
            "Saved",
            PatientGender.male,
            "1990-01-01",
            "170",
            "70",
            "",
            "Saved description",
            true,
        )

    @Test
    fun delayedRestorationPreservesTypedThenClearedFieldsAndSavesTheMergedForm() {
        val repository = ScanDraftRepositoryDouble()
        val gate = CompletableDeferred<UltrasoundExaminationDraft?>()
        repository.read = { gate.await() }
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeDraftRepository = { repository },
            )
        val model =
            ScanViewModel(
                context = context,
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getNeuralModel = fixture.getNeuralModel,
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
                observeExaminationChanges =
                    fixture.observeExaminationChanges,
                getSelectedTemplate =
                    fixture.getSelectedTemplate,
                onTemplateSelected =
                    fixture.onTemplateSelected,
                onStartReportGeneration = { request ->
                    fixture.onStartReportGeneration(
                        request,
                        null,
                    )
                },
                onTemplateReset = {
                    fixture.onTemplateSelected(
                        null,
                    )
                },
            )
        compose.setContent {}
        compose.runOnIdle {
            model.onAppear()
            model.patientNameTextController.setText(
                "Typed",
            )
            model.patientNameTextController.clear()
            model.patientHeightCMTextController.setText(
                "180",
            )
            assertTrue(
                repository.forms.isEmpty(),
            )
            assertTrue(
                repository.photoWrites.isEmpty(),
            )
            gate.complete(
                UltrasoundExaminationDraft(
                    form,
                    emptyList(),
                ),
            )
        }
        compose.waitUntil(
            5000,
        ) {
            model.draftRestorationTask == null && repository.forms.isNotEmpty()
        }
        compose.runOnIdle {
            assertEquals(
                "",
                model.patientNameTextController.text,
            )
            assertEquals(
                "180",
                model.patientHeightCMTextController.text,
            )
            assertEquals(
                "Saved description",
                model.examinationDescriptionTextController
                    .text,
            )
            assertEquals(
                model.makeDraftSnapshot(),
                repository.forms.last(),
            )
            assertTrue(
                repository.photoWrites.isEmpty(),
            )
            model.onDisappear()
        }
    }

    @Test
    fun readFailurePreservesTheStoredDraftAndRetryKeepsEditsMadeAfterFailure() {
        val repository = ScanDraftRepositoryDouble()
        repository.draft =
            UltrasoundExaminationDraft(
                form,
                emptyList(),
            )
        repository.read = {
            throw IOException(
                "unreadable",
            )
        }
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeDraftRepository = { repository },
            )
        val model =
            ScanViewModel(
                context = context,
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getNeuralModel = fixture.getNeuralModel,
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
                observeExaminationChanges =
                    fixture.observeExaminationChanges,
                getSelectedTemplate =
                    fixture.getSelectedTemplate,
                onTemplateSelected =
                    fixture.onTemplateSelected,
                onStartReportGeneration = { request ->
                    fixture.onStartReportGeneration(
                        request,
                        null,
                    )
                },
                onTemplateReset = {
                    fixture.onTemplateSelected(
                        null,
                    )
                },
            )
        compose.setContent {}
        compose.runOnIdle { model.onAppear() }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is ScanInitializationErrorState
        }
        compose.runOnIdle {
            model.patientNameTextController.setText(
                "Edited after failure",
            )
            model.onBackground()
        }
        compose.runOnIdle {
            assertTrue(
                repository.forms.isEmpty(),
            )
            assertEquals(
                form,
                repository.draft?.form,
            )
            repository.read = { repository.draft }
            model.onResume()
        }
        compose.waitUntil(
            5000,
        ) {
            repository.forms.isNotEmpty()
        }
        compose.runOnIdle {
            assertEquals(
                "Edited after failure",
                model.patientNameTextController.text,
            )
            assertEquals(
                "Saved description",
                model.examinationDescriptionTextController
                    .text,
            )
            assertEquals(
                2,
                repository.reads,
            )
            assertTrue(
                model.state.value is ScanInitialState,
            )
            model.onDisappear()
        }
    }

    @Test
    fun backgroundWaitsForRestorationBeforeFlushingEditsAndDoesNotRewritePhotos() {
        val repository = ScanDraftRepositoryDouble()
        val gate = CompletableDeferred<UltrasoundExaminationDraft?>()
        repository.read = { gate.await() }
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeDraftRepository = { repository },
            )
        val model =
            ScanViewModel(
                context = context,
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getNeuralModel = fixture.getNeuralModel,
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
                observeExaminationChanges =
                    fixture.observeExaminationChanges,
                getSelectedTemplate =
                    fixture.getSelectedTemplate,
                onTemplateSelected =
                    fixture.onTemplateSelected,
                onStartReportGeneration = { request ->
                    fixture.onStartReportGeneration(
                        request,
                        null,
                    )
                },
                onTemplateReset = {
                    fixture.onTemplateSelected(
                        null,
                    )
                },
            )
        compose.setContent {}
        compose.runOnIdle {
            model.onAppear()
            model.patientNameTextController.setText(
                "Unsaved",
            )
            model.onBackground()
            assertTrue(
                repository.forms.isEmpty(),
            )
            gate.complete(
                UltrasoundExaminationDraft(
                    form,
                    emptyList(),
                ),
            )
        }
        compose.waitUntil(
            5000,
        ) {
            repository.forms.isNotEmpty()
        }
        compose.runOnIdle {
            assertEquals(
                "Unsaved",
                repository.forms.last().patientName,
            )
            assertEquals(
                "Saved description",
                repository.forms
                    .last()
                    .examinationDescription,
            )
            model.patientNameTextController.setText(
                "Next",
            )
            model.onBackground()
        }
        compose.waitUntil(
            5000,
        ) {
            repository.forms.last().patientName == "Next"
        }
        assertTrue(
            repository.photoWrites.isEmpty(),
        )
        compose.runOnIdle { model.onDisappear() }
    }

    @Test
    fun clearIgnoresLateRestorationAndPreservesEditsMadeDuringTheClear() {
        val repository = ScanDraftRepositoryDouble()
        val read = CompletableDeferred<UltrasoundExaminationDraft?>()
        val clear = CompletableDeferred<Unit>()
        val clearStarted = CompletableDeferred<Unit>()
        val readFinished = CompletableDeferred<Unit>()
        repository.read = {
            val value =
                withContext(
                    NonCancellable,
                ) {
                    read.await()
                }
            readFinished.complete(
                Unit,
            )
            value
        }
        repository.clear = {
            clearStarted.complete(
                Unit,
            )
            clear.await()
        }
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeDraftRepository = { repository },
            )
        val model =
            ScanViewModel(
                context = context,
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getNeuralModel = fixture.getNeuralModel,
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
                observeExaminationChanges =
                    fixture.observeExaminationChanges,
                getSelectedTemplate =
                    fixture.getSelectedTemplate,
                onTemplateSelected =
                    fixture.onTemplateSelected,
                onStartReportGeneration = { request ->
                    fixture.onStartReportGeneration(
                        request,
                        null,
                    )
                },
                onTemplateReset = {
                    fixture.onTemplateSelected(
                        null,
                    )
                },
            )
        compose.setContent {}
        compose.runOnIdle {
            model.onAppear()
            model.onTapClear()
        }
        compose.waitUntil(
            5000,
        ) {
            clearStarted.isCompleted
        }
        compose.runOnIdle {
            model.patientNameTextController.setText(
                "During clear",
            )
            clear.complete(
                Unit,
            )
            read.complete(
                UltrasoundExaminationDraft(
                    form,
                    emptyList(),
                ),
            )
        }
        compose.waitUntil(
            5000,
        ) {
            repository.clears == 1 && readFinished.isCompleted && repository.forms.isNotEmpty()
        }
        compose.runOnIdle {
            assertEquals(
                "During clear",
                model.patientNameTextController.text,
            )
            assertEquals(
                "",
                model.examinationDescriptionTextController
                    .text,
            )
            assertEquals(
                "During clear",
                repository.forms.last().patientName,
            )
            model.onDisappear()
        }
    }

    @Test
    fun failedClearKeepsTheFormAndSuccessfulReportStillOpensWithoutRegeneration() {
        val repository = ScanDraftRepositoryDouble()
        repository.draft =
            UltrasoundExaminationDraft(
                form,
                emptyList(),
            )
        repository.clear = {
            throw IOException(
                "locked",
            )
        }
        var generations = 0
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeDraftRepository = { repository },
                makeSubscriptionBackendRepository = {
                    SubscriptionBackendRepositoryDouble().apply {
                        readStatus = {
                            AndroidTestModuleFactory(
                                    context,
                                )
                                .subscriptionStatus(
                                    SubscriptionType.pro,
                                    planId = "test",
                                    isAutoRenewing = false,
                                    availableCountPerDay = 3,
                                )
                        }
                    }
                },
                startReportGeneration = { request, _ ->
                    generations++
                    UltrasoundExaminationReport(
                        date = "2026-11-17T00:00:00Z",
                        settingsAI = request.settingsAI,
                        examinationData =
                            request.examinationData,
                        actualModelReport =
                            UltrasoundExaminationModelReport(
                                date =
                                    "2026-11-17T00:00:00Z",
                                modelId = "test",
                                description = "",
                                conclusion = "",
                            ),
                        previousModelReports = emptyList(),
                    )
                },
            )
        runBlocking {
            fixture.container.userSettingsRepository
                .setIsNeedPatientConsent(
                    false,
                )
        }
        val model =
            ScanViewModel(
                context = context,
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getNeuralModel = fixture.getNeuralModel,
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
                observeExaminationChanges =
                    fixture.observeExaminationChanges,
                getSelectedTemplate =
                    fixture.getSelectedTemplate,
                onTemplateSelected =
                    fixture.onTemplateSelected,
                onStartReportGeneration = { request ->
                    fixture.onStartReportGeneration(
                        request,
                        null,
                    )
                },
                onTemplateReset = {
                    fixture.onTemplateSelected(
                        null,
                    )
                },
            )
        compose.setContent {}
        compose.runOnIdle { model.onAppear() }
        compose.waitUntil(
            5000,
        ) {
            model.draftRestorationTask == null
        }
        compose.runOnIdle {
            model.onTapScan()
            model.onTapScan()
        }
        compose.waitUntil(
            5000,
        ) {
            fixture.router.state.value.sheetEntry?.route?.type == SheetType.reportReceived
        }
        compose.runOnIdle {
            assertEquals(
                1,
                generations,
            )
            assertEquals(
                form,
                model.makeDraftSnapshot(),
            )
            assertTrue(
                model.state.value is ScanInitialState,
            )
            model.onDisappear()
        }
    }

    @Test
    fun validationFocusesTheFirstInvalidControllerAndKeyboardTraversalUsesIosOrder() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val model =
            ScanViewModel(
                context = context,
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getNeuralModel = fixture.getNeuralModel,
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
                observeExaminationChanges =
                    fixture.observeExaminationChanges,
                getSelectedTemplate =
                    fixture.getSelectedTemplate,
                onTemplateSelected =
                    fixture.onTemplateSelected,
                onStartReportGeneration = { request ->
                    fixture.onStartReportGeneration(
                        request,
                        null,
                    )
                },
                onTemplateReset = {
                    fixture.onTemplateSelected(
                        null,
                    )
                },
            )
        compose.setContent {
            DThemeWrapperModifier {
                ScanScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.onTapScan()
            assertEquals(
                ScanFocus.examinationNumber,
                model.focus,
            )
            assertTrue(
                model.patientNameTextController.isError,
            )
            assertTrue(
                model.examinationDescriptionTextController
                    .isError,
            )
        }
        compose
            .onNodeWithTag(
                "scan.examinationNumber",
            )
            .assertIsFocused()
            .performTextInput(
                "7",
            )
        compose.runOnIdle { model.onTapToolbarDown() }
        compose
            .onNodeWithTag(
                "scan.patientName",
            )
            .assertIsFocused()
            .performTextInput(
                "Patient",
            )
        compose.runOnIdle {
            model.onTapToolbarDown()
            assertEquals(
                ScanFocus.patientHeightCM,
                model.focus,
            )
            model.patientHeightCMTextController.restoreText(
                "-1",
            )
            model.examinationDescriptionTextController
                .setText(
                    "Description",
                )
            model.onTapScan()
            assertEquals(
                ScanFocus.patientHeightCM,
                model.focus,
            )
            assertTrue(
                model.patientHeightCMTextController.isError,
            )
            model.patientHeightCMTextController.setText(
                "170",
            )
            assertFalse(
                model.patientHeightCMTextController.isError,
            )
            model.unfocus()
        }
        compose
            .onNodeWithTag(
                "scan.examinationNumber",
            )
            .assertIsNotFocused()
        compose.runOnIdle { model.onDisappear() }
    }

    @Test
    fun failedAutosaveRetainsItsSnapshotAndRetriesWithoutRewritingPhotos() {
        val repository = ScanDraftRepositoryDouble()
        repository.draft =
            UltrasoundExaminationDraft(
                form,
                emptyList(),
            )
        var attempts = 0
        var isFailure = true
        repository.save = {
            attempts++
            if (isFailure)
                throw IOException(
                    "full",
                )
        }
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeDraftRepository = { repository },
            )
        val model =
            ScanViewModel(
                context = context,
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getNeuralModel = fixture.getNeuralModel,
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
                observeExaminationChanges =
                    fixture.observeExaminationChanges,
                getSelectedTemplate =
                    fixture.getSelectedTemplate,
                onTemplateSelected =
                    fixture.onTemplateSelected,
                onStartReportGeneration = { request ->
                    fixture.onStartReportGeneration(
                        request,
                        null,
                    )
                },
                onTemplateReset = {
                    fixture.onTemplateSelected(
                        null,
                    )
                },
            )
        compose.setContent {}
        compose.runOnIdle {
            model.onAppear()
            model.patientNameTextController.setText(
                "Pending name",
            )
            model.onBackground()
        }
        compose.waitUntil(
            5000,
        ) {
            attempts > 0
        }
        compose.runOnIdle {
            assertTrue(
                repository.forms.isEmpty(),
            )
            assertEquals(
                "Pending name",
                model.patientNameTextController.text,
            )
            isFailure = false
            model.onBackground()
        }
        compose.waitUntil(
            5000,
        ) {
            repository.forms.isNotEmpty()
        }
        compose.runOnIdle {
            assertEquals(
                "Pending name",
                repository.forms.single().patientName,
            )
            assertTrue(
                repository.photoWrites.isEmpty(),
            )
            model.onDisappear()
        }
    }

    @Test
    fun photoDeletionWritesOnlyPhotosAndRetainsTheLatestFormSnapshot() {
        val repository = ScanDraftRepositoryDouble()
        val image =
            UltrasoundExaminationScanPhoto(
                "photo",
                "synthetic",
            )
        repository.draft =
            UltrasoundExaminationDraft(
                form,
                listOf(
                    image,
                ),
            )
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeDraftRepository = { repository },
            )
        val model =
            ScanViewModel(
                context = context,
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getNeuralModel = fixture.getNeuralModel,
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
                observeExaminationChanges =
                    fixture.observeExaminationChanges,
                getSelectedTemplate =
                    fixture.getSelectedTemplate,
                onTemplateSelected =
                    fixture.onTemplateSelected,
                onStartReportGeneration = { request ->
                    fixture.onStartReportGeneration(
                        request,
                        null,
                    )
                },
                onTemplateReset = {
                    fixture.onTemplateSelected(
                        null,
                    )
                },
            )
        compose.setContent {}
        compose.runOnIdle {
            model.onAppear()
            model.onTapDeletePhoto(
                image,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            repository.photoWrites.size == 1
        }
        compose.runOnIdle {
            assertTrue(
                repository.forms.isEmpty(),
            )
            assertTrue(
                repository.photoWrites.single().isEmpty(),
            )
            assertEquals(
                form,
                repository.draft?.form,
            )
            model.onDisappear()
        }
    }

    @Test
    fun dismissedGenerationDiscardsALateNoncancellableCompletion() {
        val repository = ScanDraftRepositoryDouble()
        repository.draft =
            UltrasoundExaminationDraft(
                form,
                emptyList(),
            )
        val started = CompletableDeferred<Unit>()
        val finish = CompletableDeferred<Unit>()
        val returned = CompletableDeferred<Unit>()
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeDraftRepository = { repository },
                makeSubscriptionBackendRepository = {
                    SubscriptionBackendRepositoryDouble().apply {
                        readStatus = {
                            AndroidTestModuleFactory(
                                    context,
                                )
                                .subscriptionStatus(
                                    SubscriptionType.pro,
                                    planId = "test",
                                    isAutoRenewing = false,
                                    availableCountPerDay = 3,
                                )
                        }
                    }
                },
                startReportGeneration = { request, _ ->
                    started.complete(
                        Unit,
                    )
                    withContext(
                        NonCancellable,
                    ) {
                        finish.await()
                    }
                    returned.complete(
                        Unit,
                    )
                    UltrasoundExaminationReport(
                        date = "2026-11-17T00:00:00Z",
                        settingsAI = request.settingsAI,
                        examinationData =
                            request.examinationData,
                        actualModelReport =
                            UltrasoundExaminationModelReport(
                                date =
                                    "2026-11-17T00:00:00Z",
                                modelId = "test",
                                description = "",
                                conclusion = "",
                            ),
                        previousModelReports = emptyList(),
                    )
                },
            )
        runBlocking {
            fixture.container.userSettingsRepository
                .setIsNeedPatientConsent(
                    false,
                )
        }
        val model =
            ScanViewModel(
                context = context,
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getNeuralModel = fixture.getNeuralModel,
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
                observeExaminationChanges =
                    fixture.observeExaminationChanges,
                getSelectedTemplate =
                    fixture.getSelectedTemplate,
                onTemplateSelected =
                    fixture.onTemplateSelected,
                onStartReportGeneration = { request ->
                    fixture.onStartReportGeneration(
                        request,
                        null,
                    )
                },
                onTemplateReset = {
                    fixture.onTemplateSelected(
                        null,
                    )
                },
            )
        compose.setContent {}
        compose.runOnIdle {
            model.onAppear()
            model.onTapScan()
        }
        compose.waitUntil(
            5000,
        ) {
            started.isCompleted
        }
        compose.runOnIdle {
            assertTrue(
                model.state.value
                    is ScanGenerationLoadingState,
            )
            model.onDisappear()
            finish.complete(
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
                form,
                model.makeDraftSnapshot(),
            )
            assertEquals(
                0,
                repository.clears,
            )
            assertNull(
                fixture.router.state.value.sheetEntry,
            )
            assertTrue(
                model.state.value is ScanInitialState,
            )
        }
    }
}
