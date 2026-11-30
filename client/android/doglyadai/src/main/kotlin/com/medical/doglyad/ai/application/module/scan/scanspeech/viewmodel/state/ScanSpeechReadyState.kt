package com.medical.doglyad.ai.module.scanspeech

class ScanSpeechReadyState constructor() : ScanSpeechStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other?.javaClass == javaClass

    override fun hashCode(): Int = javaClass.hashCode()
}
