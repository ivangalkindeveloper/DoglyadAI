package com.medical.doglyad.ai.neuralmodel

import kotlinx.serialization.Serializable

@Serializable
data class DNeuralDictationShortUnitLocalization
constructor(
    val millimeter: String,
    val velocity: String,
    val milliliter: String,
)
