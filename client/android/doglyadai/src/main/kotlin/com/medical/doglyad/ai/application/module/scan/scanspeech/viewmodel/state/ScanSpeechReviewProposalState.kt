package com.medical.doglyad.ai.module.scanspeech

import com.medical.doglyad.ai.neuralmodel.*

data class ScanSpeechReviewProposalState
constructor(
    val proposal: DNeuralUltrasoundDictationProposal,
    val reviewProposals:
        List<DNeuralUltrasoundVoiceFieldProposal>,
    val selectedFieldIds: Set<DNeuralUltrasoundVoiceFieldId> =
        emptySet(),
) : ScanSpeechStateInterface
