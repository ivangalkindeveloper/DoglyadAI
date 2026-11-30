package com.medical.doglyad.ai.speech

interface DSpeechTOneAudioCaptureInterface {
    fun start()

    suspend fun stop(): ByteArray

    fun cancel()
}
