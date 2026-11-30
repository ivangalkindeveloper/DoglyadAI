package com.medical.doglyad.ai.speech

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.*

@OptIn(
    ExperimentalCoroutinesApi::class,
    DelicateCoroutinesApi::class,
)
class DSpeechTOneAudioCapture
constructor(
    private val context: Context,
    private val meter: DSpeechAudioMeter,
    private val onEnd: (DSpeechCompletion) -> Unit,
) : DSpeechTOneAudioCaptureInterface {
    private val lock = Any()
    private val scope =
        CoroutineScope(
            SupervisorJob() + Dispatchers.IO,
        )
    @Volatile private var recorder: AudioRecord? = null
    @Volatile private var isAccepting = false
    private var recordingTask: Deferred<ByteArray>? = null

    override fun start() {
        check(
            context.checkSelfPermission(
                Manifest.permission.RECORD_AUDIO,
            ) == PackageManager.PERMISSION_GRANTED,
        )
        check(
            recorder == null && recordingTask == null,
        )
        val minimum =
            AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            )
        if (minimum <= 0) throw DSpeechError()
        val size =
            maxOf(
                4096,
                minimum,
            )
        val audio =
            AudioRecord(
                MediaRecorder.AudioSource.VOICE_RECOGNITION,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                size,
            )
        try {
            if (audio.state != AudioRecord.STATE_INITIALIZED || audio.sampleRate != sampleRate)
                throw DSpeechError()
            audio.startRecording()
            if (audio.recordingState != AudioRecord.RECORDSTATE_RECORDING) throw DSpeechError()
        } catch (
        error: Exception,
        ) {
            audio.release()
            throw error
        }
        recorder = audio
        isAccepting = true
        recordingTask =
            scope.async(
                start = CoroutineStart.ATOMIC,
            ) {
                val output = ByteArrayOutputStream()
                val buffer =
                    ByteArray(
                        size,
                    )
                var completion: DSpeechCompletion? = null
                try {
                    while (isActive && isAccepting && recorder === audio) {
                        val count =
                            audio.read(
                                buffer,
                                0,
                                buffer.size,
                                AudioRecord.READ_BLOCKING,
                            )
                        if (count > 0) {
                            val length =
                                minOf(
                                    count,
                                    maxAudioBytes -
                                        output.size(),
                                )
                            output.write(
                                buffer,
                                0,
                                length,
                            )
                            meter.process(
                                buffer,
                                length,
                            )
                            if (output.size() >= maxAudioBytes) {
                                completion = DSpeechCompletion.timedOut
                                break
                            }
                        } else if (isAccepting && recorder === audio) {
                            completion = DSpeechCompletion.failed
                            break
                        }
                    }
                } finally {
                    isAccepting = false
                    synchronized(
                        lock,
                    ) {
                        if (recorder === audio) {
                            recorder = null
                            try {
                                if (audio.recordingState == AudioRecord.RECORDSTATE_RECORDING)
                                    audio.stop()
                            } finally {
                                audio.release()
                            }
                        }
                    }
                    meter.reset()
                    completion?.let(
                        onEnd,
                    )
                }
                output.toByteArray()
            }
    }

    override suspend fun stop(): ByteArray {
        isAccepting = false

        synchronized(
            lock,
        ) {
            recorder?.let { if (it.recordingState == AudioRecord.RECORDSTATE_RECORDING) it.stop() }
        }
        return try {
            recordingTask?.await()
                ?: ByteArray(
                    0,
                )
        } finally {
            recordingTask = null
            scope.cancel()
            meter.reset()
        }
    }

    override fun cancel() {
        isAccepting = false
        synchronized(
            lock,
        ) {
            recorder?.let { if (it.recordingState == AudioRecord.RECORDSTATE_RECORDING) it.stop() }
        }
        recordingTask?.cancel()
        recordingTask = null
        scope.cancel()
        meter.reset()
    }

    companion object {
        private const val sampleRate = 8000
        private const val maxAudioBytes = sampleRate * 2 * 300
    }
}
