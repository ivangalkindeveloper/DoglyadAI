package com.medical.doglyad.ai.tests

import androidx.compose.ui.test.junit4.createComposeRule
import com.medical.doglyad.ai.utility.extension.awaitResult
import java.io.IOException
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import ru.rustore.sdk.core.tasks.Task

class RuStoreTaskInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()

    @Test
    fun coroutineBridgeDoesNotBlockMainAndPreservesSuccessFailureAndCancellation() {
        compose.setContent {}
        val scope =
            CoroutineScope(
                SupervisorJob() + Dispatchers.Main.immediate,
            )
        try {
            val (successTask, successProvider) = Task.create<String>()
            val success = scope.async { successTask.awaitResult() }
            compose.runOnIdle {
                assertFalse(
                    success.isCompleted,
                )
                successProvider.setTaskSuccessResult(
                    "completed",
                )
            }
            compose.waitUntil(
                5000,
            ) {
                success.isCompleted
            }
            assertEquals(
                "completed",
                runBlocking { success.await() },
            )
            val (errorTask, errorProvider) = Task.create<String>()
            val error = IOException()
            val failed = scope.async { runCatching { errorTask.awaitResult() } }
            compose.runOnIdle {
                errorProvider.setTaskErrorResult(
                    error,
                )
            }
            compose.waitUntil(
                5000,
            ) {
                failed.isCompleted
            }
            assertSame(
                error,
                runBlocking { failed.await() }
                    .exceptionOrNull(),
            )
            val (cancelTask, cancelProvider) = Task.create<String>()
            var sdkCancellation: Throwable? = null
            cancelTask.addOnCompletionListener { sdkCancellation = it }
            val cancelled = scope.async { cancelTask.awaitResult() }
            compose.runOnIdle { cancelled.cancel() }
            compose.waitUntil(
                5000,
            ) {
                cancelled.isCompleted && sdkCancellation != null
            }
            compose.runOnIdle {
                cancelProvider.setTaskSuccessResult(
                    "late",
                )
            }
            assertTrue(
                cancelled.isCancelled,
            )
        } finally {
            scope.cancel()
        }
    }
}
