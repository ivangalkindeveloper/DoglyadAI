package com.medical.doglyad.ai.ui

class DTextFieldRegexReplacingFormatter
constructor(
    pattern: String,
    options: Set<RegexOption> = emptySet(),
    private val replacementTemplate: String = "",
) : DTextFieldFormatterInterface {
    private val regularExpression =
        Regex(
            pattern,
            options,
        )

    override fun format(
        currentValue: String,
        proposedValue: String,
    ): String =
        regularExpression.replace(
            proposedValue,
            replacementTemplate,
        )
}
