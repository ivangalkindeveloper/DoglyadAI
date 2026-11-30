package com.medical.doglyad.ai.neuralmodel

object DNeuralUltrasoundDictationSectionCue {
    fun complaint(
        localization: DNeuralUltrasoundDictationLocalization,
    ): String =
        localization.pattern(
            DNeuralUltrasoundDictationLocalizationKey
                .complaintCue,
        )

    fun measurement(
        localization: DNeuralUltrasoundDictationLocalization,
    ): String =
        localization.pattern(
            DNeuralUltrasoundDictationLocalizationKey
                .measurementCue,
        )
}
