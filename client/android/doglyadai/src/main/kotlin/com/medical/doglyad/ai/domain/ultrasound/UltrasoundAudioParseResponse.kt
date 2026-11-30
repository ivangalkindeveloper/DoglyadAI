package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundAudioParseResponse
constructor(
    val transcript: String,
    val result: DNeuralUltrasoundVoiceFormParseResponseDTO,
)
