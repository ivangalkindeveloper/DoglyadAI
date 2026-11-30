package com.medical.doglyad.ai.speech

data class DSpeechFileTranscription
constructor(
    private val rawText: String,
    private val correctedText: String,
    private val confidenceSpans: List<DSpeechConfidenceSpan> =
        emptyList(),
)
