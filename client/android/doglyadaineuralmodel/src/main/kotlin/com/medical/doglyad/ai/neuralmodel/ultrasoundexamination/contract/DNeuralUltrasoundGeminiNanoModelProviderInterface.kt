package com.medical.doglyad.ai.neuralmodel

interface DNeuralUltrasoundGeminiNanoModelProviderInterface {
    suspend fun isAvailable(): Boolean

    fun makeModel(): DNeuralUltrasoundModelInterface
}
