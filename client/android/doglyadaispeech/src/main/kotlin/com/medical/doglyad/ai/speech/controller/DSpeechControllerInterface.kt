package com.medical.doglyad.ai.speech

import kotlinx.coroutines.flow.StateFlow

interface DSpeechControllerInterface {
    val recordingStatus: StateFlow<DSpeechRecordingStatus>
    val text: StateFlow<String?>
    val audioMeter: StateFlow<Float>
    val lastTranscript: StateFlow<DSpeechTranscript?>
    val modelPreparationStatus: StateFlow<DSpeechModelPreparationStatus>
    val isTranscriptionRetryAvailable: Boolean

    fun prepareModel()

    fun start()

    suspend fun stop(): DSpeechTranscript?

    fun cancel(): DSpeechTranscript?

    fun onInterrupted()
}
