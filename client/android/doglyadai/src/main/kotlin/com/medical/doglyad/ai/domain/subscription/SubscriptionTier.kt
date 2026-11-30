package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class SubscriptionTier
constructor(
    val id: SubscriptionType,
    val title: String,
    val features: List<String>,
)
