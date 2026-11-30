package com.medical.doglyad.ai.module.reportdetail

import android.content.Context
import androidx.compose.runtime.*
import androidx.lifecycle.viewModelScope
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.coordinator.NavigationResolution
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.photoview.PhotoViewArguments
import com.medical.doglyad.ai.module.reportreceived.ReportReceivedArguments
import com.medical.doglyad.ai.module.selectneuralmodel.SelectNeuralModelArguments
import com.medical.doglyad.ai.module.share.ShareArguments
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.DMessager
import com.medical.doglyad.ai.utility.ClientPlatformActions
import com.medical.doglyad.ai.utility.extension.localizedDateTime
import com.medical.doglyad.ai.utility.extension.showUnknownError
import java.time.Instant
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*

class ReportDetailViewModel
constructor(
    container: DependencyContainer,
    private val messager: DMessager,
    router: DRouter,
    initialReport: UltrasoundExaminationReport,
    getSubscriptionStatus: () -> SubscriptionStatus?,
    observeSubscriptionStatus:
        () -> kotlinx.coroutines.flow.Flow<
                SubscriptionStatus?
            >,
    onSubscriptionStatusUpdated:
        (SubscriptionStatus?) -> Unit,
    getSettingsAI: () -> SettingsAI,
    onRefreshSubscriptionStatus: suspend () -> Unit,
    private val observeExaminationChanges:
        () -> kotlinx.coroutines.flow.Flow<Unit>,
    private val getSelectedTemplate:
        () -> UltrasoundExaminationTemplate?,
    private val getNeuralModel:
        () -> UltrasoundExaminationNeuralModel,
    private val onNeuralModelSelected:
        suspend (UltrasoundExaminationNeuralModel) -> Unit,
    private val currentReport:
        (
            UltrasoundExaminationReport
        ) -> UltrasoundExaminationReport,
    private val observeReports:
        (
            (UltrasoundExaminationReport) -> Unit
        ) -> AutoCloseable,
    private val onStartReportGeneration:
        suspend (
            UltrasoundExaminationRequest, UltrasoundExaminationReport?,
        ) -> UltrasoundExaminationReport,
) :
    DModuleViewModel<ReportDetailStateInterface>(
        ReportDetailContentState(),
        container = container,
        router = router,
        getSubscriptionStatus = getSubscriptionStatus,
        observeSubscriptionStatus =
            observeSubscriptionStatus,
        getSettingsAI = getSettingsAI,
        onRefreshSubscriptionStatus =
            onRefreshSubscriptionStatus,
        onSubscriptionStatusUpdated =
            onSubscriptionStatusUpdated,
        analyticsDestination =
            AnalyticsRouteDestination.Screen(
                AnalyticsScreen.reportDetail,
            ),
    ) {
    var report by
        mutableStateOf(
            currentReport(
                initialReport,
            ),
        )
        private set

    private var neuralModel by
        mutableStateOf(
            getNeuralModel(),
        )
        private set

    private var template by
        mutableStateOf(
            getSelectedTemplate(),
        )
        private set

    private var reportObservation: AutoCloseable? = null
    private var examinationObservation: Job? = null

    val subTitle: String
        get() =
            "${report.examinationData.patientName}, ${Instant.parse(report.date).localizedDateTime(l10n.locale)}"

    val selectedNeuralModelTitle: String
        get() = neuralModel.title

    private val selectedTemplate: UltrasoundExaminationTemplate?
        get() = template

    override val settingsAI: SettingsAI
        get() = getSettingsAI()

    override fun onInit() = observeCurrentReport()

    override fun onReappear() {
        when (state.value) {
            is ReportDetailGenerationLoadingState ->
                if (operationTask == null)
                    emit(
                        ReportDetailContentState(),
                    )
            else -> Unit
        }
        observeCurrentReport()
    }

    override fun onDisappear() {
        super.onDisappear()
        cancelObservations()
    }

    fun photoCardConfiguration(
        photoId: String,
    ): DPhotoCardConfiguration =
        DPhotoCardConfiguration(
            badge =
                if (
                    report.actualModelReport.photoRemarks.any {
                        it.photoId == photoId && it.points.isNotEmpty()
                    }
                )
                    DPhotoCardConfiguration.Badge.Warning
                else null,
        )

    fun onTapBack() {
        cancelOperationTask()
        cancelObservations()
        analytics.buttonTapped(
            AnalyticsButton.reportDetailBack,
        )
        coordinator.pop()
    }

    fun onTapShare() {
        if (
            isPreviewSnapshot ||
                report.actualModelReport.generation.status !=
                    UltrasoundReportGenerationStatus.completed
        )
            return
        when (state.value) {
            is ReportDetailGenerationLoadingState -> return
            else -> Unit
        }
        analytics.buttonTapped(
            AnalyticsButton.reportDetailShare,
        )
        coordinator.sheet(
            SheetType.share,
            ShareArguments(
                report,
            ),
        )
    }

    fun onTapPhoto(
        photo: UltrasoundExaminationScanPhoto,
    ) {
        if (isPreviewSnapshot) return
        when (state.value) {
            is ReportDetailGenerationLoadingState -> return
            else -> Unit
        }
        val original = report
        coordinator.screen(
            ScreenType.photoView,
            PhotoViewArguments(
                getPhotos = {
                    currentReport(
                            original,
                        )
                        .examinationData
                        .photos
                },
                getPhotoRemarks = {
                    currentReport(
                            original,
                        )
                        .actualModelReport
                        .photoRemarks
                },
                observePhotoChanges = {
                    callbackFlow {
                        val observation = observeReports { updated ->
                            if (updated.id == original.id)
                                trySend(
                                    updated.examinationData.photos to
                                        updated.actualModelReport
                                            .photoRemarks,
                                )
                        }
                        val current =
                            currentReport(
                                original,
                            )
                        trySend(
                            current.examinationData.photos to
                                current.actualModelReport
                                    .photoRemarks,
                        )
                        awaitClose { observation.close() }
                    }
                },
                initialPhotoID = photo.id,
                subTitle = subTitle,
            ),
        )
    }

    fun onTapNeuralModelSelection() {
        if (isPreviewSnapshot) return
        when (state.value) {
            is ReportDetailGenerationLoadingState -> return
            else -> Unit
        }
        analytics.buttonTapped(
            AnalyticsButton.reportDetailNeuralModelSelection,
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.modelId to
                        AnalyticsValue.String(
                            getNeuralModel().id,
                        ),
                ),
            ),
        )
        coordinator.sheet(
            SheetType.selectNeuralModel,
            SelectNeuralModelArguments(
                getNeuralModel(),
                onNeuralModelSelected,
            ),
        )
    }

    fun onTapSettingsAI() {
        if (isPreviewSnapshot) return
        when (state.value) {
            is ReportDetailGenerationLoadingState -> return
            else -> Unit
        }
        analytics.buttonTapped(
            AnalyticsButton.reportDetailSettingsAI,
        )
        coordinator.screen(
            ScreenType.settingsAI,
        )
    }

    fun onTapRepeatScan() {
        if (isPreviewSnapshot || operationTask != null) return
        when (state.value) {
            is ReportDetailGenerationLoadingState -> return
            else -> Unit
        }
        when (report.actualModelReport.generation.status) {
            UltrasoundReportGenerationStatus.generating -> {
                openReceivedReport(
                    report,
                )
                return
            }
            UltrasoundReportGenerationStatus.completed,
            UltrasoundReportGenerationStatus.interrupted,
            UltrasoundReportGenerationStatus.failed,
            UltrasoundReportGenerationStatus.cancelled -> Unit
        }
        analytics.buttonTapped(
            AnalyticsButton.reportDetailRepeatScan,
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.modelId to
                        AnalyticsValue.String(
                            getNeuralModel().id,
                        ),
                ),
            ),
        )
        performLocalOperation(
            execute = {
                when (coordinator.prepareReportGeneration()) {
                    NavigationResolution.proceed -> performRepeatScan()
                    NavigationResolution.routed -> null
                }
            },
            onSuccess = { candidate ->
                if (candidate != null) {
                    report = candidate
                    emit(
                        ReportDetailContentState(),
                    )
                    openReceivedReport(
                        candidate,
                    )
                }
            },
            onFailure = ::onGenerationFailed,
        )
    }

    fun onTapCopy(
        report: UltrasoundExaminationModelReport,
        context: Context,
    ) {
        if (
            isPreviewSnapshot ||
                report.generation.status != UltrasoundReportGenerationStatus.completed
        )
            return
        when (state.value) {
            is ReportDetailGenerationLoadingState -> return
            else -> Unit
        }
        analytics.buttonTapped(
            AnalyticsButton.reportDetailCopy,
        )
        ClientPlatformActions(
                context,
            )
            .copy(
                report.plainText(
                    l10n,
                ),
            )
        messager.show(
            DMessageType.success,
            l10n[L10NKey.reportDetailModelCopyMessageTitle],
            l10n[
                L10NKey
                    .reportDetailModelCopyMessageDescription],
        )
    }

    private fun observeCurrentReport() {
        if (reportObservation == null)
            reportObservation = observeReports { updated ->
                if (updated.id == report.id) report = updated
            }
        if (examinationObservation == null)
            examinationObservation =
                viewModelScope.launch(
                    start = CoroutineStart.UNDISPATCHED,
                ) {
                    observeExaminationChanges().collect {
                        neuralModel = getNeuralModel()
                        template = getSelectedTemplate()
                    }
                }
        report =
            currentReport(
                report,
            )
        neuralModel = getNeuralModel()
        template = getSelectedTemplate()
    }

    private suspend fun performRepeatScan(): UltrasoundExaminationReport? {
        if (
            report.actualModelReport.generation.status ==
                UltrasoundReportGenerationStatus.generating
        ) {
            openReceivedReport(
                report,
            )
            return null
        }
        val original = report
        emit(
            ReportDetailGenerationLoadingState(),
        )
        val request =
            UltrasoundExaminationRequest(
                settingsAI = settingsAI,
                examinationData = original.examinationData,
                template = getSelectedTemplate()?.content,
                isRecommendationsIncluded =
                    container.userSettingsRepository
                        .getIsRecommendationsIncluded(),
                isPhotoRemarks =
                    container.userSettingsRepository
                        .getIsPhotoRemarks(),
                isDescriptionRemarks =
                    container.userSettingsRepository
                        .getIsDescriptionRemarks(),
            )
        currentCoroutineContext().ensureActive()
        return onStartReportGeneration(
            request,
            original,
        )
    }

    private fun onGenerationFailed(
        error: Throwable,
    ) {
        emit(
            ReportDetailErrorState(
                error,
            ),
        )
        messager.showUnknownError(
            l10n,
        )
    }

    private fun openReceivedReport(
        candidate: UltrasoundExaminationReport,
    ) {
        coordinator.sheet(
            SheetType.reportReceived,
            ReportReceivedArguments(
                report = candidate,
                isReportNavigationAvailable = false,
            ),
        )
    }

    private fun cancelObservations() {
        reportObservation?.close()
        reportObservation = null
        examinationObservation?.cancel()
        examinationObservation = null
    }
}
