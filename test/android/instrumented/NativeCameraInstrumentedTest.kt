package com.medical.doglyad.ai.tests

import android.Manifest
import android.graphics.Bitmap
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.camera.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class NativeCameraInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()

    @Test
    fun cameraXReturnsTheSameThreeByTwoAreaAsThePreviewFrame() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        instrumentation.uiAutomation.grantRuntimePermission(
            context.packageName,
            Manifest.permission.CAMERA,
        )
        val camera =
            DCameraControllerFactory.make(
                context,
            )
        var size = Size.Zero
        var result: Result<Bitmap>? = null
        compose.setContent {
            DCameraView(
                camera,
                Modifier.fillMaxSize().onSizeChanged {
                    size =
                        Size(
                            it.width.toFloat(),
                            it.height.toFloat(),
                        )
                },
            )
        }
        try {
            compose.runOnIdle { camera.startSession() }
            compose.waitUntil(
                20000,
            ) {
                camera.state.value == DCameraSessionState.Running ||
                    camera.state.value is DCameraSessionState.Failed
            }
            (camera.state.value as? DCameraSessionState.Failed)?.error?.let {
                throw AssertionError(
                    "Native camera failed",
                    it,
                )
            }
            compose.runOnIdle {
                assertTrue(
                    size.width > 0f &&
                        size.height > size.width,
                )
                val height = size.width * 2f / 3f
                val top = (size.height - height) / 2
                camera.takePhoto(
                    DCameraCropRegion(
                        Rect(
                            0f,
                            top,
                            size.width,
                            top + height,
                        ),
                        size,
                    ),
                ) {
                    result = it
                }
                assertEquals(
                    DCameraSessionState.Capturing,
                    camera.state.value,
                )
            }
            compose.waitUntil(
                20000,
            ) {
                result != null
            }
            val bitmap =
                requireNotNull(
                        result,
                    )
                    .getOrThrow()
            assertEquals(
                1.5,
                bitmap.width.toDouble() / bitmap.height,
                .015,
            )
            assertTrue(
                bitmap.width > 128,
            )
            bitmap.recycle()
            assertEquals(
                DCameraSessionState.Running,
                camera.state.value,
            )
        } finally {
            compose.runOnIdle {
                camera.stopSession()
                assertEquals(
                    DCameraSessionState.Stopped,
                    camera.state.value,
                )
            }
        }
    }
}
