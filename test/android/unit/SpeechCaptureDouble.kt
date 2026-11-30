package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.speech.DSpeechTOneAudioCaptureInterface

class SpeechCaptureDouble
constructor(
    private val audio: ByteArray =
        byteArrayOf(
            0,
            1,
            2,
            3,
        ),
) : DSpeechTOneAudioCaptureInterface {
    var startCount = 0
    var stopCount = 0
    private var cancelCount = 0

    override fun start() {
        startCount++
    }

    override suspend fun stop(): ByteArray {
        stopCount++
        return audio
    }

    override fun cancel() {
        cancelCount++
    }
}
