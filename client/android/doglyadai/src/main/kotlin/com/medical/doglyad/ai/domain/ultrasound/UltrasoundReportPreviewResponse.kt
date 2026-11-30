package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundReportPreviewResponse
constructor(
    val description: String? = null,
    val conclusion: String? = null,
    val recommendations: String? = null,
    val descriptionRemarks: String? = null,
)
