package com.medical.doglyad.ai.neuralmodel

import java.util.Locale

object DNeuralSpokenDigitSequence {
    fun parse(
        text: String,
        locale: Locale,
        localization: DNeuralDictationNumberLocalization,
    ): String? {
        val words =
            text
                .lowercase(
                    locale,
                )
                .split(
                    Regex(
                        """[\p{IsWhite_Space},.;:-]+""",
                    ),
                )
                .filter { it.isNotEmpty() }
        if (words.isEmpty() || words.size > 8 || localization.digits.isEmpty()) return null
        val digits = StringBuilder()
        for (word in words) {
            if (word.length == 1 && word[0] in '0'..'9')
                digits.append(
                    word,
                )
            else
                digits.append(
                    localization.digits[word] ?: return null,
                )
        }
        return digits.toString()
    }
}
