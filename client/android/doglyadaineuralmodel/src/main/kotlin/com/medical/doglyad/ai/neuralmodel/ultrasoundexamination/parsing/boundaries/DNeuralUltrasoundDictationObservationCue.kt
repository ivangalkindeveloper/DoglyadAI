package com.medical.doglyad.ai.neuralmodel

object DNeuralUltrasoundDictationObservationCue {
    fun pattern(
        localization: DNeuralUltrasoundDictationLocalization,
    ): String =
        localization.pattern(
            DNeuralUltrasoundDictationLocalizationKey
                .observationCue,
        )

    fun removeFraming(
        text: String,
        localization: DNeuralUltrasoundDictationLocalization,
    ): String =
        Regex(
                """^\s*(?:${localization.pattern(DNeuralUltrasoundDictationLocalizationKey.observationFraming)})\s*[,.:—-]?\s*""",
                RegexOption.IGNORE_CASE,
            )
            .replace(
                text,
                "",
            )
}
