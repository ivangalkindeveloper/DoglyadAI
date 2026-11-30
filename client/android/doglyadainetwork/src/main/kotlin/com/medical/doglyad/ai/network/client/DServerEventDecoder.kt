package com.medical.doglyad.ai.network

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction

class DServerEventDecoder constructor() {
    private val buffer = ByteArrayOutputStream()
    private val dataLines = mutableListOf<String>()
    private var event = "message"
    private var id: String? = null
    private var eventBytes = 0
    private val maximumBytes = 4194304

    fun append(
        data: ByteArray,
    ): List<DServerEvent> {
        val events = mutableListOf<DServerEvent>()
        for (byte in data) {
            if (byte.toInt() != 10) {
                if (buffer.size() + eventBytes >= maximumBytes)
                    throw IOException(
                        "SSE event exceeds maximum length",
                    )
                buffer.write(
                    byte.toInt(),
                )
                continue
            }
            val bytes = buffer.toByteArray()
            val decoded =
                Charsets.UTF_8.newDecoder()
                    .onMalformedInput(
                        CodingErrorAction.REPORT,
                    )
                    .onUnmappableCharacter(
                        CodingErrorAction.REPORT,
                    )
                    .decode(
                        ByteBuffer.wrap(
                            bytes,
                        ),
                    )
                    .toString()
            val line =
                decoded.removeSuffix(
                    "\r",
                )
            buffer.reset()
            eventBytes += bytes.size
            if (line.isEmpty()) {
                if (dataLines.isNotEmpty())
                    events.add(
                        DServerEvent(
                            id,
                            event,
                            dataLines.joinToString(
                                "\n",
                            ),
                        ),
                    )
                dataLines.clear()
                event = "message"
                id = null
                eventBytes = 0
            } else if (
                !line.startsWith(
                    ":",
                )
            ) {
                val name =
                    line.substringBefore(
                        ':',
                    )
                val value =
                    line
                        .substringAfter(
                            ':',
                            "",
                        )
                        .removePrefix(
                            " ",
                        )
                when (name) {
                    "data" ->
                        dataLines.add(
                            value,
                        )
                    "event" -> event = value
                    "id" -> id = value
                }
            }
        }
        return events
    }

    fun finish() {
        if (buffer.size() != 0 || dataLines.isNotEmpty())
            throw IOException(
                "Incomplete SSE event",
            )
    }
}
