package com.medical.doglyad.ai.neuralmodel

object DNeuralUltrasoundDictationNumericCorrection {
    fun apply(
        text: String,
        localization: DNeuralUltrasoundDictationLocalization,
    ): String {
        val word =
            localization.pattern(
                DNeuralUltrasoundDictationLocalizationKey
                    .spokenNumberWord,
            )
        val spokenNumber = """$word(?:\s+$word){0,3}"""
        val pattern =
            """(?<![\p{L}\d])(?:\d+(?:[.,]\d+)?|$spokenNumber)\s*[,.;–—]?\s*(?:${localization.pattern(DNeuralUltrasoundDictationLocalizationKey.numericCorrectionConnector)})\s*[,.;–—]?\s*(\d+(?:[.,]\d+)?|$spokenNumber)(?=(?:${localization.pattern(DNeuralUltrasoundDictationLocalizationKey.numericCorrectionUnits)})\b|[^\p{L}\d]|$)"""
        val expression =
            Regex(
                pattern,
                RegexOption.IGNORE_CASE,
            )
        if (
            expression
                .findAll(
                    text,
                )
                .count() != 1
        )
            return text
        return expression.replace(
            text,
            "$1",
        )
    }
}
