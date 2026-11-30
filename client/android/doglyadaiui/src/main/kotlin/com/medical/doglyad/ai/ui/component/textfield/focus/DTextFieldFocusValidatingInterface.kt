package com.medical.doglyad.ai.ui

interface DTextFieldFocusValidatingInterface<Focus> {
    val focusList: List<DTextFieldFocusValidationItem<Focus>>

    fun firstInvalidFocus(): Focus? {
        var firstInvalidFocus: Focus? = null
        for (item in focusList) {
            if (!item.inputTextController.validate() && firstInvalidFocus == null)
                firstInvalidFocus = item.focus
        }
        return firstInvalidFocus
    }
}
