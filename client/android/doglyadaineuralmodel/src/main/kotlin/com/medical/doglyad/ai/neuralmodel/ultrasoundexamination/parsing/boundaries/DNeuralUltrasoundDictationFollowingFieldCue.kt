package com.medical.doglyad.ai.neuralmodel

object DNeuralUltrasoundDictationFollowingFieldCue {
    fun recordPattern(
        localization: DNeuralUltrasoundDictationLocalization,
    ): String =
        localization.pattern(
            DNeuralUltrasoundDictationLocalizationKey
                .recordCue,
        )

    fun patientPattern(
        localization: DNeuralUltrasoundDictationLocalization,
    ): String =
        localization.pattern(
            DNeuralUltrasoundDictationLocalizationKey
                .followingPatientCue,
        )

    fun isInsideDescription(
        text: String,
        localization: DNeuralUltrasoundDictationLocalization,
    ): Boolean =
        Regex(
                """(?:[.;]|\n)\s*(?:${recordPattern(localization)}|${patientPattern(localization)})""",
                RegexOption.IGNORE_CASE,
            )
            .containsMatchIn(
                text,
            )
}
