package com.medical.doglyad.ai.tests

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.module.history.*
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class HistoryRegressionInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().context

    @Test
    fun firstVisitReadsAnEmptyHistoryWithoutAnyPreviousFailure() {
        val fixture =
            AndroidTestModuleFactory(
                context,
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
            model.state.value is HistoryEmptyState
        }
        compose
            .onNodeWithTag(
                "history.loadedCount.0",
            )
            .assertIsDisplayed()
        compose
            .onNodeWithText(
                fixture.l10n[L10NKey.historyEmptyDescription],
            )
            .assertIsDisplayed()
        compose
            .onNodeWithTag(
                "history.bottom",
            )
            .assertTextEquals(
                fixture.l10n[L10NKey.buttonBack],
            )
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertDoesNotExist()
        RegressionCapture.save(
            compose,
            "010-History-empty",
        )
        compose
            .onNodeWithTag(
                "history.bottom",
            )
            .performClick()
    }

    @Test
    fun readsThreePagesAndReloadsThePersistedReportsOnANewVisit() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        seedHistory(
            fixture,
        )
        var model by
            mutableStateOf(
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
                ),
            )
        compose.setContent {
            key(
                model,
            ) {
                RegressionScreen(
                    fixture,
                ) {
                    HistoryScreenView(
                        model,
                    )
                }
            }
        }
        compose.runOnIdle { model.onAppear() }
        assertCount(
            model,
            20,
        )
        compose
            .onNodeWithText(
                "History 041",
            )
            .assertIsDisplayed()
        compose
            .onNodeWithText(
                fixture.l10n[L10NKey.dateTodayLabel],
            )
            .assertIsDisplayed()
        RegressionCapture.save(
            compose,
            "History-page-one",
        )
        showPatient(
            "History 027",
        )
        compose
            .onNodeWithText(
                fixture.l10n[L10NKey.dateYesterdayLabel],
            )
            .assertIsDisplayed()
        RegressionCapture.save(
            compose,
            "History-yesterday",
        )
        reachPageCount(
            model,
            40,
        )
        showPatient(
            "History 020",
        )
        RegressionCapture.save(
            compose,
            "History-page-two",
        )
        reachPageCount(
            model,
            41,
        )
        showPatient(
            "History 001",
        )
        RegressionCapture.save(
            compose,
            "History-page-three",
        )
        compose.runOnIdle {
            model.onDisappear()
            model =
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
            model.onAppear()
        }
        assertCount(
            model,
            20,
        )
        compose
            .onNodeWithText(
                "History 041",
            )
            .assertIsDisplayed()
        repeat(
            2,
        ) {
            val count = compose.runOnIdle { model.sections.sumOf { it.reports.size } }
            if (count < 41) {
                reachNextPage(
                    model,
                )
                compose.waitUntil(
                    5000,
                ) {
                    model.sections.sumOf { it.reports.size } > count
                }
            }
        }
        assertCount(
            model,
            41,
        )
        showPatient(
            "History 001",
        )
        compose.runOnIdle { model.onDisappear() }
    }

    @Test
    fun failedReadsRetainThePageAndRetryDisplaysTheNextTwentyReports() {
        var failingOffset: Int? = 0
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeReportRepository = { repository ->
                    HistoryReportRepositoryDouble(
                        repository,
                    ) { limit, offset ->
                        if (offset == failingOffset) {
                            failingOffset = null
                            throw IOException(
                                "One-shot history read failure",
                            )
                        }
                        repository.getReports(
                            limit,
                            offset,
                        )
                    }
                },
            )
        seedHistory(
            fixture,
        )
        var model by
            mutableStateOf(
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
                ),
            )
        compose.setContent {
            key(
                model,
            ) {
                RegressionScreen(
                    fixture,
                ) {
                    HistoryScreenView(
                        model,
                    )
                }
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
                "history.loadedCount.0",
            )
            .assertIsDisplayed()
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertIsDisplayed()
        compose
            .onNodeWithTag(
                "history.bottom",
            )
            .assertTextEquals(
                fixture.l10n[L10NKey.buttonUpdate],
            )
        RegressionCapture.save(
            compose,
            "History-first-page-failed",
        )
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .performTouchInput { click() }
        compose
            .onNodeWithTag(
                "history.bottom",
            )
            .performClick()
        assertCount(
            model,
            20,
        )
        compose
            .onNodeWithText(
                "History 041",
            )
            .assertIsDisplayed()
        compose.runOnIdle {
            model.onDisappear()
            failingOffset = 20
            model =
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
            model.onAppear()
        }
        assertCount(
            model,
            20,
        )
        reachNextPage(
            model,
        )
        compose.waitUntil(
            5000,
        ) {
            model.state.value is HistoryErrorState
        }
        compose
            .onNodeWithTag(
                "history.loadedCount.20",
            )
            .assertIsDisplayed()
        val retry = fixture.l10n[L10NKey.buttonRetry]
        compose
            .onNodeWithTag(
                "history.list",
            )
            .performScrollToNode(
                hasText(
                    retry,
                ),
            )
        compose
            .onNodeWithText(
                "History 022",
            )
            .assertIsDisplayed()
        compose
            .onNodeWithText(
                retry,
            )
            .assertIsDisplayed()
        RegressionCapture.save(
            compose,
            "History-next-page-failed",
        )
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .performTouchInput { click() }
        compose
            .onNodeWithText(
                retry,
            )
            .performClick()
        assertCount(
            model,
            40,
        )
        showPatient(
            "History 021",
        )
        compose
            .onAllNodesWithText(
                "History 021",
            )
            .assertCountEquals(
                1,
            )
        RegressionCapture.save(
            compose,
            "History-next-page-retried",
        )
        compose.runOnIdle { model.onDisappear() }
    }

    private fun showPatient(
        name: String,
    ) {
        compose
            .onNodeWithTag(
                "history.list",
            )
            .performScrollToNode(
                hasText(
                    name,
                ),
            )
        compose
            .onNodeWithText(
                name,
            )
            .assertIsDisplayed()
    }

    private fun reachNextPage(
        model: HistoryViewModel,
    ) {
        val footer = compose.runOnIdle { model.sections.sumOf { it.reports.size + 2 } }
        compose
            .onNodeWithTag(
                "history.list",
            )
            .performScrollToIndex(
                footer,
            )
    }

    private fun reachPageCount(
        model: HistoryViewModel,
        count: Int,
    ) {
        val isNextPageNeeded =
            compose.runOnIdle { model.sections.sumOf { it.reports.size } < count }
        if (isNextPageNeeded)
            reachNextPage(
                model,
            )
        assertCount(
            model,
            count,
        )
    }

    private fun assertCount(
        model: HistoryViewModel,
        count: Int,
    ) {
        compose.waitUntil(
            5000,
        ) {
            model.sections.sumOf { it.reports.size } == count
        }
        compose
            .onNodeWithTag(
                "history.loadedCount.$count",
            )
            .assertIsDisplayed()
    }

    private fun seedHistory(
        fixture: AndroidTestModuleFactory,
    ) {
        runBlocking {
            HistoryRegressionFixture.seed(
                fixture.container.ultrasoundReportRepository::
                    setReport,
            )
        }
    }
}
