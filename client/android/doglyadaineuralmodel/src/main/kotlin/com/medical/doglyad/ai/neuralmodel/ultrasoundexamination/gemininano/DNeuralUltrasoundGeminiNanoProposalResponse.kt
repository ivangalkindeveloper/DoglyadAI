package com.medical.doglyad.ai.neuralmodel

import com.google.mlkit.genai.schema.annotations.Generable

@Generable
data class DNeuralUltrasoundGeminiNanoProposalResponse
constructor(
    val proposals:
        List<DNeuralUltrasoundGeminiNanoProposalItem>,
)
