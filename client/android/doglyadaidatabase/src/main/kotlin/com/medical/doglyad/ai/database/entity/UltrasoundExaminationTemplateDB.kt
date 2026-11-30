package com.medical.doglyad.ai.database

import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundExaminationTemplateDB
constructor(
    val id: String,
    val ultrasoundExaminationTypeId: String,
    val name: String,
    val content: String,
)
