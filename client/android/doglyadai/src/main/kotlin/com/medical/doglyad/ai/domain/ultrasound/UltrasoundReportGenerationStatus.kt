package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
enum class UltrasoundReportGenerationStatus {
    generating,
    completed,
    interrupted,
    failed,
    cancelled;

    val isCompleted: Boolean
        get() = this == completed

    val isRecoverable: Boolean
        get() = this == generating || this == interrupted
}
