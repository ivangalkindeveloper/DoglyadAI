package com.medical.doglyad.ai.speech

import android.content.Context
import java.util.Locale
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class DSpeechControllerWhisperKit
constructor(
    private val locale: Locale,
    contextualStrings: List<String>,
    lexiconLocalization: DSpeechLexiconLocalization,
    private val modelStore: DSpeechWhisperKitModel,
    private val makeAudioProcessor:
        (
            DSpeechAudioMeter, (DSpeechCompletion) -> Unit,
        ) -> DSpeechWhisperKitAudioProcessorInterface,
    private val dispatcher: CoroutineDispatcher =
        Dispatchers.IO,
) : DSpeechControllerInterface {
    private val corrector =
        DSpeechLexiconCorrector(
            contextualStrings,
            lexiconLocalization,
        )
    private val scope =
        CoroutineScope(
            SupervisorJob() + Dispatchers.Main.immediate,
        )
    private var audioProcessor: DSpeechWhisperKitAudioProcessorInterface? = null
    private var streamTask: Deferred<String>? = null
    private var lastPartialText = ""
    private var completion = DSpeechCompletion.finished
    private val session = DSpeechSessionGate()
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

    constructor(
        context: Context,
        locale: Locale,
        contextualStrings: List<String>,
        lexiconLocalization: DSpeechLexiconLocalization,
    ) : this(
        locale,
        contextualStrings,
        lexiconLocalization,
        DSpeechWhisperKitModel.shared(
            context,
        ),
        { meter, onEnd ->
            DSpeechWhisperKitAudioProcessor(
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
        get() = modelStore.state

    override val isTranscriptionRetryAvailable: Boolean
        get() = false

    override fun prepareModel() = modelStore.prepare()

    override fun start() {
        if (
            recordingStatusValue.value != DSpeechRecordingStatus.stopped ||
                modelPreparationStatus.value != DSpeechModelPreparationStatus.Ready
        )
            return
        val id = session.start() ?: return
        recordingStatusValue.value = DSpeechRecordingStatus.preparing
        textValue.value = null
        lastTranscriptValue.value = null
        lastPartialText = ""
        completion = DSpeechCompletion.finished
        audioMeterValue.value = 0f
        val task =
            scope.async(
                start = CoroutineStart.LAZY,
            ) {
                modelStore.performInference { runtime ->
                    withContext(
                        dispatcher,
                    ) {
                        runtime.start { rawText ->
                            scope.launch {
                                if (
                                    session.acceptsResult(
                                        id,
                                    ) && !session.isFinalizing
                                ) {
                                    lastPartialText = rawText
                                    textValue.value =
                                        corrector
                                            .correct(
                                                rawText,
                                            )
                                            .ifEmpty { null }
                                }
                            }
                        }
                    }
                    ensureActive()
                    if (
                        !session.acceptsResult(
                            id,
                        )
                    )
                        throw CancellationException()
                    val meter = DSpeechAudioMeter { level ->
                        scope.launch {
                            if (
                                session.acceptsResult(
                                    id,
                                ) && !session.isFinalizing
                            )
                                audioMeterValue.value = level
                        }
                    }
                    val processor =
                        makeAudioProcessor(
                            meter,
                        ) { reason ->
                            scope.launch {
                                if (
                                    session.acceptsResult(
                                        id,
                                    ) && !session.isFinalizing
                                ) {
                                    completion = reason
                                    stop()
                                }
                            }
                        }
                    audioProcessor = processor
                    processor.startRecordingLive()
                    recordingStatusValue.value = DSpeechRecordingStatus.recording
                    processor.audioSamples.collect { audio ->
                        withContext(
                            dispatcher,
                        ) {
                            ensureActive()
                            runtime.transcribe(
                                audio,
                            )
                        }
                    }
                    withContext(
                        dispatcher,
                    ) {
                        ensureActive()
                        runtime.stop()
                    }
                }
            }
        streamTask = task
        task.invokeOnCompletion { error ->
            scope.launch {
                if (
                    session.acceptsResult(
                        id,
                    ) && !session.isFinalizing
                ) {
                    if (error != null) completion = DSpeechCompletion.failed
                    stop()
                }
            }
        }
        task.start()
    }

    override suspend fun stop(): DSpeechTranscript? {
        val id = session.activeID ?: return lastTranscriptValue.value
        val task = streamTask ?: return cancel()
        if (audioProcessor == null && !task.isCompleted) return cancel()
        if (
            !session.beginFinalization(
                id,
            )
        )
            return lastTranscriptValue.value
        audioProcessor?.stopRecording()
        audioMeterValue.value = 0f
        recordingStatusValue.value = DSpeechRecordingStatus.transcribing
        val rawText =
            try {
                task.await()
            } catch (
            error: CancellationException,
            ) {
                if (
                    session.acceptsResult(
                        id,
                    )
                )
                    cancel()
                throw error
            } catch (
            _: Exception,
            ) {
                completion = DSpeechCompletion.failed
                lastPartialText
            } catch (
            _: LinkageError,
            ) {
                completion = DSpeechCompletion.failed
                lastPartialText
            }
        currentCoroutineContext().ensureActive()
        if (
            !session.finish(
                id,
            )
        )
            return null
        audioProcessor?.cancel()
        audioProcessor = null
        streamTask = null
        val correctedText =
            corrector.correct(
                rawText,
            )
        val transcript =
            DSpeechTranscript(
                rawText,
                correctedText,
                locale,
                DSpeechEngine.whisperKit,
                completion,
            )
        textValue.value = correctedText.ifEmpty { null }
        lastTranscriptValue.value = transcript
        recordingStatusValue.value = DSpeechRecordingStatus.stopped
        return transcript
    }

    override fun cancel(): DSpeechTranscript? {
        session.cancel()
        streamTask?.cancel()
        streamTask = null
        audioProcessor?.cancel()
        audioProcessor = null
        scope.coroutineContext.cancelChildren()
        textValue.value = null
        lastTranscriptValue.value = null
        lastPartialText = ""
        audioMeterValue.value = 0f
        recordingStatusValue.value = DSpeechRecordingStatus.stopped
        return null
    }

    override fun onInterrupted() {
        if (recordingStatusValue.value == DSpeechRecordingStatus.preparing) {
            cancel()
        } else if (recordingStatusValue.value == DSpeechRecordingStatus.recording) {
            completion = DSpeechCompletion.interrupted
            scope.launch { stop() }
        }
    }
}
