package com.medical.doglyad.ai.neuralmodel

import kotlinx.serialization.Serializable

@Serializable
enum class DNeuralDictationProposalSource {
    labeledDictation,
    explicitFacts,
    localModel,
    serverModel,
}
