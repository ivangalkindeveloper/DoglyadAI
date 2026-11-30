package com.medical.doglyad.ai.ui

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.ui.text.input.ImeAction

interface DTextFieldModeInterface {
    val axis: Orientation
    val lineLimit: IntRange
    val submitLabel: ImeAction
}
