package com.medical.doglyad.ai.ui

class DTextFieldMaxLengthFormatter
constructor(
    private val maxLength: Int,
) : DTextFieldFormatterInterface {
    init {
        require(
            maxLength >= 0,
        )
    }

    override fun format(
        currentValue: String,
        proposedValue: String,
    ): String =
        Regex(
                "\\X",
            )
            .findAll(
                proposedValue,
            )
            .take(
                maxLength,
            )
            .joinToString(
                "",
            ) {
                it.value
            }
}
