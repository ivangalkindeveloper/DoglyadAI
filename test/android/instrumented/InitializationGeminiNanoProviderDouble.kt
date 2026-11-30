package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.neuralmodel.*

class InitializationGeminiNanoProviderDouble
constructor(
    var isAvailable: Boolean,
) : DNeuralUltrasoundGeminiNanoModelProviderInterface {
    var availabilityChecks = 0
    var modelCreations = 0

    override suspend fun isAvailable(): Boolean {
        availabilityChecks++
        return isAvailable
    }

    override fun makeModel(): DNeuralUltrasoundModelInterface {
        modelCreations++
        error(
            "Initialization must not create a Gemini Nano model",
        )
    }
}
