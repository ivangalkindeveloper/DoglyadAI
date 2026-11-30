package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundExaminationRequest
constructor(
    val settingsAI: SettingsAI,
    val examinationData: UltrasoundExaminationData,
    val template: String? = null,
    val isRecommendationsIncluded: Boolean,
    val isPhotoRemarks: Boolean,
    val isDescriptionRemarks: Boolean,
)
