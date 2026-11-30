package com.medical.doglyad.ai.database

import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundExaminationPhotoRemarkPointDB
constructor(
    val id: String,
    val x: Double,
    val y: Double,
    val title: String,
    val remarkDescription: String,
)
