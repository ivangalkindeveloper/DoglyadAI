package com.medical.doglyad.ai.neuralmodel

import kotlinx.serialization.Serializable

@Serializable
enum class DNeuralVoiceProposalWarning {
    ambiguousDictation,
    sideMismatch,
    negationMismatch,
    numberMismatch,
    unitMismatch,
    dateUnverified,
    genderUnverified,
    identifierMismatch,
    textChanged,
}
