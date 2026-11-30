package com.medical.doglyad.ai.neuralmodel

data class DNeuralUltrasoundDictationProposal
constructor(
    val source: DNeuralDictationProposalSource,
    val proposals: List<DNeuralUltrasoundVoiceFieldProposal>,
    val fieldSources: Map<DNeuralUltrasoundVoiceFieldId, DNeuralDictationProposalSource> =
        emptyMap(),
)
