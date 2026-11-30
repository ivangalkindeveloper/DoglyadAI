package com.medical.doglyad.ai.ui

data class DMessage
constructor(
    val type: DMessageType,
    val title: String,
    val description: String? = null,
) {
    private val id: String
        get() = "$type $title ${description.orEmpty()}"
}
