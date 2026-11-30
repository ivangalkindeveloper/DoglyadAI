package com.medical.doglyad.ai.ui

class DTextFieldDoubleRangeValidator
constructor(
    private val validRange: ClosedFloatingPointRange<Double>,
    private val invalidValueErrorText: String,
) : DTextFieldValidatorInterface {
    override fun errorText(
        value: String?,
    ): String? {
        if (value == null) return null
        val number = value.takeIf { it == it.trim() }?.toDoubleOrNull()?.takeIf { it.isFinite() }
        return if (number != null && number in validRange) null else invalidValueErrorText
    }
}
