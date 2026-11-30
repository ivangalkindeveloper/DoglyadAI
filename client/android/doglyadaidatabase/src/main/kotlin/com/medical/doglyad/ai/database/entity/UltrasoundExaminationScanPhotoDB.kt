package com.medical.doglyad.ai.database

import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundExaminationScanPhotoDB
constructor(
    val id: String = java.util.UUID.randomUUID().toString(),
    val data: String,
    val thumbnailData: String? = null,
)
