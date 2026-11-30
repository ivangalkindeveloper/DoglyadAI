package com.medical.doglyad.ai.speech

data class DSpeechConfidenceSpan
constructor(
    val utf16Start: Int,
    val utf16Length: Int,
    val confidence: Double,
)
