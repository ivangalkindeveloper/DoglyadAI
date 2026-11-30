package com.medical.doglyad.ai.ui

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class DMessager constructor() {
    private val mutableMessage =
        MutableStateFlow<DMessage?>(
            null,
        )
    val message = mutableMessage.asStateFlow()

    fun show(
        type: DMessageType,
        title: String,
        description: String? = null,
    ) {
        mutableMessage.value =
            DMessage(
                type,
                title,
                description,
            )
    }

    fun hide() {
        mutableMessage.value = null
    }
}
