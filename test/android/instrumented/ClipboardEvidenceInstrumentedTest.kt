package com.medical.doglyad.ai.tests

import android.content.ClipData
import android.content.ClipboardManager
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.security.MessageDigest
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Test

class ClipboardEvidenceInstrumentedTest constructor() {
    @Test
    fun readsOnlyTheDoglyadReportOnTheDisposableDevice() {
        val run =
            InstrumentationRegistry.getArguments()
                .getString(
                    "regressionClipboardRun",
                )
        if (run == null) {
            assertEquals(
                checksum(
                    "one\ntwo",
                ),
                checksum(
                    "one\r\ntwo\n",
                ),
            )
            return
        }
        val inst = InstrumentationRegistry.getInstrumentation()
        val context = inst.targetContext
        val nonce =
            UUID.fromString(
                run,
            )
        val phase =
            InstrumentationRegistry.getArguments()
                .getString(
                    "regressionClipboardPhase",
                )
        require(
            context.packageName ==
                "com.medical.doglyad.ai.local",
        )
        require(
            phase == "before" || phase == "after",
        )
        check(
            File(
                    context.cacheDir,
                    "regression-clipboard-$nonce.request",
                )
                .delete(),
        )
        var exact: String? = null
        var observed: String? = null
        ActivityScenario.launch(
                ComponentActivity::class.java,
            )
            .use { scenario ->
                val deadline = SystemClock.elapsedRealtime() + 5000
                while (observed == null && SystemClock.elapsedRealtime() < deadline) {
                    scenario.onActivity { activity ->
                        if (activity.hasWindowFocus()) {
                            val manager =
                                activity.getSystemService(
                                    ClipboardManager::class
                                        .java,
                                )
                            if (phase == "before") {
                                manager.setPrimaryClip(
                                    ClipData.newPlainText(
                                        "Regression",
                                        nonce.toString(),
                                    ),
                                )
                            }
                            val clip =
                                requireNotNull(
                                    manager.primaryClip,
                                )
                            val label = if (phase == "before") "Regression" else "DoglyadAI"
                            require(
                                clip.itemCount == 1 &&
                                    clip.description.label ==
                                        label,
                            )
                            val value =
                                requireNotNull(
                                        clip
                                            .getItemAt(
                                                0,
                                            )
                                            .text,
                                    )
                                    .toString()
                            check(
                                if (phase == "before") value == nonce.toString()
                                else value.isNotBlank(),
                            )
                            observed =
                                checksum(
                                    value,
                                )
                            exact =
                                MessageDigest.getInstance(
                                        "SHA-256",
                                    )
                                    .digest(
                                        value.toByteArray(
                                            Charsets.UTF_8,
                                        ),
                                    )
                                    .joinToString(
                                        "",
                                    ) {
                                        "%02x"
                                            .format(
                                                it,
                                            )
                                    }
                        }
                    }
                    if (observed == null)
                        SystemClock.sleep(
                            50,
                        )
                }
            }
        inst.sendStatus(
            0,
            Bundle().apply {
                putString(
                    "regressionClipboardSha256",
                    requireNotNull(
                        observed,
                    ),
                )
                putString(
                    "regressionClipboardExactSha256",
                    requireNotNull(
                        exact,
                    ),
                )
                if (
                    InstrumentationRegistry.getArguments()
                        .getString(
                            "regressionReportVersions",
                        ) == "true"
                ) {
                    putString(
                        "regressionReportSha256",
                        ReportVersionEvidence.save(
                            context,
                            nonce,
                        ),
                    )
                }
            },
        )
    }

    private fun checksum(
        text: String,
    ): String =
        MessageDigest.getInstance(
                "SHA-256",
            )
            .digest(
                text
                    .replace(
                        "\r\n",
                        "\n",
                    )
                    .trimEnd(
                        '\n',
                    )
                    .toByteArray(
                        Charsets.UTF_8,
                    ),
            )
            .joinToString(
                "",
            ) {
                "%02x"
                    .format(
                        it,
                    )
            }
}
