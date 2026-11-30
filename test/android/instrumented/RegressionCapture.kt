package com.medical.doglyad.ai.tests

import android.graphics.Bitmap
import android.os.ParcelFileDescriptor
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File

object RegressionCapture {
    private var isCaptureStatusBarReady = false

    fun directory(): File {
        val arguments = InstrumentationRegistry.getArguments()
        return if (
            arguments.getString(
                "doglyadCaptureArchive",
            ) == "true"
        ) {
            File(
                InstrumentationRegistry.getInstrumentation()
                    .targetContext
                    .cacheDir,
                "doglyad-capture-pngs",
            )
        } else {
            File(
                requireNotNull(
                    arguments.getString(
                        "additionalTestOutputDir",
                    ),
                ),
            )
        }
    }

    fun screenshot(): Bitmap {
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        val isDisposableCapture =
            InstrumentationRegistry.getArguments()
                .getString(
                    "doglyadCapturePixel7",
                ) == "true"
        if (isDisposableCapture && !isCaptureStatusBarReady) {

            val broadcast = "am broadcast -a com.android.systemui.demo -e command"
            for (command in
                listOf(
                    "settings put global sysui_demo_allowed 1",
                    "$broadcast enter",
                    "$broadcast clock -e hhmm 0941",
                    "$broadcast battery -e level 100 -e plugged true",
                    "$broadcast notifications -e visible false",
                )) {
                ParcelFileDescriptor.AutoCloseInputStream(
                        automation.executeShellCommand(
                            command,
                        ),
                    )
                    .bufferedReader()
                    .use { it.readText() }
            }
            automation.waitForIdle(
                100,
                5000,
            )
            isCaptureStatusBarReady = true
        }
        return requireNotNull(
            automation.takeScreenshot(),
        )
    }

    fun save(
        compose: ComposeContentTestRule,
        name: String,
    ) {
        require(
            name.matches(
                Regex(
                    "[A-Za-z0-9_-]+",
                ),
            ),
        )
        compose.waitForIdle()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.waitForIdleSync()
        instrumentation.uiAutomation.waitForIdle(
            100,
            5000,
        )
        val image = screenshot()
        try {
            val directory =
                File(
                    directory(),
                    "regression-check",
                )
            check(
                directory.isDirectory || directory.mkdirs(),
            )
            val destination =
                File(
                    directory,
                    "$name.png",
                )
            check(
                !destination.exists(),
            ) {
                "Duplicate functional capture: $name"
            }
            destination.outputStream().use {
                check(
                    image.compress(
                        Bitmap.CompressFormat.PNG,
                        100,
                        it,
                    ),
                )
            }
        } finally {
            image.recycle()
        }
    }
}
