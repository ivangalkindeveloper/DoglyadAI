package com.medical.doglyad.ai.tests

import android.app.Activity
import android.app.Instrumentation
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.share.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.UltrasoundExaminationReportPreviewFactory
import io.ivangalkindeveloper.router.RouteSheet
import java.io.IOException
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ShareInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val instrumentation
        get() = InstrumentationRegistry.getInstrumentation()

    private val context
        get() = instrumentation.targetContext

    @Test
    fun workEmailKeepsLoadingActionEnabledAndDismissesOnlyAfterOneSuccessfulDelivery() {
        val gate = CompletableDeferred<Unit>()
        val requests = mutableListOf<ReportEmail>()
        val fixture =
            AndroidTestModuleFactory(
                context,
                userEmail = "doctor@example.com",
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
        val report = UltrasoundExaminationReportPreviewFactory.makeReport()
        val model =
            ShareViewModel(
                arguments =
                    ShareArguments(
                        report,
                    ),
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
                getUserEmail = {
                    fixture.getUserSettings().email
                },
            )
        compose.setContent {
            DThemeWrapperModifier {
                ShareBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.onAppear()
            fixture.router.push(
                RouteSheet(
                    SheetType.share,
                ),
            )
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
                "share.workEmail",
            )
            .assertIsEnabled()
            .performClick()
        compose
            .onNodeWithTag(
                "share.email",
            )
            .assertIsNotEnabled()
        compose
            .onNodeWithTag(
                "share.copy",
            )
            .assertIsNotEnabled()
        compose
            .onNodeWithTag(
                "share.external",
            )
            .assertIsNotEnabled()
        compose.runOnIdle {
            model.onTapCopy(
                context,
            )
            model.onTapEmail(
                context,
            )
            assertEquals(
                SheetType.share,
                fixture.router.sheet?.type,
            )
            assertEquals(
                1,
                requests.size,
            )
            assertEquals(
                report.shareMessage(
                    fixture.l10n,
                ),
                requests.single().body,
            )
            gate.complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            fixture.router.sheet == null
        }
        compose.runOnIdle {
            assertTrue(
                model.state.value is ShareInitialState,
            )
            assertEquals(
                DMessageType.success,
                fixture.messager.message.value?.type,
            )
            model.onDisappear()
        }
    }

    @Test
    fun failedEmailKeepsTheSameExaminationAndSupportsAnExplicitRetry() {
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
        val report = UltrasoundExaminationReportPreviewFactory.makeReport()
        val model =
            ShareViewModel(
                arguments =
                    ShareArguments(
                        report,
                    ),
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
                getUserEmail = {
                    fixture.getUserSettings().email
                },
            )
        compose.setContent {
            DThemeWrapperModifier {
                ShareBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.onAppear()
            fixture.router.push(
                RouteSheet(
                    SheetType.share,
                ),
            )
            model.onTapUserEmail()
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is ShareErrorState
        }
        compose.runOnIdle {
            assertEquals(
                report,
                model.report,
            )
            assertNotNull(
                fixture.router.sheet,
            )
            assertEquals(
                DMessageType.error,
                fixture.messager.message.value?.type,
            )
        }
        compose
            .onNodeWithTag(
                "share.workEmail",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            sends == 2 && fixture.router.sheet == null
        }
        compose.runOnIdle {
            assertEquals(
                report,
                model.report,
            )
            model.onDisappear()
        }
    }

    @Test
    fun aLateDeliveryCannotCloseTheNewSheetOrShowSuccess() {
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
            ShareViewModel(
                arguments =
                    ShareArguments(
                        UltrasoundExaminationReportPreviewFactory
                            .makeReport(),
                    ),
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
                getUserEmail = {
                    fixture.getUserSettings().email
                },
            )
        compose.setContent {
            DThemeWrapperModifier {
                ShareBottomSheetView(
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
            fixture.router.push(
                RouteSheet(
                    SheetType.about,
                ),
            )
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
                SheetType.about,
                fixture.router.sheet?.type,
            )
            assertNull(
                fixture.messager.message.value,
            )
            assertTrue(
                model.state.value is ShareInitialState,
            )
            model.onDisappear()
        }
    }

    @Test
    fun offeredEmailRoutesToPaywallAndUnavailableEmailActionsAreHidden() {
        val fixture =
            AndroidTestModuleFactory(
                context,
                userEmail = "doctor@example.com",
            )
        fixture.subscription.update(
            fixture.subscriptionStatus(
                SubscriptionType.base,
            ),
        )
        val model =
            ShareViewModel(
                arguments =
                    ShareArguments(
                        UltrasoundExaminationReportPreviewFactory
                            .makeReport(),
                    ),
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
                getUserEmail = {
                    fixture.getUserSettings().email
                },
            )
        compose.setContent {
            DThemeWrapperModifier {
                ShareBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.onAppear()
            fixture.router.push(
                RouteSheet(
                    SheetType.share,
                ),
            )
        }
        compose
            .onNodeWithTag(
                "share.workEmail",
            )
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
        }
        compose
            .onNodeWithTag(
                "share.workEmail",
            )
            .assertDoesNotExist()
        compose
            .onNodeWithTag(
                "share.email",
            )
            .assertDoesNotExist()
        compose
            .onNodeWithTag(
                "share.copy",
            )
            .assertIsDisplayed()
        compose
            .onNodeWithTag(
                "share.external",
            )
            .assertIsDisplayed()
        compose.runOnIdle { model.onDisappear() }
    }

    @Test
    fun copyExportsTheWholeExaminationAndDismisses() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val initial = UltrasoundExaminationReportPreviewFactory.makeReport()
        val report =
            initial.copy(
                previousModelReports =
                    listOf(
                        initial.actualModelReport.copy(
                            id = "older",
                            description =
                                "Older completed report",
                        ),
                    ),
            )
        val model =
            ShareViewModel(
                arguments =
                    ShareArguments(
                        report,
                    ),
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
                getUserEmail = {
                    fixture.getUserSettings().email
                },
            )
        compose.setContent {
            DThemeWrapperModifier {
                ShareBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            fixture.router.push(
                RouteSheet(
                    SheetType.share,
                ),
            )
        }
        compose
            .onNodeWithTag(
                "share.copy",
            )
            .performClick()
        compose.runOnIdle {
            val clipboard =
                context.getSystemService(
                    Context.CLIPBOARD_SERVICE,
                ) as ClipboardManager
            val copied =
                clipboard.primaryClip!!
                    .getItemAt(
                        0,
                    )
                    .text
                    .toString()
            assertEquals(
                report.shareMessage(
                    fixture.l10n,
                ),
                copied,
            )
            assertTrue(
                copied.contains(
                    report.examinationData.patientName,
                ),
            )
            assertTrue(
                copied.contains(
                    "Older completed report",
                ),
            )
            clipboard.clearPrimaryClip()
            assertNull(
                fixture.router.sheet,
            )
        }
    }

    @Test
    fun customEmailUsesTheNativeMailIntentWithTheSameSubjectAndBody() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        fixture.subscription.update(
            fixture.subscriptionStatus(),
        )
        val model =
            ShareViewModel(
                arguments =
                    ShareArguments(
                        UltrasoundExaminationReportPreviewFactory
                            .makeReport(),
                    ),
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
                getUserEmail = {
                    fixture.getUserSettings().email
                },
            )
        compose.setContent {
            DThemeWrapperModifier {
                ShareBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.onAppear()
            fixture.router.push(
                RouteSheet(
                    SheetType.share,
                ),
            )
        }
        compose
            .onNodeWithTag(
                "share.workEmail",
            )
            .assertDoesNotExist()
        val captured = mutableListOf<Intent>()
        val monitor =
            object : Instrumentation.ActivityMonitor() {
                override fun onStartActivity(
                    intent: Intent,
                ): Instrumentation.ActivityResult? {
                    captured += intent
                    return Instrumentation.ActivityResult(
                        Activity.RESULT_CANCELED,
                        null,
                    )
                }
            }
        instrumentation.addMonitor(
            monitor,
        )
        try {
            compose
                .onNodeWithTag(
                    "share.email",
                )
                .performClick()
            compose.runOnIdle {
                val intent = captured.single()
                assertEquals(
                    Intent.ACTION_SENDTO,
                    intent.action,
                )
                assertEquals(
                    "mailto",
                    intent.data!!.scheme,
                )
                val parsed =
                    android.net.MailTo.parse(
                        intent.data.toString(),
                    )
                assertEquals(
                    model.subject,
                    parsed.subject,
                )
                assertEquals(
                    model.shareMessage,
                    parsed.body,
                )
                assertEquals(
                    "",
                    parsed.to,
                )
                assertNull(
                    fixture.router.sheet,
                )
            }
        } finally {
            instrumentation.removeMonitor(
                monitor,
            )
            compose.runOnIdle { model.onDisappear() }
        }
    }

    @Test
    fun systemShareUsesTextPlainAndTheWholeExamination() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val model =
            ShareViewModel(
                arguments =
                    ShareArguments(
                        UltrasoundExaminationReportPreviewFactory
                            .makeReport(),
                    ),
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
                getUserEmail = {
                    fixture.getUserSettings().email
                },
            )
        compose.setContent {
            DThemeWrapperModifier {
                ShareBottomSheetView(
                    model,
                )
            }
        }
        val captured = mutableListOf<Intent>()
        val monitor =
            object : Instrumentation.ActivityMonitor() {
                override fun onStartActivity(
                    intent: Intent,
                ): Instrumentation.ActivityResult? {
                    captured += intent
                    return Instrumentation.ActivityResult(
                        Activity.RESULT_CANCELED,
                        null,
                    )
                }
            }
        instrumentation.addMonitor(
            monitor,
        )
        try {
            compose
                .onNodeWithTag(
                    "share.external",
                )
                .performClick()
            compose.runOnIdle {
                val chooser = captured.single()
                assertEquals(
                    Intent.ACTION_CHOOSER,
                    chooser.action,
                )
                val send =
                    requireNotNull(
                        chooser.getParcelableExtra(
                            Intent.EXTRA_INTENT,
                            Intent::class.java,
                        ),
                    )
                assertEquals(
                    Intent.ACTION_SEND,
                    send.action,
                )
                assertEquals(
                    "text/plain",
                    send.type,
                )
                assertEquals(
                    model.shareMessage,
                    send.getStringExtra(
                        Intent.EXTRA_TEXT,
                    ),
                )
            }
        } finally {
            instrumentation.removeMonitor(
                monitor,
            )
        }
    }
}
