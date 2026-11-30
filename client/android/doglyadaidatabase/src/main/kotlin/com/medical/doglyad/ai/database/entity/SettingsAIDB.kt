package com.medical.doglyad.ai.database

import kotlinx.serialization.Serializable

@Serializable
data class SettingsAIDB
constructor(
    val transcriberType: String? = null,
    val transcriptParserType: String? = null,
    val selectedNeuralModelId: String? = null,
    val isMarkdown: Boolean = false,
    val temperature: Double? = null,
    val maxTokens: Int? = null,
)
