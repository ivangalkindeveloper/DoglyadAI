package com.medical.doglyad.ai.tests

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.menu.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ModuleLifecycleInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().context

    @Test
    fun appearanceRestoresOneSharedObservationWithoutRepeatingInitialization() {
        val events = mutableListOf<Pair<String, Map<String, Any>>>()
        val fixture =
            AndroidTestModuleFactory(
                context,
                analytics =
                    AnalyticsManager(
                        logEvent = { event, parameters ->
                            events.add(
                                event to parameters,
                            )
                        },
                    ),
            )
        val model =
            ModuleLifecycleViewModel(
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
        compose.setContent {}
        compose.runOnIdle {
            assertTrue(
                model.observedStatuses.isEmpty(),
            )
            model.onAppear()
            model.onAppear()
            assertEquals(
                1,
                model.initializationCount,
            )
            assertEquals(
                1,
                model.reappearanceCount,
            )
            assertEquals(
                listOf<SubscriptionStatus?>(
                    null,
                ),
                model.observedStatuses,
            )
            fixture.subscription.update(
                fixture.subscriptionStatus(
                    availableCountPerDay = 7,
                ),
            )
        }
        compose.waitUntil(
            5000,
        ) {
            model.availableRequestCount == 7
        }
        compose.runOnIdle {
            assertEquals(
                2,
                model.observedStatuses.size,
            )
            model.onDisappear()
            fixture.subscription.update(
                fixture.subscriptionStatus(
                    availableCountPerDay = 3,
                ),
            )
        }
        compose.waitForIdle()
        compose.runOnIdle {
            assertEquals(
                7,
                model.availableRequestCount,
            )
            model.onAppear()
            assertEquals(
                3,
                model.availableRequestCount,
            )
            assertEquals(
                3,
                model.observedStatuses.size,
            )
            assertEquals(
                1,
                model.initializationCount,
            )
            assertEquals(
                2,
                model.reappearanceCount,
            )
            model.onDisappear()
        }
        assertEquals(
            3,
            events.size,
        )
        assertTrue(
            events.all {
                it.first == "screen_view" &&
                    it.second ==
                        mapOf(
                            "screen_name" to "work_settings",
                            "screen_class" to "work_settings",
                        )
            },
        )
    }

    @Test
    fun fixedPreviewSuppressesStartupObservationAndAnalytics() {
        val fixture =
            AndroidTestModuleFactory(
                context,
                analytics =
                    AnalyticsManager(
                        logEvent = { _, _ ->
                            error(
                                "No preview analytics",
                            )
                        },
                    ),
            )
        val model =
            ModuleLifecycleViewModel(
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
        compose.setContent {}
        compose.runOnIdle {
            model.preparePreview(
                "fixed",
            )
            model.onAppear()
            fixture.subscription.update(
                fixture.subscriptionStatus(),
            )
            model.onAppear()
            assertEquals(
                "fixed",
                model.state.value,
            )
            assertEquals(
                0,
                model.initializationCount,
            )
            assertEquals(
                0,
                model.reappearanceCount,
            )
            assertTrue(
                model.observedStatuses.isEmpty(),
            )
        }
    }

    @Test
    fun menuUsesSharedScreenAndButtonEventsWithoutClinicalData() {
        val events = mutableListOf<Pair<String, Map<String, Any>>>()
        val fixture =
            AndroidTestModuleFactory(
                context,
                analytics =
                    AnalyticsManager(
                        logEvent = { event, parameters ->
                            events.add(
                                event to parameters,
                            )
                        },
                    ),
            )
        val model =
            MenuViewModel(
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
        compose.setContent {}
        compose.runOnIdle {
            model.onAppear()
            model.onTapSettingsAI()
            model.onTapAboutApp()
            model.onDisappear()
        }
        assertEquals(
            listOf(
                "screen_view" to
                    mapOf(
                        "screen_name" to "menu",
                        "screen_class" to "menu",
                    ),
                "button_tapped" to
                    mapOf(
                        "button" to "menu_settings_ai",
                    ),
                "button_tapped" to
                    mapOf(
                        "button" to "menu_about",
                    ),
            ),
            events,
        )
    }
}
