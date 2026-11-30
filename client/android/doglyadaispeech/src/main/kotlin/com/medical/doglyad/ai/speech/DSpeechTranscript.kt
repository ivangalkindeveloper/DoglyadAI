package com.medical.doglyad.ai.speech

import java.util.Locale

data class DSpeechTranscript
constructor(
    val rawText: String,
    val correctedText: String,
    private val locale: Locale,
    val engine: DSpeechEngine,
    val completion: DSpeechCompletion,
    val confidenceSpans: List<DSpeechConfidenceSpan> =
        emptyList(),
    val decodingSpans: List<DSpeechDecodingSpan> =
        emptyList(),
) {
    val isFinal: Boolean
        get() =
            when (completion) {
                DSpeechCompletion.finished -> true
                DSpeechCompletion.timedOut,
                DSpeechCompletion.interrupted,
                DSpeechCompletion.cancelled,
                DSpeechCompletion.failed -> false
            }

    val isReadyForParsing: Boolean
        get() =
            when (completion) {
                DSpeechCompletion.cancelled -> false
                DSpeechCompletion.finished,
                DSpeechCompletion.timedOut,
                DSpeechCompletion.interrupted,
                DSpeechCompletion.failed -> correctedText.isNotBlank()
            }
}
