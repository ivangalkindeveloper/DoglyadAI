package com.medical.doglyad.ai.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import com.medical.doglyad.ai.neuralmodel.*

@Serializable
data class SettingsAIConfig constructor(
    val temperatureMaxLength: Int,
    val maxTokensMaxLength: Int,
)
