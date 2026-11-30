package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.network.DServerEventDecoder
import java.io.IOException
import org.junit.Assert.*
import org.junit.Test

class ServerEventDecoderTest constructor() {
    @Test
    fun partialUtf8AndCrLfAreDecodedWithoutLosingText() {
        val decoder = DServerEventDecoder()
        val bytes = "id: 4\r\nevent: snapshot\r\ndata: привет\r\ndata: мир\r\n\r\n".toByteArray()
        val events =
            bytes.flatMap {
                decoder.append(
                    byteArrayOf(
                        it,
                    ),
                )
            }
        assertEquals(
            1,
            events.size,
        )
        assertEquals(
            "4",
            events.single().id,
        )
        assertEquals(
            "snapshot",
            events.single().event,
        )
        assertEquals(
            "привет\nмир",
            events.single().data,
        )
        decoder.finish()
    }

    @Test
    fun eventNameAndIdentityResetAfterDispatch() {
        val decoder = DServerEventDecoder()
        val events =
            decoder.append(
                "id: 4\nevent: snapshot\ndata: first\n\ndata: next\n\n"
                    .toByteArray(),
            )
        assertEquals(
            "message",
            events.last().event,
        )
        assertNull(
            events.last().id,
        )
    }

    @Test
    fun heartbeatDoesNotCreateAnEvent() {
        assertTrue(
            DServerEventDecoder()
                .append(
                    ":heartbeat\n\n".toByteArray(),
                )
                .isEmpty(),
        )
    }

    @Test
    fun incompleteEventFailsAtEndOfStream() {
        val decoder = DServerEventDecoder()
        decoder.append(
            "data: partial\n".toByteArray(),
        )
        try {
            decoder.finish()
            fail(
                "An incomplete event must fail",
            )
        } catch (
        _: IOException,
        ) {}
    }

    @Test
    fun malformedUtf8IsRejected() {
        try {
            DServerEventDecoder()
                .append(
                    byteArrayOf(
                        0xC3.toByte(),
                        0x28,
                        10,
                    ),
                )
            fail()
        } catch (
        _: IOException,
        ) {}
    }

    @Test
    fun oversizedUnterminatedLineIsRejected() {
        try {
            DServerEventDecoder()
                .append(
                    ByteArray(
                        4194305,
                    ) {
                        'x'.code.toByte()
                    },
                )
            fail()
        } catch (
        _: IOException,
        ) {}
    }
}
