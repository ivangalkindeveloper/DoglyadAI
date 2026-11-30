package com.medical.doglyad.ai.tests

import android.os.Bundle
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.lifecycle.Lifecycle
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.manager.*
import com.medical.doglyad.ai.utility.permission.RuntimePermissionController
import kotlinx.coroutines.*
import org.junit.*
import org.junit.Assert.*

class RuntimePermissionInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val scope =
        CoroutineScope(
            SupervisorJob() + Dispatchers.Main.immediate,
        )
    private val controller = RuntimePermissionController()

    @After
    fun cleanup() {
        compose.runOnIdle {
            controller.close()
            scope.cancel()
        }
    }

    @Test
    fun cancellationDoesNotAssignTheOldDialogResultToAnotherPermission() {
        lateinit var registry: PermissionActivityResultRegistry
        lateinit var owner: PermissionLifecycleOwner
        compose.setContent {}
        compose.runOnIdle {
            registry = PermissionActivityResultRegistry()
            owner =
                PermissionLifecycleOwner().also {
                    it.registry.currentState = Lifecycle.State.CREATED
                }
            controller.attach(
                owner,
                registry,
            )
            owner.registry.currentState = Lifecycle.State.STARTED
        }
        val camera =
            scope.async {
                controller.request(
                    "camera",
                )
            }
        compose.waitUntil(
            5000,
        ) {
            registry.requests.size == 1
        }
        camera.cancel()
        val microphone =
            scope.async {
                controller.request(
                    "microphone",
                )
            }
        compose.waitForIdle()
        compose.runOnIdle {
            assertEquals(
                1,
                registry.requests.size,
            )
            registry.dispatchResult(
                registry.requests.first().first,
                true,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            registry.requests.size == 2
        }
        compose.runOnIdle {
            assertEquals(
                "microphone",
                registry.requests.last().second,
            )
            assertFalse(
                microphone.isCompleted,
            )
            registry.dispatchResult(
                registry.requests.last().first,
                false,
            )
        }
        assertFalse(
            runBlocking { microphone.await() },
        )
        assertTrue(
            camera.isCancelled,
        )
    }

    @Test
    fun restoredActivityRegistryDeliversThePendingResultWithoutLaunchingAgain() {
        lateinit var firstRegistry: PermissionActivityResultRegistry
        lateinit var firstOwner: PermissionLifecycleOwner
        compose.setContent {}
        compose.runOnIdle {
            firstRegistry = PermissionActivityResultRegistry()
            firstOwner =
                PermissionLifecycleOwner().also {
                    it.registry.currentState = Lifecycle.State.CREATED
                }
            controller.attach(
                firstOwner,
                firstRegistry,
            )
            firstOwner.registry.currentState = Lifecycle.State.STARTED
        }
        val result =
            scope.async {
                controller.request(
                    "camera",
                )
            }
        compose.waitUntil(
            5000,
        ) {
            firstRegistry.requests.size == 1
        }
        compose.runOnIdle {
            val saved = Bundle()
            firstRegistry.onSaveInstanceState(
                saved,
            )
            controller.detach(
                firstOwner,
            )
            firstOwner.registry.currentState = Lifecycle.State.DESTROYED
            val nextRegistry = PermissionActivityResultRegistry()
            nextRegistry.onRestoreInstanceState(
                saved,
            )
            val nextOwner =
                PermissionLifecycleOwner().also {
                    it.registry.currentState = Lifecycle.State.CREATED
                }
            controller.attach(
                nextOwner,
                nextRegistry,
            )
            nextOwner.registry.currentState = Lifecycle.State.STARTED
            assertTrue(
                nextRegistry.requests.isEmpty(),
            )
            nextRegistry.dispatchResult(
                firstRegistry.requests.single().first,
                true,
            )
        }
        assertTrue(
            runBlocking { result.await() },
        )
    }

    @Test
    fun identicalConcurrentRequestsShareOneDialogAndCloseCancelsWaiters() {
        lateinit var registry: PermissionActivityResultRegistry
        compose.setContent {}
        compose.runOnIdle {
            registry = PermissionActivityResultRegistry()
            val owner =
                PermissionLifecycleOwner().also {
                    it.registry.currentState = Lifecycle.State.CREATED
                }
            controller.attach(
                owner,
                registry,
            )
            owner.registry.currentState = Lifecycle.State.STARTED
        }
        val first =
            scope.async {
                controller.request(
                    "microphone",
                )
            }
        val second =
            scope.async {
                controller.request(
                    "microphone",
                )
            }
        compose.waitUntil(
            5000,
        ) {
            registry.requests.size == 1
        }
        compose.runOnIdle { controller.close() }
        compose.waitUntil(
            5000,
        ) {
            first.isCompleted && second.isCompleted
        }
        assertTrue(
            first.isCancelled,
        )
        assertTrue(
            second.isCancelled,
        )
        assertFalse(
            runBlocking {
                controller.request(
                    "camera",
                )
            },
        )
    }

    @Test
    fun photoPickerDoesNotRequestBroadLibraryPermission() {
        compose.setContent {}
        var requests = 0
        val manager =
            PermissionManager(
                InstrumentationRegistry.getInstrumentation()
                    .targetContext,
            ) {
                requests++
                false
            }
        assertTrue(
            runBlocking {
                manager.isGranted(
                    PermissionType.photoLibrary,
                )
            },
        )
        assertEquals(
            0,
            requests,
        )
    }
}
