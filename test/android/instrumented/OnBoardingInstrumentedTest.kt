package com.medical.doglyad.ai.tests

import androidx.compose.runtime.*
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.module.onboarding.*
import com.medical.doglyad.ai.module.selectultrasoundexaminationtype.*
import com.medical.doglyad.ai.module.webdocument.WebDocumentArguments
import com.medical.doglyad.ai.ui.*
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class OnBoardingInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().context

    @Test
    fun pageTransitionsRetainTheOutgoingSnapshotAndFinishBeforeTheNextInteraction() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val model =
            OnBoardingViewModel(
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
        assertNull(
            model.animation,
        )
        compose.setContent {
            DThemeWrapperModifier {
                OnBoardingScreenView(
                    model,
                )
            }
        }
        compose.mainClock.autoAdvance = false
        compose
            .onNodeWithTag(
                "onboarding.primary",
            )
            .performClick()
        compose.mainClock.advanceTimeBy(
            160,
        )
        compose
            .onNodeWithText(
                model.l10n[
                        com.medical.doglyad.ai.application.l10n.L10NKey
                            .onBoardingFirstTitle],
            )
            .assertExists()
        compose
            .onNodeWithText(
                model.l10n[
                        com.medical.doglyad.ai.application.l10n.L10NKey
                            .onBoardingSecondTitle],
            )
            .assertExists()
        compose.mainClock.advanceTimeBy(
            400,
        )
        compose
            .onNodeWithText(
                model.l10n[
                        com.medical.doglyad.ai.application.l10n.L10NKey
                            .onBoardingFirstTitle],
            )
            .assertDoesNotExist()
        compose
            .onNodeWithTag(
                "onboarding.back",
            )
            .assertIsDisplayed()
        compose
            .onNodeWithTag(
                "onboarding.primary",
            )
            .performClick()
        compose.mainClock.advanceTimeBy(
            400,
        )
        compose
            .onNodeWithTag(
                "onboarding.acceptLegal",
            )
            .assertIsOff()
            .performClick()
        compose.mainClock.advanceTimeBy(
            400,
        )
        compose
            .onNodeWithTag(
                "onboarding.acceptLegal",
            )
            .assertIsOn()
        compose
            .onNodeWithTag(
                "onboarding.primary",
            )
            .assertIsEnabled()
        compose.mainClock.autoAdvance = true
    }

    @Test
    fun enteredOnboardingKeepsTheFinalPageOnACompletionWriteFailureAndRetries() {
        val backend = SubscriptionBackendRepositoryDouble().apply { readStatus = { null } }
        var failures = 0
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeSubscriptionBackendRepository = {
                    backend
                },
                makeSharedRepository = { delegate ->
                    object :
                        com.medical.doglyad.ai.repository.SharedRepositoryInterface by delegate {
                        override suspend fun setOnBoardingCompleted(
                            isCompleted: Boolean,
                        ) {
                            if (++failures == 1)
                                throw java.io.IOException(
                                    "Test completion write failure",
                                )
                            delegate.setOnBoardingCompleted(
                                isCompleted,
                            )
                        }
                    }
                },
            )
        val model =
            OnBoardingViewModel(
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
        val router = fixture.router
        compose.setContent {
            val state by router.state.collectAsState()
            RegressionScreen(
                fixture,
            ) {
                OnBoardingScreenView(
                    model,
                )
                val selection =
                    state.sheetEntry?.route?.arguments as? SelectUltrasoundExaminationTypeArguments
                if (selection != null) {
                    val sheet =
                        remember(
                            selection,
                        ) {
                            SelectUltrasoundExaminationTypeViewModel(
                                arguments = selection,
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
                        sheet,
                    ) {
                        sheet.onAppear()
                        onDispose { sheet.onDisappear() }
                    }
                    SelectUltrasoundExaminationTypeBottomSheetView(
                        sheet,
                    )
                }
            }
        }
        compose.runOnIdle {
            model.coordinator.root(
                ScreenType.onBoarding,
            )
        }
        compose
            .onNodeWithTag(
                "onboarding.primary",
            )
            .performClick()
        compose
            .onNodeWithText(
                fixture.l10n[L10NKey.onBoardingSecondTitle],
            )
            .assertIsDisplayed()
        compose
            .onNodeWithTag(
                "onboarding.primary",
            )
            .performClick()
        compose
            .onNodeWithTag(
                "onboarding.acceptLegal",
            )
            .assertIsOff()
            .performClick()
        compose
            .onNodeWithTag(
                "onboarding.primary",
            )
            .performClick()
        compose
            .onNodeWithTag(
                "onboarding.primary",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            router.state.value.sheetEntry?.route?.type == SheetType.selectUltrasoundExaminationType
        }
        compose
            .onNodeWithTag(
                "examinationType.list",
            )
            .performScrollToNode(
                hasTestTag(
                    "examinationType.thyroidGland",
                ),
            )
        compose
            .onNodeWithTag(
                "examinationType.thyroidGland",
            )
            .assertIsDisplayed()
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            model.state.value is OnBoardingFinalState && router.state.value.sheetEntry == null
        }
        compose
            .onNodeWithTag(
                "onboarding.primary",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            model.state.value is OnBoardingErrorState
        }
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertIsDisplayed()
        compose
            .onNodeWithText(
                fixture.l10n[L10NKey.onBoardingFifthTitle],
            )
            .assertIsDisplayed()
        assertEquals(
            ScreenType.onBoarding,
            router.rootRoute.type,
        )
        runBlocking {
            assertFalse(
                fixture.container.sharedRepository
                    .isOnBoardingCompleted(),
            )
            assertEquals(
                fixture.container.applicationConfig.legal
                    .legalDate,
                fixture.container.sharedRepository
                    .getAcceptedLegalDocumentDate(),
            )
        }
        RegressionCapture.save(
            compose,
            "OnBoarding-completion-failed",
        )
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .performTouchInput { click() }
        compose
            .onNodeWithTag(
                "onboarding.primary",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            router.rootRoute.type == ScreenType.subscriptionPaywall
        }
        assertEquals(
            2,
            failures,
        )
        runBlocking {
            assertTrue(
                fixture.container.sharedRepository
                    .isOnBoardingCompleted(),
            )
        }
    }

    @Test
    fun eachCompletionFailureRetainsTheFinalPageAndRetriesInPersistenceOrder() {
        val backend = SubscriptionBackendRepositoryDouble()
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeSubscriptionBackendRepository = {
                    backend
                },
            )
        val model =
            OnBoardingViewModel(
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
        model.preparePreview(
            OnBoardingFinalState(),
        )
        compose.setContent {
            DThemeWrapperModifier {
                OnBoardingScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.coordinator.root(
                ScreenType.onBoarding,
            )
            fixture.database.storage.beforeCommit = {
                throw java.io.IOException(
                    "consent",
                )
            }
        }
        compose
            .onNodeWithTag(
                "onboarding.primary",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            model.state.value is OnBoardingErrorState
        }
        assertEquals(
            0,
            backend.statusCount,
        )
        assertTrue(
            fixture.database.values.isEmpty(),
        )
        var writes = 0
        compose.runOnIdle {
            fixture.database.storage.beforeCommit = {
                writes++
                if (writes == 2)
                    throw java.io.IOException(
                        "completion",
                    )
            }
        }
        compose
            .onNodeWithTag(
                "onboarding.primary",
            )
            .assertIsEnabled()
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            writes == 2 && model.state.value is OnBoardingErrorState
        }
        runBlocking {
            assertNotNull(
                fixture.container.sharedRepository
                    .getLegalAcceptedAt(),
            )
            assertEquals(
                fixture.container.applicationConfig.legal
                    .legalDate,
                fixture.container.sharedRepository
                    .getAcceptedLegalDocumentDate(),
            )
            assertFalse(
                fixture.container.sharedRepository
                    .isOnBoardingCompleted(),
            )
        }
        assertEquals(
            0,
            backend.statusCount,
        )
        compose.runOnIdle {
            fixture.database.storage.beforeCommit = {}
            backend.readStatus = {
                throw java.io.IOException(
                    "backend",
                )
            }
        }
        compose
            .onNodeWithTag(
                "onboarding.primary",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            backend.statusCount == 1 && model.state.value is OnBoardingErrorState
        }
        runBlocking {
            assertTrue(
                fixture.container.sharedRepository
                    .isOnBoardingCompleted(),
            )
        }
        assertEquals(
            ScreenType.onBoarding,
            fixture.router.rootRoute.type,
        )
        compose.runOnIdle { backend.readStatus = { fixture.subscriptionStatus() } }
        compose
            .onNodeWithTag(
                "onboarding.primary",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            fixture.router.rootRoute.type == ScreenType.scan
        }
        assertEquals(
            2,
            backend.statusCount,
        )
        assertNotNull(
            fixture.subscription.status,
        )
    }

    @Test
    fun backCancelsTheStatusRequestAndASecondCompletionWithoutAccessOpensPaywall() {
        val backend = SubscriptionBackendRepositoryDouble()
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeSubscriptionBackendRepository = {
                    backend
                },
            )
        val model =
            OnBoardingViewModel(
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
        val gate = CompletableDeferred<Unit>()
        val finished = CompletableDeferred<Unit>()
        backend.readStatus = {
            withContext(
                NonCancellable,
            ) {
                gate.await()
            }
            finished.complete(
                Unit,
            )
            fixture.subscriptionStatus()
        }
        model.preparePreview(
            OnBoardingFinalState(),
        )
        compose.setContent {
            DThemeWrapperModifier {
                OnBoardingScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.coordinator.root(
                ScreenType.onBoarding,
            )
            model.onPressedNext()
            model.onPressedNext()
        }
        compose.waitUntil(
            5000,
        ) {
            backend.statusCount == 1
        }
        compose
            .onNodeWithTag(
                "onboarding.primary",
            )
            .assertIsEnabled()
        compose
            .onNodeWithTag(
                "onboarding.back",
            )
            .assertIsEnabled()
            .performClick()
        compose.runOnIdle {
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
                    is OnBoardingExaminationTypeState,
            )
            assertEquals(
                ScreenType.onBoarding,
                fixture.router.rootRoute.type,
            )
            assertNull(
                fixture.subscription.status,
            )
            assertNull(
                fixture.messager.message.value,
            )
            backend.readStatus = { null }
            model.preparePreview(
                OnBoardingFinalState(),
            )
            model.onPressedNext()
        }
        compose.waitUntil(
            5000,
        ) {
            fixture.router.rootRoute.type == ScreenType.subscriptionPaywall
        }
        assertEquals(
            2,
            backend.statusCount,
        )
    }

    @Test
    fun cancelledConsentCannotMarkOnboardingCompleteOrRequestSubscriptionStatus() {
        val backend = SubscriptionBackendRepositoryDouble()
        val started = CompletableDeferred<Unit>()
        val gate = CompletableDeferred<Unit>()
        val finished = CompletableDeferred<Unit>()
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeSubscriptionBackendRepository = {
                    backend
                },
                makeSharedRepository = { delegate ->
                    LegalSharedRepositoryDouble(
                        delegate,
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
        val model =
            OnBoardingViewModel(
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
        model.preparePreview(
            OnBoardingFinalState(),
        )
        compose.setContent {
            DThemeWrapperModifier {
                OnBoardingScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle { model.onPressedNext() }
        compose.waitUntil(
            5000,
        ) {
            started.isCompleted
        }
        compose
            .onNodeWithTag(
                "onboarding.back",
            )
            .performClick()
        compose.runOnIdle {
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
                    is OnBoardingExaminationTypeState,
            )
            assertEquals(
                0,
                backend.statusCount,
            )
            assertNull(
                fixture.messager.message.value,
            )
        }
        runBlocking {
            assertFalse(
                fixture.container.sharedRepository
                    .isOnBoardingCompleted(),
            )
        }
    }

    @Test
    fun examinationChoiceAdvancesOnlyAfterTheRequiredWriteSucceeds() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val model =
            OnBoardingViewModel(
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
        model.preparePreview(
            OnBoardingExaminationTypeState(),
        )
        compose.setContent {
            DThemeWrapperModifier {
                OnBoardingScreenView(
                    model,
                )
            }
        }
        compose
            .onNodeWithTag(
                "onboarding.primary",
            )
            .performClick()
        val selection = fixture.router.sheet?.arguments as SelectUltrasoundExaminationTypeArguments
        assertNull(
            selection.currentValue,
        )
        val type = fixture.container.ultrasoundExaminationTypesById.values.first()
        fixture.database.storage.beforeCommit = {
            throw java.io.IOException(
                "selection",
            )
        }
        runBlocking {
            try {
                selection.onSelected(
                    type,
                )
                fail(
                    "Required persistence must propagate its failure",
                )
            } catch (
            _: java.io.IOException,
            ) {}
        }
        assertTrue(
            model.state.value
                is OnBoardingExaminationTypeState,
        )
        fixture.database.storage.beforeCommit = {}
        runBlocking {
            selection.onSelected(
                type,
            )
        }
        compose.runOnIdle {
            assertTrue(
                model.state.value is OnBoardingFinalState,
            )
        }
        runBlocking {
            assertEquals(
                type.id,
                fixture.container.ultrasoundReportRepository
                    .getSelectedExaminationTypeId(),
            )
        }
    }

    @Test
    fun legalLinksDoNotAcceptConsentAndReturningToTheLegalPageRequiresANewChoice() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val model =
            OnBoardingViewModel(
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
                OnBoardingScreenView(
                    model,
                )
            }
        }
        val l10n = fixture.l10n
        compose
            .onNodeWithText(
                l10n[L10NKey.onBoardingFirstTitle],
            )
            .assertIsDisplayed()
        compose
            .onNodeWithTag(
                "onboarding.primary",
            )
            .assertIsEnabled()
        RegressionCapture.save(
            compose,
            "001-OnBoarding-welcome",
        )
        compose
            .onNodeWithTag(
                "onboarding.primary",
            )
            .performClick()
        compose
            .onNodeWithText(
                l10n[L10NKey.onBoardingSecondTitle],
            )
            .assertIsDisplayed()
        compose
            .onNodeWithTag(
                "onboarding.back",
            )
            .performClick()
        compose
            .onNodeWithText(
                l10n[L10NKey.onBoardingFirstTitle],
            )
            .assertIsDisplayed()
        compose
            .onNodeWithTag(
                "onboarding.primary",
            )
            .performClick()
        compose
            .onNodeWithText(
                l10n[L10NKey.onBoardingSecondTitle],
            )
            .assertIsDisplayed()
        compose
            .onNodeWithTag(
                "onboarding.primary",
            )
            .performClick()
        compose
            .onNodeWithTag(
                "onboarding.acceptLegal",
            )
            .assertIsDisplayed()
            .assertIsOff()
        compose
            .onNodeWithTag(
                "onboarding.primary",
            )
            .assertIsNotEnabled()
        RegressionCapture.save(
            compose,
            "002-OnBoarding-legal",
        )
        val layouts = mutableListOf<TextLayoutResult>()
        compose
            .onNodeWithTag(
                "onboarding.links",
            )
            .performSemanticsAction(
                SemanticsActions.GetTextLayoutResult,
            ) {
                it(
                    layouts,
                )
            }
        val layout = layouts.single()
        val link =
            layout.layoutInput.text
                .getLinkAnnotations(
                    0,
                    layout.layoutInput.text.length,
                )
                .first()
        compose
            .onNodeWithTag(
                "onboarding.links",
            )
            .performTouchInput {
                click(
                    layout
                        .getBoundingBox(
                            link.start,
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
                (model.state.value as OnBoardingLegalState)
                    .isLegalAccepted,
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
            model.coordinator.dismissSheet()
        }
        compose
            .onNodeWithTag(
                "onboarding.acceptLegal",
            )
            .performClick()
        compose
            .onNodeWithTag(
                "onboarding.primary",
            )
            .assertIsEnabled()
            .performClick()
        compose
            .onNodeWithTag(
                "onboarding.back",
            )
            .performClick()
        compose
            .onNodeWithTag(
                "onboarding.acceptLegal",
            )
            .assertIsOff()
        compose
            .onNodeWithTag(
                "onboarding.primary",
            )
            .assertIsNotEnabled()
    }
}
