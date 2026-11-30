package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class ReportEmailAttachment
constructor(
    val fileName: String,
    val mimeType: String,
    val data: String,
)
