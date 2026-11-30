package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.neuralmodel.*

class NeuralProposalGeneratorDouble
constructor(
    private var response: DNeuralUltrasoundProposalGenerationResponse =
        DNeuralUltrasoundProposalGenerationResponse(
            emptyList(),
        ),
    private var failure: Exception? = null,
) : DNeuralUltrasoundProposalGeneratorInterface {
    var calls = 0

    override suspend fun prewarm() {}

    override suspend fun generateProposals(
        request: DNeuralUltrasoundDictationParseRequest,
    ): DNeuralUltrasoundProposalGenerationResponse {
        calls++
        failure?.let { throw it }
        return response
    }
}
