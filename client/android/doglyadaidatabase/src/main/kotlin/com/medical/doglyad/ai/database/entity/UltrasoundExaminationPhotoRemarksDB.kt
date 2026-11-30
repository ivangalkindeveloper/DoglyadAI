package com.medical.doglyad.ai.database

import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundExaminationPhotoRemarksDB
constructor(
    val photoId: String,
    val points: List<UltrasoundExaminationPhotoRemarkPointDB>,
)
