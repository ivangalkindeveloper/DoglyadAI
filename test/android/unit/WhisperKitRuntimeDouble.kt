package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.speech.*
import kotlinx.coroutines.*

class WhisperKitRuntimeDouble constructor() : DSpeechWhisperKitRuntimeInterface {
    var prepareCount = 0
    private var startCount = 0
    var stopCount = 0
    private var cancelCount = 0
    var failure: Exception? = null
    var preparation: CompletableDeferred<Unit>? = null
    var text = "Вес 70 килограммов"
    var onText: ((String) -> Unit)? = null
    val audio = mutableListOf<ByteArray>()

    override suspend fun prepare(
        onProgress: (DSpeechModelPreparationStatus) -> Unit,
    ) {
        prepareCount++
        onProgress(
            DSpeechModelPreparationStatus.Downloading(
                0.5,
            ),
        )
        preparation?.await()
        failure?.let { throw it }
        onProgress(
            DSpeechModelPreparationStatus.Loading,
        )
    }

    override suspend fun start(
        onText: (String) -> Unit,
    ) {
        startCount++
        this.onText = onText
    }

    override fun transcribe(
        audio: ByteArray,
    ) {
        failure?.let { throw it }
        this.audio.add(
            audio,
        )
        onText?.invoke(
            text,
        )
    }

    override fun stop(): String {
        stopCount++
        failure?.let { throw it }
        return text
    }

    override fun cancel() {
        cancelCount++
    }
}
