package com.medical.doglyad.ai.tests

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.router.SheetType
import com.medical.doglyad.ai.module.about.AboutArguments
import com.medical.doglyad.ai.module.patientconsent.*
import com.medical.doglyad.ai.ui.*
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class PatientConsentInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().context

    @Test
    fun uncheckedChoiceIsPersistedAndFailureKeepsTheSheetForRetry() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        var confirmations = 0
        val arguments =
            PatientConsentArguments() {
                assertNull(
                    fixture.router.sheet,
                )
                confirmations++
            }
        val model =
            PatientConsentViewModel(
                arguments = arguments,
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
                onSaved = fixture.onNeedPatientConsentSaved,
            )
        runBlocking {
            fixture.container.userSettingsRepository
                .setIsNeedPatientConsent(
                    false,
                )
        }
        compose.setContent {
            DThemeWrapperModifier {
                PatientConsentBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.coordinator.sheet(
                SheetType.patientConsent,
                arguments,
            )
            fixture.database.storage.beforeCommit = {
                throw java.io.IOException(
                    "locked",
                )
            }
        }
        compose
            .onNodeWithTag(
                "patientConsent.confirm",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            fixture.messager.message.value != null
        }
        compose
            .onNodeWithTag(
                "patientConsent.doNotAsk.unselected",
            )
            .assertIsOff()
            .assertIsEnabled()
        compose
            .onNodeWithTag(
                "patientConsent.confirm",
            )
            .assertIsEnabled()
        assertEquals(
            0,
            confirmations,
        )
        assertEquals(
            SheetType.patientConsent,
            fixture.router.sheet?.type,
        )
        runBlocking {
            assertFalse(
                fixture.container.userSettingsRepository
                    .getIsNeedPatientConsent(),
            )
        }
        compose.runOnIdle { fixture.database.storage.beforeCommit = {} }
        compose
            .onNodeWithTag(
                "patientConsent.confirm",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            confirmations == 1
        }
        runBlocking {
            assertTrue(
                fixture.container.userSettingsRepository
                    .getIsNeedPatientConsent(),
            )
        }
    }

    @Test
    fun aChangedChoiceDuringSavingStaysVisibleUntilTheLatestChoiceIsSaved() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val writes = mutableListOf<Boolean>()
        val gate = CompletableDeferred<Unit>()
        val finished = CompletableDeferred<Unit>()
        var confirmations = 0
        val arguments = PatientConsentArguments() { confirmations++ }
        val model =
            PatientConsentViewModel(
                arguments = arguments,
                onSaved = {
                    writes.add(
                        it,
                    )
                    if (writes.size == 1) gate.await()
                    finished.complete(
                        Unit,
                    )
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
        compose.setContent {
            DThemeWrapperModifier {
                PatientConsentBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.coordinator.sheet(
                SheetType.patientConsent,
                arguments,
            )
            model.onTapConfirm()
            model.onTapConfirm()
        }
        compose.waitUntil(
            5000,
        ) {
            writes.isNotEmpty()
        }
        compose
            .onNodeWithTag(
                "patientConsent.doNotAsk.unselected",
            )
            .assertIsEnabled()
            .performClick()
        compose
            .onNodeWithTag(
                "patientConsent.confirm",
            )
            .assertIsEnabled()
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
            assertEquals(
                listOf(
                    true,
                ),
                writes,
            )
            assertEquals(
                0,
                confirmations,
            )
            assertEquals(
                SheetType.patientConsent,
                fixture.router.sheet?.type,
            )
        }
        compose
            .onNodeWithTag(
                "patientConsent.confirm",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            confirmations == 1
        }
        assertEquals(
            listOf(
                true,
                false,
            ),
            writes,
        )
    }

    @Test
    fun backCancelsAWriteAndItsLateResultCannotConfirmOrDismissAnotherSheet() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val started = CompletableDeferred<Unit>()
        val gate = CompletableDeferred<Unit>()
        val finished = CompletableDeferred<Unit>()
        var confirmations = 0
        val arguments = PatientConsentArguments() { confirmations++ }
        val model =
            PatientConsentViewModel(
                arguments = arguments,
                onSaved = {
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
        compose.setContent {
            DThemeWrapperModifier {
                PatientConsentBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.coordinator.sheet(
                SheetType.patientConsent,
                arguments,
            )
            model.onTapConfirm()
        }
        compose.waitUntil(
            5000,
        ) {
            started.isCompleted
        }
        compose
            .onNodeWithTag(
                "bottomSheet.close",
            )
            .performClick()
        compose.runOnIdle {
            model.coordinator.sheet(
                SheetType.about,
                AboutArguments(),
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
                SheetType.about,
                fixture.router.sheet?.type,
            )
            assertEquals(
                0,
                confirmations,
            )
            assertNull(
                fixture.messager.message.value,
            )
        }
    }
}
