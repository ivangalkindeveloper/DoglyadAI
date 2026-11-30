package com.medical.doglyad.ai.speech

import java.util.Locale

data class DSpeechDecodingSpan
constructor(
    val utf16Start: Int,
    val utf16Length: Int,
    val averageLogProbability: Double,
    val temperature: Double,
    val compressionRatio: Double,
    private val recheckedText: String?,
    val isSpeechDetected: Boolean? = null,
) {
    fun isStable(
        quote: String,
    ): Boolean {
        val recheckedText = recheckedText ?: return false
        val literal =
            normalized(
                quote,
            )
        return literal.isNotEmpty() &&
            (" " +
                    normalized(
                        recheckedText,
                    ) +
                    " ")
                .contains(
                    " $literal ",
                )
    }

    companion object {
        private fun normalized(
            text: String,
        ): String =
            Regex(
                    """\p{Nd}+(?:[.,]\p{Nd}+)?|[\p{IsAlphabetic}\p{M}\p{Pc}\u200C\u200D&&[^_]]+""",
                )
                .findAll(
                    text.lowercase(
                        Locale.ROOT,
                    ),
                )
                .joinToString(
                    " ",
                ) {
                    it.value
                }
    }
}
