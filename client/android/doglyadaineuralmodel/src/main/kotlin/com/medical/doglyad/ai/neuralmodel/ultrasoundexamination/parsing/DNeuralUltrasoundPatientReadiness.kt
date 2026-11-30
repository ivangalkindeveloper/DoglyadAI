package com.medical.doglyad.ai.neuralmodel

object DNeuralUltrasoundPatientReadiness {
    fun parse(
        text: String,
        localization: DNeuralUltrasoundDictationLocalization,
    ): Pair<Boolean, String>? {
        val matches =
            listOf(
                    true to
                        DNeuralUltrasoundDictationLocalizationKey
                            .patientPreparedEvidence,
                    false to
                        DNeuralUltrasoundDictationLocalizationKey
                            .patientUnpreparedEvidence,
                )
                .flatMap { (value, key) ->
                    Regex(
                            localization.pattern(
                                key,
                            ),
                            RegexOption.IGNORE_CASE,
                        )
                        .findAll(
                            text,
                        )
                        .map { value to it }
                        .toList()
                }
        val (isPrepared, match) = matches.singleOrNull() ?: return null
        val before =
            text
                .substring(
                    0,
                    match.range.first,
                )
                .split(
                    Regex(
                        "[.;!?\n]",
                    ),
                )
                .last()
        val after =
            text.substring(
                match.range.last + 1,
            )
        val tail =
            after
                .split(
                    Regex(
                        "[.;!?\n]",
                    ),
                )
                .first()
        if (
            after
                .trim()
                .startsWith(
                    "?",
                ) ||
                localization.matches(
                    DNeuralUltrasoundDictationLocalizationKey
                        .patientReadinessUncertainty,
                    before + match.value + tail,
                )
        )
            return null
        return isPrepared to match.value
    }
}
