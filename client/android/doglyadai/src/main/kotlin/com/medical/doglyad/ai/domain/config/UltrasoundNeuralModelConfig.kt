package com.medical.doglyad.ai.domain

import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundNeuralModelConfig constructor(
    val temperature: Double,
    val maxTokens: Int,
) {
    companion object {
        val default = UltrasoundNeuralModelConfig(temperature = 0.2, maxTokens = 512)
    }
}
