package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.speech.*
import java.io.File
import java.io.IOException
import java.util.Locale
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test

@OptIn(
    ExperimentalCoroutinesApi::class,
)
class WhisperKitSpeechControllerTest constructor() {
    private val localization =
        DSpeechLexiconLocalization(
            "не",
            "лев",
            "прав",
            emptyMap(),
            emptyMap(),
            "",
            emptyMap(),
            "(?!)",
        )

    @Test
    fun transcriptionFlushesAudioAndKeepsUncalibratedConfidenceEmpty() = runTest {
        Dispatchers.setMain(
            StandardTestDispatcher(
                testScheduler,
            ),
        )
        val runtime = WhisperKitRuntimeDouble()
        val audio = WhisperKitAudioProcessorDouble()
        val directory = createTempDirectory()
        val store =
            DSpeechWhisperKitModel(
                directory,
                runtime,
                StandardTestDispatcher(
                    testScheduler,
                ),
            )
        val controller =
            DSpeechControllerWhisperKit(
                Locale.forLanguageTag(
                    "ru",
                ),
                emptyList(),
                localization,
                store,
                { _, _ -> audio },
                StandardTestDispatcher(
                    testScheduler,
                ),
            )
        try {
            controller.start()
            assertEquals(
                0,
                audio.startCount,
            )
            controller.prepareModel()
            advanceUntilIdle()
            assertEquals(
                DSpeechModelPreparationStatus.Ready,
                controller.modelPreparationStatus.value,
            )
            controller.start()
            runCurrent()
            controller.start()
            assertEquals(
                1,
                audio.startCount,
            )
            audio.send(
                byteArrayOf(
                    1,
                    0,
                    2,
                    0,
                ),
            )
            runCurrent()
            assertEquals(
                runtime.text,
                controller.text.value,
            )
            val result = controller.stop()
            assertEquals(
                DSpeechEngine.whisperKit,
                result?.engine,
            )
            assertEquals(
                DSpeechCompletion.finished,
                result?.completion,
            )
            assertEquals(
                runtime.text,
                result?.rawText,
            )
            assertTrue(
                result!!.confidenceSpans.isEmpty(),
            )
            assertTrue(
                result.decodingSpans.isEmpty(),
            )
            assertEquals(
                1,
                runtime.stopCount,
            )
            assertArrayEquals(
                byteArrayOf(
                    1,
                    0,
                    2,
                    0,
                ),
                runtime.audio.single(),
            )
        } finally {
            controller.cancel()
            directory.deleteRecursively()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun cancellationRejectsOldTextAndAllowsANewSession() = runTest {
        Dispatchers.setMain(
            StandardTestDispatcher(
                testScheduler,
            ),
        )
        val runtime = WhisperKitRuntimeDouble()
        val captures = mutableListOf<WhisperKitAudioProcessorDouble>()
        val directory = createTempDirectory()
        val store =
            DSpeechWhisperKitModel(
                directory,
                runtime,
                StandardTestDispatcher(
                    testScheduler,
                ),
            )
        val controller =
            DSpeechControllerWhisperKit(
                Locale.ENGLISH,
                emptyList(),
                localization,
                store,
                { _, _ ->
                    WhisperKitAudioProcessorDouble().also {
                        captures.add(
                            it,
                        )
                    }
                },
                StandardTestDispatcher(
                    testScheduler,
                ),
            )
        try {
            controller.prepareModel()
            advanceUntilIdle()
            controller.start()
            runCurrent()
            val oldCallback = runtime.onText
            controller.cancel()
            controller.start()
            runCurrent()
            oldCallback?.invoke(
                "Stale transcript",
            )
            runCurrent()
            assertNull(
                controller.text.value,
            )
            assertNull(
                controller.lastTranscript.value,
            )
            assertEquals(
                DSpeechRecordingStatus.recording,
                controller.recordingStatus.value,
            )
            assertEquals(
                2,
                captures.size,
            )
            assertTrue(
                captures.first().cancelCount > 0,
            )
            assertEquals(
                DSpeechCompletion.finished,
                controller.stop()?.completion,
            )
        } finally {
            controller.cancel()
            advanceUntilIdle()
            directory.deleteRecursively()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun interruptedRecordingPreservesPartialTextAndCompletion() = runTest {
        Dispatchers.setMain(
            StandardTestDispatcher(
                testScheduler,
            ),
        )
        val runtime = WhisperKitRuntimeDouble()
        val audio = WhisperKitAudioProcessorDouble()
        val directory = createTempDirectory()
        val store =
            DSpeechWhisperKitModel(
                directory,
                runtime,
                StandardTestDispatcher(
                    testScheduler,
                ),
            )
        val controller =
            DSpeechControllerWhisperKit(
                Locale.ENGLISH,
                emptyList(),
                localization,
                store,
                { _, _ -> audio },
                StandardTestDispatcher(
                    testScheduler,
                ),
            )
        try {
            controller.prepareModel()
            advanceUntilIdle()
            controller.start()
            runCurrent()
            audio.send(
                byteArrayOf(
                    0,
                    0,
                ),
            )
            runCurrent()
            controller.onInterrupted()
            advanceUntilIdle()
            assertEquals(
                DSpeechCompletion.interrupted,
                controller.lastTranscript.value?.completion,
            )
            assertEquals(
                runtime.text,
                controller.lastTranscript.value?.rawText,
            )
            assertFalse(
                controller.lastTranscript.value!!.isFinal,
            )
            assertEquals(
                1,
                audio.startCount,
            )
        } finally {
            controller.cancel()
            directory.deleteRecursively()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun failedFinalizationRetainsPartialTextWithoutDeclaringSuccess() = runTest {
        Dispatchers.setMain(
            StandardTestDispatcher(
                testScheduler,
            ),
        )
        val runtime = WhisperKitRuntimeDouble()
        val audio = WhisperKitAudioProcessorDouble()
        val directory = createTempDirectory()
        val store =
            DSpeechWhisperKitModel(
                directory,
                runtime,
                StandardTestDispatcher(
                    testScheduler,
                ),
            )
        val controller =
            DSpeechControllerWhisperKit(
                Locale.ENGLISH,
                emptyList(),
                localization,
                store,
                { _, _ -> audio },
                StandardTestDispatcher(
                    testScheduler,
                ),
            )
        try {
            controller.prepareModel()
            advanceUntilIdle()
            controller.start()
            runCurrent()
            audio.send(
                byteArrayOf(
                    0,
                    0,
                ),
            )
            runCurrent()
            runtime.failure =
                IOException(
                    "Decoder failed",
                )
            val result = controller.stop()
            assertEquals(
                DSpeechCompletion.failed,
                result?.completion,
            )
            assertEquals(
                runtime.text,
                result?.rawText,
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
            directory.deleteRecursively()
            Dispatchers.resetMain()
        }
    }

    private fun createTempDirectory(): File =
        kotlin.io.path
            .createTempDirectory(
                "whisper-model-test",
            )
            .toFile()
}
