package com.medical.doglyad.ai.tests

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import java.io.IOException
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class LocalOperationTest constructor() {
    @get:Rule val compose = createComposeRule()

    private fun model(): LocalOperationViewModel {
        val fixture =
            AndroidTestModuleFactory(
                InstrumentationRegistry.getInstrumentation()
                    .context,
            )
        return LocalOperationViewModel(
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
    }

    @Test
    fun completionCanStartTheNextOperationWithoutLosingItsOwnership() {
        val model = model()
        compose.setContent {}
        compose.runOnIdle {
            model.save(
                onSuccess = { model.save { "second" } },
            ) {
                "first"
            }
        }
        compose.waitUntil(
            5000,
        ) {
            model.results.size == 2
        }
        assertEquals(
            listOf(
                "first",
                "second",
            ),
            model.results,
        )
        assertTrue(
            model.failures.isEmpty(),
        )
    }

    @Test
    fun duplicateLocalWritesKeepTheFormUsableAndRunOnlyOnce() {
        val model = model()
        val completion = CompletableDeferred<String>()
        var calls = 0
        compose.setContent {}
        compose.runOnIdle {
            model.save {
                calls++
                completion.await()
            }
            model.save {
                calls++
                "duplicate"
            }
        }
        compose.waitUntil(
            5000,
        ) {
            calls == 1
        }
        compose.runOnIdle {
            assertEquals(
                "editable",
                model.state.value,
            )
            completion.complete(
                "saved",
            )
        }
        compose.waitUntil(
            5000,
        ) {
            model.results.size == 1
        }
        compose.runOnIdle { model.save { "second" } }
        compose.waitUntil(
            5000,
        ) {
            model.results.size == 2
        }
        assertEquals(
            listOf(
                "saved",
                "second",
            ),
            model.results,
        )
    }

    @Test
    fun disappearingRejectsAnUncancellableOldResultWithoutBlockingANewOperation() {
        val model = model()
        val completion = CompletableDeferred<String>()
        val started = CompletableDeferred<Unit>()
        val finished = CompletableDeferred<Unit>()
        compose.setContent {}
        compose.runOnIdle {
            model.save {
                started.complete(
                    Unit,
                )
                val result =
                    withContext(
                        NonCancellable,
                    ) {
                        completion.await()
                    }
                finished.complete(
                    Unit,
                )
                result
            }
        }
        compose.waitUntil(
            5000,
        ) {
            started.isCompleted
        }
        compose.runOnIdle {
            model.onDisappear()
            model.save { "new" }
            completion.complete(
                "stale",
            )
        }
        compose.waitUntil(
            5000,
        ) {
            finished.isCompleted && model.results.size == 1
        }
        compose.runOnIdle {
            assertEquals(
                listOf(
                    "new",
                ),
                model.results,
            )
            assertTrue(
                model.failures.isEmpty(),
            )
        }
    }

    @Test
    fun failurePreservesPresentationAndReleasesTheOperationForRetry() {
        val model = model()
        compose.setContent {}
        compose.runOnIdle {
            model.save {
                throw IOException(
                    "write failed",
                )
            }
        }
        compose.waitUntil(
            5000,
        ) {
            model.failures.size == 1
        }
        compose.runOnIdle {
            assertEquals(
                "editable",
                model.state.value,
            )
            assertTrue(
                model.results.isEmpty(),
            )
            model.save { "retry" }
        }
        compose.waitUntil(
            5000,
        ) {
            model.results.size == 1
        }
        assertEquals(
            listOf(
                "retry",
            ),
            model.results,
        )
    }
}
