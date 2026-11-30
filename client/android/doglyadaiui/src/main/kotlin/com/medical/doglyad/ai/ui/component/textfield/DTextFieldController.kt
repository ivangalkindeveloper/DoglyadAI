package com.medical.doglyad.ai.ui

import androidx.compose.runtime.*

@Stable
class DTextFieldController
constructor(
    initialText: String = "",
    private val isRequired: Boolean = false,
    private val formatters: List<DTextFieldFormatterInterface> =
        emptyList(),
    private val validators: List<DTextFieldValidatorInterface> =
        emptyList(),
) {
    private val textState =
        mutableStateOf(
            formatters.fold(
                initialText,
            ) { value, formatter ->
                formatter.format(
                    "",
                    value,
                )
            },
        )
    var isError by
        mutableStateOf(
            false,
        )
        private set

    var errorText: String? by
        mutableStateOf(
            null,
        )
        private set

    private var isValidationAttempted = false
    private val textObservers = mutableSetOf<(String) -> Unit>()

    val text: String
        get() = textState.value

    val value: String?
        get() = text.takeIf { it.isNotEmpty() }

    fun setText(
        proposedValue: String,
    ) {
        val formattedText =
            formatters.fold(
                proposedValue,
            ) { value, formatter ->
                formatter.format(
                    text,
                    value,
                )
            }
        if (formattedText == text) return
        textState.value = formattedText
        textObservers.toList().forEach {
            it(
                formattedText,
            )
        }
        if (isValidationAttempted) updateValidationState() else clearError()
    }

    fun restoreText(
        storedValue: String,
    ) {
        textState.value = storedValue
        textObservers.toList().forEach {
            it(
                storedValue,
            )
        }
        isValidationAttempted = storedValue.isNotEmpty()
        if (isValidationAttempted) updateValidationState() else clearError()
    }

    fun validate(): Boolean {
        isValidationAttempted = true
        return updateValidationState()
    }

    fun showError(
        text: String,
    ) {
        isError = true
        errorText = text
    }

    fun clear() {
        isValidationAttempted = false
        textState.value = ""
        textObservers.toList().forEach {
            it(
                "",
            )
        }
        clearError()
    }

    fun observeTextChanges(
        observer: (String) -> Unit,
    ): AutoCloseable {
        textObservers.add(
            observer,
        )
        return AutoCloseable {
            textObservers.remove(
                observer,
            )
        }
    }

    private fun updateValidationState(): Boolean {
        if (isRequired && value == null) {
            isError = true
            errorText = null
            return false
        }
        for (validator in validators) {
            val error =
                validator.errorText(
                    value,
                )
            if (error != null) {
                isError = true
                errorText = error
                return false
            }
        }
        clearError()
        return true
    }

    private fun clearError() {
        isError = false
        errorText = null
    }
}
