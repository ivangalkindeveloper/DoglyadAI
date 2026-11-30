package com.medical.doglyad.ai.utility.mock

import com.medical.doglyad.ai.speech.*
import kotlinx.coroutines.flow.MutableStateFlow

class ScanSpeechTranscriptPreviewController constructor() : DSpeechControllerInterface {
    override val recordingStatus =
        MutableStateFlow(
            DSpeechRecordingStatus.stopped,
        )
    override val text =
        MutableStateFlow<String?>(
            null,
        )
    override val audioMeter =
        MutableStateFlow(
            0f,
        )
    override val lastTranscript =
        MutableStateFlow<DSpeechTranscript?>(
            null,
        )
    override val modelPreparationStatus =
        MutableStateFlow<DSpeechModelPreparationStatus>(
            DSpeechModelPreparationStatus.Ready,
        )
    override val isTranscriptionRetryAvailable = false

    override fun prepareModel() {}

    override fun start() {}

    override suspend fun stop(): DSpeechTranscript? = lastTranscript.value

    override fun cancel(): DSpeechTranscript? = null

    override fun onInterrupted() {}
}
