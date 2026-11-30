package com.medical.doglyad.ai.tests

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.camera.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class CameraSessionInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()

    @Test
    fun simulatorPublishesOneStatePerTransitionAndRejectsDuplicateCapture() {
        compose.setContent {}
        runBlocking(
            Dispatchers.Main,
        ) {
            val camera = DSimulatorCameraController()
            val states = mutableListOf<DCameraSessionState>()
            val observation =
                launch(
                    start = CoroutineStart.UNDISPATCHED,
                ) {
                    camera.state.collect {
                        states.add(
                            it,
                        )
                    }
                }
            try {
                camera.takePhoto(
                    region(),
                ) {
                    fail(
                        "A stopped session must not capture",
                    )
                }
                camera.startSession()
                camera.startSession()
                yield()
                val result = CompletableDeferred<Result<Bitmap>>()
                camera.takePhoto(
                    region(),
                ) {
                    result.complete(
                        it,
                    )
                }
                camera.takePhoto(
                    region(),
                ) {
                    fail(
                        "An in-flight capture must not be duplicated",
                    )
                }
                val image =
                    withTimeout(
                        3000,
                    ) {
                        result.await().getOrThrow()
                    }
                yield()
                assertTrue(
                    image.width > 0 && image.height > 0,
                )
                assertEquals(
                    1.5,
                    image.width.toDouble() / image.height,
                    .02,
                )
                image.recycle()
                assertEquals(
                    listOf(
                        DCameraSessionState.Stopped,
                        DCameraSessionState.Running,
                        DCameraSessionState.Capturing,
                        DCameraSessionState.Running,
                    ),
                    states,
                )
                camera.stopSession()
                assertEquals(
                    DCameraSessionState.Stopped,
                    camera.state.value,
                )
            } finally {
                camera.stopSession()
                observation.cancelAndJoin()
            }
        }
    }

    @Test
    fun stoppedCaptureCannotCompleteIntoAReopenedSession() {
        compose.setContent {}
        runBlocking(
            Dispatchers.Main,
        ) {
            val camera = DSimulatorCameraController()
            try {
                camera.startSession()
                var oldCallbacks = 0
                camera.takePhoto(
                    region(),
                ) {
                    oldCallbacks++
                }
                camera.stopSession()
                assertEquals(
                    DCameraSessionState.Stopped,
                    camera.state.value,
                )
                camera.startSession()
                val result = CompletableDeferred<Result<Bitmap>>()
                camera.takePhoto(
                    region(),
                ) {
                    result.complete(
                        it,
                    )
                }
                withTimeout(
                        3000,
                    ) {
                        result.await().getOrThrow()
                    }
                    .recycle()
                assertEquals(
                    0,
                    oldCallbacks,
                )
                assertEquals(
                    DCameraSessionState.Running,
                    camera.state.value,
                )
            } finally {
                camera.stopSession()
            }
        }
    }

    @Test
    fun failedCaptureReturnsToRunningAndAllowsRetry() {
        compose.setContent {}
        runBlocking(
            Dispatchers.Main,
        ) {
            val camera = DSimulatorCameraController()
            try {
                camera.startSession()
                val failed = CompletableDeferred<Result<Bitmap>>()
                camera.takePhoto(
                    DCameraCropRegion(
                        Rect.Zero,
                        Size.Zero,
                    ),
                ) {
                    failed.complete(
                        it,
                    )
                }
                assertTrue(
                    withTimeout(
                            3000,
                        ) {
                            failed.await()
                        }
                        .isFailure,
                )
                assertEquals(
                    DCameraSessionState.Running,
                    camera.state.value,
                )
                val retry = CompletableDeferred<Result<Bitmap>>()
                camera.takePhoto(
                    region(),
                ) {
                    retry.complete(
                        it,
                    )
                }
                withTimeout(
                        3000,
                    ) {
                        retry.await().getOrThrow()
                    }
                    .recycle()
            } finally {
                camera.stopSession()
            }
        }
    }

    @Test
    fun deviceControllerDoesNotConfigureOrRunBeforeStart() {
        compose.setContent {}
        compose.runOnIdle {
            val camera =
                DDeviceCameraController(
                    InstrumentationRegistry.getInstrumentation()
                        .targetContext,
                )
            assertEquals(
                DCameraSessionState.Stopped,
                camera.state.value,
            )
            camera.takePhoto(
                region(),
            ) {
                fail(
                    "A stopped device controller must not capture",
                )
            }
            camera.stopSession()
            assertEquals(
                DCameraSessionState.Stopped,
                camera.state.value,
            )
        }
    }

    private fun region(): DCameraCropRegion =
        DCameraCropRegion(
            Rect(
                0f,
                100f,
                300f,
                300f,
            ),
            Size(
                300f,
                500f,
            ),
        )
}
