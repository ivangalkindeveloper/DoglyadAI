package com.medical.doglyad.ai.neuralmodel

import kotlinx.serialization.Serializable

@Serializable(
    with =
        DNeuralUltrasoundVoiceFieldProposalDTOSerializer::class,
)
data class DNeuralUltrasoundVoiceFieldProposalDTO
constructor(
    val fieldId: DNeuralUltrasoundVoiceFieldId,
    val value: String,
    val sourceQuote: String,
    val accuracy: DNeuralVoiceFieldAccuracy,
)
