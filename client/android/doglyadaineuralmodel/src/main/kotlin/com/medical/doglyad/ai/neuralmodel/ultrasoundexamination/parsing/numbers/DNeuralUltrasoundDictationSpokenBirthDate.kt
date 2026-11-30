package com.medical.doglyad.ai.neuralmodel

import java.time.LocalDate
import java.util.Locale

object DNeuralUltrasoundDictationSpokenBirthDate {
    fun parse(
        quote: String,
        locale: Locale,
        localization: DNeuralUltrasoundDictationLocalization,
    ): LocalDate? {
        val birthCue =
            Regex(
                localization.pattern(
                    DNeuralUltrasoundDictationLocalizationKey
                        .spokenBirthCue,
                ),
            )
        if (
            !birthCue.containsMatchIn(
                quote,
            )
        )
            return null
        val digitsText =
            birthCue
                .replace(
                    quote,
                    "",
                )
                .trim {
                    it.isWhitespace() ||
                        Regex(
                                """\p{P}""",
                            )
                            .matches(
                                it.toString(),
                            )
                }
        if (
            Regex(
                    localization.pattern(
                        DNeuralUltrasoundDictationLocalizationKey
                            .groupedNumericBirthDate,
                    ),
                    RegexOption.IGNORE_CASE,
                )
                .containsMatchIn(
                    digitsText,
                )
        ) {
            parseDate(
                    digitsText,
                    locale,
                    localization,
                )
                ?.let {
                    return it
                }
        }
        Regex(
                """^((?:19|20)\d{2})[-,\s]*(\d{2})[-,\s]*(\d{2})$""",
            )
            .find(
                digitsText,
            )
            ?.let {
                parseDate(
                        "${it.groupValues[1]}-${it.groupValues[2]}-${it.groupValues[3]}",
                        locale,
                        localization,
                    )
                    ?.let {
                        return it
                    }
            }
        if (
            Regex(
                    """^[\d\s,.\-–—]+$""",
                )
                .matches(
                    digitsText,
                )
        ) {
            val digits =
                digitsText.filter(
                    Char::isDigit,
                )
            if (
                digits.length == 8 &&
                    (digits.startsWith(
                        "19",
                    ) ||
                        digits.startsWith(
                            "20",
                        ))
            ) {
                parseDate(
                        "${digits.take(4)}-${digits.drop(4).take(2)}-${digits.takeLast(2)}",
                        locale,
                        localization,
                    )
                    ?.let {
                        return it
                    }
            }
        }
        val spokenDigits =
            DNeuralSpokenDigitSequence.parse(
                digitsText,
                locale,
                localization.numbers,
            )
        if (
            spokenDigits != null &&
                spokenDigits.length == 8 &&
                (spokenDigits.startsWith(
                    "19",
                ) ||
                    spokenDigits.startsWith(
                        "20",
                    ))
        ) {
            parseDate(
                    "${spokenDigits.take(4)}-${spokenDigits.drop(4).take(2)}-${spokenDigits.takeLast(2)}",
                    locale,
                    localization,
                )
                ?.let {
                    return it
                }
        }
        val groups =
            digitsText.split(
                ',',
            )
        if (groups.size != 3) return null
        val digits =
            groups.mapNotNull { group ->
                DNeuralSpokenDigitSequence.parse(
                    group.trim {
                        it.isWhitespace() ||
                            Regex(
                                    """\p{P}""",
                                )
                                .matches(
                                    it.toString(),
                                )
                    },
                    locale,
                    localization.numbers,
                )
            }
        if (
            digits.size != 3 ||
                digits[0].length != 4 ||
                digits[1].length != 2 ||
                digits[2].length != 2
        )
            return null
        return parseDate(
            digits.joinToString(
                "-",
            ),
            locale,
            localization,
        )
    }

    private fun parseDate(
        text: String,
        locale: Locale,
        localization: DNeuralUltrasoundDictationLocalization,
    ): LocalDate? =
        try {
            (DNeuralVoiceFieldValue.parse(
                    DNeuralUltrasoundVoiceFieldId
                        .patientDateOfBirth,
                    text,
                    locale,
                    localization,
                ) as? DNeuralVoiceFieldValue.Date)
                ?.value
        } catch (
        _: DNeuralUltrasoundDictationProposalError,
        ) {
            null
        }
}
