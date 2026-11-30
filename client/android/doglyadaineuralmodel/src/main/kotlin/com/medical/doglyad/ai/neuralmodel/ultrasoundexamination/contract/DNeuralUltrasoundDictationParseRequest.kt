package com.medical.doglyad.ai.neuralmodel

import java.util.Locale

data class DNeuralUltrasoundDictationParseRequest
constructor(
    val selectedNeuralModelId: String? = null,
    val text: String,
    val examinationTypeId: String,
    val examinationTypeTitle: String,
    val locale: Locale,
    val allowedFields: List<DNeuralUltrasoundVoiceFieldId>,
    val localization: DNeuralUltrasoundDictationLocalization,
)
