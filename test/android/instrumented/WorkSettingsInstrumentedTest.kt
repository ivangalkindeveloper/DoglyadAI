package com.medical.doglyad.ai.tests

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.router.ScreenType
import com.medical.doglyad.ai.module.worksettings.*
import com.medical.doglyad.ai.ui.*
import io.ivangalkindeveloper.router.RouteScreen
import java.io.IOException
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class WorkSettingsInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().context

    @Test
    fun saveRetainsLaterEditsAndSerializesWritesWithoutDisablingTheForm() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val gate = CompletableDeferred<Unit>()
        var writes = 0
        var saved: List<Any?>? = null
        val model =
            WorkSettingsViewModel(
                getInitialEmail = { "doctor@example.com" },
                getInitialIsNeedPatientConsent = { true },
                getInitialIsRecommendationsIncluded = {
                    true
                },
                getInitialIsPhotoRemarks = { false },
                getInitialIsDescriptionRemarks = { false },
                onSaved = { email, consent, recommendations, photos, description ->
                    writes++
                    gate.await()
                    saved =
                        listOf(
                            email,
                            consent,
                            recommendations,
                            photos,
                            description,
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
                WorkSettingsScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            fixture.router.push(
                RouteScreen(
                    ScreenType.workSettings,
                ),
            )
            model.onTapSave()
            model.onTapSave()
            model.togglePhotoRemarks()
            model.emailTextController.setText(
                "edited@example.com",
            )
        }
        compose
            .onNodeWithTag(
                "workSettings.save",
            )
            .assertIsEnabled()
        compose
            .onNodeWithTag(
                "workSettings.email",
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
            saved != null
        }
        compose.runOnIdle {
            assertEquals(
                1,
                writes,
            )
            assertEquals(
                listOf(
                    "doctor@example.com",
                    true,
                    true,
                    false,
                    false,
                ),
                saved,
            )
            assertEquals(
                "edited@example.com",
                model.emailTextController.text,
            )
            assertTrue(
                model.isPhotoRemarks,
            )
            assertEquals(
                1,
                fixture.router.state.value.screenEntries.size,
            )
            model.onTapSave()
        }
        compose.waitUntil(
            5000,
        ) {
            writes == 2 && fixture.router.state.value.screenEntries.isEmpty()
        }
        assertEquals(
            listOf(
                "edited@example.com",
                true,
                true,
                true,
                false,
            ),
            saved,
        )
    }

    @Test
    fun failedWriteKeepsAllPreferencesAndRetryCanClearTheEmail() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        var attempts = 0
        var saved: List<Any?>? = null
        val model =
            WorkSettingsViewModel(
                getInitialEmail = { "doctor@example.com" },
                onSaved = { email, consent, recommendations, photos, description ->
                    attempts++
                    if (attempts == 1)
                        throw IOException(
                            "locked",
                        )
                    saved =
                        listOf(
                            email,
                            consent,
                            recommendations,
                            photos,
                            description,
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
                getInitialIsNeedPatientConsent = {
                    fixture.ultrasound.isNeedPatientConsent
                },
                getInitialIsRecommendationsIncluded = {
                    fixture.ultrasound.isRecommendationsIncluded
                },
                getInitialIsPhotoRemarks = {
                    fixture.ultrasound.isPhotoRemarks
                },
                getInitialIsDescriptionRemarks = {
                    fixture.ultrasound.isDescriptionRemarks
                },
            )
        val controller = model.emailTextController
        compose.setContent {
            DThemeWrapperModifier {
                WorkSettingsScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.togglePatientConsent()
            model.toggleRecommendationsIncluded()
            model.togglePhotoRemarks()
            model.toggleDescriptionRemarks()
            model.onTapSave()
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is WorkSettingsErrorState
        }
        compose
            .onNodeWithTag(
                "workSettings.email",
            )
            .assertTextContains(
                "doctor@example.com",
            )
        compose
            .onNodeWithTag(
                "workSettings.save",
            )
            .assertIsEnabled()
        compose.runOnIdle {
            assertSame(
                controller,
                model.emailTextController,
            )
            assertEquals(
                DMessageType.error,
                fixture.messager.message.value?.type,
            )
            controller.setText(
                "",
            )
            model.onTapSave()
        }
        compose.waitUntil(
            5000,
        ) {
            saved != null
        }
        assertEquals(
            listOf(
                null,
                model.isNeedPatientConsent,
                model.isRecommendationsIncluded,
                model.isPhotoRemarks,
                model.isDescriptionRemarks,
            ),
            saved,
        )
        assertEquals(
            2,
            attempts,
        )
    }

    @Test
    fun backCancelsTheOwnedWriteAndRejectsItsLatePresentationCallbacks() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val started = CompletableDeferred<Unit>()
        val gate = CompletableDeferred<Unit>()
        val finished = CompletableDeferred<Unit>()
        val model =
            WorkSettingsViewModel(
                onSaved = { _, _, _, _, _ ->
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
                getInitialEmail = {
                    fixture.ultrasound.userEmail
                },
                getInitialIsNeedPatientConsent = {
                    fixture.ultrasound.isNeedPatientConsent
                },
                getInitialIsRecommendationsIncluded = {
                    fixture.ultrasound.isRecommendationsIncluded
                },
                getInitialIsPhotoRemarks = {
                    fixture.ultrasound.isPhotoRemarks
                },
                getInitialIsDescriptionRemarks = {
                    fixture.ultrasound.isDescriptionRemarks
                },
            )
        compose.setContent {
            DThemeWrapperModifier {
                WorkSettingsScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            fixture.router.push(
                RouteScreen(
                    ScreenType.menu,
                ),
            )
            fixture.router.push(
                RouteScreen(
                    ScreenType.workSettings,
                ),
            )
            model.onTapSave()
        }
        compose.waitUntil(
            5000,
        ) {
            started.isCompleted
        }
        compose.runOnIdle {
            model.onTapBack()
            model.onDisappear()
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
                fixture.router.state.value.currentScreenEntry.route
                    .type,
            )
            assertNull(
                fixture.messager.message.value,
            )
        }
    }
}
