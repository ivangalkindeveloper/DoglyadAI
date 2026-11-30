package com.medical.doglyad.ai.database

import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundReportGenerationDB
constructor(
    val status: String,
    val id: String?,
    val requestData: String?,
    val sequence: Int,
)
