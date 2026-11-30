package com.medical.doglyad.ai.module.scanspeech

data class ScanSpeechReviewParsingLoadingState
constructor(
    private val parsedText: String,
) : ScanSpeechStateInterface
