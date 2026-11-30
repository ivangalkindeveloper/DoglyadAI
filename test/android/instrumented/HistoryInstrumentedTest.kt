package com.medical.doglyad.ai.tests

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.history.*
import com.medical.doglyad.ai.module.reportdetail.ReportDetailArguments
import com.medical.doglyad.ai.module.reportreceived.ReportReceivedArguments
import com.medical.doglyad.ai.utility.mock.UltrasoundExaminationReportPreviewFactory
import java.time.Instant
import java.time.ZoneId
import java.util.Locale
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class HistoryInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().context

    @Test
    fun inactiveGenerationsOpenDetailsAndObservationFollowsTheScreen() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        var activeObservations = 0
        val model =
            HistoryViewModel(
                messager = fixture.messager,
                container = fixture.container,
                router = fixture.router,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                getSettingsAI = fixture.getSettingsAI,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
                currentReport = { it },
                observeReports = {
                    activeObservations += 1
                    AutoCloseable { activeObservations -= 1 }
                },
            )
        compose.setContent {}
        compose.runOnIdle {
            model.onAppear()
            model.onAppear()
            assertEquals(
                1,
                activeObservations,
            )
            model.onDisappear()
            assertEquals(
                0,
                activeObservations,
            )
            model.onAppear()
            assertEquals(
                1,
                activeObservations,
            )
            for (status in
                listOf(
                    UltrasoundReportGenerationStatus
                        .interrupted,
                    UltrasoundReportGenerationStatus.failed,
                    UltrasoundReportGenerationStatus
                        .cancelled,
                    UltrasoundReportGenerationStatus
                        .completed,
                )) {
                val source = UltrasoundExaminationReportPreviewFactory.makeReport()
                val report =
                    source.copy(
                        actualModelReport =
                            source.actualModelReport.copy(
                                generation =
                                    source.actualModelReport.generation
                                        .copy(
                                            status = status,
                                            sequence = 1,
                                        ),
                            ),
                    )
                model.onTapReport(
                    report,
                )
                val route = fixture.router.state.value.screenEntries.last().route
                assertEquals(
                    ScreenType.reportDetail,
                    route.type,
                )
                assertEquals(
                    report,
                    (route.arguments as ReportDetailArguments)
                        .report,
                )
                assertNull(
                    fixture.router.state.value.sheetEntry,
                )
            }
            model.onDisappear()
            assertEquals(
                0,
                activeObservations,
            )
        }
    }

    @Test
    fun pagesLoadOnlyAtTheVisibleEndAndRetryRetainsCardsWithoutReadingTheFirstPage() {
        val calls = mutableListOf<Int>()
        val date =
            Instant.parse(
                "2026-11-17T12:00:00Z",
            )
        var isNextPageFailure = true
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeReportRepository = { delegate ->
                    HistoryReportRepositoryDouble(
                        delegate,
                    ) { limit, offset ->
                        calls += offset
                        when (offset) {
                            0 ->
                                (0 until limit).map {
                                    UltrasoundExaminationReportPreviewFactory
                                        .makeReport(
                                            date,
                                        )
                                        .copy(
                                            id = "report-$it",
                                        )
                                }
                            limit -> {
                                if (isNextPageFailure)
                                    throw java.io
                                        .IOException(
                                            "page read",
                                        )
                                listOf(
                                    UltrasoundExaminationReportPreviewFactory
                                        .makeReport(
                                            date,
                                        )
                                        .copy(
                                            id =
                                                "report-${limit - 1}",
                                        ),
                                    UltrasoundExaminationReportPreviewFactory
                                        .makeReport(
                                            date,
                                        )
                                        .copy(
                                            id = "new",
                                        ),
                                )
                            }
                            else ->
                                error(
                                    "Unexpected page",
                                )
                        }
                    }
                },
            )
        val model =
            HistoryViewModel(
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
                currentReport = fixture.currentReport,
                observeReports = fixture.observeReports,
            )
        compose.setContent {
            RegressionScreen(
                fixture,
            ) {
                HistoryScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle { model.onAppear() }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is HistoryContentState
        }
        compose.runOnIdle {
            assertEquals(
                listOf(
                    0,
                ),
                calls,
            )
            assertEquals(
                model.pageSize,
                model.sections.sumOf { it.reports.size },
            )
        }
        compose
            .onNodeWithTag(
                "history.list",
            )
            .performScrollToIndex(
                model.pageSize + 2,
            )
        compose.waitUntil(
            5000,
        ) {
            model.state.value is HistoryErrorState
        }
        compose.runOnIdle {
            assertEquals(
                model.pageSize,
                model.sections.sumOf { it.reports.size },
            )
            assertEquals(
                model.pageSize,
                model.nextOffset,
            )
            isNextPageFailure = false
        }
        compose
            .onNodeWithTag(
                "history.bottom",
            )
            .assertDoesNotExist()
        compose
            .onNodeWithTag(
                "history.list",
            )
            .performScrollToNode(
                hasText(
                    fixture.l10n[
                            com.medical.doglyad.ai.application.l10n.L10NKey
                                .buttonRetry],
                ),
            )
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .performTouchInput { click() }
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertDoesNotExist()
        compose
            .onNodeWithText(
                fixture.l10n[
                        com.medical.doglyad.ai.application.l10n.L10NKey
                            .buttonRetry],
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            model.state.value is HistoryContentState
        }
        compose.runOnIdle {
            assertEquals(
                listOf(
                    0,
                    model.pageSize,
                    model.pageSize,
                ),
                calls,
            )
            assertEquals(
                model.pageSize + 1,
                model.sections.sumOf { it.reports.size },
            )
            assertNull(
                model.nextOffset,
            )
        }
        compose.runOnIdle { model.onDisappear() }
    }

    @Test
    fun duplicateRowsDoNotChangeTheDatabaseOffsetOrRepeatAnActivePageRead() {
        val calls = mutableListOf<Int>()
        val gate = CompletableDeferred<Unit>()
        val report = UltrasoundExaminationReportPreviewFactory.makeReport()
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeReportRepository = { delegate ->
                    HistoryReportRepositoryDouble(
                        delegate,
                    ) { limit, offset ->
                        calls += offset
                        if (offset > 0) gate.await()
                        if (offset < limit * 2)
                            List(
                                limit,
                            ) {
                                report
                            }
                        else emptyList()
                    }
                },
            )
        val model =
            HistoryViewModel(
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
                currentReport = fixture.currentReport,
                observeReports = fixture.observeReports,
            )
        compose.setContent {}
        compose.runOnIdle { model.onAppear() }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is HistoryContentState
        }
        compose.runOnIdle {
            assertEquals(
                1,
                model.sections.single().reports.size,
            )
            model.onOffsetAppear()
            model.onOffsetAppear()
        }
        compose.waitUntil(
            5000,
        ) {
            calls.size == 2
        }
        compose.runOnIdle {
            gate.complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            model.nextOffset == model.pageSize * 2
        }
        compose.runOnIdle { model.onOffsetAppear() }
        compose.waitUntil(
            5000,
        ) {
            model.nextOffset == null
        }
        compose.runOnIdle {
            assertEquals(
                listOf(
                    0,
                    model.pageSize,
                    model.pageSize * 2,
                ),
                calls,
            )
            assertEquals(
                1,
                model.sections.single().reports.size,
            )
            model.onDisappear()
        }
    }

    @Test
    fun cancelledPageCannotReplaceContentAfterReappearing() {
        val started = CompletableDeferred<Unit>()
        val gate = CompletableDeferred<Unit>()
        val finished = CompletableDeferred<Unit>()
        val calls = mutableListOf<Int>()
        val report = UltrasoundExaminationReportPreviewFactory.makeReport()
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeReportRepository = { delegate ->
                    HistoryReportRepositoryDouble(
                        delegate,
                    ) { limit, offset ->
                        calls += offset
                        if (offset == 0)
                            List(
                                limit,
                            ) {
                                report.copy(
                                    id = "$it",
                                )
                            }
                        else {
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
                            listOf(
                                report.copy(
                                    id = "late",
                                ),
                            )
                        }
                    }
                },
            )
        val model =
            HistoryViewModel(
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
                currentReport = fixture.currentReport,
                observeReports = fixture.observeReports,
            )
        compose.setContent {}
        compose.runOnIdle { model.onAppear() }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is HistoryContentState
        }
        compose.runOnIdle { model.onOffsetAppear() }
        compose.waitUntil(
            5000,
        ) {
            started.isCompleted
        }
        compose.runOnIdle {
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
            assertEquals(
                listOf(
                    0,
                    model.pageSize,
                ),
                calls,
            )
            assertEquals(
                model.pageSize,
                model.sections.sumOf { it.reports.size },
            )
            assertEquals(
                model.pageSize,
                model.nextOffset,
            )
            assertFalse(
                model.sections
                    .flatMap { it.reports }
                    .any { it.id == "late" },
            )
            model.onDisappear()
        }
    }

    @Test
    fun initialReadFailureShowsRefreshThenAValidEmptyListShowsBack() {
        var isFailure = true
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeReportRepository = { delegate ->
                    HistoryReportRepositoryDouble(
                        delegate,
                    ) { _, _ ->
                        if (isFailure)
                            throw java.io.IOException(
                                "locked",
                            )
                        emptyList()
                    }
                },
            )
        val model =
            HistoryViewModel(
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
                currentReport = fixture.currentReport,
                observeReports = fixture.observeReports,
            )
        compose.setContent {
            RegressionScreen(
                fixture,
            ) {
                HistoryScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle { model.onAppear() }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is HistoryErrorState
        }
        compose
            .onNodeWithTag(
                "history.bottom",
            )
            .assertTextEquals(
                fixture.l10n[
                        com.medical.doglyad.ai.application.l10n.L10NKey
                            .buttonUpdate],
            )
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .performTouchInput { click() }
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertDoesNotExist()
        compose.runOnIdle { isFailure = false }
        compose
            .onNodeWithTag(
                "history.bottom",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            model.state.value is HistoryEmptyState
        }
        compose
            .onNodeWithTag(
                "history.bottom",
            )
            .assertTextEquals(
                fixture.l10n[
                        com.medical.doglyad.ai.application.l10n.L10NKey
                            .buttonBack],
            )
        compose.runOnIdle { model.onDisappear() }
    }

    @Test
    fun liveUpdatesIgnoreTokenChangesButRouteUsingTheLatestReportAndGenerationIdentity() {
        val report =
            UltrasoundExaminationReportPreviewFactory.makeReport().let {
                it.copy(
                    actualModelReport =
                        it.actualModelReport.copy(
                            generation =
                                UltrasoundReportGeneration(
                                    UltrasoundReportGenerationStatus
                                        .generating,
                                    "generation-1",
                                ),
                        ),
                )
            }
        var latestReport = report
        var reportObserver: ((UltrasoundExaminationReport) -> Unit)? = null
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeReportRepository = { delegate ->
                    HistoryReportRepositoryDouble(
                        delegate,
                    ) { _, _ ->
                        listOf(
                            report,
                        )
                    }
                },
            )
        val model =
            HistoryViewModel(
                currentReport = { latestReport },
                observeReports = { observer ->
                    reportObserver = observer
                    AutoCloseable { reportObserver = null }
                },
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
        compose.setContent {}
        compose.runOnIdle { model.onAppear() }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is HistoryContentState
        }
        val tokenReport =
            report.copy(
                actualModelReport =
                    report.actualModelReport.copy(
                        description = "Latest token",
                    ),
            )
        compose.runOnIdle {
            latestReport = tokenReport
            reportObserver?.invoke(
                tokenReport,
            )
        }
        compose.waitForIdle()
        compose.runOnIdle {
            assertEquals(
                report,
                model.sections.single().reports.single(),
            )
            model.onTapReport(
                report,
            )
            val sheet = fixture.router.state.value.sheetEntry!!
            assertEquals(
                SheetType.reportReceived,
                sheet.route.type,
            )
            assertEquals(
                tokenReport,
                (sheet.route.arguments as ReportReceivedArguments)
                    .report,
            )
            fixture.router.dismissSheet()
        }
        val completed =
            tokenReport.copy(
                actualModelReport =
                    tokenReport.actualModelReport.copy(
                        generation =
                            UltrasoundReportGeneration(
                                UltrasoundReportGenerationStatus
                                    .completed,
                                "generation-1",
                            ),
                    ),
            )
        compose.runOnIdle {
            latestReport = completed
            reportObserver?.invoke(
                completed,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            model.sections.single().reports.single() == completed
        }
        compose.runOnIdle {
            model.onTapReport(
                report,
            )
            val screen = fixture.router.state.value.screenEntries.last().route
            assertEquals(
                ScreenType.reportDetail,
                screen.type,
            )
            assertEquals(
                completed,
                (screen.arguments as ReportDetailArguments)
                    .report,
            )
        }
        val restarted =
            completed.copy(
                actualModelReport =
                    completed.actualModelReport.copy(
                        generation =
                            UltrasoundReportGeneration(
                                UltrasoundReportGenerationStatus
                                    .completed,
                                "generation-2",
                            ),
                    ),
            )
        compose.runOnIdle {
            latestReport = restarted
            reportObserver?.invoke(
                restarted,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            model.sections.single().reports.single() == restarted
        }
        compose.runOnIdle { model.onDisappear() }
    }

    @Test
    fun sectionBuilderUsesCalendarDaysAcrossDstAndAppendsWithoutMutatingPriorSections() {
        val builder =
            HistoryDaySectionBuilder(
                ZoneId.of(
                    "America/New_York",
                ),
                Locale.forLanguageTag(
                    "ru",
                ),
                "Сегодня",
                "Вчера",
            )
        val now =
            Instant.parse(
                "2026-11-02T04:30:00Z",
            )
        val report =
            UltrasoundExaminationReportPreviewFactory
                .makeReport(
                    Instant.parse(
                        "2026-11-01T05:30:00Z",
                    ),
                )
        val first =
            builder.appending(
                listOf(
                    report,
                ),
                emptyList(),
                now,
            )
        val updated =
            builder.appending(
                listOf(
                    report.copy(
                        id = "second",
                        date = "2026-11-01T06:30:00Z",
                    ),
                    report.copy(
                        id = "yesterday",
                        date = "2026-11-01T03:30:00Z",
                    ),
                    report.copy(
                        id = "past",
                        date = "2025-10-30T12:00:00Z",
                    ),
                ),
                first,
                now,
            )
        assertEquals(
            1,
            first.single().reports.size,
        )
        assertEquals(
            listOf(
                "Сегодня",
                "Вчера",
                "30 октября 2025",
            ),
            updated.map { it.title },
        )
        assertEquals(
            listOf(
                2,
                1,
                1,
            ),
            updated.map { it.reports.size },
        )
    }
}
