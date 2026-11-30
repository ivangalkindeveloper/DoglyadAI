package com.medical.doglyad.ai.ui

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.ui.text.input.ImeAction

class DTextFieldMultiLineMode
constructor(
    override val lineLimit: IntRange = 3..8,
) : DTextFieldModeInterface {
    override val axis = Orientation.Vertical
    override val submitLabel = ImeAction.Default
}
