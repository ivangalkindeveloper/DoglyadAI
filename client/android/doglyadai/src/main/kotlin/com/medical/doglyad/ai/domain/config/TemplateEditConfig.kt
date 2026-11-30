package com.medical.doglyad.ai.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import com.medical.doglyad.ai.neuralmodel.*

@Serializable
data class TemplateEditConfig constructor(
    val nameMaxLength: Int,
    val contentMaxLength: Int,
)
