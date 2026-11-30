package com.medical.doglyad.ai.ui

class DTextFieldEmailValidator
constructor(
    invalidValueErrorText: String,
) : DTextFieldValidatorInterface {
    private val regexValidator =
        DTextFieldRegexValidator(
            pattern =
                """^[A-Z0-9!#$%&'*+/=?^_`{|}~-]+(?:\.[A-Z0-9!#$%&'*+/=?^_`{|}~-]+)*@[A-Z0-9](?:[A-Z0-9-]{0,61}[A-Z0-9])?(?:\.[A-Z0-9](?:[A-Z0-9-]{0,61}[A-Z0-9])?)+$""",
            options =
                setOf(
                    RegexOption.IGNORE_CASE,
                ),
            invalidValueErrorText = invalidValueErrorText,
        )

    override fun errorText(
        value: String?,
    ): String? =
        regexValidator.errorText(
            value,
        )
}
