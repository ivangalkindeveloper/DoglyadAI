package com.medical.doglyad.ai.tests

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.photoview.PhotoViewArguments
import com.medical.doglyad.ai.module.reportdetail.*
import com.medical.doglyad.ai.module.reportreceived.ReportReceivedArguments
import com.medical.doglyad.ai.module.share.ShareArguments
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.*
import io.ivangalkindeveloper.router.RouteScreen
import java.io.IOException
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ReportDetailInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun repeatSerializesAccessAndGenerationAndIncludesCurrentPreferencesAndTemplate() {
        val backend = SubscriptionBackendRepositoryDouble()
        val refreshGate = CompletableDeferred<Unit>()
        val generationGate = CompletableDeferred<Unit>()
        var request: UltrasoundExaminationRequest? = null
        var starts = 0
        val original = UltrasoundExaminationReportPreviewFactory.makeReport()
        val candidate =
            original.replacingModelReport(
                original.actualModelReport.copy(
                    id = "next",
                    generation =
                        UltrasoundReportGeneration(
                            UltrasoundReportGenerationStatus
                                .generating,
                        ),
                ),
                isNewAttempt = true,
            )
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeSubscriptionBackendRepository = {
                    backend
                },
                startReportGeneration = { input, previous ->
                    assertEquals(
                        original,
                        previous,
                    )
                    request = input
                    starts++
                    generationGate.await()
                    candidate
                },
            )
        backend.readStatus = {
            refreshGate.await()
            fixture.subscriptionStatus()
        }
        val template =
            ModulePreviewFactory(
                    context,
                )
                .template
        val model =
            ReportDetailViewModel(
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
                onStartReportGeneration =
                    fixture.onStartReportGeneration,
                currentReport = fixture.currentReport,
                observeReports = fixture.observeReports,
                initialReport = original,
            )
        compose.setContent {
            DThemeWrapperModifier {
                ReportDetailScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            runBlocking {
                fixture.ultrasound.selectTemplate(
                    template,
                )
            }
            fixture.database.values["isRecommendationsIncluded"] = "false"
            fixture.database.values["isPhotoRemarks"] = "false"
            fixture.database.values["isDescriptionRemarks"] = "true"
            model.onAppear()
            model.onTapRepeatScan()
            model.onTapRepeatScan()
            assertTrue(
                model.state.value is ReportDetailContentState,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            backend.statusCount == 1
        }
        compose.runOnIdle {
            refreshGate.complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            starts == 1
        }
        compose
            .onNodeWithTag(
                "reportDetail.repeatScan",
            )
            .performScrollTo()
            .assertIsEnabled()
        compose.runOnIdle {
            assertTrue(
                model.state.value
                    is ReportDetailGenerationLoadingState,
            )
            assertEquals(
                template.content,
                request!!.template,
            )
            assertEquals(
                original.examinationData,
                request!!.examinationData,
            )
            assertEquals(
                fixture.getSettingsAI(),
                request!!.settingsAI,
            )
            assertFalse(
                request!!.isRecommendationsIncluded,
            )
            assertFalse(
                request!!.isPhotoRemarks,
            )
            assertTrue(
                request!!.isDescriptionRemarks,
            )
            model.onTapRepeatScan()
            model.onTapShare()
            model.onTapSettingsAI()
            model.onTapNeuralModelSelection()
            assertNull(
                fixture.router.sheet,
            )
            generationGate.complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            fixture.router.sheet?.type == SheetType.reportReceived
        }
        compose.runOnIdle {
            val received = fixture.router.sheet!!.arguments as ReportReceivedArguments
            assertFalse(
                received.isReportNavigationAvailable,
            )
            assertEquals(
                candidate,
                received.report,
            )
            assertEquals(
                candidate,
                model.report,
            )
            assertEquals(
                listOf(
                    original.actualModelReport,
                ),
                model.report.previousModelReports,
            )
            assertTrue(
                model.state.value is ReportDetailContentState,
            )
            assertEquals(
                1,
                starts,
            )
            model.onDisappear()
        }
    }

    @Test
    fun failedGenerationPreservesOriginalAndOnlyAnExplicitRetryStartsAgain() {
        val backend = SubscriptionBackendRepositoryDouble()
        var starts = 0
        val original = UltrasoundExaminationReportPreviewFactory.makeReport()
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeSubscriptionBackendRepository = {
                    backend
                },
                startReportGeneration = { _, previous ->
                    starts++
                    if (starts == 1)
                        throw IOException(
                            "Generation unavailable",
                        )
                    requireNotNull(
                        previous,
                    )
                },
            )
        backend.readStatus = { fixture.subscriptionStatus() }
        val model =
            ReportDetailViewModel(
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
                onStartReportGeneration =
                    fixture.onStartReportGeneration,
                currentReport = fixture.currentReport,
                observeReports = fixture.observeReports,
                initialReport = original,
            )
        compose.setContent {
            DThemeWrapperModifier {
                ReportDetailScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.onAppear()
            model.onTapRepeatScan()
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is ReportDetailErrorState
        }
        compose.runOnIdle {
            assertEquals(
                original,
                model.report,
            )
            assertEquals(
                DMessageType.error,
                fixture.messager.message.value?.type,
            )
            assertNull(
                fixture.router.sheet,
            )
            model.onTapRepeatScan()
        }
        compose.waitUntil(
            5000,
        ) {
            fixture.router.sheet != null
        }
        compose.runOnIdle {
            assertEquals(
                2,
                starts,
            )
            assertEquals(
                original,
                model.report,
            )
            model.onDisappear()
        }
    }

    @Test
    fun backRejectsLateGenerationNavigationAndReappearanceRestoresContent() {
        val backend = SubscriptionBackendRepositoryDouble()
        val gate = CompletableDeferred<Unit>()
        val started = CompletableDeferred<Unit>()
        val finished = CompletableDeferred<Unit>()
        val original = UltrasoundExaminationReportPreviewFactory.makeReport()
        val candidate =
            original.copy(
                actualModelReport =
                    original.actualModelReport.copy(
                        description = "Late result",
                    ),
            )
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeSubscriptionBackendRepository = {
                    backend
                },
                startReportGeneration = { _, _ ->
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
                    candidate
                },
            )
        backend.readStatus = { fixture.subscriptionStatus() }
        val model =
            ReportDetailViewModel(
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
                onStartReportGeneration =
                    fixture.onStartReportGeneration,
                currentReport = fixture.currentReport,
                observeReports = fixture.observeReports,
                initialReport = original,
            )
        compose.setContent {
            DThemeWrapperModifier {
                ReportDetailScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            fixture.router.push(
                RouteScreen(
                    ScreenType.reportDetail,
                ),
            )
            model.onAppear()
            model.onTapRepeatScan()
        }
        compose.waitUntil(
            5000,
        ) {
            started.isCompleted
        }
        compose.runOnIdle {
            model.onTapBack()
            model.onDisappear()
            model.onAppear()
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
            assertNull(
                fixture.router.sheet,
            )
            assertTrue(
                fixture.router.state.value.screenEntries
                    .isEmpty(),
            )
            assertEquals(
                original,
                model.report,
            )
            assertTrue(
                model.state.value is ReportDetailContentState,
            )
            assertNull(
                fixture.messager.message.value,
            )
            model.onDisappear()
        }
    }

    @Test
    fun existingGenerationOpensItsSheetWithoutAnotherAccessRequestOrGeneration() {
        val backend = SubscriptionBackendRepositoryDouble()
        val original =
            UltrasoundExaminationReportPreviewFactory.makeReport().let {
                it.copy(
                    actualModelReport =
                        it.actualModelReport.copy(
                            generation =
                                UltrasoundReportGeneration(
                                    UltrasoundReportGenerationStatus
                                        .generating,
                                ),
                        ),
                )
            }
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeSubscriptionBackendRepository = {
                    backend
                },
            )
        val model =
            ReportDetailViewModel(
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
                onStartReportGeneration =
                    fixture.onStartReportGeneration,
                currentReport = fixture.currentReport,
                observeReports = fixture.observeReports,
                initialReport = original,
            )
        compose.setContent {
            DThemeWrapperModifier {
                ReportDetailScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle { model.onTapRepeatScan() }
        compose.runOnIdle {
            assertEquals(
                0,
                backend.statusCount,
            )
            val arguments = fixture.router.sheet!!.arguments as ReportReceivedArguments
            assertEquals(
                original,
                arguments.report,
            )
            assertFalse(
                arguments.isReportNavigationAvailable,
            )
        }
        compose
            .onNodeWithTag(
                "reportDetail.share",
            )
            .assertDoesNotExist()
    }

    @Test
    fun noAccessAndExhaustedQuotaRouteWithoutStartingGeneration() {
        val backend = SubscriptionBackendRepositoryDouble()
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeSubscriptionBackendRepository = {
                    backend
                },
            )
        val model =
            ReportDetailViewModel(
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
                onStartReportGeneration =
                    fixture.onStartReportGeneration,
                currentReport = fixture.currentReport,
                observeReports = fixture.observeReports,
                initialReport =
                    UltrasoundExaminationReportPreviewFactory
                        .makeReport(),
            )
        compose.setContent {}
        compose.runOnIdle { model.onTapRepeatScan() }
        compose.waitUntil(
            5000,
        ) {
            fixture.router.state.value.currentScreenEntry.route.type ==
                ScreenType.subscriptionPaywall
        }
        compose.runOnIdle {
            fixture.router.pop()
            backend.readStatus = {
                fixture.subscriptionStatus(
                    availableCountPerDay = 0,
                )
            }
            model.onTapRepeatScan()
        }
        compose.waitUntil(
            5000,
        ) {
            fixture.router.sheet?.type == SheetType.requestLimitExceeded
        }
        compose.runOnIdle {
            assertTrue(
                model.state.value is ReportDetailContentState,
            )
        }
    }

    @Test
    fun photoArgumentsContinueObservingTheReportWhenDetailDisappears() {
        val original =
            UltrasoundExaminationReportPreviewFactory
                .makeReport(
                    isPhotosIncluded = true,
                )
        var current = original
        val observers = mutableListOf<(UltrasoundExaminationReport) -> Unit>()
        val fixture =
            AndroidTestModuleFactory(
                context,
                currentReport = { current },
                observeReports = { callback ->
                    observers += callback
                    AutoCloseable { observers -= callback }
                },
            )
        val model =
            ReportDetailViewModel(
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
                onStartReportGeneration =
                    fixture.onStartReportGeneration,
                currentReport = fixture.currentReport,
                observeReports = fixture.observeReports,
                initialReport = original,
            )
        val scope =
            CoroutineScope(
                SupervisorJob() + Dispatchers.Main.immediate,
            )
        val observed =
            mutableListOf<
                Pair<List<UltrasoundExaminationScanPhoto>, List<UltrasoundExaminationPhotoRemarks>>
            >()
        compose.setContent {}
        try {
            compose.runOnIdle {
                model.onAppear()
                model.onTapPhoto(
                    original.examinationData.photos.single(),
                )
                val arguments =
                    fixture.router.state.value.currentScreenEntry.route.arguments
                        as PhotoViewArguments
                scope.launch { arguments.observePhotoChanges!!().collect { observed += it } }
                model.onDisappear()
                assertEquals(
                    1,
                    observers.size,
                )
                current =
                    original.copy(
                        examinationData =
                            original.examinationData.copy(
                                photos = emptyList(),
                            ),
                    )
                observers.toList().forEach {
                    it(
                        current,
                    )
                }
                assertTrue(
                    arguments.getPhotos().isEmpty(),
                )
                assertNull(
                    arguments.onDelete,
                )
            }
            compose.waitUntil(
                5000,
            ) {
                observed.lastOrNull()?.first?.isEmpty() == true
            }
            compose.runOnIdle {
                model.onAppear()
                model.onAppear()
                assertEquals(
                    2,
                    observers.size,
                )
                assertEquals(
                    current,
                    model.report,
                )
                model.onDisappear()
            }
        } finally {
            compose.runOnIdle { scope.cancel() }
        }
    }

    @Test
    fun copyUsesTheChosenVersionAndShareKeepsTheWholeExamination() {
        val original = UltrasoundExaminationReportPreviewFactory.makeReport()
        val older =
            original.actualModelReport.copy(
                id = "older",
                description = "Previous response",
            )
        val report =
            original.copy(
                previousModelReports =
                    listOf(
                        older,
                    ),
            )
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val model =
            ReportDetailViewModel(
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
                onStartReportGeneration =
                    fixture.onStartReportGeneration,
                currentReport = fixture.currentReport,
                observeReports = fixture.observeReports,
                initialReport = report,
            )
        compose.setContent {
            DThemeWrapperModifier {
                ReportDetailScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.onTapCopy(
                older,
                context,
            )
            val clipboard =
                context.getSystemService(
                    Context.CLIPBOARD_SERVICE,
                ) as ClipboardManager
            assertEquals(
                older.plainText(
                    fixture.l10n,
                ),
                clipboard.primaryClip!!
                    .getItemAt(
                        0,
                    )
                    .text
                    .toString(),
            )
            clipboard.clearPrimaryClip()
            model.onTapShare()
            assertEquals(
                report,
                (fixture.router.sheet!!.arguments as ShareArguments)
                    .report,
            )
        }
    }
}
