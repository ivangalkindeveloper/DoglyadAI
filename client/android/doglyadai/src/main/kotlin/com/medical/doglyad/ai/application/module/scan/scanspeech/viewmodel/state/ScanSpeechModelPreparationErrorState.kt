package com.medical.doglyad.ai.module.scanspeech

class ScanSpeechModelPreparationErrorState constructor() : ScanSpeechStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other?.javaClass == javaClass

    override fun hashCode(): Int = javaClass.hashCode()
}
