package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundExaminationNeuralModel
constructor(
    val id: String,
    val title: String,
    val format: String,
    val entitlement: SubscriptionType,
    val accessibility:
        UltrasoundExaminationNeuralModelAccessibility,
    val contextLength: Int,
    val description: String,
)
