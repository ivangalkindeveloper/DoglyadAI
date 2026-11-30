package com.medical.doglyad.ai.tests

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.coordinator.*
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.domain.*
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class CoordinatorInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().context

    @Test
    fun freshSubscriptionControlsGenerationAndPublishesBeforeRouting() {
        val backend = SubscriptionBackendRepositoryDouble()
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeSubscriptionBackendRepository = {
                    backend
                },
            )
        val coordinator =
            Coordinator(
                fixture.container,
                fixture.router,
                fixture.getSubscriptionStatus,
                fixture.onSubscriptionStatusUpdated,
            )
        compose.setContent {}
        runBlocking {
            assertEquals(
                NavigationResolution.routed,
                coordinator.prepareReportGeneration(),
            )
            assertEquals(
                ScreenType.subscriptionPaywall,
                fixture.router.state.value.currentScreenEntry.route
                    .type,
            )
            backend.readStatus = {
                fixture.subscriptionStatus(
                    availableCountPerDay = 0,
                )
            }
            assertEquals(
                NavigationResolution.routed,
                coordinator.prepareReportGeneration(),
            )
            assertEquals(
                SheetType.requestLimitExceeded,
                fixture.router.state.value.sheetEntry
                    ?.route
                    ?.type,
            )
            assertEquals(
                0,
                fixture.subscription.status
                    ?.availableCountPerDay,
            )
            backend.readStatus = {
                fixture.subscriptionStatus(
                    availableCountPerDay = 2,
                )
            }
            coordinator.dismissSheet()
            assertEquals(
                NavigationResolution.proceed,
                coordinator.prepareReportGeneration(),
            )
            assertEquals(
                2,
                fixture.subscription.status
                    ?.availableCountPerDay,
            )

            coordinator.popRoot()
            coordinator.navigateAfterOnBoarding()
            assertEquals(
                ScreenType.scan,
                fixture.router.state.value.currentScreenEntry.route
                    .type,
            )
            backend.readStatus = { null }
            coordinator.navigateAfterOnBoarding()
            assertEquals(
                ScreenType.subscriptionPaywall,
                fixture.router.state.value.currentScreenEntry.route
                    .type,
            )
            coordinator.dismissSubscriptionPaywall()
            assertEquals(
                ScreenType.scan,
                fixture.router.state.value.currentScreenEntry.route
                    .type,
            )
        }
    }

    @Test
    fun cancelledStatusReadCannotPublishAccessOrPresentAnotherScreen() {
        val backend = SubscriptionBackendRepositoryDouble()
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeSubscriptionBackendRepository = {
                    backend
                },
            )
        val coordinator =
            Coordinator(
                fixture.container,
                fixture.router,
                fixture.getSubscriptionStatus,
                fixture.onSubscriptionStatusUpdated,
            )
        val started = CompletableDeferred<Unit>()
        val gate = CompletableDeferred<Unit>()
        backend.readStatus = {
            started.complete(
                Unit,
            )
            withContext(
                NonCancellable,
            ) {
                gate.await()
            }
            fixture.subscriptionStatus()
        }
        compose.setContent {}
        runBlocking {
            val task = launch { coordinator.navigateAfterOnBoarding() }
            started.await()
            task.cancel()
            gate.complete(
                Unit,
            )
            task.join()
            assertNull(
                fixture.subscription.status,
            )
            assertEquals(
                ScreenType.scan,
                fixture.router.state.value.currentScreenEntry.route
                    .type,
            )
            assertTrue(
                fixture.router.state.value.screenEntries
                    .isEmpty(),
            )
        }
    }
}
