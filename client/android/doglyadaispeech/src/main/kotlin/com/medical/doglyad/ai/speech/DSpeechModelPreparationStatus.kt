package com.medical.doglyad.ai.speech

sealed class DSpeechModelPreparationStatus protected constructor() {
    data object Checking : DSpeechModelPreparationStatus()

    data class Downloading
    constructor(
        val progress: Double?,
    ) : DSpeechModelPreparationStatus()

    data object Loading : DSpeechModelPreparationStatus()

    data object Ready : DSpeechModelPreparationStatus()

    data object Failed : DSpeechModelPreparationStatus()
}
