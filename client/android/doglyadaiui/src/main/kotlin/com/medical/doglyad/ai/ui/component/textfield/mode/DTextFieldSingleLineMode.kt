package com.medical.doglyad.ai.ui

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.ui.text.input.ImeAction

class DTextFieldSingleLineMode
constructor(
    override val submitLabel: ImeAction = ImeAction.Done,
) : DTextFieldModeInterface {
    override val axis = Orientation.Horizontal
    override val lineLimit = 1..1
}
