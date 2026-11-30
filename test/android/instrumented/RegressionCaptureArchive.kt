package com.medical.doglyad.ai.tests

import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.runner.Description
import org.junit.runner.Result
import org.junit.runner.notification.RunListener

class RegressionCaptureArchive constructor() : RunListener() {
    override fun testRunStarted(
        description: Description,
    ) {
        val folder = RegressionCapture.directory()
        check(
            !folder.exists() && folder.mkdirs(),
        ) {
            "Capture directory must belong to a fresh run"
        }
    }

    override fun testRunFinished(
        result: Result,
    ) {
        if (!result.wasSuccessful()) return
        val output =
            File(
                requireNotNull(
                    InstrumentationRegistry.getArguments()
                        .getString(
                            "additionalTestOutputDir",
                        ),
                ),
            )
        check(
            output.isDirectory || output.mkdirs(),
        )
        val temporary =
            File(
                output,
                "doglyad-captures.tmp",
            )
        val archive =
            File(
                output,
                "doglyad-captures.zip",
            )
        val data = RegressionCapture.directory()
        ZipOutputStream(
                temporary.outputStream().buffered(),
            )
            .use { zip ->
                zip.setLevel(
                    0,
                )
                for (file in data.walkTopDown().filter { it.isFile }) {
                    check(
                        file.extension == "png",
                    )
                    zip.putNextEntry(
                        ZipEntry(
                            file.name,
                        ),
                    )
                    file.inputStream().buffered().use {
                        it.copyTo(
                            zip,
                        )
                    }
                    zip.closeEntry()
                }
            }
        check(
            temporary.renameTo(
                archive,
            ),
        )
    }
}
