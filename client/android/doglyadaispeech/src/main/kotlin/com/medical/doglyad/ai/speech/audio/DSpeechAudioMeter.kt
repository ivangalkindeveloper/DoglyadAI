package com.medical.doglyad.ai.speech

import kotlin.math.sqrt

class DSpeechAudioMeter
constructor(
    private val onLevel: (Float) -> Unit,
) {
    private val lock = Any()
    private var level = 0f
    private var lastPublishUptime = 0L

    fun process(
        buffer: ByteArray,
        count: Int,
    ) {
        if (count < 2) return
        var squares = 0.0
        val samples =
            minOf(
                count,
                buffer.size,
            ) / 2
        if (samples == 0) return
        for (index in 0 until samples) {
            val sample =
                ((buffer[index * 2].toInt() and 0xff) or (buffer[index * 2 + 1].toInt() shl 8))
                    .toShort() / 32768.0
            squares += sample * sample
        }
        val target =
            (sqrt(
                    squares / samples,
                ) * gain)
                .toFloat()
                .coerceIn(
                    0f,
                    1f,
                )
        val now = System.nanoTime()
        val published =
            synchronized(
                lock,
            ) {
                level += (target - level) * smoothing
                if (now - lastPublishUptime < publishIntervalNanos) return
                lastPublishUptime = now
                level
            }
        onLevel(
            published,
        )
    }

    fun reset() {
        synchronized(
            lock,
        ) {
            level = 0f
            lastPublishUptime = 0
        }
        onLevel(
            0f,
        )
    }

    companion object {
        private const val publishIntervalNanos = 50_000_000L
        private const val smoothing = .4f
        private const val gain = 15f
    }
}
