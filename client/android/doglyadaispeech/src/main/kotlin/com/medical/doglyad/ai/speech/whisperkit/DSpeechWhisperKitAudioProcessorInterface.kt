package com.medical.doglyad.ai.speech

import kotlinx.coroutines.flow.Flow

interface DSpeechWhisperKitAudioProcessorInterface {
    val audioSamples: Flow<ByteArray>

    fun startRecordingLive()

    fun stopRecording()

    fun cancel()
}
