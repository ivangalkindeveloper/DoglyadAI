package com.medical.doglyad.ai.ui

data class DSegmentItem<T>
constructor(
    val value: T,
    val title: String,
    val action: () -> Unit,
)
