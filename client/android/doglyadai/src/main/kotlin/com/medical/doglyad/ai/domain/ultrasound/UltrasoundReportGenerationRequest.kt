package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundReportGenerationRequest
constructor(
    val requestId: String,
    val examination: UltrasoundExaminationRequest,
    private val replacesGenerationId: String? = null,
)
