package com.medical.doglyad.ai.tests

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.module.templateadd.*
import com.medical.doglyad.ai.module.worksettings.*
import com.medical.doglyad.ai.ui.DThemeWrapperModifier
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ClientFormsInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()

    private fun fixture() =
        AndroidTestModuleFactory(
            InstrumentationRegistry.getInstrumentation()
                .context,
        )

    @Test
    fun workEmailIsPersistedAfterSave() {
        val fixture = fixture()
        val model =
            WorkSettingsViewModel(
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
                onSaved = fixture.onUserSettingsSaved,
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
        compose
            .onNodeWithTag(
                "workSettings.email",
            )
            .performTextReplacement(
                "doctor@example.com",
            )
        compose
            .onNodeWithTag(
                "workSettings.save",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            fixture.savedUserSettings()?.email == "doctor@example.com"
        }
        assertEquals(
            "doctor@example.com",
            fixture.savedUserSettings()?.email,
        )
    }

    @Test
    fun invalidEmailDoesNotWriteOrDiscardInput() {
        val fixture = fixture()
        val arguments = WorkSettingsArguments()
        val saved = "regression@example.invalid"
        kotlinx.coroutines.runBlocking {
            fixture.onUserSettingsSaved(
                saved,
                true,
                true,
                true,
                true,
            )
        }
        var model by
            mutableStateOf(
                WorkSettingsViewModel(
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
                    onSaved = fixture.onUserSettingsSaved,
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
                ),
            )
        compose.setContent {
            key(
                model,
            ) {
                RegressionScreen(
                    fixture,
                ) {
                    WorkSettingsScreenView(
                        model,
                    )
                }
            }
        }
        compose
            .onNodeWithTag(
                "workSettings.email",
            )
            .assertTextContains(
                saved,
            )
            .performTextReplacement(
                "invalid-email",
            )
        compose
            .onNodeWithTag(
                "workSettings.save",
            )
            .performClick()
        compose
            .onNodeWithText(
                fixture.l10n[
                        L10NKey.errorInvalidEmailDescription],
            )
            .assertIsDisplayed()
        compose
            .onNodeWithTag(
                "workSettings.email",
            )
            .assertTextContains(
                "invalid-email",
            )
        RegressionCapture.save(
            compose,
            "WorkSettings-email-error",
        )
        assertEquals(
            saved,
            fixture.savedUserSettings()?.email,
        )
        compose.runOnIdle {
            model =
                WorkSettingsViewModel(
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
                    onSaved = fixture.onUserSettingsSaved,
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
        }
        compose
            .onNodeWithTag(
                "workSettings.email",
            )
            .assertTextContains(
                saved,
            )
    }

    @Test
    fun failedEmailWritePreservesSavedValueAndRetryReopensTheEditedEmail() {
        val fixture = fixture()
        val arguments = WorkSettingsArguments()
        val original = "regression@example.invalid"
        val edited = "retry@example.invalid"
        kotlinx.coroutines.runBlocking {
            fixture.onUserSettingsSaved(
                original,
                false,
                true,
                true,
                true,
            )
        }
        var writes = 0
        var model by
            mutableStateOf(
                WorkSettingsViewModel(
                    onSaved = { email, consent, recommendations, photos, description ->
                        if (++writes == 1)
                            throw java.io.IOException(
                                "Test write failure",
                            )
                        fixture.onUserSettingsSaved(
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
                ),
            )
        compose.setContent {
            key(
                model,
            ) {
                RegressionScreen(
                    fixture,
                ) {
                    WorkSettingsScreenView(
                        model,
                    )
                }
            }
        }
        compose
            .onNodeWithTag(
                "workSettings.email",
            )
            .assertTextContains(
                original,
            )
            .performTextReplacement(
                edited,
            )
        compose
            .onNodeWithTag(
                "workSettings.save",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            model.state.value is com.medical.doglyad.ai.module.worksettings.WorkSettingsErrorState
        }
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertIsDisplayed()
        compose
            .onNodeWithTag(
                "workSettings.email",
            )
            .assertTextContains(
                edited,
            )
        assertEquals(
            original,
            fixture.savedUserSettings()?.email,
        )
        RegressionCapture.save(
            compose,
            "WorkSettings-save-failed",
        )
        compose
            .onNodeWithTag(
                "workSettings.save",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            fixture.savedUserSettings()?.email == edited
        }
        compose
            .onNodeWithTag(
                "message.success",
                useUnmergedTree = true,
            )
            .assertIsDisplayed()
        compose.runOnIdle {
            fixture.messager.hide()
            model =
                WorkSettingsViewModel(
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
                    onSaved = fixture.onUserSettingsSaved,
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
        }
        compose
            .onNodeWithTag(
                "workSettings.email",
            )
            .assertTextContains(
                edited,
            )
        assertEquals(
            2,
            writes,
        )
        RegressionCapture.save(
            compose,
            "WorkSettings-retry-saved",
        )
    }

    @Test
    fun templateRequiresContentAndPersistsTheEnteredValues() {
        val fixture = fixture()
        val model =
            TemplateAddViewModel(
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
                onSaveTemplate = { template ->
                    fixture.onTemplateSaved(
                        template,
                    ) {}
                },
            )
        compose.setContent {
            DThemeWrapperModifier {
                TemplateAddScreenView(
                    model,
                )
            }
        }
        compose
            .onNodeWithTag(
                "template.save",
            )
            .assertIsEnabled()
            .performClick()
        assertTrue(
            fixture.savedTemplates().isEmpty(),
        )
        compose
            .onNodeWithTag(
                "template.name",
            )
            .performTextReplacement(
                "Android template",
            )
        compose
            .onNodeWithTag(
                "template.content",
            )
            .performScrollTo()
            .performTextReplacement(
                "Clinical template content",
            )
        compose
            .onNodeWithTag(
                "template.save",
            )
            .assertIsEnabled()
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            fixture.savedTemplates().isNotEmpty()
        }
        val saved = fixture.savedTemplates().single()
        assertEquals(
            "Android template",
            saved.name,
        )
        assertEquals(
            "Clinical template content",
            saved.content,
        )
    }
}
