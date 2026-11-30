package com.medical.doglyad.ai.neuralmodel

import kotlinx.serialization.Serializable

@Serializable
data class DNeuralUltrasoundVoiceFormParseResponseDTO
constructor(
    val proposals:
        List<DNeuralUltrasoundVoiceFieldProposalDTO>,
)
