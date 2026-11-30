package com.medical.doglyad.ai.tests

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.reportdetail.ReportDetailArguments
import com.medical.doglyad.ai.module.reportreceived.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.UltrasoundExaminationReportPreviewFactory
import io.ivangalkindeveloper.router.RouteSheet
import java.io.IOException
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ReportReceivedInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun generationUpdatesKeepTheirIdentityAndObservationsResumeOnlyOnce() {
        val initial =
            report(
                UltrasoundReportGenerationStatus.generating,
                "",
            )
        var current = initial
        var observer: ((UltrasoundExaminationReport) -> Unit)? = null
        var registrations = 0
        val fixture =
            AndroidTestModuleFactory(
                context,
                currentReport = { current },
                observeReports = { callback ->
                    registrations++
                    observer = callback
                    AutoCloseable { observer = null }
                },
            )
        val model =
            ReportReceivedViewModel(
                arguments =
                    ReportReceivedArguments(
                        report = initial,
                    ),
                container = fixture.container,
                router = fixture.router,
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
                messager = fixture.messager,
                observeReports = fixture.observeReports,
                getUserEmail = {
                    fixture.getUserSettings().email
                },
                retryGeneration =
                    fixture.onRetryReportGeneration,
            )
        compose.setContent {
            DThemeWrapperModifier {
                ReportReceivedBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.onAppear()
            model.onAppear()
        }
        compose
            .onNodeWithTag(
                "reportReceived.generating",
            )
            .assertIsDisplayed()
        compose
            .onNodeWithTag(
                "reportReceived.copy",
            )
            .assertDoesNotExist()
        compose.runOnIdle {
            val previousState = model.state.value
            observer!!(
                initial.copy(
                    id = "unrelated",
                ),
            )
            assertSame(
                previousState,
                model.state.value,
            )
            current =
                initial.copy(
                    actualModelReport =
                        initial.actualModelReport.copy(
                            description = "Partial",
                            generation =
                                UltrasoundReportGeneration(
                                    UltrasoundReportGenerationStatus
                                        .interrupted,
                                ),
                        ),
                )
            observer!!(
                current,
            )
            assertTrue(
                model.isRetryAvailable,
            )
            assertEquals(
                initial,
                previousState.report,
            )
            assertEquals(
                DMessageType.error,
                fixture.messager.message.value?.type,
            )
            fixture.messager.hide()
            observer!!(
                current,
            )
            assertNull(
                fixture.messager.message.value,
            )
        }
        compose
            .onNodeWithTag(
                "reportReceived.retryGeneration",
            )
            .assertIsDisplayed()
        compose
            .onNodeWithTag(
                "reportReceived.generationFailure",
            )
            .assertIsDisplayed()
        compose.runOnIdle {
            model.onDisappear()
            assertNull(
                observer,
            )
            current =
                initial.copy(
                    actualModelReport =
                        initial.actualModelReport.copy(
                            description = "Completed",
                            generation =
                                UltrasoundReportGeneration(),
                        ),
                )
            model.onAppear()
            model.onAppear()
            assertEquals(
                2,
                registrations,
            )
            assertEquals(
                current,
                model.report,
            )
            assertTrue(
                model.isCompleted,
            )
            model.onDisappear()
        }
    }

    @Test
    fun emailCapturesItsRequestButRetainsNewReportWhileSendingAndAfterSuccess() {
        val initial = report()
        var observer: ((UltrasoundExaminationReport) -> Unit)? = null
        val gate = CompletableDeferred<Unit>()
        val requests = mutableListOf<ReportEmail>()
        val fixture =
            AndroidTestModuleFactory(
                context,
                userEmail = "doctor@example.com",
                observeReports = { callback ->
                    observer = callback
                    AutoCloseable { observer = null }
                },
                makeUserSettingsRepository = {
                    ReportEmailRepositoryDouble(
                        it,
                    ) { email ->
                        requests += email
                        gate.await()
                    }
                },
            )
        fixture.subscription.update(
            fixture.subscriptionStatus(),
        )
        val model =
            ReportReceivedViewModel(
                arguments =
                    ReportReceivedArguments(
                        report = initial,
                    ),
                container = fixture.container,
                router = fixture.router,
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
                messager = fixture.messager,
                observeReports = fixture.observeReports,
                getUserEmail = {
                    fixture.getUserSettings().email
                },
                retryGeneration =
                    fixture.onRetryReportGeneration,
            )
        compose.setContent {
            DThemeWrapperModifier {
                ReportReceivedBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.onAppear()
            model.onTapUserEmail()
            model.onTapUserEmail()
        }
        compose.waitUntil(
            5000,
        ) {
            requests.size == 1
        }
        compose
            .onNodeWithTag(
                "reportReceived.sendEmail",
            )
            .assertIsEnabled()
        compose
            .onNodeWithTag(
                "reportReceived.copy",
            )
            .assertIsNotEnabled()
        compose
            .onNodeWithTag(
                "reportReceived.openReport",
            )
            .assertIsNotEnabled()
        val updated =
            initial.copy(
                actualModelReport =
                    initial.actualModelReport.copy(
                        description = "Updated while sending",
                    ),
            )
        compose.runOnIdle {
            model.onTapReport()
            model.onTapCopy(
                context,
            )
            assertTrue(
                fixture.router.state.value.screenEntries
                    .isEmpty(),
            )
            observer!!(
                updated,
            )
            assertTrue(
                model.state.value
                    is ReportReceivedLoadingState,
            )
            assertEquals(
                updated,
                model.report,
            )
            gate.complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is ReportReceivedContentState
        }
        compose.runOnIdle {
            assertEquals(
                updated,
                model.report,
            )
            assertEquals(
                "doctor@example.com",
                requests.single().recipientEmail,
            )
            assertTrue(
                requests
                    .single()
                    .body
                    .contains(
                        initial.actualModelReport.description,
                    ),
            )
            assertFalse(
                requests
                    .single()
                    .body
                    .contains(
                        "Updated while sending",
                    ),
            )
            assertEquals(
                DMessageType.success,
                fixture.messager.message.value?.type,
            )
            model.onDisappear()
        }
    }

    @Test
    fun emailFailureRetainsReportAndRetryDoesNotStartGeneration() {
        var sends = 0
        var generations = 0
        val fixture =
            AndroidTestModuleFactory(
                context,
                userEmail = "doctor@example.com",
                retryReportGeneration = {
                    generations++
                    it
                },
                makeUserSettingsRepository = {
                    ReportEmailRepositoryDouble(
                        it,
                    ) {
                        sends++
                        if (sends == 1)
                            throw IOException(
                                "Offline",
                            )
                    }
                },
            )
        fixture.subscription.update(
            fixture.subscriptionStatus(),
        )
        val original = report()
        val model =
            ReportReceivedViewModel(
                arguments =
                    ReportReceivedArguments(
                        report = original,
                    ),
                container = fixture.container,
                router = fixture.router,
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
                messager = fixture.messager,
                observeReports = fixture.observeReports,
                getUserEmail = {
                    fixture.getUserSettings().email
                },
                retryGeneration =
                    fixture.onRetryReportGeneration,
            )
        compose.setContent {
            DThemeWrapperModifier {
                ReportReceivedBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.onAppear()
            model.onTapUserEmail()
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is ReportReceivedDeliveryErrorState
        }
        compose
            .onNodeWithTag(
                "reportReceived.sendEmail",
            )
            .assertIsDisplayed()
            .assertIsEnabled()
        compose
            .onNodeWithTag(
                "reportReceived.retryGeneration",
            )
            .assertDoesNotExist()
        compose.runOnIdle {
            assertEquals(
                original,
                model.report,
            )
            assertEquals(
                DMessageType.error,
                fixture.messager.message.value?.type,
            )
            model.onTapRetryGeneration()
            model.onTapUserEmail()
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is ReportReceivedContentState
        }
        compose.runOnIdle {
            assertEquals(
                2,
                sends,
            )
            assertEquals(
                0,
                generations,
            )
            assertEquals(
                original,
                model.report,
            )
            model.onDisappear()
        }
    }

    @Test
    fun leavingRejectsLateEmailSuccessAndReappearanceRestoresActions() {
        val gate = CompletableDeferred<Unit>()
        val started = CompletableDeferred<Unit>()
        val finished = CompletableDeferred<Unit>()
        val fixture =
            AndroidTestModuleFactory(
                context,
                userEmail = "doctor@example.com",
                makeUserSettingsRepository = {
                    ReportEmailRepositoryDouble(
                        it,
                    ) {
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
                    }
                },
            )
        fixture.subscription.update(
            fixture.subscriptionStatus(),
        )
        val model =
            ReportReceivedViewModel(
                arguments =
                    ReportReceivedArguments(
                        report = report(),
                    ),
                container = fixture.container,
                router = fixture.router,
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
                messager = fixture.messager,
                observeReports = fixture.observeReports,
                getUserEmail = {
                    fixture.getUserSettings().email
                },
                retryGeneration =
                    fixture.onRetryReportGeneration,
            )
        compose.setContent {
            DThemeWrapperModifier {
                ReportReceivedBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.onAppear()
            model.onTapUserEmail()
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
            assertTrue(
                model.state.value
                    is ReportReceivedContentState,
            )
            assertNull(
                fixture.messager.message.value,
            )
            model.onDisappear()
        }
    }

    @Test
    fun cancelledRetryCannotReplaceAReplacementRetryOrClearItsDuplicateGuard() {
        val initial =
            report(
                UltrasoundReportGenerationStatus.interrupted,
                "Partial",
            )
        val gates =
            listOf(
                CompletableDeferred<Unit>(),
                CompletableDeferred<Unit>(),
            )
        var retries = 0
        var completions = 0
        val fixture =
            AndroidTestModuleFactory(
                context,
                retryReportGeneration = { previous ->
                    val index = retries++
                    withContext(
                        NonCancellable,
                    ) {
                        gates[index].await()
                    }
                    completions++
                    previous.copy(
                        actualModelReport =
                            previous.actualModelReport.copy(
                                description =
                                    "attempt $index",
                                generation =
                                    UltrasoundReportGeneration(
                                        UltrasoundReportGenerationStatus
                                            .generating,
                                    ),
                            ),
                    )
                },
            )
        val model =
            ReportReceivedViewModel(
                arguments =
                    ReportReceivedArguments(
                        report = initial,
                    ),
                container = fixture.container,
                router = fixture.router,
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
                messager = fixture.messager,
                observeReports = fixture.observeReports,
                getUserEmail = {
                    fixture.getUserSettings().email
                },
                retryGeneration =
                    fixture.onRetryReportGeneration,
            )
        compose.setContent {
            DThemeWrapperModifier {
                ReportReceivedBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.onAppear()
            model.onTapRetryGeneration()
            model.onTapRetryGeneration()
        }
        compose.waitUntil(
            5000,
        ) {
            retries == 1
        }
        compose.runOnIdle {
            model.onDisappear()
            model.onAppear()
            model.onTapRetryGeneration()
        }
        compose.waitUntil(
            5000,
        ) {
            retries == 2
        }
        compose.runOnIdle {
            gates[0].complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            completions == 1
        }
        compose.runOnIdle {
            assertEquals(
                initial,
                model.report,
            )
            model.onTapRetryGeneration()
            assertEquals(
                2,
                retries,
            )
            gates[1].complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            model.isGenerating
        }
        compose.runOnIdle {
            assertEquals(
                "attempt 1",
                model.actualModelReport.description,
            )
            model.onDisappear()
        }
    }

    @Test
    fun entitlementGatingUsesTheCoordinatorAndNeverSendsWithoutEmailOrAccess() {
        var sends = 0
        val fixture =
            AndroidTestModuleFactory(
                context,
                userEmail = "doctor@example.com",
                makeUserSettingsRepository = {
                    ReportEmailRepositoryDouble(
                        it,
                    ) {
                        sends++
                    }
                },
            )
        val model =
            ReportReceivedViewModel(
                arguments =
                    ReportReceivedArguments(
                        report = report(),
                        isReportNavigationAvailable = false,
                    ),
                container = fixture.container,
                router = fixture.router,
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
                messager = fixture.messager,
                observeReports = fixture.observeReports,
                getUserEmail = {
                    fixture.getUserSettings().email
                },
                retryGeneration =
                    fixture.onRetryReportGeneration,
            )
        compose.setContent {
            DThemeWrapperModifier {
                ReportReceivedBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            fixture.subscription.update(
                fixture.subscriptionStatus(
                    SubscriptionType.base,
                ),
            )
            model.onAppear()
            fixture.router.push(
                RouteSheet(
                    SheetType.reportReceived,
                ),
            )
            model.onTapReport()
            assertNotNull(
                fixture.router.sheet,
            )
        }
        compose
            .onNodeWithTag(
                "reportReceived.openReport",
            )
            .assertDoesNotExist()
        compose
            .onNodeWithTag(
                "reportReceived.sendEmail",
            )
            .assertIsDisplayed()
            .performClick()
        compose.runOnIdle {
            assertNull(
                fixture.router.sheet,
            )
            assertEquals(
                ScreenType.subscriptionPaywall,
                fixture.router.state.value.currentScreenEntry.route
                    .type,
            )
            assertEquals(
                0,
                sends,
            )
            fixture.subscription.update(
                fixture
                    .subscriptionStatus()
                    .copy(
                        entitlement =
                            fixture
                                .subscriptionStatus()
                                .entitlement
                                .copy(
                                    sendingReportByEmail =
                                        SubscriptionFeatureAvailability
                                            .unavailable,
                                ),
                    ),
            )
            model.onTapUserEmail()
            assertEquals(
                0,
                sends,
            )
            model.onDisappear()
        }
        compose
            .onNodeWithTag(
                "reportReceived.sendEmail",
            )
            .assertDoesNotExist()
    }

    @Test
    fun completedCopyUsesTheActualResponseAndOpenPassesTheCurrentReport() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val original = report()
        val model =
            ReportReceivedViewModel(
                arguments =
                    ReportReceivedArguments(
                        report = original,
                    ),
                container = fixture.container,
                router = fixture.router,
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
                messager = fixture.messager,
                observeReports = fixture.observeReports,
                getUserEmail = {
                    fixture.getUserSettings().email
                },
                retryGeneration =
                    fixture.onRetryReportGeneration,
            )
        compose.setContent {
            DThemeWrapperModifier {
                ReportReceivedBottomSheetView(
                    model,
                )
            }
        }
        compose
            .onNodeWithTag(
                "reportReceived.sendEmail",
            )
            .assertDoesNotExist()
        compose
            .onNodeWithTag(
                "reportReceived.copy",
            )
            .performClick()
        compose.runOnIdle {
            val clipboard =
                context.getSystemService(
                    Context.CLIPBOARD_SERVICE,
                ) as ClipboardManager
            assertEquals(
                original.actualModelReport.plainText(
                    fixture.l10n,
                ),
                clipboard.primaryClip!!
                    .getItemAt(
                        0,
                    )
                    .text
                    .toString(),
            )
            assertEquals(
                DMessageType.success,
                fixture.messager.message.value?.type,
            )
            clipboard.clearPrimaryClip()
        }
        compose
            .onNodeWithTag(
                "reportReceived.openReport",
            )
            .performClick()
        compose.runOnIdle {
            val destination = fixture.router.state.value.currentScreenEntry.route
            assertEquals(
                ScreenType.reportDetail,
                destination.type,
            )
            assertEquals(
                original,
                (destination.arguments as ReportDetailArguments)
                    .report,
            )
        }
    }

    private fun report(
        status: UltrasoundReportGenerationStatus =
            UltrasoundReportGenerationStatus.completed,
        description: String = "Initial report",
    ): UltrasoundExaminationReport =
        UltrasoundExaminationReportPreviewFactory.makeReport().let { original ->
            original.copy(
                actualModelReport =
                    original.actualModelReport.copy(
                        description = description,
                        conclusion =
                            if (status == UltrasoundReportGenerationStatus.completed) "Conclusion"
                            else "",
                        generation =
                            UltrasoundReportGeneration(
                                status,
                            ),
                    ),
            )
        }
}
