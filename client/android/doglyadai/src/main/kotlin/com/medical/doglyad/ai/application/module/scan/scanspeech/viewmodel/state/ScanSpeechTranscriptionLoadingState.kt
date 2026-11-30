package com.medical.doglyad.ai.module.scanspeech

data class ScanSpeechTranscriptionLoadingState
constructor(
    val parsedText: String? = null,
) : ScanSpeechStateInterface
