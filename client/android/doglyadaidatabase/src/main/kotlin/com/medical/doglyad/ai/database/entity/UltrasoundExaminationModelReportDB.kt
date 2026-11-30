package com.medical.doglyad.ai.database

import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundExaminationModelReportDB
constructor(
    val id: String = java.util.UUID.randomUUID().toString(),
    val date: String,
    val modelId: String,
    val reportDescription: String,
    val conclusion: String,
    val recommendations: String?,
    val descriptionRemarks: String? = null,
    val photoRemarks: List<UltrasoundExaminationPhotoRemarksDB> =
        emptyList(),
    val generation: UltrasoundReportGenerationDB? = null,
)
