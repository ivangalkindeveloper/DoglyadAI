package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.speech.DSpeechSessionGate
import org.junit.Assert.*
import org.junit.Test

class SpeechSessionGateTest constructor() {
    @Test
    fun cancelledSessionCannotPublishIntoTheNextRecording() {
        val gate = DSpeechSessionGate()
        val first =
            checkNotNull(
                gate.start(),
            )
        assertNull(
            gate.start(),
        )
        assertEquals(
            first,
            gate.cancel(),
        )
        val second =
            checkNotNull(
                gate.start(),
            )
        assertFalse(
            gate.acceptsResult(
                first,
            ),
        )
        assertFalse(
            gate.beginFinalization(
                first,
            ),
        )
        assertTrue(
            gate.acceptsResult(
                second,
            ),
        )
        assertTrue(
            gate.beginFinalization(
                second,
            ),
        )
        assertFalse(
            gate.beginFinalization(
                second,
            ),
        )
        assertFalse(
            gate.finish(
                first,
            ),
        )
        assertTrue(
            gate.finish(
                second,
            ),
        )
        assertFalse(
            gate.acceptsResult(
                second,
            ),
        )
        assertFalse(
            gate.finish(
                second,
            ),
        )
        assertFalse(
            gate.isFinalizing,
        )
    }
}
