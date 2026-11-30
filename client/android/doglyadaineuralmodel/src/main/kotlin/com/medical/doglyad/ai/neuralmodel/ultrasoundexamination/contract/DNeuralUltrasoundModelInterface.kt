package com.medical.doglyad.ai.neuralmodel

interface DNeuralUltrasoundModelInterface : DNeuralModelInterface {
    suspend fun parseProposals(
        request: DNeuralUltrasoundDictationParseRequest,
    ): DNeuralUltrasoundDictationProposal
}
