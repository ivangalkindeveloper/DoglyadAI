package com.medical.doglyad.ai.tests

import android.os.Build
import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertFalse
import org.junit.Assume.assumeTrue
import org.junit.Test

class NeuralAvailabilityInstrumentedTest constructor() {
    @Test
    fun emulatorWithoutAICoreReportsUnavailableThroughTheFactory() = runBlocking {
        assumeTrue(
            Build.HARDWARE == "ranchu" ||
                Build.HARDWARE == "goldfish",
        )
        val factory =
            DNeuralUltrasoundModelFactory(
                proposalPrompt =
                    "Extract fields according to the schema",
                parameters =
                    DNeuralGenerationParameters(
                        0.0,
                        2048,
                        4096,
                    ),
                parseTranscript = { _, _, _ ->
                    error(
                        "Availability must not contact the server",
                    )
                },
            )
        withTimeout(
            45000,
        ) {
            assertFalse(
                factory.isGeminiNanoAvailable(),
            )
            try {
                factory.model(
                    isGeminiNano = true,
                )
                error(
                    "Unsupported local model selected",
                )
            } catch (
            error: DNeuralModelError,
            ) {
                org.junit.Assert.assertEquals(
                    DNeuralModelError.Code.unavailable,
                    error.code,
                )
            }
        }
    }
}
