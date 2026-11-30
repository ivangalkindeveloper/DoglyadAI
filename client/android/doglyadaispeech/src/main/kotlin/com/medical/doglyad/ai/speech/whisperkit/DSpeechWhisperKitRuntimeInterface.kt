package com.medical.doglyad.ai.speech

interface DSpeechWhisperKitRuntimeInterface {
    suspend fun prepare(
        onProgress: (DSpeechModelPreparationStatus) -> Unit,
    )

    suspend fun start(
        onText: (String) -> Unit,
    )

    fun transcribe(
        audio: ByteArray,
    )

    fun stop(): String

    fun cancel()
}
