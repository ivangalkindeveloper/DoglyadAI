package com.medical.doglyad.ai.ui

interface DTextFieldFormatterInterface {
    fun format(
        currentValue: String,
        proposedValue: String,
    ): String
}
