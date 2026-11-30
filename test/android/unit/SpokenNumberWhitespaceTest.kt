package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.neuralmodel.DNeuralSpokenCardinal
import com.medical.doglyad.ai.neuralmodel.DNeuralSpokenDigitSequence
import org.junit.Assert.*
import org.junit.Test

class SpokenNumberWhitespaceTest constructor() {
    @Test
    fun unicodeWhitespaceMatchesIOSNumberTokenization() {
        for (language in
            listOf(
                "ru",
                "en",
            )) {
            val fixture =
                NeuralLocalizationFixture(
                    language,
                )
            val digits =
                if (language == "ru")
                    listOf(
                        "ноль",
                        "семь",
                        "два",
                    )
                else
                    listOf(
                        "zero",
                        "seven",
                        "two",
                    )
            val cardinal =
                if (language == "ru")
                    listOf(
                        "сто",
                        "двадцать",
                        "три",
                    )
                else
                    listOf(
                        "one hundred",
                        "twenty",
                        "three",
                    )
            for (separator in
                listOf(
                    "\u00a0",
                    "\u202f",
                    "\u2003",
                    "\t",
                    "\n",
                )) {
                assertEquals(
                    "072",
                    DNeuralSpokenDigitSequence.parse(
                        digits.joinToString(
                            separator,
                        ),
                        fixture.locale,
                        fixture.localization.numbers,
                    ),
                )
                assertEquals(
                    123,
                    DNeuralSpokenCardinal.parse(
                        cardinal.joinToString(
                            separator,
                        ),
                        fixture.locale,
                        fixture.localization.numbers,
                    ),
                )
            }
        }
    }
}
