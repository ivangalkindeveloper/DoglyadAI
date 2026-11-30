package com.medical.doglyad.ai.tests

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.module.importmedia.*
import com.medical.doglyad.ai.module.requestlimitexceeded.*
import com.medical.doglyad.ai.ui.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class NavigationSheetsInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().context

    @Test
    fun selectedMediaActionRunsOnceAfterTheSheetDisappears() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        var cameraCalls = 0
        var galleryCalls = 0
        var isVisible by
            mutableStateOf(
                true,
            )
        val model =
            ImportMediaViewModel(
                arguments =
                    ImportMediaArguments(
                        onTapCamera = { cameraCalls++ },
                        onTapGallery = {
                            assertNull(
                                fixture.router.sheet,
                            )
                            galleryCalls++
                        },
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
            )
        compose.setContent {
            DThemeWrapperModifier {
                if (isVisible) {
                    DisposableEffect(
                        model,
                    ) {
                        model.onAppear()
                        onDispose { model.onDisappear() }
                    }
                    ImportMediaBottomSheetView(
                        model,
                    )
                }
            }
        }
        compose.runOnIdle {
            model.coordinator.sheet(
                SheetType.importMedia,
                model.arguments,
            )
        }
        compose
            .onNodeWithTag(
                "importMedia.gallery",
            )
            .performClick()
        compose.runOnIdle {
            assertEquals(
                0,
                galleryCalls,
            )
            assertNull(
                fixture.router.sheet,
            )
            isVisible = false
        }
        compose.waitUntil(
            5000,
        ) {
            galleryCalls == 1
        }
        compose.runOnIdle { isVisible = true }
        compose
            .onNodeWithTag(
                "bottomSheet.close",
            )
            .performClick()
        compose.runOnIdle { isVisible = false }
        compose.runOnIdle {
            assertEquals(
                1,
                galleryCalls,
            )
            assertEquals(
                0,
                cameraCalls,
            )
        }
    }

    @Test
    fun dailyLimitDismissesItsSheetBeforeOpeningPaywall() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val model =
            RequestLimitExceededViewModel(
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
                RequestLimitExceededBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.coordinator.sheet(
                SheetType.requestLimitExceeded,
            )
        }
        compose
            .onNodeWithTag(
                "requestLimitExceeded.upgrade",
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
            assertEquals(
                1,
                fixture.router.state.value.screenEntries.size,
            )
        }
    }
}
