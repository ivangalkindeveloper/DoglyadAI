package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class ReportEmail
constructor(
    val recipientEmail: String,
    val subject: String,
    val body: String,
    val attachments: List<ReportEmailAttachment>,
)
