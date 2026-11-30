package com.medical.doglyad.ai.tests

import android.accessibilityservice.AccessibilityService
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.module.photolibrarypicker.PhotoLibraryPickerRepresentableView
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class NativePhotoPickerInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()

    @Test
    fun cancellingTheActualSystemPickerReturnsAnEmptySelectionOnce() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val picker =
            NativePhotoPickerFixture(
                instrumentation.targetContext,
            )
        val expectedPackage = picker.packageNames
        var calls = 0
        compose.setContent {
            PhotoLibraryPickerRepresentableView(
                1,
            ) { images, isSomeImagesUnavailable ->
                assertTrue(
                    images.isEmpty(),
                )
                assertFalse(
                    isSomeImagesUnavailable,
                )
                calls++
            }
        }
        try {
            compose.waitUntil(
                10000,
            ) {
                instrumentation.uiAutomation.rootInActiveWindow?.packageName?.toString() in
                    expectedPackage
            }
            assertTrue(
                instrumentation.uiAutomation
                    .performGlobalAction(
                        AccessibilityService
                            .GLOBAL_ACTION_BACK,
                    ),
            )
            compose.waitUntil(
                5000,
            ) {
                calls == 1
            }
            compose.waitForIdle()
            assertEquals(
                1,
                calls,
            )
        } finally {
            if (
                instrumentation.uiAutomation.rootInActiveWindow?.packageName?.toString() in
                    expectedPackage
            )
                instrumentation.uiAutomation
                    .performGlobalAction(
                        AccessibilityService
                            .GLOBAL_ACTION_BACK,
                    )
        }
    }
}
