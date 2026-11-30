package com.medical.doglyad.ai.tests

import android.content.res.Configuration
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.error.*
import com.medical.doglyad.ai.core.initialization.InitializationError
import com.medical.doglyad.ai.domain.UpdateConfig
import com.medical.doglyad.ai.module.newversion.*
import com.medical.doglyad.ai.ui.DThemeWrapperModifier
import com.medical.doglyad.ai.utility.store.*
import java.util.Locale
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class NewVersionInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().context

    @Test
    fun knownRuStoreOpensTheExactServerDestinationAndSharedAnalytics() {
        val events = mutableListOf<Pair<String, Map<String, Any>>>()
        val fixture =
            AndroidTestModuleFactory(
                context,
                analytics =
                    AnalyticsManager(
                        logEvent = { name, values ->
                            events.add(
                                name to values,
                            )
                        },
                    ),
            )
        val opened = mutableListOf<String>()
        val model =
            NewVersionViewModel(
                openURL = opened::add,
                storeFactory =
                    StoreFactory { "ru.vk.store" },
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
            )
        compose.setContent {
            DThemeWrapperModifier {
                NewVersionScreenView(
                    model,
                )
            }
        }
        compose
            .onNodeWithTag(
                "newVersion.update.ruStore",
            )
            .assertDoesNotExist()
        compose
            .onNodeWithTag(
                "newVersion.update.googlePlay",
            )
            .assertDoesNotExist()
        compose
            .onNodeWithTag(
                "newVersion.update",
            )
            .assertIsDisplayed()
            .assertIsEnabled()
            .performClick()
        compose.runOnIdle {
            val url = fixture.container.applicationConfig.update.ruStoreUpdateUrl
            assertEquals(
                listOf(
                    url,
                ),
                opened,
            )
            assertEquals(
                "button_tapped",
                events.single().first,
            )
            assertTrue(
                events
                    .single()
                    .second
                    .values
                    .contains(
                        "new_version_update",
                    ),
            )
            assertFalse(
                events
                    .single()
                    .second
                    .values
                    .contains(
                        url,
                    ),
            )
        }
    }

    @Test
    fun knownGooglePlayOpensTheExactServerDestination() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val opened = mutableListOf<String>()
        val model =
            NewVersionViewModel(
                openURL = opened::add,
                storeFactory =
                    StoreFactory { "com.android.vending" },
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
            )
        compose.setContent {
            DThemeWrapperModifier {
                NewVersionScreenView(
                    model,
                )
            }
        }
        compose
            .onNodeWithTag(
                "newVersion.update.ruStore",
            )
            .assertDoesNotExist()
        compose
            .onNodeWithTag(
                "newVersion.update.googlePlay",
            )
            .assertDoesNotExist()
        compose
            .onNodeWithTag(
                "newVersion.update",
            )
            .assertIsDisplayed()
            .assertIsEnabled()
            .performClick()
        compose.runOnIdle {
            assertEquals(
                listOf(
                    fixture.container.applicationConfig.update
                        .googlePlayUpdateUrl,
                ),
                opened,
            )
        }
    }

    @Test
    fun unknownInstallerOffersBothStoreButtonsAndKeepsTheMandatoryScreen() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val opened = mutableListOf<String>()
        val model =
            NewVersionViewModel(
                openURL = opened::add,
                storeFactory =
                    StoreFactory { "com.android.shell" },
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
            )
        compose.setContent {
            DThemeWrapperModifier {
                NewVersionScreenView(
                    model,
                )
            }
        }
        compose
            .onNodeWithTag(
                "newVersion.update",
            )
            .assertDoesNotExist()
        compose
            .onNodeWithTag(
                "navigation.back",
            )
            .assertDoesNotExist()
        compose
            .onNodeWithTag(
                "newVersion.update.ruStore",
            )
            .assertIsDisplayed()
            .assertIsEnabled()
            .performClick()
        compose
            .onNodeWithTag(
                "newVersion.update.googlePlay",
            )
            .assertIsDisplayed()
            .assertIsEnabled()
            .performClick()
        compose
            .onNodeWithTag(
                "newVersion.screen",
            )
            .assertIsDisplayed()
        compose.runOnIdle {
            assertEquals(
                listOf(
                    fixture.container.applicationConfig.update
                        .ruStoreUpdateUrl,
                    fixture.container.applicationConfig.update
                        .googlePlayUpdateUrl,
                ),
                opened,
            )
            assertNull(
                (model.state.value as NewVersionDefaultState)
                    .store,
            )
        }
    }

    @Test
    fun lostInstallerShowsStoreChoicesAndAnExplicitChoiceIsNeverOverridden() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val opened = mutableListOf<String>()
        var installer: String? = "ru.vk.store"
        val model =
            NewVersionViewModel(
                openURL = opened::add,
                storeFactory = StoreFactory { installer },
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
            )
        compose.setContent {
            DThemeWrapperModifier {
                NewVersionScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle { installer = null }
        compose
            .onNodeWithTag(
                "newVersion.update",
            )
            .performClick()
        compose
            .onNodeWithTag(
                "newVersion.update",
            )
            .assertDoesNotExist()
        compose
            .onNodeWithTag(
                "newVersion.update.ruStore",
            )
            .assertIsDisplayed()
        compose
            .onNodeWithTag(
                "newVersion.update.googlePlay",
            )
            .assertIsDisplayed()
        compose.runOnIdle {
            assertTrue(
                opened.isEmpty(),
            )
            installer = "ru.vk.store"
        }
        compose
            .onNodeWithTag(
                "newVersion.update.googlePlay",
            )
            .performClick()
        compose.runOnIdle {
            assertEquals(
                listOf(
                    fixture.container.applicationConfig.update
                        .googlePlayUpdateUrl,
                ),
                opened,
            )
        }
    }

    @Test
    fun bootstrapUpdateWorksWithoutTheLocalizationCatalogAndUsesTheErrorPayload() {
        val update =
            UpdateConfig(
                "https://fixture.invalid/ru?a=1",
                "https://fixture.invalid/google?id=custom",
            )
        val opened = mutableListOf<String>()
        val model =
            ErrorRootViewModel(
                InitializationError.newVersion(
                    update,
                ),
                null,
                opened::add,
                StoreFactory {
                    throw SecurityException(
                        "Installer is unavailable",
                    )
                },
            )
        val state = model.state.value as ErrorRootNewVersionState
        compose.setContent {
            val activityContext = LocalContext.current
            val configuration = LocalConfiguration.current
            val localizedContext =
                remember(
                    activityContext,
                    configuration,
                ) {
                    activityContext
                        .createConfigurationContext(
                            Configuration(
                                    configuration,
                                )
                                .apply {
                                    setLocale(
                                        Locale
                                            .forLanguageTag(
                                                "ru",
                                            ),
                                    )
                                },
                        )
                }
            CompositionLocalProvider(
                LocalContext provides localizedContext,
                LocalConfiguration provides
                    localizedContext.resources.configuration,
            ) {
                DThemeWrapperModifier {
                    NewVersionView(
                        model::onTapNewVersionUpdate,
                        state.store,
                    )
                }
            }
        }
        compose
            .onNodeWithText(
                "Новая версия",
            )
            .assertIsDisplayed()
        compose
            .onNodeWithTag(
                "navigation.back",
            )
            .assertDoesNotExist()
        compose
            .onNodeWithTag(
                "newVersion.update.ruStore",
            )
            .assertIsDisplayed()
            .performClick()
        compose
            .onNodeWithTag(
                "newVersion.update.googlePlay",
            )
            .assertIsDisplayed()
            .performClick()
        compose.runOnIdle {
            assertEquals(
                listOf(
                    update.ruStoreUpdateUrl,
                    update.googlePlayUpdateUrl,
                ),
                opened,
            )
        }
        RegressionCapture.save(
            compose,
            "NewVersion-required-major-update",
        )
    }
}
