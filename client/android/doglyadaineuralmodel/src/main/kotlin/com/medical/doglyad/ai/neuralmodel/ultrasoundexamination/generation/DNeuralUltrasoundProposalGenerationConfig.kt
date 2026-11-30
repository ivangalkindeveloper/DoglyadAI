package com.medical.doglyad.ai.neuralmodel

object DNeuralUltrasoundProposalGenerationConfig {
    fun userPrompt(
        request: DNeuralUltrasoundDictationParseRequest,
    ): String =
        """
        <examinationType>${request.examinationTypeTitle}</examinationType>
        <locale>${request.locale.toLanguageTag()}</locale>
        <allowedFields>${request.allowedFields.joinToString(", ") { it.wireValue }}</allowedFields>
        <dictation>
        ${request.text}
        </dictation>
    """
            .trimIndent()
}
