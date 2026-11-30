package com.medical.doglyad.ai.module.scanspeech

data class ScanSpeechModelLoadingState
constructor(
    val preparation:
        com.medical.doglyad.ai.speech.DSpeechModelPreparationStatus,
) : ScanSpeechStateInterface
