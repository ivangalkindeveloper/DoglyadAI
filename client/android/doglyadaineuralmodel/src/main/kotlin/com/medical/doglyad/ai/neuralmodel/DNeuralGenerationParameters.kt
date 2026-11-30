package com.medical.doglyad.ai.neuralmodel

data class DNeuralGenerationParameters
constructor(
    val temperature: Double,
    val maxTokens: Int,
    val maxContextTokens: Int,
)
