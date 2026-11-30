package com.medical.doglyad.ai.module.history

import androidx.compose.runtime.*
import androidx.lifecycle.viewModelScope
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.application.router.DRouter
import com.medical.doglyad.ai.application.viewmodel.DModuleViewModel
import com.medical.doglyad.ai.core.DependencyContainer
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.reportdetail.ReportDetailArguments
import com.medical.doglyad.ai.module.reportreceived.ReportReceivedArguments
import com.medical.doglyad.ai.ui.DMessager
import com.medical.doglyad.ai.utility.extension.showUnknownError
import io.ivangalkindeveloper.router.*
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class HistoryViewModel
constructor(
    private val messager: DMessager,
    container: DependencyContainer,
    router: DRouter,
    getSubscriptionStatus: () -> SubscriptionStatus?,
    observeSubscriptionStatus:
        () -> kotlinx.coroutines.flow.Flow<
                SubscriptionStatus?
            >,
    onSubscriptionStatusUpdated:
        (SubscriptionStatus?) -> Unit,
    getSettingsAI: () -> SettingsAI,
    onRefreshSubscriptionStatus: suspend () -> Unit,
    private val currentReport:
        (
            UltrasoundExaminationReport
        ) -> UltrasoundExaminationReport,
    private val observeReports:
        (
            (UltrasoundExaminationReport) -> Unit
        ) -> AutoCloseable,
    private val sectionBuilder: HistoryDaySectionBuilder =
        HistoryDaySectionBuilder(
            locale = container.l10n.locale,
            todayTitle =
                container.l10n[L10NKey.dateTodayLabel],
            yesterdayTitle =
                container.l10n[L10NKey.dateYesterdayLabel],
        ),
) :
    DModuleViewModel<HistoryStateInterface>(
        HistoryInitialState(),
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
                AnalyticsScreen.history,
            ),
    ) {
    var sections by
        mutableStateOf<List<HistoryDaySection>>(
            emptyList(),
        )
        private set

    var nextOffset by
        mutableStateOf<Int?>(
            null,
        )
        private set

    private var reportObservation: AutoCloseable? = null
    private val historyConfig = container.applicationConfig.history
    private var offsetLoadingID: UUID? = null
    private var offsetLoadingTask: Job? = null

    val pageSize: Int
        get() = historyConfig.pageSize

    override fun onInit() {
        observeReportUpdates()
        loadInitialPage()
    }

    override fun onReappear() {
        observeReportUpdates()

        when (state.value) {
            is HistoryInitialState -> loadInitialPage()
            else -> Unit
        }
    }

    override fun onDisappear() {
        super.onDisappear()
        reportObservation?.close()
        reportObservation = null
        offsetLoadingTask?.cancel()
        offsetLoadingTask = null
        offsetLoadingID = null
    }

    fun configurePreview(
        state: HistoryStateInterface,
        reports: List<UltrasoundExaminationReport>,
        nextOffset: Int? = null,
    ) {
        check(
            com.medical.doglyad.ai.BuildConfig.DEBUG,
        )
        sections =
            sectionBuilder.appending(
                reports,
                emptyList(),
            )
        this.nextOffset = nextOffset
        preparePreview(
            state,
        )
    }

    fun onTapBack() {
        analytics.buttonTapped(
            AnalyticsButton.historyBack,
        )
        cancelOperationTask()
        offsetLoadingTask?.cancel()
        offsetLoadingTask = null
        offsetLoadingID = null
        coordinator.pop()
    }

    fun onTapReport(
        value: UltrasoundExaminationReport,
    ) {
        analytics.buttonTapped(
            AnalyticsButton.historyReport,
        )
        val report =
            currentReport(
                value,
            )
        val generation = report.actualModelReport.generation
        when (generation.status) {
            UltrasoundReportGenerationStatus.generating ->
                coordinator.sheet(
                    SheetType.reportReceived,
                    ReportReceivedArguments(
                        report = report,
                    ),
                )
            UltrasoundReportGenerationStatus.completed,
            UltrasoundReportGenerationStatus.interrupted,
            UltrasoundReportGenerationStatus.failed,
            UltrasoundReportGenerationStatus.cancelled ->
                coordinator.screen(
                    ScreenType.reportDetail,
                    ReportDetailArguments(
                        report,
                    ),
                )
        }
    }

    fun onTapRetry() = loadInitialPage()

    fun onOffsetAppear() = loadNextOffset()

    private fun observeReportUpdates() {
        if (reportObservation != null) return
        reportObservation = observeReports { report ->
            var values = sections.flatMap { it.reports }
            val index = values.indexOfFirst { it.id == report.id }
            if (index >= 0) {
                val previous = values[index].actualModelReport.generation
                val next = report.actualModelReport.generation
                if (previous.status == next.status && previous.id == next.id) return@observeReports
                values = values.toMutableList().apply { this[index] = report }
            } else values = values + report
            sections =
                sectionBuilder.appending(
                    values.sortedByDescending {
                        Instant.parse(
                            it.date,
                        )
                    },
                    emptyList(),
                )
        }
    }

    private fun loadInitialPage() {
        if (isPreviewSnapshot) return
        cancelOperationTask()
        offsetLoadingTask?.cancel()
        offsetLoadingTask = null
        offsetLoadingID = null
        performLocalOperation(
            execute = {
                container.ultrasoundReportRepository
                    .getReports(
                        pageSize,
                        0,
                    )
            },
            onSuccess = {
                append(
                    it.map(
                        currentReport,
                    ),
                    emptyList(),
                    0,
                )
            },
            onFailure = {
                emit(
                    HistoryErrorState(
                        it,
                    ),
                )
                messager.showUnknownError(
                    l10n,
                )
            },
        )
    }

    private fun loadNextOffset() {
        if (isPreviewSnapshot || offsetLoadingTask != null) return
        val offset = nextOffset ?: return
        val id = UUID.randomUUID()
        offsetLoadingID = id
        val task =
            viewModelScope.launch(
                start = CoroutineStart.LAZY,
            ) {
                try {
                    val reports =
                        container.ultrasoundReportRepository
                            .getReports(
                                pageSize,
                                offset,
                            )
                    if (isActive && offsetLoadingID == id)
                        append(
                            reports.map(
                                currentReport,
                            ),
                            sections,
                            offset,
                        )
                } catch (
                error: CancellationException,
                ) {
                    throw error
                } catch (
                error: Exception,
                ) {
                    if (isActive && offsetLoadingID == id) {
                        emit(
                            HistoryErrorState(
                                error,
                            ),
                        )
                        messager.showUnknownError(
                            l10n,
                        )
                    }
                } finally {
                    if (offsetLoadingID == id) {
                        offsetLoadingTask = null
                        offsetLoadingID = null
                    }
                }
            }
        offsetLoadingTask = task
        task.start()
    }

    private fun append(
        reports: List<UltrasoundExaminationReport>,
        sections: List<HistoryDaySection>,
        offset: Int,
    ) {
        val ids = sections.flatMap { section -> section.reports.map { it.id } }.toMutableSet()
        val uniqueReports =
            reports.filter {
                ids.add(
                    it.id,
                )
            }
        val updated =
            sectionBuilder.appending(
                uniqueReports,
                sections,
            )
        if (updated.isEmpty()) {
            emit(
                HistoryEmptyState(),
            )
            return
        }
        this.sections = updated
        nextOffset = if (reports.size == pageSize) offset + reports.size else null
        emit(
            HistoryContentState(),
        )
    }
}
