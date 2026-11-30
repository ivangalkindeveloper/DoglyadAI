package com.medical.doglyad.ai.speech

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognitionSupport
import android.speech.RecognitionSupportCallback
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.resume
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class DSpeechControllerSpeechRecognizer
constructor(
    private val context: Context,
    private val locale: Locale,
    private val contextualStrings: List<String>,
    lexiconLocalization: DSpeechLexiconLocalization,
) : DSpeechControllerInterface {
    private val scope =
        CoroutineScope(
            SupervisorJob() + Dispatchers.Main.immediate,
        )
    private val corrector =
        DSpeechLexiconCorrector(
            contextualStrings,
            lexiconLocalization,
        )
    private val session = DSpeechSessionGate()
    private var recognizer: SpeechRecognizer? = null
    private var preparationTask: Job? = null
    private var recordingTimeout: Job? = null
    private var completion: CompletableDeferred<DSpeechTranscript?>? = null
    private var rawText = ""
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
            DSpeechModelPreparationStatus.Checking,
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
        get() = false

    override fun prepareModel() {
        if (session.activeID != null || preparationTask?.isActive == true) return
        modelPreparationStatusValue.value = DSpeechModelPreparationStatus.Checking
        preparationTask =
            scope.launch {
                val isAvailable =
                    isSupported(
                        context,
                        locale,
                    )
                ensureActive()
                modelPreparationStatusValue.value =
                    if (isAvailable) DSpeechModelPreparationStatus.Ready
                    else DSpeechModelPreparationStatus.Failed
            }
    }

    override fun start() {
        if (session.activeID != null) return
        cancel()
        val id = session.start() ?: return
        completion = CompletableDeferred()
        rawText = ""
        recordingStatusValue.value = DSpeechRecordingStatus.preparing
        preparationTask =
            scope.launch {
                try {
                    if (
                        !isSupported(
                            context,
                            locale,
                        ) || Build.VERSION.SDK_INT < 33
                    )
                        throw DSpeechError()
                    ensureActive()
                    if (
                        !session.acceptsResult(
                            id,
                        )
                    )
                        return@launch
                    val current =
                        SpeechRecognizer
                            .createOnDeviceSpeechRecognizer(
                                context,
                            )
                    recognizer = current
                    current.setRecognitionListener(
                        listener(
                            id,
                        ),
                    )
                    current.startListening(
                        recognizerIntent(
                            locale,
                            contextualStrings,
                        ),
                    )
                    recordingTimeout =
                        scope.launch {
                            delay(
                                300_000,
                            )
                            if (
                                session.acceptsResult(
                                    id,
                                )
                            )
                                finish(
                                    id,
                                    DSpeechCompletion
                                        .timedOut,
                                )
                        }
                } catch (
                error: CancellationException,
                ) {
                    throw error
                } catch (
                _: Exception,
                ) {
                    finish(
                        id,
                        DSpeechCompletion.failed,
                    )
                }
            }
    }

    override suspend fun stop(): DSpeechTranscript? {
        val id = session.activeID ?: return lastTranscriptValue.value
        val pending = completion ?: return lastTranscriptValue.value
        if (
            session.beginFinalization(
                id,
            )
        ) {
            recordingStatusValue.value = DSpeechRecordingStatus.transcribing
            recognizer?.stopListening()
        }
        return try {
            val result =
                withTimeoutOrNull(
                    5_000,
                ) {
                    pending.await()
                }
            if (result != null) {
                if (lastTranscriptValue.value === result) result else null
            } else if (
                session.acceptsResult(
                    id,
                )
            ) {
                finish(
                    id,
                    DSpeechCompletion.timedOut,
                )
                lastTranscriptValue.value
            } else null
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
        }
    }

    override fun cancel(): DSpeechTranscript? {
        session.cancel()
        preparationTask?.cancel()
        preparationTask = null
        recordingTimeout?.cancel()
        recordingTimeout = null
        recognizer?.cancel()
        recognizer?.destroy()
        recognizer = null
        completion?.complete(
            null,
        )
        completion = null
        rawText = ""
        textValue.value = null
        lastTranscriptValue.value = null
        audioMeterValue.value = 0f
        recordingStatusValue.value = DSpeechRecordingStatus.stopped
        return null
    }

    override fun onInterrupted() {
        session.activeID?.let {
            finish(
                it,
                DSpeechCompletion.interrupted,
            )
        }
    }

    private fun listener(
        id: UUID,
    ): RecognitionListener =
        object : RecognitionListener {
            override fun onReadyForSpeech(
                params: Bundle?,
            ) {
                if (
                    session.acceptsResult(
                        id,
                    ) && !session.isFinalizing
                )
                    recordingStatusValue.value = DSpeechRecordingStatus.recording
            }

            override fun onBeginningOfSpeech() {}

            override fun onRmsChanged(
                rmsdB: Float,
            ) {
                if (
                    session.acceptsResult(
                        id,
                    ) && !session.isFinalizing && rmsdB.isFinite()
                )
                    audioMeterValue.value =
                        ((rmsdB + 2f) / 12f).coerceIn(
                            0f,
                            1f,
                        )
            }

            override fun onBufferReceived(
                buffer: ByteArray?,
            ) {}

            override fun onEndOfSpeech() {
                if (
                    session.acceptsResult(
                        id,
                    )
                ) {
                    session.beginFinalization(
                        id,
                    )
                    recordingStatusValue.value = DSpeechRecordingStatus.transcribing
                    audioMeterValue.value = 0f
                    recordingTimeout?.cancel()
                    recordingTimeout =
                        scope.launch {
                            delay(
                                5_000,
                            )
                            finish(
                                id,
                                DSpeechCompletion.timedOut,
                            )
                        }
                }
            }

            override fun onError(
                error: Int,
            ) {
                finish(
                    id,
                    if (error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT) DSpeechCompletion.timedOut
                    else DSpeechCompletion.failed,
                )
            }

            override fun onResults(
                results: Bundle?,
            ) {
                updateText(
                    id,
                    results,
                )
                finish(
                    id,
                    DSpeechCompletion.finished,
                )
            }

            override fun onPartialResults(
                partialResults: Bundle?,
            ) =
                updateText(
                    id,
                    partialResults,
                )

            override fun onEvent(
                eventType: Int,
                params: Bundle?,
            ) {}
        }

    private fun updateText(
        id: UUID,
        results: Bundle?,
    ) {
        if (
            !session.acceptsResult(
                id,
            )
        )
            return
        val text =
            results
                ?.getStringArrayList(
                    SpeechRecognizer.RESULTS_RECOGNITION,
                )
                ?.firstOrNull() ?: return
        rawText = text
        textValue.value = text
    }

    private fun finish(
        id: UUID,
        reason: DSpeechCompletion,
    ) {
        if (
            !session.acceptsResult(
                id,
            )
        )
            return
        session.beginFinalization(
            id,
        )
        if (
            !session.finish(
                id,
            )
        )
            return
        preparationTask?.cancel()
        preparationTask = null
        recordingTimeout?.cancel()
        recordingTimeout = null
        recognizer?.cancel()
        recognizer?.destroy()
        recognizer = null
        audioMeterValue.value = 0f

        val transcript =
            DSpeechTranscript(
                rawText,
                corrector.correct(
                    rawText,
                ),
                locale,
                DSpeechEngine.speechRecognizer,
                reason,
            )
        textValue.value = transcript.correctedText
        lastTranscriptValue.value = transcript
        recordingStatusValue.value = DSpeechRecordingStatus.stopped
        completion?.complete(
            transcript,
        )
        completion = null
    }

    companion object {
        suspend fun isSupported(
            context: Context,
            locale: Locale,
        ): Boolean =
            withContext(
                Dispatchers.Main.immediate,
            ) {
                if (
                    Build.VERSION.SDK_INT < 33 ||
                        !SpeechRecognizer
                            .isOnDeviceRecognitionAvailable(
                                context,
                            )
                )
                    return@withContext false
                currentCoroutineContext().ensureActive()
                var recognizer: SpeechRecognizer? = null
                try {
                    val current =
                        SpeechRecognizer
                            .createOnDeviceSpeechRecognizer(
                                context,
                            )
                    recognizer = current
                    withTimeoutOrNull(
                        10_000,
                    ) {
                        suspendCancellableCoroutine { continuation ->
                            current.checkRecognitionSupport(
                                recognizerIntent(
                                    locale,
                                    emptyList(),
                                ),
                                context.mainExecutor,
                                object : RecognitionSupportCallback {
                                    override fun onSupportResult(
                                        recognitionSupport:
                                            RecognitionSupport,
                                    ) {
                                        val isSupported =
                                            recognitionSupport.installedOnDeviceLanguages.any {
                                                val installed =
                                                    Locale
                                                        .forLanguageTag(
                                                            it,
                                                        )
                                                installed.language == locale.language &&
                                                    (locale.country.isEmpty() ||
                                                        installed.country == locale.country)
                                            }
                                        if (continuation.isActive)
                                            continuation
                                                .resume(
                                                    isSupported,
                                                )
                                    }

                                    override fun onError(
                                        error: Int,
                                    ) {
                                        if (continuation.isActive)
                                            continuation
                                                .resume(
                                                    false,
                                                )
                                    }
                                },
                            )
                        }
                    } ?: false
                } catch (
                error: CancellationException,
                ) {
                    throw error
                } catch (
                _: Exception,
                ) {
                    false
                } finally {
                    recognizer?.destroy()
                }
            }

        private fun recognizerIntent(
            locale: Locale,
            contextualStrings: List<String>,
        ): Intent =
            Intent(
                    RecognizerIntent.ACTION_RECOGNIZE_SPEECH,
                )
                .apply {
                    putExtra(
                        RecognizerIntent
                            .EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent
                            .LANGUAGE_MODEL_FREE_FORM,
                    )
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE,
                        locale.toLanguageTag(),
                    )
                    putExtra(
                        RecognizerIntent
                            .EXTRA_PARTIAL_RESULTS,
                        true,
                    )
                    putExtra(
                        RecognizerIntent.EXTRA_MAX_RESULTS,
                        1,
                    )
                    if (Build.VERSION.SDK_INT >= 33) {
                        putStringArrayListExtra(
                            RecognizerIntent
                                .EXTRA_BIASING_STRINGS,
                            ArrayList(
                                contextualStrings,
                            ),
                        )
                        putExtra(
                            RecognizerIntent
                                .EXTRA_ENABLE_FORMATTING,
                            RecognizerIntent
                                .FORMATTING_OPTIMIZE_QUALITY,
                        )
                    }
                }
    }
}
