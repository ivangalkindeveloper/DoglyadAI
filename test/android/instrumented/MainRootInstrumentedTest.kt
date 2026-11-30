package com.medical.doglyad.ai.tests

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.lifecycle.ViewModelStore
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.root.MainRootViewModel
import com.medical.doglyad.ai.utility.review.*
import java.io.IOException
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class MainRootInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()

    @Test
    fun reviewWaitsForExistingReportsAndIsRequestedOnlyOnce() {
        val gate = CompletableDeferred<Int>()
        var reads = 0
        var requests = 0
        val fixture =
            AndroidTestModuleFactory(
                InstrumentationRegistry.getInstrumentation()
                    .context,
                makeReportRepository = {
                    MenuReportRepositoryDouble(
                        it,
                    ) {
                        reads++
                        gate.await()
                    }
                },
            )
        val model =
            MainRootViewModel(
                fixture.container,
            )
        compose.setContent {}
        compose.runOnIdle {
            model.onAppear { requests++ }
            model.onAppear { requests++ }
        }
        compose.waitUntil(
            5000,
        ) {
            reads == 1
        }
        compose.runOnIdle {
            assertEquals(
                0,
                requests,
            )
            gate.complete(
                1,
            )
        }

        runBlocking {
            delay(
                500,
            )
        }
        assertEquals(
            0,
            requests,
        )
        compose.waitUntil(
            5000,
        ) {
            requests == 1
        }
        compose.runOnIdle { model.onAppear { requests++ } }
        assertEquals(
            1,
            requests,
        )
        assertEquals(
            1,
            reads,
        )
    }

    @Test
    fun missingReportsOrAnOptionalReadFailureNeverRequestsReview() {
        var requests = 0
        var reads = 0
        compose.setContent {}
        for (isFailure in
            listOf(
                false,
                true,
            )) {
            val fixture =
                AndroidTestModuleFactory(
                    InstrumentationRegistry.getInstrumentation()
                        .context,
                    makeReportRepository = {
                        MenuReportRepositoryDouble(
                            it,
                        ) {
                            reads++
                            if (isFailure) throw IOException()
                            0
                        }
                    },
                )
            val model =
                MainRootViewModel(
                    fixture.container,
                )
            compose.runOnIdle {
                model.onAppear { requests++ }
                model.onAppear { requests++ }
            }
        }
        compose.waitUntil(
            5000,
        ) {
            reads == 2
        }
        runBlocking {
            delay(
                2200,
            )
        }
        assertEquals(
            0,
            requests,
        )
    }

    @Test
    fun clearingTheRootRejectsANoncancellableLateCount() {
        val gate = CompletableDeferred<Int>()
        val started = CompletableDeferred<Unit>()
        val returned = CompletableDeferred<Unit>()
        var requests = 0
        val fixture =
            AndroidTestModuleFactory(
                InstrumentationRegistry.getInstrumentation()
                    .context,
                makeReportRepository = {
                    MenuReportRepositoryDouble(
                        it,
                    ) {
                        started.complete(
                            Unit,
                        )
                        val count =
                            withContext(
                                NonCancellable,
                            ) {
                                gate.await()
                            }
                        returned.complete(
                            Unit,
                        )
                        count
                    }
                },
            )
        val store = ViewModelStore()
        val model =
            MainRootViewModel(
                fixture.container,
            )
        compose.setContent {}
        compose.runOnIdle {
            store.put(
                "main",
                model,
            )
            model.onAppear { requests++ }
        }
        compose.waitUntil(
            5000,
        ) {
            started.isCompleted
        }
        compose.runOnIdle {
            store.clear()
            gate.complete(
                1,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            returned.isCompleted
        }
        runBlocking {
            delay(
                2200,
            )
        }
        assertEquals(
            0,
            requests,
        )
    }

    @Test
    fun storeReviewFailureIsSilentAndDoesNotRepeatOnAppearance() {
        var requests = 0
        val fixture =
            AndroidTestModuleFactory(
                InstrumentationRegistry.getInstrumentation()
                    .context,
                makeReportRepository = {
                    MenuReportRepositoryDouble(
                        it,
                    ) {
                        1
                    }
                },
            )
        val model =
            MainRootViewModel(
                fixture.container,
            )
        compose.setContent {}
        compose.runOnIdle {
            model.onAppear {
                requests++
                throw IOException()
            }
        }
        compose.waitUntil(
            5000,
        ) {
            requests == 1
        }
        compose.runOnIdle {
            model.onAppear { requests++ }
            assertNull(
                fixture.messager.message.value,
            )
            assertEquals(
                1,
                requests,
            )
        }
    }

    @Test
    fun reviewFactoryReadsCurrentInstallSourceAndSkipsUnknownInstallers() {
        var installer: String? = "ru.vk.store"
        var reads = 0
        val factory =
            StoreReviewFactory(
                InstrumentationRegistry.getInstrumentation()
                    .targetContext,
                com.medical.doglyad.ai.utility.store.StoreFactory {
                    reads++
                    installer
                },
            )
        assertEquals(
            0,
            reads,
        )
        assertTrue(
            factory.make() is RuStoreReview,
        )
        installer = "com.android.vending"
        assertTrue(
            factory.make() is GooglePlayReview,
        )
        installer = "com.android.shell"
        assertNull(
            factory.make(),
        )
        installer = null
        assertNull(
            factory.make(),
        )
        assertEquals(
            4,
            reads,
        )
    }
}
