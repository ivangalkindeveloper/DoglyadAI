package com.medical.doglyad.ai.neuralmodel

import java.util.Locale

object DNeuralUltrasoundDictationDescriptionNormalizer {
    fun normalize(
        text: String,
        locale: Locale,
        localization: DNeuralUltrasoundDictationLocalization,
    ): String {
        val corrected =
            DNeuralUltrasoundDictationNumericCorrection
                .apply(
                    text,
                    localization,
                )
        val unitPattern =
            localization.pattern(
                DNeuralUltrasoundDictationLocalizationKey
                    .descriptionUnits,
            )
        val labeledMeasurementPattern =
            """(?:\s*(?<!\d)[:.,]\s*|\s+[–—-]\s+)([\p{L}\p{N}-]+(?:\s+[\p{L}\p{N}-]+){0,3})\s*($unitPattern)\b"""
        val unpunctuatedMeasurementPattern = """\s+(\d{1,3})\s*($unitPattern)\b"""
        val match =
            uniqueMatch(
                labeledMeasurementPattern,
                corrected,
            )
                ?: uniqueMatch(
                    unpunctuatedMeasurementPattern,
                    corrected,
                )
                ?: return corrected
        val measurement =
            number(
                match.groupValues[1],
                locale,
                localization,
            ) ?: return corrected
        if (
            kotlin.math.round(
                measurement,
            ) != measurement
        )
            return corrected
        val unit =
            measurementUnit(
                match.value,
                localization,
            ) ?: return corrected
        return corrected.replace(
            match.value,
            ": ${measurement.toInt()} $unit",
        )
    }

    private fun number(
        text: String,
        locale: Locale,
        localization: DNeuralUltrasoundDictationLocalization,
    ): Double? =
        text.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
            ?: DNeuralSpokenCardinal.parse(
                    text,
                    locale,
                    localization.numbers,
                )
                ?.toDouble()

    private fun measurementUnit(
        text: String,
        localization: DNeuralUltrasoundDictationLocalization,
    ): String? {
        if (
            Regex(
                    localization.pattern(
                        DNeuralUltrasoundDictationLocalizationKey
                            .descriptionMillimeter,
                    ),
                )
                .containsMatchIn(
                    text,
                )
        )
            return localization.shortUnits.millimeter
        if (
            Regex(
                    localization.pattern(
                        DNeuralUltrasoundDictationLocalizationKey
                            .descriptionVelocity,
                    ),
                )
                .containsMatchIn(
                    text,
                )
        )
            return localization.shortUnits.velocity
        if (
            Regex(
                    localization.pattern(
                        DNeuralUltrasoundDictationLocalizationKey
                            .descriptionMilliliter,
                    ),
                )
                .containsMatchIn(
                    text,
                )
        )
            return localization.shortUnits.milliliter
        return null
    }

    private fun uniqueMatch(
        pattern: String,
        text: String,
    ): MatchResult? =
        Regex(
                pattern,
                setOf(
                    RegexOption.IGNORE_CASE,
                    RegexOption.DOT_MATCHES_ALL,
                ),
            )
            .findAll(
                text,
            )
            .toList()
            .singleOrNull()
}
