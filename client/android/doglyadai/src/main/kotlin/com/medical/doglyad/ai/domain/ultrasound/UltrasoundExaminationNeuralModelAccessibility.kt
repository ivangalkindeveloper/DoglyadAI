package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class UltrasoundExaminationNeuralModelAccessibility {
    available,
    @SerialName(
        "coming_soon",
    )
    comingSoon,
    unavailable,
}
