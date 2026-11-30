package com.medical.doglyad.ai.ui

class DTextFieldDecimalFormatter
constructor(
    private val isNegativeAllowed: Boolean = false,
    private val maxFractionLength: Int? = null,
) : DTextFieldFormatterInterface {
    init {
        require(
            maxFractionLength == null ||
                maxFractionLength >= 0,
        )
    }

    override fun format(
        currentValue: String,
        proposedValue: String,
    ): String {
        val result = StringBuilder()
        var isDecimalSeparatorPresent = false
        var fractionLength = 0
        for (character in proposedValue) {
            when {
                character in '0'..'9' -> {
                    if (
                        maxFractionLength != null &&
                            isDecimalSeparatorPresent &&
                            fractionLength >= maxFractionLength
                    )
                        continue
                    result.append(
                        character,
                    )
                    if (isDecimalSeparatorPresent) fractionLength++
                }
                character in ".," && !isDecimalSeparatorPresent && maxFractionLength != 0 -> {
                    if (result.isEmpty() || result.toString() == "-")
                        result.append(
                            '0',
                        )
                    result.append(
                        '.',
                    )
                    isDecimalSeparatorPresent = true
                }
                character == '-' && isNegativeAllowed && result.isEmpty() ->
                    result.append(
                        character,
                    )
            }
        }
        return result.toString()
    }
}
