package com.medical.doglyad.ai.neuralmodel

import kotlinx.serialization.Serializable

@Serializable
enum class DNeuralDictationUnit {
    millimeter,
    centimeter,
    meter,
    gram,
    kilogram,
    milliliter,
    liter,
    percent;

    companion object
}
