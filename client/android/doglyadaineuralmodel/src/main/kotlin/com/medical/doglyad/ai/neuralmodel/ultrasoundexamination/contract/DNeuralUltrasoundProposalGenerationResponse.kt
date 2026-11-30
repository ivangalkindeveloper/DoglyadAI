package com.medical.doglyad.ai.neuralmodel

import kotlinx.serialization.Serializable

@Serializable
data class DNeuralUltrasoundProposalGenerationResponse
constructor(
    val proposals:
        List<DNeuralUltrasoundProposalGenerationItem>,
) {
    constructor(
        serverResponse:
            DNeuralUltrasoundVoiceFormParseResponseDTO,
    ) : this(
        serverResponse.proposals.map {
            DNeuralUltrasoundProposalGenerationItem(
                it.fieldId,
                it.value,
                it.sourceQuote,
                it.accuracy,
            )
        },
    )

    companion object {
        fun fromGeminiNano(
            response:
                List<DNeuralUltrasoundGeminiNanoProposalItem>,
        ): DNeuralUltrasoundProposalGenerationResponse =
            DNeuralUltrasoundProposalGenerationResponse(
                response.mapNotNull {
                    val fieldId =
                        DNeuralUltrasoundVoiceFieldId
                            .fromWireValue(
                                it.field_id,
                            ) ?: return@mapNotNull null
                    DNeuralUltrasoundProposalGenerationItem(
                        fieldId,
                        it.value,
                        it.evidence,
                        DNeuralVoiceFieldAccuracy.entries.firstOrNull { accuracy ->
                            accuracy.name == it.accuracy
                        }
                            ?: DNeuralVoiceFieldAccuracy
                                .questionable,
                    )
                },
            )
    }
}
