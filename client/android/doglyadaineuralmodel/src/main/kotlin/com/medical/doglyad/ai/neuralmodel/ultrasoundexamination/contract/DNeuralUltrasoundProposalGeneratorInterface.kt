package com.medical.doglyad.ai.neuralmodel

interface DNeuralUltrasoundProposalGeneratorInterface : DNeuralModelInterface {
    suspend fun generateProposals(
        request: DNeuralUltrasoundDictationParseRequest,
    ): DNeuralUltrasoundProposalGenerationResponse
}
