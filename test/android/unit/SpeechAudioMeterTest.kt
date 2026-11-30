package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.speech.DSpeechAudioMeter
import org.junit.Assert.*
import org.junit.Test

class SpeechAudioMeterTest constructor() {
    @Test
    fun incompleteFramesCannotPoisonTheFollowingLevel() {
        val levels = mutableListOf<Float>()
        val meter = DSpeechAudioMeter {
            levels.add(
                it,
            )
        }
        meter.process(
            byteArrayOf(),
            16,
        )
        meter.process(
            byteArrayOf(
                127,
            ),
            16,
        )
        meter.process(
            byteArrayOf(
                127,
                127,
            ),
            -1,
        )
        assertTrue(
            levels.isEmpty(),
        )
        meter.process(
            byteArrayOf(
                127,
                127,
            ),
            16,
        )
        assertEquals(
            listOf(
                0.4f,
            ),
            levels,
        )
        meter.reset()
        assertEquals(
            0f,
            levels.last(),
        )
        meter.process(
            byteArrayOf(
                0,
                0,
            ),
            2,
        )
        assertEquals(
            0f,
            levels.last(),
        )
    }
}
