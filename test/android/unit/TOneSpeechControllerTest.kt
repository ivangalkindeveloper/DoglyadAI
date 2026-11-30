package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.speech.*
import java.io.IOException
import java.util.Locale
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test

@OptIn(
    ExperimentalCoroutinesApi::class,
)
class TOneSpeechControllerTest constructor() {
    @Test
    fun failedTranscriptionRetainsTheSameAudioForRetryWithoutRecordingAgain() = runTest {
        Dispatchers.setMain(
            StandardTestDispatcher(
                testScheduler,
            ),
        )
        val capture = SpeechCaptureDouble()
        var calls = 0
        val uploaded = mutableListOf<ByteArray>()
        val controller =
            DSpeechControllerTOne(
                Locale.forLanguageTag(
                    "ru",
                ),
                { audio ->
                    uploaded.add(
                        audio,
                    )
                    if (++calls == 1)
                        throw IOException(
                            "Offline",
                        )
                    "Вес 70 килограммов"
                },
                { _, _ -> capture },
            )
        try {
            controller.start()
            assertEquals(
                DSpeechRecordingStatus.recording,
                controller.recordingStatus.value,
            )
            assertEquals(
                DSpeechCompletion.failed,
                controller.stop()?.completion,
            )
            assertTrue(
                controller.isTranscriptionRetryAvailable,
            )
            val result = controller.stop()
            assertEquals(
                "Вес 70 килограммов",
                result?.correctedText,
            )
            assertEquals(
                DSpeechCompletion.finished,
                result?.completion,
            )
            assertFalse(
                controller.isTranscriptionRetryAvailable,
            )
            assertEquals(
                1,
                capture.startCount,
            )
            assertEquals(
                1,
                capture.stopCount,
            )
            assertEquals(
                2,
                uploaded.size,
            )
            assertArrayEquals(
                uploaded[0],
                uploaded[1],
            )
        } finally {
            controller.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun cancellationRejectsAnUncooperativeTransportResponse() = runTest {
        Dispatchers.setMain(
            StandardTestDispatcher(
                testScheduler,
            ),
        )
        val release = CompletableDeferred<Unit>()
        val capture = SpeechCaptureDouble()
        val controller =
            DSpeechControllerTOne(
                Locale.forLanguageTag(
                    "ru",
                ),
                {
                    withContext(
                        NonCancellable,
                    ) {
                        release.await()
                    }
                    "Late patient transcript"
                },
                { _, _ -> capture },
            )
        try {
            controller.start()
            val stop = async { controller.stop() }
            runCurrent()
            controller.cancel()
            release.complete(
                Unit,
            )
            runCurrent()
            assertTrue(
                stop.isCancelled,
            )
            assertNull(
                controller.text.value,
            )
            assertNull(
                controller.lastTranscript.value,
            )
            assertFalse(
                controller.isTranscriptionRetryAvailable,
            )
            assertEquals(
                DSpeechRecordingStatus.stopped,
                controller.recordingStatus.value,
            )
        } finally {
            controller.cancel()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun interruptionPreservesCompletionAndDoesNotRestartMicrophone() = runTest {
        Dispatchers.setMain(
            StandardTestDispatcher(
                testScheduler,
            ),
        )
        val capture = SpeechCaptureDouble()
        val controller =
            DSpeechControllerTOne(
                Locale.forLanguageTag(
                    "ru",
                ),
                { "Вес 70" },
                { _, _ -> capture },
            )
        try {
            controller.start()
            controller.onInterrupted()
            advanceUntilIdle()
            assertEquals(
                DSpeechCompletion.interrupted,
                controller.lastTranscript.value?.completion,
            )
            assertEquals(
                1,
                capture.startCount,
            )
            assertEquals(
                1,
                capture.stopCount,
            )
            assertEquals(
                DSpeechRecordingStatus.stopped,
                controller.recordingStatus.value,
            )
        } finally {
            controller.cancel()
            Dispatchers.resetMain()
        }
    }
}
