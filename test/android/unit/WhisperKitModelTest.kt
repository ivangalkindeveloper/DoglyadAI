package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.speech.*
import java.io.IOException
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test

@OptIn(
    ExperimentalCoroutinesApi::class,
)
class WhisperKitModelTest constructor() {
    @Test
    fun preparationIsSharedAndFailureRemainsRetryable() = runTest {
        Dispatchers.setMain(
            StandardTestDispatcher(
                testScheduler,
            ),
        )
        val directory =
            kotlin.io.path
                .createTempDirectory(
                    "whisper-preparation",
                )
                .toFile()
        val runtime = WhisperKitRuntimeDouble()
        val gate = CompletableDeferred<Unit>()
        runtime.preparation = gate
        runtime.failure = IOException()
        val model =
            DSpeechWhisperKitModel(
                directory,
                runtime,
                StandardTestDispatcher(
                    testScheduler,
                ),
            )
        try {
            model.prepare()
            model.prepare()
            runCurrent()
            assertEquals(
                1,
                runtime.prepareCount,
            )
            assertEquals(
                DSpeechModelPreparationStatus.Downloading(
                    0.5,
                ),
                model.state.value,
            )
            gate.complete(
                Unit,
            )
            advanceUntilIdle()
            assertEquals(
                DSpeechModelPreparationStatus.Failed,
                model.state.value,
            )
            runtime.failure = null
            model.prepare()
            advanceUntilIdle()
            assertEquals(
                DSpeechModelPreparationStatus.Ready,
                model.state.value,
            )
            assertEquals(
                2,
                runtime.prepareCount,
            )
            model.prepare()
            advanceUntilIdle()
            assertEquals(
                2,
                runtime.prepareCount,
            )
        } finally {
            model.deleteDownloadedModel()
            directory.deleteRecursively()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun modelDeletionCancelsPreparationAndRemovesOnlyItsDirectory() = runTest {
        Dispatchers.setMain(
            StandardTestDispatcher(
                testScheduler,
            ),
        )
        val root =
            kotlin.io.path
                .createTempDirectory(
                    "whisper-delete",
                )
                .toFile()
        val directory =
            root
                .resolve(
                    "model",
                )
                .apply { mkdirs() }
        directory
            .resolve(
                "partial",
            )
            .writeText(
                "partial model",
            )
        val other =
            root
                .resolve(
                    "unrelated",
                )
                .apply {
                    writeText(
                        "retain",
                    )
                }
        val runtime = WhisperKitRuntimeDouble().apply { preparation = CompletableDeferred() }
        val model =
            DSpeechWhisperKitModel(
                directory,
                runtime,
                StandardTestDispatcher(
                    testScheduler,
                ),
            )
        try {
            model.prepare()
            runCurrent()
            model.deleteDownloadedModel()
            assertEquals(
                DSpeechModelPreparationStatus.Checking,
                model.state.value,
            )
            assertFalse(
                directory.exists(),
            )
            assertEquals(
                "retain",
                other.readText(),
            )
            runtime.preparation?.complete(
                Unit,
            )
            advanceUntilIdle()
            assertEquals(
                DSpeechModelPreparationStatus.Checking,
                model.state.value,
            )
        } finally {
            root.deleteRecursively()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun nativeOperationsAreSerializedAndCancelledWaiterNeverRuns() = runTest {
        Dispatchers.setMain(
            StandardTestDispatcher(
                testScheduler,
            ),
        )
        val directory =
            kotlin.io.path
                .createTempDirectory(
                    "whisper-serial",
                )
                .toFile()
        val runtime = WhisperKitRuntimeDouble()
        val model =
            DSpeechWhisperKitModel(
                directory,
                runtime,
                StandardTestDispatcher(
                    testScheduler,
                ),
            )
        val release = CompletableDeferred<Unit>()
        val calls = mutableListOf<String>()
        try {
            model.prepare()
            advanceUntilIdle()
            val first = async {
                model.performInference {
                    calls.add(
                        "first",
                    )
                    release.await()
                    "first"
                }
            }
            runCurrent()
            val second = async {
                model.performInference {
                    calls.add(
                        "second",
                    )
                    "second"
                }
            }
            runCurrent()
            second.cancel()
            runCurrent()
            assertEquals(
                listOf(
                    "first",
                ),
                calls,
            )
            release.complete(
                Unit,
            )
            first.await()
            second.join()
            assertEquals(
                listOf(
                    "first",
                ),
                calls,
            )
            assertEquals(
                "third",
                model.performInference { "third" },
            )
        } finally {
            model.deleteDownloadedModel()
            directory.deleteRecursively()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun modelDeletionCancelsActiveInferenceBeforeRemovingFiles() = runTest {
        Dispatchers.setMain(
            StandardTestDispatcher(
                testScheduler,
            ),
        )
        val directory =
            kotlin.io.path
                .createTempDirectory(
                    "whisper-active",
                )
                .toFile()
        val runtime = WhisperKitRuntimeDouble()
        val model =
            DSpeechWhisperKitModel(
                directory,
                runtime,
                StandardTestDispatcher(
                    testScheduler,
                ),
            )
        var isCleaned = false
        try {
            model.prepare()
            advanceUntilIdle()
            val inference = async {
                model.performInference {
                    try {
                        awaitCancellation()
                    } finally {
                        isCleaned = true
                    }
                }
            }
            runCurrent()
            model.deleteDownloadedModel()
            inference.join()
            assertTrue(
                isCleaned,
            )
            assertTrue(
                inference.isCancelled,
            )
            assertFalse(
                directory.exists(),
            )
            assertEquals(
                DSpeechModelPreparationStatus.Checking,
                model.state.value,
            )
        } finally {
            directory.deleteRecursively()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun transcriptAssemblyRemovesControlTokensWithoutDiscardingRepeatedSpeech() {
        val result = DSpeechWhisperKitTranscription()
        result.append(
            "<|startoftranscript|><|ru|><|transcribe|><|0.00|>Вес 70<|2.00|>",
        )
        result.append(
            "<|0.00|>Вес 70<|2.00|><|endoftext|>",
        )
        assertEquals(
            "Вес 70 Вес 70",
            result.rawText,
        )
        result.clear()
        result.append(
            "<|en|><|notimestamps|> ",
        )
        assertEquals(
            "",
            result.rawText,
        )
    }
}
