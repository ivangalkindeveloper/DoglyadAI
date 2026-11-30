package com.medical.doglyad.ai.neuralmodel

import kotlinx.serialization.Serializable

@Serializable
class DNeuralUltrasoundDictationLocalization
constructor(
    private val patterns: Map<String, String>,
    val namePatterns: List<String>,
    val genderPatterns: List<String>,
    val numbers: DNeuralDictationNumberLocalization,
    val negativeCorrectionWord: String,
    val isDayFirstNumericDates: Boolean,
    val isBirthEvidenceValueUsed: Boolean,
    val dateFormats: List<String>,
    val shortUnits: DNeuralDictationShortUnitLocalization,
    val schema: DNeuralUltrasoundSchemaLocalization,
) {
    init {
        require(
            patterns.keys ==
                DNeuralUltrasoundDictationLocalizationKey.entries.map { it.name }.toSet() &&
                negativeCorrectionWord.isNotEmpty() &&
                dateFormats.isNotEmpty() &&
                numbers.ones.size == 20 &&
                numbers.tens.size == 10 &&
                numbers.hundred.isNotEmpty() &&
                numbers.digits.isNotEmpty() &&
                numbers.digits.values.all {
                    it.length == 1 && it[0] in '0'..'9'
                },
        ) {
            "Incomplete dictation localization catalog"
        }
        (patterns.values + namePatterns + genderPatterns).forEach {
            require(
                it.isNotEmpty(),
            ) {
                "Empty dictation localization pattern"
            }
            Regex(
                it,
                RegexOption.IGNORE_CASE,
            )
        }
    }

    fun pattern(
        key: DNeuralUltrasoundDictationLocalizationKey,
    ): String =
        patterns.getValue(
            key.name,
        )

    fun matches(
        key: DNeuralUltrasoundDictationLocalizationKey,
        text: String,
    ): Boolean =
        Regex(
                pattern(
                    key,
                ),
                RegexOption.IGNORE_CASE,
            )
            .containsMatchIn(
                text,
            )
}
