package com.medical.doglyad.ai.module.scanspeech

import com.medical.doglyad.ai.neuralmodel.*

data class ScanSpeechReviewPlan
constructor(
    val proposal: DNeuralUltrasoundDictationProposal,
    val automatic: List<DNeuralUltrasoundVoiceFieldProposal>,
    val uncertain: List<DNeuralUltrasoundVoiceFieldProposal>,
) {
    val decision: ScanSpeechReviewDecision
        get() =
            when {
                uncertain.isEmpty() && automatic.isNotEmpty() -> ScanSpeechReviewDecision.complete
                proposal.proposals.isEmpty() -> ScanSpeechReviewDecision.reviewTranscript
                else -> ScanSpeechReviewDecision.reviewProposals
            }
}
