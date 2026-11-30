package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.speech.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

class WhisperKitAudioProcessorDouble constructor() : DSpeechWhisperKitAudioProcessorInterface {
    private val samples =
        Channel<ByteArray>(
            Channel.UNLIMITED,
        )
    var startCount = 0
    private var stopCount = 0
    var cancelCount = 0
    private var failure: Exception? = null

    override val audioSamples
        get() = samples.receiveAsFlow()

    override fun startRecordingLive() {
        startCount++
        failure?.let { throw it }
    }

    override fun stopRecording() {
        stopCount++
        samples.close()
    }

    override fun cancel() {
        cancelCount++
        samples.cancel()
    }

    fun send(
        audio: ByteArray,
    ) {
        check(
            samples
                .trySend(
                    audio,
                )
                .isSuccess,
        )
    }
}
