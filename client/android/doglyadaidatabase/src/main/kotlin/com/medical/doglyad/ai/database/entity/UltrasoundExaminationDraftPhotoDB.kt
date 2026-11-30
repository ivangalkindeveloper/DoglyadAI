package com.medical.doglyad.ai.database

import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundExaminationDraftPhotoDB
constructor(
    val id: String,
    val position: Int,
    val data: String,
    val thumbnailData: String?,
)
