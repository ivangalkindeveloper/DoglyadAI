package com.medical.doglyad.ai.ui

class DTextFieldLengthValidator
constructor(
    private val validRange: IntRange,
    private val invalidValueErrorText: String,
) : DTextFieldValidatorInterface {
    override fun errorText(
        value: String?,
    ): String? {
        if (value == null) return null
        val number =
            Regex(
                    "\\X",
                )
                .findAll(
                    value,
                )
                .count()
        return if (number != null && number in validRange) null else invalidValueErrorText
    }
}
