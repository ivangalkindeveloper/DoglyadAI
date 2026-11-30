package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.speech.*
import kotlinx.coroutines.flow.MutableStateFlow

class SpeechControllerDouble
constructor(
    private val preparation: () -> DSpeechModelPreparationStatus = {
        DSpeechModelPreparationStatus.Ready
    },
) : DSpeechControllerInterface {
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
            DSpeechModelPreparationStatus.Checking,
        )
    override val isTranscriptionRetryAvailable = false
    var finish: suspend () -> DSpeechTranscript? = { null }
    private var cancelCount = 0

    override fun prepareModel() {
        modelPreparationStatus.value = preparation()
    }

    override fun start() {
        lastTranscript.value = null
        recordingStatus.value = DSpeechRecordingStatus.recording
    }

    override suspend fun stop(): DSpeechTranscript? {
        recordingStatus.value = DSpeechRecordingStatus.transcribing
        val transcript = finish()
        lastTranscript.value = transcript
        recordingStatus.value = DSpeechRecordingStatus.stopped
        return transcript
    }

    override fun cancel(): DSpeechTranscript? {
        cancelCount++
        recordingStatus.value = DSpeechRecordingStatus.stopped
        return null
    }

    override fun onInterrupted() {}
}
