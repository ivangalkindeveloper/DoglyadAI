package com.medical.doglyad.ai.speech

import android.content.Context
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class DSpeechControllerTOne
constructor(
    private val locale: Locale,
    private val transcribe: suspend (ByteArray) -> String,
    private val makeCapture:
        (
            DSpeechAudioMeter, (DSpeechCompletion) -> Unit,
        ) -> DSpeechTOneAudioCaptureInterface,
) : DSpeechControllerInterface {
    private val scope =
        CoroutineScope(
            SupervisorJob() + Dispatchers.Main.immediate,
        )
    private var capture: DSpeechTOneAudioCaptureInterface? = null
    private var pendingAudio: ByteArray? = null
    private var sessionID: UUID? = null
    private var completion = DSpeechCompletion.finished
    private var transcriptionTask: Deferred<String>? = null
    private val recordingStatusValue =
        MutableStateFlow(
            DSpeechRecordingStatus.stopped,
        )
    private val textValue =
        MutableStateFlow<String?>(
            null,
        )
    private val audioMeterValue =
        MutableStateFlow(
            0f,
        )
    private val lastTranscriptValue =
        MutableStateFlow<DSpeechTranscript?>(
            null,
        )
    private val modelPreparationStatusValue =
        MutableStateFlow<DSpeechModelPreparationStatus>(
            DSpeechModelPreparationStatus.Ready,
        )

    constructor(
        context: Context,
        locale: Locale,
        transcribe: suspend (ByteArray) -> String,
    ) : this(
        locale,
        transcribe,
        { meter, onEnd ->
            DSpeechTOneAudioCapture(
                context.applicationContext,
                meter,
                onEnd,
            )
        },
    )

    override val recordingStatus: StateFlow<DSpeechRecordingStatus>
        get() = recordingStatusValue.asStateFlow()

    override val text: StateFlow<String?>
        get() = textValue.asStateFlow()

    override val audioMeter: StateFlow<Float>
        get() = audioMeterValue.asStateFlow()

    override val lastTranscript: StateFlow<DSpeechTranscript?>
        get() = lastTranscriptValue.asStateFlow()

    override val modelPreparationStatus: StateFlow<DSpeechModelPreparationStatus>
        get() = modelPreparationStatusValue.asStateFlow()

    override val isTranscriptionRetryAvailable: Boolean
        get() = pendingAudio != null && recordingStatusValue.value == DSpeechRecordingStatus.stopped

    override fun prepareModel() {}

    override fun start() {
        if (recordingStatusValue.value != DSpeechRecordingStatus.stopped) return
        cancel()
        val id = UUID.randomUUID()
        sessionID = id
        completion = DSpeechCompletion.finished
        recordingStatusValue.value = DSpeechRecordingStatus.preparing
        val meter = DSpeechAudioMeter { level ->
            scope.launch {
                if (
                    sessionID == id &&
                        recordingStatusValue.value == DSpeechRecordingStatus.recording
                )
                    audioMeterValue.value = level
            }
        }
        val capture =
            makeCapture(
                meter,
            ) { completion ->
                scope.launch {
                    if (
                        sessionID == id &&
                            recordingStatusValue.value == DSpeechRecordingStatus.recording
                    ) {
                        this@DSpeechControllerTOne.completion = completion
                        stop()
                    }
                }
            }
        this.capture = capture
        try {
            capture.start()
            recordingStatusValue.value = DSpeechRecordingStatus.recording
        } catch (
        _: Exception,
        ) {
            capture.cancel()
            this.capture = null
            lastTranscriptValue.value =
                result(
                    "",
                    DSpeechCompletion.failed,
                )
            recordingStatusValue.value = DSpeechRecordingStatus.stopped
        }
    }

    override suspend fun stop(): DSpeechTranscript? {
        val id = sessionID ?: return lastTranscriptValue.value
        if (transcriptionTask != null || (capture == null && pendingAudio == null))
            return lastTranscriptValue.value
        val stoppedCapture = capture
        recordingStatusValue.value = DSpeechRecordingStatus.transcribing
        val task =
            scope.async(
                start = CoroutineStart.LAZY,
            ) {
                ensureActive()
                if (stoppedCapture != null) {
                    val audio = stoppedCapture.stop()
                    ensureActive()
                    if (sessionID != id) throw CancellationException()
                    if (capture === stoppedCapture) capture = null
                    pendingAudio = audio
                    audioMeterValue.value = 0f
                }
                val audio =
                    pendingAudio?.takeIf { it.isNotEmpty() }
                        ?: run {
                            pendingAudio = null
                            throw DSpeechError()
                        }
                ensureActive()
                transcribe(
                    audio,
                )
            }
        transcriptionTask = task
        task.start()
        try {
            val rawText = task.await()
            currentCoroutineContext().ensureActive()
            if (sessionID != id) return null
            pendingAudio = null
            val transcript =
                result(
                    rawText,
                    completion,
                )
            textValue.value = transcript.correctedText
            lastTranscriptValue.value = transcript
        } catch (
        error: CancellationException,
        ) {
            task.cancel()
            stoppedCapture?.cancel()
            throw error
        } catch (
        _: Exception,
        ) {
            if (!currentCoroutineContext().isActive || sessionID != id) return null
            lastTranscriptValue.value =
                result(
                    "",
                    DSpeechCompletion.failed,
                )
        } finally {
            if (sessionID == id) {
                transcriptionTask = null
                recordingStatusValue.value = DSpeechRecordingStatus.stopped
            }
        }
        return lastTranscriptValue.value
    }

    override fun cancel(): DSpeechTranscript? {
        sessionID = null
        transcriptionTask?.cancel()
        transcriptionTask = null
        capture?.cancel()
        capture = null
        pendingAudio = null
        scope.coroutineContext.cancelChildren()
        audioMeterValue.value = 0f
        textValue.value = null
        lastTranscriptValue.value = null
        recordingStatusValue.value = DSpeechRecordingStatus.stopped
        return null
    }

    override fun onInterrupted() {
        if (recordingStatusValue.value != DSpeechRecordingStatus.recording) return
        completion = DSpeechCompletion.interrupted
        scope.launch { stop() }
    }

    private fun result(
        text: String,
        completion: DSpeechCompletion,
    ): DSpeechTranscript =
        DSpeechTranscript(
            text,
            text,
            locale,
            DSpeechEngine.tOne,
            completion,
        )
}
