package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
enum class UltrasoundReportGenerationServerStatus {
    queued,
    generating,
    completed,
    failed,
    cancelled,
}
