package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundExaminationReadyMadeTemplate
constructor(
    val id: String,
    val examinationType: String,
    val title: String,
    val content: String,
)
