package com.medical.doglyad.ai.module.reportreceived

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.router.ScreenType
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.reportdetail.ReportDetailArguments
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.DMessager
import com.medical.doglyad.ai.utility.ClientPlatformActions
import com.medical.doglyad.ai.utility.extension.showUnknownError
import kotlinx.coroutines.*

class ReportReceivedViewModel
constructor(
    container: DependencyContainer,
    private val messager: DMessager,
    router: DRouter,
    arguments: ReportReceivedArguments,
    getSubscriptionStatus: () -> SubscriptionStatus?,
    observeSubscriptionStatus:
        () -> kotlinx.coroutines.flow.Flow<
                SubscriptionStatus?
            >,
    onSubscriptionStatusUpdated:
        (SubscriptionStatus?) -> Unit,
    getSettingsAI: () -> SettingsAI,
    onRefreshSubscriptionStatus: suspend () -> Unit,
    private val getUserEmail: () -> String?,
    private val currentReport:
        (
            UltrasoundExaminationReport
        ) -> UltrasoundExaminationReport,
    private val observeReports:
        (
            (UltrasoundExaminationReport) -> Unit
        ) -> AutoCloseable,
    private val retryGeneration:
        suspend (
            UltrasoundExaminationReport
        ) -> UltrasoundExaminationReport,
) :
    DModuleViewModel<ReportReceivedStateInterface>(
        ReportReceivedContentState(
            currentReport(
                arguments.report,
            ),
        ),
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
            AnalyticsRouteDestination.BottomSheet(
                AnalyticsBottomSheet.reportReceived,
            ),
    ) {
    val isReportNavigationAvailable = arguments.isReportNavigationAvailable
    private var reportObservation: AutoCloseable? = null
    private var retryTask: Job? = null
    val userEmail = getUserEmail()

    val report: UltrasoundExaminationReport
        get() = state.value.report

    val actualModelReport: UltrasoundExaminationModelReport
        get() = report.actualModelReport

    val isCompleted: Boolean
        get() = actualModelReport.generation.status == UltrasoundReportGenerationStatus.completed

    val isGenerating: Boolean
        get() = actualModelReport.generation.status == UltrasoundReportGenerationStatus.generating

    val isWaitingForFirstToken: Boolean
        get() = isGenerating && displayedMarkdownText.isEmpty()

    val generationFailureTitle: L10NKey?
        get() =
            when (actualModelReport.generation.status) {
                UltrasoundReportGenerationStatus.generating,
                UltrasoundReportGenerationStatus.completed -> null
                UltrasoundReportGenerationStatus.interrupted ->
                    L10NKey.reportGenerationInterruptedLabel
                UltrasoundReportGenerationStatus.failed,
                UltrasoundReportGenerationStatus.cancelled ->
                    L10NKey.reportGenerationIncompleteLabel
            }

    val isRetryAvailable: Boolean
        get() =
            when (actualModelReport.generation.status) {
                UltrasoundReportGenerationStatus.generating,
                UltrasoundReportGenerationStatus.completed -> false
                UltrasoundReportGenerationStatus.interrupted,
                UltrasoundReportGenerationStatus.failed,
                UltrasoundReportGenerationStatus.cancelled -> true
            }

    val displayedMarkdownText: String
        get() =
            actualModelReport.markdownText(
                l10n,
            )

    private val response: String
        get() =
            actualModelReport.plainText(
                l10n,
            )

    val userEmailButtonTitle: String
        get() = l10n[L10NKey.buttonSendToEmail]

    val userEmailButtonBadge: DButtonBadgeData?
        get() =
            when (
                subscriptionAvailability(
                    SubscriptionPaidFeature
                        .sendingReportByEmail,
                )
            ) {
                SubscriptionFeatureAvailability.offered ->
                    DButtonBadgeData(
                        l10n[L10NKey.subscriptionProLabel],
                        isShimmering = true,
                    )
                SubscriptionFeatureAvailability.available,
                SubscriptionFeatureAvailability.unavailable -> null
            }

    override fun onInit() = observeCurrentReport()

    override fun onReappear() {
        when (val current = state.value) {
            is ReportReceivedLoadingState ->
                if (operationTask == null)
                    emit(
                        ReportReceivedContentState(
                            current.report,
                        ),
                    )
            else -> Unit
        }
        observeCurrentReport()
    }

    override fun onDisappear() {
        super.onDisappear()
        cancelReportTasks()
    }

    fun onTapBack() {
        cancelOperationTask()
        cancelReportTasks()
        coordinator.dismissSheet()
    }

    fun onTapRetryGeneration() {
        if (isPreviewSnapshot || !isRetryAvailable || retryTask != null) return
        val task =
            viewModelScope.launch(
                start = CoroutineStart.LAZY,
            ) {
                val ownedTask = currentCoroutineContext().job
                try {
                    val updated =
                        retryGeneration(
                            report,
                        )
                    ensureActive()
                    if (retryTask === ownedTask)
                        publishReport(
                            updated,
                        )
                } catch (
                error: CancellationException,
                ) {
                    throw error
                } catch (
                error: Exception,
                ) {
                    if (isActive && retryTask === ownedTask)
                        messager.showUnknownError(
                            l10n,
                        )
                } finally {
                    if (retryTask === ownedTask) retryTask = null
                }
            }
        retryTask = task
        task.start()
    }

    fun onTapReport() {
        if (isPreviewSnapshot || !isCompleted || !isReportNavigationAvailable) return
        when (state.value) {
            is ReportReceivedLoadingState -> return
            else -> Unit
        }
        analytics.buttonTapped(
            AnalyticsButton.reportReceivedOpen,
        )
        cancelOperationTask()
        cancelReportTasks()
        coordinator.dismissSheet()
        coordinator.screen(
            ScreenType.reportDetail,
            ReportDetailArguments(
                report,
            ),
        )
    }

    fun onTapUserEmail() {
        if (isPreviewSnapshot || !isCompleted || operationTask != null) return
        when (state.value) {
            is ReportReceivedLoadingState -> return
            else -> Unit
        }
        analytics.buttonTapped(
            AnalyticsButton.reportReceivedEmail,
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.hasCurrentValue to
                        AnalyticsValue.Bool(
                            userEmail != null,
                        ),
                ),
            ),
        )
        val email = userEmail ?: return
        coordinator.run(
            SubscriptionPaidFeature.sendingReportByEmail,
            isSheetDismissedOnSubscriptionPaywall = true,
        ) {
            sendReportEmail(
                email,
            )
        }
    }

    fun onTapCopy(
        context: Context,
    ) {
        if (isPreviewSnapshot || !isCompleted) return
        when (state.value) {
            is ReportReceivedLoadingState -> return
            else -> Unit
        }
        analytics.buttonTapped(
            AnalyticsButton.reportReceivedCopy,
        )
        ClientPlatformActions(
                context,
            )
            .copy(
                response,
            )
        messager.show(
            DMessageType.success,
            l10n[L10NKey.reportReceivedCopyMessageTitle],
            l10n[
                L10NKey.reportReceivedCopyMessageDescription],
        )
    }

    private fun observeCurrentReport() {
        if (reportObservation == null) {
            reportObservation = observeReports { updated ->
                if (updated.id == report.id) {
                    if (
                        actualModelReport.generation.status !=
                            updated.actualModelReport.generation.status
                    ) {
                        when (updated.actualModelReport.generation.status) {
                            UltrasoundReportGenerationStatus.failed,
                            UltrasoundReportGenerationStatus.interrupted ->
                                messager.showUnknownError(
                                    l10n,
                                )
                            UltrasoundReportGenerationStatus.generating,
                            UltrasoundReportGenerationStatus.completed,
                            UltrasoundReportGenerationStatus.cancelled -> Unit
                        }
                    }
                    publishReport(
                        updated,
                    )
                }
            }
        }
        publishReport(
            currentReport(
                report,
            ),
        )
    }

    private fun publishReport(
        updated: UltrasoundExaminationReport,
    ) {
        when (val current = state.value) {
            is ReportReceivedContentState ->
                emit(
                    current.copy(
                        report = updated,
                    ),
                )
            is ReportReceivedLoadingState ->
                emit(
                    current.copy(
                        report = updated,
                    ),
                )
            is ReportReceivedDeliveryErrorState ->
                emit(
                    ReportReceivedContentState(
                        updated,
                    ),
                )
        }
    }

    private fun sendReportEmail(
        userEmail: String,
    ) {
        if (operationTask != null) return
        when (state.value) {
            is ReportReceivedLoadingState -> return
            else -> Unit
        }
        val capturedReport = report
        val config = container.applicationConfig.ultrasound
        emit(
            ReportReceivedLoadingState(
                capturedReport,
            ),
        )
        performLocalOperation(
            execute = {
                container.userSettingsRepository.sendEmail(
                    capturedReport.makeEmail(
                        userEmail,
                        container
                            .ultrasoundExaminationTypesById,
                        ScanPhotoEncodingOptions(
                            config
                                .scanPhotoResizeMaxDimension,
                            config
                                .scanPhotoCompressionQuality,
                        ),
                        l10n,
                    ),
                )
            },
            onSuccess = {
                emit(
                    ReportReceivedContentState(
                        report,
                    ),
                )
                messager.show(
                    DMessageType.success,
                    l10n[
                        L10NKey
                            .shareUserEmailSuccessMessageTitle],
                    l10n[
                        L10NKey
                            .shareUserEmailSuccessMessageDescription],
                )
            },
            onFailure = { error ->
                emit(
                    ReportReceivedDeliveryErrorState(
                        report,
                        error,
                    ),
                )
                messager.showUnknownError(
                    l10n,
                )
            },
        )
    }

    private fun cancelReportTasks() {
        retryTask?.cancel()
        retryTask = null
        reportObservation?.close()
        reportObservation = null
    }
}
