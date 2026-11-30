package com.medical.doglyad.ai.neuralmodel

import java.text.Normalizer
import java.util.Locale
import java.util.regex.PatternSyntaxException

class DNeuralUltrasoundDictationTextFacts
constructor(
    text: String,
    locale: Locale,
    localization: DNeuralUltrasoundDictationLocalization,
) {
    val tokens: List<String>
    val sides: Set<DNeuralSide>
    val negationCount: Int
    val numbers: Set<Double>
    val units: Set<DNeuralDictationUnit>
    val measurements: Map<DNeuralDictationUnit, Set<Double>>
    val isUncertaintyCuePresent: Boolean

    init {
        val normalized =
            Normalizer.normalize(
                    text.lowercase(
                        locale,
                    ),
                    Normalizer.Form.NFD,
                )
                .replace(
                    Regex(
                        """\p{M}+""",
                    ),
                    "",
                )
        val tokenList =
            matches(
                """[\p{L}\p{N}]+""",
                normalized,
            )
        tokens = tokenList
        sides = buildSet {
            for (token in tokens) {
                if (
                    localization.matches(
                        DNeuralUltrasoundDictationLocalizationKey
                            .leftSide,
                        token,
                    )
                )
                    add(
                        DNeuralSide.left,
                    )
                if (
                    localization.matches(
                        DNeuralUltrasoundDictationLocalizationKey
                            .rightSide,
                        token,
                    )
                )
                    add(
                        DNeuralSide.right,
                    )
                if (
                    localization.matches(
                        DNeuralUltrasoundDictationLocalizationKey
                            .bilateralSide,
                        token,
                    )
                )
                    addAll(
                        DNeuralSide.entries,
                    )
            }
        }
        negationCount =
            tokens.count {
                localization.matches(
                    DNeuralUltrasoundDictationLocalizationKey
                        .negation,
                    it,
                )
            }
        numbers =
            matches(
                    """(?<!\d)\d+(?:[.,]\d+)?(?!\d)""",
                    normalized,
                )
                .mapNotNull(
                    ::number,
                )
                .toSet()
        units =
            matches(
                    """[\p{L}%]+""",
                    normalized,
                )
                .mapNotNull {
                    DNeuralDictationUnit.fromWord(
                        it,
                        localization,
                    )
                }
                .toSet()
        val measurementValues = mutableMapOf<DNeuralDictationUnit, MutableSet<Double>>()
        for (match in
            Regex(
                    """(?<!\d)(\d+(?:[.,]\d+)?)\s*([\p{L}%]+)""",
                )
                .findAll(
                    normalized,
                )) {
            val number =
                number(
                    match.groupValues[1],
                ) ?: continue
            val unit =
                DNeuralDictationUnit.fromWord(
                    match.groupValues[2],
                    localization,
                ) ?: continue
            measurementValues
                .getOrPut(
                    unit,
                ) {
                    mutableSetOf()
                }
                .add(
                    number,
                )
        }
        measurements = measurementValues.mapValues { it.value.toSet() }
        isUncertaintyCuePresent =
            localization.matches(
                DNeuralUltrasoundDictationLocalizationKey
                    .uncertainty,
                tokenList.joinToString(
                    " ",
                ),
            )
    }

    fun containsLiteral(
        value: DNeuralUltrasoundDictationTextFacts,
    ): Boolean {
        if (value.tokens.isEmpty() || value.tokens.size > tokens.size) return false
        return (0..tokens.size - value.tokens.size).any {
            tokens.subList(
                it,
                it + value.tokens.size,
            ) == value.tokens
        }
    }

    companion object {
        private fun number(
            value: String,
        ): Double? =
            value
                .replace(
                    ',',
                    '.',
                )
                .toDoubleOrNull()

        fun matches(
            pattern: String,
            text: String,
        ): List<String> =
            try {
                Regex(
                        pattern,
                    )
                    .findAll(
                        text,
                    )
                    .map { it.value }
                    .toList()
            } catch (
            _: PatternSyntaxException,
            ) {
                emptyList()
            }
    }
}
