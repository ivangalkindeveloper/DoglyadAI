package com.medical.doglyad.ai.neuralmodel

import kotlinx.serialization.Serializable

@Serializable
data class DNeuralDictationNumberLocalization
constructor(
    val ones: List<String>,
    val tens: List<String>,
    val hundred: String,
    val digits: Map<String, String>,
)
