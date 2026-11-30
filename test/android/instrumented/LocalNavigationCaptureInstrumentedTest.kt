package com.medical.doglyad.ai.tests

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.domain.TranscriberType
import com.medical.doglyad.ai.domain.TranscriptParserType
import com.medical.doglyad.ai.module.selecttranscriber.*
import com.medical.doglyad.ai.speech.DSpeechEngine
import io.ivangalkindeveloper.router.RouteSheet
import io.ivangalkindeveloper.router.compose.RouterBuilderProtocol
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class LocalNavigationCaptureInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context = InstrumentationRegistry.getInstrumentation().context

    @Test
    fun optionalRecentReadAndWriteFailuresKeepTheFullCatalogAndTheSelectedType() {
        var isReadFailed = false
        var attemptedId: String? = null
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeReportRepository = { delegate ->
                    RecentTypesReportRepositoryDouble(
                        delegate,
                        readRecent = {
                            isReadFailed = true
                            throw IOException(
                                "Unavailable recent types",
                            )
                        },
                        recordRecent = {
                            attemptedId = it
                            throw IOException(
                                "Unable to write recent type",
                            )
                        },
                    )
                },
            )
        val repository = fixture.container.ultrasoundReportRepository
        runBlocking {
            repository.setSelectedExaminationTypeId(
                "thyroidGland",
            )
        }
        compose.setContent {
            RegressionNavigation(
                fixture,
            )
        }
        val type =
            compose.onNodeWithTag(
                "scan.type",
            )
        compose.waitUntil(
            5000,
        ) {
            compose
                .onAllNodesWithText(
                    "Щитовидная железа",
                )
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        type.performClick()
        compose.waitUntil(
            5000,
        ) {
            isReadFailed
        }
        compose
            .onNodeWithTag(
                "examinationType.echocardiography",
            )
            .assertIsEnabled()
        compose
            .onAllNodesWithText(
                "Недавние",
            )
            .assertCountEquals(
                0,
            )
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertDoesNotExist()
        RegressionCapture.save(
            compose,
            "SelectUltrasoundExaminationType-recent-types-unavailable",
        )
        compose
            .onNodeWithTag(
                "bottomSheet.close",
            )
            .performClick()
        compose
            .onNode(
                hasText(
                    "Щитовидная железа",
                ) and
                    hasAnyAncestor(
                        hasTestTag(
                            "scan.type",
                        ),
                    ),
                useUnmergedTree = true,
            )
            .assertIsDisplayed()
        type.performClick()
        compose
            .onNodeWithTag(
                "examinationType.echocardiography",
            )
            .performScrollTo()
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            attemptedId == "echocardiography" && fixture.router.sheet == null
        }
        compose
            .onNode(
                hasText(
                    "Эхокардиография",
                ) and
                    hasAnyAncestor(
                        hasTestTag(
                            "scan.type",
                        ),
                    ),
                useUnmergedTree = true,
            )
            .assertIsDisplayed()
        assertEquals(
            "echocardiography",
            runBlocking {
                repository.getSelectedExaminationTypeId()
            },
        )
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertDoesNotExist()
        RegressionCapture.save(
            compose,
            "SelectUltrasoundExaminationType-selection-without-recents",
        )
    }

    @Test
    fun failedClearPreservesHistoryAndConfirmedDeletionFinishesAfterLeavingStorage() {
        var calls = 0
        val pending = CompletableDeferred<Unit>()
        val started = CompletableDeferred<Unit>()
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeReportRepository = { repository ->
                    StorageReportRepositoryDouble(
                        repository,
                    ) { isAll ->
                        check(
                            !isAll,
                        )
                        if (++calls == 1)
                            throw IOException(
                                "History deletion failed",
                            )
                        started.complete(
                            Unit,
                        )
                        pending.await()
                    }
                },
            )
        val repository = fixture.container.ultrasoundReportRepository
        val settingsBeforeClear = fixture.ultrasound.storedSettingsAI
        val userBeforeClear = fixture.ultrasound.storedUserSettings
        runBlocking {
            HistoryRegressionFixture.seed(
                repository::setReport,
            )
        }
        compose.setContent {
            RegressionNavigation(
                fixture,
            )
        }
        compose
            .onNodeWithTag(
                "scan.settings",
            )
            .performClick()
        openStorageAndConfirm()
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertIsDisplayed()
        compose
            .onNodeWithTag(
                "storage.screen",
            )
            .assertIsDisplayed()
        assertEquals(
            41,
            runBlocking { repository.getReportsCount() },
        )
        RegressionCapture.save(
            compose,
            "Storage-clear-failed",
        )
        compose.runOnIdle { fixture.messager.hide() }
        compose
            .onNodeWithTag(
                "navigation.back",
            )
            .performClick()
        compose
            .onNodeWithTag(
                "menu.history",
            )
            .performScrollTo()
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            compose
                .onAllNodesWithTag(
                    "history.loadedCount.20",
                )
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        compose
            .onNodeWithTag(
                "navigation.back",
            )
            .performClick()
        openStorageAndConfirm()
        compose.waitUntil(
            5000,
        ) {
            started.isCompleted
        }
        compose
            .onNodeWithTag(
                "navigation.back",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            fixture.router.state.value.currentScreenEntry.route.type == ScreenType.menu
        }
        compose.runOnIdle {
            pending.complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            runBlocking { repository.getReportsCount() } == 0
        }
        assertEquals(
            0,
            runBlocking { repository.getReportsCount() },
        )
        assertEquals(
            settingsBeforeClear,
            fixture.ultrasound.storedSettingsAI,
        )
        assertEquals(
            userBeforeClear,
            fixture.ultrasound.storedUserSettings,
        )
        compose
            .onNodeWithTag(
                "message.success",
                useUnmergedTree = true,
            )
            .assertDoesNotExist()
        compose
            .onNodeWithTag(
                "menu.history",
            )
            .performScrollTo()
            .performClick()
        compose
            .onNodeWithText(
                fixture.l10n[L10NKey.historyEmptyDescription],
            )
            .assertIsDisplayed()
        RegressionCapture.save(
            compose,
            "History-confirmed-clear-after-leaving",
        )
        assertEquals(
            2,
            calls,
        )
    }

    @Test
    fun selectingTheLocalTranscriberAndServerParserPersistsBothAcrossNavigation() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        compose.runOnUiThread {
            fixture.subscription.update(
                fixture.subscriptionStatus(),
            )
        }
        val base =
            RouterBuilder(
                fixture.router,
                fixture.moduleStores,
            )
        var capabilityChecks = 0
        val builder =
            object : RouterBuilderProtocol<ScreenType, SheetType, FullScreenCoverType> by base {
                @Composable
                override fun build(
                    route: RouteSheet<SheetType>,
                ) {
                    if (route.type != SheetType.selectTranscriber) {
                        base.build(
                            route,
                        )
                        return
                    }
                    val model =
                        remember(
                            route,
                        ) {
                            SelectTranscriberViewModel(
                                arguments =
                                    route.arguments
                                        as
                                        SelectTranscriberArguments,
                                getAvailableAndroidEngine = {
                                    capabilityChecks++
                                    DSpeechEngine.speechRecognizer
                                },
                                container =
                                    fixture.container,
                                router = fixture.router,
                                messager = fixture.messager,
                                getSettingsAI =
                                    fixture.getSettingsAI,
                                getSubscriptionStatus =
                                    fixture
                                        .getSubscriptionStatus,
                                observeSubscriptionStatus =
                                    fixture
                                        .observeSubscriptionStatus,
                                onSubscriptionStatusUpdated =
                                    fixture
                                        .onSubscriptionStatusUpdated,
                                onRefreshSubscriptionStatus =
                                    fixture
                                        .onRefreshSubscriptionStatus,
                            )
                        }
                    DisposableEffect(
                        model,
                    ) {
                        model.onAppear()
                        onDispose { model.onDisappear() }
                    }
                    SelectTranscriberBottomSheetView(
                        model,
                    )
                }
            }
        compose.setContent {
            RegressionNavigation(
                fixture,
                builder,
            )
        }
        compose
            .onNodeWithTag(
                "scan.settings",
            )
            .performClick()
        compose
            .onNodeWithTag(
                "menu.settingsAI",
            )
            .performScrollTo()
            .performClick()
        compose
            .onNodeWithTag(
                "settingsAI.transcriber",
            )
            .performClick()
        val local =
            compose.onNodeWithTag(
                "selectTranscriber.speechRecognizer",
            )
        compose.waitUntil(
            5000,
        ) {
            compose
                .onAllNodesWithTag(
                    "selectTranscriber.speechRecognizer",
                )
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        local.assertIsEnabled().performClick()
        compose
            .onNodeWithTag(
                "settingsAI.transcriptParser",
            )
            .assertIsEnabled()
            .performClick()
        compose
            .onNodeWithTag(
                "selectTranscriptParser.server",
            )
            .assertIsEnabled()
            .performClick()
        compose
            .onNodeWithTag(
                "settingsAI.save",
            )
            .assertIsEnabled()
            .performClick()
        compose
            .onNodeWithTag(
                "message.success",
                useUnmergedTree = true,
            )
            .assertIsDisplayed()
        val stored = runBlocking {
            requireNotNull(
                fixture.container.settingsAIRepository
                    .getSettings(),
            )
        }
        assertEquals(
            TranscriberType.speechRecognizer,
            stored.transcriberType,
        )
        assertEquals(
            TranscriptParserType.server,
            stored.transcriptParserType,
        )
        assertTrue(
            capabilityChecks >= 2,
        )
        compose.runOnIdle { fixture.messager.hide() }
        compose.waitUntil(
            5000,
        ) {
            fixture.router.state.value.currentScreenEntry.route.type == ScreenType.menu
        }
        compose
            .onNodeWithTag(
                "menu.settingsAI",
            )
            .performScrollTo()
            .performClick()
        compose
            .onNodeWithText(
                fixture.l10n[
                        TranscriberType.speechRecognizer
                            .titleKey],
            )
            .assertIsDisplayed()
        compose
            .onNodeWithText(
                fixture.l10n[
                        TranscriptParserType.server.titleKey],
            )
            .assertIsDisplayed()
        RegressionCapture.save(
            compose,
            "SettingsAI-providers-saved",
        )
    }

    private fun openStorageAndConfirm() {
        compose
            .onNodeWithTag(
                "menu.storage",
            )
            .performScrollTo()
            .performClick()
        compose
            .onNodeWithTag(
                "storage.clearProtocols",
            )
            .performClick()
        compose
            .onNodeWithTag(
                "storageClearProtocols.confirm",
            )
            .assertIsEnabled()
            .performClick()
    }
}
