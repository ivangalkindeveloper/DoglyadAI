package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.neuralmodel.*

class NeuralModelDouble constructor() : DNeuralUltrasoundModelInterface {
    var prewarmCount = 0
    var parseCount = 0

    override suspend fun prewarm() {
        prewarmCount++
    }

    override suspend fun parseProposals(
        request: DNeuralUltrasoundDictationParseRequest,
    ): DNeuralUltrasoundDictationProposal {
        parseCount++
        return DNeuralUltrasoundDictationProposal(
            DNeuralDictationProposalSource.localModel,
            emptyList(),
        )
    }
}
