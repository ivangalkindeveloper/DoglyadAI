package com.medical.doglyad.ai.speech

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

class DSpeechWhisperKitAudioProcessor
constructor(
    private val context: Context,
    private val meter: DSpeechAudioMeter,
    private val onEnd: (DSpeechCompletion) -> Unit,
) : DSpeechWhisperKitAudioProcessorInterface {
    private val lock = Any()
    private val scope =
        CoroutineScope(
            SupervisorJob() + Dispatchers.IO,
        )
    private val samples =
        Channel<ByteArray>(
            Channel.UNLIMITED,
        )
    @Volatile private var recorder: AudioRecord? = null
    @Volatile private var isRecording = false

    override val audioSamples: Flow<ByteArray>
        get() = samples.receiveAsFlow()

    @OptIn(
        ExperimentalCoroutinesApi::class,
        DelicateCoroutinesApi::class,
    )
    override fun startRecordingLive() {
        check(
            context.checkSelfPermission(
                Manifest.permission.RECORD_AUDIO,
            ) == PackageManager.PERMISSION_GRANTED,
        )
        check(
            recorder == null && !samples.isClosedForSend,
        )
        val minimum =
            AudioRecord.getMinBufferSize(
                16000,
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
                16000,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                size,
            )
        try {
            if (audio.state != AudioRecord.STATE_INITIALIZED || audio.sampleRate != 16000)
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
        isRecording = true
        scope.launch(
            start = CoroutineStart.ATOMIC,
        ) {
            val buffer =
                ByteArray(
                    size,
                )
            var received = 0
            var completion: DSpeechCompletion? = null
            try {
                while (isActive && isRecording) {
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
                                16000 * 2 * 300 - received,
                            )
                        if (length % 2 != 0) throw DSpeechError()
                        meter.process(
                            buffer,
                            length,
                        )
                        samples.send(
                            buffer.copyOf(
                                length,
                            ),
                        )
                        received += length
                        if (received == 16000 * 2 * 300) {
                            completion = DSpeechCompletion.timedOut
                            break
                        }
                    } else if (isRecording) {
                        completion = DSpeechCompletion.failed
                        break
                    }
                }
            } catch (
            error: CancellationException,
            ) {
                throw error
            } catch (
            _: Exception,
            ) {
                completion = DSpeechCompletion.failed
            } finally {
                isRecording = false
                synchronized(
                    lock,
                ) {
                    recorder = null
                    try {
                        if (audio.recordingState == AudioRecord.RECORDSTATE_RECORDING) audio.stop()
                    } finally {
                        audio.release()
                    }
                }
                meter.reset()
                completion?.let(
                    onEnd,
                )
                samples.close()
            }
        }
    }

    override fun stopRecording() {
        isRecording = false
        synchronized(
            lock,
        ) {
            recorder?.let { if (it.recordingState == AudioRecord.RECORDSTATE_RECORDING) it.stop() }
        }
    }

    override fun cancel() {
        stopRecording()
        samples.cancel()
        scope.cancel()
        meter.reset()
    }
}
