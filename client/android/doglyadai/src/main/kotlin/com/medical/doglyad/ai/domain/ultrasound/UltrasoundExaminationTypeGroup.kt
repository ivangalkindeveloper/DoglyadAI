package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundExaminationTypeGroup
constructor(
    val id: String,
    val title: String,
    val examinationTypes: List<UltrasoundExaminationType>,
)
