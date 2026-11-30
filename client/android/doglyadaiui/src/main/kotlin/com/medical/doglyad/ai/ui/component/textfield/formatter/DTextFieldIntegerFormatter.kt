package com.medical.doglyad.ai.ui

class DTextFieldIntegerFormatter
constructor(
    private val isNegativeAllowed: Boolean = false,
) : DTextFieldFormatterInterface {
    override fun format(
        currentValue: String,
        proposedValue: String,
    ): String = buildString {
        for (character in proposedValue) {
            if (character in '0'..'9' || character == '-' && isNegativeAllowed && isEmpty())
                append(
                    character,
                )
        }
    }
}
