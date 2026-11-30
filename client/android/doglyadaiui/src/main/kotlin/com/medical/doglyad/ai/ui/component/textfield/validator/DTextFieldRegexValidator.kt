package com.medical.doglyad.ai.ui

class DTextFieldRegexValidator
constructor(
    pattern: String,
    options: Set<RegexOption> = emptySet(),
    private val invalidValueErrorText: String,
) : DTextFieldValidatorInterface {
    private val regularExpression =
        Regex(
            pattern,
            options,
        )

    override fun errorText(
        value: String?,
    ): String? {
        if (value == null) return null
        val match =
            regularExpression.find(
                value,
            )
        return if (match != null && match.range.first == 0 && match.value.length == value.length)
            null
        else invalidValueErrorText
    }
}
