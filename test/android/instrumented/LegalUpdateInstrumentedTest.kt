package com.medical.doglyad.ai.tests

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.module.legalupdate.*
import com.medical.doglyad.ai.module.webdocument.WebDocumentArguments
import com.medical.doglyad.ai.ui.*
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class LegalUpdateInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().context

    @Test
    fun consentFailureRetainsTheChoiceAndRetryOpensScanOnlyAfterPersistence() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val model =
            LegalUpdateViewModel(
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
        compose.setContent {
            RegressionScreen(
                fixture,
            ) {
                LegalUpdateScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.coordinator.root(
                ScreenType.legalUpdate,
            )
            fixture.database.storage.beforeCommit = {
                throw java.io.IOException(
                    "locked",
                )
            }
        }
        compose
            .onNodeWithText(
                fixture.l10n[L10NKey.legalUpdateTitle],
            )
            .assertIsDisplayed()
        compose
            .onNodeWithTag(
                "legalUpdate.accept",
            )
            .assertIsNotEnabled()
        compose
            .onNodeWithTag(
                "legalUpdate.acceptLegal",
            )
            .assertIsOff()
        RegressionCapture.save(
            compose,
            "LegalUpdate-consent-required",
        )
        compose
            .onNodeWithTag(
                "legalUpdate.acceptLegal",
            )
            .performClick()
        compose
            .onNodeWithTag(
                "legalUpdate.accept",
            )
            .assertIsEnabled()
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            model.state.value is LegalUpdateErrorState
        }
        compose
            .onNodeWithTag(
                "legalUpdate.acceptLegal",
            )
            .assertIsOn()
        compose
            .onNodeWithTag(
                "legalUpdate.accept",
            )
            .assertIsEnabled()
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertIsDisplayed()
        RegressionCapture.save(
            compose,
            "LegalUpdate-save-failed",
        )
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .performTouchInput { click() }
        compose.runOnIdle {
            assertEquals(
                ScreenType.legalUpdate,
                fixture.router.rootRoute.type,
            )
            assertTrue(
                fixture.database.values.isEmpty(),
            )
            fixture.database.storage.beforeCommit = {}
        }
        compose
            .onNodeWithTag(
                "legalUpdate.accept",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            fixture.router.rootRoute.type == ScreenType.scan
        }
        runBlocking {
            assertEquals(
                fixture.container.applicationConfig.legal
                    .legalDate,
                fixture.container.sharedRepository
                    .getAcceptedLegalDocumentDate(),
            )
            assertNotNull(
                fixture.container.sharedRepository
                    .getLegalAcceptedAt(),
            )
            assertNull(
                fixture.container.ultrasoundReportRepository
                    .getSelectedExaminationTypeId(),
            )
            assertFalse(
                fixture.container.sharedRepository
                    .isOnBoardingCompleted(),
            )
        }
    }

    @Test
    fun localWriteStaysUsableAndCancelledCompletionCannotReplaceTheCurrentRoot() {
        val gate = CompletableDeferred<Unit>()
        val started = CompletableDeferred<Unit>()
        val finished = CompletableDeferred<Unit>()
        var writes = 0
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeSharedRepository = {
                    LegalSharedRepositoryDouble(
                        it,
                    ) {
                        writes++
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
        val model =
            LegalUpdateViewModel(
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
        compose.setContent {
            DThemeWrapperModifier {
                LegalUpdateScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.coordinator.root(
                ScreenType.legalUpdate,
            )
            model.onLegalAcceptedChanged(
                true,
            )
            model.onTapAccept()
            model.onTapAccept()
        }
        compose.waitUntil(
            5000,
        ) {
            started.isCompleted
        }
        compose
            .onNodeWithTag(
                "legalUpdate.accept",
            )
            .assertIsEnabled()
        compose
            .onNodeWithTag(
                "legalUpdate.acceptLegal",
            )
            .assertIsEnabled()
        compose.runOnIdle {
            assertTrue(
                model.state.value
                    is LegalUpdateAwaitingAcceptanceState,
            )
            assertEquals(
                1,
                writes,
            )
            model.onDisappear()
            model.coordinator.root(
                ScreenType.menu,
            )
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
                ScreenType.menu,
                fixture.router.rootRoute.type,
            )
            assertNull(
                fixture.messager.message.value,
            )
        }
    }

    @Test
    fun inlineDocumentLinksUseTheConfiguredURLAndDoNotToggleConsent() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val model =
            LegalUpdateViewModel(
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
        compose.setContent {
            DThemeWrapperModifier {
                LegalUpdateScreenView(
                    model,
                )
            }
        }
        val layouts = mutableListOf<TextLayoutResult>()
        compose
            .onNodeWithTag(
                "legalUpdate.links",
            )
            .performSemanticsAction(
                SemanticsActions.GetTextLayoutResult,
            ) {
                it(
                    layouts,
                )
            }
        val layout = layouts.single()
        val links =
            layout.layoutInput.text.getLinkAnnotations(
                0,
                layout.layoutInput.text.length,
            )
        assertEquals(
            2,
            links.size,
        )
        compose
            .onNodeWithTag(
                "legalUpdate.links",
            )
            .performTouchInput {
                click(
                    layout
                        .getBoundingBox(
                            links.first().start,
                        )
                        .center,
                )
            }
        compose.runOnIdle {
            assertEquals(
                fixture.container.applicationConfig.legal
                    .privacyPolicyUrl,
                (fixture.router.sheet?.arguments as WebDocumentArguments)
                    .url,
            )
            assertFalse(
                model.isLegalAccepted,
            )
            model.coordinator.dismissSheet()
            assertTrue(
                model.onLegalAttributedEnvironment(
                    "terms",
                ),
            )
            assertEquals(
                fixture.container.applicationConfig.legal
                    .termsAndConditionsUrl,
                (fixture.router.sheet?.arguments as WebDocumentArguments)
                    .url,
            )
            assertFalse(
                model.onLegalAttributedEnvironment(
                    "https://example.invalid",
                ),
            )
        }
    }
}
