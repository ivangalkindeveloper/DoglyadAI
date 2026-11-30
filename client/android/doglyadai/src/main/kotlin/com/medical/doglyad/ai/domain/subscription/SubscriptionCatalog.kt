package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class SubscriptionCatalog
constructor(
    val tiers: List<SubscriptionTier>,
    val plans: List<SubscriptionPlan>,
)
