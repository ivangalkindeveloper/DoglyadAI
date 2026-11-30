package com.medical.doglyad.ai.neuralmodel

fun DNeuralVoiceGender.Companion.fromSpokenWord(
    text: String,
    localization: DNeuralUltrasoundDictationLocalization,
): DNeuralVoiceGender? {
    if (
        localization.matches(
            DNeuralUltrasoundDictationLocalizationKey
                .maleValue,
            text,
        )
    )
        return DNeuralVoiceGender.male
    if (
        localization.matches(
            DNeuralUltrasoundDictationLocalizationKey
                .femaleValue,
            text,
        )
    )
        return DNeuralVoiceGender.female
    return null
}

fun DNeuralVoiceGender.Companion.isIsolatedSpokenWord(
    text: String,
    localization: DNeuralUltrasoundDictationLocalization,
): Boolean =
    fromSpokenWord(
        text,
        localization,
    ) != null
