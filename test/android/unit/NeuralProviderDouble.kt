package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.neuralmodel.*

class NeuralProviderDouble
constructor(
    var isAvailableValue: Boolean = true,
) : DNeuralUltrasoundGeminiNanoModelProviderInterface {
    var checkCount = 0
    var creationCount = 0
    var check: (suspend () -> Boolean)? = null

    override suspend fun isAvailable(): Boolean {
        checkCount++
        return check?.invoke() ?: isAvailableValue
    }

    override fun makeModel(): DNeuralUltrasoundModelInterface {
        creationCount++
        return NeuralModelDouble()
    }
}
