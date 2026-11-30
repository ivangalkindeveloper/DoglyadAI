package com.medical.doglyad.ai.tests

import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.lifecycle.ViewModelStore
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.router.SheetType
import com.medical.doglyad.ai.camera.DCameraImageDecoder
import com.medical.doglyad.ai.module.photolibrarypicker.*
import java.io.File
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class PhotoLibraryPickerInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()

    @Test
    fun realImageLoadingPreservesSelectionOrderAndReportsPartialFailure() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory =
            File(
                    context.cacheDir,
                    "picker-test",
                )
                .apply { mkdirs() }
        val sources =
            listOf(
                    Color.RED,
                    Color.BLUE,
                )
                .mapIndexed { index, color ->
                    File(
                            directory,
                            "$index.png",
                        )
                        .also { file ->
                            val bitmap =
                                Bitmap.createBitmap(
                                    4,
                                    3,
                                    Bitmap.Config.ARGB_8888,
                                )
                            bitmap.eraseColor(
                                color,
                            )
                            file.outputStream().use {
                                assertTrue(
                                    bitmap.compress(
                                        Bitmap.CompressFormat
                                            .PNG,
                                        100,
                                        it,
                                    ),
                                )
                            }
                            bitmap.recycle()
                        }
                }
        var result: List<Bitmap>? = null
        var isPartial = false
        val store = ViewModelStore()
        val coordinator =
            PhotoLibraryPickerCoordinator(
                DCameraImageDecoder(
                    context,
                )::decode,
            ) { images, isUnavailable ->
                result = images
                isPartial = isUnavailable
            }
        compose.setContent {}
        try {
            compose.runOnIdle {
                store.put(
                    "picker",
                    coordinator,
                )
                coordinator.loadSelection(
                    listOf(
                        Uri.fromFile(
                            sources[1],
                        ),
                        Uri.fromFile(
                            File(
                                directory,
                                "absent.png",
                            ),
                        ),
                        Uri.fromFile(
                            sources[0],
                        ),
                    ),
                )
            }
            compose.waitUntil(
                5000,
            ) {
                result != null
            }
            assertTrue(
                isPartial,
            )
            assertEquals(
                listOf(
                    Color.BLUE,
                    Color.RED,
                ),
                result!!.map {
                    it.getPixel(
                        0,
                        0,
                    )
                },
            )
        } finally {
            compose.runOnIdle { store.clear() }
            result?.forEach(
                Bitmap::recycle,
            )
            directory.deleteRecursively()
        }
    }

    @Test
    fun cancelledNativeLoadingRecyclesImagesAndDoesNotCompleteTheDismissedModule() {
        val gate = CompletableDeferred<Unit>()
        val started = CompletableDeferred<Unit>()
        val returned = CompletableDeferred<Unit>()
        val image =
            Bitmap.createBitmap(
                2,
                2,
                Bitmap.Config.ARGB_8888,
            )
        var calls = 0
        var reads = 0
        val store = ViewModelStore()
        val coordinator =
            PhotoLibraryPickerCoordinator(
                {
                reads++
                started.complete(
                    Unit,
                )
                withContext(
                    NonCancellable,
                ) {
                    gate.await()
                }
                returned.complete(
                    Unit,
                )
                image
            },
                ) { _, _ ->
                calls++
            }
        compose.setContent {}
        compose.runOnIdle {
            store.put(
                "picker",
                coordinator,
            )
            coordinator.loadSelection(
                listOf(
                    Uri.parse(
                        "content://test/1",
                    ),
                ),
            )
            coordinator.loadSelection(
                listOf(
                    Uri.parse(
                        "content://test/2",
                    ),
                ),
            )
        }
        compose.waitUntil(
            5000,
        ) {
            started.isCompleted
        }
        compose.runOnIdle {
            store.clear()
            gate.complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            returned.isCompleted && image.isRecycled
        }
        assertEquals(
            1,
            reads,
        )
        assertEquals(
            0,
            calls,
        )
    }

    @Test
    fun completionDismissesBeforeCallbackAndRecordsOnlyCount() {
        val events = mutableListOf<Pair<String, Map<String, Any>>>()
        val fixture =
            AndroidTestModuleFactory(
                InstrumentationRegistry.getInstrumentation()
                    .context,
                analytics =
                    AnalyticsManager(
                        logEvent = { name, parameters ->
                            events += name to parameters
                        },
                    ),
            )
        val image =
            Bitmap.createBitmap(
                2,
                2,
                Bitmap.Config.ARGB_8888,
            )
        var received: List<Bitmap>? = null
        val model =
            PhotoLibraryPickerViewModel(
                arguments =
                    PhotoLibraryPickerArguments(
                        4,
                    ) {
                        assertNull(
                            fixture.router.sheet,
                        )
                        received = it
                    },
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
        try {
            compose.runOnIdle {
                model.coordinator.sheet(
                    SheetType.photoLibraryPicker,
                )
                model.onComplete(
                    listOf(
                        image,
                    ),
                    true,
                )
                assertSame(
                    image,
                    received!!.single(),
                )
                assertNotNull(
                    fixture.messager.message.value,
                )
                assertEquals(
                    listOf(
                        AnalyticsEvent.buttonTapped.rawValue to
                            mapOf(
                                AnalyticsParameter.button.rawValue to
                                    AnalyticsButton.photoLibraryComplete
                                        .rawValue,
                                AnalyticsParameter.itemCount.rawValue to
                                    1L,
                            ),
                    ),
                    events,
                )
            }
        } finally {
            image.recycle()
        }
    }

    @Test
    fun cancelledPickerReturnsAnEmptySelectionWithoutAnError() {
        val events = mutableListOf<Map<String, Any>>()
        val fixture =
            AndroidTestModuleFactory(
                InstrumentationRegistry.getInstrumentation()
                    .context,
                analytics =
                    AnalyticsManager(
                        logEvent = { _, parameters ->
                            events += parameters
                        },
                    ),
            )
        var calls = 0
        val model =
            PhotoLibraryPickerViewModel(
                arguments =
                    PhotoLibraryPickerArguments(
                        1,
                    ) {
                        assertNull(
                            fixture.router.sheet,
                        )
                        assertTrue(
                            it.isEmpty(),
                        )
                        calls++
                    },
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
            model.coordinator.sheet(
                SheetType.photoLibraryPicker,
            )
            model.onComplete(
                emptyList(),
                false,
            )
            assertEquals(
                1,
                calls,
            )
            assertNull(
                fixture.messager.message.value,
            )
            assertEquals(
                AnalyticsButton.photoLibraryCancel.rawValue,
                events
                    .single()[
                        AnalyticsParameter.button.rawValue],
            )
        }
    }
}
