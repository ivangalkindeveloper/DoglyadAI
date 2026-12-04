package com.medical.doglyad.ai.application.viewmodel

import kotlinx.coroutines.*

class DraftAutosaver<Draft>
constructor(
    private val scope: CoroutineScope,
    private val delay: Long = 1000,
) {
    private val cancellables = mutableListOf<AutoCloseable>()
    private var debounceTask: Job? = null
    private var writeTask: Job? = null
    private val pendingWrites = ArrayDeque<suspend () -> Unit>()
    private var lastError: Throwable? = null
    private var isPendingChangesPresent = false
    private var makeDraft: (() -> Draft?)? = null
    private var saveDraft: (suspend (Draft) -> Unit)? = null
    private var onFailure: ((Throwable) -> Unit)? = null

    fun start(
        publishers: List<((() -> Unit) -> AutoCloseable)>,
        makeDraft: () -> Draft?,
        saveDraft: suspend (Draft) -> Unit,
        onFailure: (Throwable) -> Unit,
    ) {
        stop()
        this.makeDraft = makeDraft
        this.saveDraft = saveDraft
        this.onFailure = onFailure
        publishers.forEach { subscribe ->
            cancellables += subscribe {
                isPendingChangesPresent = true
                debounceTask?.cancel()
                debounceTask =
                    scope.launch {
                        kotlinx.coroutines.delay(
                            delay,
                        )
                        savePendingDraft()
                    }
            }
        }
    }

    fun flush() {
        debounceTask?.cancel()
        debounceTask = null
        savePendingDraft()
        startWritingIfNeeded()
    }

    fun enqueue(
        operation: suspend () -> Unit,
    ) {
        pendingWrites.addLast(
            operation,
        )
        startWritingIfNeeded()
    }

    fun stop() {
        savePendingDraft()
        debounceTask?.cancel()
        debounceTask = null
        cancellables.forEach { it.close() }
        cancellables.clear()
        makeDraft = null
        saveDraft = null
    }

    suspend fun waitForPendingSave() {
        startWritingIfNeeded()
        writeTask?.join()
        lastError?.let { throw it }
    }

    private fun startWritingIfNeeded() {
        if (writeTask != null || pendingWrites.isEmpty()) return
        val task =
            scope.launch(
                start = CoroutineStart.LAZY,
            ) {
                try {
                    while (pendingWrites.isNotEmpty()) {
                        try {
                            ensureActive()
                            pendingWrites.first().invoke()
                            pendingWrites.removeFirst()
                            lastError = null
                        } catch (
                        error: CancellationException,
                        ) {
                            ensureActive()
                            pendingWrites.removeFirst()
                            lastError = error
                        } catch (
                        error: Exception,
                        ) {
                            lastError = error
                            onFailure?.invoke(
                                error,
                            )
                            return@launch
                        }
                    }
                } finally {
                    writeTask = null
                }
            }
        writeTask = task
        task.start()
    }

    private fun savePendingDraft() {
        if (!isPendingChangesPresent) return
        val draft = makeDraft?.invoke() ?: return
        val save = saveDraft ?: return
        isPendingChangesPresent = false
        enqueue {
            save(
                draft,
            )
        }
    }
}
