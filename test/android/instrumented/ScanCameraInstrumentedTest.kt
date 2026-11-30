package com.medical.doglyad.ai.tests

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.analytics.AnalyticsManager
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.scancamera.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ScanCameraInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()

    @Test
    fun oneCaptureRetainsOriginalAndThumbnailAndClosesAtTheLimit() {
        val events = mutableListOf<Map<String, Any>>()
        val fixture =
            AndroidTestModuleFactory(
                InstrumentationRegistry.getInstrumentation()
                    .context,
                analytics =
                    AnalyticsManager(
                        logEvent = { _, values ->
                            events.add(
                                values,
                            )
                        },
                    ),
            )
        val camera = CameraControllerDouble()
        var photos = emptyList<UltrasoundExaminationScanPhoto>()
        val model =
            ScanCameraViewModel(
                arguments =
                    ScanCameraArguments(
                        camera,
                        { photos },
                        { photos = it },
                        1,
                    ),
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
            )
        compose.setContent {}
        compose.runOnIdle {
            model.onCameraAppear()
            model.onCameraAppear()
            model.updatePreviewFrame(
                Rect(
                    10f,
                    20f,
                    310f,
                    620f,
                ),
            )
            model.updateCaptureFrame(
                Rect(
                    10f,
                    220f,
                    310f,
                    420f,
                ),
            )
            model.onTapCapture()
            model.onTapCapture()
            assertEquals(
                1,
                camera.starts,
            )
            assertEquals(
                1,
                camera.captures,
            )
            assertEquals(
                1,
                events.count {
                    it["button"] == "scan_capture"
                },
            )
            assertEquals(
                0L,
                events
                    .single { it["button"] == "scan_capture" }[
                        "item_count"],
            )
            assertEquals(
                Rect(
                    0f,
                    200f,
                    300f,
                    400f,
                ),
                camera.region?.rect,
            )
            camera.complete(
                Result.success(
                    Bitmap.createBitmap(
                        600,
                        400,
                        Bitmap.Config.ARGB_8888,
                    ),
                ),
            )
        }
        compose.waitUntil(
            10000,
        ) {
            photos.size == 1 && camera.stops > 0
        }
        val photo = photos.single()
        val bytes =
            Base64.decode(
                photo.data,
                Base64.DEFAULT,
            )
        val image =
            BitmapFactory.decodeByteArray(
                bytes,
                0,
                bytes.size,
            )
        assertEquals(
            600,
            image.width,
        )
        assertEquals(
            400,
            image.height,
        )
        image.recycle()
        val thumbnailBytes =
            Base64.decode(
                photo.thumbnailData,
                Base64.DEFAULT,
            )
        val thumbnail =
            BitmapFactory.decodeByteArray(
                thumbnailBytes,
                0,
                thumbnailBytes.size,
            )
        assertEquals(
            192,
            thumbnail.width,
        )
        assertEquals(
            128,
            thumbnail.height,
        )
        thumbnail.recycle()
        compose.runOnIdle { model.onDisappear() }
    }

    @Test
    fun closedCameraDiscardsALateCaptureAndRecyclesItsBitmap() {
        val fixture =
            AndroidTestModuleFactory(
                InstrumentationRegistry.getInstrumentation()
                    .context,
            )
        val camera = CameraControllerDouble()
        var photos = emptyList<UltrasoundExaminationScanPhoto>()
        val model =
            ScanCameraViewModel(
                arguments =
                    ScanCameraArguments(
                        camera,
                        { photos },
                        { photos = it },
                        6,
                    ),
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
            )
        compose.setContent {}
        compose.runOnIdle {
            model.onCameraAppear()
            model.updatePreviewFrame(
                Rect(
                    0f,
                    0f,
                    300f,
                    600f,
                ),
            )
            model.updateCaptureFrame(
                Rect(
                    0f,
                    200f,
                    300f,
                    400f,
                ),
            )
            model.onTapCapture()
            model.onTapBack()
            val image =
                Bitmap.createBitmap(
                    300,
                    200,
                    Bitmap.Config.ARGB_8888,
                )
            camera.complete(
                Result.success(
                    image,
                ),
            )
            assertTrue(
                image.isRecycled,
            )
            assertTrue(
                photos.isEmpty(),
            )
            model.onDisappear()
        }
    }

    @Test
    fun failedCaptureRestoresTheSameReadyScreenForRetry() {
        val fixture =
            AndroidTestModuleFactory(
                InstrumentationRegistry.getInstrumentation()
                    .context,
            )
        val camera = CameraControllerDouble()
        val model =
            ScanCameraViewModel(
                arguments =
                    ScanCameraArguments(
                        camera,
                        { emptyList() },
                        {},
                        6,
                    ),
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
            )
        compose.setContent {}
        compose.runOnIdle {
            model.onCameraAppear()
            model.updatePreviewFrame(
                Rect(
                    0f,
                    0f,
                    300f,
                    600f,
                ),
            )
            model.updateCaptureFrame(
                Rect(
                    0f,
                    200f,
                    300f,
                    400f,
                ),
            )
            model.onTapCapture()
            camera.complete(
                Result.failure(
                    java.io.IOException(
                        "Synthetic capture failure",
                    ),
                ),
            )
            assertTrue(
                model.state.value is ScanCameraReadyState,
            )
            model.onTapCapture()
            assertEquals(
                2,
                camera.captures,
            )
            model.onDisappear()
        }
    }
}
