package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundReportGenerationResponse
constructor(
    val modelId: String,
    val generationId: String,
    val status: UltrasoundReportGenerationServerStatus,
    val sequence: Int,
    val partialReport: UltrasoundReportPreviewResponse,
    val report: UltrasoundExaminationModelReport? = null,
    private val errorCode: String? = null,
)
