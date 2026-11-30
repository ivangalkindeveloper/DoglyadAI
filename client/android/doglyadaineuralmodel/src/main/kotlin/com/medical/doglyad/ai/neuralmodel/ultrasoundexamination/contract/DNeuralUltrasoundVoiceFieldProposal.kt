package com.medical.doglyad.ai.neuralmodel

class DNeuralUltrasoundVoiceFieldProposal {
    val id: DNeuralUltrasoundVoiceFieldId
    val value: DNeuralVoiceFieldValue
    val sourceQuote: String
    val accuracy: DNeuralVoiceFieldAccuracy
    val warnings: List<DNeuralVoiceProposalWarning>

    constructor(
        id: DNeuralUltrasoundVoiceFieldId,
        value: DNeuralVoiceFieldValue,
        sourceQuote: String,
        accuracy: DNeuralVoiceFieldAccuracy =
            DNeuralVoiceFieldAccuracy.full,
        warnings: List<DNeuralVoiceProposalWarning> =
            emptyList(),
    ) {
        this.id = id
        this.value = value
        this.sourceQuote = sourceQuote
        this.accuracy = if (warnings.isEmpty()) accuracy else DNeuralVoiceFieldAccuracy.questionable
        this.warnings = warnings.toList()
    }

    override fun equals(
        other: Any?,
    ): Boolean =
        other is DNeuralUltrasoundVoiceFieldProposal &&
            id == other.id &&
            value == other.value &&
            sourceQuote == other.sourceQuote &&
            accuracy == other.accuracy &&
            warnings == other.warnings

    override fun hashCode(): Int =
        listOf(
                id,
                value,
                sourceQuote,
                accuracy,
                warnings,
            )
            .hashCode()
}
