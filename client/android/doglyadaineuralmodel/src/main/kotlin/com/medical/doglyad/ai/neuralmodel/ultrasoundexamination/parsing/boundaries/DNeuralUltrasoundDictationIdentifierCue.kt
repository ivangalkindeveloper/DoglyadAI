package com.medical.doglyad.ai.neuralmodel

object DNeuralUltrasoundDictationIdentifierCue {
    fun pattern(
        localization: DNeuralUltrasoundDictationLocalization,
    ): String =
        localization.pattern(
            DNeuralUltrasoundDictationLocalizationKey
                .identifierCue,
        )
}
