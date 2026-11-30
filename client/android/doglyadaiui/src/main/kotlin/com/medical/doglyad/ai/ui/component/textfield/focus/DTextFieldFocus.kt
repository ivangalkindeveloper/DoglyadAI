package com.medical.doglyad.ai.ui

import androidx.compose.runtime.MutableState

class DTextFieldFocus<Focus>
constructor(
    val value: Focus,
    val state: MutableState<Focus?>,
) {
    val isFocused: Boolean
        get() = state.value == value
}
