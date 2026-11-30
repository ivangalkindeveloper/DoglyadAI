package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundVoiceFormParseRequest
constructor(
    private val selectedNeuralModelId: String,
    private val ultrasoundExaminationTypeId: String,
    private val transcript: String,
)
