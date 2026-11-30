package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundReportGeneration
constructor(
    val status: UltrasoundReportGenerationStatus =
        UltrasoundReportGenerationStatus.completed,
    val id: String? = null,
    val requestData: String? = null,
    val sequence: Int = -1,
)
