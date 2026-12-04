package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.application.viewmodel.DraftAutosaver
import com.medical.doglyad.ai.ui.DTextFieldController
import java.io.IOException
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test

@OptIn(
    ExperimentalCoroutinesApi::class,
)
class DraftAutosaverTest constructor() {
    @Test
    fun invalidatedWriteDoesNotBlockLaterDrafts() = runTest {
        val autosaver =
            DraftAutosaver<Int>(
                backgroundScope,
            )
        var attempts = 0
        autosaver.enqueue {
            attempts += 1
            throw CancellationException()
        }
        assertTrue(
            runCatching { autosaver.waitForPendingSave() }.exceptionOrNull()
                is CancellationException,
        )
        autosaver.enqueue { attempts += 1 }
        autosaver.waitForPendingSave()
        assertEquals(
            2,
            attempts,
        )
    }

    @Test
    fun debounceCapturesTheLatestFormAndFlushDoesNotWaitForTheTimer() = runTest {
        val inputTextController = DTextFieldController()
        val saved = mutableListOf<String>()
        val autosaver =
            DraftAutosaver<String>(
                backgroundScope,
            )
        autosaver.start(
            listOf(
                { callback ->
                inputTextController.observeTextChanges { callback() }
            },
                ),
            { inputTextController.text },
            {
                saved.add(
                    it,
                )
            },
            { throw it },
        )
        inputTextController.setText(
            "first",
        )
        advanceTimeBy(
            600,
        )
        inputTextController.setText(
            "second",
        )
        advanceTimeBy(
            600,
        )
        assertTrue(
            saved.isEmpty(),
        )
        autosaver.flush()
        runCurrent()
        assertEquals(
            listOf(
                "second",
            ),
            saved,
        )
        advanceTimeBy(
            1200,
        )
        assertEquals(
            listOf(
                "second",
            ),
            saved,
        )
        autosaver.stop()
    }

    @Test
    fun failedWriteRemainsFirstAndRetryPreservesOrder() = runTest {
        val saved = mutableListOf<String>()
        var isFailure = true
        var failures = 0
        val autosaver =
            DraftAutosaver<String>(
                backgroundScope,
            )
        autosaver.start(
            emptyList(),
            { null },
            {},
            { failures++ },
        )
        autosaver.enqueue {
            if (isFailure)
                throw IOException(
                    "full",
                )
            saved.add(
                "form",
            )
        }
        autosaver.enqueue {
            saved.add(
                "photos",
            )
        }
        runCurrent()
        assertEquals(
            1,
            failures,
        )
        assertTrue(
            saved.isEmpty(),
        )
        try {
            autosaver.waitForPendingSave()
            fail(
                "Write failure must propagate",
            )
        } catch (
        _: IOException,
        ) {}
        isFailure = false
        autosaver.flush()
        autosaver.waitForPendingSave()
        assertEquals(
            listOf(
                "form",
                "photos",
            ),
            saved,
        )
    }

    @Test
    fun stopFlushesPendingEditsAndRetainsTheFailedSnapshotForRetry() = runTest {
        val inputTextController = DTextFieldController()
        var isFailure = true
        val saved = mutableListOf<String>()
        val autosaver =
            DraftAutosaver<String>(
                backgroundScope,
            )
        autosaver.start(
            listOf(
                { callback ->
                inputTextController.observeTextChanges { callback() }
            },
                ),
            { inputTextController.text },
            {
                if (isFailure)
                    throw IOException(
                        "full",
                    )
                saved.add(
                    it,
                )
            },
            {},
        )
        inputTextController.setText(
            "before stop",
        )
        autosaver.stop()
        runCurrent()
        inputTextController.setText(
            "after stop",
        )
        isFailure = false
        autosaver.flush()
        autosaver.waitForPendingSave()
        assertEquals(
            listOf(
                "before stop",
            ),
            saved,
        )
    }

    @Test
    fun formAndPhotoWritesCannotRunConcurrently() = runTest {
        val first = CompletableDeferred<Unit>()
        val events = mutableListOf<String>()
        val autosaver =
            DraftAutosaver<String>(
                backgroundScope,
            )
        autosaver.enqueue {
            events.add(
                "first-start",
            )
            first.await()
            events.add(
                "first-end",
            )
        }
        autosaver.enqueue {
            events.add(
                "second",
            )
        }
        runCurrent()
        assertEquals(
            listOf(
                "first-start",
            ),
            events,
        )
        first.complete(
            Unit,
        )
        autosaver.waitForPendingSave()
        assertEquals(
            listOf(
                "first-start",
                "first-end",
                "second",
            ),
            events,
        )
    }

    @Test
    fun everyEditIsObservedBeforeTheNextFrameAndClosedObserversDoNotReceiveChanges() {
        val inputTextController = DTextFieldController()
        val changes = mutableListOf<String>()
        val observation =
            inputTextController.observeTextChanges {
                changes.add(
                    it,
                )
            }
        inputTextController.setText(
            "typed",
        )
        inputTextController.clear()
        assertEquals(
            listOf(
                "typed",
                "",
            ),
            changes,
        )
        observation.close()
        inputTextController.restoreText(
            "restored",
        )
        assertEquals(
            2,
            changes.size,
        )
    }
}
