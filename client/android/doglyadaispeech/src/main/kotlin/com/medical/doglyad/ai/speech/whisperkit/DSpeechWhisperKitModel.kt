package com.medical.doglyad.ai.speech

import android.content.Context
import android.os.Build
import android.os.Process
import android.system.Os
import android.system.OsConstants
import java.io.File
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class DSpeechWhisperKitModel
constructor(
    private val directory: File,
    private val runtime: DSpeechWhisperKitRuntimeInterface,
    private val dispatcher: CoroutineDispatcher =
        Dispatchers.IO,
) {
    private val scope =
        CoroutineScope(
            SupervisorJob() + Dispatchers.Main.immediate,
        )
    private val mutex = Mutex()
    private var preparationTask: Job? = null
    private val inferenceTasks = mutableSetOf<Job>()
    private var isDeletingModel = false
    private val stateValue =
        MutableStateFlow<DSpeechModelPreparationStatus>(
            DSpeechModelPreparationStatus.Checking,
        )

    val state: StateFlow<DSpeechModelPreparationStatus>
        get() = stateValue.asStateFlow()

    val isDownloaded: Boolean
        get() =
            File(
                    directory,
                    "verified.sha256",
                )
                .isFile

    suspend fun deleteDownloadedModel() {
        currentCoroutineContext().ensureActive()
        if (isDeletingModel) throw DSpeechError()
        isDeletingModel = true
        try {
            val preparation = preparationTask
            preparation?.cancel()
            val pending = inferenceTasks.toList()
            pending.forEach { it.cancel() }
            preparation?.join()
            pending.joinAll()
            mutex.withLock {
                withContext(
                    dispatcher,
                ) {
                    runtime.cancel()
                    if (directory.exists() && !directory.deleteRecursively()) throw DSpeechError()
                }
                stateValue.value = DSpeechModelPreparationStatus.Checking
            }
        } finally {
            isDeletingModel = false
        }
    }

    fun prepare() {
        if (
            isDeletingModel ||
                preparationTask != null ||
                stateValue.value == DSpeechModelPreparationStatus.Ready
        )
            return
        stateValue.value = DSpeechModelPreparationStatus.Checking
        preparationTask =
            scope.launch(
                start = CoroutineStart.LAZY,
            ) {
                try {
                    mutex.withLock {
                        withContext(
                            dispatcher,
                        ) {
                            runtime.prepare { stateValue.value = it }
                        }
                        ensureActive()
                        stateValue.value = DSpeechModelPreparationStatus.Ready
                    }
                } catch (
                error: CancellationException,
                ) {
                    withContext(
                        NonCancellable + dispatcher,
                    ) {
                        runCatching { runtime.cancel() }
                    }
                    stateValue.value = DSpeechModelPreparationStatus.Checking
                    throw error
                } catch (
                _: Exception,
                ) {
                    withContext(
                        NonCancellable + dispatcher,
                    ) {
                        runCatching { runtime.cancel() }
                    }
                    stateValue.value = DSpeechModelPreparationStatus.Failed
                } catch (
                _: LinkageError,
                ) {
                    stateValue.value = DSpeechModelPreparationStatus.Failed
                } finally {
                    preparationTask = null
                }
            }
        preparationTask?.start()
    }

    suspend fun load() {
        currentCoroutineContext().ensureActive()
        if (isDeletingModel) throw DSpeechError()
        prepare()
        preparationTask?.join()
        currentCoroutineContext().ensureActive()
        if (isDeletingModel || stateValue.value != DSpeechModelPreparationStatus.Ready)
            throw DSpeechError()
    }

    suspend fun <Result> performInference(
        operation:
            suspend (
                DSpeechWhisperKitRuntimeInterface
            ) -> Result,
    ): Result {
        load()
        val task =
            scope.async(
                start = CoroutineStart.LAZY,
            ) {
                mutex.withLock {
                    ensureActive()
                    if (isDeletingModel) throw DSpeechError()
                    try {
                        operation(
                            runtime,
                        )
                    } finally {
                        withContext(
                            NonCancellable + dispatcher,
                        ) {
                            runtime.cancel()
                        }
                    }
                }
            }
        inferenceTasks.add(
            task,
        )
        try {
            return task.await()
        } finally {
            task.cancel()
            withContext(
                NonCancellable,
            ) {
                task.join()
            }
            inferenceTasks.remove(
                task,
            )
        }
    }

    companion object {
        private var instance: DSpeechWhisperKitModel? = null

        fun shared(
            context: Context,
        ): DSpeechWhisperKitModel =
            instance
                ?: run {
                    val application = context.applicationContext
                    val directory =
                        File(
                            application.filesDir,
                            "argmaxinc/models/openai_whisper-base",
                        )
                    DSpeechWhisperKitModel(
                            directory,
                            DSpeechWhisperKitRuntime(
                                application,
                                directory,
                            ),
                        )
                        .also { instance = it }
                }

        fun isSupported(): Boolean =
            Process.is64Bit() &&
                "arm64-v8a" in Build.SUPPORTED_ABIS &&
                Os.sysconf(
                    OsConstants._SC_PAGESIZE,
                ) == 4096L
    }
}
