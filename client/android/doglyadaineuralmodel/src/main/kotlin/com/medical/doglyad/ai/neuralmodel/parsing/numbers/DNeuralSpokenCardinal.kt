package com.medical.doglyad.ai.neuralmodel

import java.util.Locale

object DNeuralSpokenCardinal {
    fun parse(
        text: String,
        locale: Locale,
        localization: DNeuralDictationNumberLocalization,
    ): Int? {
        val normalized =
            text
                .lowercase(
                    locale,
                )
                .replace(
                    '-',
                    ' ',
                )
                .split(
                    Regex(
                        """\p{IsWhite_Space}+""",
                    ),
                )
                .filter { it.isNotEmpty() }
                .joinToString(
                    " ",
                )
        if (normalized.isEmpty()) return null
        for (number in 1..199) {
            var remainder = number
            val parts = mutableListOf<String>()
            if (remainder >= 100) {
                parts.add(
                    localization.hundred,
                )
                remainder -= 100
            }
            if (remainder >= 20) {
                parts.add(
                    localization.tens[remainder / 10],
                )
                remainder %= 10
            }
            if (remainder > 0)
                parts.add(
                    localization.ones[remainder],
                )
            if (
                parts.joinToString(
                    " ",
                ) == normalized
            )
                return number
        }
        return null
    }
}
