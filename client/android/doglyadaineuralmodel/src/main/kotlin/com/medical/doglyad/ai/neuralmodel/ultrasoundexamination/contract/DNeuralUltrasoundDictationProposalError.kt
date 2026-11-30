package com.medical.doglyad.ai.neuralmodel

class DNeuralUltrasoundDictationProposalError
private constructor(
    val code: Code,
    private val fieldId: DNeuralUltrasoundVoiceFieldId,
) :
    Exception(
        "${code.name}: ${fieldId.name}",
    ) {
    enum class Code {
        fieldNotAllowed,
        duplicateField,
        invalidValue,
    }

    companion object {
        fun fieldNotAllowed(
            fieldId: DNeuralUltrasoundVoiceFieldId,
        ) =
            DNeuralUltrasoundDictationProposalError(
                Code.fieldNotAllowed,
                fieldId,
            )

        fun duplicateField(
            fieldId: DNeuralUltrasoundVoiceFieldId,
        ) =
            DNeuralUltrasoundDictationProposalError(
                Code.duplicateField,
                fieldId,
            )

        fun invalidValue(
            fieldId: DNeuralUltrasoundVoiceFieldId,
        ) =
            DNeuralUltrasoundDictationProposalError(
                Code.invalidValue,
                fieldId,
            )
    }
}
