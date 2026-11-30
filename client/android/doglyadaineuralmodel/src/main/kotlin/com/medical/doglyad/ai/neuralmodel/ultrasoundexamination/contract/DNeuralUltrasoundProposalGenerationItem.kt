package com.medical.doglyad.ai.neuralmodel

import kotlinx.serialization.Serializable

@Serializable(
    with =
        DNeuralUltrasoundProposalGenerationItemSerializer::class,
)
data class DNeuralUltrasoundProposalGenerationItem
constructor(
    val fieldId: DNeuralUltrasoundVoiceFieldId,
    val value: String,
    val sourceQuote: String,
    val accuracy: DNeuralVoiceFieldAccuracy =
        DNeuralVoiceFieldAccuracy.full,
)
